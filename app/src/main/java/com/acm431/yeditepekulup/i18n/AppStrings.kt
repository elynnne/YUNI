package com.acm431.yeditepekulup.i18n

import com.acm431.yeditepekulup.data.model.ClubCategory
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.FieldError

/**
 * Merkezi TR/EN metin kaynağı. Her metin Türkçe ve İngilizce karşılığıyla yan yana tanımlanır;
 * böylece eksik çeviri kalmaz. Seçili dil LocalAppLanguage ile tüm ekranlara anında yansır.
 */
class AppStrings private constructor(val language: AppLanguage) {

    private fun t(tr: String, en: String): String = if (language == AppLanguage.TR) tr else en

    // ------------------------------------------------------------------
    // Genel
    // ------------------------------------------------------------------
    val appName = "YUNI"
    val tagline get() = t("Kulüp etkinlikleri tek yerde.", "Club events in one place.")
    val signIn get() = t("Giriş yap", "Sign in")
    val signUp get() = t("Kaydol", "Sign up")
    val back get() = t("Geri", "Back")
    val backToLogin get() = t("Girişe dön", "Back to sign in")
    val ok get() = t("Tamam", "OK")
    val cancel get() = t("Vazgeç", "Cancel")
    val continueLabel get() = t("Devam", "Continue")
    val seeAll get() = t("Tümünü gör", "See all")
    val loading get() = t("Yükleniyor…", "Loading…")
    val loadingProfile get() = t("Profilin yükleniyor…", "Loading your profile…")
    val errorTitle get() = t("Bir sorun oluştu", "Something went wrong")
    val retry get() = t("Tekrar dene", "Try again")
    val select get() = t("Seç", "Select")
    val clear get() = t("Temizle", "Clear")
    val noResults get() = t("Sonuç bulunamadı", "No results found")
    val mascotDescription get() = t("YUNI bulut maskotu", "YUNI cloud mascot")
    val logoDescription get() = t("YUNI logosu", "YUNI logo")
    val profileDescription get() = t("Profili aç", "Open profile")
    val languageLabel get() = t("Dil", "Language")
    val languageToggleDescription get() = t("Dili değiştir", "Change language")
    val searchDescription get() = t("Ara", "Search")
    val showPassword get() = t("Şifreyi göster", "Show password")
    val hidePassword get() = t("Şifreyi gizle", "Hide password")
    val logout get() = t("Çıkış yap", "Sign out")
    val you get() = t("Sen", "You")

    // ------------------------------------------------------------------
    // Rol seçimi
    // ------------------------------------------------------------------
    val roleTitle get() = t("Nasıl giriş yapacaksın?", "How will you sign in?")
    val roleSubtitle get() = t("Rolünü seç, sana uygun deneyimi açalım.", "Choose your role and we'll open the right experience.")
    val roleStudent get() = t("Öğrenci", "Student")
    val roleStudentDescription get() = t("Kulüplere katıl, etkinlikleri takip et.", "Join clubs and follow events.")
    val roleManager get() = t("Kulüp yöneticisi", "Club Manager")
    val roleManagerDescription get() = t("İstekleri ve etkinlikleri yönet.", "Manage requests and events.")
    fun selectedRole(role: String) = t("Seçilen rol: $role", "Selected role: $role")

    // ------------------------------------------------------------------
    // Giriş
    // ------------------------------------------------------------------
    val loginSubtitle get() = t("Okul e-postanla devam et.", "Continue with your school email.")
    val schoolEmail get() = t("Okul e-postası", "School email")
    val emailPlaceholder = "ad.soyad@std.yeditepe.edu.tr"
    val password get() = t("Şifre", "Password")
    val passwordPlaceholder get() = t("Şifreni gir", "Enter your password")
    val rememberMe get() = t("Beni hatırla", "Remember me")
    val forgotPassword get() = t("Şifremi unuttum", "Forgot password")
    val noAccount get() = t("Hesabın yok mu?", "Don't have an account?")
    val demoAccountsTitle get() = t("Demo Test Hesapları", "Demo Test Accounts")
    val demoAccountsHint get() = t("Bilgileri doldurmak için bir hesaba dokun.", "Tap an account to fill in the details.")
    val demoStudentLabel get() = t("Öğrenci", "Student")
    val demoPresidentLabel get() = t("Kulüp başkanı · Photography Club", "Club president · Photography Club")

