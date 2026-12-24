package com.example.androidcontrol.root

import java.io.BufferedReader
import java.io.InputStreamReader

data class ShellResult(val exitCode: Int, val output: String)

object RootShell {

    // Executa um comando como root (via su). Não chamar na thread principal.
    fun run(command: String): ShellResult {
        return try {
            val process = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val code = process.waitFor()
            ShellResult(code, output.trim())
        } catch (e: Exception) {
            ShellResult(-1, e.message ?: "erro desconhecido")
        }
    }

    fun isRootAvailable(): Boolean = run("id -u").output == "0"
}
