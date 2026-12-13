package com.acm431.yeditepekulup.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// =====================================================================
// A. LIGHT MOD PALETİ
// =====================================================================
val LightPrimary = Color(0xFF6D5EC8)          // Ana mor
val LightPrimaryAlt = Color(0xFF6F78D6)       // İkinci mor tonu
val LightPeriwinkle = Color(0xFF9DA6FF)       // Açık lila / periwinkle
val LightLilac = Color(0xFFCBCFFF)            // Çok açık lila
val LightAccentBlue = Color(0xFF739FEB)       // Vurgu mavisi
val LightAccentBlueSoft = Color(0xFF9ABFFF)   // Açık vurgu mavisi
val LightAccentYellow = Color(0xFFF5D46F)     // Vurgu sarısı
val LightInk = Color(0xFF312E48)              // Koyu metin
val LightInkSoft = Color(0xFF5A5780)          // İkincil koyu metin / yüzey
val LightCard = Color(0xFFFFFFFF)             // Kart
val LightBackground = Color(0xFFF7F8FF)       // Yumuşak açık zemin (#CBCFFF %15 + beyaz)

// =====================================================================
// B. DARK MOD PALETİ (tasarım ekibinin 9 rengi)
// =====================================================================
val DarkBackground = Color(0xFF16141F)        // 1. Ana koyu arka plan
val DarkSurface = Color(0xFF201D31)           // 2. Kart / form / alt menü / dialog yüzeyi
val DarkSurfaceVariant = Color(0xFF23304D)    // 3. İkincil yüzey, seçili olmayan çip, ikon rozet zemini
val DarkHero = Color(0xFF3F3680)              // 4. Mor üst bant + splash zemini
val DarkDecor = Color(0xFF5460AB)             // 5. Dekoratif daire, ince kenarlıklar
val DarkPrimary = Color(0xFF6D5EC8)           // 6. Ana marka moru
val DarkAccentBlue = Color(0xFF739FEB)        // 7. Vurgu mavisi, linkler, (+) rozeti
val DarkAccentYellow = Color(0xFFF5D46F)      // 8. Vurgu sarısı, "Beklemede" rozeti
val DarkOnSurface = Color(0xFFF1EEFB)         // 9. Lavanta-beyaz metin ve ikonlar

// =====================================================================
// Ortak durum renkleri (yüksek kontrast, WCAG >= 4.5:1 doğrulandı)
// =====================================================================
val StatusApprovedLight = Color(0xFF1E7B3A)   // beyaz metinle 5.32:1
val StatusApprovedDark = Color(0xFF1B5E20)    // #F1EEFB metinle 6.88:1
val StatusRejectedLight = Color(0xFFB3261E)   // beyaz metinle 6.54:1
val StatusRejectedDark = Color(0xFF8C1D18)    // #F1EEFB metinle 7.97:1
val PureWhite = Color(0xFFFFFFFF)

/**
 * Ekranların sabit hex kullanmadan eriştiği anlamsal renk rolleri.
 * MaterialTheme.colorScheme'e ek olarak LocalAppColors ile sağlanır.
 */
@Immutable
data class AppColors(
    val isDark: Boolean,
    val scaffoldBackground: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val surfaceVariant: Color,
    val heroBackground: Color,
    val heroDecorCircle: Color,
    val heroContent: Color,
    val heroContentSecondary: Color,
    val heroChipBackground: Color,
    val accentYellow: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val linkText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val chipSelectedBackground: Color,
    val chipSelectedText: Color,
    val chipUnselectedBackground: Color,
    val chipUnselectedText: Color,
    val dashedBorder: Color,
    val plusBadgeBackground: Color,
    val plusBadgeContent: Color,
    val dateBadgeBackground: Color,
    val dateBadgeText: Color,
    val avatarBackground: Color,
    val avatarText: Color,
    val inputBackground: Color,
    val inputBorder: Color,
    val inputFocusedBorder: Color,
    val placeholder: Color,
    val pendingBackground: Color,
    val pendingText: Color,
    val approvedBackground: Color,
    val approvedText: Color,
    val rejectedBackground: Color,
    val rejectedText: Color,
    val expiredBackground: Color,
    val expiredText: Color,
    val warningBackground: Color,
    val warningText: Color,
    val bottomBarBackground: Color,
    val bottomBarIndicator: Color,
    val bottomBarSelectedIcon: Color,
    val bottomBarSelectedLabel: Color,
    val bottomBarUnselected: Color,
    val dialogSurface: Color,
    val splashBackground: Color,
    val splashButtonBackground: Color,
    val splashButtonText: Color,
    val splashOutline: Color,
    val progressTrack: Color,
    val progressFill: Color,
    val divider: Color,
    val disabledBackground: Color,
    val disabledText: Color,
    val logoTint: Color
)

