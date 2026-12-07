package com.hasib.guide.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasib.guide.model.Subject
import com.hasib.guide.ui.components.GuideHeader
import com.hasib.guide.ui.components.ProgressDonut
import com.hasib.guide.ui.components.SubjectWaveCard
import com.hasib.guide.ui.theme.AmberPending
import com.hasib.guide.ui.theme.BlueBrand
import com.hasib.guide.ui.theme.DangerRed
import com.hasib.guide.ui.theme.EmeraldBrand
import com.hasib.guide.ui.theme.TealAccent

/**
 * হোম স্ক্রিন — Image_02 অনুযায়ী: গ্লসি নীল হেডার + ২ কলামের ওয়েভ সাবজেক্ট কার্ড
 * + সামগ্রিক অ্যানালিটিক্স কার্ড + ফুটার।
 * (মূল পেজ থেকে "বিষয়সমূহ অফলাইন PDF" বাটন সরানো হয়েছে — সেটি এখন সেটিংসে।)
 */
@Composable
fun HomeScreen(
    subjects: List<Subject>,
    onSubjectClick: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (total, done) = remember(subjects) {
        var t = 0
        var d = 0
        for (s in subjects) for (p in s.papers) for (c in p.chapters) {
            t += c.lectures.size
            d += c.lectures.count { it.completed }
        }
        t to d
    }
    val percent = if (total > 0) ((done.toFloat() / total) * 100).toInt() else 0
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GuideHeader(
            title = "বিষয়সমূহ (পছন্দের বিষয়ে ক্লিক করুন)",
            onSettings = onOpenSettings
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(subjects, key = { it.id }) { subject ->
                SubjectWaveCard(subject = subject, onClick = { onSubjectClick(subject.id) })
            }

            // অ্যানালিটিক্স কার্ড
            item(span = { GridItemSpan(2) }) {
                AnalyticsCard(
                    percent = percent,
                    completed = done,
                    pending = (total - done).coerceAtLeast(0),
                    onDetails = onOpenAnalytics
                )
            }

            // ফুটার
            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Copyright ©2026 এইটা একটা Educational App.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "The App Create By Hasib Bro",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("contact: ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "@Yyuu43222",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0088CC),
                            modifier = Modifier
                                .clickable {
                                    try {
                                        context.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse("https://t.me/Yyuu43222")
                                            )
                                        )
                                    } catch (_: Exception) {
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    Text("01831410991", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsCard(percent: Int, completed: Int, pending: Int, onDetails: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFE8F1FF),
                    radius = size.width * 0.5f,
                    center = Offset(size.width * 1.02f, size.height * 0.05f)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PieChart, contentDescription = null, tint = EmeraldBrand, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "সামগ্রিক স্টাডি অ্যানালিটিক্স",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldBrand.copy(alpha = 0.13f),
                        border = BorderStroke(1.dp, EmeraldBrand.copy(alpha = 0.4f)),
                        modifier = Modifier.clickable { onDetails() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("view details", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldBrand)
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = EmeraldBrand,
                                modifier = Modifier.size(9.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProgressDonut(percent = percent)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.width(150.dp)) {
                        StatRow("সম্পন্ন আইটেম", completed, EmeraldBrand)
                        StatRow("বাকি আইটেম", pending, AmberPending)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: Int, color: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = color.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 10.sp, color = color, fontWeight = FontWeight.Medium)
            Text(
                com.hasib.guide.model.StudyUtils.toBengaliDigits(value),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
