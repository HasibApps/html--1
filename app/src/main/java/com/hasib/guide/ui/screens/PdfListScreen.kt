package com.hasib.guide.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hasib.guide.data.PdfEntry
import com.hasib.guide.model.Chapter
import com.hasib.guide.model.Lecture
import com.hasib.guide.model.Paper
import com.hasib.guide.model.StudyUtils
import com.hasib.guide.model.Subject
import com.hasib.guide.ui.GuideViewModel
import com.hasib.guide.ui.LectureFilter
import com.hasib.guide.ui.components.AddPdfDialog
import com.hasib.guide.ui.components.AdminPasswordDialog
import com.hasib.guide.ui.components.ConfirmDialog
import com.hasib.guide.ui.components.MappingDialog
import com.hasib.guide.ui.components.TextInputDialog
import com.hasib.guide.ui.theme.AmberPending
import com.hasib.guide.ui.theme.BlueBrand
import com.hasib.guide.ui.theme.DangerRed
import com.hasib.guide.ui.theme.EmeraldBrand
import com.hasib.guide.ui.theme.SkyBlue
import com.hasib.guide.ui.theme.VioletTag

/**
 * Image_04 স্টাইলের সাবজেক্ট পেজ (আগের Image_03 এর জায়গায়)।
 * রেফারেন্স অ্যাপের সব ফিচার: পেপার ট্যাব, অধ্যায় চিপ, সার্চ, ফিল্টার,
 * অ্যাডমিন-প্রোটেক্টেড ম্যাপিং / অধ্যায় ম্যানেজমেন্ট, নোটস, PDF কার্ড।
 */
