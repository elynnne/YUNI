package com.acm431.yeditepekulup.data.seed

import com.acm431.yeditepekulup.data.model.ClubCategory

/**
 * DatabaseSeeder'ın `clubs` koleksiyonuna yazdığı kulüp tanımı.
 * [nameTr] Türkçe arayüzde, [nameEn] İngilizce arayüzde gösterilir; iki dil asla aynı adda karıştırılmaz.
 * [shortName] yalnızca dil bağımsız kısaltmalar içindir (IEEE, AI, MUN, ESN, LÖSEV); aramada kullanılır.
 */
data class SeedClub(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val shortName: String,
    val category: ClubCategory,
    val memberCount: Long,
    val descriptionTr: String,
    val descriptionEn: String
)

/**
 * Yeditepe Üniversitesi'nin güncel 57 öğrenci kulübü (SEED_VERSION = 2).
 * Kulüp kimlikleri firestore.rules içindeki clubIds() listesiyle birebir aynıdır.
 */
object SeedClubs {
    val all: List<SeedClub> = listOf(
        SeedClub(
            id = "informatics_club",
            nameTr = "Bilişim Kulübü",
            nameEn = "Informatics Club",
            shortName = "",
            category = ClubCategory.TECH,
            memberCount = 214,
            descriptionTr = "Bilişim zirveleri, teknoloji söyleşileri ve uygulamalı atölyelerle öğrencileri dijital dünyanın güncel gündemiyle buluşturur.",
            descriptionEn = "Connects students with the latest in technology through IT summits, tech talks and hands-on workshops."
        ),
        SeedClub(
            id = "ieee_student_branch",
            nameTr = "IEEE Yeditepe Öğrenci Kolu",
            nameEn = "IEEE Yeditepe Student Branch",
            shortName = "IEEE",
            category = ClubCategory.TECH,
            memberCount = 236,
            descriptionTr = "Elektrik-elektronik, bilgisayar ve biyomedikal alanlarında teknik geziler, PESTALK gibi söyleşiler ve atölyeler düzenleyen IEEE öğrenci topluluğu.",
            descriptionEn = "The IEEE student community running technical trips, talks such as PESTALK and workshops in electrical, computer and biomedical engineering."
        ),
        SeedClub(
            id = "engineering_club",
            nameTr = "Mühendislik Kulübü",
            nameEn = "Engineering Club",
            shortName = "",
            category = ClubCategory.TECH,
            memberCount = 178,
            descriptionTr = "Fabrika ve teknik gezileri, tasarım yarışmaları ve sektör buluşmalarıyla tüm mühendislik bölümlerinden öğrencileri bir araya getirir.",
            descriptionEn = "Brings together students from all engineering departments through factory and technical trips, design contests and industry meetups."
        ),
        SeedClub(
            id = "ai_data_science_club",
            nameTr = "Yapay Zeka ve Veri Bilimi Kulübü",
            nameEn = "Artificial Intelligence and Data Science Club",
            shortName = "AI",
            category = ClubCategory.TECH,
            memberCount = 241,
            descriptionTr = "Makine öğrenmesi, üretken yapay zekâ ve veri analizi üzerine atölyeler, proje grupları ve söyleşiler düzenler.",
            descriptionEn = "Runs workshops, project groups and talks on machine learning, generative AI and data analysis."
        ),
        SeedClub(
            id = "game_dev_esports_club",
            nameTr = "Oyun Geliştirme ve E-Spor Kulübü",
            nameEn = "Game Development and Esports Club",
            shortName = "",
            category = ClubCategory.TECH,
            memberCount = 203,
            descriptionTr = "Oyun tasarımı ve geliştirme atölyeleri, oyun geceleri ve e-spor turnuvalarıyla oyun tutkunlarını buluşturur.",
            descriptionEn = "Brings gamers together with game design and development workshops, game nights and esports tournaments."
        ),
        SeedClub(
            id = "genetics_bioengineering_club",
            nameTr = "Genetik ve Biyomühendislik Kulübü",
            nameEn = "Genetics and Bioengineering Club",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 156,
            descriptionTr = "Genetik, biyoteknoloji ve adli bilimler alanında kongreler, laboratuvar atölyeleri ve söyleşiler düzenler.",
            descriptionEn = "Organizes congresses, lab workshops and talks in genetics, biotechnology and forensic sciences."
        ),
        SeedClub(
            id = "aviation_space_club",
            nameTr = "Havacılık ve Uzay Kulübü",
            nameEn = "Aviation and Space Club",
            shortName = "",
            category = ClubCategory.TECH,
            memberCount = 132,
            descriptionTr = "Havacılık teknolojileri, uzay bilimleri ve roket projeleri üzerine söyleşiler, gözlem geceleri ve teknik geziler düzenler.",
            descriptionEn = "Holds talks, stargazing nights and technical trips on aviation technology, space science and rocketry projects."
        ),
        SeedClub(
            id = "scifi_fantasy_club",
            nameTr = "Bilim Kurgu ve Fantastik Kurgu Kulübü",
            nameEn = "Science Fiction and Fantasy Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 147,
            descriptionTr = "Film gösterimleri, kutu oyunları, LARP ve Mini YUCON etkinlikleriyle bilim kurgu ve fantastik kurgu severleri buluşturur.",
            descriptionEn = "Unites science fiction and fantasy fans with screenings, board games, LARP and Mini YUCON events."
        ),
        SeedClub(
            id = "business_club",
            nameTr = "İşletme Kulübü",
            nameEn = "Business Club",
            shortName = "",
            category = ClubCategory.BUSINESS,
            memberCount = 112,
            descriptionTr = "Vaka çalışmaları, sektör konuşmaları, şirket gezileri ve kariyer buluşmalarıyla işletme öğrencilerini bir araya getirir. Herkes katılabilir.",
            descriptionEn = "Brings business students together with case studies, industry talks, company visits and career meetups. Everyone is welcome."
        ),
        SeedClub(
            id = "economics_club",
            nameTr = "Ekonomi Kulübü",
            nameEn = "Economics Club",
            shortName = "",
            category = ClubCategory.BUSINESS,
            memberCount = 158,
            descriptionTr = "EcoFin zirveleri, ekonomi söyleşileri ve şirket gezileriyle güncel ekonomik gelişmeleri tartışmaya açar.",
            descriptionEn = "Opens today's economic developments for discussion through EcoFin summits, economics talks and company visits."
        ),
        SeedClub(
            id = "entrepreneurship_club",
            nameTr = "Girişimcilik Kulübü",
            nameEn = "Entrepreneurship Club",
            shortName = "",
            category = ClubCategory.BUSINESS,
            memberCount = 174,
            descriptionTr = "Fikirden şirkete: girişimcilik zirveleri, pitch geceleri, teknik geziler ve mentor buluşmaları. Fikri olan herkes katılabilir.",
            descriptionEn = "From idea to company: entrepreneurship summits, pitch nights, technical trips and mentor meetups. Everyone with an idea is welcome."
        ),
        SeedClub(
            id = "finance_investment_club",
            nameTr = "Finans ve Yatırım Kulübü",
            nameEn = "Finance and Investment Club",
            shortName = "",
            category = ClubCategory.BUSINESS,
            memberCount = 167,
            descriptionTr = "Portföy yönetimi, piyasa analizi ve yatırım stratejileri üzerine CoffeeTalks söyleşileri ve simülasyonlar düzenler.",
            descriptionEn = "Runs CoffeeTalks sessions and simulations on portfolio management, market analysis and investment strategies."
        ),
        SeedClub(
            id = "logistics_club",
            nameTr = "Lojistik Kulübü",
            nameEn = "Logistics Club",
            shortName = "",
            category = ClubCategory.BUSINESS,
            memberCount = 108,
            descriptionTr = "Lojistik girişimcileriyle söyleşiler, apron ve depo gezileri ve kariyer planlama buluşmaları düzenler.",
            descriptionEn = "Holds talks with logistics entrepreneurs, apron and warehouse tours and career planning meetups."
        ),
        SeedClub(
            id = "international_trade_club",
            nameTr = "Uluslararası Ticaret ve İşletmecilik Kulübü",
            nameEn = "International Trade and Business Club",
            shortName = "",
            category = ClubCategory.BUSINESS,
            memberCount = 94,
            descriptionTr = "Dış ticaret, gümrük ve küresel pazarlar üzerine söyleşi ve şirket ziyaretleri düzenler.",
            descriptionEn = "Holds talks and company visits on foreign trade, customs and global markets."
        ),
        SeedClub(
            id = "political_science_ir_club",
            nameTr = "Siyaset Bilimi ve Uluslararası İlişkiler Kulübü",
            nameEn = "Political Science and International Relations Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 126,
            descriptionTr = "Güncel siyasi gelişmeler, diplomasi ve dış politika üzerine paneller, okuma grupları ve söyleşiler düzenler.",
            descriptionEn = "Hosts panels, reading groups and talks on current politics, diplomacy and foreign policy."
        ),
        SeedClub(
            id = "law_club",
            nameTr = "Hukuk Kulübü",
            nameEn = "Law Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 231,
            descriptionTr = "Kurgusal davalar, mahkeme simülasyonları, hukuk bürosu gezileri ve alan söyleşileri düzenler.",
            descriptionEn = "Organizes moot courts, trial simulations, law firm visits and field talks."
        ),
        SeedClub(
            id = "model_un_club",
            nameTr = "Model Birleşmiş Milletler Kulübü",
            nameEn = "Model United Nations Club",
            shortName = "MUN",
            category = ClubCategory.SOCIAL,
            memberCount = 117,
            descriptionTr = "Model Birleşmiş Milletler konferansları, diplomasi eğitimleri ve delegasyon hazırlıklarıyla uluslararası ilişkilere ilgi duyanları buluşturur.",
            descriptionEn = "Brings together those interested in international affairs through Model United Nations conferences, diplomacy training and delegation prep."
        ),
        SeedClub(
            id = "debate_club",
            nameTr = "Münazara Kulübü",
            nameEn = "Debate Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 97,
            descriptionTr = "Argüman eğitimleri, çalışma maçları ve ulusal turnuvalarla eleştirel düşünme ve hitabeti geliştirir.",
            descriptionEn = "Builds critical thinking and public speaking with argument training, practice rounds and national tournaments."
        ),
        SeedClub(
            id = "theatre_club",
            nameTr = "Tiyatro Kulübü",
            nameEn = "Theatre Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 139,
            descriptionTr = "Haftalık provalar, Stanislavski okuma grupları ve dönem sonu oyunlarıyla sahneye çıkmak isteyen herkese açık.",
            descriptionEn = "Open to everyone who wants to be on stage, with weekly rehearsals, Stanislavski reading groups and end-of-term plays."
        ),
        SeedClub(
            id = "music_club",
            nameTr = "Müzik Kulübü",
            nameEn = "Music Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 163,
            descriptionTr = "Çoksesli koro provaları, kampüs konserleri ve jam buluşmalarıyla müziği paylaştırır.",
            descriptionEn = "Shares music through polyphonic choir rehearsals, campus concerts and jam sessions."
        ),
        SeedClub(
            id = "dance_club",
            nameTr = "Dans Kulübü",
            nameEn = "Dance Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 121,
            descriptionTr = "Latin, modern ve sokak dansı derslerinden gösterilere kadar her seviyeye açık dans topluluğu.",
            descriptionEn = "A dance community open to all levels, from Latin, modern and street dance classes to performances."
        ),
        SeedClub(
            id = "folk_dance_folklore_club",
            nameTr = "Halk Dansları ve Folklor Kulübü",
            nameEn = "Folk Dance and Folklore Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 118,
            descriptionTr = "Halk dansı provaları, kültür sohbetleri ve gösterilerle Anadolu kültürünü yaşatır.",
            descriptionEn = "Keeps Anatolian culture alive through folk dance rehearsals, culture talks and performances."
        ),
        SeedClub(
            id = "photography_club",
            nameTr = "Fotoğrafçılık Kulübü",
            nameEn = "Photography Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 128,
            descriptionTr = "Çekim gezileri, atölyeler ve sergilerle fotoğraf meraklılarını bir araya getiren kampüs kulübü. Herkes katılabilir.",
            descriptionEn = "A campus club that brings photography lovers together through photo walks, workshops and exhibitions. Everyone is welcome."
        ),
        SeedClub(
            id = "cinema_club",
            nameTr = "Sinema Kulübü",
            nameEn = "Cinema Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 96,
            descriptionTr = "Kısa film gösterimleri, yönetmen sohbetleri ve analiz buluşmaları. Herkes katılabilir.",
            descriptionEn = "Short film screenings, director talks and analysis meetups. Everyone is welcome."
        ),
        SeedClub(
            id = "fine_arts_club",
            nameTr = "Güzel Sanatlar Kulübü",
            nameEn = "Fine Arts Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 104,
            descriptionTr = "Resim, heykel, illüstrasyon ve karma sanat atölyeleriyle kampüste üretim ve sergi kültürünü yaşatır.",
            descriptionEn = "Keeps a culture of making and exhibiting alive on campus with painting, sculpture, illustration and mixed-media workshops."
        ),
        SeedClub(
            id = "architecture_design_club",
            nameTr = "Mimarlık ve Tasarım Kulübü",
            nameEn = "Architecture and Design Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 184,
            descriptionTr = "Mimarlık ve tasarım öğrencilerini atölyeler, mezun söyleşileri, portfolyo klinikleri ve yapı gezileriyle buluşturur.",
            descriptionEn = "Brings architecture and design students together through workshops, alumni talks, portfolio clinics and site visits."
        ),
        SeedClub(
            id = "fashion_textile_design_club",
            nameTr = "Moda ve Tekstil Tasarımı Kulübü",
            nameEn = "Fashion and Textile Design Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 88,
            descriptionTr = "Moda çizimi, sürdürülebilir tekstil ve defile hazırlıkları üzerine atölyeler ve sektör buluşmaları düzenler.",
            descriptionEn = "Runs workshops and industry meetups on fashion illustration, sustainable textiles and runway show preparation."
        ),
        SeedClub(
            id = "literature_club",
            nameTr = "Edebiyat Kulübü",
            nameEn = "Literature Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 92,
            descriptionTr = "Okuma grupları, yaratıcı yazarlık atölyeleri ve yazar söyleşileriyle edebiyat severleri buluşturur.",
            descriptionEn = "Brings literature lovers together with reading groups, creative writing workshops and author talks."
        ),
        SeedClub(
            id = "communication_club",
            nameTr = "İletişim Kulübü",
            nameEn = "Communication Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 104,
            descriptionTr = "Medya, marka iletişimi ve sunum becerileri üzerine söyleşiler ve eğlenceli etkinlikler düzenler.",
            descriptionEn = "Hosts talks and fun events on media, brand communication and presentation skills."
        ),
        SeedClub(
            id = "public_relations_club",
            nameTr = "Halkla İlişkiler ve Tanıtım Kulübü",
            nameEn = "Public Relations and Publicity Club",
            shortName = "",
            category = ClubCategory.BUSINESS,
            memberCount = 83,
            descriptionTr = "Marka iletişimi, kriz yönetimi ve dijital tanıtım üzerine vaka çalışmaları ve sektör söyleşileri düzenler.",
            descriptionEn = "Holds case studies and industry talks on brand communication, crisis management and digital publicity."
        ),
        SeedClub(
            id = "gastronomy_culinary_club",
            nameTr = "Gastronomi ve Mutfak Sanatları Kulübü",
            nameEn = "Gastronomy and Culinary Arts Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 97,
            descriptionTr = "Mutfak atölyeleri, tadım etkinlikleri ve şef söyleşileriyle gastronomi kültürünü kampüse taşır.",
            descriptionEn = "Brings gastronomy culture to campus with cooking workshops, tastings and chef talks."
        ),
        SeedClub(
            id = "medical_students_association",
            nameTr = "Tıp Öğrencileri Birliği",
            nameEn = "Medical Students Association",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 187,
            descriptionTr = "Sağlık sempozyumları, afet ve simülasyon eğitimleri ve sosyal sorumluluk koşularıyla tıp öğrencilerini buluşturur.",
            descriptionEn = "Brings medical students together through health symposia, disaster and simulation training and charity runs."
        ),
        SeedClub(
            id = "dentistry_club",
            nameTr = "Diş Hekimliği Kulübü",
            nameEn = "Dentistry Club",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 134,
            descriptionTr = "Diş hekimliği öğrencileri için klinik söyleşiler, toplum sağlığı taramaları ve kongreler düzenler.",
            descriptionEn = "Organizes clinical talks, community health screenings and congresses for dentistry students."
        ),
        SeedClub(
            id = "pharmacy_club",
            nameTr = "Eczacılık Kulübü",
            nameEn = "Pharmacy Club",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 112,
            descriptionTr = "İlaç sektörü gezileri, klinik eczacılık söyleşileri ve farkındalık kampanyaları düzenler.",
            descriptionEn = "Organizes pharmaceutical industry visits, clinical pharmacy talks and awareness campaigns."
        ),
        SeedClub(
            id = "nutrition_dietetics_club",
            nameTr = "Beslenme ve Diyetetik Kulübü",
            nameEn = "Nutrition and Dietetics Club",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 121,
            descriptionTr = "Sağlıklı beslenme yarışmaları, sempozyumlar ve uzman söyleşileriyle bilinçli beslenmeyi destekler.",
            descriptionEn = "Promotes mindful eating with healthy-eating contests, symposia and expert talks."
        ),
        SeedClub(
            id = "physiotherapy_club",
            nameTr = "Fizyoterapi ve Rehabilitasyon Kulübü",
            nameEn = "Physiotherapy and Rehabilitation Club",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 109,
            descriptionTr = "Sporcu sağlığı sempozyumları, egzersiz atölyeleri ve rehabilitasyon alanında uygulamalı eğitimler düzenler.",
            descriptionEn = "Runs athlete health symposia, exercise workshops and hands-on training in rehabilitation."
        ),
        SeedClub(
            id = "nursing_club",
            nameTr = "Hemşirelik Kulübü",
            nameEn = "Nursing Club",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 86,
            descriptionTr = "İlk yardım eğitimleri, sağlık taramaları ve meslek söyleşileriyle hemşirelik öğrencilerini destekler.",
            descriptionEn = "Supports nursing students with first aid training, health screenings and career talks."
        ),
        SeedClub(
            id = "psychology_club",
            nameTr = "Psikoloji Kulübü",
            nameEn = "Psychology Club",
            shortName = "",
            category = ClubCategory.HEALTH,
            memberCount = 205,
            descriptionTr = "Psikoloji günleri, klinisyen söyleşileri ve atölyelerle ruh sağlığı farkındalığını artırır.",
            descriptionEn = "Raises mental health awareness with psychology days, clinician talks and workshops."
        ),
        SeedClub(
            id = "ataturkist_thought_club",
            nameTr = "Atatürkçü Düşünce Kulübü",
            nameEn = "Atatürkist Thought Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 142,
            descriptionTr = "Atatürk ilke ve devrimlerini söyleşiler, fikir sofraları ve anma programlarıyla tartışan kulüp.",
            descriptionEn = "Discusses Atatürk's principles and reforms through talks, discussion circles and commemorations."
        ),
        SeedClub(
            id = "social_support_club",
            nameTr = "Sosyal Destek ve Dayanışma Kulübü",
            nameEn = "Social Support and Solidarity Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 93,
            descriptionTr = "Sosyal sorumluluk bilinci oluşturmak ve dayanışmayı desteklemek için yardım kampanyaları düzenler.",
            descriptionEn = "Runs aid campaigns to build social responsibility awareness and support solidarity."
        ),
        SeedClub(
            id = "animal_rights_nature_club",
            nameTr = "Hayvan Hakları ve Doğayı Koruma Kulübü",
            nameEn = "Animal Rights and Nature Conservation Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 138,
            descriptionTr = "Kampüs hayvanlarının bakımı, barınak ziyaretleri ve doğa koruma kampanyaları düzenler.",
            descriptionEn = "Organizes care for campus animals, shelter visits and nature conservation campaigns."
        ),
        SeedClub(
            id = "environment_sustainability_club",
            nameTr = "Çevre ve Sürdürülebilirlik Kulübü",
            nameEn = "Environment and Sustainability Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 101,
            descriptionTr = "Geri dönüşüm kampanyaları, sıfır atık atölyeleri ve sürdürülebilirlik söyleşileriyle yeşil kampüs bilincini büyütür.",
            descriptionEn = "Grows green-campus awareness through recycling campaigns, zero-waste workshops and sustainability talks."
        ),
        SeedClub(
            id = "young_red_crescent_club",
            nameTr = "Genç Kızılay Kulübü",
            nameEn = "Young Red Crescent Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 149,
            descriptionTr = "İlk yardım, afet hazırlığı ve psikolojik ilk yardım eğitimleriyle gönüllüleri afetlere hazırlar; kan bağışı kampanyaları düzenler.",
            descriptionEn = "Prepares volunteers for disasters with first aid, disaster readiness and psychological first aid training, and runs blood drives."
        ),
        SeedClub(
            id = "losev_club",
            nameTr = "LÖSEV Fayda Kulübü",
            nameEn = "LÖSEV Benefit Club",
            shortName = "LÖSEV",
            category = ClubCategory.SOCIAL,
            memberCount = 91,
            descriptionTr = "Lösemili çocuklar ve aileleri için farkındalık, bağış ve gönüllülük etkinlikleri düzenler.",
            descriptionEn = "Runs awareness, fundraising and volunteering events for children with leukemia and their families."
        ),
        SeedClub(
            id = "community_volunteers_club",
            nameTr = "Toplum Gönüllüleri Kulübü",
            nameEn = "Community Volunteers Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 178,
            descriptionTr = "Köy okulu ziyaretleri, gönüllü dersler, huzurevi buluşmaları ve yardım etkinlikleriyle topluma katkı sağlar.",
            descriptionEn = "Gives back to the community with village school visits, volunteer tutoring, care home visits and charity events."
        ),
        SeedClub(
            id = "philosophy_club",
            nameTr = "Felsefe Kulübü",
            nameEn = "Philosophy Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 77,
            descriptionTr = "Felsefe okumaları, tartışma oturumları ve filmler üzerinden felsefe buluşmaları düzenler.",
            descriptionEn = "Hosts philosophy readings, discussion sessions and philosophy-through-film meetups."
        ),
        SeedClub(
            id = "history_club",
            nameTr = "Tarih Kulübü",
            nameEn = "History Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 84,
            descriptionTr = "Tarih söyleşileri, müze ve tarihi yarımada gezileriyle geçmişi birlikte keşfetmeye davet eder.",
            descriptionEn = "Invites you to explore the past together through history talks, museum visits and tours of the historic peninsula."
        ),
        SeedClub(
            id = "sociology_anthropology_club",
            nameTr = "Sosyoloji ve Antropoloji Kulübü",
            nameEn = "Sociology and Anthropology Club",
            shortName = "",
            category = ClubCategory.SOCIAL,
            memberCount = 101,
            descriptionTr = "Uygulamalı antropoloji çalışmaları, saha gezileri ve toplumsal konular üzerine buluşmalar düzenler.",
            descriptionEn = "Organizes applied anthropology work, field trips and meetups on social issues."
        ),
        SeedClub(
            id = "erasmus_student_network",
            nameTr = "Erasmus Öğrenci Ağı",
            nameEn = "Erasmus Student Network",
            shortName = "ESN",
            category = ClubCategory.SOCIAL,
            memberCount = 162,
            descriptionTr = "Değişim öğrencilerinin kampüse uyumunu kolaylaştırır; kültür geceleri, geziler ve dil değişim buluşmaları düzenler.",
            descriptionEn = "Helps exchange students settle in and runs culture nights, trips and language exchange meetups."
        ),
        SeedClub(
            id = "outdoor_sports_club",
            nameTr = "Doğa Sporları Kulübü",
            nameEn = "Outdoor Sports Club",
            shortName = "",
            category = ClubCategory.SPORTS,
            memberCount = 196,
            descriptionTr = "Doğa yürüyüşleri, kamp, koşu (Yeditepe Runners), yoga ve pilates etkinlikleriyle aktif bir kampüs yaşamı sunar.",
            descriptionEn = "Offers an active campus life with hikes, camping, running (Yeditepe Runners), yoga and pilates."
        ),
        SeedClub(
            id = "sailing_maritime_club",
            nameTr = "Yelken ve Denizcilik Kulübü",
            nameEn = "Sailing and Maritime Club",
            shortName = "",
            category = ClubCategory.SPORTS,
            memberCount = 89,
            descriptionTr = "Yelken ve kürek eğitimleri, regatalar ve denizcilik kültürü buluşmaları düzenler.",
            descriptionEn = "Runs sailing and rowing training, regattas and maritime culture meetups."
        ),
        SeedClub(
            id = "underwater_sports_club",
            nameTr = "Sualtı Sporları Kulübü",
            nameEn = "Underwater Sports Club",
            shortName = "",
            category = ClubCategory.SPORTS,
            memberCount = 74,
            descriptionTr = "Dalış eğitimleri, sualtı fotoğrafçılığı ve deniz temizliği etkinlikleri düzenler.",
            descriptionEn = "Organizes diving courses, underwater photography and sea clean-up events."
        ),
        SeedClub(
            id = "ski_snowboard_club",
            nameTr = "Kayak ve Snowboard Kulübü",
            nameEn = "Ski and Snowboard Club",
            shortName = "",
            category = ClubCategory.SPORTS,
            memberCount = 143,
            descriptionTr = "Kayak ve snowboard kampları, başlangıç eğitimleri ve kış gezileri düzenler.",
            descriptionEn = "Organizes ski and snowboard camps, beginner lessons and winter trips."
        ),
        SeedClub(
            id = "tennis_club",
            nameTr = "Tenis Kulübü",
            nameEn = "Tennis Club",
            shortName = "",
            category = ClubCategory.SPORTS,
            memberCount = 81,
            descriptionTr = "Her seviyeye açık tenis antrenmanları, kampüs içi turnuvalar ve maç günleri düzenler.",
            descriptionEn = "Holds tennis practice for all levels, campus tournaments and match days."
        ),
        SeedClub(
            id = "motorsports_automotive_club",
            nameTr = "Motor Sporları ve Otomotiv Kulübü",
            nameEn = "Motorsports and Automotive Club",
            shortName = "",
            category = ClubCategory.SPORTS,
            memberCount = 98,
            descriptionTr = "Otomotiv teknolojileri, fabrika gezileri, karting ve motor sporları etkinlikleri düzenler.",
            descriptionEn = "Runs events on automotive technology, factory visits, karting and motorsports."
        ),
        SeedClub(
            id = "chess_club",
            nameTr = "Satranç Kulübü",
            nameEn = "Chess Club",
            shortName = "",
            category = ClubCategory.SPORTS,
            memberCount = 112,
            descriptionTr = "Haftalık satranç buluşmaları, simultane gösterileri ve üniversiteler arası turnuvalar düzenler.",
            descriptionEn = "Hosts weekly chess meetups, simultaneous exhibitions and inter-university tournaments."
        ),
        SeedClub(
            id = "culture_travel_club",
            nameTr = "Kültür ve Gezi Kulübü",
            nameEn = "Culture and Travel Club",
            shortName = "",
            category = ClubCategory.ART,
            memberCount = 168,
            descriptionTr = "Şehir ve kültür gezileri, karaoke ve konser geceleriyle kampüs sosyal hayatını canlandırır.",
            descriptionEn = "Livens up campus social life with city and culture trips, karaoke and concert nights."
        )
    )

    val ids: List<String> = all.map { it.id }

    fun byId(id: String): SeedClub? = all.firstOrNull { it.id == id }
}