    // ------------------------------------------------------------------
    // Kayıt
    // ------------------------------------------------------------------
    val registerTitle get() = t("Hesap oluştur", "Create account")
    val registerSubtitle get() = t("Okul e-postanla kaydol.", "Sign up with your school email.")
    val fullName get() = t("Ad soyad", "Full name")
    val fullNamePlaceholder get() = t("Ad Soyad", "Name Surname")
    val studentNumber get() = t("Öğrenci numarası", "Student number")
    val studentNumberPlaceholder get() = t("11 haneli öğrenci numaran", "Your 11-digit student number")
    val department get() = t("Bölüm", "Department")
    val selectDepartment get() = t("Bölümünü seç", "Select your department")
    val searchDepartment get() = t("Bölüm ara", "Search departments")
    val passwordCreatePlaceholder get() = t("Şifre belirle (en az 6 karakter)", "Create a password (min. 6 characters)")
    val isPresidentQuestion get() = t("Kulüp başkanı mısın?", "Are you a club president?")
    val isPresidentHint get() = t(
        "Açarsan yöneteceğin kulübü listeden seçmen yeterli.",
        "Turn this on and pick the club you manage from the list."
    )
    val managedClub get() = t("Yönetilecek kulüp", "Club to manage")
    val selectClub get() = t("Kulüp seç", "Select a club")
    val searchClub get() = t("Kulüp ara", "Search clubs")
    val haveAccount get() = t("Zaten hesabın var mı?", "Already have an account?")

    // ------------------------------------------------------------------
    // E-posta doğrulama
    // ------------------------------------------------------------------
    val verifyTitle get() = t("E-postanı Doğrula", "Verify Your Email")
    fun verifyMessage(email: String) = t(
        "Hesabın henüz doğrulanmadı. $email adresine gönderilen doğrulama bağlantısına dokun, ardından aşağıdaki butonla devam et.",
        "Your account isn't verified yet. Tap the verification link sent to $email, then continue with the button below."
    )
    val verificationSentTitle get() = t("Doğrulama e-postası gönderildi", "Verification email sent")
    fun verificationSentNotice(email: String) = t(
        "Doğrulama bağlantısı $email adresine gönderildi. Gelen kutunu (ve gereksiz/spam klasörünü) kontrol et, bağlantıya dokun ve ardından \"Doğruladım, Devam Et\" butonuna bas.",
        "A verification link was sent to $email. Check your inbox (and spam folder), tap the link, then press \"I've Verified, Continue\"."
    )
    val verificationFailedTitle get() = t("Doğrulama e-postası gönderilemedi", "Couldn't send the verification email")
    fun verificationFailedNotice(email: String, reason: String) = t(
        "$email adresine doğrulama e-postası gönderilemedi. $reason Hesabın oluşturuldu; \"Bağlantıyı Tekrar Gönder\" ile yeniden deneyebilirsin.",
        "The verification email couldn't be sent to $email. $reason Your account was created; you can try again with \"Resend Link\"."
    )
    val verifiedContinue get() = t("Doğruladım, Devam Et", "I've Verified, Continue")
    val resendLink get() = t("Bağlantıyı Tekrar Gönder", "Resend Link")
    val linkSentTitle get() = t("Bağlantı gönderildi", "Link sent")
    fun verificationResentMessage(email: String) = t(
        "$email adresine yeni bir doğrulama bağlantısı gönderildi.",
        "A new verification link was sent to $email."
    )

    // ------------------------------------------------------------------
    // Şifre sıfırlama
    // ------------------------------------------------------------------
    val forgotTitle get() = t("Yeni şifre belirle", "Set a new password")
    val forgotSubtitle get() = t(
        "Okul e-postanı gir; sana bir şifre sıfırlama bağlantısı gönderelim. Yeni şifreni bağlantıdaki sayfada iki kez girerek belirleyeceksin.",
        "Enter your school email and we'll send you a password reset link. You'll set your new password twice on the page in that link."
    )
    val sendResetLink get() = t("Şifre sıfırlama bağlantısı gönder", "Send password reset link")
    fun resetSentMessage(email: String) = t(
        "$email adresine şifre sıfırlama bağlantısı gönderildi. Bağlantıyı açıp yeni şifreni belirledikten sonra giriş yapabilirsin.",
        "A password reset link was sent to $email. Open it, set your new password and then sign in."
    )

    // ------------------------------------------------------------------
    // Öğrenci alt menü
    // ------------------------------------------------------------------
    val navHome get() = t("Ana sayfa", "Home")
    val navUpcoming get() = t("Yaklaşanlar", "Upcoming")
    val navClubs get() = t("Kulüpler", "Clubs")
    val navSuggest get() = t("Öner", "Suggest")

    // ------------------------------------------------------------------
    // Ana sayfa
    // ------------------------------------------------------------------
    val homeHeroTitle get() = t("Kulüp etkinliklerini kaçırma.", "Don't miss club events.")
    fun eventsThisWeek(count: Int) = t(
        "Bu hafta kampüste $count etkinlik var.",
        if (count == 1) "There is 1 event on campus this week." else "There are $count events on campus this week."
    )
    val upcomingTitle get() = t("Yaklaşanlar", "Upcoming")
    val myClubsTitle get() = t("Kulüplerim", "My clubs")
    val noMyClubsTitle get() = t("Henüz bir kulübe üye değilsin", "You haven't joined a club yet")
    val noMyClubsMessage get() = t(
        "Kulüpler sekmesinden ilgini çeken kulüplere katılma isteği gönderebilirsin.",
        "Send join requests to clubs you like from the Clubs tab."
    )
    val noUpcomingTitle get() = t("Yaklaşan etkinlik yok", "No upcoming events")
    val noUpcomingMessage get() = t(
        "Kulüpler yeni etkinlik eklediğinde burada göreceksin.",
        "You'll see new events here as clubs add them."
    )
    val suggestEventTitle get() = t("Etkinlik öner", "Suggest an event")
    val suggestEventSubtitle get() = t("Görmek istediğin etkinliği kulüplere ilet.", "Tell clubs which event you'd like to see.")

