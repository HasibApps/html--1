package com.hasib.guide.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasib.guide.data.FavoriteItem
import com.hasib.guide.data.PdfEntry
import com.hasib.guide.model.StudyUtils
import com.hasib.guide.model.ThemeMode
import com.hasib.guide.ui.GuideViewModel
import com.hasib.guide.ui.components.AdminPasswordDialog
import com.hasib.guide.ui.components.ConfirmDialog
import com.hasib.guide.ui.screens.collectAsStateSafe
import com.hasib.guide.util.PdfStore
import java.io.File

/**
 * সেটিংস স্ক্রিন — এখানেই (মূল পেজ থেকে সরিয়ে) "অফলাইন PDF" যোগ করা হয়েছে।
 * ট্যাব: সেটিংস | ডাউনলোড (ভিডিও) | অফলাইন PDF | ফেভারিট | ব্যাকআপ
 */
@Composable
fun SettingsScreen(
    vm: GuideViewModel,
    onBack: () -> Unit,
    onOpenPdf: (PdfEntry) -> Unit,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(initialTab) }
    val themeMode by vm.themeMode.collectAsStateSafe(vm)
    val isAdmin by vm.isAdmin.collectAsStateSafe(vm)
    val favorites by vm.favorites.collectAsStateSafe(vm)
    val context = LocalContext.current

    var showLogin by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    var showDeleteAllPdf by remember { mutableStateOf(false) }
    var showFavDelete by remember { mutableStateOf<FavoriteItem?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { it.write(vm.exportJson().toByteArray()) }
                vm.markBackupDone()
                vm.showToast("ব্যাকআপ ফাইল সেভ হয়েছে ✓")
            } catch (e: Exception) {
                vm.showToast("সেভ করা যায়নি")
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (text != null) vm.importJson(text)
            } catch (e: Exception) {
                vm.showToast("ফাইল পড়া যায়নি")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান", tint = MaterialTheme.colorScheme.onSurface)
                }
                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "সেটিংস ও কন্ট্রোল",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        ScrollableTabRow(
            selectedTabIndex = tab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = Color(0xFF2563EB),
            edgePadding = 10.dp,
            indicator = { p ->
                if (tab in p.indices) {
                    TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(p[tab]), color = Color(0xFF2563EB))
                }
            }
        ) {
            listOf("সেটিংস", "ভিডিও ডাউনলোড", "অফলাইন PDF", "ফেভারিট", "ব্যাকআপ").forEachIndexed { i, label ->
                Tab(
                    selected = tab == i,
                    onClick = { tab = i },
                    text = {
                        Text(
                            label,
                            fontSize = 11.sp,
                            fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (tab) {
            0 -> SettingsTab(
                vm = vm,
                themeMode = themeMode,
                isAdmin = isAdmin,
                onTheme = { vm.setTheme(it) },
                onAdmin = { if (isAdmin) vm.lockAdmin() else showLogin = true },
                onExport = { exportLauncher.launch("hsc_guide_backup.json") },
                onImport = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                onReset = { showReset = true },
                onOpenOfflinePdf = { tab = 2 },
                lastBackup = vm.lastBackupAt()
            )
            1 -> DownloadsTab(vm = vm)
            2 -> OfflinePdfTab(
                vm = vm,
                onOpenPdf = onOpenPdf,
                onDeleteAll = { showDeleteAllPdf = true }
            )
            3 -> FavoritesTab(
                favorites = favorites,
                onDelete = { showFavDelete = it },
                onOpen = { vm.openSubject(it) }
            )
            4 -> BackupTab(vm = vm, onExport = { exportLauncher.launch("hsc_guide_backup.json") }, onImport = { importLauncher.launch(arrayOf("application/json", "*/*")) })
        }
    }

    if (showLogin) {
        AdminPasswordDialog(
            actionName = "অ্যাডমিন মোড",
            onDismiss = { showLogin = false },
            onUnlocked = { vm.verifyAdmin("hasib99"); showLogin = false; vm.showToast("অ্যাডমিন মোড চালু ✓") }
        )
    }

    if (showReset) {
        ConfirmDialog(
            title = "সব ডাটা রিসেট করবেন?",
            message = "বিষয়, অধ্যায়, PDF তালিকা ও ফেভারিট সব ডিফল্টে ফিরে যাবে। এই কাজ ফেরানো যাবে না।",
            confirmText = "রিসেট করুন",
            onDismiss = { showReset = false },
            onConfirm = { vm.resetData(); showReset = false }
        )
    }

    if (showDeleteAllPdf) {
        ConfirmDialog(
            title = "সব অফলাইন PDF মুছবেন?",
            message = "ডাউনলোড করা সব PDF ফাইল ফোন থেকে মুছে যাবে (লিংক থেকে আবার ডাউনলোড করা যাবে)।",
            confirmText = "সব ডিলিট",
            onDismiss = { showDeleteAllPdf = false },
            onConfirm = { vm.deleteAllLocalPdfs(); showDeleteAllPdf = false }
        )
    }

    showFavDelete?.let { fav ->
        ConfirmDialog(
            title = "ফেভারিট থেকে বাদ দেবেন?",
            message = fav.lecture.title,
            confirmText = "বাদ দিন",
            onDismiss = { showFavDelete = null },
            onConfirm = { vm.removeFavorite(fav.subjectId, fav.lecture.id); showFavDelete = null }
        )
    }
}

@Composable
private fun SettingsTab(
    vm: GuideViewModel,
    themeMode: ThemeMode,
    isAdmin: Boolean,
    onTheme: (ThemeMode) -> Unit,
    onAdmin: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onReset: () -> Unit,
    onOpenOfflinePdf: () -> Unit,
    lastBackup: Long
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard("থিম") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeChip("ডার্ক", Icons.Default.DarkMode, themeMode == ThemeMode.DARK) { onTheme(ThemeMode.DARK) }
                ThemeChip("লাইট", Icons.Default.LightMode, themeMode == ThemeMode.LIGHT) { onTheme(ThemeMode.LIGHT) }
                ThemeChip("সিস্টেম", Icons.Default.SettingsSuggest, themeMode == ThemeMode.SYSTEM) { onTheme(ThemeMode.SYSTEM) }
            }
        }

        // অফলাইন PDF — মূল পেজ থেকে সরিয়ে এখানে আনা হয়েছে
        SectionCard("সাবস্ক্রিপশন ও স্টোরেজ") {
            ListRow(
                icon = Icons.Default.Download,
                tint = Color(0xFF059669),
                title = "অফলাইন PDF (বিষয়সমূহ)",
                subtitle = "${StudyUtils.toBengaliDigits(vm.allLocalPdfs().size)}টি PDF • ${PdfStore.sizeLabel(vm.totalLocalPdfSize())}",
                onClick = onOpenOfflinePdf
            )
            Spacer(Modifier.height(8.dp))
            ListRow(
                icon = Icons.Default.Star,
                tint = Color(0xFFE11D48),
                title = "ফেভারিট লেকচার",
                subtitle = "${StudyUtils.toBengaliDigits(vm.favorites.value.size)}টি সেভ করা আছে",
                onClick = { }
            )
        }

        SectionCard("অ্যাডমিন") {
            ListRow(
                icon = if (isAdmin) Icons.Default.CheckCircle else Icons.Default.Lock,
                tint = if (isAdmin) Color(0xFF10B981) else Color(0xFFEF4444),
                title = if (isAdmin) "অ্যাডমিন মোড চালু" else "অ্যাডমিন মোড",
                subtitle = if (isAdmin) "এডিট/ম্যাপিং সব ফিচার আনলকড — বন্ধ করতে ট্যাপ করুন"
                else "PDF যোগ, ম্যাপিং ও এডিট করতে পাসওয়ার্ড দিন",
                onClick = onAdmin
            )
        }

        SectionCard("ব্যাকআপ ও রিস্টোর") {
            ListRow(
                icon = Icons.Default.FileDownload,
                tint = Color(0xFF0284C7),
                title = "ডাটা ব্যাকআপ (.json)",
                subtitle = if (lastBackup > 0) "সর্বশেষ: ${PdfStore.dateLabel(lastBackup)}" else "সব ডাটা JSON ফাইলে সেভ করুন",
                onClick = onExport
            )
            Spacer(Modifier.height(8.dp))
            ListRow(
                icon = Icons.Default.Upload,
                tint = Color(0xFF8B5CF6),
                title = "ব্যাকআপ রিস্টোর",
                subtitle = "আগের JSON ফাইল থেকে ডাটা ফিরিয়ে আনুন",
                onClick = onImport
            )
            Spacer(Modifier.height(8.dp))
            ListRow(
                icon = Icons.Default.Restore,
                tint = Color(0xFFEF4444),
                title = "ডাটা রিসেট",
                subtitle = "সব কিছু ডিফল্টে ফিরে যাবে",
                onClick = onReset
            )
        }

        Text(
            "HSC গাইড v2.0 • Kalpurush ফন্ট • ${StudyUtils.toBengaliDigits(7)}টি বিষয়",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun DownloadsTab(vm: GuideViewModel) {
    val downloads = remember(vm.subjects.value) {
        val out = mutableListOf<Pair<File, String>>()
        for (s in vm.subjects.value) for (p in s.papers) for (c in p.chapters) for (l in c.lectures) {
            if (l.localVideoPath.isNotBlank()) {
                val f = File(l.localVideoPath)
                if (f.exists()) out.add(f to l.title)
            }
        }
        out
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "ভিডিও ডাউনলোড (${StudyUtils.toBengaliDigits(downloads.size)}টি)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (downloads.isEmpty()) {
            EmptyState(Icons.Default.Download, "কোনো ভিডিও ডাউনলোড করা নেই", "লেকচার কার্ডের মেনু থেকে ভিডিও ডাউনলোড করুন")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(downloads.size) { i ->
                    val (f, title) = downloads[i]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(PdfStore.sizeLabel(f.length()), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** সেটিংস → অফলাইন PDF তালিকা (পেজে থাকা সব ডাউনলোড করা PDF) */
@Composable
private fun OfflinePdfTab(
    vm: GuideViewModel,
    onOpenPdf: (PdfEntry) -> Unit,
    onDeleteAll: () -> Unit
) {
    val entries = remember(vm.subjects.value, vm.pdfProgress.size) { vm.allLocalPdfs() }
    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "${StudyUtils.toBengaliDigits(entries.size)}টি PDF • ${PdfStore.sizeLabel(vm.totalLocalPdfSize())}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onDeleteAll,
                enabled = entries.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("ডিলিট অল", fontSize = 11.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))

        if (entries.isEmpty()) {
            EmptyState(
                Icons.Default.Description,
                "কোনো অফলাইন PDF নেই",
                "যেকোনো PDF-এর নামের পাশে ⬇ আইকনে চাপলে অফলাইনে সেভ হবে"
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries.size) { i ->
                    val entry = entries[i]
                    val file = vm.localPdf(entry)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE9FBF3),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenPdf(entry) }
                    ) {
                        Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    entry.lecture.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${entry.subjectName} • ${entry.chapterName} • ${PdfStore.sizeLabel(file?.length() ?: entry.lecture.pdfSize)}" +
                                        (if (entry.lecture.pdfPages > 0) " (${StudyUtils.toBengaliDigits(entry.lecture.pdfPages)} পৃষ্ঠা)" else ""),
                                    fontSize = 9.sp,
                                    color = Color(0xFF047857),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { vm.deleteLocalPdf(entry) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "ডিলিট", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesTab(
    favorites: List<FavoriteItem>,
    onDelete: (FavoriteItem) -> Unit,
    onOpen: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Text(
            "${StudyUtils.toBengaliDigits(favorites.size)}টি ফেভারিট",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        if (favorites.isEmpty()) {
            EmptyState(Icons.Default.Star, "কোনো ফেভারিট নেই", "লেকচার কার্ডের ★ আইকনে চাপ দিয়ে ফেভারিট করুন")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(favorites.size) { i ->
                    val fav = favorites[i]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpen(fav.subjectId) }
                    ) {
                        Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFE11D48), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(fav.lecture.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${fav.subjectName} • ${fav.chapterName}",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDelete(fav) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupTab(vm: GuideViewModel, onExport: () -> Unit, onImport: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ডাটা ব্যাকআপ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(
            "অ্যাপের সব বিষয়, অধ্যায়, PDF তালিকা, ফেভারিট ও অগ্রগতি একটি JSON ফাইলে সেভ করুন। " +
                "নতুন ফোনে অ্যাপ ইনস্টল করে সেই ফাইলটি রিস্টোর করলেই সব ডাটা ফিরে আসবে।",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onExport,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
            Icon(Icons.Default.FileDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("ডাটা .json ডাউনলোড", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = onImport,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
            Icon(Icons.Default.Upload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("ব্যাকআপ রিস্টোর", color = Color.White, fontWeight = FontWeight.Bold)
        }

        SectionCard("ফাইল কোথায় থাকে?") {
            Text(
                "• অফলাইন PDF: Android/data/com.hasib.guide/files/Documents/hsc_guide_pdfs\n" +
                    "• ব্যাকআপ JSON: আপনি যেখানে সেভ করতে চান সেখানেই",
                fontSize = 11.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2563EB),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            content()
        }
    }
}

@Composable
private fun ListRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 14.sp)
        }
        Text("›", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ThemeChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color(0xFF2563EB) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) Color(0xFF2563EB) else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyState(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF2563EB).copy(alpha = 0.35f), modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/** StateFlow কে Compose-এ পড়ার ছোট হেল্পার */
@Composable
fun <T> kotlinx.coroutines.flow.StateFlow<T>.collectAsStateSafe(vm: GuideViewModel? = null): androidx.compose.runtime.State<T> =
    androidx.compose.runtime.collectAsState(this)
