package com.xiaoxlh.typingmeans.core

import java.io.IOException
import kotlin.system.exitProcess

/**
 * Privileged Shizuku UserService that runs under shell/root uid to grant
 * WRITE_SECURE_SETTINGS back to TypingMeans without a computer.
 */
class ShizukuGrantService() : IShizukuGrantService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun grantWriteSecureSettings(packageName: String?): Boolean {
        if (packageName != ALLOWED_PACKAGE) return false
        var process: Process? = null
        return try {
            process = ProcessBuilder(
                "pm",
                "grant",
                packageName,
                ImeRepository.PERM_WRITE_SECURE_SETTINGS
            )
                .redirectErrorStream(true)
                .start()
            val input = process.inputStream
            val drainer = Thread {
                val buf = ByteArray(512)
                try {
                    while (input.read(buf) != -1) {
                        // discard output to prevent pipe buffer deadlock
                    }
                } catch (_: IOException) {
                }
            }.apply {
                isDaemon = true
                start()
            }

            val deadline = System.currentTimeMillis() + TIMEOUT_MS
            var exitCode: Int
            while (true) {
                try {
                    exitCode = process.exitValue()
                    break
                } catch (_: IllegalThreadStateException) {
                    if (System.currentTimeMillis() >= deadline) {
                        process.destroy()
                        return false
                    }
                    try {
                        Thread.sleep(POLL_MS)
                    } catch (_: InterruptedException) {
                        Thread.currentThread().interrupt()
                        process.destroy()
                        return false
                    }
                }
            }
            drainer.join(200)
            exitCode == 0
        } catch (_: Exception) {
            false
        } finally {
            try {
                process?.destroy()
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        private const val ALLOWED_PACKAGE = "com.xiaoxlh.typingmeans"
        private const val TIMEOUT_MS = 5000L
        private const val POLL_MS = 50L
    }
}
