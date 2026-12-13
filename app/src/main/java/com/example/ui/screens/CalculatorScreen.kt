package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Calculator মেনুর স্ক্রিন — নিচের বটম বার থেকে "ক্যালকুলেটর" বাটনে চাপলে
 * MainActivity-র Scaffold-এর ভেতর এটাই দেখায় (অ্যাপের বাকি স্ক্রিনের মতোই)।
 */
@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context -> CalculatorWebViewFactory.create(context) },
        modifier = modifier.fillMaxSize(),
        onRelease = { it.destroy() }
    )
}