    // ------------------------------------------------------------------
    // Yaklaşanlar
    // ------------------------------------------------------------------
    val searchPlaceholder get() = t("Etkinlik veya kulüp ara", "Search events or clubs")
    val filterAll get() = t("Tümü", "All")
    val filterThisWeek get() = t("Bu hafta", "This week")
    val expired get() = t("Tarihi Geçmiş", "Expired")
    val almostFull get() = t("Kontenjan Dolmak Üzere", "Almost Full")
    val noEventsFoundTitle get() = t("Etkinlik bulunamadı", "No events found")
    val noEventsFoundMessage get() = t("Aramanı veya filtreni değiştirmeyi dene.", "Try changing your search or filter.")

    // ------------------------------------------------------------------
    // Etkinlik detayı
    // ------------------------------------------------------------------
    val dateLabel get() = t("Tarih", "Date")
    val locationLabel get() = t("Yer", "Location")
    val organizersLabel get() = t("Düzenleyenler", "Organizers")
    val capacityLabel get() = t("Kontenjan", "Capacity")
    fun capacityValue(approved: Long, capacity: Long) = t("$approved / $capacity kişi", "$approved / $capacity people")
    val attend get() = t("Katılıyorum", "I'm attending")
    val eventPassed get() = t("Etkinlik Tarihi Geçti", "Event Has Passed")
    val capacityFullButton get() = t("Kontenjan Dolu", "Fully Booked")
    val remind get() = t("Hatırlat", "Remind me")
    val reminderOn get() = t("Hatırlatıcı açık", "Reminder on")
    val statusPendingApproval get() = t("Onay Bekliyor", "Pending Approval")
    val statusAttendanceApproved get() = t("Katılımınız Onaylandı", "Your Attendance Is Approved")
    val statusRequestRejected get() = t("İstek Reddedildi", "Request Rejected")
    val withdrawRequest get() = t("İsteği geri çek", "Withdraw request")
    val reapply get() = t("Yeniden başvur", "Apply again")
    val comments get() = t("Yorumlar", "Comments")
    fun commentCount(count: Int) = t("$count yorum", if (count == 1) "1 comment" else "$count comments")
    val noCommentsYet get() = t("Henüz yorum yok", "No comments yet")
    val writeComment get() = t("Yorum yaz…", "Write a comment…")
    val send get() = t("Gönder", "Send")
    val delete get() = t("Sil", "Delete")
    val eventNotFound get() = t("Etkinlik bulunamadı", "Event not found")
    val eventNotFoundMessage get() = t("Bu etkinlik silinmiş veya henüz yüklenmemiş olabilir.", "This event may have been deleted or hasn't loaded yet.")

    // ------------------------------------------------------------------
    // Dialoglar (öğrenci)
    // ------------------------------------------------------------------
    val joinRequestSentTitle get() = t("Katılma isteği gönderildi", "Join request sent")
    fun eventJoinSentMessage(title: String) = t(
        "\"$title\" için katılma isteğin kulüp yöneticisine iletildi. Onaylanınca durumunu burada göreceksin.",
        "Your request for \"$title\" was sent to the club manager. You'll see its status here once it's reviewed."
    )
    fun clubJoinSentMessage(club: String) = t(
        "$club yöneticisine isteğin iletildi. Onaylanınca sana haber vereceğiz.",
        "Your request was sent to the $club manager. We'll let you know once it's approved."
    )
    val confirmWithdrawTitle get() = t("İsteği geri çekmek istediğinden emin misin?", "Are you sure you want to withdraw the request?")
    fun confirmWithdrawEventMessage(title: String) = t(
        "\"$title\" etkinliği için gönderdiğin katılma isteği iptal edilecek.",
        "Your join request for \"$title\" will be cancelled."
    )
    fun confirmWithdrawClubMessage(club: String) = t(
        "$club kulübüne gönderdiğin katılma isteği iptal edilecek.",
        "Your join request to $club will be cancelled."
    )
    val yesWithdraw get() = t("Evet, geri çek", "Yes, withdraw")
    val withdrawnTitle get() = t("İsteğin geri çekildi", "Your request was withdrawn")
    val pendingWithdrawnTitle get() = t("İstek geri çekildi", "Request withdrawn")
    fun eventWithdrawnMessage(title: String) = t(
        "\"$title\" için gönderdiğin katılma isteği geri çekildi.",
        "Your join request for \"$title\" was withdrawn."
    )
    fun clubWithdrawnMessage(club: String) = t(
        "$club kulübüne gönderdiğin katılma isteği geri çekildi.",
        "Your join request to $club was withdrawn."
    )
    val confirmLeaveTitle get() = t("Kulüpten ayrılmak istiyor musun?", "Do you want to leave the club?")
    fun confirmLeaveMessage(club: String) = t(
        "$club üyeliğin sona erecek. İstediğin zaman tekrar katılma isteği gönderebilirsin.",
        "Your $club membership will end. You can send a new join request any time."
    )
    val yesLeave get() = t("Evet, ayrıl", "Yes, leave")
    val leftClubTitle get() = t("Kulüpten ayrıldın", "You left the club")
    fun leftClubMessage(club: String) = t(
        "$club üyeliğin sona erdi. İstediğin zaman tekrar katılabilirsin.",
        "Your $club membership has ended. You can join again any time."
    )
    val acceptedTitle get() = t("Kulübe kabul edildin", "You've been accepted")
    fun acceptedMessage(club: String) = t(
        "$club katılma isteğini onayladı. Etkinliklere katılabilirsin.",
        "$club approved your join request. You can now attend its events."
    )
    val suggestionSentTitle get() = t("Öneriniz alındı", "Suggestion received")
    val suggestionSentMessage get() = t(
        "Kulüp yöneticileri önerini inceleyecek. Teşekkürler!",
        "Club managers will review your suggestion. Thank you!"
    )
    val confirmLogoutTitle get() = t("Çıkış yapmak istiyor musun?", "Do you want to sign out?")
    val confirmLogoutMessage get() = t(
        "Oturumun bu cihazda kapatılacak ve tekrar giriş yapman gerekecek.",
        "You'll be signed out on this device and will need to sign in again."
    )
    val yesLogout get() = t("Evet, çıkış yap", "Yes, sign out")

