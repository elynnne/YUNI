package com.acm431.yeditepekulup.ui.student

/**
 * Kulüplerim ekranının sekmeleri. [key] rota argümanı olarak kullanılır (my_clubs?tab=pending gibi);
 * böylece profil kutuları ve "Bekleyen Kulüp İsteklerim" satırı ekranı doğrudan ilgili sekmeyle açar.
 */
enum class MyClubsTab(val key: String) {
    MEMBERSHIPS("memberships"),
    PENDING("pending"),
    FOLLOWING("following");

    companion object {
        fun fromKey(key: String?): MyClubsTab = entries.firstOrNull { it.key == key } ?: MEMBERSHIPS
    }
}