@Composable
fun PdfListScreen(
    subject: Subject,
    vm: GuideViewModel,
    onBack: () -> Unit,
    onOpenPdf: (PdfEntry) -> Unit,
    onOpenOnlinePdf: (PdfEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin by vm.isAdmin.collectAsStateSafe(vm)
    val query by vm.searchQuery.collectAsStateSafe(vm)
    val filter by vm.filter.collectAsStateSafe(vm)

    val localContext = androidx.compose.ui.platform.LocalContext.current
    var pendingAction by remember { mutableStateOf<String?>(null) }
    var showVideoMap by remember { mutableStateOf(false) }
    var showSheetMap by remember { mutableStateOf(false) }
    var showTitleMap by remember { mutableStateOf(false) }
    var showAddChapter by remember { mutableStateOf(false) }
    var showRenameChapter by remember { mutableStateOf(false) }
    var showDeleteChapter by remember { mutableStateOf(false) }
    var showDeleteAll by remember { mutableStateOf(false) }
    var showNotes by remember { mutableStateOf(false) }
    var showAddPdf by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Lecture?>(null) }
    var confirmDelete by remember { mutableStateOf<Lecture?>(null) }
    var importTarget by remember { mutableStateOf<Lecture?>(null) }

    val activePaper: Paper? = subject.papers.getOrNull(subject.activePaperIndex) ?: subject.papers.firstOrNull()
    val chapters: List<Chapter> = activePaper?.chapters ?: emptyList()
    val activeChapter: Chapter? = chapters.getOrNull(subject.activeChapterIndex) ?: chapters.firstOrNull()

    fun guarded(action: String, block: () -> Unit) {
        if (isAdmin) block() else pendingAction = action
    }

    // ফোন থেকে PDF ফাইল বেছে নেওয়া
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val lec = importTarget
        importTarget = null
        if (uri != null && lec != null && activeChapter != null && activePaper != null) {
            vm.importPdfFromDevice(
                PdfEntry(subject.id, subject.name, activePaper.paperName, activeChapter.name, lec),
                uri
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ---------- অ্যাপ বার ----------
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    subject.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { showNotes = true },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldBrand),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.NoteAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("নোটস", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ---------- পেপার ট্যাব ----------
        if (subject.papers.size > 1) {
            ScrollableTabRow(
                selectedTabIndex = subject.activePaperIndex.coerceIn(0, subject.papers.lastIndex),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = EmeraldBrand,
                edgePadding = 16.dp,
                indicator = { positions ->
                    if (subject.activePaperIndex in positions.indices) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(positions[subject.activePaperIndex]),
                            color = EmeraldBrand
                        )
                    }
                }
            ) {
                subject.papers.forEachIndexed { index, paper ->
                    Tab(
                        selected = subject.activePaperIndex == index,
                        onClick = { vm.selectPaper(subject.id, index) },
                        text = {
                            Text(
                                paper.paperName,
                                fontSize = 12.sp,
                                fontWeight = if (subject.activePaperIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
        }

        // ---------- অধ্যায় চিপ (Image_04) ----------
        if (chapters.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                chapters.forEachIndexed { index, ch ->
                    val selected = subject.activeChapterIndex == index
                    val parsed = remember(ch.name) { StudyUtils.parseChapterName(ch.name) }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) Color(0xFF7DD3FC) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { vm.selectChapter(subject.id, index) }
                    ) {
                        Box(modifier = Modifier.padding(3.dp), contentAlignment = Alignment.Center) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .then(
                                        if (selected) Modifier.background(
                                            Brush.horizontalGradient(listOf(SkyBlue, Color(0xFF0369A1)))
                                        ) else Modifier
                                    )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                ) {
                                    if (parsed.cycle.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (selected) Color(0xFFFDE047) else AmberPending,
                                            modifier = Modifier.padding(end = 5.dp)
                                        ) {
                                            Text(
                                                parsed.cycle,
                                                color = Color(0xFF0F172A),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = parsed.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---------- সার্চ ----------
        OutlinedTextField(
            value = query,
            onValueChange = { vm.setSearch(it) },
            placeholder = { Text("PDF খুঁজুন…", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp)
        )

        // ---------- অ্যাডমিন অ্যাকশন বাটন (রেফারেন্স অ্যাপ) ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionButton(
                text = "স্মার্ট লিঙ্ক ম্যাপিং (অধ্যায়)",
                icon = Icons.Default.Link,
                color = BlueBrand,
                solid = true,
                locked = !isAdmin
            ) { guarded("স্মার্ট লিঙ্ক ম্যাপিং (অধ্যায়)") { showVideoMap = true } }

            ActionButton(
                text = "স্মার্ট লিঙ্ক (Lecture Sheet)",
                icon = Icons.Default.Description,
                color = Color(0xFF0284C7),
                solid = true,
                locked = !isAdmin
            ) { guarded("স্মার্ট লিঙ্ক ম্যাপিং Lecture Sheet") { showSheetMap = true } }

            ActionButton(
                text = "টাইটেল ম্যাপিং",
                icon = Icons.Default.EditNote,
                color = VioletTag,
                solid = true,
                locked = !isAdmin
            ) { guarded("টাইটেল ম্যাপিং") { showTitleMap = true } }

            ActionButton(
                text = "+নতুন অধ্যায়",
                icon = Icons.Default.Add,
                color = EmeraldBrand,
                solid = false,
                locked = !isAdmin
            ) { guarded("+নতুন অধ্যায়") { showAddChapter = true } }

            ActionButton(
                text = "নাম পরিবর্তন",
                icon = Icons.Default.Edit,
                color = EmeraldBrand,
                solid = false,
                locked = !isAdmin
            ) { guarded("নাম পরিবর্তন") { showRenameChapter = true } }

            ActionButton(
                text = "অধ্যায় মুছুন",
                icon = Icons.Default.Delete,
                color = DangerRed,
                solid = false,
                locked = !isAdmin
            ) { guarded("অধ্যায় মুছুন") { showDeleteChapter = true } }

            // নতুন PDF যোগ (অ্যাডমিন)
            ActionButton(
                text = "+ নতুন PDF",
                icon = Icons.Default.Add,
                color = EmeraldBrand,
                solid = true,
                locked = !isAdmin
            ) { guarded("নতুন PDF যোগ") { showAddPdf = true } }
        }

        // ---------- ফিল্টার ----------
        val all = activeChapter?.lectures ?: emptyList()
        val completedCount = all.count { it.completed }
        val pendingCount = all.size - completedCount

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = filter == LectureFilter.ALL,
                onClick = { vm.setFilter(LectureFilter.ALL) },
                label = { Text("সব (${StudyUtils.toBengaliDigits(all.size)})", fontSize = 10.sp) }
            )
            FilterChip(
                selected = filter == LectureFilter.PENDING,
                onClick = { vm.setFilter(LectureFilter.PENDING) },
                label = { Text("বাকি (${StudyUtils.toBengaliDigits(pendingCount)})", fontSize = 10.sp) }
            )
            FilterChip(
                selected = filter == LectureFilter.COMPLETED,
                onClick = { vm.setFilter(LectureFilter.COMPLETED) },
                label = { Text("সম্পন্ন (${StudyUtils.toBengaliDigits(completedCount)})", fontSize = 10.sp) }
            )
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = { guarded("সব আইটেম মুছুন") { showDeleteAll = true } },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text("মুছুন", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // ---------- PDF তালিকা ----------
        val shown = all.filter { lec ->
            val okFilter = when (filter) {
                LectureFilter.ALL -> true
                LectureFilter.PENDING -> !lec.completed
                LectureFilter.COMPLETED -> lec.completed
            }
            val okSearch = query.isBlank() || lec.title.contains(query, true) || "${lec.id}".contains(query)
            okFilter && okSearch
        }

        if (shown.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = SkyBlue.copy(alpha = 0.4f), modifier = Modifier.size(54.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (all.isEmpty()) "এখনো কোনো PDF যোগ করা হয়নি।" else "কোনো ফলাফল পাওয়া যায়নি।",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    if (all.isEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "উপরের \"+ নতুন PDF\" বাটন দিয়ে যোগ করুন",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(shown, key = { activeChapter?.name + "_" + it.id }) { lec ->
                    if (activePaper != null && activeChapter != null) {
                        val entry = PdfEntry(subject.id, subject.name, activePaper.paperName, activeChapter.name, lec)
                        PdfCard(
                            entry = entry,
                            vm = vm,
                            onClickTitle = {
                                if (vm.hasLocalPdf(entry)) onOpenPdf(entry) else onOpenOnlinePdf(entry)
                            },
                            onDownload = {
                                vm.downloadPdf(entry)
                            },
                            onEdit = if (isAdmin) ({ editing = lec }) else null,
                            onDelete = if (isAdmin) ({ confirmDelete = lec }) else null,
                            onImport = if (isAdmin) ({ importTarget = lec; importLauncher.launch(arrayOf("application/pdf")) }) else null,
                            onDeleteLocal = { vm.deleteLocalPdf(entry) },
                            onOpenVideo = { url ->
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(url)
                                )
                                try {
                                    localContext.startActivity(intent)
                                } catch (_: Exception) {
                                    vm.showToast("লিংকটি খোলা যায়নি")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // ================= ডায়ালগসমূহ =================

    if (pendingAction != null) {
        AdminPasswordDialog(
            actionName = pendingAction!!,
            onDismiss = { pendingAction = null },
            onUnlocked = {
                val a = pendingAction
                pendingAction = null
                vm.verifyAdmin("hasib99")
                when (a) {
                    "স্মার্ট লিঙ্ক ম্যাপিং (অধ্যায়)" -> showVideoMap = true
                    "স্মার্ট লিঙ্ক ম্যাপিং Lecture Sheet" -> showSheetMap = true
                    "টাইটেল ম্যাপিং" -> showTitleMap = true
                    "+নতুন অধ্যায়" -> showAddChapter = true
                    "নাম পরিবর্তন" -> showRenameChapter = true
                    "অধ্যায় মুছুন" -> showDeleteChapter = true
                    "সব আইটেম মুছুন" -> showDeleteAll = true
                    "নতুন PDF যোগ" -> showAddPdf = true
                }
            }
        )
    }

    if (showVideoMap && activeChapter != null) {
        MappingDialog(
            title = "ভিডিও লিংক ম্যাপিং",
            hint = "প্রতি লাইনে একটি করে ভিডিও লিংক",
            initial = activeChapter.lectures.filter { it.link.isNotBlank() }.joinToString("\n") { it.link },
            help = "প্রতি লাইনে একটি YouTube লিংক দিন। লিংকের ক্রম অনুযায়ী লেকচার তৈরি হবে।",
            onDismiss = { showVideoMap = false },
            onSave = { vm.bulkMapVideoLinks(subject.id, it); showVideoMap = false }
        )
    }

    if (showSheetMap && activeChapter != null) {
        MappingDialog(
            title = "Lecture Sheet / PDF লিংক ম্যাপিং",
            hint = "প্রতি লাইনে একটি PDF লিংক",
            initial = activeChapter.lectures.filter { it.sheetLink.isNotBlank() }.joinToString("\n") { it.sheetLink },
            help = "প্রতি লাইনে একটি PDF লিংক (Drive বা Direct) দিন। যেখানে PDF নেই সেখানে N/A লিখুন।",
            onDismiss = { showSheetMap = false },
            onSave = { vm.bulkMapSheetLinks(subject.id, it); showSheetMap = false }
        )
    }

    if (showTitleMap && activeChapter != null) {
        MappingDialog(
            title = "টাইটেল ম্যাপিং",
            hint = "প্রতি লাইনে একটি টাইটেল",
            initial = activeChapter.lectures.joinToString("\n") { it.title },
            help = "প্রতি লাইনে একটি টাইটেল দিন — ক্রম অনুযায়ী PDF-এর নাম হবে।",
            onDismiss = { showTitleMap = false },
            onSave = { vm.mapLectureTitles(subject.id, it); showTitleMap = false }
        )
    }

    if (showAddChapter) {
        TextInputDialog(
            title = "নতুন অধ্যায় যোগ করুন",
            label = "অধ্যায়ের নাম",
            initial = "",
            confirm = "যোগ করুন",
            onDismiss = { showAddChapter = false },
            onConfirm = { vm.addChapter(subject.id, it); showAddChapter = false }
        )
    }

    if (showRenameChapter && activeChapter != null) {
        TextInputDialog(
            title = "অধ্যায়ের নাম পরিবর্তন",
            label = "নতুন নাম",
            initial = activeChapter.name,
            confirm = "আপডেট",
            onDismiss = { showRenameChapter = false },
            onConfirm = { vm.renameChapter(subject.id, it); showRenameChapter = false }
        )
    }

    if (showDeleteChapter && activeChapter != null) {
        ConfirmDialog(
            title = "অধ্যায় মুছে ফেলার সতর্কতা",
            message = "\"${activeChapter.name}\" অধ্যায়টি কি মুছে ফেলবেন?",
            onDismiss = { showDeleteChapter = false },
            onConfirm = { vm.deleteChapter(subject.id); showDeleteChapter = false }
        )
    }

    if (showDeleteAll && activeChapter != null) {
        ConfirmDialog(
            title = "সব আইটেম মুছবেন?",
            message = "\"${activeChapter.name}\" অধ্যায়ের সব (${StudyUtils.toBengaliDigits(activeChapter.lectures.size)}টি) আইটেম মুছে যাবে।",
            onDismiss = { showDeleteAll = false },
            onConfirm = { vm.deleteAllLectures(subject.id); showDeleteAll = false }
        )
    }

    if (showAddPdf && activeChapter != null) {
        AddPdfDialog(
            onDismiss = { showAddPdf = false },
            onConfirm = { title, link ->
                vm.addPdfEntry(subject.id, title, link)
                showAddPdf = false
            }
        )
    }

    if (showNotes) {
        var notes by remember { mutableStateOf(subject.notes) }
        AlertDialog(
            onDismissRequest = { showNotes = false },
            title = { Text("${subject.name} — নোটস 📝", fontSize = 15.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = { Text("গুরুত্বপূর্ণ সূত্র, টপিক বা নোট লিখে রাখুন…", fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                )
            },
            confirmButton = {
                Button(
                    onClick = { vm.saveNotes(subject.id, notes); showNotes = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand)
                ) { Text("সংরক্ষণ", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showNotes = false }) { Text("বাতিল") } }
        )
    }

    // লেকচার এডিট
    if (editing != null) {
        val lec = editing!!
        var title by remember(lec.id) { mutableStateOf(lec.title) }
        var link by remember(lec.id) { mutableStateOf(lec.link) }
        var sheet by remember(lec.id) { mutableStateOf(lec.sheetLink) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("লেকচার / PDF সম্পাদনা", fontSize = 15.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("টাইটেল") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                    )
                    OutlinedTextField(
                        value = link, onValueChange = { link = it },
                        label = { Text("ভিডিও লিংক (ঐচ্ছিক)") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                    )
                    OutlinedTextField(
                        value = sheet, onValueChange = { sheet = it },
                        label = { Text("PDF লিংক") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.updateLectureLinks(subject.id, lec.id, title, link, sheet)
                        editing = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand)
                ) { Text("সেভ", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("বাতিল") } }
        )
    }

    if (confirmDelete != null) {
        val lec = confirmDelete!!
        ConfirmDialog(
            title = "মুছে ফেলবেন?",
            message = "\"${lec.title}\" মুছে ফেললে এর ডাউনলোড করা PDF-ও মুছে যাবে।",
            onDismiss = { confirmDelete = null },
            onConfirm = {
                vm.deleteLocalPdf(PdfEntry(subject.id, subject.name, activePaper?.paperName ?: "", activeChapter?.name ?: "", lec))
                vm.deleteLecture(subject.id, lec.id)
                confirmDelete = null
            }
        )
    }
}

/** ছোট অ্যাকশন বাটন */
@Composable
private fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    solid: Boolean,
    locked: Boolean,
    onClick: () -> Unit
) {
    if (solid) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = color),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
            modifier = Modifier.height(38.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
            if (locked) {
                Spacer(Modifier.width(3.dp))
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(10.dp))
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
            modifier = Modifier.height(38.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(text, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = color, maxLines = 1)
            if (locked) {
                Spacer(Modifier.width(3.dp))
                Icon(Icons.Default.Lock, contentDescription = null, tint = color.copy(alpha = 0.7f), modifier = Modifier.size(10.dp))
            }
        }
    }
}

/**
 * Image_05 স্টাইলের PDF কার্ড:
 * ছোট থাম্বনেইল + টাইটেল + "অফলাইন রেডি • তারিখ • সাইজ (পৃষ্ঠা)" + ডানে সবুজ টিক
 * টাইটেলের ডান কোণে ডাউনলোড আইকন।
 */
@Composable
fun PdfCard(
    entry: PdfEntry,
    vm: GuideViewModel,
    onClickTitle: () -> Unit,
    onDownload: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onImport: (() -> Unit)?,
    onDeleteLocal: () -> Unit,
    onOpenVideo: (String) -> Unit = {}
) {
    val downloaded = vm.hasLocalPdf(entry)
    val localFile = remember(entry.lecture.localPdfPath, downloaded) { vm.localPdf(entry) }
    val thumbFile = remember(localFile?.absolutePath, downloaded) {
        localFile?.let { com.hasib.guide.util.PdfStore.thumbFor(vm.appContext, it).takeIf { t -> t.exists() } }
    }
    val downloadState = vm.pdfProgress
    val progressKey = entry.subjectId + "|" + entry.chapterName + "|" + entry.lecture.id
    val progress = downloadState[progressKey]
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (downloaded) Color(0xFFE9FBF3) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (downloaded) EmeraldBrand.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickTitle() }
    ) {
        Column {
            Row(
                modifier = Modifier.padding(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // থাম্বনেইল
                Box(
                    modifier = Modifier
                        .width(62.dp)
                        .aspectRatio(0.72f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFF1D7DC), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbFile != null) {
                        AsyncImage(
                            model = thumbFile,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = SkyBlue.copy(alpha = 0.6f), modifier = Modifier.size(24.dp))
                            Text(
                                if (downloaded) "PDF" else "লিংক",
                                fontSize = 8.sp,
                                color = SkyBlue.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // টাইটেল + ডাউনলোড আইকন (টাইটেলের সর্ব ডানে)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.lecture.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        // ⬇ ডাউনলোড আইকন — ক্লিক করলে PDF ডাউনলোড হবে
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(BlueBrand.copy(alpha = 0.1f))
                                .clickable(enabled = progress == null) { onDownload() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Download,
                                contentDescription = "PDF ডাউনলোড",
                                tint = BlueBrand,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // অফলাইন রেডি • তারিখ • সাইজ (পৃষ্ঠা)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (downloaded) Icons.Default.CheckCircle else Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = if (downloaded) EmeraldBrand else AmberPending,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (downloaded) "অফলাইন রেডি" else "অনলাইন",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (downloaded) EmeraldBrand else AmberPending
                        )
                        if (downloaded) {
                            Text(
                                "  •  ${com.hasib.guide.util.PdfStore.dateLabel(entry.lecture.downloadedAt)}" +
                                    "  •  ${com.hasib.guide.util.PdfStore.sizeLabel(entry.lecture.pdfSize)}" +
                                    (if (entry.lecture.pdfPages > 0)
                                        " (${StudyUtils.toBengaliDigits(entry.lecture.pdfPages)} পৃষ্ঠা)" else ""),
                                fontSize = 10.sp,
                                color = EmeraldBrand.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (progress != null) {
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (progress.first / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = BlueBrand,
                            trackColor = BlueBrand.copy(alpha = 0.15f)
                        )
                        Text(progress.second, fontSize = 9.sp, color = BlueBrand, maxLines = 1)
                    }
                }

                // সবুজ টিক (Image_05) + মেনু
                Box(contentAlignment = Alignment.Center) {
                    if (downloaded) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "ডাউনলোডেড",
                            tint = EmeraldBrand,
                            modifier = Modifier.size(26.dp)
                        )
                    } else if (onEdit != null) {
                        IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.MoreVert, contentDescription = "মেনু", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (entry.lecture.completed) "✓ সম্পন্ন (ফিরিয়ে নিন)" else "পড়া সম্পন্ন হিসেবে মার্ক",
                                fontSize = 12.sp
                            )
                        },
                        onClick = { menuOpen = false; vm.toggleCompleted(entry.subjectId, entry.lecture.id) }
                    )
                    if (downloaded) {
                        DropdownMenuItem(
                            text = { Text("অফলাইনে খুলুন", fontSize = 12.sp) },
                            onClick = { menuOpen = false; onClickTitle() }
                        )
                        DropdownMenuItem(
                            text = { Text("ডিলিট (অফলাইন কপি)", fontSize = 12.sp, color = DangerRed) },
                            onClick = { menuOpen = false; onDeleteLocal() }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("অনলাইন PDF দেখুন", fontSize = 12.sp) },
                            onClick = { menuOpen = false; onClickTitle() }
                        )
                    }
                    if (entry.lecture.link.isNotBlank()) {
                        DropdownMenuItem(
                            text = { Text("ভিডিও লিংক খুলুন (YouTube)", fontSize = 12.sp) },
                            onClick = { menuOpen = false; onOpenVideo(entry.lecture.link) }
                        )
                    }
                    if (onEdit != null) {
                        DropdownMenuItem(
                            text = { Text("এডিট", fontSize = 12.sp) },
                            onClick = { menuOpen = false; onEdit() }
                        )
                    }
                    if (onImport != null) {
                        DropdownMenuItem(
                            text = { Text("ফোন থেকে PDF যোগ", fontSize = 12.sp) },
                            onClick = { menuOpen = false; onImport() }
                        )
                    }
                    if (onDelete != null) {
                        DropdownMenuItem(
                            text = { Text("মুছে ফেলুন", fontSize = 12.sp, color = DangerRed) },
                            onClick = { menuOpen = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}

/** StateFlow কে Compose-এ নিরাপদে পড়ার ছোট হেল্পার (lifecycle-aware) */
@Composable
fun <T> kotlinx.coroutines.flow.StateFlow<T>.collectAsStateSafe(vm: GuideViewModel? = null): androidx.compose.runtime.State<T> =
    collectAsState()
