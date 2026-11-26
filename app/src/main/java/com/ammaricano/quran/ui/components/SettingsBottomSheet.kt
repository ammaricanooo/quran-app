package com.ammaricano.quran.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.ammaricano.quran.data.local.SettingsStore
import com.ammaricano.quran.util.TajweedParser
import com.ammaricano.quran.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) { SettingsStore.init(context) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val settings by SettingsStore.settings.collectAsState()

    val arabSizeLabels = listOf("Sangat Kecil", "Kecil", "Standar", "Besar", "Sangat Besar")
    val translationSizeLabels = listOf("Sangat Kecil", "Kecil", "Standar", "Besar", "Sangat Besar")

    val arabFontSizeSp = settings.arabFontSizeSp.sp
    val transFontSizeSp = settings.translationFontSizeSp.sp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BgPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(BorderGlassTop)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = PrimaryBlue2,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Pengaturan Tampilan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                TextButton(
                    onClick = { SettingsStore.reset() }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = TextMuted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset", color = TextMuted, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Preview Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, BorderGlass, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceGlass)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pratinjau Teks Ayat",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = TajweedParser.buildTajweedAnnotatedString(
                            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                            enabled = settings.showTajweed,
                            defaultColor = TextPrimary
                        ),
                        fontFamily = AyatFontFamily,
                        fontSize = arabFontSizeSp,
                        color = TextPrimary,
                        textAlign = TextAlign.End,
                        lineHeight = arabFontSizeSp * 1.7f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (settings.showLatin) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Bismillāhir-raḥmānir-raḥīm(i)",
                            fontSize = transFontSizeSp,
                            color = TextGold
                        )
                    }
                    if (settings.showTranslation) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang.",
                            fontSize = transFontSizeSp,
                            color = TextSubtitle
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Arab font size slider
            Text(
                text = "Ukuran Tulisan Arab: ${arabSizeLabels[settings.arabFontSizeLevel - 1]}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Slider(
                value = settings.arabFontSizeLevel.toFloat(),
                onValueChange = { level ->
                    SettingsStore.update { it.copy(arabFontSizeLevel = level.toInt()) }
                },
                valueRange = 1f..5f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryBlue2,
                    activeTrackColor = PrimaryBlue,
                    inactiveTrackColor = SurfaceGlass
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Translation font size slider
            Text(
                text = "Ukuran Terjemahan: ${translationSizeLabels[settings.translationFontSizeLevel - 1]}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Slider(
                value = settings.translationFontSizeLevel.toFloat(),
                onValueChange = { level ->
                    SettingsStore.update { it.copy(translationFontSizeLevel = level.toInt()) }
                },
                valueRange = 1f..5f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryBlue2,
                    activeTrackColor = PrimaryBlue,
                    inactiveTrackColor = SurfaceGlass
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Mode Mushaf (1 Card)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Gabungkan semua ayat mengalir seperti Al-Qur'an asli",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
                Switch(
                    checked = settings.singleCardMode,
                    onCheckedChange = { enabled ->
                        SettingsStore.update { it.copy(singleCardMode = enabled) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = PrimaryBlue,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SurfaceGlass
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Tajwid Berwarna",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tampilkan warna hukum bacaan tajwid pada ayat",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
                Switch(
                    checked = settings.showTajweed,
                    onCheckedChange = { enabled ->
                        SettingsStore.update { it.copy(showTajweed = enabled) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = PrimaryBlue,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SurfaceGlass
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tampilkan Teks Latin",
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Switch(
                    checked = settings.showLatin,
                    onCheckedChange = { enabled ->
                        SettingsStore.update { it.copy(showLatin = enabled) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = PrimaryBlue,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SurfaceGlass
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tampilkan Terjemahan",
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Switch(
                    checked = settings.showTranslation,
                    onCheckedChange = { enabled ->
                        SettingsStore.update { it.copy(showTranslation = enabled) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = PrimaryBlue,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SurfaceGlass
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Simpan Pengaturan",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
