package com.acm431.yeditepekulup.util

import com.acm431.yeditepekulup.i18n.AppLanguage
import java.text.Collator
import java.util.Locale

/**
 * Dile duyarlı alfabetik sıralama.
 *
 * `String.lowercase()` ile yapılan sıralama Unicode kod sırasını izler; bu yüzden Ç, İ, Ö, Ş, Ü ile
 * başlayan kulüpler (ör. "Çevre ve Sürdürülebilirlik", "İşletme", "İletişim") listenin sonuna düşer.
 * [Collator] Türkçe arayüzde Türk alfabesini (A B C Ç D … I İ … O Ö … S Ş … U Ü …), İngilizce
 * arayüzde İngilizce alfabeyi uygular. SECONDARY güç büyük/küçük harf farkını yok sayar.
 */
object AlphabeticalOrder {
    fun collator(language: AppLanguage): Collator =
        Collator.getInstance(Locale.forLanguageTag(language.code)).apply {
            strength = Collator.SECONDARY
        }
}

/** Listeyi [selector] ile seçilen metne göre, seçili dilin alfabesiyle sıralar. */
fun <T> List<T>.sortedAlphabetically(language: AppLanguage, selector: (T) -> String): List<T> {
    val collator = AlphabeticalOrder.collator(language)
    return sortedWith { first, second -> collator.compare(selector(first), selector(second)) }
}
