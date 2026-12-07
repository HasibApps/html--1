package com.hasib.guide

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import com.hasib.guide.data.PdfEntry
import com.hasib.guide.model.ThemeMode
import com.hasib.guide.ui.GuideViewModel
import com.hasib.guide.ui.screens.AnalyticsScreen
import com.hasib.guide.ui.screens.HomeScreen
import com.hasib.guide.ui.screens.PdfListScreen
import com.hasib.guide.ui.screens.SettingsScreen
import com.hasib.guide.ui.screens.collectAsStateSafe
import com.hasib.guide.ui.theme.HscGuideTheme
import com.hasib.guide.util.PdfStore

class MainActivity : ComponentActivity() {
    private lateinit var vm: GuideViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        vm = ViewModelProvider(this, GuideViewModel.factory(application))[GuideViewModel::class.java]
        setContent {
            val mode by vm.themeMode.collectAsStateSafe(vm)
            val dark = when (mode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            HscGuideTheme(dark = dark) {
                GuideApp(vm)
            }
        }
    }
}

private sealed class Screen {
    data object Home : Screen()
    data class Subject(val id: String) : Screen()
    data class Settings(val tab: Int = 0) : Screen()
    data object Analytics : Screen()
}

@Composable
private fun GuideApp(vm: GuideViewModel) {
    val subjects by vm.subjects.collectAsStateSafe(vm)
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val context = LocalContext.current

    // টোস্ট মেসেজ
    LaunchedEffect(Unit) {
        vm.toast.collect { msg ->
            try {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
            }
        }
    }

    BackHandler(enabled = screen !is Screen.Home) {
        screen = Screen.Home
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        val content = Modifier
            .fillMaxSize()
            .padding(padding)

        fun openOffline(entry: PdfEntry) {
            val file = vm.localPdf(entry) ?: run {
                vm.showToast("ফাইল পাওয়া যায়নি — আবার ডাউনলোড করুন")
                return
            }
            context.startActivity(
                Intent(context, PdfActivity::class.java)
                    .putExtra("path", file.absolutePath)
                    .putExtra("title", entry.lecture.title)
            )
        }

        fun openOnline(entry: PdfEntry) {
            val link = entry.lecture.sheetLink
            if (link.isBlank()) {
                vm.showToast("এই PDF-এর লিংক সেট করা নেই")
                return
            }
            context.startActivity(
                Intent(context, PdfWebActivity::class.java)
                    .putExtra("url", link)
                    .putExtra("title", entry.lecture.title)
            )
        }

        when (val s = screen) {
            Screen.Home -> HomeScreen(
                subjects = subjects,
                onSubjectClick = { vm.openSubject(it); screen = Screen.Subject(it) },
                onOpenSettings = { screen = Screen.Settings(0) },
                onOpenAnalytics = { screen = Screen.Analytics },
                modifier = content
            )

            is Screen.Subject -> {
                val subject = subjects.firstOrNull { it.id == s.id }
                if (subject == null) {
                    HomeScreen(
                        subjects = subjects,
                        onSubjectClick = { vm.openSubject(it); screen = Screen.Subject(it) },
                        onOpenSettings = { screen = Screen.Settings(0) },
                        onOpenAnalytics = { screen = Screen.Analytics },
                        modifier = content
                    )
                } else {
                    PdfListScreen(
                        subject = subject,
                        vm = vm,
                        onBack = { screen = Screen.Home },
                        onOpenPdf = { openOffline(it) },
                        onOpenOnlinePdf = { openOnline(it) },
                        modifier = content
                    )
                }
            }

            is Screen.Settings -> SettingsScreen(
                vm = vm,
                onBack = { screen = Screen.Home },
                onOpenPdf = { openOffline(it) },
                initialTab = s.tab,
                modifier = content
            )

            Screen.Analytics -> AnalyticsScreen(
                subjects = subjects,
                onBack = { screen = Screen.Home },
                onOpen = { vm.openSubject(it); screen = Screen.Subject(it) },
                modifier = content
            )
        }
    }
}
