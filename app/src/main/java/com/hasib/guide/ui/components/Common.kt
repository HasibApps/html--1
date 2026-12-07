package com.hasib.guide.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.hasib.guide.model.StudyUtils
import com.hasib.guide.model.Subject
import com.hasib.guide.ui.theme.AmberPending
import com.hasib.guide.ui.theme.BlueDeep
import com.hasib.guide.ui.theme.EmeraldBrand
import com.hasib.guide.ui.theme.EmeraldDark
import com.hasib.guide.ui.theme.SkyBlue
import com.hasib.guide.ui.theme.VioletTag

/** বিষয়ভিত্তিক রং (রেফারেন্স অ্যাপের মতো) */
fun subjectColors(subject: Subject): List<Color> = when (subject.id) {
    "sub_1" -> listOf(Color(0xFFE11D48), Color(0xFFBE123C))
    "sub_2" -> listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
    "sub_3" -> listOf(Color(0xFFEA580C), Color(0xFFD97706))
    "sub_4" -> listOf(Color(0xFF7C3AED), Color(0xFF6D28D9))
    "sub_5" -> listOf(Color(0xFF16A34A), Color(0xFF15803D))
    "sub_6" -> listOf(Color(0xFF0D9488), Color(0xFF0F766E))
    "sub_7" -> listOf(Color(0xFF2563EB), Color(0xFF0B3B8C))
    else -> listOf(Color(subject.colorStart), Color(subject.colorEnd))
}

fun subjectIcon(subject: Subject): ImageVector = when (subject.icon) {
    "brain" -> Icons.Default.Psychology
    "atom" -> Icons.Default.EmojiObjects
    "flask" -> Icons.Default.Science
    "dna" -> Icons.Default.LocalFlorist
    "calculator" -> Icons.Default.Calculate
    "globe" -> Icons.Default.Language
    "cloud" -> Icons.Default.Cloud
    "edit" -> Icons.Default.Edit
    else -> Icons.Default.MenuBook
}

/**
 * Image_02 স্টাইলের সাবজেক্ট কার্ড:
 * সাদা গ্লসি কার্ড + বাঁ পাশে গোল আইকন + রঙিন ওয়েভ + ডান কোণে তীর বাটন।
 */
@Composable
fun SubjectWaveCard(
    subject: Subject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = subjectColors(subject)
    val main = colors.first()
    val deep = colors.last()
    val subtitle = if (subject.papers.size > 1) "১ম ও ২য় পত্র" else "মূল কোর্স"

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, main.copy(alpha = 0.35f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // উপরে-ডানে হালকা ওয়েভ
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val p1 = Path().apply {
                    moveTo(w * 0.28f, 0f)
                    cubicTo(w * 0.55f, h * 0.18f, w * 0.72f, h * 0.02f, w, h * 0.12f)
                    lineTo(w, 0f)
                    close()
                }
                drawPath(p1, color = main.copy(alpha = 0.13f))
                // নিচের রঙিন ওয়েভ
                val p2 = Path().apply {
                    moveTo(0f, h * 0.82f)
                    cubicTo(w * 0.26f, h * 0.70f, w * 0.40f, h * 1.06f, w * 0.74f, h * 0.94f)
                    cubicTo(w * 0.86f, h * 0.90f, w * 0.94f, h * 0.96f, w, h * 0.90f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    p2,
                    brush = Brush.horizontalGradient(listOf(deep.copy(alpha = 0.92f), main.copy(alpha = 0.55f)))
                )
                // ডান পাশে হালকা গ্লো
                drawCircle(
                    color = main.copy(alpha = 0.10f),
                    radius = w * 0.22f,
                    center = Offset(w * 0.92f, h * 0.24f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // গোল আইকন
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(58.dp)) {
                        drawCircle(
                            brush = Brush.linearGradient(listOf(main, deep)),
                            radius = size.minDimension / 2f
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.6f),
                            radius = size.minDimension / 2f - 1f,
                            style = Stroke(width = 2f)
                        )
                    }
                    if (subject.isTextIcon && subject.icon.length <= 3) {
                        Text(
                            text = subject.icon,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    } else {
                        Icon(
                            imageVector = subjectIcon(subject),
                            contentDescription = subject.name,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // খাড়া রেখা
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(44.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(main.copy(alpha = 0.15f), main.copy(alpha = 0.75f), main.copy(alpha = 0.15f))
                            )
                        )
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        fontSize = if (subject.name.length > 9) 15.sp else 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = deep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ডান পাশের তীর বাটন
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(main, deep)))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "খুলুন",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/** হেডার — Image_02 এর মতো: আইকন + লাইন + টাইটেল + গিয়ার বাটন */
@Composable
fun GuideHeader(
    title: String,
    onSettings: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFE5EFFF),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 1.02f, -size.height * 0.35f)
                )
                // নিচে সরু নীল রেখা
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0xFF2A6BE0).copy(alpha = 0.5f), Color.Transparent)
                    ),
                    topLeft = Offset(0f, size.height - 3f),
                    size = androidx.compose.ui.geometry.Size(size.width, 3f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 10.dp, top = 14.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(38.dp).clickable { onBack() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("←", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                } else {
                    // ছোট বার-চার্ট আইকন (Image_02)
                    val accent = Color(0xFF2563EB)
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(34.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.width(9.dp).height(11.dp).background(accent.copy(alpha = 0.65f), RoundedCornerShape(2.dp)))
                            Box(modifier = Modifier.width(9.dp).height(15.dp).background(accent, RoundedCornerShape(2.dp)))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.width(9.dp).height(20.dp).background(accent, RoundedCornerShape(2.dp)))
                            Box(modifier = Modifier.width(9.dp).height(26.dp).background(accent.copy(alpha = 0.85f), RoundedCornerShape(2.dp)))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(34.dp)
                            .background(Color(0xFFBFD3F5), RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    lineHeight = 20.sp
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(42.dp).clickable { onSettings() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("⚙", fontSize = 21.sp, color = Color(0xFF2563EB))
                    }
                }
            }
        }
    }
}

/** ছোট তথ্য-চিপ */
@Composable
fun InfoChip(text: String, color: Color = EmeraldBrand, icon: String? = null) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Text(icon, fontSize = 10.sp)
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(text, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = color)
        }
    }
}

/** অ্যানালিটিক্সের ডোনাট চার্ট */
@Composable
fun ProgressDonut(percent: Int, size: Int = 96, completedColor: Color = EmeraldBrand, pendingColor: Color = AmberPending) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 13.dp.toPx()
            val sweep = (percent.coerceIn(0, 100) / 100f) * 360f
            drawArc(
                color = Color(0xFFE2E8F0),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            drawArc(
                color = pendingColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            drawArc(
                color = completedColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${StudyUtils.toBengaliDigits(percent)}%",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = "সম্পন্ন", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** YouTube থাম্বনেইল */
@Composable
fun YouTubeThumb(videoUrl: String, modifier: Modifier = Modifier) {
    val id = StudyUtils.extractYouTubeVideoId(videoUrl)
    val thumb = StudyUtils.youTubeThumb(id)
    if (thumb != null) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(thumb).crossfade(true).build(),
            contentDescription = "thumbnail",
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(SkyBlue.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Text("PDF", color = SkyBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}

val CardRadius = 18.dp
val AccentGradient = listOf(BlueDeep, SkyBlue)
val EmeraldGradient = listOf(EmeraldBrand, EmeraldDark)
val VioletGradient = listOf(VioletTag, Color(0xFF6D28D9))
