package com.xiaoxlh.imeswich

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import com.xiaoxlh.imeswich.core.AppPreferences
import com.xiaoxlh.imeswich.core.ImeItem
import com.xiaoxlh.imeswich.core.ImeRepository
import com.xiaoxlh.imeswich.ui.i18n.AppLanguage
import com.xiaoxlh.imeswich.ui.i18n.LocalStrings
import com.xiaoxlh.imeswich.ui.i18n.resolveStrings
import com.xiaoxlh.imeswich.ui.navigation.TypingMeansNavHost
import com.xiaoxlh.imeswich.ui.screens.REPO_URL
import com.xiaoxlh.imeswich.ui.theme.TypingMeansTheme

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

            fun refreshState() {
                capabilities = ImeRepository.capabilities(this)
                imes = ImeRepository.collectImes(this)
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        refreshState()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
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
                        onSwitchIme = ::switchIme,
                        onOpenPicker = {
                            if (!ImeRepository.showSystemPicker(this)) {
                                Toast.makeText(this, strings.pickerUnavailable, Toast.LENGTH_LONG).show()
                            }
                        },
                        onCopyCommand = ::copyCommand,
                        onOpenRepo = ::openRepo,
                        onSelectLanguage = ::selectLanguage
                    )
                }
            }
        }
    }
}
