package com.example.androidcontrol.system

import com.example.androidcontrol.root.RootShell

object ThermalInfo {

    data class Zone(val name: String, val celsius: Double)

    // Lê todas as zonas térmicas em uma única chamada de root.
    // Zonas desconectadas aparecem com -127000 e são descartadas.
    fun readZones(): List<Zone> {
        val cmd = "for t in /sys/class/thermal/thermal_zone*; do echo \"\$(cat \$t/type)|\$(cat \$t/temp)\"; done"
        val output = RootShell.run(cmd).output

        return output.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size != 2) return@mapNotNull null
            val milli = parts[1].trim().toLongOrNull() ?: return@mapNotNull null
            if (milli < -50000) return@mapNotNull null
            Zone(parts[0].trim(), milli / 1000.0)
        }
    }
}
