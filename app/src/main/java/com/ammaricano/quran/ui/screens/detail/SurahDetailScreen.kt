package com.ammaricano.quran.ui.screens.detail

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ammaricano.quran.data.local.SettingsStore
import com.ammaricano.quran.data.model.AyatItem
import com.ammaricano.quran.data.model.TafsirItem
import com.ammaricano.quran.service.AudioPlayerManager
import com.ammaricano.quran.ui.components.GlassCard
import com.ammaricano.quran.ui.components.SettingsBottomSheet
import com.ammaricano.quran.ui.theme.*
import com.ammaricano.quran.util.TajweedParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
    viewModel: SurahDetailViewModel,
    audioPlayerManager: AudioPlayerManager,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val settings by SettingsStore.settings.collectAsState()
    val playbackState by audioPlayerManager.playbackState.collectAsState()
    val context = LocalContext.current

    var showSettingsSheet by remember { mutableStateOf(false) }
    var selectedMushafAyatIndex by remember { mutableStateOf<Int?>(null) }
    var expandedTafsirAyatNo by remember { mutableStateOf<Int?>(null) }

    // Auto-scroll state
    var showAutoScrollWidget by remember { mutableStateOf(false) }
    var isAutoScrolling by remember { mutableStateOf(false) }
    var autoScrollSpeed by remember { mutableFloatStateOf(1f) }
    val listState = rememberLazyListState()

    val springEasing = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }

    // Helper to play a specific ayat index
    fun playAyatAt(index: Int) {
        val detail = state.surahDetail ?: return
        if (index !in detail.ayat.indices) return
        val ayat = detail.ayat[index]
        val audioUrl = ayat.audio?.get(settings.selectedQariId)
            ?: ayat.audio?.get("05")
            ?: ayat.audio?.values?.firstOrNull()
        if (audioUrl != null) {
            audioPlayerManager.playAudio(
                url = audioUrl,
                title = "${detail.namaLatin} : ${ayat.nomorAyat}",
                subtitle = "Ayat ${ayat.nomorAyat}",
                ayatIndex = index
            )
        }
    }

    // Wire auto-advance when an ayat finishes
    DisposableEffect(state.surahDetail) {
        audioPlayerManager.onAyatEndedCallback = {
            val detail = state.surahDetail
            val currIdx = audioPlayerManager.playbackState.value.currentAyatIndex
            if (detail != null && currIdx != null && currIdx + 1 < detail.ayat.size) {
                playAyatAt(currIdx + 1)
            }
        }
        onDispose {
            audioPlayerManager.onAyatEndedCallback = null
        }
    }

    // Auto-scroll loop
    LaunchedEffect(isAutoScrolling, autoScrollSpeed) {
        while (isActive && isAutoScrolling) {
            listState.scrollBy(1.4f * autoScrollSpeed)
            delay(16L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgPrimary2, BgPrimary)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar (Clean & clear in main content)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = state.surahDetail?.namaLatin ?: "Detail Surah",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        state.surahDetail?.let {
                            Text(
                                text = "${it.tempatTurun} • ${it.jumlahAyat} Ayat",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue2
                            )
                        }
                    }
                }

                // Sticky-style Action Pills: Auto-Scroll + Mode Mushaf + Settings
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Auto-scroll toggle
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (showAutoScrollWidget) PrimaryBlue.copy(alpha = 0.25f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (showAutoScrollWidget) PrimaryBlue.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                showAutoScrollWidget = !showAutoScrollWidget
                                if (!showAutoScrollWidget) isAutoScrolling = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Auto Scroll",
                            tint = if (showAutoScrollWidget) PrimaryBlue2 else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Mode Mushaf quick toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (settings.singleCardMode) PrimaryBlue.copy(alpha = 0.25f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (settings.singleCardMode) PrimaryBlue.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                SettingsStore.update { it.copy(singleCardMode = !it.singleCardMode) }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (settings.singleCardMode) "Mushaf" else "Per Ayat",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (settings.singleCardMode) PrimaryBlue2 else Color.White
                        )
                    }

                    // Settings button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .clickable { showSettingsSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Pengaturan",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Switch Tabs: Ayat vs Tafsir (Spring animated colors)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(3.dp)
            ) {
                val isAyat = state.selectedTab == "ayat"
                val ayatTabBg by animateColorAsState(
                    targetValue = if (isAyat) PrimaryBlue else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "ayatTabBg"
                )
                val tafsirTabBg by animateColorAsState(
                    targetValue = if (!isAyat) PrimaryBlue else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "tafsirTabBg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ayatTabBg)
                        .clickable { viewModel.selectTab("ayat") }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Baca Ayat",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAyat) Color.White else TextMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tafsirTabBg)
                        .clickable { viewModel.selectTab("tafsir") }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tafsir Kemenag",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isAyat) Color.White else TextMuted
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                when {
                    state.isLoading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = PrimaryBlue2)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Memuat ayat-ayat suci...", color = TextMuted, fontSize = 13.sp)
                        }
                    }

                    state.error != null -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.error ?: "Terjadi kesalahan",
                                color = Color.White,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadData() },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }

                    state.surahDetail != null -> {
                        val detail = state.surahDetail!!

                        if (state.selectedTab == "ayat") {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Surah Info Hero Banner
                                item {
                                    SurahHeroBanner(
                                        detail = detail,
                                        onPlayFullAudio = {
                                            val audioUrl = detail.audioFull?.get(settings.selectedQariId)
                                                ?: detail.audioFull?.get("05")
                                                ?: detail.audioFull?.values?.firstOrNull()
                                            if (audioUrl != null) {
                                                audioPlayerManager.playAudio(
                                                    url = audioUrl,
                                                    title = "Surah ${detail.namaLatin}",
                                                    subtitle = "Murottal Full Surah"
                                                )
                                            }
                                        }
                                    )
                                }

                                // Bismillah for non-Fatihah & non-At-Taubah
                                if (detail.nomor != 9 && detail.nomor != 1) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                                                fontFamily = AyatFontFamily,
                                                fontSize = settings.arabFontSizeSp.sp,
                                                color = TextPrimary,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                if (settings.singleCardMode) {
                                    // ─── MODE MUSHAF (Semua Ayat Disatukan Mengalir Seperti Al-Qur'an Asli) ───
                                    item(key = "mushaf_card") {
                                        MushafContinuousCard(
                                            surahName = detail.namaLatin,
                                            surahArabicName = detail.nama,
                                            totalAyat = detail.jumlahAyat,
                                            tempatTurun = detail.tempatTurun,
                                            ayatList = detail.ayat,
                                            arabFontSizeSp = settings.arabFontSizeSp,
                                            showTajweed = settings.showTajweed,
                                            playingAyatIndex = playbackState.currentAyatIndex,
                                            selectedAyatIndex = selectedMushafAyatIndex,
                                            onAyatClick = { idx -> selectedMushafAyatIndex = idx }
                                        )
                                    }
                                } else {
                                    // ─── MODE PER AYAT ───
                                    itemsIndexed(detail.ayat, key = { _, it -> it.nomorAyat }) { idx, ayat ->
                                        val isBookmarked = state.bookmarkedAyatNumbers.contains(ayat.nomorAyat)
                                        val isPlayingThis = playbackState.currentAyatIndex == idx && playbackState.isPlaying
                                        val isTafsirExpanded = expandedTafsirAyatNo == ayat.nomorAyat
                                        val tafsirItem = state.tafsirList.find { it.ayat == ayat.nomorAyat }

                                        AyatCardItem(
                                            ayat = ayat,
                                            fontSizeArab = settings.arabFontSizeSp.toFloat(),
                                            fontSizeTranslation = settings.translationFontSizeSp.toFloat(),
                                            showLatin = settings.showLatin,
                                            showTranslation = settings.showTranslation,
                                            showTajweed = settings.showTajweed,
                                            isBookmarked = isBookmarked,
                                            isPlaying = isPlayingThis,
                                            isTafsirExpanded = isTafsirExpanded,
                                            tafsirText = tafsirItem?.teks,
                                            onToggleTafsir = {
                                                expandedTafsirAyatNo = if (isTafsirExpanded) null else ayat.nomorAyat
                                            },
                                            onBookmark = { viewModel.toggleBookmarkAyat(ayat) },
                                            onPlayAudio = { playAyatAt(idx) },
                                            onShare = {
                                                val shareText = "${ayat.teksArab}\n\n\"${ayat.teksIndonesia}\"\n(QS. ${detail.namaLatin}: ${ayat.nomorAyat})"
                                                val sendIntent = Intent().apply {
                                                    action = Intent.ACTION_SEND
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                    type = "text/plain"
                                                }
                                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Ayat"))
                                            }
                                        )
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(140.dp))
                                }
                            }
                        } else {
                            // Tafsir Tab
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(state.tafsirList, key = { it.ayat }) { tafsir ->
                                    TafsirCardItem(tafsir = tafsir)
                                }
                                item {
                                    Spacer(modifier = Modifier.height(120.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // ─── FLOATING AUTO-SCROLL CONTROLLER WIDGET ───
        AnimatedVisibility(
            visible = showAutoScrollWidget,
            enter = fadeIn(tween(220, easing = springEasing)) + expandVertically(tween(220, easing = springEasing)),
            exit = fadeOut(tween(180)) + shrinkVertically(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (playbackState.currentUrl != null) 92.dp else 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BgPrimary2.copy(alpha = 0.95f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (isAutoScrolling) Color(0xFFFBBF24) else Color.White)
                        .clickable { isAutoScrolling = !isAutoScrolling },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAutoScrolling) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isAutoScrolling) "Jeda Auto Scroll" else "Mulai Auto Scroll",
                        tint = BgPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                listOf(0.5f, 1f, 2f, 3f).forEach { spd ->
                    val active = autoScrollSpeed == spd
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) PrimaryBlue else Color.White.copy(alpha = 0.08f))
                            .clickable { autoScrollSpeed = spd }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (spd == spd.toInt().toFloat()) "${spd.toInt()}x" else "${spd}x",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                IconButton(
                    onClick = {
                        isAutoScrolling = false
                        showAutoScrollWidget = false
                    },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup Auto Scroll",
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }

    // ─── MUSHAF AYAT DETAIL MODAL BOTTOM SHEET ───
    val detail = state.surahDetail
    val selIdx = selectedMushafAyatIndex
    if (detail != null && selIdx != null && selIdx in detail.ayat.indices) {
        val selectedAyat = detail.ayat[selIdx]
        val isBookmarked = state.bookmarkedAyatNumbers.contains(selectedAyat.nomorAyat)
        val tafsirItem = state.tafsirList.find { it.ayat == selectedAyat.nomorAyat }
        var showMushafTafsir by remember(selectedAyat.nomorAyat) { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { selectedMushafAyatIndex = null },
            containerColor = BgPrimary2,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = selectedAyat.nomorAyat.toString(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Surah ${detail.namaLatin} : Ayat ${selectedAyat.nomorAyat}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Pilihan aksi & terjemahan ayat",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    IconButton(onClick = { selectedMushafAyatIndex = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Action Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { playAyatAt(selIdx) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Putar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.toggleBookmarkAyat(selectedAyat) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = if (isBookmarked) PrimaryBlue2 else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBookmarked) "Disimpan" else "Simpan", fontSize = 12.sp, color = Color.White)
                    }

                    if (tafsirItem != null) {
                        OutlinedButton(
                            onClick = { showMushafTafsir = !showMushafTafsir },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (showMushafTafsir) "Tutup Tafsir" else "Tafsir",
                                fontSize = 12.sp,
                                color = PrimaryBlue2
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = TajweedParser.buildTajweedAnnotatedString(
                        text = selectedAyat.teksArab,
                        enabled = settings.showTajweed,
                        defaultColor = TextPrimary
                    ),
                    fontFamily = AyatFontFamily,
                    fontSize = settings.arabFontSizeSp.sp,
                    lineHeight = (settings.arabFontSizeSp * 1.85f).sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )

                if (settings.showLatin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = selectedAyat.teksLatin,
                        fontSize = settings.translationFontSizeSp.sp,
                        color = Color.White.copy(alpha = 0.80f),
                        lineHeight = (settings.translationFontSizeSp + 6).sp
                    )
                }

                if (settings.showTranslation) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selectedAyat.teksIndonesia,
                        fontSize = settings.translationFontSizeSp.sp,
                        color = TextSubtitle,
                        lineHeight = (settings.translationFontSizeSp + 7).sp
                    )
                }

                // Progressive Disclosure Tafsir inside Mushaf Sheet
                AnimatedVisibility(
                    visible = showMushafTafsir && tafsirItem != null,
                    enter = fadeIn(tween(260, easing = springEasing)) + expandVertically(tween(300, easing = springEasing)),
                    exit = fadeOut(tween(180)) + shrinkVertically(tween(220))
                ) {
                    tafsirItem?.let { tf ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Tafsir Kemenag",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue2
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tf.teks,
                                fontSize = 13.sp,
                                lineHeight = 21.sp,
                                color = TextSubtitle
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    // Settings Sheet
    if (showSettingsSheet) {
        SettingsBottomSheet(onDismiss = { showSettingsSheet = false })
    }
}

@Suppress("DEPRECATION")
@Composable
fun MushafContinuousCard(
    surahName: String,
    surahArabicName: String,
    totalAyat: Int,
    tempatTurun: String,
    ayatList: List<AyatItem>,
    arabFontSizeSp: Int,
    showTajweed: Boolean,
    playingAyatIndex: Int?,
    selectedAyatIndex: Int?,
    onAyatClick: (Int) -> Unit
) {
    val annotatedMushaf = remember(ayatList, showTajweed, playingAyatIndex, selectedAyatIndex) {
        buildAnnotatedString {
            ayatList.forEachIndexed { idx, item ->
                val isPlaying = playingAyatIndex == idx
                val isSelected = selectedAyatIndex == idx
                val highlightColor = when {
                    isPlaying -> PrimaryBlue.copy(alpha = 0.28f)
                    isSelected -> Color.White.copy(alpha = 0.16f)
                    else -> Color.Transparent
                }

                pushStringAnnotation(tag = "AYAT_IDX", annotation = idx.toString())
                if (showTajweed) {
                    val segs = TajweedParser.parseTajweedAyat(item.teksArab)
                    for (seg in segs) {
                        withStyle(
                            SpanStyle(
                                color = seg.rule?.color ?: Color.White.copy(alpha = 0.95f),
                                background = highlightColor
                            )
                        ) {
                            append(seg.text)
                        }
                    }
                } else {
                    withStyle(
                        SpanStyle(
                            color = Color.White.copy(alpha = 0.95f),
                            background = highlightColor
                        )
                    ) {
                        append(item.teksArab)
                    }
                }

                withStyle(
                    SpanStyle(
                        color = PrimaryBlue2,
                        fontSize = (arabFontSizeSp * 0.85f).sp,
                        background = highlightColor
                    )
                ) {
                    append(" ﴿${TajweedParser.toArabicDigits(item.nomorAyat)}﴾ ")
                }
                pop()
            }
        }
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MUSHAF • $surahName ($surahArabicName)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = PrimaryBlue2,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "$totalAyat Ayat • $tempatTurun",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(16.dp))

        ClickableText(
            text = annotatedMushaf,
            style = TextStyle(
                fontFamily = AyatFontFamily,
                fontSize = arabFontSizeSp.sp,
                lineHeight = (arabFontSizeSp * 2.15f).sp,
                textAlign = TextAlign.Right,
                textDirection = TextDirection.Rtl
            ),
            onClick = { offset ->
                annotatedMushaf.getStringAnnotations(tag = "AYAT_IDX", start = offset, end = offset)
                    .firstOrNull()?.let { ann ->
                        ann.item.toIntOrNull()?.let { idx -> onAyatClick(idx) }
                    }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Ketuk ayat mana saja untuk memutar murottal, membaca arti, tafsir, atau menandai bacaan.",
            fontSize = 11.sp,
            color = TextMuted
        )
    }
}

@Composable
fun SurahHeroBanner(
    detail: com.ammaricano.quran.data.model.SurahDetailData,
    onPlayFullAudio: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PrimaryBlue, PrimaryBlue2)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = detail.namaLatin,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = detail.arti,
                fontSize = 13.sp,
                color = TextSubtitle,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.2f),
                thickness = 1.dp,
                modifier = Modifier.width(180.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${detail.tempatTurun.uppercase()} • ${detail.jumlahAyat} AYAT",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Play Murottal Button
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                    .clickable { onPlayFullAudio() }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Putar Murottal Full",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AyatCardItem(
    ayat: AyatItem,
    fontSizeArab: Float,
    fontSizeTranslation: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    showTajweed: Boolean,
    isBookmarked: Boolean,
    isPlaying: Boolean = false,
    isTafsirExpanded: Boolean = false,
    tafsirText: String? = null,
    onToggleTafsir: () -> Unit = {},
    onBookmark: () -> Unit,
    onPlayAudio: () -> Unit,
    onShare: () -> Unit
) {
    val springEasing = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderAlpha = if (isPlaying) 0.45f else 0.12f
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isPlaying) PrimaryBlue.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.03f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ayat.nomorAyat.toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue2
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (tafsirText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isTafsirExpanded) PrimaryBlue.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                            .clickable { onToggleTafsir() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isTafsirExpanded) "Tutup" else "Tafsir",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isTafsirExpanded) PrimaryBlue2 else TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                IconButton(onClick = onPlayAudio, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Putar Audio",
                        tint = PrimaryBlue2,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onBookmark, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) PrimaryBlue2 else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Arabic Verse with Tajwid & dynamic font size
        Text(
            text = TajweedParser.buildTajweedAnnotatedString(
                text = ayat.teksArab,
                enabled = showTajweed,
                defaultColor = TextPrimary
            ),
            fontFamily = AyatFontFamily,
            fontSize = fontSizeArab.sp,
            lineHeight = (fontSizeArab * 1.85f).sp,
            color = TextPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )

        if (showLatin) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = ayat.teksLatin,
                fontSize = fontSizeTranslation.sp,
                lineHeight = (fontSizeTranslation + 7).sp,
                color = Color.White.copy(alpha = 0.80f)
            )
        }

        if (showTranslation) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = ayat.teksIndonesia,
                fontSize = fontSizeTranslation.sp,
                lineHeight = (fontSizeTranslation + 7).sp,
                color = TextSubtitle
            )
        }

        // Progressive Disclosure Inline Tafsir Accordion
        AnimatedVisibility(
            visible = isTafsirExpanded && tafsirText != null,
            enter = fadeIn(tween(260, easing = springEasing)) + expandVertically(tween(300, easing = springEasing)),
            exit = fadeOut(tween(180)) + shrinkVertically(tween(220))
        ) {
            tafsirText?.let { tf ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.30f))
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Tafsir Kemenag",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue2
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tf,
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        color = TextSubtitle
                    )
                }
            }
        }
    }
}

@Composable
fun TafsirCardItem(tafsir: TafsirItem) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tafsir.ayat.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue2
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Tafsir Ayat ke-${tafsir.ayat}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = tafsir.teks,
            fontSize = 13.sp,
            lineHeight = 22.sp,
            color = TextSubtitle
        )
    }
}
