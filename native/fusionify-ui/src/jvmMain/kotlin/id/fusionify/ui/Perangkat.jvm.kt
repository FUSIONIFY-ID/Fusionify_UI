package id.fusionify.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.window.DialogProperties
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val DI_WINDOWS = System.getProperty("os.name").orEmpty().startsWith("Windows")

private fun tanya(vararg perintah: String): String? = runCatching {
    val p = ProcessBuilder(*perintah).redirectErrorStream(true).start()
    if (!p.waitFor(2, TimeUnit.SECONDS)) { p.destroyForcibly(); null } else p.inputStream.bufferedReader().readText().takeIf { p.exitValue() == 0 }
}.getOrNull()

/** Windows: "Efek animasi" di Aksesibilitas (bit 0x02 di byte kelima UserPreferencesMask). */
internal fun animasiWindowsMati(keluaran: String): Boolean {
    val hex = Regex("UserPreferencesMask\\s+REG_BINARY\\s+([0-9A-Fa-f]+)").find(keluaran)?.groupValues?.get(1) ?: return false
    val b = hex.chunked(2).getOrNull(4)?.toIntOrNull(16) ?: return false
    return b and 0x02 == 0
}

private val mintaDiam: Boolean by lazy {
    if (java.awt.GraphicsEnvironment.isHeadless()) false
    else if (DI_WINDOWS) tanya("reg", "query", "HKCU\\Control Panel\\Desktop", "/v", "UserPreferencesMask")?.let(::animasiWindowsMati) == true
    else tanya("gsettings", "get", "org.gnome.desktop.interface", "enable-animations")?.trim() == "false"
}

@Composable
internal actual fun perangkatMintaDiam(): Boolean {
    val diam by produceState(false) { value = withContext(Dispatchers.IO) { mintaDiam } }
    return diam
}

internal actual fun sifatLembar() = DialogProperties(usePlatformDefaultWidth = false)
