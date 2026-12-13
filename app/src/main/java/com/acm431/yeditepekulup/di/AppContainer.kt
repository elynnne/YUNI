package com.acm431.yeditepekulup.di

import android.content.Context
import com.acm431.yeditepekulup.data.preferences.AppPreferences
import com.acm431.yeditepekulup.data.repository.AuthRepository
import com.acm431.yeditepekulup.data.repository.ClubRepository
import com.acm431.yeditepekulup.data.repository.CommentRepository
import com.acm431.yeditepekulup.data.repository.EventRepository
import com.acm431.yeditepekulup.data.repository.MembershipRepository
import com.acm431.yeditepekulup.data.repository.ParticipationRepository
import com.acm431.yeditepekulup.data.repository.SuggestionRepository
import com.acm431.yeditepekulup.data.repository.UserRepository
import com.acm431.yeditepekulup.data.seed.DatabaseSeeder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Basit el yapımı bağımlılık konteyneri (Hilt/Koin eklemeden). Uygulama ömrü boyunca tek örnek.
 */
class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext

    val preferences = AppPreferences(appContext)
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    /** Ekran geçişlerinden etkilenmeyen uygulama kapsamı (seeder gibi arka plan işleri için). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val userRepository = UserRepository(firestore)
    val authRepository = AuthRepository(auth, userRepository)
    val clubRepository = ClubRepository(firestore)
    val eventRepository = EventRepository(firestore)
    val membershipRepository = MembershipRepository(firestore)
    val participationRepository = ParticipationRepository(firestore)
    val commentRepository = CommentRepository(firestore)
    val suggestionRepository = SuggestionRepository(firestore)
    val databaseSeeder = DatabaseSeeder(firestore, preferences)

    /**
     * Giriş sonrası tohumlayıcıyı arka planda çalıştırır, ardından kullanıcının kendi eski kulüp verisini
     * (SEED_VERSION 1 kimlikleri) güncel kimliklere taşır. Hata olursa bir sonraki girişte tekrar dener.
     */
    fun launchSeeder() {
        applicationScope.launch {
            runCatching { databaseSeeder.seedIfNeeded() }
            val uid = auth.currentUser?.uid ?: return@launch
            runCatching { databaseSeeder.migrateLegacyUserData(uid) }
        }
    }
}
