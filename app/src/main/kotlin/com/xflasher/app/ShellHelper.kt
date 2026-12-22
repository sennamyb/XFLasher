package com.xflasher.app

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

object ShellHelper {

    private val suCandidates = listOf(
        "/data/adb/ksu/bin/su",
        "/data/adb/magisk/su",
        "/debug_ramdisk/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "su"
    )

    private var cachedSu: String? = null

    private fun findSuBinary(): String {
        cachedSu?.let { return it }
        for (candidate in suCandidates) {
            try {
                if (candidate == "su") {
                    val p = ProcessBuilder("sh", "-c", "command -v su").start()
                    val out = p.inputStream.bufferedReader().readText().trim()
                    p.waitFor()
                    if (out.isNotEmpty()) {
                        cachedSu = out
                        return out
                    }
                } else {
                    val f = File(candidate)
                    if (f.exists() && f.canExecute()) {
                        cachedSu = candidate
                        return candidate
                    }
                }
            } catch (_: Exception) {
            }
        }
        return "su"
    }

    private fun buildEnvPrefix(): String {
        return "export PATH=/data/adb/ksu/bin:/data/adb/magisk:/debug_ramdisk:/system/bin:/system/xbin:/vendor/bin:\$PATH; "
    }

    fun isRootAvailable(): Boolean {
        return try {
            val su = findSuBinary()
            val process = ProcessBuilder(su, "-c", "id")
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).readText()
            process.waitFor()
            output.contains("uid=0")
        } catch (e: Exception) {
            false
        }
    }

    fun runAsRoot(command: String): Pair<Int, String> {
        return try {
            val su = findSuBinary()
            val fullCmd = buildEnvPrefix() + command
            val process = ProcessBuilder(su, "-c", fullCmd)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().use { it.readText() }
            val exitCode = process.waitFor()
            Pair(exitCode, output)
        } catch (e: Exception) {
            Pair(-1, "Error: ${e.message}")
        }
    }

    fun runAsRootStreaming(command: String, onLine: (String) -> Unit): Pair<Int, String> {
        return try {
            val su = findSuBinary()
            val fullCmd = buildEnvPrefix() + command
            val process = ProcessBuilder(su, "-c", fullCmd)
                .redirectErrorStream(true)
                .start()

            val fullOutput = StringBuilder()
            process.inputStream.bufferedReader().use { reader ->
                var line: String?
                while (true) {
                    line = reader.readLine() ?: break
                    fullOutput.append(line).append("\n")
                    onLine(line)
                }
            }
            val exitCode = process.waitFor()
            Pair(exitCode, fullOutput.toString())
        } catch (e: Exception) {
            val err = "Error: ${e.message}"
            onLine(err)
            Pair(-1, err)
        }
    }

    fun getSlotSuffix(): String {
        val (_, out) = runAsRoot("getprop ro.boot.slot_suffix")
        return out.trim()
    }

    fun getPartitionDir(): String {
        val candidates = listOf(
            "/dev/block/by-name",
            "/dev/block/bootdevice/by-name",
            "/dev/block/platform/bootdevice/by-name",
            "/dev/block/platform/soc/by-name"
        )
        for (dir in candidates) {
            val (code, _) = runAsRoot("[ -d $dir ] && echo ok")
            if (code == 0) return dir
        }
        return "/dev/block/by-name"
    }
}