    // ------------------------------------------------------------------
    // Kulüpler
    // ------------------------------------------------------------------
    val clubsTitle get() = t("Kulüpler", "Clubs")
    fun activeClubCount(count: Int) = t("$count aktif kulüp", "$count active clubs")
    fun members(count: Long) = t("$count üye", if (count == 1L) "1 member" else "$count members")
    val join get() = t("Katıl", "Join")
    val pendingShort get() = t("Bekliyor", "Pending")
    val memberShort get() = t("Üye", "Member")
    val noClubsFoundTitle get() = t("Kulüp bulunamadı", "No clubs found")
    val noClubsFoundMessage get() = t("Farklı bir arama veya kategori dene.", "Try a different search or category.")
    val clubsLoadingMessage get() = t("Kulüpler hazırlanıyor. İlk açılışta bu birkaç saniye sürebilir.", "Clubs are being prepared. This may take a few seconds on first launch.")

    fun categoryLabel(category: ClubCategory?): String = when (category) {
        null -> filterAll
        ClubCategory.TECH -> t("Teknoloji & Mühendislik", "Technology & Engineering")
        ClubCategory.ART -> t("Sanat & Kültür", "Arts & Culture")
        ClubCategory.BUSINESS -> t("İşletme & Ekonomi", "Business & Economics")
        ClubCategory.HEALTH -> t("Sağlık & Bilim", "Health & Science")
        ClubCategory.SOCIAL -> t("Sosyal & Gönüllülük", "Social & Volunteering")
        ClubCategory.SPORTS -> t("Spor", "Sports")
    }

    // ------------------------------------------------------------------
    // Kulüp detayı
    // ------------------------------------------------------------------
    val joinClub get() = t("Kulübe katıl", "Join club")
    val awaitingApproval get() = t("Onay bekliyor", "Awaiting approval")
    val requestSent get() = t("İstek gönderildi", "Request sent")
    val pendingInfo get() = t(
        "Yönetici onayı bekleniyor. Onaylanınca bildirim alacaksın.",
        "Waiting for the manager's approval. You'll be notified once approved."
    )
    val youAreMember get() = t("Üyesin", "You're a member")
    val leaveClub get() = t("Kulüpten ayrıl", "Leave club")
    val requestRejected get() = t("İstek reddedildi", "Request rejected")
    val rejoin get() = t("Yeniden katıl", "Join again")
    val about get() = t("Hakkında", "About")
    val eventsTitle get() = t("Etkinlikler", "Events")
    val sortNewestFirst get() = t("Yeni → eski", "Newest → oldest")
    val sortOldestFirst get() = t("Eski → yeni", "Oldest → newest")
    val noClubEventsTitle get() = t("Henüz etkinlik yok", "No events yet")
    val noClubEventsMessage get() = t("Kulüp yeni bir etkinlik eklediğinde burada görünecek.", "New events from this club will appear here.")
    val clubNotFound get() = t("Kulüp bulunamadı", "Club not found")

