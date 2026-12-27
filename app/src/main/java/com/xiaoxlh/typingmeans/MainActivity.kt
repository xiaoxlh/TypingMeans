package com.xiaoxlh.typingmeans

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.xiaoxlh.typingmeans.core.AppPreferences
import com.xiaoxlh.typingmeans.core.ImeItem
import com.xiaoxlh.typingmeans.core.ImeRepository
import com.xiaoxlh.typingmeans.core.ShizukuHelper
import com.xiaoxlh.typingmeans.ui.i18n.AppLanguage
import com.xiaoxlh.typingmeans.ui.i18n.LocalStrings
import com.xiaoxlh.typingmeans.ui.i18n.resolveStrings
import com.xiaoxlh.typingmeans.ui.navigation.TypingMeansNavHost
import com.xiaoxlh.typingmeans.ui.screens.REPO_URL
import com.xiaoxlh.typingmeans.ui.theme.TypingMeansTheme
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    @Volatile
    private var switchingViaRoot = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val versionLabel = ImeRepository.versionLabel(this)
        val pkgName = packageName

        setContent {
            var language by remember { mutableStateOf(AppPreferences.loadLanguage(this)) }
            val strings = remember(language) { resolveStrings(language) }
            var capabilities by remember { mutableStateOf(ImeRepository.capabilities(this)) }
            var imes by remember { mutableStateOf(ImeRepository.collectImes(this)) }
            var isGrantingViaShizuku by remember { mutableStateOf(false) }

            fun refreshState() {
                capabilities = ImeRepository.capabilities(this)
                imes = ImeRepository.collectImes(this)
            }

            fun runShizukuGrant() {
                if (isGrantingViaShizuku) return
                isGrantingViaShizuku = true
                ShizukuHelper.grantWriteSecureSettings(this) { granted ->
                    isGrantingViaShizuku = false
                    if (isFinishing || isDestroyed) return@grantWriteSecureSettings
                    refreshState()
                    Toast.makeText(
                        this,
                        if (granted) strings.shizukuGrantedToast else strings.shizukuFailedToast,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            fun grantViaShizuku() {
                if (isGrantingViaShizuku) return
                if (!ShizukuHelper.isBinderAlive()) {
                    refreshState()
                    Toast.makeText(this, strings.shizukuFailedToast, Toast.LENGTH_SHORT).show()
                    return
                }
                if (ShizukuHelper.hasPermission()) {
                    runShizukuGrant()
                } else {
                    if (!ShizukuHelper.requestPermission(ShizukuHelper.REQUEST_CODE_PERMISSION)) {
                        Toast.makeText(this, strings.shizukuFailedToast, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, strings) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        refreshState()
                    }
                }
                val binderReceivedListener = Shizuku.OnBinderReceivedListener {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) refreshState()
                    }
                }
                val binderDeadListener = Shizuku.OnBinderDeadListener {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            isGrantingViaShizuku = false
                            refreshState()
                        }
                    }
                }
                val permissionResultListener =
                    Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
                        if (requestCode == ShizukuHelper.REQUEST_CODE_PERMISSION) {
                            runOnUiThread {
                                if (isFinishing || isDestroyed) return@runOnUiThread
                                refreshState()
                                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                                    runShizukuGrant()
                                } else {
                                    Toast.makeText(
                                        this@MainActivity,
                                        strings.shizukuDeniedToast,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }

                lifecycleOwner.lifecycle.addObserver(observer)
                try {
                    Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
                    Shizuku.addBinderDeadListener(binderDeadListener)
                    Shizuku.addRequestPermissionResultListener(permissionResultListener)
                } catch (_: Exception) {
                }

                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    try {
                        Shizuku.removeBinderReceivedListener(binderReceivedListener)
                        Shizuku.removeBinderDeadListener(binderDeadListener)
                        Shizuku.removeRequestPermissionResultListener(permissionResultListener)
                    } catch (_: Exception) {
                    }
                }
            }

            fun switchIme(item: ImeItem) {
                if (ImeRepository.writeSecure(this, item.id)) {
                    Toast.makeText(this, strings.switchedToast(item.label), Toast.LENGTH_SHORT).show()
                    refreshState()
                    return
                }
                if (!ImeRepository.hasSuBinary()) {
                    Toast.makeText(this, strings.needPermissionToast, Toast.LENGTH_SHORT).show()
                    return
                }
                if (switchingViaRoot) return
                switchingViaRoot = true
                Toast.makeText(this, strings.tryingRoot, Toast.LENGTH_SHORT).show()
                Thread {
                    val ok = try {
                        ImeRepository.switchViaRoot(this, item.id)
                    } finally {
                        switchingViaRoot = false
                    }
                    runOnUiThread {
                        if (isFinishing || isDestroyed) return@runOnUiThread
                        if (ok) {
                            Toast.makeText(this, strings.switchedViaRoot, Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, strings.needPermissionToast, Toast.LENGTH_SHORT).show()
                        }
                        refreshState()
                    }
                }.start()
            }

            fun copyCommand(label: String, command: String) {
                try {
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText(label, command))
                        Toast.makeText(this, strings.copiedToast, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, strings.copyFailedToast, Toast.LENGTH_SHORT).show()
                    }
                } catch (_: Exception) {
                    Toast.makeText(this, strings.copyFailedToast, Toast.LENGTH_SHORT).show()
                }
            }

            fun openRepo() {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL))
                    startActivity(intent)
                } catch (_: Exception) {
                    try {
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("repo", REPO_URL))
                        Toast.makeText(this, strings.linkCopiedToast, Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(this, strings.copyFailedToast, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            fun selectLanguage(next: AppLanguage) {
                language = next
                AppPreferences.saveLanguage(this, next)
            }

            CompositionLocalProvider(LocalStrings provides strings) {
                TypingMeansTheme {
                    TypingMeansNavHost(
                        imes = imes,
                        capabilities = capabilities,
                        versionLabel = versionLabel,
                        packageName = pkgName,
                        language = language,
                        isGrantingViaShizuku = isGrantingViaShizuku,
                        onSwitchIme = ::switchIme,
                        onOpenPicker = {
                            if (!ImeRepository.showSystemPicker(this)) {
                                Toast.makeText(this, strings.pickerUnavailable, Toast.LENGTH_LONG).show()
                            }
                        },
                        onGrantViaShizuku = ::grantViaShizuku,
                        onOpenShizuku = { ShizukuHelper.openShizukuApp(this) },
                        onCopyCommand = ::copyCommand,
                        onOpenRepo = ::openRepo,
                        onSelectLanguage = ::selectLanguage
                    )
                }
            }
        }
    }
}
