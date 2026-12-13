package com.acm431.yeditepekulup.ui.navigation

/** Üst düzey (auth + rol kökleri) rotalar. */
object Routes {
    const val SPLASH = "splash"
    const val ROLE_SELECT = "role_select"
    const val LOGIN = "login/{role}"
    const val REGISTER = "register"
    const val VERIFY_EMAIL = "verify_email"
    const val FORGOT_PASSWORD = "forgot_password"
    const val STUDENT_ROOT = "student_root"
    const val PRESIDENT_ROOT = "president_root"

    const val ARG_ROLE = "role"

    fun login(roleKey: String) = "login/$roleKey"
}

/** Öğrenci alanındaki iç rotalar (alt menü + detay ekranları). */
object StudentRoutes {
    const val HOME = "home"
    const val UPCOMING = "upcoming"
    const val CLUBS = "clubs"
    const val SUGGEST = "suggest"
    const val EVENT_DETAIL = "event/{eventId}"
    const val CLUB_DETAIL = "club/{clubId}"
    const val PROFILE = "profile"
    const val MY_CLUBS = "my_clubs?tab={tab}"
    const val MY_APPLICATIONS = "my_applications"

    const val ARG_EVENT_ID = "eventId"
    const val ARG_CLUB_ID = "clubId"
    const val ARG_TAB = "tab"

    fun event(eventId: String) = "event/$eventId"
    fun club(clubId: String) = "club/$clubId"

    /** Kulüplerim ekranı; [tabKey] MyClubsTab.key (memberships / pending / following). */
    fun myClubs(tabKey: String) = "my_clubs?tab=$tabKey"

    /** Detay ekranlarında alt menüde hangi sekmenin vurgulanacağı (Figma ile uyumlu). */
    fun tabFor(route: String?): String? = when {
        route == null -> HOME
        route.startsWith("event/") -> UPCOMING
        route.startsWith("club/") -> CLUBS
        route.startsWith("my_clubs") -> CLUBS
        route == MY_APPLICATIONS -> UPCOMING
        route == PROFILE -> null
        else -> route
    }
}

/** Kulüp başkanı alanındaki iç rotalar. */
object PresidentRoutes {
    const val PANEL = "panel"
    const val REQUESTS = "requests"
    const val SUGGESTIONS = "suggestions"
    const val EVENTS = "events"
    const val EVENT_FORM = "event_form?eventId={eventId}"
    const val PROFILE = "president_profile"

    const val ARG_EVENT_ID = "eventId"

    fun eventForm(eventId: String?) = if (eventId == null) "event_form" else "event_form?eventId=$eventId"

    /** Alt menüde vurgulanacak sekme; Profil artık kendi sekmesidir ve İstekler ile karışmaz. */
    fun tabFor(route: String?): String? = when {
        route == null -> PANEL
        route.startsWith("event_form") -> EVENTS
        else -> route
    }
}
