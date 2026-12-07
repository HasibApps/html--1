package com.hasib.guide.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hasib.guide.data.FavoriteItem
import com.hasib.guide.data.PdfEntry
import com.hasib.guide.data.Store
import com.hasib.guide.model.Chapter
import com.hasib.guide.model.Lecture
import com.hasib.guide.model.Paper
import com.hasib.guide.model.StudyUtils
import com.hasib.guide.model.Subject
import com.hasib.guide.model.ThemeMode
import com.hasib.guide.util.PdfStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class LectureFilter { ALL, PENDING, COMPLETED }

class GuideViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)

    private val _subjects = MutableStateFlow(store.loadSubjects())
    val subjects: StateFlow<List<Subject>> = _subjects.asStateFlow()

    private val _themeMode = MutableStateFlow(store.getThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _isAdmin = MutableStateFlow(store.isAdminUnlocked())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _favorites = MutableStateFlow(store.loadFavorites())
    val favorites: StateFlow<List<FavoriteItem>> = _favorites.asStateFlow()

    private val _activeSubjectId = MutableStateFlow<String?>(null)
    val activeSubjectId: StateFlow<String?> = _activeSubjectId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filter = MutableStateFlow(LectureFilter.ALL)
    val filter: StateFlow<LectureFilter> = _filter.asStateFlow()

    /** প্রতি PDF-এর ডাউনলোড প্রোগ্রেস (id → percent, message) */
    val pdfProgress = mutableStateMapOf<String, Pair<Int, String>>()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    val appContext: Context get() = getApplication()

    companion object {
        /** Activity-তে সরাসরি viewModels() ব্যবহার না করে factory দিয়ে তৈরি */
        fun factory(app: Application) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return GuideViewModel(app) as T
            }
        }
    }

    // --------------------------- helpers ---------------------------

    fun showToast(msg: String) {
        _toast.tryEmit(msg)
        try {
            Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
        }
    }

    fun activeSubject(): Subject? = _subjects.value.firstOrNull { it.id == _activeSubjectId.value }

    private fun updateSubject(subjectId: String, transform: (Subject) -> Subject) {
        val list = _subjects.value.toMutableList()
        val idx = list.indexOfFirst { it.id == subjectId }
        if (idx < 0) return
        list[idx] = transform(list[idx])
        _subjects.value = list
        store.saveSubjects(list)
    }

    private fun updateLecture(subjectId: String, lectureId: Int, transform: (Lecture) -> Lecture) {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex.coerceIn(0, (sub.papers.size - 1).coerceAtLeast(0))
            val papers = sub.papers.toMutableList()
            val paper = papers.getOrNull(pIdx) ?: return@updateSubject sub
            val cIdx = sub.activeChapterIndex.coerceIn(0, (paper.chapters.size - 1).coerceAtLeast(0))
            val chapters = paper.chapters.toMutableList()
            val chapter = chapters.getOrNull(cIdx) ?: return@updateSubject sub
            chapters[cIdx] = chapter.copy(
                lectures = chapter.lectures.map { if (it.id == lectureId) transform(it) else it }
            )
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers)
        }
    }

    // --------------------------- navigation ---------------------------

    fun openSubject(id: String) {
        _activeSubjectId.value = id
        _searchQuery.value = ""
        _filter.value = LectureFilter.ALL
    }

    fun backToHome() {
        _activeSubjectId.value = null
    }

    fun setSearch(q: String) { _searchQuery.value = q }
    fun setFilter(f: LectureFilter) { _filter.value = f }

    // --------------------------- paper / chapter ---------------------------

    fun selectPaper(subjectId: String, index: Int) {
        updateSubject(subjectId) { it.copy(activePaperIndex = index, activeChapterIndex = 0) }
    }

    fun selectChapter(subjectId: String, index: Int) {
        updateSubject(subjectId) { it.copy(activeChapterIndex = index) }
    }

    fun addChapter(subjectId: String, name: String) {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex.coerceIn(0, (sub.papers.size - 1).coerceAtLeast(0))
            val papers = sub.papers.toMutableList()
            val paper = papers[pIdx]
            val chapters = paper.chapters + Chapter(
                name = name.trim(),
                lectures = (1..2).map { Lecture(id = it, title = "লেকচার ${StudyUtils.toBengaliDigits(it)}") }
            )
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers, activeChapterIndex = chapters.size - 1)
        }
        showToast("নতুন অধ্যায় যোগ হয়েছে")
    }

    fun renameChapter(subjectId: String, newName: String) {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex.coerceIn(0, (sub.papers.size - 1).coerceAtLeast(0))
            val papers = sub.papers.toMutableList()
            val paper = papers[pIdx]
            val chapters = paper.chapters.toMutableList()
            val cIdx = sub.activeChapterIndex
            if (cIdx in chapters.indices) chapters[cIdx] = chapters[cIdx].copy(name = newName.trim())
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers)
        }
        showToast("অধ্যায়ের নাম পরিবর্তন হয়েছে")
    }

    fun deleteChapter(subjectId: String) {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex.coerceIn(0, (sub.papers.size - 1).coerceAtLeast(0))
            val papers = sub.papers.toMutableList()
            val paper = papers[pIdx]
            val chapters = paper.chapters.toMutableList()
            val cIdx = sub.activeChapterIndex
            if (cIdx in chapters.indices) chapters.removeAt(cIdx)
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers, activeChapterIndex = (cIdx - 1).coerceAtLeast(0))
        }
        showToast("অধ্যায় মুছে ফেলা হয়েছে")
    }

    // --------------------------- lecture CRUD ---------------------------

    fun toggleCompleted(subjectId: String, lectureId: Int) {
        updateLecture(subjectId, lectureId) { it.copy(completed = !it.completed) }
    }

    fun toggleFavorite(subjectId: String, lectureId: Int) {
        var nowFavorite = false
        var snapshot: FavoriteItem? = null
        updateSubject(subjectId) { sub ->
            val papers = sub.papers.toMutableList()
            val pIdx = sub.activePaperIndex
            val paper = papers.getOrNull(pIdx) ?: return@updateSubject sub
            val chapters = paper.chapters.toMutableList()
            val cIdx = sub.activeChapterIndex
            val chapter = chapters.getOrNull(cIdx) ?: return@updateSubject sub
            chapters[cIdx] = chapter.copy(
                lectures = chapter.lectures.map { lec ->
                    if (lec.id == lectureId) {
                        nowFavorite = !lec.isFavorite
                        if (nowFavorite) snapshot = FavoriteItem(sub.id, sub.name, paper.paperName, chapter.name, lec.copy(isFavorite = true))
                        lec.copy(isFavorite = !lec.isFavorite)
                    } else lec
                }
            )
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers)
        }
        val fav = snapshot
        if (nowFavorite && fav != null) {
            _favorites.value = (_favorites.value.filterNot { it.lecture.id == lectureId && it.subjectId == subjectId } + fav)
        } else {
            _favorites.value = _favorites.value.filterNot { it.lecture.id == lectureId && it.subjectId == subjectId }
        }
        store.saveFavorites(_favorites.value)
        showToast(if (nowFavorite) "ফেভারিটে যোগ হয়েছে ⭐" else "ফেভারিট থেকে বাদ)")
    }

    fun removeFavorite(subjectId: String, lectureId: Int) {
        _favorites.value = _favorites.value.filterNot { it.subjectId == subjectId && it.lecture.id == lectureId }
        store.saveFavorites(_favorites.value)
        updateLecture(subjectId, lectureId) { it.copy(isFavorite = false) }
    }

    fun updateLectureTitle(subjectId: String, lectureId: Int, newTitle: String) {
        updateLecture(subjectId, lectureId) { it.copy(title = newTitle.trim()) }
        showToast("টাইটেল সংরক্ষণ হয়েছে")
    }

    fun updateLectureLinks(subjectId: String, lectureId: Int, title: String, video: String, sheet: String) {
        updateLecture(subjectId, lectureId) {
            it.copy(title = title.trim(), link = video.trim(), sheetLink = sheet.trim())
        }
        showToast("তথ্য সংরক্ষণ হয়েছে")
    }

    fun deleteLecture(subjectId: String, lectureId: Int) {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex
            val papers = sub.papers.toMutableList()
            val paper = papers.getOrNull(pIdx) ?: return@updateSubject sub
            val chapters = paper.chapters.toMutableList()
            val cIdx = sub.activeChapterIndex
            val chapter = chapters.getOrNull(cIdx) ?: return@updateSubject sub
            chapters[cIdx] = chapter.copy(lectures = chapter.lectures.filterNot { it.id == lectureId })
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers)
        }
        showToast("লেকচার মুছে ফেলা হয়েছে")
    }

    fun deleteAllLectures(subjectId: String) {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex
            val papers = sub.papers.toMutableList()
            val paper = papers.getOrNull(pIdx) ?: return@updateSubject sub
            val chapters = paper.chapters.toMutableList()
            val cIdx = sub.activeChapterIndex
            val chapter = chapters.getOrNull(cIdx) ?: return@updateSubject sub
            chapters[cIdx] = chapter.copy(lectures = emptyList())
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers)
        }
        showToast("অধ্যায়ের সব আইটেম মুছে ফেলা হয়েছে")
    }

    fun addPdfEntry(subjectId: String, title: String, link: String, link2: String = "") {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex
            val papers = sub.papers.toMutableList()
            val paper = papers.getOrNull(pIdx) ?: return@updateSubject sub
            val chapters = paper.chapters.toMutableList()
            val cIdx = sub.activeChapterIndex
            val chapter = chapters.getOrNull(cIdx) ?: return@updateSubject sub
            val nextId = (chapter.lectures.maxOfOrNull { it.id } ?: 0) + 1
            val newLec = Lecture(
                id = nextId,
                title = title.trim(),
                link = link2.trim(),
                sheetLink = link.trim()
            )
            chapters[cIdx] = chapter.copy(lectures = chapter.lectures + newLec)
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers)
        }
        showToast("নতুন PDF যোগ হয়েছে")
    }

    // --------------------------- bulk mapping (রেফারেন্স অ্যাপের ফিচার) ---------------------------

    fun bulkMapVideoLinks(subjectId: String, rawText: String) {
        val links = StudyUtils.extractUrls(rawText)
        if (links.isEmpty()) { showToast("কোনো লিংক পাওয়া যায়নি"); return }
        replaceLectures(subjectId) { existing ->
            val count = maxOf(existing.size, links.size)
            (1..count).map { i ->
                val old = existing.firstOrNull { it.id == i }
                Lecture(
                    id = i,
                    title = old?.title ?: "লেকচার ${StudyUtils.toBengaliDigits(i)}",
                    link = links.getOrElse(i - 1) { "" },
                    sheetLink = old?.sheetLink ?: "",
                    completed = old?.completed ?: false,
                    isFavorite = old?.isFavorite ?: false,
                    lectureTag = old?.lectureTag ?: ""
                )
            }
        }
        showToast("ভিডিও লিংক ম্যাপ হয়েছে (${StudyUtils.toBengaliDigits(links.size)}টি)")
    }

    fun bulkMapSheetLinks(subjectId: String, rawText: String) {
        val entries = StudyUtils.parseSheetEntries(rawText).filterNot { it.equals("N/A", true) }
        if (entries.isEmpty()) { showToast("কোনো PDF লিংক পাওয়া যায়নি"); return }
        replaceLectures(subjectId) { existing ->
            val count = maxOf(existing.size, entries.size)
            (1..count).map { i ->
                val old = existing.firstOrNull { it.id == i }
                Lecture(
                    id = i,
                    title = old?.title ?: "লেকচার ${StudyUtils.toBengaliDigits(i)}",
                    link = old?.link ?: "",
                    sheetLink = entries.getOrElse(i - 1) { "" },
                    completed = old?.completed ?: false,
                    isFavorite = old?.isFavorite ?: false,
                    lectureTag = old?.lectureTag ?: "",
                    localPdfPath = if (old?.sheetLink == entries.getOrElse(i - 1) { "" }) old.localPdfPath else "",
                    pdfPages = old?.pdfPages ?: 0,
                    pdfSize = old?.pdfSize ?: 0L,
                    downloadedAt = old?.downloadedAt ?: 0L
                )
            }
        }
        showToast("Lecture Sheet ম্যাপ হয়েছে (${StudyUtils.toBengaliDigits(entries.size)}টি)")
    }

    fun mapLectureTitles(subjectId: String, rawText: String) {
        val tags = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (tags.isEmpty()) { showToast("কোনো টাইটেল পাওয়া যায়নি"); return }
        replaceLectures(subjectId) { existing ->
            val count = maxOf(existing.size, tags.size)
            (1..count).map { i ->
                val old = existing.firstOrNull { it.id == i }
                val tag = tags.getOrElse(i - 1) { old?.lectureTag ?: "" }
                Lecture(
                    id = i,
                    title = tag.ifBlank { old?.title ?: "লেকচার ${StudyUtils.toBengaliDigits(i)}" },
                    link = old?.link ?: "",
                    sheetLink = old?.sheetLink ?: "",
                    completed = old?.completed ?: false,
                    isFavorite = old?.isFavorite ?: false,
                    lectureTag = tag,
                    localPdfPath = old?.localPdfPath ?: "",
                    pdfPages = old?.pdfPages ?: 0,
                    pdfSize = old?.pdfSize ?: 0L,
                    downloadedAt = old?.downloadedAt ?: 0L
                )
            }
        }
        showToast("টাইটেল ম্যাপ হয়েছে")
    }

    private fun replaceLectures(subjectId: String, transform: (List<Lecture>) -> List<Lecture>) {
        updateSubject(subjectId) { sub ->
            val pIdx = sub.activePaperIndex
            val papers = sub.papers.toMutableList()
            val paper = papers.getOrNull(pIdx) ?: return@updateSubject sub
            val chapters = paper.chapters.toMutableList()
            val cIdx = sub.activeChapterIndex
            val chapter = chapters.getOrNull(cIdx) ?: return@updateSubject sub
            chapters[cIdx] = chapter.copy(lectures = transform(chapter.lectures))
            papers[pIdx] = paper.copy(chapters = chapters)
            sub.copy(papers = papers)
        }
    }

    // --------------------------- notes ---------------------------

    fun saveNotes(subjectId: String, notes: String) {
        updateSubject(subjectId) { it.copy(notes = notes) }
        showToast("নোটস সংরক্ষণ হয়েছে")
    }

    // --------------------------- PDF ---------------------------

    fun pdfFileFor(entry: PdfEntry): File =
        PdfStore.fileFor(getApplication(), entry.subjectId, entry.chapterName, entry.lecture.id)

    fun localPdf(entry: PdfEntry): File? {
        val stored = entry.lecture.localPdfPath
        if (stored.isNotBlank()) {
            val f = File(stored)
            if (PdfStore.isPdfValid(f)) return f
        }
        val f = pdfFileFor(entry)
        return if (PdfStore.isPdfValid(f)) f else null
    }

    fun hasLocalPdf(entry: PdfEntry): Boolean = localPdf(entry) != null

    fun downloadPdf(entry: PdfEntry, onProgress: (Int, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val link = entry.lecture.sheetLink
            if (link.isBlank()) { showToast("এই PDF-এর লিংক সেট করা নেই"); return@launch }
            val key = entry.subjectId + "|" + entry.chapterName + "|" + entry.lecture.id
            pdfProgress[key] = 0 to "শুরু হচ্ছে…"
            val file = PdfStore.download(
                getApplication(), link, entry.subjectId, entry.chapterName, entry.lecture.id
            ) { p, msg ->
                pdfProgress[key] = p to msg
                onProgress(p, msg)
            }
            if (file != null) {
                val pages = withContext(Dispatchers.IO) { PdfStore.pageCount(file) }
                PdfStore.ensureThumbnail(getApplication(), file)
                updateLecture(entry.subjectId, entry.lecture.id) {
                    it.copy(
                        localPdfPath = file.absolutePath,
                        pdfPages = pages,
                        pdfSize = file.length(),
                        downloadedAt = System.currentTimeMillis()
                    )
                }
                pdfProgress.remove(key)
                onProgress(100, "ডাউনলোড সম্পন্ন ✓")
                showToast("PDF অফলাইনে সেভ হয়েছে ✓")
            } else {
                pdfProgress.remove(key)
            }
        }
    }

    fun importPdfFromDevice(entry: PdfEntry, uri: Uri) {
        viewModelScope.launch {
            val dest = pdfFileFor(entry)
            val ok = withContext(Dispatchers.IO) { PdfStore.copyUriToFile(getApplication(), uri, dest) }
            if (ok) {
                val pages = withContext(Dispatchers.IO) { PdfStore.pageCount(dest) }
                PdfStore.ensureThumbnail(getApplication(), dest)
                updateLecture(entry.subjectId, entry.lecture.id) {
                    it.copy(
                        localPdfPath = dest.absolutePath,
                        pdfPages = pages,
                        pdfSize = dest.length(),
                        downloadedAt = System.currentTimeMillis()
                    )
                }
                showToast("ফোন থেকে PDF যোগ হয়েছে ✓")
            } else {
                showToast("ফাইলটি পড়া যায়নি (PDF নয়)")
            }
        }
    }

    fun deleteLocalPdf(entry: PdfEntry) {
        val f = localPdf(entry) ?: pdfFileFor(entry).takeIf { it.exists() }
        PdfStore.delete(f)
        updateLecture(entry.subjectId, entry.lecture.id) {
            it.copy(localPdfPath = "", pdfPages = 0, pdfSize = 0L, downloadedAt = 0L)
        }
        showToast("অফলাইন PDF মুছে ফেলা হয়েছে")
    }

    /** সেটিংস → অফলাইন PDF: সব ডাউনলোড করা PDF-এর তালিকা */
    fun allLocalPdfs(): List<PdfEntry> {
        val out = mutableListOf<PdfEntry>()
        for (sub in _subjects.value) {
            for (paper in sub.papers) {
                for (chapter in paper.chapters) {
                    for (lec in chapter.lectures) {
                        if (lec.sheetLink.isBlank()) continue
                        val entry = PdfEntry(sub.id, sub.name, paper.paperName, chapter.name, lec)
                        if (hasLocalPdf(entry)) out.add(entry)
                    }
                }
            }
        }
        return out.distinctBy { it.subjectId + "|" + it.chapterName + "|" + it.lecture.id }
    }

    fun totalLocalPdfSize(): Long = allLocalPdfs().sumOf { (localPdf(it)?.length() ?: 0L) }

    fun deleteAllLocalPdfs() {
        allLocalPdfs().forEach { entry ->
            PdfStore.delete(localPdf(entry))
            updateLecture(entry.subjectId, entry.lecture.id) {
                it.copy(localPdfPath = "", pdfPages = 0, pdfSize = 0L, downloadedAt = 0L)
            }
        }
        showToast("সব অফলাইন PDF মুছে ফেলা হয়েছে")
    }

    // --------------------------- settings ---------------------------

    fun verifyAdmin(password: String): Boolean {
        if (password.trim() == Store.ADMIN_PASSWORD) {
            _isAdmin.value = true
            store.setAdminUnlocked(true)
            return true
        }
        return false
    }

    fun lockAdmin() {
        _isAdmin.value = false
        store.setAdminUnlocked(false)
    }

    fun setTheme(mode: ThemeMode) {
        _themeMode.value = mode
        store.setThemeMode(mode)
    }

    fun exportJson(): String = store.exportJson(_subjects.value)

    fun importJson(json: String): Boolean {
        val list = store.importJson(json)
        return if (list != null) {
            _subjects.value = list
            _favorites.value = emptyList()
            store.saveFavorites(emptyList())
            showToast("ব্যাকআপ রিস্টোর হয়েছে ✓")
            true
        } else {
            showToast("ফাইলটি পড়া যায়নি — সঠিক ব্যাকআপ JSON দিন")
            false
        }
    }

    fun resetData() {
        _subjects.value = store.resetToDefaults()
        _favorites.value = emptyList()
        store.saveFavorites(emptyList())
        showToast("ডাটা রিসেট হয়েছে")
    }

    fun markBackupDone() {
        store.lastBackupAt = System.currentTimeMillis()
    }

    fun lastBackupAt(): Long = store.lastBackupAt

    /** মোট অগ্রগতি (হোম স্ক্রিনের অ্যানালিটিক্স কার্ড) */
    fun progressStats(subjects: List<Subject>): Triple<Int, Int, Int> {
        var total = 0
        var done = 0
        for (s in subjects) for (p in s.papers) for (c in p.chapters) {
            total += c.lectures.size
            done += c.lectures.count { it.completed }
        }
        val percent = if (total > 0) ((done.toFloat() / total) * 100).toInt() else 0
        return Triple(total, done, percent)
    }
}
