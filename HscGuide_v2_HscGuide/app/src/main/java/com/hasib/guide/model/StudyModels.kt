package com.hasib.guide.model

/** একটি লেকচার / PDF এন্ট্রি */
data class Lecture(
    val id: Int,
    val title: String,
    val link: String = "",            // ভিডিও লিংক (YouTube)
    val sheetLink: String = "",        // Lecture Sheet / PDF লিংক
    val localVideoPath: String = "",
    val completed: Boolean = false,
    val isFavorite: Boolean = false,
    val lectureTag: String = "",
    /** PDF-এর জন্য: অফলাইন PDF ফাইলের লোকাল পাথ (ডাউনলোড হলে) */
    val localPdfPath: String = "",
    /** PDF-এর জন্য: পেজ সংখ্যা */
    val pdfPages: Int = 0,
    /** PDF-এর জন্য: ফাইল সাইজ (bytes) */
    val pdfSize: Long = 0L,
    /** PDF-এর জন্য: ডাউনলোডের তারিখ (millis) */
    val downloadedAt: Long = 0L
)

data class Chapter(
    val name: String,
    val lectures: List<Lecture> = emptyList()
)

data class Paper(
    val paperName: String,
    val chapters: List<Chapter> = emptyList()
)

data class Subject(
    val id: String,
    val name: String,
    val icon: String,
    val isTextIcon: Boolean = false,
    val colorStart: Long = 0xFF059669,
    val colorEnd: Long = 0xFF047857,
    val papers: List<Paper> = emptyList(),
    val activePaperIndex: Int = 0,
    val activeChapterIndex: Int = 0,
    val notes: String = ""
)

enum class ThemeMode { DARK, LIGHT, SYSTEM }

data class ParsedChapterName(val cycle: String = "", val title: String = "")

