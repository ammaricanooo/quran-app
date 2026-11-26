package com.ammaricano.quran.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

data class TajweedRule(
    val id: String,
    val name: String,
    val arabicName: String,
    val description: String,
    val color: Color
)

data class TajweedSegment(
    val text: String,
    val rule: TajweedRule?
)

object TajweedParser {

    val RULES: Map<String, TajweedRule> = mapOf(
        "ghunnah" to TajweedRule(
            id = "ghunnah",
            name = "Ghunnah Musyaddadah",
            arabicName = "غنة مشددة",
            description = "Dengung wajib ditahan 2 harakat pada Nun/Mim bertasydid.",
            color = Color(0xFFF59E0B)
        ),
        "qalqalah_sugra" to TajweedRule(
            id = "qalqalah_sugra",
            name = "Qalqalah Sugra",
            arabicName = "قلقلة صغرى",
            description = "Pantulan suara ringan pada huruf ق، ط، ب، ج، د bersukun di tengah kata.",
            color = Color(0xFF38BDF8)
        ),
        "qalqalah_kubra" to TajweedRule(
            id = "qalqalah_kubra",
            name = "Qalqalah Kubra",
            arabicName = "قلقلة كبرى",
            description = "Pantulan suara kuat saat waqaf pada huruf ق، ط، ب، ج، د.",
            color = Color(0xFF0284C7)
        ),
        "ikhfa" to TajweedRule(
            id = "ikhfa",
            name = "Ikhfa Haqiqi",
            arabicName = "إخفاء حقيقي",
            description = "Menyamarkan Nun mati/Tanwin dengan dengung 2 harakat.",
            color = Color(0xFFFB7185)
        ),
        "idgham_ghunnah" to TajweedRule(
            id = "idgham_ghunnah",
            name = "Idgham Bighunnah",
            arabicName = "إدغام بغنة",
            description = "Memasukkan Nun mati/Tanwin ke huruf ي، ن، م، و disertai dengung.",
            color = Color(0xFF34D399)
        ),
        "idgham_bilaghunnah" to TajweedRule(
            id = "idgham_bilaghunnah",
            name = "Idgham Bilaghunnah",
            arabicName = "إدغام بغير غنة",
            description = "Memasukkan Nun mati/Tanwin ke huruf ل atau ر tanpa dengung.",
            color = Color(0xFF2DD4BF)
        ),
        "iqlab" to TajweedRule(
            id = "iqlab",
            name = "Iqlab",
            arabicName = "إقلاب",
            description = "Mengganti bunyi Nun mati/Tanwin menjadi Mim samar saat bertemu ب.",
            color = Color(0xFFC084FC)
        ),
        "izhar" to TajweedRule(
            id = "izhar",
            name = "Izhar Halqi",
            arabicName = "إظهار حلقي",
            description = "Membaca Nun mati/Tanwin secara jelas tanpa dengung.",
            color = Color(0xFF22D3EE)
        ),
        "ikhfa_syafawi" to TajweedRule(
            id = "ikhfa_syafawi",
            name = "Ikhfa Syafawi",
            arabicName = "إخفاء شفوي",
            description = "Menyamarkan Mim mati saat bertemu ب disertai dengung 2 harakat.",
            color = Color(0xFFE879F9)
        ),
        "idgham_mimi" to TajweedRule(
            id = "idgham_mimi",
            name = "Idgham Mimi",
            arabicName = "إدغام ميمي",
            description = "Memasukkan Mim mati ke huruf Mim berikutnya disertai dengung.",
            color = Color(0xFFA3E635)
        ),
        "izhar_syafawi" to TajweedRule(
            id = "izhar_syafawi",
            name = "Izhar Syafawi",
            arabicName = "إظهار شفوي",
            description = "Membaca Mim mati secara jelas tanpa dengung.",
            color = Color(0xFF818CF8)
        ),
        "alif_lam_syamsiyah" to TajweedRule(
            id = "alif_lam_syamsiyah",
            name = "Alif Lam Syamsiyah",
            arabicName = "إدغام شمسي",
            description = "Lam melebur ke huruf syamsiyah bertasydid berikutnya.",
            color = Color(0xFFFB923C)
        ),
        "alif_lam_qamariyah" to TajweedRule(
            id = "alif_lam_qamariyah",
            name = "Alif Lam Qamariyah",
            arabicName = "إظهار قمري",
            description = "Lam dibaca jelas karena berharakat sukun asli.",
            color = Color(0xFF67E8F9)
        ),
        "mad_wajib" to TajweedRule(
            id = "mad_wajib",
            name = "Mad Wajib / Jaiz / Lazim",
            arabicName = "مد متصل / منفصل / لازم",
            description = "Dibaca panjang 4–6 harakat.",
            color = Color(0xFFF87171)
        ),
        "mad_aridh" to TajweedRule(
            id = "mad_aridh",
            name = "Mad Aridh Lissukun",
            arabicName = "مد عارض للسكون",
            description = "Huruf mad sebelum waqaf di akhir ayat, dibaca 2, 4, atau 6 harakat.",
            color = Color(0xFFF472B6)
        ),
        "mad_asli" to TajweedRule(
            id = "mad_asli",
            name = "Mad Asli (Thabi'i)",
            arabicName = "مد طبيعي",
            description = "Dibaca panjang 2 harakat.",
            color = Color(0xFFFACC15)
        )
    )

