package id.fusionify.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.nio.ByteBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Hasil pemilih Android jadi [FyBerkas]. Nama dan ukurannya ditanyakan ke aplikasi asalnya. */
fun Uri.keFyBerkas(konteks: Context): FyBerkas? {
    val isi = konteks.applicationContext.contentResolver; var nama: String? = null; var ukuran = -1L
    runCatching { isi.query(this, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c -> if (c.moveToFirst()) { nama = c.getString(0); if (!c.isNull(1)) ukuran = c.getLong(1) } } }
    if (ukuran < 0) ukuran = runCatching { isi.openAssetFileDescriptor(this, "r")?.use { it.length } }.getOrNull()?.takeIf { it >= 0 } ?: return null
    // Foto dari galeri sering tanpa akhiran, jadi ditambahkan dari jenisnya
    var n = nama ?: lastPathSegment?.substringAfterLast('/') ?: "file"
    if ('.' !in n) isi.getType(this)?.let(MimeTypeMap.getSingleton()::getExtensionFromMimeType)?.let { n = "$n.$it" }
    return FyBerkas(n, ukuran) { withContext(Dispatchers.IO) { isi.openInputStream(this@keFyBerkas)?.use { it.readBytes() } ?: error("file sudah tidak ada") } }
}

@Composable
actual fun rememberFyPilihBerkas(jenis: Set<String>, banyak: Boolean, onPilih: (List<FyBerkas>) -> Unit): () -> Unit {
    val konteks = LocalContext.current; val kabari by rememberUpdatedState(onPilih)
    fun terima(u: List<Uri>) { val isi = u.mapNotNull { it.keFyBerkas(konteks) }; if (isi.isNotEmpty()) kabari(isi) }
    val satu = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { terima(listOfNotNull(it)) }
    val semua = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { terima(it) }
    val foto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { terima(listOfNotNull(it)) }
    val fotoFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { terima(it) }
    return remember(jenis, banyak) {
        {
            if (jenis.isNotEmpty() && FyBerkas.GAMBAR.containsAll(jenis)) PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly).let { if (banyak) fotoFoto.launch(it) else foto.launch(it) }
            else { val m = jenis.mapNotNull { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) }.distinct().ifEmpty { listOf("*/*") }.toTypedArray(); if (banyak) semua.launch(m) else satu.launch(m) }
        }
    }
}

internal actual val bisaDiseret = false
@Composable
internal actual fun Modifier.terimaSeretan(aktif: Boolean, onAtas: (Boolean) -> Unit, onJatuh: (List<FyBerkas>) -> Unit): Modifier = this

internal actual fun gambarKecil(isi: ByteArray, sisi: Int): ImageBitmap? = runCatching {
    if (Build.VERSION.SDK_INT >= 28) ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(isi))) { d, info, _ ->
        d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE; d.setTargetSampleSize((minOf(info.size.width, info.size.height) / sisi).coerceAtLeast(1))
    }.asImageBitmap()
    else { val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }; BitmapFactory.decodeByteArray(isi, 0, isi.size, o); BitmapFactory.decodeByteArray(isi, 0, isi.size, BitmapFactory.Options().apply { inSampleSize = (minOf(o.outWidth, o.outHeight) / sisi).coerceAtLeast(1) })?.asImageBitmap() }
}.getOrNull()
