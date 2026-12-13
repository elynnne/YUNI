package com.acm431.yeditepekulup.data.model

/**
 * Firestore `suggestions/{suggestionId}` belgesi.
 * [supporterUids] "Ben de isterim" diyen öğrencilerin uid listesidir; öneri sahibi de
 * fikri istediği için toplam destek = 1 + supporterUids.size olarak hesaplanır.
 */
data class Suggestion(
    val id: String,
    val clubId: String,
    val clubName: String,
    val idea: String,
    val description: String,
    val authorUid: String,
    val authorName: String,
    val supporterUids: List<String>,
    val createdAtMillis: Long
) {
    val supportCount: Int
        get() = 1 + supporterUids.size

    fun isSupportedBy(uid: String): Boolean = supporterUids.contains(uid)
}
