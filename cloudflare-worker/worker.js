export default {
  async fetch(request, env) {
    const headers = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Content-Type": "application/json"
    };
    if (request.method === "OPTIONS") return new Response(null, {headers});
    if (request.method !== "POST") return new Response(JSON.stringify({error:"POST only"}), {status:405,headers});
    try {
      const input = await request.json();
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
        ? "@cf/meta/llama-3.2-11b-vision-instruct"
        : "@cf/meta/llama-3.3-70b-instruct-fp8-fast";
      const result = await env.AI.run(model, {messages, max_tokens: 900});
      const content = result.response || result.result?.response || "";
      return new Response(JSON.stringify({
        choices:[{message:{role:"assistant",content}}],
        usage: result.usage || {}
      }), {headers});
    } catch (e) {
      return new Response(JSON.stringify({error:"Workers AI error", detail:String(e).slice(0,500)}), {status:500,headers});
    }
  }
};
