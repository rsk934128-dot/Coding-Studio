package com.example.data

object GuideCatalog {
    val steps: List<GuideStep> = listOf(
        GuideStep(
            stepKey = "step_1_stack",
            stepNumberBn = "০১",
            stepNumberEn = "01",
            titleBn = "টেক-স্ট্যাক নির্বাচন",
            titleEn = "Tech Stack Selection",
            subtitleBn = "আধুনিক ও স্কেলেবল আর্কিটেকচার বাছাই",
            subtitleEn = "Choosing a modern, scalable architecture",
            summaryBn = "রিয়েল-টাইম AI অ্যাসিস্ট্যান্ট অ্যাপের জন্য দ্রুত, রক্ষণাবেক্ষণযোগ্য এবং ক্রস-প্ল্যাটফর্ম স্ট্যাক নির্বাচন করুন।",
            summaryEn = "Pick a fast, maintainable, cross-platform stack built for real-time AI assistant apps.",
            highlightsBn = listOf(
                "Frontend (Web): React.js / Next.js + Tailwind CSS",
                "Mobile App: Kotlin + Jetpack Compose অথবা Flutter",
                "Backend: Python (FastAPI) অথবা Node.js (Express)",
                "AI Engine: Google GenAI SDK / Firebase AI Logic"
            ),
            highlightsEn = listOf(
                "Frontend (Web): React.js / Next.js + Tailwind CSS",
                "Mobile App: Kotlin + Jetpack Compose or Flutter",
                "Backend: Python (FastAPI) or Node.js (Express)",
                "AI Engine: Google GenAI SDK / Firebase AI Logic"
            ),
            codeLanguage = "json",
            codeSample = """
{
  "studio": "AI Assistant & Coding Studio",
  "architect": "Sheikh Farid (Sirajganj, Bangladesh)",
  "frontend": ["React", "Next.js", "Jetpack Compose"],
  "backend": ["FastAPI", "Node.js Express"],
  "ai_engine": "Gemini via Firebase AI Logic",
  "database": "Firestore / MongoDB / PostgreSQL"
}
            """.trimIndent(),
            aiPromptSuggestionBn = "আমার একটি ফুল-স্ট্যাক AI অ্যাসিস্ট্যান্ট অ্যাপের জন্য Next.js + FastAPI নাকি Kotlin Compose + Firebase ভালো হবে? তুলনামূলক বিশ্লেষণ দাও।",
            aiPromptSuggestionEn = "For a full-stack AI assistant app, should I choose Next.js + FastAPI or Kotlin Compose + Firebase? Compare the trade-offs."
        ),
        GuideStep(
            stepKey = "step_2_backend",
            stepNumberBn = "০২",
            stepNumberEn = "02",
            titleBn = "ব্যাকএন্ড ও Gemini ইন্টিগ্রেশন",
            titleEn = "Backend & Gemini Integration",
            subtitleBn = "নিরাপদ চ্যাট এন্ডপয়েন্ট ও স্ট্রিমিং API",
            subtitleEn = "Secure chat endpoints and streaming APIs",
            summaryBn = "সার্ভার-সাইডে API কী নিরাপদে রেখে বা মোবাইল অ্যাপে Firebase AI Logic + App Check ব্যবহার করে স্ট্রিমিং রেসপন্স চালু করুন।",
            summaryEn = "Keep API keys safely server-side or use Firebase AI Logic with App Check on mobile for low-latency streaming replies.",
            highlightsBn = listOf(
                "ক্লায়েন্ট কোডে কখনোই হার্ডকোড করা API কী রাখবেন না",
                "স্ট্রিমিং রেসপন্স ব্যবহার করলে প্রথম উত্তর দ্রুত দেখা যায়",
                "Rate limiting ও স্পষ্ট এরর হ্যান্ডলিং যোগ করুন"
            ),
            highlightsEn = listOf(
                "Never hardcode API keys inside client code",
                "Use streaming responses to reduce time-to-first-token",
                "Add rate limiting and clear error handling"
            ),
            codeLanguage = "python",
            codeSample = """
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from google import genai
import os

app = FastAPI(title="Coding Studio API")
client = genai.Client(api_key=os.environ["GEMINI_API_KEY"])

class ChatRequest(BaseModel):
    prompt: str

@app.post("/chat")
async def chat_with_ai(body: ChatRequest):
    if not body.prompt.strip():
        raise HTTPException(status_code=400, detail="Prompt is required")
    response = client.models.generate_content(
        model="gemini-3.8-flash",
        contents=body.prompt,
    )
    return {"response": response.text}
            """.trimIndent(),
            aiPromptSuggestionBn = "Python FastAPI তে Gemini স্ট্রিমিং রেসপন্স (Server-Sent Events / SSE) কীভাবে ইমপ্লিমেন্ট করব? পূর্ণাঙ্গ কোড দাও।",
            aiPromptSuggestionEn = "How do I implement Gemini streaming responses with Server-Sent Events (SSE) in Python FastAPI? Provide complete code."
        ),
        GuideStep(
            stepKey = "step_3_chat_ui",
            stepNumberBn = "০৩",
            stepNumberEn = "03",
            titleBn = "ফ্রন্টএন্ড চ্যাট ও Markdown UI",
            titleEn = "Frontend Chat & Markdown UI",
            subtitleBn = "কোড ব্লক, কপি বাটন ও স্মুথ স্ক্রলিং",
            subtitleEn = "Code blocks, copy actions, and smooth scrolling",
            summaryBn = "ইউজার যেন কোড সহজে পড়তে, কপি করতে এবং সংরক্ষণ করতে পারে সেজন্য আলাদা কোড ব্লক রেন্ডারার তৈরি করুন।",
            summaryEn = "Build a dedicated code block renderer so users can read, copy, preview, and save code effortlessly.",
            highlightsBn = listOf(
                "User ও AI মেসেজের স্পষ্ট ভিজ্যুয়াল পার্থক্য রাখুন",
                "কোড ব্লকে ভাষা ব্যাজ ও One-tap Copy বাটন দিন",
                "অটো-স্ক্রল ও টাইপিং/স্ট্রিমিং ইন্ডিকেটর যুক্ত করুন"
            ),
            highlightsEn = listOf(
                "Maintain clear visual contrast between User and AI messages",
                "Include language badges and one-tap Copy buttons on code blocks",
                "Add auto-scroll and streaming progress indicators"
            ),
            codeLanguage = "typescript",
            codeSample = """
import React, { useState } from "react";

export function ChatComposer({ onSend, busy }: { onSend: (t: string) => void; busy: boolean }) {
  const [text, setText] = useState("");

  const submit = () => {
    if (!text.trim() || busy) return;
    onSend(text.trim());
    setText("");
  };

  return (
    <div className="flex gap-2 rounded-2xl border border-slate-700 bg-slate-900 p-2">
      <input
        value={text}
        onChange={(e) => setText(e.target.value)}
        placeholder="Ask a coding question..."
        className="flex-1 bg-transparent px-3 text-slate-100 outline-none"
      />
      <button onClick={submit} disabled={busy} className="rounded-xl bg-cyan-500 px-4 py-2 text-slate-950 font-semibold">
        Send
      </button>
    </div>
  );
}
            """.trimIndent(),
            aiPromptSuggestionBn = "React + Tailwind CSS এ react-markdown ব্যবহার করে সিনট্যাক্স হাইলাইটিং ও Copy বাটনসহ চ্যাট বাবল কম্পোনেন্ট লিখে দাও।",
            aiPromptSuggestionEn = "Write a React + Tailwind CSS chat bubble component using react-markdown with syntax highlighting and a Copy button."
        ),
        GuideStep(
            stepKey = "step_4_sandbox",
            stepNumberBn = "০৪",
            stepNumberEn = "04",
            titleBn = "কোড এক্সিকিউশন স্যান্ডবক্স",
            titleEn = "Code Execution Sandbox",
            subtitleBn = "Docker আইসোলেশন ও নিরাপত্তা সীমা",
            subtitleEn = "Docker isolation and security limits",
            summaryBn = "ইউজারের লেখা কোড নিরাপদে রান করতে হলে মেমোরি, CPU এবং নেটওয়ার্ক সীমিত করে ডকারাইজড স্যান্ডবক্স তৈরি করুন।",
            summaryEn = "Run untrusted code safely inside Dockerized sandboxes with strict memory, CPU, PID, and network limits.",
            highlightsBn = listOf(
                "নেটওয়ার্ক বন্ধ (--network none) ও non-root ইউজার ব্যবহার করুন",
                "সময়সীমা (timeout) ও মেমোরি লিমিট (--memory 128m) নির্ধারণ করুন",
                "কাজ শেষে কন্টেইনার স্বয়ংক্রিয়ভাবে মুছে ফেলুন (--rm)"
            ),
            highlightsEn = listOf(
                "Disable network (--network none) and run as a non-root user",
                "Enforce timeouts and memory caps (--memory 128m)",
                "Automatically clean up containers after execution (--rm)"
            ),
            codeLanguage = "bash",
            codeSample = """
docker run --rm \
  --network none \
  --memory="128m" \
  --cpus="0.5" \
  --pids-limit=64 \
  --read-only \
  python:3.12-alpine python -c "print('Hello from Sandbox!')"
            """.trimIndent(),
            aiPromptSuggestionBn = "নিরাপদ কোড রানার স্যান্ডবক্সের জন্য Docker Security Best Practices এবং Python দিয়ে সাবপ্রসেস টাইমআউট হ্যান্ডলিং দেখাও।",
            aiPromptSuggestionEn = "Show Docker security best practices for a code execution sandbox and subprocess timeout handling in Python."
        ),
        GuideStep(
            stepKey = "step_5_sync",
            stepNumberBn = "০৫",
            stepNumberEn = "05",
            titleBn = "চ্যাট হিস্ট্রি ও ক্লাউড সিঙ্ক",
            titleEn = "Chat History & Cloud Sync",
            subtitleBn = "রিয়েল-টাইম সেভ ও ইউজার আইসোলেশন",
            subtitleEn = "Real-time persistence and per-user isolation",
            summaryBn = "Firestore অথবা PostgreSQL/MongoDB ব্যবহার করে চ্যাট সেশন, কোড স্নিপেট এবং প্রজেক্ট প্রোগ্রেস সব ডিভাইসে সিঙ্ক রাখুন।",
            summaryEn = "Sync chat sessions, code snippets, and guide progress across devices using Firestore, PostgreSQL, or MongoDB.",
            highlightsBn = listOf(
                "প্রতিটি ইউজারের ডাটা আলাদা path এ (/users/{uid}/...) রাখুন",
                "Security Rules দিয়ে অননুমোদিত অ্যাক্সেস সম্পূর্ণ বন্ধ রাখুন",
                "Server timestamp ব্যবহার করে নির্ভুল সময় সংরক্ষণ করুন"
            ),
            highlightsEn = listOf(
                "Scope user data under isolated paths (/users/{uid}/...)",
                "Block unauthorized access completely with strict Security Rules",
                "Use server timestamps for accurate cross-device ordering"
            ),
            codeLanguage = "kotlin",
            codeSample = """
suspend fun saveSnippet(title: String, language: String, code: String): Result<Unit> {
    val uid = Firebase.auth.currentUser?.uid
        ?: return Result.failure(IllegalStateException("Sign in required"))
    val docRef = db.collection("users").document(uid)
        .collection("snippets").document()
    val payload = mapOf(
        "userId" to uid,
        "title" to title.trim(),
        "language" to language.lowercase(),
        "code" to code,
        "favorite" to false,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
    docRef.set(payload).await()
    return Result.success(Unit)
}
            """.trimIndent(),
            aiPromptSuggestionBn = "Firestore Security Rules এ প্রতি-ইউজার আইসোলেশন ও ফিল্ড ভ্যালিডেশন লেখার সবচেয়ে নিরাপদ প্যাটার্ন উদাহরণসহ বোঝাও।",
            aiPromptSuggestionEn = "Explain the safest pattern for per-user isolation and field validation in Firestore Security Rules with examples."
        ),
        GuideStep(
            stepKey = "step_6_pwa",
            stepNumberBn = "০৬",
            stepNumberEn = "06",
            titleBn = "অফলাইন-ফার্স্ট ও PWA অভিজ্ঞতা",
            titleEn = "Offline-First & PWA Experience",
            subtitleBn = "যেকোনো ডিভাইসে দ্রুত লোডিং ও ক্যাশিং",
            subtitleEn = "Fast loading and resilient caching on any device",
            summaryBn = "ওয়েব অ্যাপে PWA (Service Worker + Manifest) এবং অ্যান্ড্রয়েডে লোকাল ক্যাশ ও DataStore ব্যবহার করে অফলাইন-রেডি অ্যাপ তৈরি করুন।",
            summaryEn = "Combine PWA (Service Worker + Manifest) on web and local caching + DataStore on Android for offline readiness.",
            highlightsBn = listOf(
                "manifest.json এ নাম, থিম রঙ ও আইকন যোগ করুন",
                "Service Worker দিয়ে স্ট্যাটিক অ্যাসেট ক্যাশ করুন",
                "নেটওয়ার্ক না থাকলেও সেভ করা গাইড ও স্নিপেট দেখাতে থাকুন"
            ),
            highlightsEn = listOf(
                "Configure name, theme color, and icons in manifest.json",
                "Cache static assets cleanly with a Service Worker",
                "Keep saved guides and snippets readable offline"
            ),
            codeLanguage = "json",
            codeSample = """
{
  "name": "AI Assistant & Coding Studio",
  "short_name": "Coding Studio",
  "start_url": "/",
  "display": "standalone",
  "background_color": "#0B1220",
  "theme_color": "#22D3EE"
}
            """.trimIndent(),
            aiPromptSuggestionBn = "Next.js অথবা React Vite প্রজেক্টে Workbox দিয়ে একটি অফলাইন-ফার্স্ট Service Worker কীভাবে যুক্ত করব?",
            aiPromptSuggestionEn = "How do I add an offline-first Service Worker using Workbox in a Next.js or React Vite project?"
        )
    )
}
