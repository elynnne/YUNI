package com.acm431.yeditepekulup.data.model

/**
 * Firestore `users/{uid}` belgesi.
 * [department] alanında her zaman standart Türkçe bölüm adı saklanır.
 */
data class UserProfile(
    val uid: String,
    val fullName: String,
    val email: String,
    val studentNumber: String,
    val department: String,
    val role: UserRole,
    val managedClubId: String?
) {
    val isPresident: Boolean
        get() = role == UserRole.CLUB_PRESIDENT && !managedClubId.isNullOrBlank()

    /** Profil avatarında gösterilen baş harfler (ör. "Elif Yılmaz" -> "EY"). */
    val initials: String
        get() {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.isEmpty() -> "?"
                parts.size == 1 -> parts.first().take(1).uppercase()
                else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
            }
        }
}
