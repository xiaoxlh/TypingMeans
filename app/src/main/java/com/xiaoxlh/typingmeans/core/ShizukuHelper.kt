package com.xiaoxlh.typingmeans.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.xiaoxlh.typingmeans.BuildConfig
import rikka.shizuku.Shizuku
import java.util.concurrent.atomic.AtomicBoolean

object ShizukuHelper {
    const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    const val REQUEST_CODE_PERMISSION = 1001
    private const val BIND_TIMEOUT_MS = 8000L

    private val mainHandler = Handler(Looper.getMainLooper())

    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
        true
    } catch (_: Exception) {
        false
    }

    fun isBinderAlive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Exception) {
        false
    }

    fun hasPermission(): Boolean = try {
        isBinderAlive() &&
            !Shizuku.isPreV11() &&
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) {
        false
    }

    fun requestPermission(requestCode: Int = REQUEST_CODE_PERMISSION): Boolean = try {
        if (!isBinderAlive() || Shizuku.isPreV11()) {
            false
        } else {
            Shizuku.requestPermission(requestCode)
            true
        }
    } catch (_: Exception) {
        false
    }

    fun openShizukuApp(context: Context): Boolean = try {
        val intent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)
        if (intent != null) {
            context.startActivity(intent)
            true
        } else {
            false
        }
    } catch (_: Exception) {
        false
    }

    /**
     * Binds ShizukuGrantService to run "pm grant <pkg> WRITE_SECURE_SETTINGS", unbinds cleanly,
     * and invokes onResult on the main thread after verifying the granted permission state.
     */
    fun grantWriteSecureSettings(context: Context, onResult: (Boolean) -> Unit) {
        val appContext = context.applicationContext
        if (!hasPermission()) {
            mainHandler.post { onResult(false) }
            return
        }

        val finished = AtomicBoolean(false)
        val args = Shizuku.UserServiceArgs(
            ComponentName(appContext.packageName, ShizukuGrantService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("shizuku_grant")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

        lateinit var connection: ServiceConnection
        val timeoutRunnable = Runnable {
            if (finished.compareAndSet(false, true)) {
                safeUnbind(args, connection)
                val granted = ImeRepository.hasWritePermission(appContext)
                onResult(granted)
            }
        }

        fun finish() {
            if (finished.compareAndSet(false, true)) {
                mainHandler.removeCallbacks(timeoutRunnable)
                safeUnbind(args, connection)
                val granted = ImeRepository.hasWritePermission(appContext)
                mainHandler.post { onResult(granted) }
            }
        }

        connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                if (service == null) {
                    finish()
                    return
                }
                Thread {
                    try {
                        val grantService = IShizukuGrantService.Stub.asInterface(service)
                        grantService.grantWriteSecureSettings(appContext.packageName)
                    } catch (_: Exception) {
                    } finally {
                        finish()
                    }
                }.start()
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                finish()
            }
        }

        mainHandler.postDelayed(timeoutRunnable, BIND_TIMEOUT_MS)
        try {
            Shizuku.bindUserService(args, connection)
        } catch (_: Exception) {
            if (finished.compareAndSet(false, true)) {
                mainHandler.removeCallbacks(timeoutRunnable)
                mainHandler.post { onResult(false) }
            }
        }
    }

    private fun safeUnbind(args: Shizuku.UserServiceArgs, connection: ServiceConnection) {
        try {
            Shizuku.unbindUserService(args, connection, true)
        } catch (_: Exception) {
        }
    }
}
