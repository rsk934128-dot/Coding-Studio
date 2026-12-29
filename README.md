<div align="center">

<img src="app/src/main/res/drawable/launcher_studio_icon_1798541386459.jpg" alt="Coding Studio Logo" width="110" />

# AI Assistant & Coding Studio

**একটি আধুনিক, দ্বিভাষিক (বাংলা ও ইংরেজি) অ্যান্ড্রয়েড AI কোডিং স্টুডিও ও ডেভেলপার অ্যাসিস্ট্যান্ট**

![Platform](https://img.shields.io/badge/Platform-Android-34D399?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-38BDF8?style=for-the-badge&logo=kotlin&logoColor=white)
![Design](https://img.shields.io/badge/Material%203-Edge--to--Edge-6366F1?style=for-the-badge)
![Backend](https://img.shields.io/badge/Firebase-AI%20Logic%20%26%20Firestore-F59E0B?style=for-the-badge&logo=firebase&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0+)-0F172A?style=for-the-badge)

<br />

<img src="app/src/main/res/drawable/readme_app_showcase_1798543833935.jpg" alt="Coding Studio Showcase Banner" width="100%" />

</div>

---

## পরিচিতি (About)

**Coding Studio** (`AI Assistant & Coding Studio`) হলো Kotlin, Jetpack Compose ও Material Design 3 দিয়ে নির্মিত একটি পূর্ণাঙ্গ নেটিভ অ্যান্ড্রয়েড অ্যাপ। এতে **Firebase AI Logic** (App Check সুরক্ষাসহ), **Cloud Firestore** রিয়েল-টাইম সিঙ্ক, **Google Sign-In**, লাইভ ওয়েব প্লেগ্রাউন্ড, ভয়েস ইনপুট (মাইক), টেক্সট-টু-স্পিচ (লেখা পড়ে শোনানো) এবং বাংলাদেশি নাগরিক সেবাসহ একাধিক দরকারি অ্যান্ড্রয়েড প্রোগ্রাম এক জায়গায় যুক্ত করা হয়েছে।

---

## ভিজ্যুয়াল গ্যালারি (Visual Showcase)

<table>
  <tr>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_studio_hero_1798541388362.jpg" alt="AI Coding Studio Workspace" width="100%" />
      <br />
      <sub><b>AI কোডিং ওয়ার্কস্পেস</b> — চ্যাট, সিনট্যাক্স হাইলাইটিং ও লাইভ প্রিভিউ</sub>
    </td>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_auth_banner_1798541387518.jpg" alt="Cloud Sync & Google Sign-In" width="100%" />
      <br />
      <sub><b>নিরাপদ ক্লাউড সিঙ্ক</b> — Google Sign-In ও Firestore ব্যাকআপ</sub>
    </td>
  </tr>
</table>

---

## মূল ফিচারসমূহ (Key Features)

### ১. স্মার্ট AI কোডিং চ্যাট (`Chat`)
- **রিয়েল-টাইম স্ট্রিমিং উত্তর** — `gemini-4-hydrogen` (`ThinkingLevel.LOW`) এবং স্বয়ংক্রিয় `gemini-3.5-flash-lite` ফেইলওভারসহ দ্রুত উত্তর।
- **৩টি AI মোড সুইচার** — `Tutor`, `Architect` এবং `Debugger`।
- **মাইক (Voice Input) ও লেখা শোনা (TTS Reader)** — কোনো অতিরিক্ত বিপজ্জনক পারমিশন ছাড়াই অ্যান্ড্রয়েডের নিজস্ব স্পিচ রিকগনিশন ও বাংলা/ইংরেজি অটো-ডিটেক্ট রিডার।
- **মাল্টিমোডাল সাপোর্ট** — জিরো-পারমিশন Photo Picker দিয়ে স্ক্রিনশট বা কোডের ছবি পাঠিয়ে বিশ্লেষণ।
- **সিনট্যাক্স হাইলাইটিং ও অ্যাকশন** — লাইন নাম্বারসহ কোড ব্লক, `Copy`, `Share`, `Regenerate`, `Stop`, `Save to Snippets` এবং `Run in Playground`।
- **সার্চযোগ্য চ্যাট হিস্ট্রি ও Markdown এক্সপোর্ট** — ক্লাউডে সংরক্ষিত পুরোনো চ্যাট খোঁজা, রিনেম, ডিলিট ও `.md` ফাইলে এক্সপোর্ট।

### ২. লাইভ HTML / CSS / JS প্লেগ্রাউন্ড (`Play`)
- স্যান্ডবক্সড `WebView` লাইভ প্রিভিউ ও জাভাস্ক্রিপ্ট কনসোল লগ ভিউয়ার।
- রেডি টেমপ্লেট: **Neon Counter**, **Todo App**, **Safe Calculator**, **Portfolio Card**।
- **Auto-run** টগল (টাইপ করার সাথে সাথে প্রিভিউ আপডেট)।
- কনসোল এরর হলে সরাসরি **Fix with AI** বাটন।
- স্ট্যান্ডঅ্যালোন `.html` ফাইল হিসেবে এক্সপোর্ট ও শেয়ার।

### ৩. AI অ্যারেনা — কুইজ ও কোডিং চ্যালেঞ্জ (`Arena`)
- যেকোনো টপিক ও ডিফিকাল্টি লেভেলে AI-তৈরিকৃত **৫ প্রশ্নের ইন্টারঅ্যাক্টিভ কুইজ**।
- স্ট্রাকচার্ড JSON আউটপুটে **কোডিং চ্যালেঞ্জ** ও AI-ভিত্তিক সমাধান মূল্যায়ন।

### ৪. ৬-ধাপের বিল্ড গাইড (`Guide`)
- নিজস্ব AI অ্যাসিস্ট্যান্ট প্রজেক্ট তৈরির সম্পূর্ণ দ্বিভাষিক (বাংলা ও ইংরেজি) স্টেপ-বাই-স্টেপ গাইড।
- প্রতিটি ধাপে প্রোগ্রেস ট্র্যাকিং ও ক্লাউড-সিঙ্কড ব্যক্তিগত নোট লেখার সুবিধা।

### ৫. কোড স্নিপেট লাইব্রেরি (`Code`)
- তৈরি, এডিট, ডুপ্লিকেট, ফেভারিট এবং সর্টিং (`Newest`, `Favorites`, `A-Z`)।
- ওয়ান-ট্যাপ AI অ্যাকশন: **Explain**, **Optimize** এবং **Convert Language**।
- ফরম্যাটেড স্নিপেট কার্ড শেয়ার ও সরাসরি প্লেগ্রাউন্ডে রান করা।

### ৬. অ্যান্ড্রয়েড প্রোগ্রাম হাব (`Apps / Programs`)
- **বাংলাদেশ নাগরিক সেবা** — ১৯টি জরুরি হেল্পলাইন (এক ট্যাপে ডায়াল) ও ৬টি সরকারি পোর্টাল।
- **ইমেইল কম্পোজার** — ৪টি দ্বিভাষিক টেমপ্লেট, AI পলিশ ও সরাসরি `mailto:` সাপোর্ট।
- **মিনি ব্রাউজার** — বুকমার্ক ও সার্চবারসহ ইন-অ্যাপ ব্রাউজার।
- **ভয়েস ও TTS স্টুডিও** — স্পিচ স্পিড ও পিচ কন্ট্রোলসহ টেক্সট রিডার।
- **স্টুডিও অ্যানালিটিক্স ও ফাউন্ডার স্মার্ট ID কার্ড** — রিয়েল Jetpack Compose `Canvas` চার্ট।

### ৭. পার্সোনালাইজেশন ও অ্যাডাপ্টিভ UI (`Studio`)
- **বাংলা / English** তাৎক্ষণিক ভাষা পরিবর্তন।
- ডার্ক/লাইট/সিস্টেম থিম ও কোড ফন্ট সাইজ স্লাইডার।
- মোবাইল, ফোল্ডেবল ও ট্যাবলেটের জন্য অ্যাডাপ্টিভ লেআউট (`NavigationBar` ও `NavigationRail`)।

---

## টেক-স্ট্যাক (Tech Stack)

| স্তর | প্রযুক্তি |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Architecture** | MVVM + StateFlow + Coroutines |
| **AI Engine** | Firebase AI Logic (`Firebase.ai` — `gemini-4-hydrogen` / `gemini-3.5-flash-lite`) |
| **Security** | Firebase App Check (`Debug` / `reCAPTCHA Enterprise`) |
| **Auth** | Firebase Authentication + Google Sign-In (`CredentialManager`) |
| **Database** | Cloud Firestore (Real-time Snapshots + Zero-Trust Rules) |
| **Local Prefs** | Jetpack DataStore Preferences |
| **Images** | Coil Compose |
| **Voice & TTS** | Native Android `TextToSpeech` + `RecognizerIntent` (Zero-Permission) |
| **Build Config** | Gradle Kotlin DSL (`compileSdk 37`, `targetSdk 37`, `minSdk 24`) |

---

## প্রজেক্ট স্ট্রাকচার (Project Structure)

```text
CodingStudio/
├── README.md
├── firestore.rules
├── firebase-blueprint.json
└── app/
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── drawable/          # অ্যাপ ব্যানার, এমব্লেম ও ভেক্টর আইকন
        │   ├── font/              # লোকাল ফন্ট (Hind Siliguri, Space Grotesk, JetBrains Mono)
        │   └── values/            # স্ট্রিং ও থিম রিসোর্স
        └── java/com/example/
            ├── MainActivity.kt
            ├── core/              # AppCheckInit, SpeechHelper, AuthHelper, PreferencesManager, AppStrings
            ├── data/              # AiAssistantRepository, StudioRepository, ArenaAiService, Models
            └── ui/
                ├── StudioViewModel.kt
                ├── ArenaViewModel.kt
                ├── components/    # MarkdownCodeRenderer, SyntaxHighlighter
                ├── theme/         # Color, Type, Theme
                └── screens/       # Chat, Playground, Arena, Guide, Snippets, Studio, Auth & programs/
```

---

## শুরু করার নির্দেশনা (Getting Started)

1. **রিপোজিটরি ক্লোন করুন:**
   ```bash
   git clone <your-repo-url>
   cd <project-folder>
   ```
2. **Android Studio-তে খুলুন** এবং Gradle Sync সম্পন্ন করুন।
3. **Firebase কনফিগারেশন:**
   - `app/google-services.json` এবং `app/src/main/res/values/firebase_applet_config.xml` ফাইলে আপনার Firebase প্রজেক্টের তথ্য থাকা নিশ্চিত করুন।
   - এই অ্যাপে কোনো ম্যানুয়াল `GEMINI_API_KEY` প্রয়োজন নেই — সকল AI কল **Firebase AI Logic** এবং **App Check**-এর মাধ্যমে নিরাপদে পরিচালিত হয়।
   - ফিজিক্যাল ফোনে `Debug` বিল্ড চালালে Logcat থেকে পাওয়া App Check debug token আপনার Firebase Console → App Check-এ যুক্ত করুন।
4. **বিল্ড ও রান করুন:**
   ```bash
   ./gradlew :app:assembleDebug
   ```

> **নিরাপত্তা নোট:** `keystore`, API সিক্রেট বা প্রাইভেট ক্রেডেনশিয়াল কখনোই পাবলিক রিপোজিটরিতে কমিট করবেন না।

---

## GitHub থেকে APK রিলিজ (Automated APK Release)

এই প্রজেক্টে `.github/workflows/release-apk.yml` যুক্ত করা আছে, যা স্বয়ংক্রিয়ভাবে **Android APK** ও **SHA-256 চেকসাম** তৈরি করে **GitHub Releases**-এ প্রকাশ করে।

### পদ্ধতি ১ — ১ ক্লিকে ম্যানুয়াল রিলিজ
1. GitHub রিপোজিটরির **Actions** ট্যাবে যান।
2. বাম পাশ থেকে **Release Android APK** নির্বাচন করুন।
3. **Run workflow** চাপুন (ইচ্ছামতো ট্যাগ যেমন `v1.0.0` দিন) — বিল্ড শেষ হলেই **Releases** পেজে ডাউনলোডযোগ্য `.apk` চলে আসবে।

### পদ্ধতি ২ — Git Tag দিয়ে অটো রিলিজ
```bash
git tag v1.0.0
git push origin v1.0.0
```

### সাইনড Release APK-এর জন্য ঐচ্ছিক GitHub Secrets
*(কোনো সিক্রেট না দিলেও `auto` মোডে `debug.keystore.base64` ব্যবহার করে Firebase-ম্যাচড **Debug APK** রিলিজ হবে।)*

GitHub → **Settings → Secrets and variables → Actions → New repository secret**:

| Secret Name | বিবরণ |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | আপনার আপলোড কীস্টোর (`alias: upload`) ফাইলের Base64 টেক্সট (`base64 -w0 my-upload-key.jks`) |
| `STORE_PASSWORD` | কীস্টোরের পাসওয়ার্ড |
| `KEY_PASSWORD` | কী (`upload` alias)-এর পাসওয়ার্ড |
| `GOOGLE_SERVICES_JSON` | **প্রয়োজনীয় (যদি রিপোতে না থাকে):** `app/google-services.json` ফাইলের পুরো JSON লেখাটি সরাসরি পেস্ট করুন |
| `GOOGLE_SERVICES_JSON_BASE64` | *(বিকল্প)* `app/google-services.json` ফাইলের Base64 টেক্সট |

---

## প্রতিষ্ঠাতা ও আর্কিটেক্ট (Creator & Architect)

<div align="center">

<img src="app/src/main/res/drawable/img_creator_emblem_1798541388887.jpg" alt="Creator Emblem" width="120" />

### **শেখ ফরিদ (Sheikh Farid)**
*Founder & Chief Software Architect — AI Assistant & Coding Studio*  
সিরাজগঞ্জ, বাংলাদেশ (Sirajganj, Bangladesh)

---

<sub>Built with Kotlin, Jetpack Compose, Material 3 & Firebase AI Logic</sub>

</div>
