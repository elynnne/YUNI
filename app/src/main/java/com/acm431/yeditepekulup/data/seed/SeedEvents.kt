package com.acm431.yeditepekulup.data.seed

import com.acm431.yeditepekulup.util.DateUtils

/** DatabaseSeeder'ın `events` koleksiyonuna yazdığı etkinlik tanımı. */
data class SeedEvent(
    val id: String,
    val clubId: String,
    val title: String,
    val descriptionTr: String,
    val descriptionEn: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    val capacity: Long,
    val approvedCount: Long,
    val organizers: String
)

/**
 * Örnek etkinlikler.
 *
 * 1) "Kulüp Etkinlikleri" PDF takvimindeki (30 Kasım – 20 Aralık 2026) 136 etkinlik gerçek tarih/saat/yer
 *    bilgileriyle `seed_001` … `seed_136` kimlikleriyle eklenir. Bu tarihlerden geçmiş olanlar uygulamada
 *    otomatik "Tarihi Geçmiş" görünür. Kişisel veri saklamamak için başlıklardaki konuşmacı/sanatçı adları çıkarılmıştır.
 *    Her etkinlik güncel 57 kulüpten birine bağlıdır (SEED_VERSION 2 eşlemesi); özgün düzenleyici metni
 *    `organizers` alanında korunur. Ortak etkinlikler konuya en uygun kulübe bağlanmıştır.
 *
 * 2) Sunum için ilk çalıştırma anına göre hesaplanan 15 demo etkinlik (`demo_01` … `demo_15`):
 *    Fotoğrafçılık, Sinema, Bilişim, Yapay Zeka ve Veri Bilimi, İşletme, Girişimcilik, Mimarlık ve Tasarım,
 *    Psikoloji, Müzik ve Tiyatro kulüplerine yaklaşan etkinlikler + günü/saati geçmiş 2 etkinlik (demo_04, demo_06).
 */
object SeedEvents {

    private data class Row(
        val date: String,
        val start: String,
        val end: String,
        val title: String,
        val clubId: String,
        val organizers: String,
        val location: String
    )