object StudyUtils {
    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())

    fun toBengaliDigits(text: String): String = text.map { ch ->
        if (ch in '0'..'9') bengaliDigits[ch - '0'] else ch
    }.joinToString("")

    fun parseChapterName(name: String): ParsedChapterName {
        val trimmed = name.trim()
        val cycleRegex = Regex(
            """^(CY:?\s*\d+|Cycle\s*\d+|সাইকেল\s*[\d০-৯]+)\s*[•:\-–]\s*(.+)$""",
            RegexOption.IGNORE_CASE
        )
        val match = cycleRegex.find(trimmed)
        return if (match != null) {
            ParsedChapterName(cycle = match.groupValues[1].trim(), title = match.groupValues[2].trim())
        } else {
            ParsedChapterName(cycle = "", title = trimmed)
        }
    }

    fun extractYouTubeVideoId(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val trimmed = url.trim()
        if (trimmed.length == 11 && trimmed.matches(Regex("[a-zA-Z0-9_-]{11}"))) return trimmed
        Regex("""youtu\.be/([a-zA-Z0-9_-]{11})""", RegexOption.IGNORE_CASE).find(trimmed)?.let {
            return it.groupValues[1]
        }
        Regex(
            """(?:youtube\.com/(?:[^/]+/.+/|(?:v|e(?:mbed)?)/|.*[?&]v=|shorts/|live/))([a-zA-Z0-9_-]{11})""",
            RegexOption.IGNORE_CASE
        ).find(trimmed)?.let { return it.groupValues[1] }
        return null
    }

    fun youTubeThumb(videoId: String?): String? =
        if (!videoId.isNullOrBlank()) "https://img.youtube.com/vi/$videoId/mqdefault.jpg" else null

    fun extractUrls(text: String?): List<String> {
        if (text.isNullOrBlank()) return emptyList()
        val formatted = text.replace(Regex("(?<!^)(?<!\\n)(https?://)"), "\n$1")
        return Regex("(https?://[^\\s]+)").findAll(formatted).map { it.value.trim() }.toList()
    }

    /** Drive লিংক → iframe-এ দেখানোর উপযোগী preview লিংক */
    fun drivePreviewUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return trimmed
        if (trimmed.contains("drive.google.com", true)) {
            val id = Regex("""/file/d/([a-zA-Z0-9_-]+)""").find(trimmed)?.groupValues?.get(1)
                ?: Regex("""[?&]id=([a-zA-Z0-9_-]+)""").find(trimmed)?.groupValues?.get(1)
            if (id != null) return "https://drive.google.com/file/d/$id/preview"
        }
        if (trimmed.contains("docs.google.com", true) && trimmed.contains("/view", true)) {
            return trimmed.replace("/view", "/preview")
        }
        return trimmed
    }

    /** Drive লিংক → সরাসরি ডাউনলোড লিংক */
    fun driveDirectUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return trimmed
        if (trimmed.contains("drive.google.com", true)) {
            val id = Regex("""/file/d/([a-zA-Z0-9_-]+)""").find(trimmed)?.groupValues?.get(1)
                ?: Regex("""[?&]id=([a-zA-Z0-9_-]+)""").find(trimmed)?.groupValues?.get(1)
            if (id != null) return "https://drive.usercontent.google.com/download?id=$id&export=download&confirm=t"
        }
        return trimmed
    }

    fun parseSheetEntries(rawText: String): List<String> {
        val out = mutableListOf<String>()
        for (line in rawText.lines()) {
            val t = line.trim()
            if (t.isEmpty()) continue
            if (t.equals("N/A", true)) { out.add("N/A"); continue }
            val urls = extractUrls(t)
            if (urls.isNotEmpty()) out.add(urls.first())
            else out.add(t)
        }
        return out
    }

    private fun lectureTemplate(base: Int) = (1..2).map {
        Lecture(
            id = it,
            title = "লেকচার ${toBengaliDigits(it)}",
            sheetLink = if (base >= 0) "" else ""
        )
    }

    private fun chapters(names: List<String>) = names.map { n ->
        Chapter(name = n, lectures = lectureTemplate(0))
    }

    fun getDefaultSubjects(): List<Subject> = listOf(
        Subject(
            id = "sub_1", name = "বাংলা", icon = "অ", isTextIcon = true,
            colorStart = 0xFFE11D48, colorEnd = 0xFFBE123C,
            papers = listOf(
                Paper(
                    "প্রথম পত্র", chapters(
                        listOf(
                            "১. অপরিচিতা", "২. বিলাসী", "৩. আমার পথ", "৪. মানব কল্যাণ",
                            "৫. মাসি-পিসি", "৬. বায়ান্নর দিনগুলো", "৭. রেইনকোট", "৮. সোনার তরী",
                            "৯. বিদ্রোহী", "১০. প্রতিদান", "১১. তাহারেই পড়ে মনে", "১২. আঠারো বছর বয়স"
                        )
                    )
                ),
                Paper(
                    "দ্বিতীয় পত্র", chapters(
                        listOf(
                            "১. বাংলা উচ্চারণের নিয়ম", "২. বাংলা বানানের নিয়ম", "৩. বাংলা ভাষার ব্যাকরণিক শব্দশ্রেণি",
                            "৪. বাংলা শব্দ গঠন (উপসর্গ ও সমাস)", "৫. বাক্যতত্ত্ব", "৬. অপপ্রয়োগ ও শুদ্ধ প্রয়োগ",
                            "৭. পারিভাষিক শব্দ ও অনুবাদ", "৮. দিনলিপি ও প্রতিবেদন", "৯. আবেদনপত্র", "১০. ভাবসম্প্রসারণ"
                        )
                    )
                )
            )
        ),
        Subject(
            id = "sub_2", name = "ইংরেজি", icon = "En", isTextIcon = true,
            colorStart = 0xFF2563EB, colorEnd = 0xFF1D4ED8,
            papers = listOf(
                Paper(
                    "প্রথম পত্র", chapters(
                        listOf(
                            "Unit 1: People or Institutions Making History", "Unit 2: Dreams", "Unit 3: Lifestyle",
                            "Unit 4: Youthful Achievers", "Unit 5: Adolescence", "Unit 6: Relationships",
                            "Unit 7: Human Rights", "Unit 8: Peace and Conflict", "Unit 9: Tours and Travels"
                        )
                    )
                ),
                Paper(
                    "দ্বিতীয় পত্র", chapters(
                        listOf(
                            "1. Gap filling without clues", "2. Words and Phrases", "3. Completing Sentences",
                            "4. Right form of verbs", "5. Narrative Style", "6. Modifiers", "7. Sentence Connectors",
                            "8. Synonym and Antonym", "9. Punctuation", "10. Formal Letter & Report Writing"
                        )
                    )
                )
            )
        ),
        Subject(
            id = "sub_3", name = "আইসিটি", icon = "brain", colorStart = 0xFFEA580C, colorEnd = 0xFFD97706,
            papers = listOf(
                Paper(
                    "মূল কোর্স", chapters(
                        listOf(
                            "অধ্যায় ১: বিশ্ব ও বাংলাদেশ প্রেক্ষিত",
                            "অধ্যায় ২: কমিউনিকেশন সিস্টেমস ও নেটওয়ার্কিং",
                            "অধ্যায় ৩: সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস",
                            "অধ্যায় ৪: ওয়েব ডিজাইন পরিচিতি এবং HTML",
                            "অধ্যায় ৫: প্রোগ্রামিং ভাষা",
                            "অধ্যায় ৬: ডেটাবেজ ম্যানেজমেন্ট সিস্টেম"
                        )
                    )
                )
            )
        ),
        Subject(
            id = "sub_4", name = "পদার্থবিজ্ঞান", icon = "atom", colorStart = 0xFF7C3AED, colorEnd = 0xFF6D28D9,
            papers = listOf(
                Paper(
                    "প্রথম পত্র", chapters(
                        listOf(
                            "১. ভৌত জগৎ ও পরিমাপ", "২. ভেক্টর", "৩. গতিবিদ্যা", "৪. নিউটনীয় বলবিদ্যা",
                            "৫. কাজ, শক্তি ও ক্ষমতা", "৬. মহাকর্ষ ও অভিকর্ষ", "৭. পদার্থের গাঠনিক ধর্ম",
                            "৮. পর্যায়বৃত্ত গতি", "৯. তরঙ্গ", "১০. আদর্শ গ্যাস ও গ্যাসের গতি তত্ত্ব"
                        )
                    )
                ),
                Paper(
                    "দ্বিতীয় পত্র", chapters(
                        listOf(
                            "১. তাপগতিবিদ্যা", "২. স্থির তড়িৎ", "৩. চল তড়িৎ",
                            "৪. তড়িৎ প্রবাহের চৌম্বক ক্রিয়া ও চৌম্বকত্ব",
                            "৫. তাড়িতচৌম্বক আবেশ ও পরিবর্তী প্রবাহ", "৬. জ্যামিতিক আলোকবিজ্ঞান",
                            "৭. ভৌত আলোকবিজ্ঞান", "৮. আধুনিক পদার্থবিজ্ঞানের সূচনা",
                            "৯. পরমাণুর মডেল এবং নিউক্লীয় পদার্থবিজ্ঞান", "১০. সেমিকন্ডাক্টর ও ইলেকট্রনিক্স",
                            "১১. জ্যোতির্বিজ্ঞান"
                        )
                    )
                )
            )
        ),
        Subject(
            id = "sub_5", name = "রসায়ন", icon = "flask", colorStart = 0xFF16A34A, colorEnd = 0xFF15803D,
            papers = listOf(
                Paper(
                    "প্রথম পত্র", chapters(
                        listOf(
                            "অধ্যায় ১: পরিবেশ রসায়ন", "অধ্যায় ২: গুণগত রসায়ন",
                            "অধ্যায় ৩: মৌলের পর্যায়বৃত্ত ধর্ম ও রাসায়নিক বন্ধন",
                            "অধ্যায় ৪: রাসায়নিক পরিবর্তন", "অধ্যায় ৫: কর্মমুখী রসায়ন"
                        )
                    )
                ),
                Paper(
                    "দ্বিতীয় পত্র", chapters(
                        listOf(
                            "অধ্যায় ১: পরিবেশ রসায়ন", "অধ্যায় ২: জৈব রসায়ন", "অধ্যায় ৩: পরিমাণগত রসায়ন",
                            "অধ্যায় ৪: তড়িৎ রসায়ন", "অধ্যায় ৫: অর্থনৈতিক রসায়ন"
                        )
                    )
                )
            )
        ),
        Subject(
            id = "sub_6", name = "জীববিজ্ঞান", icon = "dna", colorStart = 0xFF0D9488, colorEnd = 0xFF0F766E,
            papers = listOf(
                Paper(
                    "প্রথম পত্র", chapters(
                        listOf(
                            "১. কোষ ও এর গঠন", "২. কোষ বিভাজন", "৩. কোষ রসায়ন", "৪. অণুজীব",
                            "৫. শৈবাল ও ছত্রাক", "৬. ব্রায়োফাইটা ও টেরিডোফাইটা", "৭. নগ্নবীজী ও আবৃতবীজী উদ্ভিদ",
                            "৮. টিস্যু ও টিস্যুতন্ত্র", "৯. উদ্ভিদ শারীরতত্ত্ব", "১০. উদ্ভিদ প্রজনন",
                            "১১. জীবপ্রযুক্তি", "১২. পরিবেশ ও বাস্তুতন্ত্র"
                        )
                    )
                ),
                Paper(
                    "দ্বিতীয় পত্র", chapters(
                        listOf(
                            "১. প্রাণীর বিভিন্নতা ও শ্রেণিবিন্যাস", "২. প্রাণীর পরিচিতি", "৩. পরিপাক ও শোষণ",
                            "৪. রক্ত ও সঞ্চালন", "৫. শ্বাসক্রিয়া ও শ্বসন", "৬. বর্জ্য ও নিষ্কাশন",
                            "৭. চলন ও অঙ্গচালনা", "৮. সমন্বয় ও নিয়ন্ত্রণ", "৯. মানব জীবনের ধারাবাহিকতা",
                            "১০. প্রাণীবিজ্ঞান, জিনতত্ত্ব ও বিবর্তন", "১১. প্রাণী প্রজনন ও জৈবপ্রযুক্তি",
                            "১২. প্রাণীর আচরণ ও পরিবেশ"
                        )
                    )
                )
            )
        ),
        Subject(
            id = "sub_7", name = "উচ্চতর গণিত", icon = "calculator", colorStart = 0xFF2563EB, colorEnd = 0xFF1D4ED8,
            papers = listOf(
                Paper(
                    "প্রথম পত্র", chapters(
                        listOf(
                            "১. ম্যাট্রিক্স ও নির্ণায়ক", "২. ভেক্টর", "৩. সরল রেখা", "৪. বৃত্ত",
                            "৫. বিন্যাস ও সমাবেশ", "৬. ত্রিকোণমিতিক অনুপাত", "৭. সংযুক্ত কোণের ত্রিকোণমিতিক অনুপাত",
                            "৮. ফাংশন ও ফাংশনের লেখচিত্র", "৯. অন্তরীকরণ", "১০. সমাকলন"
                        )
                    )
                ),
                Paper(
                    "দ্বিতীয় পত্র", chapters(
                        listOf(
                            "অধ্যায় ১: বাস্তব সংখ্যা ও অসমতা", "অধ্যায় ২: যোগাশ্রয়ী প্রোগ্রাম", "অধ্যায় ৩: জটিল সংখ্যা",
                            "অধ্যায় ৪: বহুপদী ও বহুপদী সমীকরণ", "অধ্যায় ৫: দ্বিপদী বিস্তৃতি", "অধ্যায় ৬: কনিক",
                            "অধ্যায় ৭: বিপরীত ত্রিকোণমিতিক ফাংশন ও ত্রিকোণমিতিক সমীকরণ", "অধ্যায় ৮: স্থিতিবিদ্যা",
                            "অধ্যায় ৯: সমতলে বস্তুকনার গতি", "অধ্যায় ১০: সম্ভাবনা"
                        )
                    )
                )
            )
        )
    )
}
