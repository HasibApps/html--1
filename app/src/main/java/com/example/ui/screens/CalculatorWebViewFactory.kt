package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.annotation.RequiresApi
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat

/**
 * Calculator WebView তৈরি করে — assets/calculator/ ফোল্ডারের বিল্ট
 * ওয়েব অ্যাপটা (Casio fx-991ES PLUS / CalcES emulator) লোড করে।
 *
 * file:// এর বদলে WebViewAssetLoader ব্যবহার করা হয়েছে, কারণ app-এর JS
 * ES module — file:// থেকে লোড করলে CORS-এর কারণে সাদা স্ক্রিন আসতে পারে।
 */
object CalculatorWebViewFactory {

    const val CALCULATOR_URL =
        "https://appassets.androidplatform.net/assets/calculator/index.html"

    fun create(context: Context): WebView {
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler(
                "/assets/",
                WebViewAssetLoader.AssetsPathHandler(context)
            )
            .build()

        return WebView(context).apply {
            webViewClient = LocalContentWebViewClient(assetLoader)

            settings.apply {
                javaScriptEnabled = true               // calculator UI সম্পূর্ণ JS
                domStorageEnabled = true               // settings/history localStorage-এ সেভ হয়
                mediaPlaybackRequiresUserGesture = false // key click sound সাথে সাথে বাজবে
                builtInZoomControls = false            // পেজ zoom অফ (GRAPH mode নিজের pinch সামলায়)
                displayZoomControls = false
                setSupportZoom(false)
                cacheMode = WebSettings.LOAD_DEFAULT
            }

            loadUrl(CALCULATOR_URL)
        }
    }

    private class LocalContentWebViewClient(
        private val assetLoader: WebViewAssetLoader
    ) : WebViewClientCompat() {

        @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
        override fun shouldInterceptRequest(
            view: WebView,
            request: WebResourceRequest
        ): WebResourceResponse? {
            return assetLoader.shouldInterceptRequest(request.url)
        }
    }
}