val LightAppColors = AppColors(
    isDark = false,
    scaffoldBackground = LightBackground,
    cardBackground = LightCard,
    cardBorder = LightLilac,
    surfaceVariant = LightLilac.copy(alpha = 0.5f),
    heroBackground = LightPrimary,
    heroDecorCircle = LightPeriwinkle.copy(alpha = 0.45f),
    heroContent = PureWhite,
    heroContentSecondary = PureWhite,
    heroChipBackground = PureWhite,
    accentYellow = LightAccentYellow,
    primary = LightPrimary,
    onPrimary = PureWhite,
    secondary = LightAccentBlue,
    linkText = LightPrimary,
    textPrimary = LightInk,
    textSecondary = LightInkSoft,
    chipSelectedBackground = LightPrimary,
    chipSelectedText = PureWhite,
    chipUnselectedBackground = LightLilac.copy(alpha = 0.5f),
    chipUnselectedText = LightInk,
    dashedBorder = LightAccentBlue,
    plusBadgeBackground = LightAccentBlue,
    plusBadgeContent = LightInk,
    dateBadgeBackground = LightLilac.copy(alpha = 0.5f),
    dateBadgeText = LightInk,
    avatarBackground = LightAccentBlueSoft,
    avatarText = LightInk,
    inputBackground = LightCard,
    inputBorder = LightLilac,
    inputFocusedBorder = LightPrimary,
    placeholder = LightInkSoft,
    pendingBackground = LightAccentYellow,
    pendingText = DarkBackground,
    approvedBackground = StatusApprovedLight,
    approvedText = PureWhite,
    rejectedBackground = StatusRejectedLight,
    rejectedText = PureWhite,
    expiredBackground = LightInkSoft,
    expiredText = PureWhite,
    warningBackground = LightLilac,
    warningText = LightInk,
    bottomBarBackground = LightCard,
    bottomBarIndicator = LightPrimary,
    bottomBarSelectedIcon = PureWhite,
    bottomBarSelectedLabel = LightPrimary,
    bottomBarUnselected = LightInkSoft,
    dialogSurface = LightCard,
    splashBackground = LightPrimary,
    splashButtonBackground = PureWhite,
    splashButtonText = LightPrimary,
    splashOutline = PureWhite,
    progressTrack = LightLilac,
    progressFill = LightPrimary,
    divider = LightLilac,
    disabledBackground = LightLilac,
    disabledText = LightInk,
    logoTint = LightPrimary
)

val DarkAppColors = AppColors(
    isDark = true,
    scaffoldBackground = DarkBackground,
    cardBackground = DarkSurface,
    cardBorder = DarkDecor,
    surfaceVariant = DarkSurfaceVariant,
    heroBackground = DarkHero,
    heroDecorCircle = DarkDecor.copy(alpha = 0.6f),
    heroContent = DarkOnSurface,
    heroContentSecondary = DarkOnSurface.copy(alpha = 0.8f),
    heroChipBackground = DarkOnSurface,
    accentYellow = DarkAccentYellow,
    primary = DarkPrimary,
    // #F1EEFB / #6D5EC8 = 4.49:1 (eşiğin hemen altında) -> buton metni açık paletteki saf beyaz (5.14:1).
    onPrimary = PureWhite,
    secondary = DarkAccentBlue,
    linkText = DarkAccentBlue,
    textPrimary = DarkOnSurface,
    textSecondary = DarkOnSurface.copy(alpha = 0.75f),
    chipSelectedBackground = DarkPrimary,
    chipSelectedText = PureWhite,
    chipUnselectedBackground = DarkSurfaceVariant,
    chipUnselectedText = DarkOnSurface,
    dashedBorder = DarkAccentBlue,
    plusBadgeBackground = DarkAccentBlue,
    plusBadgeContent = DarkBackground,
    dateBadgeBackground = DarkSurfaceVariant,
    dateBadgeText = DarkOnSurface,
    avatarBackground = DarkDecor,
    avatarText = DarkOnSurface,
    inputBackground = DarkSurface,
    inputBorder = DarkDecor,
    inputFocusedBorder = DarkAccentBlue,
    placeholder = DarkOnSurface.copy(alpha = 0.7f),
    pendingBackground = DarkAccentYellow,
    pendingText = DarkBackground,
    approvedBackground = StatusApprovedDark,
    approvedText = DarkOnSurface,
    rejectedBackground = StatusRejectedDark,
    rejectedText = DarkOnSurface,
    expiredBackground = DarkSurfaceVariant,
    expiredText = DarkOnSurface,
    warningBackground = DarkDecor,
    warningText = DarkOnSurface,
    bottomBarBackground = DarkSurface,
    bottomBarIndicator = DarkPrimary,
    bottomBarSelectedIcon = DarkOnSurface,
    bottomBarSelectedLabel = DarkOnSurface,
    bottomBarUnselected = DarkOnSurface.copy(alpha = 0.7f),
    dialogSurface = DarkSurface,
    splashBackground = DarkHero,
    splashButtonBackground = DarkOnSurface,
    splashButtonText = DarkHero,
    splashOutline = DarkOnSurface,
    progressTrack = DarkSurfaceVariant,
    progressFill = DarkAccentBlue,
    divider = DarkSurfaceVariant,
    disabledBackground = DarkSurfaceVariant,
    disabledText = DarkOnSurface.copy(alpha = 0.75f),
    logoTint = DarkOnSurface
)
