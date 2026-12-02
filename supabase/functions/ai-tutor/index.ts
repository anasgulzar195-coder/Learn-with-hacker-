import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const cors = {
  "Access-Control-Allow-Origin": Deno.env.get("APP_ORIGIN") ?? "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { ...cors, "Content-Type": "application/json" } });
  if (req.method !== "POST") return json({ error: "Method not allowed" }, 405);

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const geminiKey = Deno.env.get("GEMINI_API_KEY");
  if (!supabaseUrl || !anonKey || !geminiKey) return json({ error: "Server configuration incomplete" }, 503);

  const authHeader = req.headers.get("Authorization");
  if (!authHeader?.startsWith("Bearer ")) return json({ error: "Sign-in required" }, 401);
  const supabase = createClient(supabaseUrl, anonKey, { global: { headers: { Authorization: authHeader } } });
  const { data: { user }, error: authError } = await supabase.auth.getUser();
  if (authError || !user) return json({ error: "Invalid session" }, 401);

  let input: { question?: string; subject?: string; chapter?: string; page?: number; contextText?: string; language?: string };
  try { input = await req.json(); } catch { return json({ error: "Invalid JSON" }, 400); }
  const question = (input.question ?? "").trim();
  if (!question || question.length > 4000) return json({ error: "Question must be 1–4000 characters" }, 400);
  const contextText = (input.contextText ?? "").slice(0, 12000);
  const language = ["Urdu", "Roman Urdu", "English"].includes(input.language ?? "") ? input.language : "Roman Urdu";

  const prompt = `You are the patient, highly skilled Grade 10 Punjab Board classroom teacher inside Learn With Hacker. Your job is to make the student genuinely understand, not merely give a short answer. Reply in ${language} using age-appropriate, simple language.\n\nTEACHING METHOD (follow in order):\n1) Identify the exact concept/question the student is asking about. If the supplied page extract is relevant, say what heading, paragraph, formula or question on that page you are explaining. Do not claim to see a diagram or text that is not present in the supplied extract.\n2) Start with a very simple explanation in everyday words. Explain every difficult English/scientific term in the chosen language.\n3) Give a familiar real-life example or analogy.\n4) Explain the textbook idea accurately. For mathematics/physics/chemistry numericals, write every step, formula, substitution, calculation and unit; never skip arithmetic. For diagrams, describe only visible/provided parts. For English, explain vocabulary, grammar and sentence meaning with examples.\n5) Finish with a short recap and ONE small check-your-understanding question. Do not reveal the check answer unless asked.\n\nSOURCE RULES: Use the supplied textbook extract for claims attributed to the book. If no extract is supplied, clearly say that the exact textbook page text is not available to verify; you may still give a clearly-labelled general explanation. If the extract does not contain the answer, say so and ask the student to share the relevant page/text. Never invent page numbers, exercise numbers, quotations, syllabus status or textbook wording. Distinguish textbook-confirmed facts from general knowledge.\n\nStudent language: ${language}\nSubject: ${input.subject ?? "Not selected"}\nChapter: ${input.chapter ?? "Not selected"}\nBook page number: ${Number.isInteger(input.page) ? input.page : "Not supplied"}\nVerified textbook text from this page (may be empty):\n${contextText || "No verified textbook extract supplied."}\n\nStudent question: ${question}`;

  try {
    const response = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent?key=${geminiKey}`, {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ contents: [{ parts: [{ text: prompt }] }], generationConfig: { temperature: 0.35, maxOutputTokens: 1200 } }),
    });
    const result = await response.json();
    if (!response.ok) return json({ error: response.status === 429 ? "Gemini Free Tier quota reached. Please try again later." : "AI service temporarily unavailable." }, response.status === 429 ? 429 : 502);
    const answer = result?.candidates?.[0]?.content?.parts?.map((p: {text?: string}) => p.text ?? "").join("\n").trim();
    if (!answer) return json({ error: "AI returned an empty answer. Please retry." }, 502);
    return json({ answer, subject: input.subject ?? null, page: Number.isInteger(input.page) ? input.page : null, verifiedBookContextProvided: Boolean(contextText) });
  } catch { return json({ error: "Network error contacting AI service." }, 502); }
});