    private val calendarRows: List<Row> = listOf(
        // 30 Kasım Pazartesi
        Row("2026-11-30", "14:00", "16:00", "Fikir Sofrası", "ataturkist_thought_club", "Atatürkçü Düşünce", "Hukuk 209"),
        Row("2026-11-30", "15:00", "17:00", "In-Ear", "music_club", "Müzik", "GSF Plato A"),
        Row("2026-11-30", "18:00", "20:00", "Coffee Talk", "logistics_club", "Lojistik", "Cam Kubbe"),
        Row("2026-11-30", "18:00", "21:00", "Prova", "theatre_club", "Tiyatro", "GSF Konferans Salonu"),
        Row("2026-11-30", "19:00", "22:00", "Mikrodalga Argüman Eğitimi", "debate_club", "Münazara", "Hukuk Z10-A"),
        // 1 Aralık Salı
        Row("2026-12-01", "10:00", "16:30", "İstanbul Havalimanı Teknik Gezisi", "entrepreneurship_club", "Liderlik ve Girişimcilik & E-Ticaret", "Arnavutköy"),
        Row("2026-12-01", "13:00", "15:30", "Bir Geminin Hukuki Hayatı", "law_club", "Hukuk", "Hukuk Z10"),
        Row("2026-12-01", "17:00", "18:00", "Yoga Dersi", "outdoor_sports_club", "Spor", "Sosyal Tesisler -3. Kat Spor Salonu"),
        Row("2026-12-01", "17:00", "18:00", "Çocuklara Gönüllü Ders", "community_volunteers_club", "Eğitim Araştırmaları", "Çevrim içi"),
        Row("2026-12-01", "17:00", "20:00", "Prova (1–2 Aralık)", "theatre_club", "Tiyatro", "GSF Konferans Salonu"),
        Row("2026-12-01", "18:00", "21:00", "Yangın Teorik-1 ve Hortum Atma Eğitimi", "young_red_crescent_club", "Doğada Arama Kurtarma", "Kulüp Odası"),
        // 2 Aralık Çarşamba
        Row("2026-12-02", "10:15", "12:00", "Darülaceze Ziyareti", "community_volunteers_club", "Dilek Gönüllüleri & Sağlık – Fizyoterapi ve Rehabilitasyon Öğrenci Topluluğu", "Ataşehir"),
        Row("2026-12-02", "13:00", "15:30", "Nestlé Genel Müdürlük Gezisi", "economics_club", "Ekonomi ve Finans", "Maltepe"),
        Row("2026-12-02", "13:30", "15:00", "Kitaptan Duruşma Salonuna: Bir Ceza Avukatının Gözünden", "law_club", "Hukuk", "Hukuk Z10"),
        Row("2026-12-02", "16:00", "18:00", "Tanışma Toplantısı", "sociology_anthropology_club", "Sosyal Bilimler", "Hukuk Z10-A"),
        Row("2026-12-02", "16:00", "18:30", "Reverse Pitching Arena: Wharton Modeli", "business_club", "İşletme – Pazarlama ve İnovasyon", "Hukuk Z10"),
        Row("2026-12-02", "18:00", "19:00", "Köy Okulu Ziyareti Kura Etkinliği", "community_volunteers_club", "Dilek Gönüllüleri", "Hukuk 205"),
        Row("2026-12-02", "18:00", "21:00", "Stanislavski Sistemi Makale Tartışması", "theatre_club", "Tiyatro", "Hukuk 217"),
        Row("2026-12-02", "18:30", "22:00", "Çalışma Maçı ve Münazara Eğitimi", "debate_club", "Münazara", "Hukuk Z10-A"),
        // 3 Aralık Perşembe
        Row("2026-12-03", "11:00", "14:30", "Nevco Holding Şirket Gezisi", "business_club", "E-Ticaret", "Başakşehir"),
        Row("2026-12-03", "14:00", "16:00", "Rekabet Hukuku Kapsamında Topla-Dağıt Kartelleri ve Bilgi Değişim Atölyesi", "law_club", "Hukuk", "Hukuk Z10-A"),
        Row("2026-12-03", "16:00", "17:00", "Pilates Dersi", "outdoor_sports_club", "Spor", "Sosyal Tesisler -3. Kat"),
        Row("2026-12-03", "16:00", "17:00", "Prompt Your Future", "ai_data_science_club", "Bilişim", "Mavi Salon"),
        Row("2026-12-03", "16:30", "18:30", "Engelliler Günü'ne Özel İstanbul Diyalog Müzesi Gezisi", "business_club", "İşletme", "Şişli"),
        Row("2026-12-03", "19:00", "22:00", "Koşu Etkinliği", "outdoor_sports_club", "Spor", "Kadıköy"),
        // 4 Aralık Cuma
        Row("2026-12-04", "09:00", "20:00", "GençİZ 2026", "informatics_club", "Bilişim", "Şişli"),
        Row("2026-12-04", "14:00", "15:30", "Uygulamalı Antropoloji (ANT 317 kapsamında)", "sociology_anthropology_club", "Sosyal Bilimler", "GSF 102"),
        Row("2026-12-04", "14:00", "16:00", "Fikri Mülkiyet Hukukunda Avukatlık", "law_club", "Hukuk", "Hukuk Z10-A"),
        Row("2026-12-04", "18:00", "21:00", "Koro Provası", "music_club", "Müzik – Yeditepe Çoksesli Korosu", "İnan Kıraç Konferans Salonu"),
        // 5 Aralık Cumartesi
        Row("2026-12-05", "08:00", "19:00", "Aile Hukuku Mahkeme Simülasyonu", "law_club", "Hukuk", "Hukuk Z11"),
        Row("2026-12-05", "08:30", "13:00", "Büyükada Koşu ve Yoga Etkinliği", "outdoor_sports_club", "Spor – Yeditepe Runners", "Adalar"),
        Row("2026-12-05", "09:00", "18:00", "Yeditepe Entrepreneurship Summit Plus (YES+)", "entrepreneurship_club", "Liderlik ve Girişimcilik", "İnan Kıraç Konferans Salonu ve Fuaye"),
        Row("2026-12-05", "09:00", "22:00", "Yeditepe CUP Ulusal Münazara Turnuvası (5–6 Aralık)", "debate_club", "Münazara", "Hukuk Z01, Z02, Z03, Z06, Z07, Z10, Z10-A, Z12, Z16, Z17, 101"),
        Row("2026-12-05", "10:00", "17:00", "Psikoloji Günleri (5–6 Aralık)", "psychology_club", "Psikoloji", "GSF Konferans Salonu ve Fuaye"),
        // 6 Aralık Pazar
        Row("2026-12-06", "09:00", "12:00", "Unisports Koşabiliyorken Koşu Etkinliği", "outdoor_sports_club", "Spor – Yeditepe Runners", "Üsküdar"),
        Row("2026-12-06", "10:30", "12:30", "Kürek Eğitimi", "sailing_maritime_club", "Spor", "Maltepe"),
        // 7 Aralık Pazartesi
        Row("2026-12-07", "10:00", "17:00", "Ford Otosan Gölcük Fabrikası Şirket Gezisi", "business_club", "İşletme", "Kocaeli"),
        Row("2026-12-07", "18:00", "21:00", "Prova", "theatre_club", "Tiyatro", "GSF Konferans Salonu"),
        Row("2026-12-07", "18:00", "22:00", "LARP Toplantısı", "scifi_fantasy_club", "Bilim Kurgu", "Kulüp Odası"),
        Row("2026-12-07", "19:00", "20:30", "CoffeeTalks: Sardis Portföy", "finance_investment_club", "Ekonomi ve Finans", "Kırmızı Kafe"),
        // 8 Aralık Salı
        Row("2026-12-08", "09:00", "13:00", "Yıldız Holding Teknik Gezisi", "ieee_student_branch", "IEEE – Women in Engineering", "Üsküdar"),
        Row("2026-12-08", "16:00", "20:00", "Kuşaklar Arası Sohbetler: Bursa'nın Rengi, Kaşığın Ritmi", "folk_dance_folklore_club", "Folklor", "GSF Konferans Salonu"),
        Row("2026-12-08", "17:00", "18:00", "Yoga Dersi", "outdoor_sports_club", "Spor", "Sosyal Tesisler -3. Kat"),
        Row("2026-12-08", "17:30", "19:30", "Yeditepe Kadını Konuşuyor", "business_club", "Women in Business", "Üzeyir Garih Salonu"),
        Row("2026-12-08", "18:00", "21:00", "Prova (8–9 Aralık)", "theatre_club", "Tiyatro", "GSF Konferans Salonu"),
        Row("2026-12-08", "18:00", "21:00", "Pai Sho Atölyesi", "game_dev_esports_club", "Oyun Geliştirme ve Animasyon", "Kulüp Odası"),
        Row("2026-12-08", "18:00", "22:00", "Blood on the Clocktower", "scifi_fantasy_club", "Bilim Kurgu & Münazara", "Kulüp Odası"),
        Row("2026-12-08", "19:00", "21:00", "Zor Zamanlarda Yanında Olmak: Psikolojik İlk Yardım", "young_red_crescent_club", "Doğada Arama Kurtarma", "Kulüp Odası"),
        // 9 Aralık Çarşamba
        Row("2026-12-09", "10:00", "12:00", "Sıra Dışı Şehirler Sıra Dışı Hikâyeler: Kültürlerin Buluştuğu Küçük Kent Galata", "folk_dance_folklore_club", "Folklor", "Çevrim içi"),
        Row("2026-12-09", "15:00", "18:30", "PESTALK", "ieee_student_branch", "IEEE – Power & Energy Society", "Üzeyir Garih Salonu"),
        Row("2026-12-09", "18:00", "21:00", "Stanislavski Sistemi Makale Tartışması", "theatre_club", "Tiyatro", "Hukuk 217"),
        Row("2026-12-09", "18:00", "22:00", "Kutu Oyunu Etkinliği", "scifi_fantasy_club", "BAGO - Yurt Etkinlikleri & Bilim Kurgu", "Kulüp Odası"),
        Row("2026-12-09", "19:00", "22:00", "YUMACARA", "business_club", "İşletme", "Ataşehir"),
        // 10 Aralık Perşembe
        Row("2026-12-10", "09:00", "13:30", "Letgo Şirket Gezisi", "business_club", "E-Ticaret", "Sarıyer"),
        Row("2026-12-10", "10:00", "13:00", "Mooddate", "psychology_club", "Psikoloji", "Üsküdar"),
        Row("2026-12-10", "10:00", "15:00", "EcoFin Summit", "economics_club", "Ekonomi ve Finans", "Üzeyir Garih Salonu"),
        Row("2026-12-10", "13:00", "15:30", "Bir Geminin Hukuki Hayatı", "law_club", "Hukuk", "Hukuk 109"),
        Row("2026-12-10", "16:00", "17:00", "Pilates Dersi", "outdoor_sports_club", "Spor", "Sosyal Tesisler -3. Kat"),
        Row("2026-12-10", "16:00", "18:00", "Mezun Gözünden: ÇAP ve Yan Dal", "architecture_design_club", "Mimarlık", "GSF Konferans Salonu"),
        Row("2026-12-10", "16:00", "18:00", "Uzman Diyetisyen ile 2. Sağlıklı Beslenme Yarışması", "nutrition_dietetics_club", "Sağlık", "Mavi Salon"),
        Row("2026-12-10", "18:00", "22:00", "Craft: Mini YUCON", "scifi_fantasy_club", "Bilim Kurgu", "Kulüp Odası"),
        Row("2026-12-10", "19:00", "21:00", "Yangın Teorik-2 ve Karanlık Oda Eğitimi", "young_red_crescent_club", "Doğada Arama Kurtarma", "Kulüp Odası"),
        Row("2026-12-10", "19:00", "22:00", "Koşu Etkinliği", "outdoor_sports_club", "Spor – Yeditepe Runners", "Kadıköy"),
        // 11 Aralık Cuma
        Row("2026-12-11", "16:00", "19:30", "Magic: The Gathering Turnuvası", "scifi_fantasy_club", "Bilim Kurgu", "Kulüp Odası"),
        Row("2026-12-11", "18:00", "22:00", "Koro Provası", "music_club", "Müzik – Yeditepe Çoksesli Korosu", "GSF Konferans Salonu"),
        Row("2026-12-11", "19:30", "22:00", "TGIF!", "scifi_fantasy_club", "Bilim Kurgu", "Ataşehir"),
        Row("2026-12-11", "22:00", "22:00", "Sinop-Bolu Gezisi (11–13 Aralık)", "photography_club", "Fotoğrafçılık", "Sinop ve Bolu"),
        // 12 Aralık Cumartesi
        Row("2026-12-12", "08:00", "19:00", "Spor Hukuku Kurgusal Davası", "law_club", "Hukuk", "Hukuk Z11"),
        Row("2026-12-12", "09:00", "19:00", "4. Sporcu Sağlığı Sempozyumu", "physiotherapy_club", "Sağlık", "GSF Konferans Salonu"),
        Row("2026-12-12", "09:00", "21:00", "Marmara Üniversitesi Münazara Turnuvası (12–13 Aralık)", "debate_club", "Münazara", "Kadıköy"),
        Row("2026-12-12", "09:30", "17:00", "Minecraft Redstone Workshop: Mantık Kapılarına Giriş", "ieee_student_branch", "IEEE PES & IEEE Computer Society & Bilişim", "Mühendislik B0404"),
        Row("2026-12-12", "10:30", "14:30", "Köy Okulu Ziyareti (12–13 Aralık)", "community_volunteers_club", "Dilek Gönüllüleri", "Aydın"),
        Row("2026-12-12", "11:00", "14:00", "TÖB 5. Bölge Yerel Birlikleri Koşu Etkinliği", "medical_students_association", "Tıp", "Kadıköy"),
        // 13 Aralık Pazar
        Row("2026-12-13", "09:00", "12:00", "Koşu Etkinliği", "outdoor_sports_club", "Spor – Yeditepe Runners", "Kadıköy"),
        Row("2026-12-13", "10:30", "12:30", "Kürek Eğitimi", "sailing_maritime_club", "Spor", "Maltepe"),
        // 14 Aralık Pazartesi
        Row("2026-12-14", "13:00", "16:00", "Kafe Frankofon", "sociology_anthropology_club", "Sosyal Bilimler – Frankofoni", "Hukuk Z10"),
        Row("2026-12-14", "17:00", "19:30", "YUMACARA Mum Atölyesi", "business_club", "İşletme", "Kadıköy"),
        Row("2026-12-14", "18:00", "21:00", "Prova", "theatre_club", "Tiyatro", "GSF Konferans Salonu"),
        Row("2026-12-14", "19:00", "21:00", "PowerPointless: Yemekler", "communication_club", "İletişim", "Ataşehir"),
        Row("2026-12-14", "19:00", "22:00", "Koordinatörler Buluşması", "entrepreneurship_club", "Liderlik ve Girişimcilik", "Ataşehir"),
        Row("2026-12-14", "19:00", "22:00", "Karaoke Gecesi", "culture_travel_club", "BAGO - Yurt Etkinlikleri", "Cam Kubbe"),
        Row("2026-12-14", "20:00", "22:00", "Kariyer Departmanı Planlama Buluşması", "logistics_club", "Lojistik", "Ataşehir"),
        // 15 Aralık Salı
        Row("2026-12-15", "07:00", "17:00", "Indomie Teknik Gezisi", "ieee_student_branch", "IEEE – Women in Engineering", "Tekirdağ"),
        Row("2026-12-15", "14:00", "17:00", "LogiUP: Lojistik Girişimcileriyle İnteraktif Söyleşi", "logistics_club", "Lojistik", "Hukuk Z10"),
        Row("2026-12-15", "17:00", "18:00", "Yoga Dersi", "outdoor_sports_club", "Spor", "Sosyal Tesisler -3. Kat"),
        Row("2026-12-15", "17:00", "20:00", "Prova (15–16 Aralık)", "theatre_club", "Tiyatro", "GSF Konferans Salonu"),
        Row("2026-12-15", "18:00", "21:00", "Çizmeli Salı", "game_dev_esports_club", "Oyun Geliştirme ve Animasyon", "Kırmızı Kafe"),
        Row("2026-12-15", "18:00", "22:00", "Tıp Kulübü ile Münazara Turnuvası", "debate_club", "Münazara & Tıp", "Hukuk 105, 109, 111, 119"),
        Row("2026-12-15", "18:00", "22:00", "Film Gösterimi: Dune – Çöl Gezegeni", "scifi_fantasy_club", "Bilim Kurgu", "Kulüp Odası"),
        Row("2026-12-15", "18:30", "21:45", "Çorbada Tuzun Olsun", "community_volunteers_club", "E-Ticaret & Dilek Gönüllüleri", "Beyoğlu"),
        Row("2026-12-15", "19:00", "20:30", "Mezun Olduk, Peki Ya Şimdi?", "economics_club", "Ekonomi ve Finans", "Hukuk Z10-A"),
        // 16 Aralık Çarşamba
        Row("2026-12-16", "09:00", "18:00", "Tatlı Atölyesi", "genetics_bioengineering_club", "Biyoteknoloji & Dans & Atatürkçü Düşünce", "YUTTO Kıl Çadır"),
        Row("2026-12-16", "10:00", "17:00", "Kış Marketi (16–17 Aralık)", "entrepreneurship_club", "Women in Business", "Mühendislik Binası Avlusu"),
        Row("2026-12-16", "14:00", "16:00", "Gün+ Partners Ofis Ziyareti", "law_club", "Hukuk", "Şişli"),
        Row("2026-12-16", "14:30", "16:30", "Kılınç Hukuk Bürosu Gezisi", "law_club", "Hukuk", "Sarıyer"),
        Row("2026-12-16", "16:00", "18:30", "Growth Clinic: Pazarlama Kliniği (Stanford Modeli)", "business_club", "İşletme – Pazarlama ve İnovasyon", "Mario Levi Salonu"),
        Row("2026-12-16", "17:00", "19:00", "7. Adli Bilimler Kongresi Görevli Bilgilendirme ve Hazırlık Buluşması", "genetics_bioengineering_club", "Biyoteknoloji", "Hukuk Z10"),
        Row("2026-12-16", "17:00", "19:00", "2027 Vision Board Etkinliği", "sociology_anthropology_club", "Sosyal Bilimler – Çeviribilim", "GSF Ek Binası 4E04"),
        Row("2026-12-16", "18:00", "20:00", "Kurabiye Süsleme Atölyesi", "engineering_club", "Makine Mühendisliği", "Cam Kubbe"),
        Row("2026-12-16", "18:00", "21:00", "Stanislavski Sistemi Makale Tartışması", "theatre_club", "Tiyatro", "Hukuk 217"),
        Row("2026-12-16", "18:00", "22:00", "Prova", "folk_dance_folklore_club", "Folklor", "İnan Kıraç Konferans Salonu"),
        Row("2026-12-16", "18:00", "22:00", "Film Gösterimi: Dune – Bölüm 2", "scifi_fantasy_club", "Bilim Kurgu", "Kulüp Odası"),
        Row("2026-12-16", "19:00", "20:30", "EcoFin CoffeeTalks: Rasyonet", "finance_investment_club", "Ekonomi ve Finans", "Kırmızı Kafe"),
        Row("2026-12-16", "19:00", "22:00", "Quiz Night", "entrepreneurship_club", "Liderlik ve Girişimcilik", "Ataşehir"),
        Row("2026-12-16", "20:00", "00:00", "Dönem Sonu Konseri", "music_club", "E-Ticaret & Spor & Endüstri Mühendisleri & IEEE & Liderlik ve Girişimcilik & Tıp", "Şişli"),
        // 17 Aralık Perşembe
        Row("2026-12-17", "11:00", "12:30", "İletişim Söyleşileri: Şekerbank Marka Yönetimi", "communication_club", "İletişim", "GSF 304"),
        Row("2026-12-17", "11:00", "13:00", "CoffeeTalk", "logistics_club", "Lojistik", "Kırmızı Kafe"),
        Row("2026-12-17", "12:00", "13:00", "Sosyal Bilimler Buluşması", "sociology_anthropology_club", "Sosyal Bilimler", "Hukuk 114"),
        Row("2026-12-17", "13:00", "16:00", "Anatolia Geneworks Teknik Gezisi", "ieee_student_branch", "IEEE – Engineering in Medicine & Biology Society", "Sultanbeyli"),
        Row("2026-12-17", "14:00", "16:00", "Pelister Keki Saraç & Co Büro Ziyareti", "law_club", "Hukuk", "Beşiktaş"),
        Row("2026-12-17", "16:00", "17:00", "Pilates Dersi", "outdoor_sports_club", "Spor", "Sosyal Tesisler -3. Kat"),
        Row("2026-12-17", "17:00", "18:30", "Şirketler Değişiyor, Peki Ya Çalışanlar?", "business_club", "E-Ticaret & İşletme", "Mario Levi Salonu"),
        Row("2026-12-17", "17:30", "22:00", "Yardım İçin Sanat", "community_volunteers_club", "Dilek Gönüllüleri", "İnan Kıraç Konferans Salonu"),
        Row("2026-12-17", "18:00", "22:00", "Craft: Mini YUCON", "scifi_fantasy_club", "Bilim Kurgu", "Kulüp Odası"),
        Row("2026-12-17", "19:00", "22:00", "Koşu Etkinliği", "outdoor_sports_club", "Spor – Yeditepe Runners", "Kadıköy"),
        Row("2026-12-17", "22:30", "00:00", "YUMK Shuffle Concert", "music_club", "Müzik", "Ataşehir"),
        // 18 Aralık Cuma
        Row("2026-12-18", "09:00", "12:00", "İşin Duayenleri", "business_club", "İşletme", "GSF Konferans Salonu"),
        Row("2026-12-18", "09:00", "14:00", "Pfizer Şirket Gezisi", "pharmacy_club", "Eczacılık", "Şişli"),
        Row("2026-12-18", "09:00", "16:00", "Arslan Makine Teknik Gezisi", "engineering_club", "Makine Mühendisliği", "Arnavutköy"),
        Row("2026-12-18", "09:00", "17:00", "Doğuş Holding Teknik Gezisi", "entrepreneurship_club", "Liderlik ve Girişimcilik", "Sarıyer"),
        Row("2026-12-18", "13:00", "15:30", "Doğal Afet ve Simülasyon Farkındalık Eğitimi", "medical_students_association", "Tıp", "Sultanbeyli"),
        Row("2026-12-18", "14:00", "16:00", "Ağır Ceza Mahkemesi Kurgusal Davası", "law_club", "Hukuk", "Hukuk Z11"),
        Row("2026-12-18", "14:00", "16:15", "Turkish Cargo Apron Gezisi", "logistics_club", "Lojistik", "Arnavutköy"),
        Row("2026-12-18", "14:00", "17:00", "CV Atölyesi ve Mülakat Simülasyonu", "informatics_club", "Bilgisayar Topluluğu", "Üzeyir Garih Salonu"),
        Row("2026-12-18", "18:00", "22:00", "Koro Provası", "music_club", "Müzik – Yeditepe Çoksesli Korosu", "STF Konferans Salonu"),
        // 19 Aralık Cumartesi
        Row("2026-12-19", "08:00", "18:00", "DevFest İstanbul 2026", "informatics_club", "Bilgisayar Topluluğu", "Şişli"),
        Row("2026-12-19", "08:30", "19:30", "7. Adli Bilimler Kongresi", "genetics_bioengineering_club", "Biyoteknoloji", "İnan Kıraç Konferans Salonu ve Fuaye"),
        Row("2026-12-19", "08:30", "22:00", "İTÜ Yarı Açık Münazara Turnuvası (19–20 Aralık)", "debate_club", "Münazara", "Sarıyer"),
        Row("2026-12-19", "09:00", "18:00", "Psikobesin: Zihin, Beslenme ve Davranışın Kesişiminde", "nutrition_dietetics_club", "Sağlık", "GSF Konferans Salonu"),
        Row("2026-12-19", "10:00", "18:00", "Klinisyen Günleri", "psychology_club", "Psikoloji", "Mario Levi Salonu"),
        Row("2026-12-19", "10:00", "18:00", "Mini YUCON: Paradox", "scifi_fantasy_club", "Bilim Kurgu", "Mühendislik Binası Avlusu"),
        Row("2026-12-19", "11:00", "14:30", "Morning Event", "economics_club", "Ekonomi ve Finans & Lojistik", "Ataşehir"),
        // 20 Aralık Pazar
        Row("2026-12-20", "09:00", "13:00", "Sabah Koşusu ve Matcha Atölyesi", "outdoor_sports_club", "Spor – Yeditepe Runners & Sağlık & Genç Yeşilay", "Kadıköy"),
        Row("2026-12-20", "10:30", "12:30", "Kürek Eğitimi", "sailing_maritime_club", "Spor", "Maltepe"),
        Row("2026-12-20", "15:00", "17:00", "Styku Teknik Gezisi", "nutrition_dietetics_club", "Sağlık", "Sarıyer"),
        Row("2026-12-20", "18:00", "19:30", "Etkinlik Planlama Buluşması", "business_club", "İşletme", "Hukuk Z10-A")
    )

