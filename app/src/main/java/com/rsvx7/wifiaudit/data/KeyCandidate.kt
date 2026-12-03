package com.rsvx7.wifiaudit.data

enum class GuessSource(val label: String) {
    SSID_VARIANT("مشتق من الاسم"),
    SSID_DIGITS("أرقام الاسم"),
    VENDOR_DEFAULT("افتراضي المصنّع"),
    PHONE_FORMAT("نمط رقم هاتف"),
    COMMON("شائع جداً")
}

/** مفتاح مرشّح مع مصدره ودرجة ثقته. */
data class KeyCandidate(
    val value: String,
    val source: GuessSource,
    val score: Int
) {
    val sourceLabel: String get() = source.label
}
