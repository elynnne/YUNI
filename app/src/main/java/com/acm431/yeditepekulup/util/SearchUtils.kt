package com.acm431.yeditepekulup.util

import java.util.Locale

/**
 * Türkçe karakterlere duyarlı arama yardımcıları.
 *
 * - Küçük harfe çevirme Türkçe yerel ayarıyla yapılır: "İ" -> "i", "I" -> "ı".
 * - Ardından ı/i, ş/s, ğ/g, ü/u, ö/o, ç/c eşlenir; böylece "isik" araması "Işık" ile,
 *   "istanbul" araması "İSTANBUL" ile eşleşir.
 * - Sorgu kelimelere bölünür; tüm kelimeler alanlardan birinde geçmelidir.
 */
object SearchUtils {
    private val turkishLocale: Locale = Locale.forLanguageTag("tr-TR")
    private const val COMBINING_DOT_ABOVE = '̇'

    fun normalize(text: String): String {
        val lower = text.lowercase(turkishLocale)
        val builder = StringBuilder(lower.length)
        for (ch in lower) {
            when (ch) {
                COMBINING_DOT_ABOVE -> Unit
                'ı' -> builder.append('i')
                'ş' -> builder.append('s')
                'ğ' -> builder.append('g')
                'ü' -> builder.append('u')
                'ö' -> builder.append('o')
                'ç' -> builder.append('c')
                'â' -> builder.append('a')
                'î' -> builder.append('i')
                'û' -> builder.append('u')
                else -> builder.append(ch)
            }
        }
        return builder.toString().trim()
    }

    fun matchesQuery(query: String, vararg fields: String?): Boolean {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isBlank()) return true
        val tokens = normalizedQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
        val haystack = fields.filterNotNull().joinToString(separator = " ") { normalize(it) }
        return tokens.all { token -> haystack.contains(token) }
    }
}
