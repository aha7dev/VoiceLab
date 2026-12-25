package com.aha7dev.a7voice.root

import java.io.File
import java.util.concurrent.TimeUnit

object RootChecker {
    fun hasRootAccess(): Boolean {
        val paths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su",
            "/debug_ramdisk/su"
        )
        if (paths.none { File(it).exists() }) return false

        return try {
            val process = ProcessBuilder("su", "-c", "id").start()
            val finished = process.waitFor(4, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return false
            }
            val output = process.inputStream.bufferedReader().readText()
            process.exitValue() == 0 && output.contains("uid=0")
        } catch (_: Exception) {
            false
        }
    }

    fun runRootCommand(cmd: String): Boolean {
        return try {
            val process = ProcessBuilder("su", "-c", cmd).start()
            val finished = process.waitFor(4, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                false
            } else {
                process.exitValue() == 0
            }
        } catch (_: Exception) {
            false
        }
    }
}
