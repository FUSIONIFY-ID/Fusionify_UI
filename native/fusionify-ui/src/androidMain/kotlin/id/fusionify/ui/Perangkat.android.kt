package id.fusionify.ui

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties

@Composable
internal actual fun perangkatMintaDiam(): Boolean {
    val isi = LocalContext.current.contentResolver
    return remember(isi) { Settings.Global.getFloat(isi, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}

internal actual fun sifatLembar() = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
