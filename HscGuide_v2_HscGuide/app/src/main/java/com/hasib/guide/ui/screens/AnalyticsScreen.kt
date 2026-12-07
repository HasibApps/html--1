package com.hasib.guide.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasib.guide.model.StudyUtils
import com.hasib.guide.model.Subject
import com.hasib.guide.ui.components.ProgressDonut
import com.hasib.guide.ui.components.subjectColors
import com.hasib.guide.ui.theme.AmberPending
import com.hasib.guide.ui.theme.EmeraldBrand

/** বিস্তারিত অ্যানালিটিক্স (রেফারেন্স অ্যাপের DetailedAnalyticsScreen-এর সরল রূপ) */
@Composable
fun AnalyticsScreen(
    subjects: List<Subject>,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var total = 0
    var done = 0
    for (s in subjects) for (p in s.papers) for (c in p.chapters) {
        total += c.lectures.size
        done += c.lectures.count { it.completed }
    }
    val percent = if (total > 0) ((done.toFloat() / total) * 100).toInt() else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান", tint = MaterialTheme.colorScheme.onSurface)
                }
                Icon(Icons.Default.BarChart, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
                Text("বিস্তারিত প্রোগ্রেস", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProgressDonut(percent = percent, size = 88)
                        Spacer(Modifier.width(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("মোট আইটেম: ${StudyUtils.toBengaliDigits(total)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("সম্পন্ন: ${StudyUtils.toBengaliDigits(done)}", fontSize = 12.sp, color = EmeraldBrand, fontWeight = FontWeight.Bold)
                            Text("বাকি: ${StudyUtils.toBengaliDigits((total - done).coerceAtLeast(0))}", fontSize = 12.sp, color = AmberPending, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            items(subjects.size) { idx ->
                val subject = subjects[idx]
                val sTotal = subject.papers.sumOf { p -> p.chapters.sumOf { it.lectures.size } }
                val sDone = subject.papers.sumOf { p -> p.chapters.sumOf { c -> c.lectures.count { it.completed } } }
                val pct = if (sTotal > 0) sDone * 100 / sTotal else 0
                val colors = subjectColors(subject)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpen(subject.id) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(colors.first())
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(subject.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Text(
                                "${StudyUtils.toBengaliDigits(sDone)}/${StudyUtils.toBengaliDigits(sTotal)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.first()
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = colors.first(),
                            trackColor = colors.first().copy(alpha = 0.15f)
                        )
                    }
                }
            }
        }
    }
}