    private const val SUKUN = '\u0652'
    private const val SHADDAH = '\u0651'
    private const val MADDAH = '\u0653'
    private const val MADDAH_ALT = '\u06E4'
    private const val DAGGER_ALIF = '\u0670'

    private val TANWIN_CHARS = setOf('\u064B', '\u064C', '\u064D')
    private val TASHKEEL_SET = setOf(
        '\u064B', '\u064C', '\u064D', '\u064E', '\u064F', '\u0650', '\u0651', '\u0652',
        '\u0653', '\u0654', '\u0655', '\u0656', '\u0657', '\u0658', '\u0670', '\u06E4'
    )

    private val QALQALAH_LETTERS = setOf('ق', 'ط', 'ب', 'ج', 'د')
    private val HALQI_LETTERS = setOf('ء', 'ه', 'ع', 'ح', 'غ', 'خ', 'أ', 'إ', 'ا', 'آ')
    private val YANMU_LETTERS = setOf('ي', 'ن', 'م', 'و')
    private val BILAGHUNNAH_LETTERS = setOf('ل', 'ر')
    private val IKHFA_LETTERS = setOf(
        'ت', 'ث', 'ج', 'د', 'ذ', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ف', 'ق', 'ك'
    )
    private val SYAMSIYAH_LETTERS = setOf(
        'ت', 'ث', 'د', 'ذ', 'ر', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ل', 'ن'
    )
    private const val WAQF_CHARS = "ۖۗۚۛۜۙࣖە"

    private data class NextLetterInfo(val letter: Char, val start: Int, val end: Int)
    private data class RawInterval(val start: Int, val end: Int, val rule: TajweedRule)

    private fun getNextLetter(text: String, fromIdx: Int): NextLetterInfo? {
        val n = text.length
        var idx = fromIdx
        while (idx < n && (text[idx] == ' ' || WAQF_CHARS.contains(text[idx]))) {
            idx++
        }
        if (idx >= n) return null

        val letter = text[idx]
        var end = idx + 1
        while (end < n && TASHKEEL_SET.contains(text[end])) {
            end++
        }
        return NextLetterInfo(letter, idx, end)
    }