    // ------------------------------------------------------------------
    // Öneri
    // ------------------------------------------------------------------
    val suggestTitle get() = t("Öneri kutusu", "Suggestion box")
    val suggestSubtitle get() = t(
        "Kulüpler önerileri görür. Aynı fikri destekleyenler öne çıkar.",
        "Clubs see your suggestions. Ideas with more supporters rise to the top."
    )
    val topic get() = t("Konu (kulüp)", "Topic (club)")
    val topicPlaceholder get() = t("Önerinin iletileceği kulübü seç", "Choose the club to send your idea to")
    val idea get() = t("Etkinlik fikri", "Event idea")
    val ideaPlaceholder get() = t("Örn. Gece fotoğrafçılığı atölyesi", "e.g. Night photography workshop")
    val shortDescription get() = t("Kısa açıklama", "Short description")
    val shortDescriptionPlaceholder get() = t("Ne yapılsın, neden olsun?", "What should happen, and why?")
    val sendSuggestion get() = t("Öneriyi gönder", "Send suggestion")
    val incomingSuggestions get() = t("Gelen öneriler", "Incoming suggestions")
    fun suggestionCount(count: Int) = t("$count öneri", if (count == 1) "1 suggestion" else "$count suggestions")
    val meToo get() = t("Ben de isterim", "Me too")
    val removeSupport get() = t("Desteği geri al", "Remove support")
    fun peopleWant(count: Int) = t("$count kişi istiyor", if (count == 1) "1 person wants this" else "$count people want this")
    val yourSuggestion get() = t("Senin önerin", "Your suggestion")
    val noSuggestionsTitle get() = t("Henüz öneri yok", "No suggestions yet")
    val noSuggestionsMessage get() = t("İlk etkinlik fikrini sen gönder!", "Be the first to send an event idea!")

    // ------------------------------------------------------------------
    // Profil
    // ------------------------------------------------------------------
    val profileTitle get() = t("Profil", "Profile")
    val roleBadgeStudent get() = t("Öğrenci", "Student")
    val roleBadgePresident get() = t("Kulüp Başkanı", "Club President")
    val studentNumberShort get() = t("Öğrenci no", "Student no.")
    val managedClubLabel get() = t("Yönetilen kulüp", "Managed club")
    val statClubs get() = t("Kulüp", "Clubs")
    val statApplications get() = t("Başvuru", "Applications")
    val statFollowing get() = t("Takip", "Following")
    val statPending get() = t("Bekleyen", "Pending")
    val statMembers get() = t("Üye", "Members")
    val statEvents get() = t("Etkinlik", "Events")
    val myApplications get() = t("Başvurularım", "My applications")
    val profileTab get() = t("Profil", "Profile")
    val pendingClubRequestsMenu get() = t("Bekleyen Kulüp İsteklerim", "My Pending Club Requests")

    // Karanlık mod
    val darkModeTitle get() = t("Karanlık Mod", "Dark Mode")
    val darkModeOnSubtitle get() = t("Koyu tema açık", "Dark theme is on")
    val darkModeOffSubtitle get() = t("Açık tema kullanılıyor", "Light theme is in use")
    val darkModeSystemSubtitle get() = t("Telefonun temasını izliyor", "Following your phone's theme")
    val useSystemTheme get() = t("Sistem temasını kullan", "Use system theme")
    val switchToDarkMode get() = t("Karanlık moda geç", "Switch to dark mode")
    val switchToLightMode get() = t("Aydınlık moda geç", "Switch to light mode")

    // Şifre değiştir
    val changePassword get() = t("Şifre Değiştir", "Change Password")
    val changePasswordSubtitle get() = t(
        "Güvenliğin için önce mevcut şifreni doğrulaman gerekiyor.",
        "For your security, confirm your current password first."
    )
    val currentPassword get() = t("Mevcut Şifre", "Current Password")
    val currentPasswordPlaceholder get() = t("Mevcut şifreni gir", "Enter your current password")
    val newPassword get() = t("Yeni Şifre", "New Password")
    val newPasswordPlaceholder get() = t("En az 6 karakter", "At least 6 characters")
    val newPasswordRepeat get() = t("Yeni Şifre (Tekrar)", "New Password (Again)")
    val newPasswordRepeatPlaceholder get() = t("Yeni şifreni tekrar gir", "Re-enter your new password")
    val updatePassword get() = t("Şifreyi Güncelle", "Update Password")
    val passwordChangedTitle get() = t("Şifre güncellendi", "Password updated")
    val passwordChangedMessage get() = t("Şifren başarıyla güncellendi", "Your password was updated successfully")

    // ------------------------------------------------------------------
    // Kulüplerim
    // ------------------------------------------------------------------
    fun memberOfCount(count: Int) = t("$count kulübe üyesin", if (count == 1) "You're a member of 1 club" else "You're a member of $count clubs")
    fun pendingClubCount(count: Int) = t("$count kulüp isteği bekliyor", if (count == 1) "1 club request is pending" else "$count club requests are pending")
    val noPendingSubtitle get() = t("Bekleyen katılma isteğin yok", "You have no pending join requests")
    fun followingCount(count: Int) = t("$count etkinliği takip ediyorsun", if (count == 1) "You're following 1 event" else "You're following $count events")
    val tabMemberships get() = t("Üyeliklerim", "Memberships")
    val tabPending get() = t("Bekleyenler", "Pending")
    val tabFollowing get() = t("Takip", "Following")
    val leave get() = t("Ayrıl", "Leave")
    val withdrawShort get() = t("Geri çek", "Withdraw")
    val discoverClubs get() = t("Yeni kulüp keşfet", "Discover new clubs")
    val discoverClubsSubtitle get() = t("Tüm kulüplere göz at.", "Browse all clubs.")
    val noPendingTitle get() = t("Bekleyen isteğin yok", "No pending requests")
    val noPendingMessage get() = t("Katılmak istediğin kulüpleri keşfet.", "Discover the clubs you'd like to join.")
    val noFollowingTitle get() = t("Takip ettiğin etkinlik yok", "You're not following any events")
    val noFollowingMessage get() = t(
        "Etkinlik detayında \"Hatırlat\"a dokunarak etkinlikleri takip edebilirsin.",
        "Tap \"Remind me\" on an event page to follow it."
    )
    val noMembershipsTitle get() = t("Henüz üyeliğin yok", "No memberships yet")
    val noMembershipsMessage get() = t("Kulüpler sekmesinden katılma isteği gönder.", "Send a join request from the Clubs tab.")

