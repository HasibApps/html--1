package com.hasib.guide.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import com.hasib.guide.model.StudyUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * PDF সংক্রান্ত সব কাজ: ডাউনলোড, অফলাইন সংরক্ষণ, পেজ সংখ্যা/থাম্বনেইল তৈরি।
 */
object PdfStore {

    fun pdfDir(context: Context): File {
        val base = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        return File(base, "hsc_guide_pdfs").apply { if (!exists()) mkdirs() }
    }

    fun thumbDir(context: Context): File = File(context.filesDir, "pdf_thumbs").apply { if (!exists()) mkdirs() }

    fun fileFor(context: Context, subjectId: String, chapterName: String, lectureId: Int): File {
        val key = "$subjectId|$chapterName|$lectureId".hashCode().toString()
        return File(pdfDir(context), "sheet_${subjectId}_${key}_$lectureId.pdf")
    }

    fun thumbFor(context: Context, pdf: File): File =
        File(thumbDir(context), pdf.nameWithoutExtension + ".png")

    fun isPdfValid(file: File?): Boolean {
        if (file == null || !file.exists() || !file.canRead() || file.length() < 800) return false
        if (file.path.endsWith(".tmp")) return false
        return try {
            file.inputStream().use { s ->
                val head = ByteArray(4)
                val n = s.read(head)
                n >= 4 && String(head, 0, 4) == "%PDF"
            }
        } catch (e: Exception) {
            false
        }
    }

    /** একটি PDF-এর পেজ সংখ্যা */
    fun pageCount(file: File): Int = try {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { it.pageCount }
        }
    } catch (e: Exception) {
        0
    }

    /** প্রথম পৃষ্ঠার থাম্বনেইল তৈরি (একবারই, পরে ক্যাশ থেকে) */
    fun ensureThumbnail(context: Context, pdf: File): Bitmap? {
        val out = thumbFor(context, pdf)
        if (out.exists()) {
            return android.graphics.BitmapFactory.decodeFile(out.path)
        }
        return try {
            ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (renderer.pageCount <= 0) return null
                    renderer.openPage(0).use { page ->
                        val w = 260
                        val h = (w.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        try {
                            FileOutputStream(out).use { bmp.compress(Bitmap.CompressFormat.PNG, 88, it) }
                        } catch (_: Exception) {
                        }
                        bmp
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    fun sizeLabel(bytes: Long): String {
        if (bytes <= 0) return "0 MB"
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.2f MB", mb)
    }

    fun dateLabel(millis: Long): String {
        if (millis <= 0) return "-"
        return SimpleDateFormat("MMM d", Locale.ENGLISH).format(Date(millis))
    }

    fun nowLabel(): String = SimpleDateFormat("MMM d, HH:mm", Locale.ENGLISH).format(Date())

    suspend fun download(
        context: Context,
        rawLink: String,
        subjectId: String,
        chapterName: String,
        lectureId: Int,
        onProgress: (Int, String) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        val direct = StudyUtils.driveDirectUrl(rawLink)
        if (direct.isBlank()) return@withContext null
        val target = fileFor(context, subjectId, chapterName, lectureId)
        val tmp = File(target.parentFile, target.name + ".tmp")
        try {
            onProgress(3, "সংযোগ হচ্ছে…")
            var url = direct
            var conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 20000
                readTimeout = 60000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile)")
            }
            // Drive এর "ভাইরাস স্ক্যান" পেজ হলে confirm টোকেন নিতে হয়
            if (conn.responseCode in 300..399) {
                val loc = conn.getHeaderField("Location")
                if (!loc.isNullOrBlank()) {
                    conn = (URL(loc).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 20000; readTimeout = 60000
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile)")
                    }
                }
            }
            if (conn.responseCode !in 200..299) {
                onProgress(0, "ডাউনলোড ব্যর্থ (কোড ${conn.responseCode})")
                return@withContext null
            }
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                FileOutputStream(tmp).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var read: Int
                    var done = 0L
                    var last = -1
                    while (input.read(buf).also { read = it } != -1) {
                        output.write(buf, 0, read)
                        done += read
                        if (total > 0) {
                            val p = ((done * 100) / total).toInt().coerceIn(0, 100)
                            if (p != last) {
                                last = p
                                onProgress(p, "ডাউনলোড হচ্ছে… $p%  (${sizeLabel(done)} / ${sizeLabel(total)})")
                            }
                        }
                    }
                }
            }
            if (!isPdfValid(tmp)) {
                tmp.delete()
                onProgress(0, "ফাইলটি PDF নয় — লিংক ঠিক আছে কি না দেখুন")
                return@withContext null
            }
            if (target.exists()) target.delete()
            tmp.renameTo(target)
            onProgress(100, "ডাউনলোড সম্পন্ন ✓")
            target
        } catch (e: Exception) {
            tmp.delete()
            onProgress(0, "ডাউনলোড ব্যর্থ: ${e.message ?: "নেটওয়ার্ক সমস্যা"}")
            null
        }
    }

    fun copyUriToFile(context: Context, uri: Uri, dest: File): Boolean = try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dest).use { input.copyTo(it) }
        }
        isPdfValid(dest)
    } catch (e: Exception) {
        false
    }

    fun delete(file: File?) {
        try {
            file?.delete()
        } catch (_: Exception) {
        }
    }
}
