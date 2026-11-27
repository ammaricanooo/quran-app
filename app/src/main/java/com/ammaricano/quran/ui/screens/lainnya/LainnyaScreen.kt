package com.ammaricano.quran.ui.screens.lainnya

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ammaricano.quran.ui.theme.BgPrimary
import com.ammaricano.quran.ui.theme.BgPrimary2
import com.ammaricano.quran.ui.theme.PrimaryBlue
import com.ammaricano.quran.ui.theme.PrimaryBlue2
import com.ammaricano.quran.ui.theme.TextMuted
import com.ammaricano.quran.ui.theme.TextPrimary

data class LainnyaCardItem(
    val name: String,
    val desc: String,
    val icon: ImageVector,
    val route: String,
    val iconColor: Color,
    val bgTint: Color
)

@Composable
fun LainnyaScreen(
    onNavigate: (String) -> Unit
) {
    val menuItems = listOf(
        LainnyaCardItem("Doa Harian", "Kumpulan doa mustajab", Icons.Rounded.MenuBook, "doa", PrimaryBlue2, PrimaryBlue.copy(alpha = 0.14f)),
        LainnyaCardItem("Murottal", "Audio Al-Qur'an 30 Juz", Icons.Rounded.Headphones, "murottal", PrimaryBlue2, PrimaryBlue.copy(alpha = 0.14f)),
        LainnyaCardItem("Daftar 30 Juz", "Baca Al-Qur'an per Juz", Icons.Rounded.Layers, "juz", PrimaryBlue2, PrimaryBlue.copy(alpha = 0.14f)),
        LainnyaCardItem("Dzikir", "Pagi, petang & tasbih", Icons.Rounded.Air, "dzikir", Color(0xFF2DD4BF), Color(0xFF2DD4BF).copy(alpha = 0.14f)),
        LainnyaCardItem("Arah Kiblat", "Penunjuk arah Ka'bah", Icons.Rounded.Explore, "kiblat", Color(0xFF38BDF8), Color(0xFF38BDF8).copy(alpha = 0.14f)),
        LainnyaCardItem("Hadits Arbain", "42 hadits shahih Nawawi", Icons.Rounded.FormatQuote, "hadits", Color(0xFFFB7185), Color(0xFFFB7185).copy(alpha = 0.14f)),
        LainnyaCardItem("Asmaul Husna", "99 nama indah Allah", Icons.Rounded.AutoAwesome, "asmaul_husna", Color(0xFFFBBF24), Color(0xFFFBBF24).copy(alpha = 0.14f)),
        LainnyaCardItem("Tahlil & Yasin", "Susunan doa arwah", Icons.Rounded.Description, "tahlil", Color(0xFFC084FC), Color(0xFFC084FC).copy(alpha = 0.14f)),
        LainnyaCardItem("Doa Robithoh", "Wirid penjalin ukhuwah", Icons.Rounded.VolunteerActivism, "robithoh", Color(0xFF2DD4BF), Color(0xFF2DD4BF).copy(alpha = 0.14f)),
        LainnyaCardItem("Materi Kultum", "Ceramah 7 menit praktis", Icons.Rounded.Mic, "kultum", Color(0xFFF59E0B), Color(0xFFF59E0B).copy(alpha = 0.14f)),
        LainnyaCardItem("Artikel Islami", "Kajian fiqih & tafsir", Icons.Rounded.Newspaper, "artikel", PrimaryBlue2, PrimaryBlue.copy(alpha = 0.14f)),
        LainnyaCardItem("Kitab Maulid", "Diba'i, Barzanji, Burdah", Icons.Rounded.AutoStories, "maulid", Color(0xFFFB7185), Color(0xFFFB7185).copy(alpha = 0.14f)),
        LainnyaCardItem("Kuis Qur'an", "Uji hafalan & wawasan", Icons.Rounded.Gamepad, "kuis", Color(0xFF34D399), Color(0xFF34D399).copy(alpha = 0.14f)),
        LainnyaCardItem("Pengaturan", "Font, Mushaf & Tajwid", Icons.Rounded.Tune, "settings", PrimaryBlue2, PrimaryBlue.copy(alpha = 0.14f))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(BgPrimary2, BgPrimary))
            )
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 42.dp, bottom = 120.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header in Main Content (Clear, no card)
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Menu Lainnya",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "Seluruh fitur & ibadah harian Al-Qur'an Ku",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${menuItems.size} FITUR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = PrimaryBlue2,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            // 2-Column Menu Cards
            items(menuItems, key = { it.name }) { item ->
                val shape = RoundedCornerShape(24.dp)
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    item.bgTint,
                                    Color.White.copy(alpha = 0.03f)
                                )
                            )
                        )
                        .border(1.dp, item.iconColor.copy(alpha = 0.22f), shape)
                        .clickable { onNavigate(item.route) }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(item.iconColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.name,
                                tint = item.iconColor,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.30f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column {
                        Text(
                            text = item.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.desc,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.55f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}
