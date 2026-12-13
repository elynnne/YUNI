# YUNI / YeditepeKulup — Teknik Rapor

Hazırlanma tarihi: 12 Aralık 2026 · Sürüm 2 güncellemesi: 13 Aralık 2026 · Paket: `com.acm431.yeditepekulup` · Toplam 127 dosya (98 Kotlin dosyası, ~12.700 satır)

## 0. Sürüm 2 (13 Aralık 2026) — düzeltilen 7 madde + alfabetik sıralama

| # | Sorun | Kök neden | Çözüm (dosyalar) |
|---|---|---|---|
| 1 | Başkan kaydında yetki kodu | İstek gereği kaldırıldı | `authCode` alanı, doğrulaması, metinleri ve `ClubAuthCodes.kt` silindi. Anahtar açık + kulüp seçili → doğrudan `role = "club_president"`, `managedClubId = seçilen ID` (`RegisterScreen`, `AuthViewModel`, `AppStrings`, `Validators`). |
| 2 | Doğrulama e-postası ilk kayıtta gitmiyordu | `sendEmailVerification()` `runCatching` içinde olduğu için hata sessizce yutuluyordu | `AuthRepository.register()`: dil ayarı → hesap → profil → `user.reload()` + `sendEmailVerification()`; yalnızca `FirebaseNetworkException`'da 1,5 sn sonra **1 kez** yeniden dener; kalıcı hata `RegistrationResult.verificationError` ile döner ve dialog + doğrulama ekranındaki kartla gösterilir. Başarıda ekran "Doğrulama bağlantısı ... adresine gönderildi" der. Aynı güvenilir gönderim "Tekrar Gönder" için de kullanılır (yükleniyor durumu ayrı). |
| 3 | Uygulama içi koyu mod yoktu | Tema yalnızca `isSystemInDarkTheme()` izliyordu | `ThemeMode` (Sistem/Açık/Koyu) `AppPreferences`'ta `SharedPreferences` + `StateFlow`; `MainActivity` `LocalDarkTheme`, `LocalThemeMode`, `LocalThemeChanger` sağlar, `YuniTheme(darkTheme)` ve `enableEdgeToEdge(SystemBarStyle.auto(...))` ile durum/navigasyon çubuklarını anında günceller (ekranın istediği durum çubuğu ikon rengi korunur). Profil'de Switch'li **Karanlık Mod** kartı (+ "Sistem temasını kullan"), Splash / Ana sayfa / Panel üst bantlarında ay-güneş düğmesi (`ThemeToggleButton`). |
| 4 | Kulüp adlarında TR/EN karışıklığı | Eski listede resmi İngilizce adlar ve parantezli kısaltmalar vardı | 57 kulüplük liste (`SeedClubs`: `nameTr` birebir verilen liste, `nameEn` parantezsiz). `SEED_VERSION = 2`: eski kulüplerde `memberCount` korunarak ad/kategori/açıklama güncellenir, listede olmayan `seeded == true` kulüpler silinir, tohum etkinlikler yeni kimliklere taşınır. `clubIds()`, `SeedEvents` (136 + 15 etkinliğin tamamı) ve `DemoAccounts` (`photography_club`) yeni kimliklerle eşleşir. Kullanıcının kendi eski verisi (başkanın `managedClubId`'si, üyelikler, başvurular) `LegacyClubIds` ↔ `legacyClubMap()` ile güncel kimliklere taşınır. Avatar baş harfi de seçili dildeki addan alınır. |
| 5 | Yeni istekler başkana anlık düşmüyordu | `.catch { emit(emptyList()) }` ilk hata (ör. girişten hemen sonra jeton henüz `email_verified` içermediği için `PERMISSION_DENIED`) geldiğinde `snapshotFlow` dinleyicisini **kalıcı olarak** sonlandırıyordu | `FirestoreFlows.retryWhileSignedIn(auth)` = `retryWhen`: kullanıcı oturumdayken dinleyici kapanmaz; izin/kimlik hatasında jeton yenilenir, 1-2-4-8 sn (en fazla 15 sn) beklemeyle yeniden bağlanır. Öğrenci, başkan ve etkinlik detayı ViewModel'lerindeki **tüm** dinleyicilere uygulandı (profil, kulüp, kulüpler, etkinlikler, katılım istekleri, üyelikler, öneriler, yorumlar). |
| 6a | Onayla/Reddet'te "Bir sorun oluştu", takılı kalan istekler | (i) Kapanmış dinleyiciler yüzünden liste bayatlıyor, öğrencinin geri çektiği / zaten işlenmiş istekler ekranda kalıyordu; bunlara basmak hata veriyordu. (ii) `MembershipRepository.setStatus` istemcideki eski duruma göre toplu yazma yapıyordu (silinmiş belge, çift sayaç). (iii) Jeton gecikmesinde yazma `PERMISSION_DENIED` alıyordu. | İki `setStatus` artık belgenin **güncel** hâlini okuyan Transaction'dır ve `StatusChangeResult` döner: `GONE` (istek yok → hata gösterilmez, listeden kaldırılır), `UNCHANGED`, `UPDATED`; sayaçlar gerçek geçişe göre değişir. `PresidentViewModel` iyimser günceller (istek basıldığı anda "Bekleyen"den düşer, hata olursa geri gelir) ve izin hatasında jetonu yenileyip 1 kez yeniden dener (`withFreshTokenOnDenied`). Kurallarda etkinlik güncellemesi üç dala ayrıldı: yalnızca `approvedCount` (0..capacity) sayaç dalı, düzenleme dalı, tohum geçişi dalı. Bu hatayı canlı bir Firebase projesinde yeniden üretemedim; yukarıdakiler hatayı üretebilen yolların hepsini kapatır. |
| 6b | "İstekler" sekmesinde Profil açılıyordu | Profil, o anki sekmenin geri yığınına ekleniyordu; `saveState/restoreState` sekmeye dönüldüğünde `[İstekler, Profil]` yığınını geri yüklüyordu | Başkanda **Profil** ayrı alt menü sekmesi (`Icons.Outlined.Person`, `PresidentRoutes.PROFILE`), üst bantta avatarın yanında "Profil" etiketi (`ProfileAvatarChip`). Öğrencide profil hiçbir sekmenin yığınına eklenmeden açılır. |
| 6c | Profil kutuları tıklanmıyordu | — | `ProfileStat.onClick`. Öğrenci: Kulüp → Kulüplerim/Üyeliklerim, Başvuru → Başvurularım, Takip → Kulüplerim/Takip; yeni **Bekleyen Kulüp İsteklerim** satırı (`my_clubs?tab=pending`). Başkan: Bekleyen → İstekler (Bekleyen), Üye → İstekler/Kulüp Üyelikleri, Etkinlik → Etkinlikler. Sekme/filtre `PresidentViewModel`'de (`RequestsTab`, `RequestsStatusFilter`). Panel kutuları da aynı yerlere gider. |
| 7 | Şifre değiştirme yoktu | — | Profil → **Şifre Değiştir** (iki rol): `ChangePasswordViewModel` + `ChangePasswordDialog` (Mevcut, Yeni ≥6, Tekrar; eşleşme ve "eskisiyle aynı olamaz" kontrolü) → `AuthRepository.changePassword`: `EmailAuthProvider.getCredential` → `reauthenticate` → `updatePassword`. Yanlış mevcut şifre alan altında gösterilir; başarıda "Şifren başarıyla güncellendi". Demo hesaplar kilitlidir. |
| + | Kulüpler alfabetik değildi | `sortedBy { it.lowercase() }` Unicode kod sırasına göre sıralar; Ç, İ, Ö, Ş, Ü ile başlayan adlar Z'den sonraya düşer | `util/AlphabeticalOrder.kt` (`java.text.Collator`, TR'de Türk alfabesi, EN'de İngilizce): Kulüpler listesi, kayıt ve öneri seçicileri, Yaklaşanlar kulüp çipleri, Ana sayfa ve Kulüplerim listeleri. |

## 1. Derleme doğrulama sonucu (dürüst durum)

| Kontrol | Sonuç |
|---|---|
| `./gradlew assembleDebug` | **Çalıştırılamadı.** Çalışma ortamında Android SDK yok ve Google Maven, Maven Central, Gradle Plugin Portal ve `services.gradle.org` adreslerine ağ erişimi engelli (HTTP 403). Bu nedenle "derlendi" denemez. |
| Gradle wrapper | Yerel Gradle 8.14.3 ile çevrimdışı üretildi (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`); `distributionUrl` = Gradle 8.13 (AGP 8.13 için gereken sürüm). |
| Kotlin sözdizimi | 98 `.kt` dosyasının tamamı **tree-sitter-kotlin** ile ayrıştırıldı: ERROR/MISSING düğümü yok. |
| Statik doğrulama (`tools/verify_project.py`) | **0 sorun** (çıktı aşağıda). Betiğin hata yakaladığı, kasıtlı bozulmuş bir kopyayla doğrulandı: eksik import, olmayan `R.drawable`, `@OptIn`'siz `DatePicker`, `TODO`, yanlış paket, olmayan `AppStrings` üyesi, yanlış isimli parametre ve sözdizimi hatasının hepsi yakalandı. |
| Harici API'ler | Tüm harici importlar (Compose BOM 2025.10.00 / Material3 1.4.0, Navigation 2.9.5, Lifecycle 2.9.4, Firebase BOM 34.4.0, Coil 2.7.0) elle tek tek gözden geçirildi; yalnızca kararlı API'ler veya `@OptIn` ile işaretlenmiş deneysel API'ler kullanıldı. |

```
Taranan: 98 .kt, 10 .xml dosyası
Sözdizimi (tree-sitter-kotlin): kontrol edildi
Veri: 71 bölüm, 57 kulüp, 136 takvim + 15 demo etkinlik, kurallarda 57 kulüp kimliği, 32 eski kimlik eşlemesi

Sorun bulunmadı.
```

Doğrulama betiğinin denetledikleri: (a) paket bildirimi ↔ klasör yolu, (b) kullanılmayan importlar, bilinen Compose/Coroutines/Navigation fonksiyonları için eksik importlar ve çözümlenemeyen büyük harfli semboller, (c) tüm `R.drawable.*` / `R.mipmap.*` ve XML `@drawable/@mipmap/@color` referanslarının `res/` altında varlığı, (d) `DatePicker`, `DatePickerDialog`, `TimePicker`, `SelectableDates`, `flatMapLatest` gibi deneysel API'lerin `@OptIn` ile kullanımı, (e) `TODO`, `FIXME`, `...` ve yarım bırakma ifadelerinin yokluğu; ek olarak `strings().x` ve `LocalAppColors.current.x` üyelerinin varlığı, proje içi çağrılardaki isimli parametreler ve veri seti sayıları (71 bölüm, 57 kulüp, `firestore.rules` ile aynı kulüp kimlikleri). Sürüm 2'de eklenenler: Türkçe kulüp adlarının verilen 57 kulüplük listeyle birebir ve aynı sırada olması, adlarda parantez olmaması, tüm takvim/demo etkinliklerinin ve `DemoAccounts.managedClubId`'nin geçerli kulübe bağlı olması, `LegacyClubIds` ↔ `legacyClubMap()` eşliği ve `FieldError` / `AppError` enum'ları üzerindeki `when` dallarının eksiksizliği. Yeni kontrollerin her biri kasıtlı bozulmuş bir kopyayla denendi ve hatayı yakaladı.

**Öneri:** Projeyi açtıktan sonra ilk iş `./gradlew assembleDebug` çalıştırın. Statik kontroller tip uyumsuzluklarını tam olarak yakalayamaz; böyle bir hata çıkarsa genellikle tek satırlık bir düzeltmedir.

## 2. Görsel varlıklar ve `logo_yuni.png` çözünürlük durumu

İstekte 3 PNG (`Group 7 (1).png`, `Group 1.png`, `div.png`) belirtilmişti; ancak sohbete yalnızca **tek bir birleşik ekran görüntüsü** (938×488 px) ulaştı. Bu görselin zemini **opak koyu gri** (`#1E1E1E`), yani şeffaf değil; içindeki YUNI logosu yalnızca **~244×73 px**. `div.png` (kuş maskot) hiç gelmedi.

Bu yüzden şeffaf orijinaller **Figma PDF'ine gömülü görsellerden** (762×838 ve 842×918 px, alfa maskeli) çıkarıldı. Görseller **yeniden boyutlandırılmadı**, yalnızca saydam kenar boşlukları kırpıldı ve alfa kanalı korundu:

| Dosya | Kaynak | Boyut | Kullanım |
|---|---|---|---|
| `res/drawable/mascot_cloud.png` | PDF görseli #1 (beyaz YUNI'li bulut), yalnızca bulut kısmı | 495×464, RGBA | Splash, rol seçimi, giriş/kayıt/doğrulama köşesi, profil avatarı, boş durumlar |
| `res/drawable/logo_yuni.png` | PDF görseli #1, yalnızca beyaz YUNI yazısı | **457×129, RGBA** — yüklenen görseldeki ~244×73 px'lik logodan yaklaşık 1,9 kat daha yüksek çözünürlüklü; xxhdpi'de 44 dp yükseklik için yeterli (44 dp × 3 = 132 px) | Splash'ta beyaz; dialog ve boş durumlarda `ColorFilter.tint` ile mora boyanarak |
| `res/drawable/mascot_bird.png` | PDF görseli #2 — Figma'daki **dialog maskotu** (mor parıltılı bulut) | 538×501, RGBA | Tüm `AppDialog` pencerelerinin üst kenarına yarısı taşacak şekilde |

Kendi `div.png` dosyanızı aynı adla (`mascot_bird.png`) değiştirmeniz yeterli; kodda değişiklik gerekmez. Dialogdaki "YUNI" yazısı görselden bağımsız olarak `logo_yuni.png` ile çizildiği için kuş görseli yazısız olsa da kaybolmaz.

Launcher ikonu, bulut maskotun sadeleştirilmiş vektör hali olarak (`ic_launcher_foreground.xml`, adaptive + monochrome) çizildi ve render edilip 66 dp güvenli alanın içinde kaldığı kontrol edildi.

## 3. Figma tasarımından ve istekten bilinçli teknik sapmalar

1. **Yeni şifre belirle:** Figma'da iki şifre alanı var. Firebase'de istemci, oturum açmamış kullanıcının şifresini doğrudan değiştiremez; bu yüzden ekran `@std.yeditepe.edu.tr` doğrulamalı e-posta + `sendPasswordResetEmail` ile çalışır. Yeni şifre iki kez, Firebase'in güvenli sıfırlama sayfasında girilir.
2. **8. koleksiyon `student_numbers`:** İstekte 7 koleksiyon belirtilmişti. Mükerrer öğrenci numarasını güvenle engellemek için ya `users` koleksiyonunun herkese listelenmesi gerekirdi (KVKK açısından kişisel veri sızıntısı) ya da yalnızca istemci kontrolü yapılırdı (atlatılabilir). Bunun yerine `student_numbers/{no} → {uid}` indeksi kullanıldı ve `users` + indeks **tek atomik toplu yazmada** oluşturuluyor; kurallar `existsAfter/getAfter` ile eşleşmeyi zorunlu kılıyor.
3. **Doğrulama istisnası:** Kayıt anında kullanıcı henüz e-postasını doğrulamadığı için yalnızca kendi `users/{uid}` belgesini oluşturma ve `student_numbers` okuma/oluşturma işlemleri doğrulama şartı aramaz (okul e-postası yine zorunlu). Diğer tüm işlemler `isVerifiedStudent()` ister.
4. **Kontrast düzeltmeleri:** `#F1EEFB` metin `#6D5EC8` üzerinde **4,49:1** çıktı (4,5:1 eşiğinin hemen altı); koyu modda birincil buton metni paletteki saf beyaz `#FFFFFF` (5,14:1) yapıldı. Açık modda `#739FEB` beyaz zeminde 2,66:1 olduğundan bağlantılar `#6D5EC8` (5,14:1) ile gösterilir; `#739FEB` koyu modda (6,16:1) bağlantı/çerçeve rengidir. Açık mod mor bant üzerindeki ikincil metinler de yarı saydam yerine tam beyazdır. Tüm durum rozetleri hesaplanarak ≥4,5:1 seçildi (Onaylandı: `#1E7B3A`/beyaz 5,32 · `#1B5E20`/`#F1EEFB` 6,88; Reddedildi: `#B3261E`/beyaz 6,54 · `#8C1D18`/`#F1EEFB` 7,97; Tarihi Geçmiş: `#5A5780`/beyaz 6,75 · `#23304D`/`#F1EEFB` 11,47; Beklemede: `#F5D46F`/`#16141F` 12,59).
5. **Açık mod arka planı:** "Yumuşak açık ton" için `#CBCFFF`'in %15'inin beyazla karışımı olan `#F7F8FF` kullanıldı.
6. **Figma yer tutucu kulüpler** (Objektif Kulübü, Sinema Topluluğu, 7yuent, Yumac) verilen 57 kulüplük listeyle değiştirildi; TR modunda yalnızca Türkçe ad (ör. "Fotoğrafçılık Kulübü"), EN modunda yalnızca İngilizce ad (ör. "Photography Club") gösterilir. İngilizce adlar ve kategoriler listeden türetildi; kulüp açıklamaları ve başlangıç üye sayıları örnek içeriktir.
7. **Etkinlik katılımı:** Figma'daki "Katılım başarılı" yerine isteğe uygun olarak "Katılma isteği gönderildi" dialoğu ve başkan onay akışı uygulandı. Figma'daki yorum puanı ("★ 4,6 · 18 değerlendirme") bir puanlama sistemi istenmediği için yorum sayısıyla değiştirildi.
8. **Rol seçimi konumu:** Splash → "Giriş yap" → **Rol seçimi** → Giriş akışı kullanıldı; rol, girişte Firestore'daki gerçek rolle doğrulanır (iki yönlü uyuşmazlık reddedilir). Kalıcı oturumda rol seçimi atlanır.
9. **"Bu hafta":** Takvim haftası yerine "önümüzdeki 7 gün" olarak tanımlandı (cumartesi günü takvim haftası neredeyse boş kalıyordu).
10. **Yaklaşanlar > "Tümü":** Önce yaklaşan etkinlikler (yakından uzağa), ardından "Tarihi Geçmiş" rozetli geçmiş etkinlikler (yeniden eskiye) listelenir; Ana sayfa yalnızca tarihi geçmemişleri sayar ve gösterir.
11. **Öneri "Konu" alanı** bir kulüp seçicisidir; önerinin hangi kulübün başkan paneline düşeceğini belirlemek için gerekir.
12. **Kulüplerim > Bekleyenler > "Geri çek"** isteğe uygun olarak onaysız ve anında çalışır (Figma'da onay dialoğu vardı); kulüp detayındaki "İsteği geri çek" onay dialoğuyla çalışır.
13. **Kabul bildirimi:** Figma'daki "Kulübe kabul edildin" dialoğu, uygulama açıkken bekleyen üyelik onaylandığında gerçek zamanlı olarak gösterilir (push bildirimi değildir).
14. **Hatırlat:** Yalnızca cihazda, kullanıcıya özel `SharedPreferences` kaydıdır; gerçek push/yerel bildirim planlanmaz. Tarihi geçmiş etkinliklerde gizlenir.
15. **Tarihi geçmiş etkinlikler** başkan tarafından düzenlenemez (silinebilir); kurallar da başlangıç zamanının geçmişe alınmasını reddeder.
16. **Takvim verisi:** "Kulüp Etkinlikleri" PDF'indeki 136 etkinlik gerçek tarih/saat/yerleriyle eklendi ve sürüm 2'de her biri konusuna en uygun güncel kulübe bağlandı (ör. IEEE etkinlikleri → IEEE Yeditepe Öğrenci Kolu, Prompt Your Future → Yapay Zeka ve Veri Bilimi, Kürek Eğitimi → Yelken ve Denizcilik, Pfizer gezisi → Eczacılık, beslenme etkinlikleri → Beslenme ve Diyetetik, Sporcu Sağlığı Sempozyumu → Fizyoterapi ve Rehabilitasyon, CoffeeTalks → Finans ve Yatırım). Özgün düzenleyici metni `organizers` alanında korunur ve etkinlik detayında gösterilir. Takvim açıklamaları etkinlik bilgilerinden otomatik üretilir.
17. **Kişisel veri:** Takvim başlıklarındaki konuşmacı/sanatçı adları çıkarıldı (ör. "Uzman Diyetisyen ile 2. Sağlıklı Beslenme Yarışması", "İletişim Söyleşileri: Şekerbank Marka Yönetimi", "Dönem Sonu Konseri"). Şirket/büro adları korundu.
18. **Demo etkinlikleri:** Fotoğrafçılık, Sinema, Bilişim, Yapay Zeka ve Veri Bilimi, Girişimcilik ile Mimarlık ve Tasarım kulüplerinin takvimde yaklaşan etkinliği olmadığından 15 demo etkinlik ilk tohumlama anına göre (yarın, 2 gün sonra vb.) üretilir; bunlardan 2'si (`demo_04`, `demo_06`) günü/saati geçmiş örnek etkinliktir. Takvimde ayrıca 30 Kasım–12 Aralık arasındaki 73 etkinlik zaten geçmiştir.
19. **Tohum sayaçları:** Tohum etkinliklerdeki `approvedCount` ve kulüp `memberCount` başlangıç değerleri örnek değerlerdir ("Kontenjan Dolmak Üzere" rozeti için birkaç etkinlik %80+ dolu başlar). Uygulama içi onay/ayrılma işlemleri sayaçları atomik olarak günceller.
20. **Tohumlayıcı istemciden çalışır** (Cloud Functions yok); kurallar yalnızca 57 bilinen kulüp kimliği ve `seed_###`/`demo_##` etkinlik kimlikleri için, belge yokken ve `seedVersion == 2` ile oluşturmaya izin verir. v1 → v2 geçişindeki güncelleme/silme işlemleri de ayrı, dar kapsamlı kural dallarıyla sınırlıdır (bkz. README §2).
23. **Kodsuz başkan kaydı:** Yetki kodu istek üzerine kaldırıldığı için doğrulanmış okul e-postası olan herkes herhangi bir kulübün başkanı olarak kaydolabilir. Üretim için yönetici onaylı rol ataması önerilir.
24. **Koyu mod tercihi** cihaz başınadır (`SharedPreferences`), hesaba bağlı değildir.
21. **Bölüm/kulüp seçici:** `ExposedDropdownMenuBox` yerine (Material3 1.4'te `menuAnchor` API'si değişti), aşağı doğru açılan, içinde arama kutusu olan ve `verticalScroll + heightIn(max = 280.dp)` ile kaydırılan özel `SelectionField` bileşeni yazıldı. Kayıt ekranında kulüp listesi, kullanıcı henüz doğrulanmadığı için Firestore yerine yerel `SeedClubs` listesinden gelir.
22. **`material-icons-extended`** sürümü (`1.7.8`), Compose BOM'un bu kütüphaneyi 1.7.8'de sabit tutması nedeniyle çözümlemeyi garanti etmek için açıkça belirtildi.

## 4. Güvenlik ve mimari özeti

- **MVVM:** `AuthViewModel` (Activity kapsamı), `StudentViewModel` / `PresidentViewModel` (rol kökü kapsamı), `EventDetailViewModel` (etkinlik başına). Tüm dialog durumları ViewModel'lerde mühürlü (sealed) tiplerle tutulur ve tek merkezi `AppDialog` ile gösterilir.
- **Gerçek zamanlı veri:** Firestore `addSnapshotListener` → `callbackFlow` → `retryWhileSignedIn` (`retryWhen`, jeton yenileme + artan bekleme) → `StateFlow`; ekranlar `collectAsStateWithLifecycle` ile dinler. Başkan listeleri iyimser durum katmanıyla (`combine`) birleştirilir.
- **Transaction'lar:** Etkinliğe katılma isteği (tarih + kontenjan kontrolü), başkanın etkinlik onayı/reddi (`approvedCount`, kontenjan aşımında hata) ve **üyelik onayı/reddi** (`memberCount`) — ikisi de belgenin güncel durumunu okuyup idempotent çalışır; etkinlik düzenleme (kontenjan onaylı sayının altına inemez).
- **Atomik toplu yazmalar:** Kayıt (profil + öğrenci no indeksi), kulüpten ayrılma (üyelik sil + `memberCount −1`), etkinlik silme (etkinlik + katılım istekleri), tohumlama ve v2 geçişi (tek partide ~250 işlem), eski kulüp üyeliğini taşıma (yeni belge + eski belgeyi silme).
- **Composite index yok:** Tüm sorgular yalnızca `whereEqualTo`; sıralama Kotlin tarafında.
- **Dil:** `AppStrings` her metni TR ve EN olarak yan yana tutar (eksik çeviri olmaz); seçim `SharedPreferences`'ta saklanır ve `LocalAppLanguage` ile anında yansır; Firebase e-postaları da seçili dilde gönderilir.
- **Kenardan kenara:** `enableEdgeToEdge()` + `WindowCompat.getInsetsController`; mor bantlı ekranlarda ve koyu modda açık, açık zeminli ekranlarda koyu durum çubuğu ikonları. Uygulama içi tema değişince `enableEdgeToEdge(SystemBarStyle.auto(...))` yeniden çağrılır ve navigasyon çubuğu zemini/ikonları anında uyum sağlar.
- **Navigasyon:** Alt menü `navigateToTab(route, restoreState)`; Profil hiçbir sekmenin yığınına eklenmez (başkanda ayrı sekme), kısayollar hedef sekmeyi kök ekranıyla açar.

## 5. Teslim kontrol listesi

| # | Madde | Durum |
|---|---|---|
| 1 | Gradle dosyaları, manifest, kaynak XML'leri ve tüm `.kt` dosyaları eksiksiz; import/kaynak hatası yok | Statik doğrulama ile **0 sorun**; gerçek derleme bu ortamda yapılamadı (bkz. §1) |
| 2 | Light/Dark okunaklılık, 9 koyu renk, uygulama içi Karanlık Mod | Tüm metin/zemin çiftleri hesaplandı (≥4,5:1); tek sapma koyu mod buton metni `#FFFFFF` (§3.4). Profil anahtarı + üst bant düğmeleri, kalıcı tercih |
| 3 | "Beni hatırla" kalıcı oturum | `remember_me` (varsayılan true) + açılışta `currentUser` kontrolü; işaret kaldırılırsa soğuk başlatmada `signOut()` |
| 4 | TR/EN tüm uygulamada | Splash, rol, giriş, kayıt, doğrulama, profil ve panelde `TR \| EN` kapsülü; bölüm listesi, kulüp adları/açıklamaları, rozetler, hata mesajları dahil |
| 5 | 71 bölüm, 0 üyelikle başlangıç, 57 kulüp (kodsuz başkan kaydı), kayıtta tek seferde doğrulama e-postası | Uygulandı; kulüp ve eski kimlik tabloları `README.md` §4'te |
| 6 | Otomatik "Tarihi Geçmiş", pasif katılım butonu, pending geri çekme, yorum silme | Uygulandı; "şimdi" değeri 30 sn'de bir yenilenir |
| 7 | Gerçek zamanlı istekler, hatasız Onayla/Reddet, başkan Profil sekmesi, tıklanabilir profil kutuları, şifre değiştirme, alfabetik kulüpler | Uygulandı (bkz. §0) |

## 6. Oluşturulan dosyaların tam listesi

**Gradle yapılandırması** (10 dosya)

- `app/build.gradle.kts`
- `app/proguard-rules.pro`
- `build.gradle.kts`
- `gradle.properties`
- `gradle/libs.versions.toml`
- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties`
- `gradlew`
- `gradlew.bat`
- `settings.gradle.kts`

**Android kaynakları ve manifest** (13 dosya)

- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/drawable/ic_launcher_foreground.xml`
- `app/src/main/res/drawable/logo_yuni.png`
- `app/src/main/res/drawable/mascot_bird.png`
- `app/src/main/res/drawable/mascot_cloud.png`
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`
- `app/src/main/res/values-night/colors.xml`
- `app/src/main/res/values-night/themes.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/ic_launcher_background.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/themes.xml`

**Kotlin kaynakları (`app/src/main/java/com/acm431/yeditepekulup/`)** (98 dosya)

- `MainActivity.kt`
- `YuniApplication.kt`
- `data/firestore/FirestoreCollections.kt`
- `data/firestore/FirestoreFlows.kt`
- `data/firestore/Mappers.kt`
- `data/model/Club.kt`
- `data/model/ClubEvent.kt`
- `data/model/ClubMembership.kt`
- `data/model/Enums.kt`
- `data/model/EventComment.kt`
- `data/model/EventDraft.kt`
- `data/model/ParticipationRequest.kt`
- `data/model/Suggestion.kt`
- `data/model/UserProfile.kt`
- `data/preferences/AppPreferences.kt`
- `data/preferences/ThemeMode.kt`
- `data/repository/AuthRepository.kt`
- `data/repository/ClubRepository.kt`
- `data/repository/CommentRepository.kt`
- `data/repository/EventRepository.kt`
- `data/repository/MembershipRepository.kt`
- `data/repository/ParticipationRepository.kt`
- `data/repository/StatusChangeResult.kt`
- `data/repository/SuggestionRepository.kt`
- `data/repository/UserRepository.kt`
- `data/seed/CampusLocations.kt`
- `data/seed/DatabaseSeeder.kt`
- `data/seed/DemoAccounts.kt`
- `data/seed/LegacyClubIds.kt`
- `data/seed/SeedClubs.kt`
- `data/seed/SeedEvents.kt`
- `data/seed/YeditepeDepartments.kt`
- `di/AppContainer.kt`
- `i18n/AppLanguage.kt`
- `i18n/AppStrings.kt`
- `i18n/LocalStrings.kt`
- `ui/auth/AuthCommon.kt`
- `ui/auth/AuthViewModel.kt`
- `ui/auth/EmailVerificationScreen.kt`
- `ui/auth/ForgotPasswordScreen.kt`
- `ui/auth/LoginScreen.kt`
- `ui/auth/RegisterScreen.kt`
- `ui/auth/RoleSelectScreen.kt`
- `ui/auth/SplashScreen.kt`
- `ui/components/AppDialog.kt`
- `ui/components/Badges.kt`
- `ui/components/Buttons.kt`
- `ui/components/Cards.kt`
- `ui/components/Chips.kt`
- `ui/components/ClubAvatar.kt`
- `ui/components/DashedActionCard.kt`
- `ui/components/DateBadge.kt`
- `ui/components/EmptyStateView.kt`
- `ui/components/EventCard.kt`
- `ui/components/Inputs.kt`
- `ui/components/LanguageTogglePill.kt`
- `ui/components/StatusBar.kt`
- `ui/components/ThemeToggleButton.kt`
- `ui/components/YuniBottomBar.kt`
- `ui/components/YuniHeroHeader.kt`
- `ui/navigation/AppNavHost.kt`
- `ui/navigation/Routes.kt`
- `ui/president/EventFormScreen.kt`
- `ui/president/PanelScreen.kt`
- `ui/president/PresidentDialogHost.kt`
- `ui/president/PresidentEventsScreen.kt`
- `ui/president/PresidentMainScreen.kt`
- `ui/president/PresidentProfileRoute.kt`
- `ui/president/PresidentSuggestionsScreen.kt`
- `ui/president/PresidentViewModel.kt`
- `ui/president/RequestRows.kt`
- `ui/president/RequestsScreen.kt`
- `ui/profile/ChangePasswordDialog.kt`
- `ui/profile/ChangePasswordViewModel.kt`
- `ui/profile/ProfileScreen.kt`
- `ui/student/ClubDetailScreen.kt`
- `ui/student/ClubsScreen.kt`
- `ui/student/EventDetailScreen.kt`
- `ui/student/EventDetailViewModel.kt`
- `ui/student/HomeScreen.kt`
- `ui/student/MyApplicationsScreen.kt`
- `ui/student/MyClubsScreen.kt`
- `ui/student/MyClubsTab.kt`
- `ui/student/StudentDialogHost.kt`
- `ui/student/StudentMainScreen.kt`
- `ui/student/StudentProfileRoute.kt`
- `ui/student/StudentViewModel.kt`
- `ui/student/SuggestScreen.kt`
- `ui/student/UpcomingScreen.kt`
- `ui/theme/Color.kt`
- `ui/theme/Theme.kt`
- `ui/theme/ThemeLocals.kt`
- `ui/theme/Type.kt`
- `util/AlphabeticalOrder.kt`
- `util/AppError.kt`
- `util/DateUtils.kt`
- `util/SearchUtils.kt`
- `util/Validators.kt`

**Kök dosyalar, kurallar, araçlar ve belgeler** (6 dosya)

- `.gitignore`
- `README.md`
- `TEKNIK_RAPOR.md`
- `firebase.json`
- `firestore.rules`
- `tools/verify_project.py`

`app/google-services.json`, `build/` ve `.gradle/` pakete dahil değildir.
