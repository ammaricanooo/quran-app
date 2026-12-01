package com.ammaricano.quran.ui.screens.juz

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ammaricano.quran.data.local.SettingsStore
import com.ammaricano.quran.service.AudioPlayerManager
import com.ammaricano.quran.ui.components.SettingsBottomSheet
import com.ammaricano.quran.ui.screens.detail.AyatCardItem
import com.ammaricano.quran.ui.screens.detail.MushafContinuousCard
import com.ammaricano.quran.ui.theme.*
import com.ammaricano.quran.util.TajweedParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuzDetailScreen(
    juzNumber: Int,
    viewModel: JuzDetailViewModel,
    audioPlayerManager: AudioPlayerManager,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val settings by SettingsStore.settings.collectAsState()
    val playbackState by audioPlayerManager.playbackState.collectAsState()
    val context = LocalContext.current

    var showSettingsSheet by remember { mutableStateOf(false) }
    var selectedVerseIndex by remember { mutableStateOf<Int?>(null) }

    var showAutoScrollWidget by remember { mutableStateOf(false) }
    var isAutoScrolling by remember { mutableStateOf(false) }
    var autoScrollSpeed by remember { mutableFloatStateOf(1f) }
    val listState = rememberLazyListState()

    val springEasing = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }

    fun playVerseAt(index: Int) {
        if (index !in state.verses.indices) return
        val item = state.verses[index]
        val audioUrl = item.ayat.audio?.get(settings.selectedQariId)
            ?: item.ayat.audio?.get("05")
            ?: item.ayat.audio?.values?.firstOrNull()
        if (audioUrl != null) {
            audioPlayerManager.playAudio(
                url = audioUrl,
                title = "${item.surahName} : ${item.ayat.nomorAyat}",
                subtitle = "Juz $juzNumber • Ayat ${item.ayat.nomorAyat}",
                ayatIndex = index
            )
        }
    }

    DisposableEffect(state.verses) {
        audioPlayerManager.onAyatEndedCallback = {
            val currIdx = audioPlayerManager.playbackState.value.currentAyatIndex
            if (currIdx != null && currIdx + 1 < state.verses.size) {
                playVerseAt(currIdx + 1)
            }
        }
        onDispose {
            audioPlayerManager.onAyatEndedCallback = null
        }
    }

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
                Brush.verticalGradient(colors = listOf(BgPrimary2, BgPrimary))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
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
                            text = "Juz $juzNumber",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "${state.verses.size} Ayat",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue2
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                            Text("Memuat Juz $juzNumber...", color = TextMuted, fontSize = 13.sp)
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
                                onClick = { viewModel.loadJuz() },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }

                    else -> {
                        if (settings.singleCardMode) {
                            // Group consecutive verses by surah
                            val surahGroups = remember(state.verses) {
                                val groups = mutableListOf<Triple<Int, Pair<String, String>, List<Pair<Int, JuzVerseItem>>>>()
                                state.verses.forEachIndexed { idx, v ->
                                    val last = groups.lastOrNull()
                                    if (last == null || last.first != v.surahNum) {
                                        groups.add(
                                            Triple(
                                                v.surahNum,
                                                v.surahName to v.surahNameArab,
                                                mutableListOf(idx to v)
                                            )
                                        )
                                    } else {
                                        (last.third as MutableList).add(idx to v)
                                    }
                                }
                                groups
                            }

                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                surahGroups.forEach { (surahNum, names, indexedVerses) ->
                                    item(key = "banner_$surahNum") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(Brush.linearGradient(listOf(PrimaryBlue, PrimaryBlue2)))
                                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                                                .padding(20.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "MEMASUKI SURAH",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White.copy(alpha = 0.7f),
                                                    letterSpacing = 1.8.sp
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = names.first,
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "$surahNum • ${names.second}",
                                                    fontSize = 12.sp,
                                                    color = Color.White.copy(alpha = 0.85f)
                                                )
                                            }
                                        }
                                    }

                                    item(key = "mushaf_$surahNum") {
                                        val startOffset = indexedVerses.first().first
                                        val ayatOnly = indexedVerses.map { it.second.ayat }
                                        val localPlayingIdx = playbackState.currentAyatIndex?.let { globalIdx ->
                                            val rel = globalIdx - startOffset
                                            if (rel in ayatOnly.indices) rel else null
                                        }
                                        val localSelectedIdx = selectedVerseIndex?.let { globalIdx ->
                                            val rel = globalIdx - startOffset
                                            if (rel in ayatOnly.indices) rel else null
                                        }

                                        MushafContinuousCard(
                                            surahName = names.first,
                                            surahArabicName = names.second,
                                            totalAyat = ayatOnly.size,
                                            tempatTurun = "Juz $juzNumber",
                                            ayatList = ayatOnly,
                                            arabFontSizeSp = settings.arabFontSizeSp,
                                            showTajweed = settings.showTajweed,
                                            playingAyatIndex = localPlayingIdx,
                                            selectedAyatIndex = localSelectedIdx,
                                            onAyatClick = { relIdx -> selectedVerseIndex = startOffset + relIdx }
                                        )
                                    }
                                }

                                item { Spacer(modifier = Modifier.height(140.dp)) }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                itemsIndexed(
                                    state.verses,
                                    key = { _, v -> "${v.surahNum}:${v.ayat.nomorAyat}" }
                                ) { idx, v ->
                                    val isNewSurah = idx == 0 || state.verses[idx - 1].surahNum != v.surahNum
                                    if (isNewSurah) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp)
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(Brush.linearGradient(listOf(PrimaryBlue, PrimaryBlue2)))
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = v.surahName,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "${v.surahNum} • ${v.surahNameArab}",
                                                    fontSize = 12.sp,
                                                    color = Color.White.copy(alpha = 0.85f)
                                                )
                                            }
                                        }
                                    }

                                    val key = "${v.surahNum}:${v.ayat.nomorAyat}"
                                    val isBookmarked = state.bookmarkedKeys.contains(key)
                                    val isPlayingThis = playbackState.currentAyatIndex == idx && playbackState.isPlaying

                                    AyatCardItem(
                                        ayat = v.ayat,
                                        fontSizeArab = settings.arabFontSizeSp.toFloat(),
                                        fontSizeTranslation = settings.translationFontSizeSp.toFloat(),
                                        showLatin = settings.showLatin,
                                        showTranslation = settings.showTranslation,
                                        showTajweed = settings.showTajweed,
                                        isBookmarked = isBookmarked,
                                        isPlaying = isPlayingThis,
                                        onBookmark = { viewModel.toggleBookmark(v) },
                                        onPlayAudio = { playVerseAt(idx) },
                                        onShare = {
                                            val shareText = "${v.ayat.teksArab}\n\n\"${v.ayat.teksIndonesia}\"\n(QS. ${v.surahName}: ${v.ayat.nomorAyat})"
                                            val sendIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, "Bagikan Ayat"))
                                        }
                                    )
                                }

                                item { Spacer(modifier = Modifier.height(140.dp)) }
                            }
                        }
                    }
                }
            }
        }

        // Auto-Scroll Controller Pill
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
                        contentDescription = null,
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
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = TextMuted, modifier = Modifier.size(15.dp))
                }
            }
        }
    }

    // Mushaf Ayat Detail ModalBottomSheet
    val selIdx = selectedVerseIndex
    if (selIdx != null && selIdx in state.verses.indices) {
        val selected = state.verses[selIdx]
        val isBookmarked = state.bookmarkedKeys.contains("${selected.surahNum}:${selected.ayat.nomorAyat}")

        ModalBottomSheet(
            onDismissRequest = { selectedVerseIndex = null },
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
                    Column {
                        Text(
                            text = "Surah ${selected.surahName} : Ayat ${selected.ayat.nomorAyat}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Juz $juzNumber",
                            fontSize = 11.sp,
                            color = PrimaryBlue2
                        )
                    }
                    IconButton(onClick = { selectedVerseIndex = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { playVerseAt(selIdx) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Putar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.toggleBookmark(selected) },
                        shape = RoundedCornerShape(12.dp)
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
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = TajweedParser.buildTajweedAnnotatedString(
                        text = selected.ayat.teksArab,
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
                        text = selected.ayat.teksLatin,
                        fontSize = settings.translationFontSizeSp.sp,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }

                if (settings.showTranslation) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selected.ayat.teksIndonesia,
                        fontSize = settings.translationFontSizeSp.sp,
                        color = TextSubtitle
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(onDismiss = { showSettingsSheet = false })
    }
}