    /** "Kontenjan Dolmak Üzere" rozetini takvim etkinliklerinde de görebilmek için birkaç etkinlik %80+ dolu başlar. */
    private val approvedOverrides: Map<String, Long> = mapOf(
        "seed_085" to 21L,
        "seed_089" to 22L,
        "seed_124" to 128L
    )

    val calendarCount: Int get() = calendarRows.size

    /** Takvim + demo etkinliklerinin tamamı. Demo tarihleri [nowMillis] anına göre hesaplanır. */
    fun build(nowMillis: Long = System.currentTimeMillis()): List<SeedEvent> =
        calendarEvents() + demoEvents(nowMillis)

    private fun calendarEvents(): List<SeedEvent> = calendarRows.mapIndexed { index, row ->
        val id = "seed_" + (index + 1).toString().padStart(3, '0')
        val capacity = capacityFor(row)
        val defaultApproved = capacity * (15L + ((index * 29L) % 60L)) / 100L
        val approved = (approvedOverrides[id] ?: defaultApproved).coerceIn(0L, capacity)
        SeedEvent(
            id = id,
            clubId = row.clubId,
            title = row.title,
            descriptionTr = calendarDescriptionTr(row),
            descriptionEn = calendarDescriptionEn(row),
            date = row.date,
            startTime = row.start,
            endTime = row.end,
            location = row.location,
            capacity = capacity,
            approvedCount = approved,
            organizers = row.organizers
        )
    }

