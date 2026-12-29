package com.example.data

enum class ServiceCategory(val labelBn: String, val labelEn: String) {
    ALL("সব", "All"),
    EMERGENCY("জরুরি", "Emergency"),
    HEALTH("স্বাস্থ্য", "Health"),
    GOVT("সরকারি", "Govt"),
    WOMEN_CHILD("নারী ও শিশু", "Women & Child"),
    POLICE("পুলিশ", "Police"),
    BLOOD("রক্ত", "Blood"),
    TELECOM("টেলিকম", "Telecom")
}

data class EmergencyHelpline(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val number: String,
    val category: ServiceCategory,
    val descBn: String,
    val descEn: String,
    val tollFree: Boolean,
    val hoursBn: String,
    val hoursEn: String
)

data class OfficialPortal(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val categoryBn: String,
    val categoryEn: String,
    val url: String
)

data class QuickAppShortcut(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val url: String
)

object CitizenServicesData {
    val helplines: List<EmergencyHelpline> = listOf(
        EmergencyHelpline(
            id = "c-999",
            nameBn = "জাতীয় জরুরি সেবা",
            nameEn = "National Emergency Service",
            number = "999",
            category = ServiceCategory.EMERGENCY,
            descBn = "পুলিশ, অ্যাম্বুলেন্স ও ফায়ার সার্ভিসের জন্য ২৪/৭ সম্পূর্ণ ফ্রি কল।",
            descEn = "24/7 toll-free call for Police, Ambulance, and Fire Service.",
            tollFree = true,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-333",
            nameBn = "সরকারি তথ্য ও নাগরিক সেবা",
            nameEn = "Citizen Info & Services",
            number = "333",
            category = ServiceCategory.GOVT,
            descBn = "সরকারি দপ্তর, ভাতা, জন্ম নিবন্ধন ও নাগরিক তথ্যের জন্য কল সেন্টার।",
            descEn = "Information on government offices, allowances, and birth registration.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-109",
            nameBn = "নারী ও শিশু নির্যাতন প্রতিরোধ",
            nameEn = "Women & Child Helpline",
            number = "109",
            category = ServiceCategory.WOMEN_CHILD,
            descBn = "নারী বা শিশু নির্যাতন ও বাল্যবিয়ে প্রতিরোধে ফ্রি হেল্পলাইন।",
            descEn = "Toll-free helpline preventing abuse and child marriage.",
            tollFree = true,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-1098",
            nameBn = "চাইল্ড হেল্পলাইন",
            nameEn = "Child Protection Helpline",
            number = "1098",
            category = ServiceCategory.WOMEN_CHILD,
            descBn = "বিপদাপন্ন শিশুর সুরক্ষা ও পরামর্শের জন্য ফ্রি সেবা।",
            descEn = "Toll-free protection and guidance for children in need.",
            tollFree = true,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-106",
            nameBn = "দুদক অভিযোগ হটলাইন",
            nameEn = "Anti-Corruption Hotline",
            number = "106",
            category = ServiceCategory.GOVT,
            descBn = "ঘুষ বা দুর্নীতির অভিযোগ জানাতে দুর্নীতি দমন কমিশনের ফ্রি কল।",
            descEn = "Report bribery or corruption directly to ACC (toll-free).",
            tollFree = true,
            hoursBn = "সকাল ৯টা – বিকাল ৫টা",
            hoursEn = "9 AM – 5 PM"
        ),
        EmergencyHelpline(
            id = "c-16122",
            nameBn = "নাগরিক ভূমি সেবা হেল্পডেস্ক",
            nameEn = "Citizen Land Services",
            number = "16122",
            category = ServiceCategory.GOVT,
            descBn = "খতিয়ান, নামজারি ও অনলাইন ভূমি কর সংক্রান্ত সহায়তা।",
            descEn = "Support for e-Mutation, Khatian, and online land tax.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-16263",
            nameBn = "স্বাস্থ্য বাতায়ন",
            nameEn = "Health Helpline (Shastho Batayon)",
            number = "16263",
            category = ServiceCategory.HEALTH,
            descBn = "২৪ ঘণ্টা ডাক্তারের পরামর্শ ও সরকারি হাসপাতাল তথ্য।",
            descEn = "24/7 doctor consultation and public hospital info.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-16430",
            nameBn = "জাতীয় আইনগত সহায়তা",
            nameEn = "National Legal Aid",
            number = "16430",
            category = ServiceCategory.GOVT,
            descBn = "বিনামূল্যে আইনি পরামর্শ ও সরকারি আইন সহায়তা।",
            descEn = "Free legal guidance and representation services.",
            tollFree = true,
            hoursBn = "অফিস সময়",
            hoursEn = "Office hours"
        ),
        EmergencyHelpline(
            id = "c-105",
            nameBn = "জাতীয় পরিচয়পত্র (NID) হেল্পলাইন",
            nameEn = "NID Wing Helpline",
            number = "105",
            category = ServiceCategory.GOVT,
            descBn = "NID সংশোধন, নতুন ভোটার নিবন্ধন ও কার্ড তথ্য।",
            descEn = "Support for NID corrections and voter registration.",
            tollFree = false,
            hoursBn = "সকাল ৯টা – বিকাল ৫টা",
            hoursEn = "9 AM – 5 PM"
        ),
        EmergencyHelpline(
            id = "c-16445",
            nameBn = "বিআরটিএ হেল্পডেস্ক",
            nameEn = "BRTA Helpdesk",
            number = "16445",
            category = ServiceCategory.GOVT,
            descBn = "ড্রাইভিং লাইসেন্স, ফিটনেস ও গাড়ি নিবন্ধন তথ্য।",
            descEn = "Driving license, fitness, and vehicle registration help.",
            tollFree = false,
            hoursBn = "অফিস সময়",
            hoursEn = "Office hours"
        ),
        EmergencyHelpline(
            id = "c-16256",
            nameBn = "ই-পাসপোর্ট হেল্পলাইন",
            nameEn = "e-Passport Helpline",
            number = "16256",
            category = ServiceCategory.GOVT,
            descBn = "পাসপোর্ট আবেদন, স্ট্যাটাস ও ডেলিভারি সহায়তা।",
            descEn = "Passport application, status check, and delivery support.",
            tollFree = false,
            hoursBn = "অফিস সময়",
            hoursEn = "Office hours"
        ),
        EmergencyHelpline(
            id = "c-16123",
            nameBn = "কৃষি কল সেন্টার",
            nameEn = "Agriculture Call Center",
            number = "16123",
            category = ServiceCategory.GOVT,
            descBn = "কৃষি, মৎস্য ও প্রাণিসম্পদ বিশেষজ্ঞ পরামর্শ।",
            descEn = "Advice for farming, fisheries, and livestock.",
            tollFree = false,
            hoursBn = "সকাল ৭টা – রাত ৯টা",
            hoursEn = "7 AM – 9 PM"
        ),
        EmergencyHelpline(
            id = "c-1090",
            nameBn = "দুর্যোগ ও আবহাওয়া সতর্কতা",
            nameEn = "Disaster & Weather Alert",
            number = "1090",
            category = ServiceCategory.EMERGENCY,
            descBn = "ঘূর্ণিঝড়, বন্যা ও আবহাওয়ার আগাম সতর্কবার্তা (ফ্রি)।",
            descEn = "Toll-free cyclone, flood, and weather early warnings.",
            tollFree = true,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-fire-hq",
            nameBn = "ফায়ার সার্ভিস সদরদপ্তর",
            nameEn = "Fire Service HQ Control Room",
            number = "02223355555",
            category = ServiceCategory.EMERGENCY,
            descBn = "ফায়ার সার্ভিস অ্যান্ড সিভিল ডিফেন্স সেন্ট্রাল কন্ট্রোল রুম।",
            descEn = "Central control room for Fire Service & Civil Defence.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-cyber-police",
            nameBn = "সাইবার পুলিশ সেন্টার (CID)",
            nameEn = "Cyber Police Center (CID)",
            number = "01769691522",
            category = ServiceCategory.POLICE,
            descBn = "অনলাইন প্রতারণা, হ্যাকিং ও সাইবার অপরাধে অভিযোগ।",
            descEn = "Report online fraud, hacking, and cyber crime.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-red-crescent",
            nameBn = "রেড ক্রিসেন্ট রক্ত কেন্দ্র",
            nameEn = "Red Crescent Blood Center",
            number = "029116563",
            category = ServiceCategory.BLOOD,
            descBn = "জরুরি রক্তের প্রয়োজনে বাংলাদেশ রেড ক্রিসেন্ট সোসাইটি।",
            descEn = "Emergency blood supply from Bangladesh Red Crescent.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-quantum-blood",
            nameBn = "কোয়ান্টাম ল্যাব ও ব্লাড ব্যাংক",
            nameEn = "Quantum Blood Lab",
            number = "01714010869",
            category = ServiceCategory.BLOOD,
            descBn = "জরুরি রক্ত সংগ্রহ ও প্লাজমা সহায়তা।",
            descEn = "Emergency blood and plasma assistance.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-gp-help",
            nameBn = "গ্রামীণফোন কাস্টমার কেয়ার",
            nameEn = "Grameenphone Care",
            number = "121",
            category = ServiceCategory.TELECOM,
            descBn = "গ্রামীণফোন সিম, ইন্টারনেট ও ব্যালেন্স সহায়তা।",
            descEn = "SIM, internet, and balance support for GP.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        ),
        EmergencyHelpline(
            id = "c-robi-help",
            nameBn = "রবি / এয়ারটেল কেয়ার",
            nameEn = "Robi / Airtel Care",
            number = "123",
            category = ServiceCategory.TELECOM,
            descBn = "রবি ও এয়ারটেল কাস্টমার কেয়ার হটলাইন।",
            descEn = "Customer service for Robi and Airtel.",
            tollFree = false,
            hoursBn = "২৪ ঘণ্টা",
            hoursEn = "24/7"
        )
    )

    val portals: List<OfficialPortal> = listOf(
        OfficialPortal("mygov", "মাইগভ (MyGov)", "MyGov Bangladesh", "সরকারি সেবা", "Central Govt", "https://www.mygov.bd"),
        OfficialPortal("nid", "এনআইডি সার্ভিস পোর্টাল", "NID Service Portal", "পরিচয়পত্র", "Identity", "https://services.nidw.gov.bd"),
        OfficialPortal("epassport", "ই-পাসপোর্ট পোর্টাল", "e-Passport Portal", "পাসপোর্ট", "Travel", "https://www.epassport.gov.bd"),
        OfficialPortal("land", "ই-নামজারি ও ভূমি সেবা", "Bangladesh Land Portal", "ভূমি", "Land", "https://land.gov.bd"),
        OfficialPortal("bdris", "জন্ম ও মৃত্যু নিবন্ধন", "Birth Registration (BDRIS)", "নিবন্ধন", "Registry", "https://bdris.gov.bd"),
        OfficialPortal("gd", "অনলাইন জিডি (পুলিশ)", "Online GD Portal", "পুলিশ", "Police", "https://gd.police.gov.bd")
    )

    val quickApps: List<QuickAppShortcut> = listOf(
        QuickAppShortcut("github", "GitHub", "GitHub", "কোড রিপোজিটরি ও প্রজেক্ট", "Repositories & pull requests", "https://github.com"),
        QuickAppShortcut("gdrive", "Google Drive", "Google Drive", "ক্লাউড ফাইল ও ব্যাকআপ", "Cloud storage & backups", "https://drive.google.com"),
        QuickAppShortcut("youtube", "YouTube", "YouTube", "কোডিং টিউটোরিয়াল ও ভিডিও", "Coding tutorials & videos", "https://m.youtube.com"),
        QuickAppShortcut("ytmusic", "YouTube Music", "YouTube Music", "ফোকাস মিউজিক ও গান", "Focus music & playlists", "https://music.youtube.com"),
        QuickAppShortcut("gmail", "Gmail", "Gmail", "ইমেইল ও ইনবক্স", "Email & inbox", "https://mail.google.com"),
        QuickAppShortcut("maps", "Google Maps", "Google Maps", "লাইভ ম্যাপ ও নেভিগেশন", "Live maps & directions", "https://maps.google.com"),
        QuickAppShortcut("mdn", "MDN Web Docs", "MDN Web Docs", "HTML/CSS/JS ডকুমেন্টেশন", "Web developer docs", "https://developer.mozilla.org"),
        QuickAppShortcut("so", "Stack Overflow", "Stack Overflow", "কোডিং প্রশ্নোত্তর", "Developer Q&A", "https://stackoverflow.com")
    )
}
