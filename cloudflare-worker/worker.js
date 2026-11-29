export default {
  async fetch(request, env) {
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Content-Type": "application/json"
    };
    if (request.method === "OPTIONS") return new Response(null, { headers: cors });
    if (request.method !== "POST") return new Response(JSON.stringify({ error: "POST only" }), { status: 405, headers: cors });
    if (!env.GROQ_API_KEY) return new Response(JSON.stringify({ error: "Server key is not configured" }), { status: 500, headers: cors });
    try {
      const input = await request.json();
      if (!Array.isArray(input.messages) || input.messages.length < 1 || input.messages.length > 30) {
        return new Response(JSON.stringify({ error: "Invalid messages" }), { status: 400, headers: cors });
      }
      const messages = input.messages.map(m => {
        const role = m && (m.role === "assistant" ? "assistant" : "user");
        const content = String((m && m.content) || "").slice(0, 8000);
        return { role, content };
      });
      const upstream = await fetch("https://api.groq.com/openai/v1/chat/completions", {
        method: "POST",
        headers: {
          "Authorization": "Bearer " + env.GROQ_API_KEY,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          model: "openai/gpt-oss-20b",
          messages,
          max_tokens: 1200
        })
      });
      const body = await upstream.text();
      return new Response(body, { status: upstream.status, headers: cors });
    } catch (e) {
      return new Response(JSON.stringify({ error: "Bad request" }), { status: 400, headers: cors });
    }
  }
};
