export default {
  async fetch(request, env) {
    const headers = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Content-Type": "application/json"
    };
    if (request.method === "OPTIONS") return new Response(null, {headers});
    try {
      if (request.method === "GET") {
        const day = new Date().toISOString().slice(0,10);
        const row = await env.USAGE_DB.prepare("SELECT neurons, requests FROM daily_usage WHERE day = ?").bind(day).first();
        const used = Number(row?.neurons || 0);
        const requests = Number(row?.requests || 0);
        const metered = used > 0;
        return new Response(JSON.stringify({ok:true,day,allocation:10000,trackedNeurons:used,requests,metered,remainingEstimate:null,scope:"PROTOTIP tracked usage only; this is not the full Cloudflare account quota"}), {headers});
      }
      if (request.method !== "POST") return new Response(JSON.stringify({error:"POST only"}), {status:405,headers});
      const input = await request.json();
      if (input.action === "search-song") {
        const rawQuery = typeof input.query === "string" ? input.query.trim().slice(0,180) : "";
        const query = rawQuery.replace(/^(?:пожалуйста,?\s*)?(?:найди|найти|поищи|поискать|включи)\s+(?:мне\s+)?(?:песню|трек|композицию)\s*/i, "").trim() || rawQuery;
        if (!query) return new Response(JSON.stringify({error:"Укажи название песни или исполнителя"}), {status:400,headers});
        const lookup = async country => {
          const url = "https://itunes.apple.com/search?term="+encodeURIComponent(query)+"&entity=song&limit=8&country="+country;
          const response = await fetch(url, {headers:{"Accept":"application/json"}, signal:AbortSignal.timeout(9000)});
          if (response.status === 429) throw new Error("Music search rate limited");
          if (!response.ok) throw new Error("Music search unavailable");
          const data = await response.json();
          return (Array.isArray(data.results)?data.results:[]).slice(0,5).map(track => ({
            trackName:String(track.trackName||"").slice(0,120),
            artistName:String(track.artistName||"").slice(0,120),
            previewUrl:typeof track.previewUrl==="string"&&track.previewUrl.startsWith("https://audio-ssl.itunes.apple.com/")?track.previewUrl:"",
            trackViewUrl:typeof track.trackViewUrl==="string"&&/^https:\/\/(music|itunes)\.apple\.com\//.test(track.trackViewUrl)?track.trackViewUrl:"",
            artworkUrl:typeof track.artworkUrl100==="string"&&track.artworkUrl100.startsWith("https://")?track.artworkUrl100:""
          }));
        };
        let results = await lookup("RO");
        if (!results.length) results = await lookup("US");
        return new Response(JSON.stringify({ok:true,results,source:"Apple Music previews"}), {headers});
      }
      if (input.action === "generate-image") {
        const prompt = typeof input.prompt === "string" ? input.prompt.trim().slice(0,2048) : "";
        if (!prompt) return new Response(JSON.stringify({error:"Empty prompt"}), {status:400,headers});
        if (!env.AI || typeof env.AI.run !== "function") return new Response(JSON.stringify({error:"AI binding unavailable"}), {status:503,headers});
        const qualityPrompt = prompt + "\n\nImage quality requirements: follow the exact number of subjects requested; clean, anatomically correct forms; each single animal or person must have one head and one face only; no duplicated heads, faces, eyes, ears, paws, legs, or body parts; natural proportions; clear subject separation; no accidental merging of subjects.";
        const imageForm = new FormData();
        imageForm.append("prompt", qualityPrompt);
        imageForm.append("steps", "20");
        imageForm.append("width", "1024");
        imageForm.append("height", "1024");
        const imageFormResponse = new Response(imageForm);
        const generated = await env.AI.run("@cf/black-forest-labs/flux-2-dev", {
          multipart: {
            body: imageFormResponse.body,
            contentType: imageFormResponse.headers.get("content-type")
          }
        });
        if (!generated?.image) return new Response(JSON.stringify({error:"Image generation failed",detail:"Модель не вернула изображение"}), {status:502,headers});
        const rawNeurons = generated?.usage?.neurons ?? generated?.result?.usage?.neurons ?? generated?.neurons;
        const callNeurons = Number(rawNeurons);
        const metered = Number.isFinite(callNeurons) && callNeurons >= 0;
        const day = new Date().toISOString().slice(0,10);
        await env.USAGE_DB.prepare("INSERT INTO daily_usage(day,neurons,requests,updated_at) VALUES(?,?,1,CURRENT_TIMESTAMP) ON CONFLICT(day) DO UPDATE SET neurons=neurons+excluded.neurons, requests=requests+1, updated_at=CURRENT_TIMESTAMP").bind(day,metered?callNeurons:0).run();
        const daily = await env.USAGE_DB.prepare("SELECT neurons,requests FROM daily_usage WHERE day=?").bind(day).first();
        const quota = {metered:Number(daily?.neurons||0)>0,trackedNeurons:Number(daily?.neurons||0),requests:Number(daily?.requests||0),allocation:10000,scope:"PROTOTIP tracked usage only; this is not the full Cloudflare account quota"};
        return new Response(JSON.stringify({imageData:"data:image/jpeg;base64,"+generated.image,model:"@cf/black-forest-labs/flux-2-dev",quota}), {headers});
      }
      const mode = ["simple","medium","large"].includes(input.mode) ? input.mode : "medium";
      const studioMode = input.studioMode === "game" ? "game" : "chat";
      if (!Array.isArray(input.messages) || input.messages.length < 1 || input.messages.length > 30) {
        return new Response(JSON.stringify({error:"Invalid messages"}), {status:400,headers});
      }
      const hasImages = input.messages.some(m =>
        Array.isArray(m?.content) && m.content.some(p =>
          p?.type === "image_url" && typeof p?.image_url?.url === "string" &&
          p.image_url.url.startsWith("data:image/")
        )
      );
      const messages = input.messages.map(m => {
        let content = m?.content ?? "";
        if (Array.isArray(content)) {
          content = content.filter(p => p && (p.type === "text" || p.type === "image_url")).map(p => {
            if (p.type === "text") return {type:"text", text:String(p.text || "").slice(0,2200)};
            const url = p.image_url?.url || "";
            if (!url.startsWith("data:image/") || url.length > 6500000) return null;
            return {type:"image_url", image_url:{url}};
          }).filter(Boolean);
        } else {
          content = String(content).slice(0,2200);
        }
        return {
          role: m && ["system","user","assistant"].includes(m.role) ? m.role : "user",
          content
        };
      });
      // Keep only recent context so every request does not resend a huge chat history.
      if (messages.length > 12) messages.splice(0, messages.length - 12);
      const model = hasImages
        ? "@cf/qwen/qwen3.8-27b"
        : "@cf/meta/llama-3.1-8b-instruct-fast";
      if (hasImages) {
        messages.unshift({
          role: "system",
          content: "Ты анализируешь изображения, прикреплённые пользователем. Если передано несколько кадров, воспринимай их как последовательность видео по порядку. Отвечай только на основании видимого содержимого. Внимательно проверяй объекты и действия на каждом кадре. Не утверждай, что не имеешь доступа к файлу: изображения уже переданы тебе. Если изображение или кадры не позволяют уверенно определить объект, честно скажи, что именно неразборчиво. Учитывай уточнения пользователя и перепроверь кадры, а не спорь автоматически."
        });
      }
      const modeSettings = {simple:{max_tokens:160,instruction:"Отвечай кратко: обычно 1–3 предложения. Не добавляй лишних подробностей."},medium:{max_tokens:420,instruction:"Отвечай обычной подробностью: достаточно объяснений, но без лишней воды."},large:{max_tokens:800,instruction:"Отвечай подробно, но не повторяйся. Раскрывай тему и добавляй шаги, если это полезно."}};
      messages.unshift({role:"system",content:modeSettings[mode].instruction});
      if (studioMode === "game") messages.unshift({role:"system",content:"Ты работаешь в режиме PROTOTIP Game Studio. Пользователь хочет получить ИГРУ, а не только советы. Сгенерируй полностью запускаемый самостоятельный HTML5-прототип игры. Ответ на русском: коротко опиши управление, затем выведи ровно один полный HTML-кодовый блок в тройных обратных кавычках с меткой html. Внутри должен быть полноценный HTML-документ с CSS и JavaScript, предпочтительно Canvas 2D; интерфейс адаптируй под телефон и ПК, добавь сенсорное управление, старт/рестарт, понятную цель и игровой цикл. Не используй внешние библиотеки, внешние URL, сетевые запросы, eval или Function. Все ресурсы должны быть встроены в файл. Для слишком большой идеи создай небольшой, но реально играбельный прототип и честно укажи, что это первая версия. Не утверждай, что код запускался или тестировался."});
      const options = {messages, max_tokens:studioMode === "game" ? 3000 : modeSettings[mode].max_tokens, temperature:0.55, top_p:0.9, repetition_penalty:1.05};
      if (hasImages) options.reasoning_effort = "low";
      const result = await env.AI.run(model, options);
      const rawNeurons = result?.usage?.neurons ?? result?.result?.usage?.neurons ?? result?.neurons;
      const callNeurons = Number(rawNeurons);
      const metered = Number.isFinite(callNeurons) && callNeurons >= 0;
      const day = new Date().toISOString().slice(0,10);
      await env.USAGE_DB.prepare("INSERT INTO daily_usage(day,neurons,requests,updated_at) VALUES(?,?,1,CURRENT_TIMESTAMP) ON CONFLICT(day) DO UPDATE SET neurons=neurons+excluded.neurons, requests=requests+1, updated_at=CURRENT_TIMESTAMP").bind(day,metered?callNeurons:0).run();
      const daily = await env.USAGE_DB.prepare("SELECT neurons,requests FROM daily_usage WHERE day=?").bind(day).first();
      let content = result?.choices?.[0]?.message?.content ?? result?.response ?? result?.result?.choices?.[0]?.message?.content ?? result?.result?.response ?? "";
      if (Array.isArray(content)) content = content.map(x => typeof x === "string" ? x : (x?.text || "")).join("\n");
      if (typeof content !== "string" || !content.trim()) {
        return new Response(JSON.stringify({error:"Empty model response",model,detail:"Model returned no readable text",keys:Object.keys(result||{})}), {status:502,headers});
      }
      return new Response(JSON.stringify({
        choices:[{message:{role:"assistant",content:content.trim()}}],
        usage: result?.usage ?? result?.result?.usage ?? {},
        mode,
        quota: {metered,callNeurons:metered?callNeurons:null,trackedNeurons:Number(daily?.neurons||0),requests:Number(daily?.requests||0),allocation:10000,remainingEstimate:metered?Math.max(0,10000-Number(daily?.neurons||0)):null,scope:"PROTOTIP only; other Workers AI projects are not included"}
      }), {headers});
    } catch (e) {
      const errorMessage = String(e?.message || e);
      if (/4006|used up your daily free allocation/i.test(errorMessage)) {
        return new Response(JSON.stringify({
          error:"Бесплатный дневной лимит Cloudflare Workers AI (10 000 нейронов) исчерпан. Попробуй снова после суточного сброса.",
          code:"DAILY_QUOTA_EXCEEDED"
        }), {status:429,headers});
      }
      if (errorMessage.includes("Music search rate limited")) {
        return new Response(JSON.stringify({
          error:"Apple временно ограничил поиск музыки. Подожди немного и попробуй ещё раз.",
          code:"MUSIC_RATE_LIMIT"
        }), {status:429,headers});
      }
      const requestId = request.headers.get("cf-ray") || crypto.randomUUID();
      // Technical diagnostics only: never log prompts, message bodies, or uploaded files.
      console.error("[PROTOTIP] request failed", {
        requestId,
        name: e?.name || "Error",
        message: String(e?.message || e).slice(0,300),
        stack: typeof e?.stack === "string" ? e.stack.slice(0,1200) : undefined
      });
      return new Response(JSON.stringify({
        error:"Не удалось обработать запрос. Попробуй ещё раз.",
        requestId
      }), {status:500,headers});
    }
  }
};