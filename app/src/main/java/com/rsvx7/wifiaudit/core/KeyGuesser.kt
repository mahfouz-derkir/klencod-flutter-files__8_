package com.rsvx7.wifiaudit.core

import com.rsvx7.wifiaudit.data.GuessSource
import com.rsvx7.wifiaudit.data.KeyCandidate
import com.rsvx7.wifiaudit.data.WifiNetwork

/**
 * يبني قاموس مرشّحين من أنماط شائعة حول SSID والمصنّع.
 * كل الأنماط مُستنتَجة من خبرة ميدانية — لا اتصال شبكي.
 */
object KeyGuesser {

    private val common = listOf(
        "password", "12345678", "123456789", "1234567890",
        "admin123", "welcome1", "qwerty123", "wifi1234",
        "00000000", "11111111", "12341234", "abcdefgh"
    )

    private val vendorDefaults = mapOf(
        "TP-Link" to listOf("admin", "admin123", "tplink123", "TP-LINK"),
        "D-Link" to listOf("admin", "dlink", "D-Link"),
        "Netgear" to listOf("admin", "netgear", "NETGEAR"),
        "Cisco" to listOf("cisco", "Cisco123", "admin"),
        "Cisco-Linksys" to listOf("admin", "linksys"),
        "Ubiquiti" to listOf("ubnt", "ubiquiti"),
        "ASUS" to listOf("admin", "asus"),
        "Belkin" to listOf("admin", "belkin"),
        "Routerboard" to listOf("admin", "mikrotik")
    )

    fun build(net: WifiNetwork): List<KeyCandidate> {
        val out = LinkedHashMap<String, KeyCandidate>()
        val ssid = net.ssid
        val clean = ssid.replace(Regex("[^\\p{L}\\p{N}]"), "")

        fun add(v: String, src: GuessSource, score: Int) {
            val t = v.trim()
            if (t.length < 8 || t.length > 63) return
            if (!out.containsKey(t)) out[t] = KeyCandidate(t, src, score)
        }

        // مشتقات مباشرة من الاسم
        add(ssid, GuessSource.SSID_VARIANT, 92)
        add(clean, GuessSource.SSID_VARIANT, 88)
        add(ssid.lowercase(), GuessSource.SSID_VARIANT, 85)
        add(ssid.uppercase(), GuessSource.SSID_VARIANT, 80)
        add("$ssid$ssid", GuessSource.SSID_VARIANT, 70)
        add("$clean" + "123", GuessSource.SSID_VARIANT, 68)
        add(ssid + "1234", GuessSource.SSID_VARIANT, 66)

        // الأرقام داخل الاسم (أنماط راوترات افتراضية)
        Regex("\\d{8,}").findAll(ssid).forEach {
            add(it.value, GuessSource.SSID_DIGITS, 90)
        }
        Regex("\\d{4,}").findAll(ssid).forEach {
            add(it.value + it.value, GuessSource.SSID_DIGITS, 60)
        }

        // أنماط رقم هاتف
        Regex("\\d{9,11}").findAll(clean).forEach {
            add(it.value, GuessSource.PHONE_FORMAT, 64)
        }

        // افتراضيات المصنّع
        vendorDefaults[net.vendor]?.forEachIndexed { i, v ->
            add(v, GuessSource.VENDOR_DEFAULT, 55 - i)
        }

        // قائمة شائعة
        common.forEachIndexed { i, v -> add(v, GuessSource.COMMON, 40 - i) }

        return out.values.sortedByDescending { it.score }.take(60)
    }
}
