package com.hasib.guide.util

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import com.hasib.guide.model.StudyUtils
import java.io.File

/** অ্যান্ড্রয়েডের DownloadManager দিয়ে PDF ফোনের Downloads ফোল্ডারে সেভ */
object Downloader {

    fun saveToDownloads(context: Context, title: String, rawLink: String) {
        val url = StudyUtils.driveDirectUrl(rawLink)
        if (url.isBlank()) {
            Toast.makeText(context, "এই PDF-এর কোনো লিংক সেট করা নেই", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val safeName = title.replace(Regex("[\\\\/:*?\"<>|]"), " ").trim().ifBlank { "document" } + ".pdf"
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(title)
                .setDescription("HSC গাইড থেকে ডাউনলোড")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            Toast.makeText(context, "ডাউনলোড শুরু হয়েছে — Downloads ফোল্ডারে সেভ হবে", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "ডাউনলোড শুরু করা যায়নি: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /** অফলাইন PDF ফাইলটি Downloads ফোল্ডারে কপি করে */
    fun shareLocalToDownloads(context: Context, file: File, title: String) {
        val safeName = title.replace(Regex("[\\\\/:*?\"<>|]"), " ").trim().ifBlank { "document" } + ".pdf"
        val dest = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), safeName)
        try {
            file.copyTo(dest, overwrite = true)
            Toast.makeText(context, "সেভ হয়েছে: Download/$safeName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "সেভ করা যায়নি: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
