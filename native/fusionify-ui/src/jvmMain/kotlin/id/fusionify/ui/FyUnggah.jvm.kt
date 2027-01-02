package id.fusionify.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.dragData
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.net.URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

/** File biasa jadi [FyBerkas]. Folder diabaikan. */
fun File.keFyBerkas(): FyBerkas? = if (isFile) FyBerkas(name, length()) { withContext(Dispatchers.IO) { readBytes() } } else null

@Composable
actual fun rememberFyPilihBerkas(jenis: Set<String>, banyak: Boolean, onPilih: (List<FyBerkas>) -> Unit): () -> Unit {
    val kabari by rememberUpdatedState(onPilih)
    return remember(jenis, banyak) {
        {
            val jendela = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow as? Frame
            val d = FileDialog(jendela, "", FileDialog.LOAD).apply {
                isMultipleMode = banyak
                if (jenis.isNotEmpty()) { setFilenameFilter { _, n -> n.substringAfterLast('.', "").lowercase() in jenis }; if ("win" in System.getProperty("os.name").lowercase()) file = jenis.joinToString(";") { "*.$it" } }
                isVisible = true // menunggu sampai ditutup
            }
            val isi = d.files.mapNotNull { it.keFyBerkas() }; if (isi.isNotEmpty()) kabari(isi)
        }
    }
}

internal actual val bisaDiseret = true

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
internal actual fun Modifier.terimaSeretan(aktif: Boolean, onAtas: (Boolean) -> Unit, onJatuh: (List<FyBerkas>) -> Unit): Modifier {
    val atas by rememberUpdatedState(onAtas); val jatuh by rememberUpdatedState(onJatuh); val boleh by rememberUpdatedState(aktif)
    val tujuan = remember {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) = atas(true)
            override fun onExited(event: DragAndDropEvent) = atas(false)
            override fun onEnded(event: DragAndDropEvent) = atas(false)
            override fun onDrop(event: DragAndDropEvent): Boolean {
                atas(false); val d = event.dragData() as? DragData.FilesList ?: return false
                val isi = d.readFiles().mapNotNull { runCatching { File(URI(it)).keFyBerkas() }.getOrNull() }; if (isi.isNotEmpty()) jatuh(isi); return isi.isNotEmpty()
            }
        }
    }
    return dragAndDropTarget({ boleh && it.dragData() is DragData.FilesList }, tujuan)
}

internal actual fun gambarKecil(isi: ByteArray, sisi: Int): ImageBitmap? = runCatching { Image.makeFromEncoded(isi).toComposeImageBitmap().diperkecil(sisi) }.getOrNull()
