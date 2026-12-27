package com.xiaoxlh.typingmeans.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import java.io.File
import java.io.IOException

data class ImeItem(
    val id: String,
    val canonicalId: String,
    val label: String,
    val packageName: String,
    val isActive: Boolean,
    val isEnabled: Boolean
)

data class DeviceCapabilities(
    val hasWritePermission: Boolean = false,
    val hasRoot: Boolean = false,
    val isWifiConnected: Boolean = false,
    val shizukuInstalled: Boolean = false,
    val shizukuRunning: Boolean = false,
    val shizukuAuthorized: Boolean = false
)

enum class SwitchOutcome {
    SUCCESS_SECURE,
    SUCCESS_ROOT,
    NEEDS_PERMISSION
}

object ImeRepository {
    const val KEY_DEFAULT = "default_input_method"
    const val KEY_ENABLED = "enabled_input_methods"
    const val PERM_WRITE_SECURE_SETTINGS = "android.permission.WRITE_SECURE_SETTINGS"
    const val SHELL_GRANT_CMD =
        "pm grant com.xiaoxlh.typingmeans $PERM_WRITE_SECURE_SETTINGS"
    const val ADB_GRANT_CMD = "adb shell $SHELL_GRANT_CMD"

    private const val PERM_BIND_INPUT_METHOD = "android.permission.BIND_INPUT_METHOD"
    private const val ROOT_TIMEOUT_MS = 5000L
    private const val ROOT_POLL_MS = 50L