    // ------------------------------------------------------------------
    // Başvurularım
    // ------------------------------------------------------------------
    val filterPending get() = t("Bekleyen", "Pending")
    val filterApproved get() = t("Onaylanan", "Approved")
    val filterRejected get() = t("Reddedilen", "Rejected")
    fun applicationCount(count: Int) = t("$count etkinlik başvurun var", if (count == 1) "You have 1 event application" else "You have $count event applications")
    val noApplicationsTitle get() = t("Başvuru bulunamadı", "No applications found")
    val noApplicationsMessage get() = t(
        "Bir etkinliğin detayından \"Katılıyorum\" diyerek başvuru yapabilirsin.",
        "Apply from an event page by tapping \"I'm attending\"."
    )

    fun statusLabel(status: RequestStatus): String = when (status) {
        RequestStatus.PENDING -> t("Beklemede", "Pending")
        RequestStatus.APPROVED -> t("Onaylandı", "Approved")
        RequestStatus.REJECTED -> t("Reddedildi", "Rejected")
    }

    // ------------------------------------------------------------------
    // Kulüp başkanı
    // ------------------------------------------------------------------
    val navPanel get() = t("Panel", "Dashboard")
    val navRequests get() = t("İstekler", "Requests")
    val navSuggestions get() = t("Öneriler", "Suggestions")
    val navEvents get() = t("Etkinlik", "Events")
    val adminPanel get() = t("Yönetici paneli", "Admin panel")
    val pendingRequestsStat get() = t("Bekleyen istek", "Pending requests")
    val membersStat get() = t("Üye", "Members")
    val eventsStat get() = t("Etkinlik", "Events")
    val pendingRequestsTitle get() = t("Bekleyen istekler", "Pending requests")
    val suggestedEvents get() = t("Önerilen etkinlikler", "Suggested events")
    val addNewEvent get() = t("Yeni etkinlik ekle", "Add new event")
    val addNewEventSubtitle get() = t("Kulübün için etkinlik oluştur.", "Create an event for your club.")
    val approve get() = t("Onayla", "Approve")
    val reject get() = t("Reddet", "Reject")
    val sentClubJoinRequest get() = t("Katılma isteği gönderdi", "Sent a join request")
    fun wantsToAttend(title: String) = t("\"$title\" etkinliğine katılmak istiyor", "Wants to attend \"$title\"")
    val noPendingRequestsTitle get() = t("Bekleyen istek yok", "No pending requests")
    val noPendingRequestsMessage get() = t("Yeni istekler geldiğinde burada görünecek.", "New requests will appear here.")
    val requestsTitle get() = t("İstekler", "Requests")
    val tabEventRequests get() = t("Etkinlik İstekleri", "Event Requests")
    val tabClubMemberships get() = t("Kulüp Üyelikleri", "Club Memberships")
    val noRequestsTitle get() = t("İstek bulunamadı", "No requests found")
    val noRequestsMessage get() = t("Bu filtrede gösterilecek istek yok.", "There are no requests for this filter.")
    val suggestionsTitle get() = t("Öneriler", "Suggestions")
    val filterMyClub get() = t("Kulübüm", "My club")
    val clubEventsTitle get() = t("Etkinlikler", "Events")
    val edit get() = t("Düzenle", "Edit")
    val confirmDeleteEventTitle get() = t("Etkinliği silmek istiyor musun?", "Do you want to delete the event?")
    fun confirmDeleteEventMessage(title: String) = t(
        "\"$title\" ve bu etkinliğe ait katılım istekleri kalıcı olarak silinecek.",
        "\"$title\" and all of its participation requests will be permanently deleted."
    )
    val yesDelete get() = t("Evet, sil", "Yes, delete")
    val eventDeletedTitle get() = t("Etkinlik silindi", "Event deleted")
    fun eventDeletedMessage(title: String) = t("\"$title\" silindi.", "\"$title\" was deleted.")
    val noPresidentEventsTitle get() = t("Henüz etkinlik yok", "No events yet")
    val noPresidentEventsMessage get() = t("İlk etkinliğini oluşturmak için aşağıdaki karta dokun.", "Tap the card below to create your first event.")
    val noSuggestionsForClubTitle get() = t("Öneri yok", "No suggestions")
    val noSuggestionsForClubMessage get() = t("Öğrenciler kulübüne öneri gönderdiğinde burada görünecek.", "Suggestions students send to your club will appear here.")
    fun studentMeta(department: String, email: String) = "$department · $email"
    val approvedToast get() = t("İstek onaylandı", "Request approved")
    val rejectedToast get() = t("İstek reddedildi", "Request rejected")

