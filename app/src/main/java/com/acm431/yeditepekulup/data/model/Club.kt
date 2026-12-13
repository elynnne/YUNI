package com.acm431.yeditepekulup.data.model

import com.acm431.yeditepekulup.i18n.AppLanguage
import java.util.Locale

/**
 * Firestore `clubs/{clubId}` belgesi.
 * [name] İngilizce adıdır (EN arayüz), [nameTr] Türkçe adıdır (TR arayüz); iki dil asla tek adda karışmaz.
 */
data class Club(
    val id: String,
    val name: String,
    val nameTr: String,
    val shortName: String,
    val descriptionTr: String,
    val descriptionEn: String,
    val category: ClubCategory,
    val memberCount: Long,
    val logoUrl: String
) {
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.TR && nameTr.isNotBlank()) nameTr else name

    fun description(language: AppLanguage): String =
        if (language == AppLanguage.TR) descriptionTr.ifBlank { descriptionEn }
        else descriptionEn.ifBlank { descriptionTr }

    /** Avatar dairesinde gösterilen tek harf (seçili dildeki addan; dil karışmaz). */
    fun initial(language: AppLanguage): String =
        displayName(language).trim().take(1).uppercase(Locale.forLanguageTag(language.code))
}
