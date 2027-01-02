package id.fusionify.contoh

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import id.fusionify.ui.FyTemaPerangkat
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIViewController

/** Dipanggil dari Swift (contoh-ios). --layar=0..4 dan --gelap = keadaan awal, dipakai uji di simulator. */
fun pengendaliContoh(): UIViewController {
    val arg = NSProcessInfo.processInfo.arguments.map { it.toString() }
    val layar = arg.firstOrNull { it.startsWith("--layar=") }?.substringAfter('=')?.toIntOrNull() ?: 0
    return ComposeUIViewController {
        val k = rememberSaveable(saver = KendaliContoh.Penyimpan) { KendaliContoh(layar, if ("--gelap" in arg) 2 else 0) }
        FyTemaPerangkat(when (k.tema) { 1 -> false; 2 -> true; else -> null })
        Box(Modifier.onPreviewKeyEvent(k::tombol)) { AplikasiContoh(kendali = k) }
    }
}
