package id.fusionify.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfURL
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerConfigurationAssetRepresentationModeCompatible
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
private fun NSData.keByte(): ByteArray { val n = length.toInt(); val b = ByteArray(n); if (n > 0) b.usePinned { memcpy(it.addressOf(0), bytes, length) }; return b }

@OptIn(ExperimentalForeignApi::class)
private fun NSURL.keFyBerkas(nama: String = lastPathComponent ?: "file"): FyBerkas? {
    val jalur = path ?: return null; val ukuran = (NSFileManager.defaultManager.attributesOfItemAtPath(jalur, null)?.get(NSFileSize) as? NSNumber)?.longLongValue ?: return null
    return FyBerkas(nama, ukuran) { withContext(Dispatchers.Default) { NSData.dataWithContentsOfURL(this@keFyBerkas)?.keByte() ?: error("file sudah tidak ada") } }
}

/** iOS hanya menyimpan delegate sebagai referensi lemah, jadi objek ini dipegang oleh `remember`. */
private class Penerima(val kabari: (List<FyBerkas>) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol, PHPickerViewControllerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) { val isi = didPickDocumentsAtURLs.mapNotNull { (it as? NSURL)?.keFyBerkas() }; if (isi.isNotEmpty()) kabari(isi) }

    @OptIn(ExperimentalForeignApi::class)
    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, null)
        val hasil = didFinishPicking.filterIsInstance<PHPickerResult>(); val isi = arrayOfNulls<FyBerkas>(hasil.size); var sisa = hasil.size
        hasil.forEachIndexed { i, h ->
            h.itemProvider.loadFileRepresentationForTypeIdentifier(UTTypeImage.identifier) { url, _ ->
                // File dari iOS dihapus begitu fungsi ini selesai, jadi disalin dulu
                val salin = url?.let { u -> NSURL.fileURLWithPath(NSTemporaryDirectory() + NSUUID().UUIDString + "-" + u.lastPathComponent).takeIf { NSFileManager.defaultManager.copyItemAtURL(u, it, null) }?.keFyBerkas(u.lastPathComponent ?: "foto.jpg") }
                dispatch_async(dispatch_get_main_queue()) { isi[i] = salin; if (--sisa == 0) isi.filterNotNull().let { if (it.isNotEmpty()) kabari(it) } }
            }
        }
    }
}

@Composable
actual fun rememberFyPilihBerkas(jenis: Set<String>, banyak: Boolean, onPilih: (List<FyBerkas>) -> Unit): () -> Unit {
    val layar = LocalUIViewController.current; val kabari by rememberUpdatedState(onPilih); val penerima = remember { Penerima { kabari(it) } }
    return remember(layar, jenis, banyak) {
        {
            val p: UIViewController = if (jenis.isNotEmpty() && FyBerkas.GAMBAR.containsAll(jenis)) PHPickerViewController(PHPickerConfiguration().apply {
                selectionLimit = if (banyak) 0 else 1; filter = PHPickerFilter.imagesFilter; preferredAssetRepresentationMode = PHPickerConfigurationAssetRepresentationModeCompatible
            }).apply { delegate = penerima }
            else UIDocumentPickerViewController(forOpeningContentTypes = jenis.mapNotNull { UTType.typeWithFilenameExtension(it) }.ifEmpty { listOf(UTTypeItem) }, asCopy = true).apply { allowsMultipleSelection = banyak; delegate = penerima }
            layar.presentViewController(p, true, null)
        }
    }
}

internal actual val bisaDiseret = false
@Composable
internal actual fun Modifier.terimaSeretan(aktif: Boolean, onAtas: (Boolean) -> Unit, onJatuh: (List<FyBerkas>) -> Unit): Modifier = this

/** Lewat UIImage, bukan langsung Skia: foto HEIC hanya bisa dibaca iOS, dan arah kameranya ikut dibetulkan. */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal actual fun gambarKecil(isi: ByteArray, sisi: Int): ImageBitmap? = runCatching {
    val g = UIImage(data = isi.usePinned { NSData.create(bytes = it.addressOf(0), length = isi.size.toULong()) }); val (l, t) = g.size.useContents { width to height }; val k = sisi / minOf(l, t)
    val kecil = if (k < 1) g.imageByPreparingThumbnailOfSize(CGSizeMake(l * k, t * k)) ?: g else g
    Image.makeFromEncoded(UIImagePNGRepresentation(kecil)!!.keByte()).toComposeImageBitmap()
}.getOrNull()