    private val SU_PATHS = arrayOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/data/adb/ksu/bin/su",
        "/data/adb/ap/bin/su"
    )

    fun capabilities(context: Context): DeviceCapabilities {
        val shizukuRunning = ShizukuHelper.isBinderAlive()
        return DeviceCapabilities(
            hasWritePermission = hasWritePermission(context),
            hasRoot = hasSuBinary(),
            isWifiConnected = isWifiConnected(context),
            shizukuInstalled = ShizukuHelper.isInstalled(context),
            shizukuRunning = shizukuRunning,
            shizukuAuthorized = shizukuRunning && ShizukuHelper.hasPermission()
        )
    }

    fun hasWritePermission(context: Context): Boolean = try {
        context.checkSelfPermission(PERM_WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) {
        false
    }

    fun hasSuBinary(): Boolean = SU_PATHS.any { path ->
        try {
            File(path).exists()
        } catch (_: Exception) {
            false
        }
    }

    fun isWifiConnected(context: Context): Boolean = try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = cm?.activeNetwork
        val caps = if (network != null) cm.getNetworkCapabilities(network) else null
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    } catch (_: Exception) {
        false
    }

    fun versionLabel(context: Context): String = try {
        val pi = context.packageManager.getPackageInfo(context.packageName, 0)
        val code = if (Build.VERSION.SDK_INT >= 28) {
            pi.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pi.versionCode.toLong()
        }
        "${pi.versionName} ($code)"
    } catch (_: Exception) {
        "?"
    }

    fun secureString(context: Context, key: String): String? = try {
        Settings.Secure.getString(context.contentResolver, key)
    } catch (_: Exception) {
        null
    }

    fun currentDefaultImeId(context: Context): String? = secureString(context, KEY_DEFAULT)

    fun enabledEntries(context: Context): List<String> {
        val raw = secureString(context, KEY_ENABLED)
        val parsed = ImeCanonicalizer.parseEnabledEntries(raw)
        if (parsed.isNotEmpty()) return parsed
        return try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.enabledInputMethodList?.map { it.id }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun collectImes(context: Context): List<ImeItem> {
        val pm = context.packageManager
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager

        val immEntries = try {
            imm?.inputMethodList?.map { imi ->
                val label = try {
                    imi.loadLabel(pm).toString()
                } catch (_: Exception) {
                    imi.packageName
                }
                ImeDescriptor(id = imi.id, label = label)
            }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        val serviceEntries = try {
            val intent = Intent("android.view.InputMethod")
            @Suppress("DEPRECATION")
            val ris = pm.queryIntentServices(intent, PackageManager.GET_META_DATA)
            ris.mapNotNull { ri ->
                val si = ri.serviceInfo ?: return@mapNotNull null
                if (si.permission != PERM_BIND_INPUT_METHOD) return@mapNotNull null
                val id = "${si.packageName}/${si.name}"
                val label = try {
                    si.loadLabel(pm).toString()
                } catch (_: Exception) {
                    si.packageName
                }
                ImeDescriptor(id = id, label = label)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val deduped = ImeCanonicalizer.deduplicateImes(immEntries, serviceEntries)
        val activeCanonical = ImeCanonicalizer.canonicalImeId(currentDefaultImeId(context))
        val enabledCanonical = ImeCanonicalizer.extractCanonicalEnabledIds(enabledEntries(context))

        return deduped.map { d ->
            ImeItem(
                id = d.id,
                canonicalId = d.canonicalId,
                label = d.label,
                packageName = ImeCanonicalizer.shortPackageName(d.canonicalId),
                isActive = d.canonicalId.isNotEmpty() && d.canonicalId == activeCanonical,
                isEnabled = d.canonicalId in enabledCanonical
            )
        }
    }

    fun writeSecure(context: Context, id: String): Boolean {
        val cr = context.contentResolver
        val targetCanonical = ImeCanonicalizer.canonicalImeId(id)
        if (targetCanonical.isEmpty()) return false
        return try {
            val entries = enabledEntries(context)
            if (targetCanonical !in ImeCanonicalizer.extractCanonicalEnabledIds(entries)) {
                Settings.Secure.putString(
                    cr,
                    KEY_ENABLED,
                    ImeCanonicalizer.buildEnabledValue(entries, id)
                )
            }
            Settings.Secure.putString(cr, KEY_DEFAULT, id)
            setInputMethodCompat(context, id)
            targetCanonical == ImeCanonicalizer.canonicalImeId(currentDefaultImeId(context))
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("deprecation")
    private fun setInputMethodCompat(context: Context, id: String) {
        try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.setInputMethod(null, id)
        } catch (_: Exception) {
        }
    }

    fun switchViaRoot(context: Context, id: String): Boolean {
        val targetCanonical = ImeCanonicalizer.canonicalImeId(id)
        if (targetCanonical.isEmpty()) return false
        val entries = enabledEntries(context)
        val cmd = buildString {
            if (targetCanonical !in ImeCanonicalizer.extractCanonicalEnabledIds(entries)) {
                append("settings put secure ")
                append(KEY_ENABLED)
                append(' ')
                append(ImeCanonicalizer.shellQuote(ImeCanonicalizer.buildEnabledValue(entries, id)))
                append("; ")
            }
            append("settings put secure ")
            append(KEY_DEFAULT)
            append(' ')
            append(ImeCanonicalizer.shellQuote(id))
        }

        var process: Process? = null
        return try {
            process = ProcessBuilder("su", "-c", cmd)
                .redirectErrorStream(true)
                .start()
            val input = process.inputStream
            val drainer = Thread {
                val buf = ByteArray(512)
                try {
                    while (input.read(buf) != -1) {
                        // discard output to prevent pipe deadlock
                    }
                } catch (_: IOException) {
                }
            }.apply {
                isDaemon = true
                start()
            }

            val deadline = System.currentTimeMillis() + ROOT_TIMEOUT_MS
            while (true) {
                try {
                    process.exitValue()
                    break
                } catch (_: IllegalThreadStateException) {
                    if (System.currentTimeMillis() >= deadline) {
                        process.destroy()
                        return false
                    }
                    try {
                        Thread.sleep(ROOT_POLL_MS)
                    } catch (_: InterruptedException) {
                        Thread.currentThread().interrupt()
                        process.destroy()
                        return false
                    }
                }
            }
            drainer.join(200)
            targetCanonical == ImeCanonicalizer.canonicalImeId(currentDefaultImeId(context))
        } catch (_: Exception) {
            false
        } finally {
            try {
                process?.destroy()
            } catch (_: Exception) {
            }
        }
    }

    fun showSystemPicker(context: Context): Boolean = try {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        if (imm != null) {
            imm.showInputMethodPicker()
            true
        } else {
            false
        }
    } catch (_: Exception) {
        false
    }
}
