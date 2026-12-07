package com.hasib.guide

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hasib.guide.model.StudyUtils
import com.hasib.guide.util.PdfStore
import android.widget.LinearLayout
import java.io.File
import java.util.concurrent.Executors

/**
 * অফলাইন PDF ভিউয়ার — পেজ ধরে ধরে স্ক্রল, পিঞ্চ-জুম ও নির্দিষ্ট পেজে যাওয়ার সুবিধা।
 */
class PdfActivity : AppCompatActivity() {

    private var renderer: PdfRenderer? = null
    private var pfd: ParcelFileDescriptor? = null
    private val executor = Executors.newFixedThreadPool(2)
    private var zoom = 1f
    private lateinit var rv: RecyclerView
    private lateinit var adapter: PageAdapter
    private var baseWidth = 1080

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf)
        window.statusBarColor = Color.parseColor("#0B3B8C")

        val title = intent.getStringExtra("title") ?: "PDF"
        val path = intent.getStringExtra("path") ?: run { finish(); return }
        val file = File(path)
        if (!file.exists()) {
            Toast.makeText(this, "ফাইল পাওয়া যায়নি", Toast.LENGTH_SHORT).show(); finish(); return
        }

        findViewById<TextView>(R.id.pTitle).text = title
        findViewById<TextView>(R.id.pMeta).text = PdfStoreMeta.label(file)
        findViewById<View>(R.id.pBack).setOnClickListener { finish() }

        baseWidth = resources.displayMetrics.widthPixels
        pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        renderer = PdfRenderer(pfd!!)
        val count = renderer!!.pageCount

        val lm = LinearLayoutManager(this)
        rv = findViewById(R.id.pages)
        rv.layoutManager = lm
        adapter = PageAdapter(count)
        rv.adapter = adapter

        val et = findViewById<EditText>(R.id.pageNo)
        et.hint = "১-${StudyUtils.toBengaliDigits(count)}"
        findViewById<Button>(R.id.go).setOnClickListener {
            val p = et.text.toString().toIntOrNull()
            if (p != null && p in 1..count) {
                lm.scrollToPositionWithOffset(p - 1, 0)
                (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(et.windowToken, 0)
            } else {
                Toast.makeText(this, "১ থেকে $count এর মধ্যে লিখুন", Toast.LENGTH_SHORT).show()
            }
        }

        val scale = android.view.ScaleGestureDetector(this, object : android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: android.view.ScaleGestureDetector): Boolean {
                zoom = (zoom * detector.scaleFactor).coerceIn(1f, 4f)
                rv.layoutParams.width = (baseWidth * zoom).toInt()
                rv.requestLayout()
                return true
            }

            override fun onScaleEnd(detector: android.view.ScaleGestureDetector) {
                adapter.renderWidth = minOf((baseWidth * zoom).toInt(), 2600)
                adapter.notifyDataSetChanged()
            }
        })
        rv.setOnTouchListener { _, e ->
            scale.onTouchEvent(e)
            false
        }

        // জুম বাটন
        findViewById<View>(R.id.zoomIn).setOnClickListener {
            zoom = (zoom + 0.25f).coerceAtMost(4f)
            rv.layoutParams.width = (baseWidth * zoom).toInt(); rv.requestLayout(); adapter.notifyDataSetChanged()
        }
        findViewById<View>(R.id.zoomOut).setOnClickListener {
            zoom = (zoom - 0.25f).coerceAtLeast(1f)
            rv.layoutParams.width = (baseWidth * zoom).toInt(); rv.requestLayout(); adapter.notifyDataSetChanged()
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean = super.dispatchTouchEvent(ev)

    inner class PageAdapter(val count: Int) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        var renderWidth = 1200
        override fun getItemCount() = count
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
            object : RecyclerView.ViewHolder(
                ImageView(parent.context).apply {
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    adjustViewBounds = true
                    setBackgroundColor(Color.WHITE)
                    setPadding(0, 0, 0, 6)
                }
            ) {}

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val iv = holder.itemView as ImageView
            iv.setImageDrawable(null)
            iv.tag = position
            val w = renderWidth
            iv.minimumHeight = (baseWidth * zoom * 1.4f).toInt()
            executor.execute {
                val bmp = synchronized(this@PdfActivity) {
                    try {
                        val r = renderer ?: return@execute
                        r.openPage(position).use { page ->
                            val b = Bitmap.createBitmap(w, (w.toFloat() * page.height / page.width).toInt(), Bitmap.Config.ARGB_8888)
                            b.eraseColor(Color.WHITE)
                            page.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            b
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
                if (bmp != null) runOnUiThread { if (iv.tag == position) iv.setImageBitmap(bmp) }
            }
        }
    }

    override fun onDestroy() {
        synchronized(this) {
            try { renderer?.close() } catch (_: Exception) {}
            renderer = null
        }
        try { pfd?.close() } catch (_: Exception) {}
        executor.shutdown()
        super.onDestroy()
    }
}

/** ফাইলের মেটা-লেবেল (সাইজ ও পেজ) */
object PdfStoreMeta {
    fun label(file: File): String {
        val pages = try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { it.pageCount }
            }
        } catch (e: Exception) {
            0
        }
        return "${PdfStore.sizeLabel(file.length())} • ${StudyUtils.toBengaliDigits(pages)} পৃষ্ঠা"
    }
}