    private fun capacityFor(row: Row): Long {
        val location = row.location
        val title = row.title
        return when {
            location.contains("Fuaye") -> 400L
            location.contains("Konferans Salonu") -> 300L
            location.contains("Çevrim içi") -> 200L
            location.contains("Avlusu") -> 250L
            title.contains("Turnuva") -> 120L
            location.contains("Salonu") || location.contains("Salon") -> 150L
            location.contains("Kulüp Odası") -> 25L
            location.contains("Sosyal Tesisler") -> 25L
            title.contains("Gezisi") || title.contains("Ziyareti") -> 30L
            location.contains("Kırmızı Kafe") || location.contains("Cam Kubbe") -> 60L
            location.startsWith("Hukuk") || location.startsWith("GSF") || location.startsWith("Mühendislik") -> 70L
            else -> 50L
        }
    }

    private fun timeRangeTr(row: Row): String =
        if (row.end.isBlank() || row.end == row.start) "${row.start} itibarıyla" else "${row.start}–${row.end} saatleri arasında"

    private fun timeRangeEn(row: Row): String =
        if (row.end.isBlank() || row.end == row.start) "from ${row.start}" else "between ${row.start} and ${row.end}"

    private fun calendarDescriptionTr(row: Row): String =
        "${row.organizers} düzenliyor. Etkinlik ${timeRangeTr(row)} ${row.location} konumunda gerçekleşecek. " +
            "Kontenjan sınırlı; katılmak istiyorsan isteğini erkenden gönder. (Yeditepe kulüp etkinlik takviminden aktarılmıştır.)"

