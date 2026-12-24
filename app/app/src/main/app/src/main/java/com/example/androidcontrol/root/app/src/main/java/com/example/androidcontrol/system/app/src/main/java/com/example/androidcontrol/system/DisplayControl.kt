package com.example.androidcontrol.system

import com.example.androidcontrol.root.RootShell

object DisplayControl {

    // Valores de fábrica medidos no seu aparelho pelo Shizuku.
    private const val DEFAULT_PEAK = 120
    private const val DEFAULT_MIN = 60

    fun currentPeak(): String =
        RootShell.run("settings get system peak_refresh_rate").output

    // Trava a taxa em um valor fixo: mínimo e máximo iguais.
    fun setRefreshRate(hz: Int): String {
        val peak = RootShell.run("settings put system peak_refresh_rate $hz")
        val min = RootShell.run("settings put system min_refresh_rate $hz")
        return if (peak.exitCode == 0 && min.exitCode == 0) {
            "Taxa definida em $hz Hz"
        } else {
            "Falha ao definir $hz Hz: ${peak.output} ${min.output}"
        }
    }

    fun restoreDefault(): String {
        val peak = RootShell.run("settings put system peak_refresh_rate $DEFAULT_PEAK")
        val min = RootShell.run("settings put system min_refresh_rate $DEFAULT_MIN")
        return if (peak.exitCode == 0 && min.exitCode == 0) {
            "Restaurado: máximo $DEFAULT_PEAK Hz, mínimo $DEFAULT_MIN Hz"
        } else {
            "Falha ao restaurar: ${peak.output} ${min.output}"
        }
    }
}
