package com.acm431.yeditepekulup.data.seed

import com.acm431.yeditepekulup.data.model.UserRole

/**
 * Sunum için iki demo hesabı. Gerçek posta kutuları olmadığından e-posta doğrulamasından muaftır
 * (hem istemcide hem firestore.rules içinde). İlk girişte Firebase Auth hesabı ve `users/{uid}`
 * belgesi yoksa otomatik oluşturulur. İçerdikleri ad ve numaralar kurgusaldır.
 */
object DemoAccounts {
    const val PASSWORD = "123456"
    const val STUDENT_EMAIL = "ogrenci@std.yeditepe.edu.tr"
    const val PRESIDENT_EMAIL = "baskan@std.yeditepe.edu.tr"

    data class DemoAccount(
        val email: String,
        val fullName: String,
        val studentNumber: String,
        val department: String,
        val role: UserRole,
        val managedClubId: String?
    )

    val accounts: List<DemoAccount> = listOf(
        DemoAccount(
            email = STUDENT_EMAIL,
            fullName = "Demo Öğrenci",
            studentNumber = "99999999901",
            department = "Bilgisayar Mühendisliği",
            role = UserRole.STUDENT,
            managedClubId = null
        ),
        DemoAccount(
            email = PRESIDENT_EMAIL,
            fullName = "Demo Başkan",
            studentNumber = "99999999902",
            department = "Görsel İletişim Tasarımı",
            role = UserRole.CLUB_PRESIDENT,
            managedClubId = "photography_club"
        )
    )

    fun isDemo(email: String?): Boolean {
        val normalized = email?.trim()?.lowercase() ?: return false
        return accounts.any { it.email == normalized }
    }

    fun find(email: String?): DemoAccount? {
        val normalized = email?.trim()?.lowercase() ?: return null
        return accounts.firstOrNull { it.email == normalized }
    }
}
