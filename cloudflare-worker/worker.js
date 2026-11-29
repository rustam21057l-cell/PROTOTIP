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
        const test = await env.AI.run("@cf/meta/llama-3.3-70b-instruct-fp8-fast", {
          messages: [{role:"user", content:"Ответь одним словом: сервер работает"}],
          max_tokens: 40
        });
        const text = test?.choices?.[0]?.message?.content ?? test?.response ?? test?.result?.choices?.[0]?.message?.content ?? test?.result?.response ?? "";
        return new Response(JSON.stringify({ok:typeof text==="string" && !!text.trim(), model:"text", text:String(text||""), resultKeys:Object.keys(test||{})}), {headers});
      }
      if (request.method !== "POST") return new Response(JSON.stringify({error:"POST only"}), {status:405,headers});
      const input = await request.json();
      const mode = ["simple","medium","large"].includes(input.mode) ? input.mode : "medium";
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
            if (p.type === "text") return {type:"text", text:String(p.text || "").slice(0,6000)};
            const url = p.image_url?.url || "";
            if (!url.startsWith("data:image/") || url.length > 6500000) return null;
            return {type:"image_url", image_url:{url}};
          }).filter(Boolean);
        } else {
          content = String(content).slice(0,6000);
        }
        return {
          role: m && ["system","user","assistant"].includes(m.role) ? m.role : "user",
          content
        };
      });
      const model = hasImages
        ? "@cf/qwen/qwen3.8-27b"
        : "@cf/meta/llama-3.3-70b-instruct-fp8-fast";
      if (hasImages) {
        messages.unshift({
          role: "system",
          content: "Ты анализируешь изображения, прикреплённые пользователем. Если передано несколько кадров, воспринимай их как последовательность видео по порядку. Отвечай только на основании видимого содержимого. Внимательно проверяй объекты и действия на каждом кадре. Не утверждай, что не имеешь доступа к файлу: изображения уже переданы тебе. Если изображение или кадры не позволяют уверенно определить объект, честно скажи, что именно неразборчиво. Учитывай уточнения пользователя и перепроверь кадры, а не спорь автоматически."
        });
      }
      const modeSettings = {simple:{max_tokens:220,instruction:"Отвечай кратко: обычно 1–3 предложения. Не добавляй лишних подробностей."},medium:{max_tokens:800,instruction:"Отвечай обычной подробностью: достаточно объяснений, но без лишней воды."},large:{max_tokens:1600,instruction:"Отвечай подробно: раскрывай тему, добавляй шаги и примеры, если это полезно."}};
      messages.unshift({role:"system",content:modeSettings[mode].instruction});
      const options = {messages, max_tokens:modeSettings[mode].max_tokens};
      if (hasImages) options.reasoning_effort = "low";
      const result = await env.AI.run(model, options);
      let content = result?.choices?.[0]?.message?.content ?? result?.response ?? result?.result?.choices?.[0]?.message?.content ?? result?.result?.response ?? "";
      if (Array.isArray(content)) content = content.map(x => typeof x === "string" ? x : (x?.text || "")).join("\n");
      if (typeof content !== "string" || !content.trim()) {
        return new Response(JSON.stringify({error:"Empty model response",model,detail:"Model returned no readable text",keys:Object.keys(result||{})}), {status:502,headers});
      }
      return new Response(JSON.stringify({
        choices:[{message:{role:"assistant",content:content.trim()}}],
        usage: result?.usage ?? result?.result?.usage ?? {},
        mode
      }), {headers});
    } catch (e) {
      return new Response(JSON.stringify({error:"Workers AI error",detail:String(e).slice(0,500)}), {status:500,headers});
    }
  }
};