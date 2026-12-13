# YUNI — Yeditepe Kulüp Etkinlikleri (Android)

Yeditepe Üniversitesi öğrencilerinin 57 öğrenci kulübünü keşfetmesini, kulüplere katılma isteği göndermesini, etkinliklere başvurmasını ve kulüp başkanlarının bu istekleri yönetmesini sağlayan **Kotlin + Jetpack Compose (Material 3) + Firebase Authentication + Cloud Firestore** uygulaması. Mimari: **MVVM** (ViewModel + StateFlow + Repository), el yapımı bağımlılık konteyneri (`di/AppContainer.kt`).

| Özellik | Değer |
|---|---|
| Paket / Application ID | `com.acm431.yeditepekulup` |
| AGP / Gradle | 8.13.0 / 8.13 (wrapper dahil) |
| Kotlin / Compose BOM | 2.2.20 (Compose Compiler plugin) / 2025.10.00 (Material3 1.4.0) |
| Firebase BOM | 34.4.0 (`firebase-auth`, `firebase-firestore`) — Google Services plugin 4.4.2 |
| Diğer | Navigation Compose 2.9.5, Lifecycle 2.9.4, Coil 2.7.0, coroutines-play-services 1.10.2, material-icons-extended 1.7.8 |
| SDK | `minSdk 26`, `compileSdk 36`, `targetSdk 36`, `jvmTarget 17` (JDK 17 veya 21 ile derlenir) |
| Dil | Türkçe / İngilizce (anında geçiş, `SharedPreferences`'ta saklanır) |
| Tema | Light + Dark — uygulama içi **Karanlık Mod** anahtarı (Profil) ve ay/güneş düğmesi (Splash, Ana sayfa, Panel); tercih `SharedPreferences`'ta kalıcı, "Sistem temasını kullan" seçeneğiyle telefon temasına dönülebilir; dark modda tasarım ekibinin 9 rengi |

> **Önemli:** `app/google-services.json` bu pakette **yoktur**. Kendi Firebase projenizden indirip `app/` klasörüne koymadan proje derlenmez (Google Services eklentisi bu dosyayı ister).

---

## 1. Hızlı başlangıç

```bash
# 1) Zip'i açın ve Android Studio'da "Open" ile YeditepeKulup klasörünü açın
#    (AGP 8.13 için Android Studio Narwhal 3 Feature Drop 2025.1.3 veya daha yenisi; Gradle JDK = 17 veya 21)

# 2) Firebase'den indirdiğiniz dosyayı kopyalayın
cp ~/Downloads/google-services.json YeditepeKulup/app/google-services.json

# 3) Terminalden derleme / kurulum (macOS / Linux)
cd YeditepeKulup
chmod +x gradlew
./gradlew assembleDebug          # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # bağlı cihaza / emülatöre kurar

# Windows
gradlew.bat assembleDebug

# 4) (İsteğe bağlı) Derleme öncesi statik doğrulama
pip install tree-sitter tree-sitter-kotlin
python3 tools/verify_project.py
```

## 2. Firebase kurulumu (adım adım)

1. **Proje oluşturun:** [Firebase Console](https://console.firebase.google.com) → *Add project*.
2. **Android uygulaması ekleyin:** paket adı `com.acm431.yeditepekulup` → `google-services.json` dosyasını indirip `app/` altına koyun. (E-posta/şifre girişi için SHA-1 gerekmez.)
3. **Authentication → Sign-in method → Email/Password**'ü *Enable* yapın (Email link seçeneği gerekmez).
4. **Authentication → Templates:**
   - *Email address verification* ve *Password reset* şablonlarında gönderen adını (ör. "YUNI") ayarlayın.
   - Uygulama, seçili dili `FirebaseAuth.setLanguageCode("tr"/"en")` ile Firebase'e bildirir; e-postalar TR/EN gönderilir.
   - Doğrulama e-postaları gereksiz/spam klasörüne düşebilir; sunumdan önce kontrol edin.
5. **Authentication → Settings → User actions:** *Email enumeration protection* varsayılan açık kalabilir; demo hesap otomatik oluşturma bu durumu dikkate alır.
6. **Firestore Database → Create database:** *Production mode*, bölge olarak ör. `eur3 (europe-west)` seçin.
7. **Güvenlik kurallarını yayınlayın** (aşağıdaki bölüm).
8. **İndeks gerekmez:** Tüm sorgular yalnızca `whereEqualTo` kullanır, sıralama Kotlin tarafında yapılır (composite index hatası oluşmaz).

### `firestore.rules` yayınlama

**Konsoldan:** Firestore Database → **Rules** sekmesi → proje kökündeki `firestore.rules` içeriğini tamamen yapıştırın → **Publish**.

**CLI ile:**

```bash
npm install -g firebase-tools
firebase login
cd YeditepeKulup
firebase use --add            # Firebase proje kimliğinizi seçin
firebase deploy --only firestore:rules
```

Kuralların özeti:

- Her okuma/yazma `@std.yeditepe.edu.tr` uzantısı **ve** `email_verified == true` ister (demo hesaplar muaf: `isVerifiedStudent()`).
  İki bilinçli istisna: kayıt anında kullanıcı henüz doğrulanmadığı için kendi `users/{uid}` belgesini oluşturma ve `student_numbers/{no}` benzersizlik kontrolü yalnızca okul e-postası ister.
- `users`: Kullanıcı yalnızca kendi belgesini oluşturur/okur; `fullName`, 11 haneli `studentNumber`, `department`, `email == token.email` zorunlu; öğrenci numarası `student_numbers` indeksinde aynı yazmada kaydedilmeli (mükerrer hesap kural düzeyinde engellenir). Rol `student` (managedClubId = null) veya `club_president` (57 kulüpten biri) olabilir; rol değiştirilemez. Tek istisna: listeden kalkan eski (v1) bir kulübü yöneten başkan, `managedClubId` alanını yalnızca `legacyClubMap()` içindeki güncel karşılığına bir kez taşıyabilir.
- `clubs`: Doğrulanmış kullanıcılar okur; yalnızca `clubIds()` listesindeki 57 kimlik için tohumlama (create, `seedVersion == 2`); `memberCount` yalnızca kulüp başkanı veya ayrılan üye (−1, üyelik belgesi aynı yazmada silinirken) tarafından değiştirilebilir. Tohumlayıcı v2 geçişi: eski sürümdeki kulübün yalnızca ad/kategori/açıklama alanları bir kez güncellenebilir (`memberCount` değişemez); listede olmayan `seeded == true` eski kulüp belgeleri silinebilir.
- `events`: Doğrulanmış kullanıcılar okur; yalnızca ilgili kulübün başkanı oluşturur/siler. Güncelleme üç ayrı daldır: (1) **onay/ret sayacı** — başkan yalnızca `approvedCount` alanını 0..`capacity` aralığında değiştirir; (2) **düzenleme** — yalnızca başlık/açıklama/tarih/saat/konum/kontenjan, kontenjan onaylı sayının altına inemez, başlangıç değişiyorsa gelecekte olmalı; (3) **tohum geçişi** — eski tohum etkinliğinin `clubId`/`clubName` alanı bir kez yeni 57 kulüpten birine taşınır. Tohum etkinlikler yalnızca `seed_###` / `demo_##` kimlikleriyle eklenebilir.
- `participation_requests/{eventId}_{uid}`: Öğrenci kendi `pending` başvurusunu oluşturur (etkinlik geçmemiş, kontenjan dolmamış, öğrenci bilgileri `users` ile eşleşmeli) ve `pending` iken siler (geri çekme); başkan yalnızca `status` + `updatedAt` alanlarını günceller (uygulama bunu, isteğin ve etkinliğin güncel hâlini okuyan bir Transaction ile yapar).
- `club_memberships/{clubId}_{uid}`: Öğrenci kendi `pending` isteğini oluşturur (`studentName`/`studentDepartment`/`studentEmail` `users/{uid}` ile eşleşmeli); sahibi veya başkan okur; yalnızca ilgili başkan `status` + `updatedAt` günceller (üye sayısıyla birlikte tek Transaction'da); sahibi (geri çekme/ayrılma) veya başkan siler. Sahibi, listeden kalkan eski kulübe ait kendi üyelik belgesini aynı durumla güncel kulübe taşıyabilir.
- `event_comments`: `authorUid == auth.uid`, `authorName == users/{uid}.fullName` (kimlik taklidi engeli), metin 1–500 karakter, `createdAt == request.time`; **yalnızca yazar silebilir**.
- `suggestions`: Oluştururken `authorUid == auth.uid`, `supporterUids == []`; güncellemede yalnızca `supporterUids` değişir ve yalnızca kendi uid'inizi ekleyip çıkarabilirsiniz (set farkı).

## 3. Demo hesaplar ve ilk açılış

| Rol | E-posta | Şifre | Not |
|---|---|---|---|
| Öğrenci | `ogrenci@std.yeditepe.edu.tr` | `123456` | Hiçbir kulübe üye değil olarak başlar |
| Kulüp başkanı | `baskan@std.yeditepe.edu.tr` | `123456` | **Fotoğrafçılık Kulübü** (`photography_club`) başkanı |

- Giriş ekranındaki **"Demo Test Hesapları"** kutusuna dokunarak alanları tek tıkla doldurabilirsiniz.
- Demo hesaplar Firebase Auth'ta yoksa **ilk girişte otomatik oluşturulur**; `users/{uid}` belgeleri de eksikse yazılır. Gerçek posta kutuları olmadığından e-posta doğrulamasından muaftırlar.
- Herhangi bir kullanıcı giriş yaptığında `DatabaseSeeder` (**`SEED_VERSION = 2`**) çalışır:
  - **Boş veritabanı:** 57 kulüp + "Kulüp Etkinlikleri" takvimindeki **136 etkinlik** (30 Kasım – 20 Aralık 2026) + ilk çalıştırma anına göre hesaplanan **15 demo etkinlik** (13 yaklaşan + 2 günü/saati geçmiş) tek toplu yazmayla eklenir.
  - **Eski (v1, 46 kulüplük) veritabanı:** aynı kimlikle devam eden kulüplerin `memberCount` değeri **korunarak** `name`, `nameTr`, `shortName`, `category`, `descriptionTr`, `descriptionEn` alanları güncellenir; listede olmayan `seeded == true` eski kulüpler silinir; tohum etkinliklerin `clubId`/`clubName` alanları yeni kimliklere taşınır (`approvedCount` korunur). Başkanın sildiği tohum etkinlikleri geri getirilmez.
  - **Kullanıcının kendi eski verisi:** her girişte eski kulübü yöneten başkanın `managedClubId` alanı, öğrencinin eski kulüplere ait üyelik ve başvuruları `LegacyClubIds` tablosuyla güncel kimliklere taşınır (bkz. bölüm 4).
  - Başarılı çalışmadan sonra sürüm cihazda saklanır; aynı cihazda tekrar okuma yapılmaz.
- Demo etkinlik tarihleri ilk tohumlama anına göre sabitlenir. Sunumdan hemen önce tazelemek isterseniz Firestore'da `demo_` ile başlayan etkinlik belgelerini silin ve uygulamada çıkış yapıp tekrar girin (uygulama verisini temizlemek de tohumlayıcıyı yeniden tetikler).

## 4. Kulüpler (57 kulüp) ve kulüp başkanı kaydı

Kulüp başkanı kaydı için **yetki kodu gerekmez**: Kayıt ekranında "Kulüp başkanı mısın?" anahtarını açıp listeden kulübü seçmek yeterlidir; hesap `role = "club_president"`, `managedClubId = <seçilen kulüp ID>` ile oluşturulur. Kulüp adları Türkçe arayüzde yalnızca Türkçe, İngilizce arayüzde yalnızca İngilizce gösterilir (parantezli karışık adlar yoktur). Tüm kulüp listeleri ve seçim listeleri seçili dilin alfabesine göre sıralanır (Türkçede Ç, İ, Ö, Ş, Ü doğru yerde; `java.text.Collator`).

Kimlikler `data/seed/SeedClubs.kt` ve `firestore.rules` → `clubIds()` içinde birebir aynıdır.

| # | Türkçe ad (TR arayüz) | İngilizce ad (EN arayüz) | Kulüp ID | Kategori |
|---|---|---|---|---|
| 1 | Bilişim Kulübü | Informatics Club | `informatics_club` | Teknoloji & Mühendislik |
| 2 | IEEE Yeditepe Öğrenci Kolu | IEEE Yeditepe Student Branch | `ieee_student_branch` | Teknoloji & Mühendislik |
| 3 | Mühendislik Kulübü | Engineering Club | `engineering_club` | Teknoloji & Mühendislik |
| 4 | Yapay Zeka ve Veri Bilimi Kulübü | Artificial Intelligence and Data Science Club | `ai_data_science_club` | Teknoloji & Mühendislik |
| 5 | Oyun Geliştirme ve E-Spor Kulübü | Game Development and Esports Club | `game_dev_esports_club` | Teknoloji & Mühendislik |
| 6 | Genetik ve Biyomühendislik Kulübü | Genetics and Bioengineering Club | `genetics_bioengineering_club` | Sağlık & Bilim |
| 7 | Havacılık ve Uzay Kulübü | Aviation and Space Club | `aviation_space_club` | Teknoloji & Mühendislik |
| 8 | Bilim Kurgu ve Fantastik Kurgu Kulübü | Science Fiction and Fantasy Club | `scifi_fantasy_club` | Sanat & Kültür |
| 9 | İşletme Kulübü | Business Club | `business_club` | İşletme & Ekonomi |
| 10 | Ekonomi Kulübü | Economics Club | `economics_club` | İşletme & Ekonomi |
| 11 | Girişimcilik Kulübü | Entrepreneurship Club | `entrepreneurship_club` | İşletme & Ekonomi |
| 12 | Finans ve Yatırım Kulübü | Finance and Investment Club | `finance_investment_club` | İşletme & Ekonomi |
| 13 | Lojistik Kulübü | Logistics Club | `logistics_club` | İşletme & Ekonomi |
| 14 | Uluslararası Ticaret ve İşletmecilik Kulübü | International Trade and Business Club | `international_trade_club` | İşletme & Ekonomi |
| 15 | Siyaset Bilimi ve Uluslararası İlişkiler Kulübü | Political Science and International Relations Club | `political_science_ir_club` | Sosyal & Gönüllülük |
| 16 | Hukuk Kulübü | Law Club | `law_club` | Sosyal & Gönüllülük |
| 17 | Model Birleşmiş Milletler Kulübü | Model United Nations Club | `model_un_club` | Sosyal & Gönüllülük |
| 18 | Münazara Kulübü | Debate Club | `debate_club` | Sosyal & Gönüllülük |
| 19 | Tiyatro Kulübü | Theatre Club | `theatre_club` | Sanat & Kültür |
| 20 | Müzik Kulübü | Music Club | `music_club` | Sanat & Kültür |
| 21 | Dans Kulübü | Dance Club | `dance_club` | Sanat & Kültür |
| 22 | Halk Dansları ve Folklor Kulübü | Folk Dance and Folklore Club | `folk_dance_folklore_club` | Sanat & Kültür |
| 23 | Fotoğrafçılık Kulübü | Photography Club | `photography_club` | Sanat & Kültür |
| 24 | Sinema Kulübü | Cinema Club | `cinema_club` | Sanat & Kültür |
| 25 | Güzel Sanatlar Kulübü | Fine Arts Club | `fine_arts_club` | Sanat & Kültür |
| 26 | Mimarlık ve Tasarım Kulübü | Architecture and Design Club | `architecture_design_club` | Sanat & Kültür |
| 27 | Moda ve Tekstil Tasarımı Kulübü | Fashion and Textile Design Club | `fashion_textile_design_club` | Sanat & Kültür |
| 28 | Edebiyat Kulübü | Literature Club | `literature_club` | Sanat & Kültür |
| 29 | İletişim Kulübü | Communication Club | `communication_club` | Sanat & Kültür |
| 30 | Halkla İlişkiler ve Tanıtım Kulübü | Public Relations and Publicity Club | `public_relations_club` | İşletme & Ekonomi |
| 31 | Gastronomi ve Mutfak Sanatları Kulübü | Gastronomy and Culinary Arts Club | `gastronomy_culinary_club` | Sanat & Kültür |
| 32 | Tıp Öğrencileri Birliği | Medical Students Association | `medical_students_association` | Sağlık & Bilim |
| 33 | Diş Hekimliği Kulübü | Dentistry Club | `dentistry_club` | Sağlık & Bilim |
| 34 | Eczacılık Kulübü | Pharmacy Club | `pharmacy_club` | Sağlık & Bilim |
| 35 | Beslenme ve Diyetetik Kulübü | Nutrition and Dietetics Club | `nutrition_dietetics_club` | Sağlık & Bilim |
| 36 | Fizyoterapi ve Rehabilitasyon Kulübü | Physiotherapy and Rehabilitation Club | `physiotherapy_club` | Sağlık & Bilim |
| 37 | Hemşirelik Kulübü | Nursing Club | `nursing_club` | Sağlık & Bilim |
| 38 | Psikoloji Kulübü | Psychology Club | `psychology_club` | Sağlık & Bilim |
| 39 | Atatürkçü Düşünce Kulübü | Atatürkist Thought Club | `ataturkist_thought_club` | Sosyal & Gönüllülük |
| 40 | Sosyal Destek ve Dayanışma Kulübü | Social Support and Solidarity Club | `social_support_club` | Sosyal & Gönüllülük |
| 41 | Hayvan Hakları ve Doğayı Koruma Kulübü | Animal Rights and Nature Conservation Club | `animal_rights_nature_club` | Sosyal & Gönüllülük |
| 42 | Çevre ve Sürdürülebilirlik Kulübü | Environment and Sustainability Club | `environment_sustainability_club` | Sosyal & Gönüllülük |
| 43 | Genç Kızılay Kulübü | Young Red Crescent Club | `young_red_crescent_club` | Sosyal & Gönüllülük |
| 44 | LÖSEV Fayda Kulübü | LÖSEV Benefit Club | `losev_club` | Sosyal & Gönüllülük |
| 45 | Toplum Gönüllüleri Kulübü | Community Volunteers Club | `community_volunteers_club` | Sosyal & Gönüllülük |
| 46 | Felsefe Kulübü | Philosophy Club | `philosophy_club` | Sosyal & Gönüllülük |
| 47 | Tarih Kulübü | History Club | `history_club` | Sosyal & Gönüllülük |
| 48 | Sosyoloji ve Antropoloji Kulübü | Sociology and Anthropology Club | `sociology_anthropology_club` | Sosyal & Gönüllülük |
| 49 | Erasmus Öğrenci Ağı | Erasmus Student Network | `erasmus_student_network` | Sosyal & Gönüllülük |
| 50 | Doğa Sporları Kulübü | Outdoor Sports Club | `outdoor_sports_club` | Spor |
| 51 | Yelken ve Denizcilik Kulübü | Sailing and Maritime Club | `sailing_maritime_club` | Spor |
| 52 | Sualtı Sporları Kulübü | Underwater Sports Club | `underwater_sports_club` | Spor |
| 53 | Kayak ve Snowboard Kulübü | Ski and Snowboard Club | `ski_snowboard_club` | Spor |
| 54 | Tenis Kulübü | Tennis Club | `tennis_club` | Spor |
| 55 | Motor Sporları ve Otomotiv Kulübü | Motorsports and Automotive Club | `motorsports_automotive_club` | Spor |
| 56 | Satranç Kulübü | Chess Club | `chess_club` | Spor |
| 57 | Kültür ve Gezi Kulübü | Culture and Travel Club | `culture_travel_club` | Sanat & Kültür |

### Eski kimliklerin karşılıkları (SEED_VERSION 1 → 2)

Aynı kimlikle devam eden 14 kulüp (ör. `business_club`, `music_club`, `photography_club`) bu tabloda yer almaz. Tablo `data/seed/LegacyClubIds.kt` ve `firestore.rules` → `legacyClubMap()` ile aynıdır; yalnızca kullanıcının kendi eski verisini taşımak için kullanılır.

| Eski ID (v1) | Yeni ID (v2) |
|---|---|
| `architecture_society` | `architecture_design_club` |
| `artractive_art_club` | `fine_arts_club` |
| `ataturks_thought_club` | `ataturkist_thought_club` |
| `automotive_club` | `motorsports_automotive_club` |
| `biotechnology_club` | `genetics_bioengineering_club` |
| `civil_engineering_society` | `engineering_club` |
| `computer_society` | `informatics_club` |
| `culture_and_events_club` | `culture_travel_club` |
| `e_commerce_club` | `business_club` |
| `e_sport_club` | `game_dev_esports_club` |
| `economics_and_finance_club` | `economics_club` |
| `education_research_club` | `community_volunteers_club` |
| `environment_and_ecology_club` | `environment_sustainability_club` |
| `folklore_club` | `folk_dance_folklore_club` |
| `game_development_and_animation_club` | `game_dev_esports_club` |
| `leadership_and_entrepreneurship_club` | `entrepreneurship_club` |
| `medicine_club` | `medical_students_association` |
| `natural_disaster_search_and_rescue_club` | `young_red_crescent_club` |
| `ombudsman_club` | `law_club` |
| `science_club` | `engineering_club` |
| `science_fiction_club` | `scifi_fantasy_club` |
| `social_sciences_club` | `sociology_anthropology_club` |
| `society_of_mechanical_engineering` | `engineering_club` |
| `sports_club` | `outdoor_sports_club` |
| `systems_engineering_society` | `ieee_student_branch` |
| `wish_volunteers_club` | `community_volunteers_club` |
| `women_in_business_club` | `business_club` |
| `y_mun` | `model_un_club` |
| `yuses` | `engineering_club` |
| `yutech_technology_club` | `informatics_club` |
| `yeditepe_international_students_society` | `erasmus_student_network` |
| `yunity_club` | `social_support_club` |

## 5. Uygulama akışı

**Açılış (Splash):** Mor zemin (dark: `#3F3680`), sağ üstte ay/güneş tema düğmesi ve `TR | EN`, en az 1.5 sn fade-in + scale animasyonu.
`FirebaseAuth.currentUser != null` ve `remember_me == true` ise butonlar gösterilmeden profil yüklenir; e-posta doğrulanmışsa (veya demo) rolüne göre `StudentMainScreen` / `PresidentMainScreen`, doğrulanmamışsa **E-postanı Doğrula** açılır. `remember_me == false` ise soğuk başlatmada `signOut()` çağrılır ve Giriş/Kaydol butonları gösterilir.

**Rol seçimi → Giriş:** Seçilen rol Firestore'daki gerçek rolle karşılaştırılır; uyuşmazlıkta oturum kapatılır ve TR/EN hata gösterilir. Şifre alanının altında **Beni hatırla** (varsayılan açık) ve **Şifremi unuttum**.

**Kayıt:** Ad Soyad (≥2 kelime), 11 haneli öğrenci no (mükerrer kontrolü), 71 bölümlük aramalı/kaydırılabilir seçim listesi (EN modda İngilizce adlar, Firestore'a Türkçe ad yazılır), `@std.yeditepe.edu.tr` e-posta, ≥6 karakter şifre, opsiyonel kulüp başkanlığı (57 kulüpten seçim; kod gerekmez). Doğrulama e-postası **kayıt anında tek seferde** gönderilir (`user.reload()` + `sendEmailVerification()`; geçici ağ hatasında 1,5 sn sonra 1 kez otomatik yeniden deneme). Gönderim kalıcı olarak başarısız olursa hata sessizce yutulmaz, kullanıcıya dialog ve doğrulama ekranındaki kartla gösterilir; başarılıysa doğrulama ekranı bağlantının hangi adrese gönderildiğini açıkça yazar. Yeni hesaplar 0 kulüp üyeliğiyle başlar.

**Öğrenci (4 sekme):** Ana sayfa · Yaklaşanlar · Kulüpler · Öner. Profil sağ üstteki baş harfli avatardan açılır. Profildeki kutular tıklanabilir: **Kulüp** → Kulüplerim (Üyeliklerim), **Başvuru** → Başvurularım, **Takip** → Kulüplerim (Takip). Menü: Kulüplerim, **Bekleyen Kulüp İsteklerim** (doğrudan Bekleyenler sekmesi), Başvurularım, **Şifre Değiştir**; ardından **Karanlık Mod** kartı, dil kartı ve onaylı çıkış.

**Şifre Değiştir (iki rol):** Mevcut Şifre, Yeni Şifre (≥6), Yeni Şifre (Tekrar). `EmailAuthProvider.getCredential(email, mevcutŞifre)` → `user.reauthenticate()` → `user.updatePassword()`. Yanlış mevcut şifre alanın altında "Mevcut şifren hatalı." olarak gösterilir; başarıda "Şifren başarıyla güncellendi". Demo hesapların şifresi sunum akışını korumak için değiştirilemez. Şifreler hiçbir yere kaydedilmez.

**Kulüp başkanı (5 sekme):** Panel · İstekler · Öneriler · Etkinlik (oluştur/düzenle/sil) · **Profil**. Üst bantta avatarın yanında görünür bir **Profil** etiketi vardır. Profil kendi sekmesi olduğu için "İstekler" sekmesi her zaman `RequestsScreen`'i, "Profil" sekmesi her zaman `PresidentProfileRoute`'u açar. Profil kutuları: **Bekleyen** → İstekler (Bekleyen filtresi), **Üye** → İstekler (Kulüp Üyelikleri), **Etkinlik** → Etkinlikler.

**Gerçek zamanlı istekler:** Tüm Firestore dinleyicileri `retryWhileSignedIn()` (`retryWhen`) ile sarılıdır; izin/jeton gecikmesi veya ağ kesintisinde dinleyici kapanmaz, jeton yenilenip 1 → 2 → 4 … en fazla 15 sn beklemeyle yeniden bağlanır. Öğrencinin başvurusu, başkanın Panel ve İstekler ekranlarına sayfa yenilemeden düşer. **Onayla/Reddet** iyimser günceller: istek anında "Bekleyen" listesinden düşer; işlem, belgenin güncel hâlini okuyan bir Transaction ile yapılır; öğrencinin geri çektiği bir istek hata vermeden listeden kaldırılır.

**"Tarihi Geçmiş" kuralı:** `DateUtils.isEventExpired` etkinlik günü + başlangıç saatini (Europe/Istanbul) birleştirir; `eventDateTimeMillis <= System.currentTimeMillis()` olduğunda — ekranlar her 30 sn'de yenilenen "şimdi" değerini kullandığından — hiçbir işlem gerekmeden Yaklaşanlar, Etkinlik detayı, Kulüp detayı, Başvurularım ve Başkan etkinlik listesinde **Tarihi Geçmiş / Expired** rozeti görünür, "Katılıyorum" butonu **Etkinlik Tarihi Geçti / Event Has Passed** olarak pasifleşir ve bekleyen başvuru geri çekilemez.

## 6. İki cihazlı sunum senaryosu (~8 dk)

Hazırlık: Cihaz **A** (öğrenci) ve cihaz **B** (başkan) aynı Firebase projesine bağlı; B'de bir kez başkan olarak giriş yapılıp tohumlama tamamlanmış olsun.

1. **A — Splash ve dil:** Uygulamayı aç, animasyonu göster; `EN`'e geçip metinlerin anında değiştiğini, tekrar `TR`'ye döndüğünü göster.
2. **A — Kayıt doğrulamaları (isteğe bağlı):** Kaydol → tek kelime ad, 10 haneli numara, `@gmail.com` e-posta ile hataları göster; bölüm listesinde "bilg" yazarak filtrelemeyi göster.
3. **A — Öğrenci girişi:** Giriş yap → Öğrenci → Demo kutusundan `ogrenci@…` → Giriş. Ana sayfada "Bu hafta kampüste N etkinlik var." ve boş "Kulüplerim".
4. **A — Kulübe katılma:** Kulüpler → "Sanat & Kültür" → *Fotoğrafçılık Kulübü* → **Kulübe katıl** → "Katılma isteği gönderildi" dialoğu; kartta sarı **Onay bekliyor**.
5. **B — Başkan onayı:** `baskan@…` ile **Kulüp yöneticisi** olarak giriş → Panel'de bekleyen istek → **Onayla**. Üye sayacı gerçek zamanlı artar.
6. **A — Kabul bildirimi:** A ekranında **"Kulübe kabul edildin"** dialoğu açılır; Ana sayfa > Kulüplerim'de kulüp görünür.
7. **A — Etkinlik başvurusu:** Yaklaşanlar → "Gün Batımında Sokak Fotoğrafı Yürüyüşü" (YARIN) → **Katılıyorum** → "Onay Bekliyor"; **İsteği geri çek** ile geri çekip tekrar başvur. **Hatırlat**'ı aç.
8. **B — Etkinlik isteği onayı:** İstekler → Etkinlik İstekleri → **Onayla** → kontenjan çubuğu A'da `approvedCount/capacity` olarak artar; A'da **Katılımınız Onaylandı**.
9. **Tarihi Geçmiş:** A'da Yaklaşanlar → **Tarihi Geçmiş** çipi → "Sessiz Film Gecesi" / "Kampüs Gün Batımı Fotoğrafı" → rozet ve pasif **Etkinlik Tarihi Geçti** butonu.
10. **Yorum:** A'da etkinliğe yorum yaz → **Sil** yalnızca kendi yorumunda görünür.
11. **Öneri:** A'da Öner → Konu: Fotoğrafçılık Kulübü → "Gece fotoğrafçılığı atölyesi" → gönder; B'de Panel > Önerilen etkinlikler ve Öneriler sekmesinde "N kişi istiyor".
12. **B — Etkinlik oluştur:** Etkinlik → **+ Yeni etkinlik ekle** → tarih/saat seçici (geçmiş gün seçilemez), kontenjan → kaydet; A'da anında listede.
13. **Kalıcı oturum:** A'da uygulamayı tamamen kapatıp aç → doğrudan Ana sayfa. Profil → **Çıkış yap** (onay dialoğu) → Splash.
14. **Dark mode:** Ana sayfa / Panel üst bandındaki ay düğmesine veya Profil → **Karanlık Mod** anahtarına dokun → tüm ekranlar ve sistem çubukları anında 9 renklik koyu palete geçer; uygulamayı kapatıp açınca tercih korunur.
15. **Şifre değiştir:** Profil → **Şifre Değiştir** → yanlış mevcut şifreyle hatayı, doğru şifreyle "Şifren başarıyla güncellendi" bilgisini göster (demo hesaplarda değiştirilemez uyarısı çıkar; gerçek bir test hesabı kullanın).

## 7. Klasör ağacı

```
YeditepeKulup/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── acm431/
│   │       │           └── yeditepekulup/
│   │       │               ├── data/
│   │       │               │   ├── firestore/
│   │       │               │   │   ├── FirestoreCollections.kt
│   │       │               │   │   ├── FirestoreFlows.kt
│   │       │               │   │   └── Mappers.kt
│   │       │               │   ├── model/
│   │       │               │   │   ├── Club.kt
│   │       │               │   │   ├── ClubEvent.kt
│   │       │               │   │   ├── ClubMembership.kt
│   │       │               │   │   ├── Enums.kt
│   │       │               │   │   ├── EventComment.kt
│   │       │               │   │   ├── EventDraft.kt
│   │       │               │   │   ├── ParticipationRequest.kt
│   │       │               │   │   ├── Suggestion.kt
│   │       │               │   │   └── UserProfile.kt
│   │       │               │   ├── preferences/
│   │       │               │   │   ├── AppPreferences.kt
│   │       │               │   │   └── ThemeMode.kt
│   │       │               │   ├── repository/
│   │       │               │   │   ├── AuthRepository.kt
│   │       │               │   │   ├── ClubRepository.kt
│   │       │               │   │   ├── CommentRepository.kt
│   │       │               │   │   ├── EventRepository.kt
│   │       │               │   │   ├── MembershipRepository.kt
│   │       │               │   │   ├── ParticipationRepository.kt
│   │       │               │   │   ├── StatusChangeResult.kt
│   │       │               │   │   ├── SuggestionRepository.kt
│   │       │               │   │   └── UserRepository.kt
│   │       │               │   └── seed/
│   │       │               │       ├── CampusLocations.kt
│   │       │               │       ├── DatabaseSeeder.kt
│   │       │               │       ├── DemoAccounts.kt
│   │       │               │       ├── LegacyClubIds.kt
│   │       │               │       ├── SeedClubs.kt
│   │       │               │       ├── SeedEvents.kt
│   │       │               │       └── YeditepeDepartments.kt
│   │       │               ├── di/
│   │       │               │   └── AppContainer.kt
│   │       │               ├── i18n/
│   │       │               │   ├── AppLanguage.kt
│   │       │               │   ├── AppStrings.kt
│   │       │               │   └── LocalStrings.kt
│   │       │               ├── ui/
│   │       │               │   ├── auth/
│   │       │               │   │   ├── AuthCommon.kt
│   │       │               │   │   ├── AuthViewModel.kt
│   │       │               │   │   ├── EmailVerificationScreen.kt
│   │       │               │   │   ├── ForgotPasswordScreen.kt
│   │       │               │   │   ├── LoginScreen.kt
│   │       │               │   │   ├── RegisterScreen.kt
│   │       │               │   │   ├── RoleSelectScreen.kt
│   │       │               │   │   └── SplashScreen.kt
│   │       │               │   ├── components/
│   │       │               │   │   ├── AppDialog.kt
│   │       │               │   │   ├── Badges.kt
│   │       │               │   │   ├── Buttons.kt
│   │       │               │   │   ├── Cards.kt
│   │       │               │   │   ├── Chips.kt
│   │       │               │   │   ├── ClubAvatar.kt
│   │       │               │   │   ├── DashedActionCard.kt
│   │       │               │   │   ├── DateBadge.kt
│   │       │               │   │   ├── EmptyStateView.kt
│   │       │               │   │   ├── EventCard.kt
│   │       │               │   │   ├── Inputs.kt
│   │       │               │   │   ├── LanguageTogglePill.kt
│   │       │               │   │   ├── StatusBar.kt
│   │       │               │   │   ├── ThemeToggleButton.kt
│   │       │               │   │   ├── YuniBottomBar.kt
│   │       │               │   │   └── YuniHeroHeader.kt
│   │       │               │   ├── navigation/
│   │       │               │   │   ├── AppNavHost.kt
│   │       │               │   │   └── Routes.kt
│   │       │               │   ├── president/
│   │       │               │   │   ├── EventFormScreen.kt
│   │       │               │   │   ├── PanelScreen.kt
│   │       │               │   │   ├── PresidentDialogHost.kt
│   │       │               │   │   ├── PresidentEventsScreen.kt
│   │       │               │   │   ├── PresidentMainScreen.kt
│   │       │               │   │   ├── PresidentProfileRoute.kt
│   │       │               │   │   ├── PresidentSuggestionsScreen.kt
│   │       │               │   │   ├── PresidentViewModel.kt
│   │       │               │   │   ├── RequestRows.kt
│   │       │               │   │   └── RequestsScreen.kt
│   │       │               │   ├── profile/
│   │       │               │   │   ├── ChangePasswordDialog.kt
│   │       │               │   │   ├── ChangePasswordViewModel.kt
│   │       │               │   │   └── ProfileScreen.kt
│   │       │               │   ├── student/
│   │       │               │   │   ├── ClubDetailScreen.kt
│   │       │               │   │   ├── ClubsScreen.kt
│   │       │               │   │   ├── EventDetailScreen.kt
│   │       │               │   │   ├── EventDetailViewModel.kt
│   │       │               │   │   ├── HomeScreen.kt
│   │       │               │   │   ├── MyApplicationsScreen.kt
│   │       │               │   │   ├── MyClubsScreen.kt
│   │       │               │   │   ├── MyClubsTab.kt
│   │       │               │   │   ├── StudentDialogHost.kt
│   │       │               │   │   ├── StudentMainScreen.kt
│   │       │               │   │   ├── StudentProfileRoute.kt
│   │       │               │   │   ├── StudentViewModel.kt
│   │       │               │   │   ├── SuggestScreen.kt
│   │       │               │   │   └── UpcomingScreen.kt
│   │       │               │   └── theme/
│   │       │               │       ├── Color.kt
│   │       │               │       ├── Theme.kt
│   │       │               │       ├── ThemeLocals.kt
│   │       │               │       └── Type.kt
│   │       │               ├── util/
│   │       │               │   ├── AlphabeticalOrder.kt
│   │       │               │   ├── AppError.kt
│   │       │               │   ├── DateUtils.kt
│   │       │               │   ├── SearchUtils.kt
│   │       │               │   └── Validators.kt
│   │       │               ├── MainActivity.kt
│   │       │               └── YuniApplication.kt
│   │       ├── res/
│   │       │   ├── drawable/
│   │       │   │   ├── ic_launcher_foreground.xml
│   │       │   │   ├── logo_yuni.png
│   │       │   │   ├── mascot_bird.png
│   │       │   │   └── mascot_cloud.png
│   │       │   ├── mipmap-anydpi-v26/
│   │       │   │   ├── ic_launcher.xml
│   │       │   │   └── ic_launcher_round.xml
│   │       │   ├── values/
│   │       │   │   ├── colors.xml
│   │       │   │   ├── ic_launcher_background.xml
│   │       │   │   ├── strings.xml
│   │       │   │   └── themes.xml
│   │       │   └── values-night/
│   │       │       ├── colors.xml
│   │       │       └── themes.xml
│   │       └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/
│   ├── wrapper/
│   │   ├── gradle-wrapper.jar
│   │   └── gradle-wrapper.properties
│   └── libs.versions.toml
├── tools/
│   └── verify_project.py
├── .gitignore
├── build.gradle.kts
├── firebase.json
├── firestore.rules
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## 8. Bilinen sınırlar

- **Derleme bu ortamda çalıştırılmadı.** Paket, Android SDK ve Google Maven/Gradle sunucularına ağ erişimi olmayan bir ortamda hazırlandı; `./gradlew assembleDebug` çalıştırılamadı. Bunun yerine `tools/verify_project.py` ile statik doğrulama yapıldı (bkz. `TEKNIK_RAPOR.md`). İlk Gradle senkronizasyonunda bir sürüm/API uyumsuzluğu çıkarsa hata mesajı genellikle tek satırlık bir düzeltme gerektirir.
- **Kulüp başkanlığı kodsuzdur:** İstendiği gibi yetki kodu kaldırıldı; doğrulanmış okul e-postası olan herkes listeden bir kulüp seçerek başkan olarak kaydolabilir ve bir kulübe birden fazla başkan kaydolabilir. Kurallar yalnızca kulüp kimliğinin geçerliliğini denetler. Gerçek kullanımda başkan ataması bir yönetici onayı veya Cloud Functions / custom claims ile sunucu tarafında yapılmalıdır.
- **Hatırlat** yalnızca cihazda, kullanıcıya özel `SharedPreferences` kaydıdır; gerçek push/yerel bildirim zamanlaması yapılmaz ("Takip" sekmesinde listelenir).
- Tohum etkinliklerdeki `approvedCount` değerleri ve kulüplerin `memberCount` başlangıç değerleri gerçekçi görünmesi için yazılmış **örnek** değerlerdir; uygulama içinden yapılan onay/ayrılma işlemleri bu sayaçları atomik olarak günceller.
- Takvim etkinlikleri 20 Aralık 2026'dan sonra tamamen "Tarihi Geçmiş" olur; yaklaşan içerik için demo etkinlikler veya başkanın oluşturduğu etkinlikler kullanılır.
- Bir etkinlik silindiğinde katılım istekleri de silinir; yorumlar (yalnızca yazarları silebildiği için) yetim kalabilir ve görünmez.
- Demo hesaplar şifresini bilen herkesin girişine açıktır; gerçek kullanıma geçmeden Firebase Auth'tan silinmeleri önerilir.
- Tohumlayıcı v2 geçişinde eski kulüpten yeni kulübe taşınan onaylı üyelikler, yeni kulübün `memberCount` değerine ayrıca eklenmez (sayaçlar örnek değerlerdir).
- Kurallar Firebase Emülatörü ile otomatik test edilmedi; yayınladıktan sonra Console'daki **Rules Playground** ile kritik senaryoları denemeniz önerilir.
- Zaman hesapları `Europe/Istanbul` saat dilimine göredir.

## 9. KVKK / veri notu

Uygulama yalnızca işlev için gereken öğrenci verilerini (ad soyad, okul e-postası, öğrenci no, bölüm) saklar. `users` belgeleri yalnızca sahibine okunur; kulüp başkanı yalnızca kendi kulübüne gelen isteklerde ad/bölüm/e-posta görür. Öğrenci no benzersizliği, kullanıcı listesini herkese açmadan `student_numbers` indeksiyle sağlanır. Tohum verilerindeki konuşmacı/sanatçı adları başlıklardan çıkarılmıştır; demo hesapların ad ve numaraları kurgusaldır. Yerel tercihlerde (dil, tema, beni hatırla, hatırlatıcılar, tohumlayıcı sürümü) kişisel veri tutulmaz; şifre değiştirme penceresindeki şifreler yalnızca bellekte işlenir ve kaydedilmez.
