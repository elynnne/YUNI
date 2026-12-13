package com.acm431.yeditepekulup.data.repository

/**
 * Başkanın onay/ret işleminin sonucu.
 * [UPDATED]: durum değişti. [UNCHANGED]: durum zaten istenen değerdeydi (çift dokunma vb.).
 * [GONE]: istek artık yok (öğrenci geri çekti ya da etkinlik silindi); kullanıcıya hata gösterilmez.
 */
enum class StatusChangeResult {
    UPDATED,
    UNCHANGED,
    GONE
}
