package com.ammaricano.quran

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ammaricano.quran.service.AudioPlayerManager
import com.ammaricano.quran.ui.components.AudioPlayerBottomBar
import com.ammaricano.quran.ui.components.BottomNavBar
import com.ammaricano.quran.ui.components.LainnyaBottomSheet
import com.ammaricano.quran.ui.components.NavItem
import com.ammaricano.quran.ui.components.SettingsBottomSheet
import com.ammaricano.quran.ui.screens.artikel.ArtikelScreen
import com.ammaricano.quran.ui.screens.artikel.ArtikelViewModel
import com.ammaricano.quran.ui.screens.asmaulhusna.AsmaulHusnaScreen
import com.ammaricano.quran.ui.screens.asmaulhusna.AsmaulHusnaViewModel
import com.ammaricano.quran.ui.screens.bookmark.BookmarkScreen
import com.ammaricano.quran.ui.screens.bookmark.BookmarkViewModel
import com.ammaricano.quran.ui.screens.detail.SurahDetailScreen
import com.ammaricano.quran.ui.screens.detail.SurahDetailViewModel
import com.ammaricano.quran.ui.screens.doa.DoaScreen
import com.ammaricano.quran.ui.screens.doa.DoaViewModel
import com.ammaricano.quran.ui.screens.dzikir.DzikirScreen
import com.ammaricano.quran.ui.screens.dzikir.DzikirViewModel
import com.ammaricano.quran.ui.screens.hadits.HaditsScreen
import com.ammaricano.quran.ui.screens.hadits.HaditsViewModel
import com.ammaricano.quran.ui.screens.home.HomeScreen
import com.ammaricano.quran.ui.screens.home.HomeViewModel
import com.ammaricano.quran.ui.screens.jadwal.JadwalScreen
import com.ammaricano.quran.ui.screens.jadwal.JadwalViewModel
import com.ammaricano.quran.ui.screens.juz.JuzDetailScreen
import com.ammaricano.quran.ui.screens.juz.JuzDetailViewModel
import com.ammaricano.quran.ui.screens.juz.JuzScreen
import com.ammaricano.quran.ui.screens.juz.JuzViewModel
import com.ammaricano.quran.ui.screens.kuis.KuisScreen
import com.ammaricano.quran.ui.screens.kuis.KuisViewModel
import com.ammaricano.quran.ui.screens.kultum.KultumScreen
import com.ammaricano.quran.ui.screens.kultum.KultumViewModel
import com.ammaricano.quran.ui.screens.maulid.MaulidScreen
import com.ammaricano.quran.ui.screens.maulid.MaulidViewModel
import com.ammaricano.quran.ui.screens.murottal.MurottalScreen
import com.ammaricano.quran.ui.screens.murottal.MurottalViewModel
import com.ammaricano.quran.ui.screens.profil.ProfilScreen
import com.ammaricano.quran.ui.screens.profil.ProfilViewModel
import com.ammaricano.quran.ui.screens.robithoh.RobithohScreen
import com.ammaricano.quran.ui.screens.robithoh.RobithohViewModel
import com.ammaricano.quran.ui.screens.tahlil.TahlilScreen
import com.ammaricano.quran.ui.screens.tahlil.TahlilViewModel
import com.ammaricano.quran.ui.theme.BgPrimary
import com.ammaricano.quran.ui.theme.BgPrimary2
import com.ammaricano.quran.ui.theme.QuranAppTheme

class MainActivity : ComponentActivity() {

    private lateinit var audioPlayerManager: AudioPlayerManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.ammaricano.quran.data.local.SettingsStore.init(this)
        audioPlayerManager = AudioPlayerManager(this)

        setContent {
            QuranAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgPrimary
                ) {
                    MainApp(audioPlayerManager = audioPlayerManager)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioPlayerManager.release()
    }
}