    // ------------------------------------------------------------------
    // Etkinlik formu
    // ------------------------------------------------------------------
    val eventFormCreateTitle get() = t("Etkinlik oluştur", "Create event")
    val eventFormEditTitle get() = t("Etkinliği düzenle", "Edit event")
    val fieldTitle get() = t("Başlık", "Title")
    val fieldTitlePlaceholder get() = t("Etkinliğin adı", "Event name")
    val fieldDescription get() = t("Açıklama", "Description")
    val fieldDescriptionPlaceholder get() = t("Etkinlikte neler olacak?", "What will happen at the event?")
    val fieldDate get() = t("Tarih", "Date")
    val selectDate get() = t("Tarih seç", "Select date")
    val fieldTime get() = t("Saat (24 saat)", "Time (24-hour)")
    val selectTime get() = t("Saat seç", "Select time")
    val fieldLocation get() = t("Kampüs konumu", "Campus location")
    val fieldLocationPlaceholder get() = t("Örn. Hukuk Z10", "e.g. Hukuk Z10")
    val commonLocations get() = t("Sık kullanılan konumlar", "Common locations")
    val fieldCapacity get() = t("Kontenjan", "Capacity")
    val fieldCapacityPlaceholder get() = t("Örn. 50", "e.g. 50")
    fun approvedSoFar(count: Long) = t("Şu ana kadar onaylanan katılımcı: $count", "Approved attendees so far: $count")
    val createEvent get() = t("Etkinliği oluştur", "Create event")
    val saveEvent get() = t("Değişiklikleri kaydet", "Save changes")
    val eventSavedTitle get() = t("Etkinlik kaydedildi", "Event saved")
    fun eventCreatedMessage(title: String) = t("\"$title\" oluşturuldu ve öğrencilere görünür.", "\"$title\" was created and is now visible to students.")
    fun eventUpdatedMessage(title: String) = t("\"$title\" güncellendi.", "\"$title\" was updated.")

    // ------------------------------------------------------------------
    // Doğrulama ve hata metinleri
    // ------------------------------------------------------------------
    fun fieldError(error: FieldError, approvedCount: Long = 0L): String = when (error) {
        FieldError.NAME_REQUIRED -> t("Ad soyad boş bırakılamaz.", "Full name can't be empty.")
        FieldError.NAME_TWO_WORDS -> t("Adını ve soyadını birlikte gir (en az 2 kelime).", "Enter both your first and last name (at least 2 words).")
        FieldError.STUDENT_NUMBER -> t("Öğrenci numarası tam olarak 11 haneli rakamdan oluşmalı.", "Student number must be exactly 11 digits.")
        FieldError.DEPARTMENT_REQUIRED -> t("Lütfen bölümünü seç.", "Please select your department.")
        FieldError.EMAIL_REQUIRED -> t("E-posta boş bırakılamaz.", "Email can't be empty.")
        FieldError.EMAIL_DOMAIN -> t(
            "Yalnızca @std.yeditepe.edu.tr uzantılı okul e-postası kabul edilir.",
            "Only school emails ending in @std.yeditepe.edu.tr are accepted."
        )
        FieldError.PASSWORD_REQUIRED -> t("Şifre boş bırakılamaz.", "Password can't be empty.")
        FieldError.PASSWORD_LENGTH -> t("Şifre en az 6 karakter olmalı.", "Password must be at least 6 characters.")
        FieldError.CLUB_REQUIRED -> t("Yönetilecek kulübü seç.", "Select the club you manage.")
        FieldError.TITLE -> t("Başlık en az 3, en fazla 120 karakter olmalı.", "Title must be 3–120 characters.")
        FieldError.DESCRIPTION_REQUIRED -> t("Açıklama boş bırakılamaz.", "Description can't be empty.")
        FieldError.DATE_REQUIRED -> t("Bir tarih seç.", "Select a date.")
        FieldError.TIME_REQUIRED -> t("Bir saat seç.", "Select a time.")
        FieldError.PAST_DATETIME -> t("Geçmiş bir tarih veya saat seçilemez.", "You can't pick a date or time in the past.")
        FieldError.LOCATION_REQUIRED -> t("Konum boş bırakılamaz.", "Location can't be empty.")
        FieldError.CAPACITY_INVALID -> t("Kontenjan 1 ile 5000 arasında bir sayı olmalı.", "Capacity must be a number between 1 and 5000.")
        FieldError.CAPACITY_BELOW_APPROVED -> t(
            "Kontenjan, onaylanmış $approvedCount katılımcının altına düşürülemez.",
            "Capacity can't be lower than the $approvedCount approved attendees."
        )
        FieldError.TOPIC_REQUIRED -> t("Konu için bir kulüp seç.", "Choose a club for the topic.")
        FieldError.IDEA_REQUIRED -> t("Etkinlik fikrini yaz (3–120 karakter).", "Write your event idea (3–120 characters).")
        FieldError.DESCRIPTION_TOO_LONG -> t("Açıklama en fazla 500 karakter olabilir.", "Description can be at most 500 characters.")
        FieldError.COMMENT_EMPTY -> t("Yorum boş olamaz.", "Comment can't be empty.")
        FieldError.COMMENT_TOO_LONG -> t("Yorum en fazla 500 karakter olabilir.", "Comment can be at most 500 characters.")
        FieldError.PASSWORD_MISMATCH -> t("Yeni şifreler birbiriyle aynı değil.", "The new passwords don't match.")
        FieldError.PASSWORD_SAME_AS_OLD -> t("Yeni şifre mevcut şifrenle aynı olamaz.", "Your new password can't be the same as the current one.")
        FieldError.WRONG_CURRENT_PASSWORD -> t("Mevcut şifren hatalı.", "Your current password is incorrect.")
    }

