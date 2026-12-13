package com.acm431.yeditepekulup.data.seed

import com.acm431.yeditepekulup.i18n.AppLanguage

/** Bölüm: Firestore'a [tr] (standart Türkçe ad) kaydedilir, EN modunda [en] gösterilir. */
data class Department(val tr: String, val en: String)

/** Yeditepe Üniversitesi'nin 71 bölümü (kayıt formundaki sırayla). */
object YeditepeDepartments {
    val all: List<Department> = listOf(
        Department("Antropoloji", "Anthropology"),
        Department("Beslenme ve Diyetetik", "Nutrition and Dietetics"),
        Department("Bilgi Güvenliği Teknolojisi", "Information Security Technology"),
        Department("Bilgisayar Mühendisliği", "Computer Engineering"),
        Department("Bilişim Sistemleri ve Teknolojileri", "Information Systems and Technologies"),
        Department("Biyomedikal Mühendisliği", "Biomedical Engineering"),
        Department("Çeviribilimi", "Translation Studies"),
        Department("Dijital Oyun Tasarımı", "Digital Game Design"),
        Department("Diş Hekimliği", "Dentistry"),
        Department("Eczacılık", "Pharmacy"),
        Department("Ekonomi", "Economics"),
        Department("Elektrik-Elektronik Mühendisliği", "Electrical and Electronics Engineering"),
        Department("Elektronik Teknolojisi", "Electronics Technology"),
        Department("Elektronik Ticaret ve Yönetimi", "E-Commerce and Management"),
        Department("Endüstri Mühendisliği", "Industrial Engineering"),
        Department("Endüstriyel Tasarım", "Industrial Design"),
        Department("Felsefe", "Philosophy"),
        Department("Fizik", "Physics"),
        Department("Fizyoterapi ve Rehabilitasyon", "Physiotherapy and Rehabilitation"),
        Department("Gastronomi ve Mutfak Sanatları", "Gastronomy and Culinary Arts"),
        Department("Gayrimenkul Geliştirme ve Yönetimi", "Real Estate Development and Management"),
        Department("Gazetecilik", "Journalism"),
        Department("Genetik ve Biyomühendislik", "Genetics and Bioengineering"),
        Department("Gıda Mühendisliği", "Food Engineering"),
        Department("Görsel İletişim Tasarımı", "Visual Communication Design"),
        Department("Grafik Tasarımı", "Graphic Design"),
        Department("Gümrük İşletme", "Customs Management"),
        Department("Halkla İlişkiler ve Tanıtım", "Public Relations and Publicity"),
        Department("Hemşirelik", "Nursing"),
        Department("Hukuk", "Law"),
        Department("İç Mimarlık", "Interior Architecture"),
        Department("İlköğretim Matematik Öğretmenliği", "Elementary Mathematics Education"),
        Department("İngiliz Dili ve Edebiyatı", "English Language and Literature"),
        Department("İngilizce Öğretmenliği", "English Language Teaching"),
        Department("İnsan Kaynakları Yönetimi", "Human Resources Management"),
        Department("İnşaat Mühendisliği", "Civil Engineering"),
        Department("İnternet ve Ağ Teknolojileri", "Internet and Network Technologies"),
        Department("İşletme", "Business Administration"),
        Department("Kamu Yönetimi", "Public Administration"),
        Department("Kentsel Tasarım ve Peyzaj Mimarlığı", "Urban Design and Landscape Architecture"),
        Department("Kimya Mühendisliği", "Chemical Engineering"),
        Department("Lojistik Yönetimi", "Logistics Management"),
        Department("Makine Mühendisliği", "Mechanical Engineering"),
        Department("Malzeme Bilimi ve Nanoteknoloji Mühendisliği", "Materials Science and Nanotechnology Engineering"),
        Department("Matematik", "Mathematics"),
        Department("Mekatronik", "Mechatronics"),
        Department("Mimarlık", "Architecture"),
        Department("Okul Öncesi Öğretmenliği", "Preschool Teacher Education"),
        Department("Otomotiv Teknolojisi", "Automotive Technology"),
        Department("Özel Eğitim Öğretmenliği", "Special Education Teacher Education"),
        Department("Plastik Sanatlar ve Resim", "Plastic Arts and Painting"),
        Department("Psikoloji", "Psychology"),
        Department("Radyo, Televizyon ve Sinema", "Radio, Television and Cinema"),
        Department("Rehberlik ve Psikolojik Danışmanlık", "Guidance and Psychological Counseling"),
        Department("Reklam Tasarımı ve İletişimi", "Advertising Design and Communication"),
        Department("Rus Dili ve Edebiyatı", "Russian Language and Literature"),
        Department("Sanat ve Kültür Yönetimi", "Arts and Culture Management"),
        Department("Siyaset Bilimi ve Uluslararası İlişkiler", "Political Science and International Relations"),
        Department("Sosyoloji", "Sociology"),
        Department("Tarım Ticareti ve İşletmeciliği", "Agricultural Trade and Management"),
        Department("Tarih", "History"),
        Department("Tekstil ve Moda Tasarımı", "Textile and Fashion Design"),
        Department("Tıp", "Medicine"),
        Department("Tiyatro", "Theatre"),
        Department("Turizm İşletmeciliği", "Tourism Management"),
        Department("Türk Dili ve Edebiyatı", "Turkish Language and Literature"),
        Department("Uluslararası Finans", "International Finance"),
        Department("Uluslararası İşletme Yönetimi", "International Business Management"),
        Department("Uluslararası Ticaret ve İşletmecilik", "International Trade and Business"),
        Department("Yazılım Geliştirme", "Software Development"),
        Department("Yönetim Bilişim Sistemleri", "Management Information Systems")
    )

    fun displayName(trName: String, language: AppLanguage): String {
        if (language == AppLanguage.TR) return trName
        return all.firstOrNull { it.tr == trName }?.en ?: trName
    }

    fun isKnown(trName: String): Boolean = all.any { it.tr == trName }
}
