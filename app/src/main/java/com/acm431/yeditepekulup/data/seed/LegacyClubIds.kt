package com.acm431.yeditepekulup.data.seed

/**
 * SEED_VERSION 1'deki (46 kulüplük eski liste) kulüp kimliklerinin güncel 57 kulüpteki karşılıkları.
 *
 * Yalnızca adı değişen veya başka bir kulüple birleşen kimlikler buradadır; aynı kimlikle devam eden
 * kulüpler (ör. `music_club`, `photography_club`) listede yer almaz. Bu tablo firestore.rules içindeki
 * `legacyClubMap()` ile birebir aynıdır ve yalnızca kullanıcının KENDİ eski verisini taşımak için kullanılır:
 * eski kulübü yöneten başkanın `managedClubId` alanı, öğrencinin eski kulüp üyelikleri ve katılım başvuruları.
 */
object LegacyClubIds {
    val map: Map<String, String> = mapOf(
        "architecture_society" to "architecture_design_club",
        "artractive_art_club" to "fine_arts_club",
        "ataturks_thought_club" to "ataturkist_thought_club",
        "automotive_club" to "motorsports_automotive_club",
        "biotechnology_club" to "genetics_bioengineering_club",
        "civil_engineering_society" to "engineering_club",
        "computer_society" to "informatics_club",
        "culture_and_events_club" to "culture_travel_club",
        "e_commerce_club" to "business_club",
        "e_sport_club" to "game_dev_esports_club",
        "economics_and_finance_club" to "economics_club",
        "education_research_club" to "community_volunteers_club",
        "environment_and_ecology_club" to "environment_sustainability_club",
        "folklore_club" to "folk_dance_folklore_club",
        "game_development_and_animation_club" to "game_dev_esports_club",
        "leadership_and_entrepreneurship_club" to "entrepreneurship_club",
        "medicine_club" to "medical_students_association",
        "natural_disaster_search_and_rescue_club" to "young_red_crescent_club",
        "ombudsman_club" to "law_club",
        "science_club" to "engineering_club",
        "science_fiction_club" to "scifi_fantasy_club",
        "social_sciences_club" to "sociology_anthropology_club",
        "society_of_mechanical_engineering" to "engineering_club",
        "sports_club" to "outdoor_sports_club",
        "systems_engineering_society" to "ieee_student_branch",
        "wish_volunteers_club" to "community_volunteers_club",
        "women_in_business_club" to "business_club",
        "y_mun" to "model_un_club",
        "yuses" to "engineering_club",
        "yutech_technology_club" to "informatics_club",
        "yeditepe_international_students_society" to "erasmus_student_network",
        "yunity_club" to "social_support_club"
    )

    /** Eski kimliğin güncel karşılığı; kimlik zaten güncelse veya bilinmiyorsa null. */
    fun replacementFor(clubId: String?): String? = clubId?.let { map[it] }
}
