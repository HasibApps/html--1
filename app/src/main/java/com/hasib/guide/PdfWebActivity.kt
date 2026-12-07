package com.hasib.guide

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hasib.guide.model.StudyUtils

/**
 * অনলাইন PDF ভিউয়ার — Google Drive-এর iframe/preview লিংক সরাসরি WebView-এ খোলে।
 * (HTML-এর <iframe src="…/preview"> এর মতো আচরণ)
 */
class PdfWebActivity : AppCompatActivity() {

    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_web)
        window.statusBarColor = Color.parseColor("#0B3B8C")

        val title = intent.getStringExtra("title") ?: "PDF"
        val url = intent.getStringExtra("url") ?: run { finish(); return }
        findViewById<TextView>(R.id.wTitle).text = title
        findViewById<TextView>(R.id.wUrl).text = url
        findViewById<View>(R.id.wBack).setOnClickListener { finish() }
        findViewById<View>(R.id.wRefresh).setOnClickListener { web.reload() }
        findViewById<View>(R.id.wBrowser).setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                Toast.makeText(this, "ব্রাউজার পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            }
        }

        val progress = findViewById<ProgressBar>(R.id.wProgress)
        web = findViewById(R.id.webView)
        web.setBackgroundColor(Color.WHITE)
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_NO_CACHE
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            userAgentString = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36"
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val u = request?.url ?: return false
                // Drive preview লিংক WebView-এই থাকবে, বাকি লিংক বাইরে
                val scheme = u.scheme ?: return false
                if (scheme == "http" || scheme == "https") {
                    val host = u.host ?: ""
                    return if (host.contains("google.com") || host.contains("googleusercontent.com")) {
                        false
                    } else {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, u)); true
                        } catch (e: Exception) {
                            false
                        }
                    }
                }
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, u)); true
                } catch (e: Exception) {
                    false
                }
            }
        }

        web.loadUrl(StudyUtils.drivePreviewUrl(url))
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