    fun parseTajweedAyat(text: String): List<TajweedSegment> {
        if (text.isEmpty()) return emptyList()

        val intervals = mutableListOf<RawInterval>()
        val n = text.length

        fun addInterval(start: Int, end: Int, rule: TajweedRule?) {
            if (rule != null && start < end && start >= 0 && end <= n) {
                intervals.add(RawInterval(start, end, rule))
            }
        }

        var i = 0
        while (i < n) {
            val ch = text[i]

            // 1. Mad Panjang
            if (ch == MADDAH || ch == MADDAH_ALT) {
                var start = i - 1
                while (start > 0 && TASHKEEL_SET.contains(text[start]) && text[start] != MADDAH) {
                    start--
                }
                addInterval(maxOf(0, start), i + 1, RULES["mad_wajib"])
                i++
                continue
            }

            // 2. Ghunnah Musyaddadah
            if ((ch == 'ن' || ch == 'م') && i + 1 < n && text[i + 1] == SHADDAH) {
                var end = i + 2
                while (end < n && TASHKEEL_SET.contains(text[end])) end++
                addInterval(i, end, RULES["ghunnah"])
                i = end
                continue
            }

            // 3. Alif Lam Syamsiyah & Qamariyah
            if ((ch == 'ا' || ch == 'ٱ') && i + 1 < n && text[i + 1] == 'ل') {
                if (i + 2 < n && text[i + 2] == SUKUN) {
                    addInterval(i, i + 3, RULES["alif_lam_qamariyah"])
                    i += 3
                    continue
                }
                val afterLam = i + 2
                if (afterLam + 1 < n && SYAMSIYAH_LETTERS.contains(text[afterLam]) && text[afterLam + 1] == SHADDAH) {
                    addInterval(i, i + 2, RULES["alif_lam_syamsiyah"])
                    i += 2
                    continue
                }
            }

            // 4. Qalqalah
            if (QALQALAH_LETTERS.contains(ch)) {
                var nextIdx = i + 1
                var hasSukun = false
                while (nextIdx < n && TASHKEEL_SET.contains(text[nextIdx])) {
                    if (text[nextIdx] == SUKUN) hasSukun = true
                    nextIdx++
                }
                if (hasSukun) {
                    addInterval(i, nextIdx, RULES["qalqalah_sugra"])
                    i = nextIdx
                    continue
                }
                var lookAfter = nextIdx
                var foundWaqfOrEnd = false
                while (lookAfter < n && (text[lookAfter] == ' ' || WAQF_CHARS.contains(text[lookAfter]))) {
                    if (WAQF_CHARS.contains(text[lookAfter])) {
                        foundWaqfOrEnd = true
                        break
                    }
                    lookAfter++
                }
                if (lookAfter >= n || foundWaqfOrEnd) {
                    addInterval(i, nextIdx, RULES["qalqalah_kubra"])
                    i = nextIdx
                    continue
                }
            }

            // 5. Nun Mati & Tanwin
            val isNunSakinah = ch == 'ن' && i + 1 < n && text[i + 1] == SUKUN
            val isTanwin = TANWIN_CHARS.contains(ch)

            if (isNunSakinah || isTanwin) {
                var triggerStart = i
                var triggerEnd = if (isNunSakinah) i + 2 else i + 1

                if (isTanwin) {
                    var s = i - 1
                    while (s >= 0 && TASHKEEL_SET.contains(text[s])) s--
                    if (s >= 0 && text[s] != ' ') triggerStart = s

                    if (triggerEnd < n && text[triggerEnd] == 'ا' &&
                        (triggerEnd + 1 >= n || text[triggerEnd + 1] == ' ' || WAQF_CHARS.contains(text[triggerEnd + 1]))
                    ) {
                        triggerEnd++
                    }
                }

                val nextInfo = getNextLetter(text, triggerEnd)
                if (nextInfo != null) {
                    val nextLetter = nextInfo.letter
                    val between = text.substring(triggerEnd, nextInfo.start)
                    val rule = when {
                        nextLetter == 'ب' || between.contains('\u06E2') || between.contains('\u06ED') ||
                            between.contains('ۢ') || between.contains('ۘ') -> RULES["iqlab"]
                        HALQI_LETTERS.contains(nextLetter) -> RULES["izhar"]
                        YANMU_LETTERS.contains(nextLetter) -> RULES["idgham_ghunnah"]
                        BILAGHUNNAH_LETTERS.contains(nextLetter) -> RULES["idgham_bilaghunnah"]
                        IKHFA_LETTERS.contains(nextLetter) -> RULES["ikhfa"]
                        else -> null
                    }
                    if (rule != null) {
                        addInterval(triggerStart, triggerEnd, rule)
                        i = triggerEnd
                        continue
                    }
                }
            }

            // 6. Mim Mati
            if (ch == 'م' && i + 1 < n && text[i + 1] == SUKUN) {
                val nextInfo = getNextLetter(text, i + 2)
                if (nextInfo != null) {
                    val rule = when (nextInfo.letter) {
                        'ب' -> RULES["ikhfa_syafawi"]
                        'م' -> RULES["idgham_mimi"]
                        else -> RULES["izhar_syafawi"]
                    }
                    addInterval(i, i + 2, rule)
                    i += 2
                    continue
                }
            }

            // 7. Mad Asli
            if (ch == DAGGER_ALIF && (i + 1 >= n || (text[i + 1] != MADDAH && text[i + 1] != MADDAH_ALT))) {
                var s = i - 1
                while (s >= 0 && TASHKEEL_SET.contains(text[s])) s--
                if (s >= 0 && text[s] != ' ') {
                    addInterval(s, i + 1, RULES["mad_asli"])
                    i++
                    continue
                }
            }

            // 8. Mad Aridh Lissukun
            if ((ch == 'ي' || ch == 'و') && i + 1 < n && (text[i + 1] == SUKUN || !TASHKEEL_SET.contains(text[i + 1]))) {
                val nextLetterIdx = i + if (text[i + 1] == SUKUN) 2 else 1
                if (nextLetterIdx < n) {
                    var endOfWord = nextLetterIdx + 1
                    while (endOfWord < n && TASHKEEL_SET.contains(text[endOfWord])) endOfWord++
                    var afterWord = endOfWord
                    while (afterWord < n && (text[afterWord] == ' ' || WAQF_CHARS.contains(text[afterWord]))) afterWord++
                    if (afterWord >= n || (endOfWord < n && WAQF_CHARS.contains(text[endOfWord]))) {
                        addInterval(i, endOfWord, RULES["mad_aridh"])
                        i = endOfWord
                        continue
                    }
                }
            }

            i++
        }

        intervals.sortBy { it.start }

        val segments = mutableListOf<TajweedSegment>()
        var curr = 0
        for (iv in intervals) {
            if (iv.start > curr) {
                segments.add(TajweedSegment(text.substring(curr, iv.start), null))
                curr = iv.start
            }
            if (iv.start >= curr && iv.end > curr) {
                segments.add(TajweedSegment(text.substring(curr, iv.end), iv.rule))
                curr = iv.end
            }
        }
        if (curr < n) {
            segments.add(TajweedSegment(text.substring(curr, n), null))
        }
        return segments
    }

    fun buildTajweedAnnotatedString(
        text: String,
        enabled: Boolean,
        defaultColor: Color = Color.White
    ): AnnotatedString {
        if (!enabled) {
            return AnnotatedString(text)
        }
        val segments = parseTajweedAyat(text)
        return buildAnnotatedString {
            for (seg in segments) {
                val color = seg.rule?.color ?: defaultColor
                withStyle(SpanStyle(color = color)) {
                    append(seg.text)
                }
            }
        }
    }

    fun toArabicDigits(num: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return num.toString().map { ch ->
            if (ch.isDigit()) arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }
}