    fun errorMessage(error: AppError): String = when (error) {
        AppError.NETWORK -> t("İnternet bağlantısı kurulamadı. Lütfen tekrar dene.", "Couldn't connect to the internet. Please try again.")
        AppError.INVALID_CREDENTIALS -> t("E-posta veya şifre hatalı.", "Email or password is incorrect.")
        AppError.EMAIL_IN_USE -> t("Bu e-posta ile zaten bir hesap var.", "An account with this email already exists.")
        AppError.WEAK_PASSWORD -> t("Şifre çok zayıf. En az 6 karakter kullan.", "The password is too weak. Use at least 6 characters.")
        AppError.STUDENT_NUMBER_TAKEN -> t(
            "Bu öğrenci numarasıyla kayıtlı bir hesap zaten var.",
            "An account with this student number already exists."
        )
        AppError.PERMISSION_DENIED -> t(
            "Bu işlem için yetkin yok. E-posta doğrulamanı ve rolünü kontrol et.",
            "You don't have permission for this. Check your email verification and role."
        )
        AppError.PROFILE_NOT_FOUND -> t("Kullanıcı profilin bulunamadı. Lütfen yeniden kaydol.", "Your user profile wasn't found. Please sign up again.")
        AppError.ROLE_MISMATCH_PRESIDENT -> t(
            "Bu hesap bir kulüp yöneticisi hesabı değil. Lütfen \"Öğrenci\" rolünü seçerek giriş yap.",
            "This account isn't a club manager account. Please sign in with the \"Student\" role."
        )
        AppError.ROLE_MISMATCH_STUDENT -> t(
            "Bu hesap bir kulüp yöneticisi hesabı. Lütfen \"Kulüp yöneticisi\" rolünü seçerek giriş yap.",
            "This is a club manager account. Please sign in with the \"Club Manager\" role."
        )
        AppError.EMAIL_NOT_VERIFIED -> t(
            "E-posta adresin henüz doğrulanmamış görünüyor. Bağlantıya dokunduktan sonra tekrar dene.",
            "Your email doesn't seem to be verified yet. Tap the link and try again."
        )
        AppError.CAPACITY_FULL -> t("Etkinliğin kontenjanı dolu.", "This event is fully booked.")
        AppError.EVENT_EXPIRED -> t("Bu etkinliğin tarihi geçti.", "This event has already passed.")
        AppError.ALREADY_REQUESTED -> t("Bu etkinlik için zaten bir başvurun var.", "You already have an application for this event.")
        AppError.EVENT_NOT_FOUND -> t("Kayıt bulunamadı; silinmiş olabilir.", "The record wasn't found; it may have been deleted.")
        AppError.TOO_MANY_REQUESTS -> t("Çok fazla deneme yapıldı. Biraz bekleyip tekrar dene.", "Too many attempts. Please wait a bit and try again.")
        AppError.WRONG_CURRENT_PASSWORD -> t(
            "Mevcut şifren hatalı. Lütfen kontrol edip tekrar dene.",
            "Your current password is incorrect. Please check it and try again."
        )
        AppError.REQUIRES_RECENT_LOGIN -> t(
            "Güvenlik nedeniyle oturumunu yenilemen gerekiyor. Çıkış yapıp tekrar giriş yaptıktan sonra dene.",
            "For security, please sign out and sign in again, then try once more."
        )
        AppError.DEMO_PASSWORD_LOCKED -> t(
            "Demo hesapların şifresi değiştirilemez.",
            "The password of demo accounts can't be changed."
        )
        AppError.UNKNOWN -> t("Beklenmeyen bir hata oluştu. Lütfen tekrar dene.", "An unexpected error occurred. Please try again.")
    }

    companion object {
        private val turkish = AppStrings(AppLanguage.TR)
        private val english = AppStrings(AppLanguage.EN)

        fun of(language: AppLanguage): AppStrings = if (language == AppLanguage.TR) turkish else english
    }
}
