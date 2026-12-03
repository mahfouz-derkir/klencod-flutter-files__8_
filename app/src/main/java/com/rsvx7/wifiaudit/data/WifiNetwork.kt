package com.rsvx7.wifiaudit.data

/** شبكة لاسلكية مع بيانات مشتقّة للعرض والتحليل. */
data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val frequency: Int,
    val level: Int,
    val capabilities: String
) {
    val key: String get() = "$bssid|$ssid"

    val security: String
        get() = when {
            capabilities.contains("SAE", true) -> "WPA3"
            capabilities.contains("RSN", true) -> "WPA2"
            capabilities.contains("WPA", true) -> "WPA"
            capabilities.contains("WEP", true) -> "WEP"
            else -> "OPEN"
        }

    val isOpen: Boolean get() = security == "OPEN"
    val isWep: Boolean get() = security == "WEP"

    val channel: Int
        get() = when (frequency) {
            in 2412..2472 -> (frequency - 2407) / 5
            2484 -> 14
            in 5160..5885 -> (frequency - 5000) / 5
            else -> 0
        }

    val band: String
        get() = when {
            frequency in 2400..2500 -> "2.4GHz"
            frequency in 4900..5900 -> "5GHz"
            frequency >= 5925 -> "6GHz"
            else -> "—"
        }

    val strength: Int
        get() = when {
            level >= -50 -> 4
            level >= -60 -> 3
            level >= -70 -> 2
            level >= -80 -> 1
            else -> 0
        }

    val levelLabel: String
        get() = when (strength) {
            4 -> "ممتازة"
            3 -> "جيدة"
            2 -> "متوسطة"
            1 -> "ضعيفة"
            else -> "سيئة"
        }

    val vendor: String get() = VendorDb.lookup(bssid)
}
