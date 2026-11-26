package com.ammaricano.quran.ui.screens.juz

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ammaricano.quran.data.local.LocalRepository
import com.ammaricano.quran.data.model.AyatItem
import com.ammaricano.quran.data.model.BookmarkModel
import com.ammaricano.quran.data.model.JuzItem
import com.ammaricano.quran.data.remote.RetrofitClient
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class JuzVerseItem(
    val surahNum: Int,
    val surahName: String,
    val surahNameArab: String,
    val ayat: AyatItem
)

data class JuzDetailUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val juzInfo: JuzItem? = null,
    val verses: List<JuzVerseItem> = emptyList(),
    val bookmarkedKeys: Set<String> = emptySet()
)

class JuzDetailViewModel(
    application: Application,
    private val juzNumber: Int
) : AndroidViewModel(application) {

    private val localRepo = LocalRepository(application)

    private val _uiState = MutableStateFlow(JuzDetailUiState())
    val uiState: StateFlow<JuzDetailUiState> = _uiState.asStateFlow()

    init {
        loadJuz()
    }

    fun loadJuz() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val juzInfo = localRepo.getJuzList().find { it.number == juzNumber }
                    ?: throw IllegalStateException("Data Juz $juzNumber tidak ditemukan")

                val startSurah = juzInfo.surahIdStart.toIntOrNull()
                    ?: juzInfo.verseStart.substringBefore(":").toIntOrNull()
                    ?: 1
                val startAyat = if (juzInfo.verseStart.contains(":")) {
                    juzInfo.verseStart.substringAfter(":").toIntOrNull() ?: 1
                } else {
                    juzInfo.verseStart.toIntOrNull() ?: 1
                }

                val endSurah = juzInfo.surahIdEnd.toIntOrNull()
                    ?: juzInfo.verseEnd.substringBefore(":").toIntOrNull()
                    ?: 114
                val endAyat = if (juzInfo.verseEnd.contains(":")) {
                    juzInfo.verseEnd.substringAfter(":").toIntOrNull() ?: 999
                } else {
                    juzInfo.verseEnd.toIntOrNull() ?: 999
                }

                val surahDetails = coroutineScope {
                    (startSurah..endSurah).map { sNum ->
                        async { RetrofitClient.apiService.getSurahDetail(sNum).data }
                    }.awaitAll()
                }

                val verses = mutableListOf<JuzVerseItem>()
                for (surah in surahDetails) {
                    for (ayat in surah.ayat) {
                        val afterStart = surah.nomor > startSurah || ayat.nomorAyat >= startAyat
                        val beforeEnd = surah.nomor < endSurah || ayat.nomorAyat <= endAyat
                        if (afterStart && beforeEnd) {
                            verses.add(
                                JuzVerseItem(
                                    surahNum = surah.nomor,
                                    surahName = surah.namaLatin,
                                    surahNameArab = surah.nama,
                                    ayat = ayat
                                )
                            )
                        }
                    }
                }

                val bookmarks = localRepo.getBookmarks()
                    .map { "${it.surahNo}:${it.ayatNo}" }
                    .toSet()

                _uiState.value = JuzDetailUiState(
                    isLoading = false,
                    juzInfo = juzInfo,
                    verses = verses,
                    bookmarkedKeys = bookmarks
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Gagal memuat Juz $juzNumber: ${e.localizedMessage ?: "Cek koneksi internet"}"
                )
            }
        }
    }

    fun toggleBookmark(item: JuzVerseItem) {
        localRepo.toggleBookmark(
            BookmarkModel(
                id = "${item.surahNum}:${item.ayat.nomorAyat}",
                surahNo = item.surahNum,
                surahName = item.surahName,
                ayatNo = item.ayat.nomorAyat,
                teksArab = item.ayat.teksArab,
                teksIndo = item.ayat.teksIndonesia
            )
        )
        val updated = localRepo.getBookmarks().map { "${it.surahNo}:${it.ayatNo}" }.toSet()
        _uiState.value = _uiState.value.copy(bookmarkedKeys = updated)
    }
}
