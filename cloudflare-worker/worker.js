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
      const messages = input.messages.map(m => ({
        role: m && ["system","user","assistant"].includes(m.role) ? m.role : "user",
        content: String((m && m.content) || "").slice(0,6000)
      }));
      const result = await env.AI.run("@cf/meta/llama-3.3-70b-instruct-fp8-fast", {
        messages,
        max_tokens: 900
      });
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