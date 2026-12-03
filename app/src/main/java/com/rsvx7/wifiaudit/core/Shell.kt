package com.rsvx7.wifiaudit.core

import com.rsvx7.wifiaudit.App
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

/** غلاف تنفيذ أوامر الجذر. */
object Shell {

    data class Result(val code: Int, val out: String)

    fun hasRoot(): Boolean = run("id", 5).out.contains("uid=0")

    fun hasAircrack(): Boolean = run("which aircrack-ng", 5).out.trim().isNotEmpty()

    fun workDir(): String {
        val dir = File(App.instance.filesDir, "caps")
        if (!dir.exists()) dir.mkdirs()
        return dir.absolutePath
    }

    /** ينظّف ملفات العمل السابقة دون حذف الالتقاطات. */
    fun prepareDir() {
        val d = File(workDir())
        if (!d.exists()) d.mkdirs()
        d.listFiles { f -> f.name.endsWith(".txt") }?.forEach { runCatching { it.delete() } }
    }

    /** يفعّل وضع المراقبة على أول واجهة لاسلكية ويرجع اسمها، أو null. */
    fun enableMonitor(): String? {
        val iface = detectIface() ?: return null
        run("ip link set $iface down", 8)
        val ok = run("iw dev $iface set type monitor", 8)
        run("ip link set $iface up", 8)
        return if (ok.code == 0) iface else null
    }

    fun disableMonitor() {
        detectIface()?.let {
            run("ip link set $it down", 6)
            run("iw dev $it set type managed", 6)
            run("ip link set $it up", 6)
        }
    }

    private fun detectIface(): String? {
        val r = run("iw dev", 6)
        return Regex("Interface\\s+(\\S+)").find(r.out)?.groupValues?.get(1)
    }

    fun run(cmd: String, timeoutSec: Int = 30): Result {
        return try {
            val pb = ProcessBuilder("su", "-c", cmd)
            pb.redirectErrorStream(true)
            val p = pb.start()
            val reader = BufferedReader(InputStreamReader(p.inputStream))
            val sb = StringBuilder()
            val t = Thread { reader.forEachLine { sb.appendLine(it) } }
            t.isDaemon = true
            t.start()
            val done = p.waitFor(timeoutSec.toLong(), TimeUnit.SECONDS)
            if (!done) {
                p.destroy()
                return Result(-1, sb.toString() + "\n[مهلة]")
            }
            t.join(1500)
            Result(p.exitValue(), sb.toString())
        } catch (e: Exception) {
            Result(-1, e.message ?: "خطأ")
        }
    }
}