@Composable
fun MainApp(audioPlayerManager: AudioPlayerManager) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavItem.Quran.route
    val context = LocalContext.current

    val playbackState by audioPlayerManager.playbackState.collectAsState()
    var isLainnyaSheetOpen by remember { mutableStateOf(false) }
    var isSettingsSheetOpen by remember { mutableStateOf(false) }

    val mainBottomBarRoutes = listOf(
        NavItem.Quran.route,
        NavItem.Jadwal.route,
        NavItem.Profil.route
    )

    val showBottomBar = currentRoute in mainBottomBarRoutes
    val springEasing = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = NavItem.Quran.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                fadeIn(animationSpec = tween(280, easing = springEasing)) +
                    scaleIn(initialScale = 0.985f, animationSpec = tween(280, easing = springEasing))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(220, easing = springEasing)) +
                    scaleOut(targetScale = 0.995f, animationSpec = tween(220, easing = springEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(280, easing = springEasing)) +
                    scaleIn(initialScale = 0.99f, animationSpec = tween(280, easing = springEasing))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(220, easing = springEasing)) +
                    scaleOut(targetScale = 0.985f, animationSpec = tween(220, easing = springEasing))
            }
        ) {
            // 1. Home (Quran Surah List)
            composable(NavItem.Quran.route) {
                val homeViewModel: HomeViewModel = viewModel()
                HomeScreen(
                    viewModel = homeViewModel,
                    onSurahClick = { nomor ->
                        navController.navigate("surah_detail/$nomor")
                    }
                )
            }

            // 2. Surah Detail
            composable(
                route = "surah_detail/{surahNomor}",
                arguments = listOf(navArgument("surahNomor") { type = NavType.IntType })
            ) { backStackEntry ->
                val surahNomor = backStackEntry.arguments?.getInt("surahNomor") ?: 1
                val detailViewModel: SurahDetailViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            val app = backStackEntry.destination.let {
                                navController.context.applicationContext as android.app.Application
                            }
                            return SurahDetailViewModel(app, surahNomor) as T
                        }
                    }
                )

                SurahDetailScreen(
                    viewModel = detailViewModel,
                    audioPlayerManager = audioPlayerManager,
                    onBack = { navController.popBackStack() }
                )
            }

            // 3. Jadwal Sholat
            composable(NavItem.Jadwal.route) {
                val jadwalViewModel: JadwalViewModel = viewModel()
                JadwalScreen(viewModel = jadwalViewModel)
            }

            // 4. Murottal 30 Juz
            composable("murottal") {
                val murottalViewModel: MurottalViewModel = viewModel()
                MurottalScreen(
                    viewModel = murottalViewModel,
                    audioPlayerManager = audioPlayerManager
                )
            }

            // 5. Profil (User Profile & Google Auth & Bookmarks)
            composable(NavItem.Profil.route) {
                val profilViewModel: ProfilViewModel = viewModel()
                ProfilScreen(
                    viewModel = profilViewModel,
                    onSurahClick = { nomor ->
                        navController.navigate("surah_detail/$nomor")
                    }
                )
            }

            // 6. Asmaul Husna
            composable("asmaul_husna") {
                val asmaulViewModel: AsmaulHusnaViewModel = viewModel()
                AsmaulHusnaScreen(viewModel = asmaulViewModel)
            }

            // 7. Doa Harian
            composable("doa") {
                val doaViewModel: DoaViewModel = viewModel()
                DoaScreen(viewModel = doaViewModel)
            }

            // 8. Dzikir Pagi & Petang
            composable("dzikir") {
                val dzikirViewModel: DzikirViewModel = viewModel()
                DzikirScreen(viewModel = dzikirViewModel)
            }

            // 9. Hadits Arbain
            composable("hadits") {
                val haditsViewModel: HaditsViewModel = viewModel()
                HaditsScreen(
                    viewModel = haditsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 10. Tahlil & Yasin
            composable("tahlil") {
                val tahlilViewModel: TahlilViewModel = viewModel()
                TahlilScreen(
                    viewModel = tahlilViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 11. Juz 1-30
            composable("juz") {
                val juzViewModel: JuzViewModel = viewModel()
                JuzScreen(
                    viewModel = juzViewModel,
                    onJuzClick = { juzNo ->
                        navController.navigate("juz_detail/$juzNo")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 11b. Juz Detail (Mode Mushaf & Per Ayat)
            composable(
                route = "juz_detail/{juzNumber}",
                arguments = listOf(navArgument("juzNumber") { type = NavType.IntType })
            ) { backStackEntry ->
                val juzNumber = backStackEntry.arguments?.getInt("juzNumber") ?: 1
                val juzDetailViewModel: JuzDetailViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            val app = navController.context.applicationContext as android.app.Application
                            return JuzDetailViewModel(app, juzNumber) as T
                        }
                    }
                )
                JuzDetailScreen(
                    juzNumber = juzNumber,
                    viewModel = juzDetailViewModel,
                    audioPlayerManager = audioPlayerManager,
                    onBack = { navController.popBackStack() }
                )
            }

            // 12. Kuis Al-Qur'an
            composable("kuis") {
                val kuisViewModel: KuisViewModel = viewModel()
                KuisScreen(
                    viewModel = kuisViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 13. Doa Rabithah
            composable("robithoh") {
                val robithohViewModel: RobithohViewModel = viewModel()
                RobithohScreen(
                    viewModel = robithohViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // 14. Materi Kultum
            composable("kultum") {
                val kultumViewModel: KultumViewModel = viewModel()
                KultumScreen(
                    viewModel = kultumViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // 15. Artikel Islami
            composable("artikel") {
                val artikelViewModel: ArtikelViewModel = viewModel()
                ArtikelScreen(
                    viewModel = artikelViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // 16. Kumpulan Maulid
            composable("maulid") {
                val maulidViewModel: MaulidViewModel = viewModel()
                MaulidScreen(
                    viewModel = maulidViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // 17. Bookmark Screen (direct route)
            composable("bookmark") {
                val bookmarkViewModel: BookmarkViewModel = viewModel()
                BookmarkScreen(
                    viewModel = bookmarkViewModel,
                    onSurahClick = { nomor ->
                        navController.navigate("surah_detail/$nomor")
                    }
                )
            }
        }

        // Smooth Top & Bottom Edge Fade Gradient Overlays (matching Web)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(28.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BgPrimary2,
                            BgPrimary2.copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(44.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            BgPrimary.copy(alpha = 0.65f),
                            BgPrimary
                        )
                    )
                )
        )

        // Bottom Navigation Bar & Floating Audio Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            AnimatedVisibility(
                visible = playbackState.currentUrl != null,
                enter = fadeIn(tween(240, easing = springEasing)) + slideInVertically(tween(260, easing = springEasing)) { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { it / 2 }
            ) {
                AudioPlayerBottomBar(
                    state = playbackState,
                    onTogglePlayPause = { audioPlayerManager.togglePlayPause() },
                    onCycleSpeed = { audioPlayerManager.cyclePlaybackSpeed() },
                    onCycleLoop = { audioPlayerManager.cycleLoopMode() },
                    onClose = { audioPlayerManager.stop() }
                )
            }

            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    isLainnyaOpen = isLainnyaSheetOpen,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(NavItem.Quran.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenLainnyaSheet = { isLainnyaSheetOpen = true }
                )
            }
        }

        // Modal Bottom Sheet Menu Lainnya
        if (isLainnyaSheetOpen) {
            LainnyaBottomSheet(
                onDismiss = { isLainnyaSheetOpen = false },
                onNavigate = { route ->
                    when (route) {
                        "kiblat" -> {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://qiblafinder.withgoogle.com/"))
                            context.startActivity(intent)
                        }
                        "settings" -> {
                            isSettingsSheetOpen = true
                        }
                        else -> {
                            navController.navigate(route)
                        }
                    }
                }
            )
        }

        // Settings Modal Bottom Sheet
        if (isSettingsSheetOpen) {
            SettingsBottomSheet(
                onDismiss = { isSettingsSheetOpen = false }
            )
        }
    }
}
