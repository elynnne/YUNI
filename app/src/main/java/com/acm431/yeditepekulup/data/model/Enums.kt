package com.acm431.yeditepekulup.data.model

/** Firestore `users/{uid}.role` alanının olası değerleri. */
enum class UserRole(val key: String) {
    STUDENT("student"),
    CLUB_PRESIDENT("club_president");

    companion object {
        fun fromKey(key: String?): UserRole =
            entries.firstOrNull { it.key == key } ?: STUDENT
    }
}

/** Katılım ve üyelik isteklerinin durumu (`status` alanı). */
enum class RequestStatus(val key: String) {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected");

    companion object {
        fun fromKey(key: String?): RequestStatus =
            entries.firstOrNull { it.key == key } ?: PENDING
    }
}

/** Kulüpler ekranındaki yatay kategori çipleri. */
enum class ClubCategory(val key: String) {
    TECH("tech"),
    ART("art"),
    BUSINESS("business"),
    HEALTH("health"),
    SOCIAL("social"),
    SPORTS("sports");

    companion object {
        fun fromKey(key: String?): ClubCategory =
            entries.firstOrNull { it.key == key } ?: SOCIAL
    }
}
