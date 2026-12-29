package com.example.data

data class EmailDraftTemplate(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subjectBn: String,
    val subjectEn: String,
    val bodyBn: String,
    val bodyEn: String
)

object EmailTemplatesData {
    val templates: List<EmailDraftTemplate> = listOf(
        EmailDraftTemplate(
            id = "job_application",
            titleBn = "চাকরির আবেদন",
            titleEn = "Job Application",
            subjectBn = "[পদের নাম]-এর জন্য চাকরির আবেদন — [আপনার নাম]",
            subjectEn = "Application for [Job Title] — [Your Name]",
            bodyBn = """
বরাবর,
হায়ারিং ম্যানেজার
[প্রতিষ্ঠানের নাম]

বিষয়: [পদের নাম] পদের জন্য আবেদন।

মহোদয়,
বিনীত নিবেদন এই যে, আপনার প্রতিষ্ঠানে "[পদের নাম]" পদের জন্য আমি একজন আগ্রহী প্রার্থী হিসেবে আবেদন করছি। [প্রধান দক্ষতা] ক্ষেত্রে আমার বাস্তব অভিজ্ঞতা আপনার টিমের লক্ষ্য অর্জনে কার্যকর ভূমিকা রাখবে বলে আমি বিশ্বাস করি।

আমার জীবনবৃত্তান্ত (CV) ও পোর্টফোলিও এই ইমেইলের সাথে সংযুক্ত করা হলো।

বিনীত,
[আপনার নাম]
[ফোন নম্বর]
            """.trimIndent(),
            bodyEn = """
Dear Hiring Manager,

I am excited to apply for the [Job Title] role at [Company Name]. With hands-on experience in [Key Skills], I am confident I can contribute meaningfully to your engineering team.

Please find my resume and portfolio attached. I would welcome the opportunity to discuss how my background aligns with your goals.

Best regards,
[Your Name]
[Phone / Portfolio]
            """.trimIndent()
        ),
        EmailDraftTemplate(
            id = "client_update",
            titleBn = "প্রজেক্ট আপডেট",
            titleEn = "Client Update",
            subjectBn = "[প্রজেক্টের নাম] — অগ্রগতি ও ডেলিভারি আপডেট",
            subjectEn = "[Project Name] — Progress & Delivery Update",
            bodyBn = """
প্রিয় [ক্লায়েন্টের নাম],

আশা করি ভালো আছেন। "[প্রজেক্টের নাম]" প্রজেক্টের সর্বশেষ অগ্রগতি নিচে জানাচ্ছি:
- সম্পন্ন কাজ: [সম্পন্ন ফিচার]
- পরবর্তী ধাপ: [পরবর্তী কাজ]
- সম্ভাব্য ডেলিভারি: [তারিখ]

কোনো মতামত বা পরিবর্তন থাকলে জানাবেন।

শুভেচ্ছাসহ,
[আপনার নাম]
            """.trimIndent(),
            bodyEn = """
Hi [Client Name],

Here is a quick status update on [Project Name]:
- Completed: [Completed milestones]
- Next up: [Upcoming tasks]
- Target delivery: [Date]

Please let me know if you have any feedback or questions.

Best regards,
[Your Name]
            """.trimIndent()
        ),
        EmailDraftTemplate(
            id = "leave_request",
            titleBn = "ছুটির আবেদন",
            titleEn = "Leave Request",
            subjectBn = "[তারিখ] তারিখে ছুটির আবেদন — [আপনার নাম]",
            subjectEn = "Leave Request for [Dates] — [Your Name]",
            bodyBn = """
বরাবর,
ব্যবস্থাপক / টিম লিড

মহোদয়,
ব্যক্তিগত প্রয়োজনে আগামী [তারিখ] থেকে [তারিখ] পর্যন্ত আমার [দিন সংখ্যা] দিনের ছুটি প্রয়োজন। জরুরি কাজের দায়িত্ব [সহকর্মীর নাম]-এর কাছে বুঝিয়ে দেওয়া হয়েছে।

অনুগ্রহ করে ছুটি মঞ্জুর করে বাধিত করবেন।

বিনীত,
[আপনার নাম]
            """.trimIndent(),
            bodyEn = """
Hi [Manager Name],

I would like to request leave from [Start Date] to [End Date] for personal reasons. My urgent tasks will be covered by [Colleague Name].

Thank you for your understanding and approval.

Best regards,
[Your Name]
            """.trimIndent()
        ),
        EmailDraftTemplate(
            id = "gd_draft",
            titleBn = "জিডি (GD) ড্রাফট",
            titleEn = "Lost Item GD Draft",
            subjectBn = "হারানো [আইটেমের নাম] সংক্রান্ত সাধারণ ডায়েরি (GD) আবেদন",
            subjectEn = "General Diary (GD) Application for Lost [Item]",
            bodyBn = """
বরাবর,
ভারপ্রাপ্ত কর্মকর্তা (OC)
[থানার নাম] থানা, [জেলা]

বিষয়: [আইটেমের নাম] হারানো সংক্রান্ত সাধারণ ডায়েরি।

মহোদয়,
বিনীত নিবেদন এই যে, গত [তারিখ] আনুমানিক [সময়] ঘটিকায় [স্থান] এলাকা থেকে আমার [আইটেমের বিবরণ / নম্বর] হারিয়ে গিয়েছে। সম্ভাব্য সকল স্থানে খোঁজাখুঁজি করেও পাওয়া যায়নি।

অতএব, বিষয়টি সাধারণ ডায়েরিভুক্ত করার অনুরোধ জানাচ্ছি।

বিনীত,
[আপনার নাম]
[ঠিকানা ও মোবাইল নম্বর]
            """.trimIndent(),
            bodyEn = """
To,
The Officer-in-Charge
[Police Station Name], [District]

Subject: General Diary (GD) request for lost [Item].

Respected Sir/Madam,
I respectfully report that my [Item details / Serial No] was lost on [Date] around [Time] near [Location]. Despite searching carefully, I have not been able to locate it.

I kindly request you to record this as a General Diary entry for future reference.

Sincerely,
[Your Name]
[Address & Phone]
            """.trimIndent()
        )
    )
}