    private fun calendarDescriptionEn(row: Row): String {
        val clubName = SeedClubs.byId(row.clubId)?.nameEn ?: row.organizers
        val partners = if (row.organizers.contains("&")) " together with partner clubs" else ""
        return "Organized by $clubName$partners. Takes place at ${row.location} ${timeRangeEn(row)}. " +
            "Places are limited, so send your request early. (Imported from the Yeditepe club events calendar.)"
    }

    private fun demoEvents(nowMillis: Long): List<SeedEvent> {
        fun day(offset: Long) = DateUtils.isoDatePlusDays(offset, nowMillis)
        return listOf(
            SeedEvent(
                "demo_01", "photography_club", "Gün Batımında Sokak Fotoğrafı Yürüyüşü",
                "Kampüs çevresinde kadraj ve ışık üzerine yürüyüş. Telefonla ya da kamerayla katılabilirsin.",
                "A walk around campus focusing on framing and light. Join with your phone or a camera.",
                day(1), "17:30", "19:30", "Kampüs ana kapı", 30L, 12L, "Fotoğrafçılık"
            ),
            SeedEvent(
                "demo_02", "photography_club", "Portre Işığı Atölyesi",
                "Doğal ve yapay ışıkla portre çekim teknikleri. Kendi fotoğraf makineni getirebilirsin; stüdyo ekipmanı kulüpten.",
                "Portrait techniques with natural and artificial light. Bring your own camera; studio gear is provided by the club.",
                day(4), "18:00", "20:00", "Güzel Sanatlar Fakültesi, Fotoğraf Stüdyosu", 20L, 17L, "Fotoğrafçılık"
            ),
            SeedEvent(
                "demo_03", "photography_club", "Karanlık Oda: Analog Banyo",
                "Siyah-beyaz film banyosu ve baskı atölyesi. Malzemeler kulüp tarafından sağlanır.",
                "Black-and-white film developing and printing workshop. Materials are provided by the club.",
                day(9), "18:00", "21:00", "Fotoğraf Stüdyosu", 12L, 3L, "Fotoğrafçılık"
            ),
            SeedEvent(
                "demo_04", "photography_club", "Kampüs Gün Batımı Fotoğrafı",
                "Kampüsün en güzel gün batımı noktalarında çekim buluşması. (Tarihi geçmiş örnek etkinlik)",
                "A photo meetup at the best sunset spots on campus. (Sample expired event)",
                day(-3), "17:30", "19:00", "Kampüs ana kapı", 30L, 21L, "Fotoğrafçılık"
            ),
            SeedEvent(
                "demo_05", "cinema_club", "Kısa Film Gösterimi ve Yönetmen Sohbeti",
                "Öğrenci yönetmenlerden kampüste kısa film gösterimi ve ardından yönetmenlerle sohbet.",
                "Short films by student directors screened on campus, followed by a talk with the directors.",
                day(2), "19:00", "21:30", "Amfi 2", 120L, 40L, "Sinema"
            ),
            SeedEvent(
                "demo_06", "cinema_club", "Sessiz Film Gecesi",
                "Canlı piyano eşliğinde sessiz sinema klasikleri. (Tarihi geçmiş örnek etkinlik)",
                "Silent film classics with live piano accompaniment. (Sample expired event)",
                day(-1), "19:00", "21:00", "Sinema Salonu", 80L, 52L, "Sinema"
            ),
            SeedEvent(
                "demo_07", "cinema_club", "Kült Filmler Maratonu",
                "Seçkin kült filmlerden oluşan gece boyu süren maraton. Mısır bizden!",
                "An all-night marathon of hand-picked cult films. Popcorn is on us!",
                day(6), "18:30", "23:30", "Sinema Salonu", 80L, 66L, "Sinema"
            ),
            SeedEvent(
                "demo_08", "informatics_club", "Kotlin ile Android'e Giriş Atölyesi",
                "Jetpack Compose ile ilk Android uygulamanı birlikte geliştiriyoruz. Dizüstü bilgisayarını getir.",
                "We build your first Android app together with Jetpack Compose. Bring your laptop.",
                day(3), "14:00", "17:00", "Mühendislik B0404", 40L, 22L, "Bilişim"
            ),
            SeedEvent(
                "demo_09", "ai_data_science_club", "Yapay Zekâ Sohbetleri: Üretken Modeller",
                "Üretken yapay zekâ modellerinin nasıl çalıştığını ve kampüs projelerinde nasıl kullanılabileceğini konuşuyoruz.",
                "We talk about how generative AI models work and how they can be used in campus projects.",
                day(5), "16:00", "18:00", "Mavi Salon", 90L, 30L, "Yapay Zeka ve Veri Bilimi"
            ),
            SeedEvent(
                "demo_10", "business_club", "Sektör Sohbeti: Pazarlama Yöneticisiyle",
                "Sektörden bir pazarlama yöneticisiyle kariyer ve vaka sohbeti. Sorularını hazırla.",
                "A career and case conversation with a marketing manager from the industry. Prepare your questions.",
                day(8), "17:00", "18:30", "İşletme Fakültesi, Amfi 1", 100L, 45L, "İşletme"
            ),
            SeedEvent(
                "demo_11", "entrepreneurship_club", "Pitch Gecesi: 5 Dakikada Fikrini Anlat",
                "Fikrini 5 dakikada anlat, mentorlardan geri bildirim al. İzleyici olarak da katılabilirsin.",
                "Pitch your idea in 5 minutes and get feedback from mentors. You can also join as an audience member.",
                day(5), "18:00", "20:30", "Girişim Merkezi", 60L, 49L, "Girişimcilik"
            ),
            SeedEvent(
                "demo_12", "architecture_design_club", "Portfolyo Kliniği: Mezunlarla Birebir",
                "Mezun mimarlarla birebir portfolyo değerlendirmesi. Portfolyonu PDF veya basılı olarak getir.",
                "One-on-one portfolio reviews with alumni architects. Bring your portfolio as a PDF or in print.",
                day(4), "15:00", "18:00", "GSF Konferans Salonu", 50L, 18L, "Mimarlık ve Tasarım"
            ),
            SeedEvent(
                "demo_13", "psychology_club", "Sınav Kaygısıyla Başa Çıkma Atölyesi",
                "Final dönemi öncesi sınav kaygısını yönetmek için uygulamalı teknikler.",
                "Practical techniques to manage exam anxiety before finals.",
                day(3), "13:00", "15:00", "Hukuk Z10-A", 60L, 25L, "Psikoloji"
            ),
            SeedEvent(
                "demo_14", "music_club", "Akustik Kampüs Akşamı",
                "Öğrenci müzisyenlerden akustik performanslar. Sahneye çıkmak isteyenler kulüple iletişime geçebilir.",
                "Acoustic performances by student musicians. Anyone who wants to perform can contact the club.",
                day(6), "19:30", "22:00", "Cam Kubbe", 150L, 70L, "Müzik"
            ),
            SeedEvent(
                "demo_15", "theatre_club", "Doğaçlama Tiyatro Atölyesi",
                "Tiyatro deneyimi gerekmeyen, oyunlarla doğaçlama becerilerini geliştiren atölye.",
                "A workshop that builds improvisation skills through games; no theatre experience needed.",
                day(2), "18:00", "20:00", "GSF Konferans Salonu", 35L, 29L, "Tiyatro"
            )
        )
    }
}
