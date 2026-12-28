package com.king.adbtool

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

object CommandRunner {
    suspend fun execute(command: String): String = withContext(Dispatchers.IO) {
        val output = StringBuilder()
        try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val stdOut = BufferedReader(InputStreamReader(process.inputStream))
            val stdErr = BufferedReader(InputStreamReader(process.errorStream))

            stdOut.forEachLine { output.append(it).append("\n") }
            stdErr.forEachLine { output.append("ERR: ").append(it).append("\n") }

            process.waitFor()
        } catch (e: Exception) {
            output.append("Exception: ${e.message}")
        }
        output.toString().ifEmpty { "Command completed (no output)." }
    }
}
