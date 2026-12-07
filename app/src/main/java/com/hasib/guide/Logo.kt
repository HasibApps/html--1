package com.hasib.guide

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF

/**
 * অ্যাপের লোগো (Play-Store স্টাইল)। আলাদা ছবি ছাড়াই কোডে আঁকা হয়,
 * তাই অ্যাপের সাইজ বাড়ে না।
 */
object Logo {
    private var cache: Bitmap? = null

    fun bitmap(): Bitmap {
        cache?.let { return it }
        val s = 256
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // নীল গোলাকার ব্লু-প্রিন্ট পটভূমি
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D4ED8.toInt() }
        c.drawRoundRect(RectF(0f, 0f, s.toFloat(), s.toFloat()), 58f, 58f, bg)
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3B82F6.toInt() }
        c.drawCircle(s * 0.78f, s * 0.18f, s * 0.42f, glow)

        //.white সার্কেল
        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        c.drawCircle(s / 2f, s * 0.47f, s * 0.3f, white)

        // খোলা বই
        val book = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2A6BE0.toInt() }
        val path = android.graphics.Path().apply {
            moveTo(s * 0.36f, s * 0.35f)
            lineTo(s * 0.47f, s * 0.35f)
            quadraticTo(s * 0.5f, s * 0.35f, s * 0.5f, s * 0.39f)
            lineTo(s * 0.5f, s * 0.62f)
            quadraticTo(s * 0.46f, s * 0.58f, s * 0.4f, s * 0.58f)
            lineTo(s * 0.36f, s * 0.58f)
            close()
        }
        c.drawPath(path, book)
        val path2 = android.graphics.Path().apply {
            moveTo(s * 0.64f, s * 0.35f)
            lineTo(s * 0.53f, s * 0.35f)
            quadraticTo(s * 0.5f, s * 0.35f, s * 0.5f, s * 0.39f)
            lineTo(s * 0.5f, s * 0.62f)
            quadraticTo(s * 0.54f, s * 0.58f, s * 0.6f, s * 0.58f)
            lineTo(s * 0.64f, s * 0.58f)
            close()
        }
        c.drawPath(path2, book)

        // হলুদ টিক
        val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFC107.toInt(); style = Paint.Style.STROKE; strokeWidth = 16f; strokeCap = Paint.Cap.ROUND
        }
        c.drawCircle(s * 0.78f, s * 0.79f, s * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFC107.toInt() })
        val tickPath = android.graphics.Path().apply {
            moveTo(s * 0.71f, s * 0.79f)
            lineTo(s * 0.77f, s * 0.85f)
            lineTo(s * 0.87f, s * 0.72f)
        }
        c.drawPath(tickPath, tick)

        cache = bmp
        return bmp
    }

    /** ছোট থাম্বনেইল (লিস্টে দেখানোর জন্য) */
    fun small(sizePx: Int): Bitmap {
        val full = bitmap()
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        Canvas(out).drawBitmap(full, Rect(0, 0, full.width, full.height), Rect(0, 0, sizePx, sizePx), Paint().apply { isFilterBitmap = true })
        return out
    }
}
