package id.fusionify.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.window.DialogProperties
import platform.Foundation.NSNotificationCenter
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIAccessibilityReduceMotionStatusDidChangeNotification
import platform.UIKit.UIUserInterfaceStyle

@Composable
internal actual fun perangkatMintaDiam(): Boolean {
    var diam by remember { mutableStateOf(UIAccessibilityIsReduceMotionEnabled()) }
    DisposableEffect(Unit) {
        val pusat = NSNotificationCenter.defaultCenter
        val p = pusat.addObserverForName(UIAccessibilityReduceMotionStatusDidChangeNotification, null, null) { diam = UIAccessibilityIsReduceMotionEnabled() }
        onDispose { pusat.removeObserver(p) }
    }
    return diam
}

internal actual fun sifatLembar() = DialogProperties(usePlatformDefaultWidth = false, usePlatformInsets = false, useSoftwareKeyboardInset = false)

/**
 * Jam, baterai, dan papan ketik iPhone ikut tema yang dipilih di dalam aplikasi. [gelap] null = ikut sistem.
 * Panggil sekali di akar aplikasi.
 */
@Composable
fun FyTemaPerangkat(gelap: Boolean?) {
    val layar = LocalUIViewController.current
    LaunchedEffect(layar, gelap) {
        // Jendelanya baru ada setelah layarnya dipasang
        while (layar.view.window == null) withFrameNanos { }
        layar.view.window?.overrideUserInterfaceStyle = when (gelap) {
            null -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
            true -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
            false -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
        }
    }
}
