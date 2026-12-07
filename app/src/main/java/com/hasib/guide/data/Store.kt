package com.hasib.guide.data

import android.content.Context
import android.content.SharedPreferences
import com.hasib.guide.model.Chapter
import com.hasib.guide.model.Lecture
import com.hasib.guide.model.Paper
import com.hasib.guide.model.StudyUtils
import com.hasib.guide.model.Subject
import com.hasib.guide.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class FavoriteItem(
    val subjectId: String,
    val subjectName: String,
    val paperName: String,
    val chapterName: String,
    val lecture: Lecture
)

data class PdfEntry(
    val subjectId: String,
    val subjectName: String,
    val paperName: String,
    val chapterName: String,
    val lecture: Lecture
)

/**
 * সব ডাটা SharedPreferences এ JSON আকারে রাখা হয় (রেফারেন্স অ্যাপের মতো)।
 * পুরোনো HscGuide-এর data.json ফাইল থাকলে সেটিও অটো-মাইগ্রেট হয়।
 */
class Store(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("hsc_guide_prefs", Context.MODE_PRIVATE)
    private val legacyFile = File(context.filesDir, "data.json")

    companion object {
        private const val KEY_SUBJECTS = "subjects_data_json"
        private const val KEY_THEME = "theme_mode_pref"
        private const val KEY_ADMIN = "admin_unlocked"
        private const val KEY_FAV = "favorites_json"
        private const val KEY_BACKUP_AT = "last_backup_at"
        const val ADMIN_PASSWORD = "hasib99"
    }

    // ---------------- Subjects ----------------

    fun loadSubjects(): List<Subject> {
        val json = prefs.getString(KEY_SUBJECTS, null)
        if (json.isNullOrBlank()) {
            val legacy = readLegacy()
            if (legacy != null && legacy.isNotEmpty()) {
                saveSubjects(legacy)
                return legacy
            }
            val defaults = StudyUtils.getDefaultSubjects()
            saveSubjects(defaults)
            return defaults
        }
        return try {
            parseSubjects(JSONArray(json))
        } catch (e: Exception) {
            val defaults = StudyUtils.getDefaultSubjects()
            saveSubjects(defaults)
            defaults
        }
    }

    /** পুরোনো HscGuide অ্যাপের data.json (বিষয়-নাম keyed, first/second, main/test) থেকে মাইগ্রেশন */
    private fun readLegacy(): List<Subject>? {
        if (!legacyFile.exists()) return null
        return try {
            val root = JSONObject(legacyFile.readText())
            val defaults = StudyUtils.getDefaultSubjects()
            val out = mutableListOf<Subject>()
            for (subject in defaults) {
                val subObj = root.optJSONObject(subject.name)
                if (subObj == null) {
                    out.add(subject)
                    continue
                }
                val papers = mutableListOf<Paper>()
                subObj.optJSONObject("first")?.let { p ->
                    papers.add(
                        Paper(
                            "প্রথম পত্র",
                            chaptersFrom(p.optJSONArray("main"), p.optJSONArray("test"), defaults.first { it.id == subject.id }.papers[0].chapters.map { it.name })
                        )
                    )
                }
                subObj.optJSONObject("second")?.let { p ->
                    papers.add(
                        Paper(
                            "দ্বিতীয় পত্র",
                            chaptersFrom(p.optJSONArray("main"), p.optJSONArray("test"), subject.papers.getOrNull(1)?.chapters?.map { it.name } ?: emptyList())
                        )
                    )
                }
                out.add(
                    if (papers.isEmpty()) subject.copy(papers = subject.papers)
                    else subject.copy(papers = papers)
                )
            }
            out.ifEmpty { null }
        } catch (e: Exception) {
            null
        }
    }

    private fun chaptersFrom(main: JSONArray?, test: JSONArray?, fallbackNames: List<String>): List<Chapter> {
        val names = fallbackNames.toMutableList()
        val extra = mutableListOf<String>()
        fun walk(arr: JSONArray?, prefix: String = "") {
            if (arr == null) return
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i)
                if (o != null) {
                    val t = o.optString("t")
                    if (t.isNotBlank()) {
                        if (o.optBoolean("f")) {
                            walk(o.optJSONArray("c"), if (prefix.isBlank()) "" else "$prefix ")
                        } else {
                            extra.add(t)
                        }
                    }
                }
            }
        }
        walk(main); walk(test)
        if (extra.isNotEmpty()) return (extra + names).distinct().map { n ->
            Chapter(n, (1..2).map { Lecture(id = it, title = "লেকচার ${StudyUtils.toBengaliDigits(it)}") })
        }
        return names.map { n ->
            Chapter(n, (1..2).map { Lecture(id = it, title = "লেকচার ${StudyUtils.toBengaliDigits(it)}") })
        }
    }

    fun saveSubjects(subjects: List<Subject>) {
        try {
            prefs.edit().putString(KEY_SUBJECTS, subjectsToJson(subjects).toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun resetToDefaults(): List<Subject> {
        val d = StudyUtils.getDefaultSubjects()
        saveSubjects(d)
        prefs.edit().putString(KEY_FAV, "[]").apply()
        return d
    }

    // ---------------- Favorites ----------------

    fun loadFavorites(): List<FavoriteItem> {
        val raw = prefs.getString(KEY_FAV, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val lec = o.optJSONObject("lecture") ?: return@mapNotNull null
                FavoriteItem(
                    subjectId = o.optString("subjectId"),
                    subjectName = o.optString("subjectName"),
                    paperName = o.optString("paperName"),
                    chapterName = o.optString("chapterName"),
                    lecture = lectureFromJson(lec)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveFavorites(items: List<FavoriteItem>) {
        val arr = JSONArray()
        items.forEach { f ->
            arr.put(
                JSONObject().apply {
                    put("subjectId", f.subjectId)
                    put("subjectName", f.subjectName)
                    put("paperName", f.paperName)
                    put("chapterName", f.chapterName)
                    put("lecture", lectureToJson(f.lecture))
                }
            )
        }
        prefs.edit().putString(KEY_FAV, arr.toString()).apply()
    }

    // ---------------- Theme / admin ----------------

    fun getThemeMode(): ThemeMode = try {
        ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.LIGHT.name) ?: ThemeMode.LIGHT.name)
    } catch (e: Exception) {
        ThemeMode.LIGHT
    }

    fun setThemeMode(mode: ThemeMode) = prefs.edit().putString(KEY_THEME, mode.name).apply()

    fun isAdminUnlocked(): Boolean = prefs.getBoolean(KEY_ADMIN, false)
    fun setAdminUnlocked(v: Boolean) = prefs.edit().putBoolean(KEY_ADMIN, v).apply()

    var lastBackupAt: Long
        get() = prefs.getLong(KEY_BACKUP_AT, 0L)
        set(v) = prefs.edit().putLong(KEY_BACKUP_AT, v).apply()

    // ---------------- Export / import ----------------

    fun exportJson(subjects: List<Subject>): String = subjectsToJson(subjects).toString(2)

    fun importJson(json: String): List<Subject>? = try {
        val trimmed = json.trim()
        val list = if (trimmed.startsWith("[")) parseSubjects(JSONArray(trimmed))
        else {
            // পুরোনো ফরম্যাট (keyed object) — সাময়িক ফাইলে লিখে মাইগ্রেট
            val tmp = File.createTempFile("legacy", ".json")
            tmp.writeText(trimmed)
            val old = legacyFile
            val backup = if (old.exists()) old.readBytes() else null
            tmp.copyTo(old, overwrite = true)
            val migrated = readLegacy()
            if (backup != null) old.writeBytes(backup) else old.delete()
            tmp.delete()
            migrated
        }
        if (!list.isNullOrEmpty()) {
            saveSubjects(list)
            list
        } else null
    } catch (e: Exception) {
        null
    }

    // ---------------- JSON mapping ----------------

    private fun lectureToJson(l: Lecture): JSONObject = JSONObject().apply {
        put("id", l.id)
        put("title", l.title)
        put("link", l.link)
        put("sheetLink", l.sheetLink)
        put("localVideoPath", l.localVideoPath)
        put("completed", l.completed)
        put("isFavorite", l.isFavorite)
        put("lectureTag", l.lectureTag)
        put("localPdfPath", l.localPdfPath)
        put("pdfPages", l.pdfPages)
        put("pdfSize", l.pdfSize)
        put("downloadedAt", l.downloadedAt)
    }

    private fun lectureFromJson(o: JSONObject): Lecture = Lecture(
        id = o.optInt("id", 1),
        title = o.optString("title", "লেকচার"),
        link = o.optString("link", ""),
        sheetLink = o.optString("sheetLink", ""),
        localVideoPath = o.optString("localVideoPath", ""),
        completed = o.optBoolean("completed", false),
        isFavorite = o.optBoolean("isFavorite", false),
        lectureTag = o.optString("lectureTag", ""),
        localPdfPath = o.optString("localPdfPath", ""),
        pdfPages = o.optInt("pdfPages", 0),
        pdfSize = o.optLong("pdfSize", 0L),
        downloadedAt = o.optLong("downloadedAt", 0L)
    )

    fun subjectsToJson(subjects: List<Subject>): JSONArray {
        val arr = JSONArray()
        for (sub in subjects) {
            val subObj = JSONObject().apply {
                put("id", sub.id)
                put("name", sub.name)
                put("icon", sub.icon)
                put("isTextIcon", sub.isTextIcon)
                put("colorStart", sub.colorStart)
                put("colorEnd", sub.colorEnd)
                put("activePaperIndex", sub.activePaperIndex)
                put("activeChapterIndex", sub.activeChapterIndex)
                put("notes", sub.notes)
                val papersArr = JSONArray()
                for (p in sub.papers) {
                    val pObj = JSONObject().apply {
                        put("paperName", p.paperName)
                        val chArr = JSONArray()
                        for (ch in p.chapters) {
                            chArr.put(
                                JSONObject().apply {
                                    put("name", ch.name)
                                    val lecArr = JSONArray()
                                    ch.lectures.forEach { lecArr.put(lectureToJson(it)) }
                                    put("lectures", lecArr)
                                }
                            )
                        }
                        put("chapters", chArr)
                    }
                    papersArr.put(pObj)
                }
                put("papers", papersArr)
            }
            arr.put(subObj)
        }
        return arr
    }

    private fun parseSubjects(arr: JSONArray): List<Subject> {
        val list = mutableListOf<Subject>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val papers = mutableListOf<Paper>()
            o.optJSONArray("papers")?.let { papersArr ->
                for (p in 0 until papersArr.length()) {
                    val pObj = papersArr.optJSONObject(p) ?: continue
                    val chapters = mutableListOf<Chapter>()
                    pObj.optJSONArray("chapters")?.let { chArr ->
                        for (c in 0 until chArr.length()) {
                            val cObj = chArr.optJSONObject(c) ?: continue
                            val lectures = mutableListOf<Lecture>()
                            cObj.optJSONArray("lectures")?.let { lecArr ->
                                for (l in 0 until lecArr.length()) {
                                    lecArr.optJSONObject(l)?.let { lectures.add(lectureFromJson(it)) }
                                }
                            }
                            chapters.add(Chapter(cObj.optString("name", "অধ্যায় ${c + 1}"), lectures))
                        }
                    }
                    papers.add(Paper(pObj.optString("paperName", "পত্র ${p + 1}"), chapters))
                }
            }
            list.add(
                Subject(
                    id = o.optString("id", "sub_$i"),
                    name = o.optString("name", "বিষয় $i"),
                    icon = o.optString("icon", "book"),
                    isTextIcon = o.optBoolean("isTextIcon", false),
                    colorStart = o.optLong("colorStart", 0xFF059669),
                    colorEnd = o.optLong("colorEnd", 0xFF14B8A6),
                    papers = papers,
                    activePaperIndex = o.optInt("activePaperIndex", 0),
                    activeChapterIndex = o.optInt("activeChapterIndex", 0),
                    notes = o.optString("notes", "")
                )
            )
        }
        return list
    }
}
