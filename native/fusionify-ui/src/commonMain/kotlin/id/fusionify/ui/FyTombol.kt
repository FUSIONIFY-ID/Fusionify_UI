package id.fusionify.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class FyRupa { Utama, Garis, Bahaya }

/** Cincin fokus untuk papan ketik dan remote. Tidak muncul kalau fokusnya datang dari klik tetikus atau sentuhan. [jarak] negatif = digambar di dalam, untuk tombol yang mepet tepi. */
@Composable
internal fun Modifier.fyFokus(sumber: MutableInteractionSource, sudut: Dp, jarak: Dp = 4.dp): Modifier {
    val fokus by sumber.collectIsFocusedAsState(); val biru = FyTema.warna.blueLight
    var ditunjuk by remember { mutableStateOf(false) }
    LaunchedEffect(fokus) { if (!fokus) ditunjuk = false }
    return onPreviewKeyEvent { ditunjuk = false; false }
        .pointerInput(Unit) { awaitPointerEventScope { while (true) if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) ditunjuk = true } }
        .drawWithContent {
            drawContent()
            if (fokus && !ditunjuk) { val j = jarak.toPx(); drawRoundRect(biru, Offset(-j, -j), Size(size.width + 2 * j, size.height + 2 * j), sudutPx(sudut + jarak.coerceAtLeast(0.dp)), style = Stroke(3.dp.toPx())) }
        }
}

/**
 * Proses yang dijalankan dari sebuah tombol: tombolnya menempel rata, segel menghitung, titik datang lalu mengantar hasilnya.
 *
 * ```
 * val simpan = rememberFyKerja()
 * FyTombol("Simpan", kerja = simpan, onClick = { scope.launch { try { simpan.jalankan { maju -> ... } } catch (e: Exception) { pesan = "..." } } })
 * ```
 */
@Stable
class FyKerja internal constructor(private val titik: FyTitik?, private val getar: HapticFeedback? = null) {
    var sibuk by mutableStateOf(false); private set
    internal var kelopak by mutableIntStateOf(0)
    internal val sasaran = FySasaran().apply { diSegel = true }

    /**
     * Jalankan [tugas]. `maju(3, 8)` = langkah 3 dari 8; kalau lamanya tidak diketahui, jangan dipanggil.
     * [hasil] = tempat titik mendarat setelah berhasil. Galat diteruskan, jadi tangkap dan tulis pesannya. Panggilan saat masih sibuk diabaikan (null).
     */
    suspend fun <T> jalankan(hasil: FySasaran? = null, tugas: suspend (maju: (Int, Int) -> Unit) -> T): T? {
        if (sibuk) return null
        sibuk = true; kelopak = 0
        var pasti = false; var gagal = false
        try {
            return coroutineScope {
                val putar = launch { while (isActive) { delay(110); if (!pasti) kelopak = (kelopak + 1) % 13 } }
                titik?.bekerja(sasaran)
                // Segelnya baru ada setelah tombol digambar ulang
                launch { repeat(2) { withFrameNanos { } }; titik?.ke(sasaran) }
                try {
                    val h = tugas { n, dari -> pasti = true; kelopak = fyKelopak(n, dari) }
                    putar.cancel(); kelopak = 12; getar?.performHapticFeedback(HapticFeedbackType.Confirm); delay(180)
                    if (hasil != null && titik != null) { titik.ke(hasil); delay(620) }
                    h
                } finally { putar.cancel() }
            }
        } catch (e: CancellationException) { throw e } catch (e: Throwable) { gagal = true; getar?.performHapticFeedback(HapticFeedbackType.Reject); throw e } finally { sibuk = false; titik?.selesai(gagal) }
    }
}

@Composable
fun rememberFyKerja(): FyKerja { val t = LocalFyTitik.current; val g = LocalHapticFeedback.current; return remember(t, g) { FyKerja(t, g) } }

@Composable
private fun warnaRupa(rupa: FyRupa): Pair<Color, Color> = FyTema.warna.let { w -> when (rupa) { FyRupa.Utama -> w.blue to w.onDark; FyRupa.Garis -> w.card to w.ink; FyRupa.Bahaya -> w.dangerFill to w.onDark } }

@Composable
fun FyTombol(
    teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, rupa: FyRupa = FyRupa.Utama, ikon: FyGambar? = null,
    aktif: Boolean = true, kecil: Boolean = false, kerja: FyKerja? = null,
) {
    val (latar, isi) = warnaRupa(rupa)
    val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState()
    val sibuk = kerja?.sibuk == true; val sedang = FyTema.bahasa.sedangBekerja
    val tekan by tinggiStiker(sumber, ditekan || sibuk, aktif)
    Row(
        modifier.alpha(if (aktif) 1f else 0.5f)
            .clickable(sumber, null, enabled = aktif && !sibuk, role = Role.Button, onClick = onClick).tangan(aktif && !sibuk)
            .then(if (sibuk) Modifier.semantics { stateDescription = sedang } else Modifier)
            .fyFokus(sumber, 99.dp).fyStiker(latar, 99.dp, 4.dp) { tekan }
            .defaultMinSize(minHeight = if (kecil) 44.dp else 52.dp).padding(horizontal = if (kecil) 16.dp else 22.dp, vertical = 8.dp),
        Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalFyWarnaIsi provides isi) {
            if (sibuk) FySegelHitung(kerja.kelopak, ukuran = 24.dp, isi = isi, kosong = isi.copy(alpha = 0.35f), tengah = latar, modifier = Modifier.fySasaran(kerja.sasaran))
            else if (ikon != null) Box(if (kerja != null) Modifier.fySasaran(kerja.sasaran) else Modifier) { FyIkon(ikon, ukuran = 22.dp) }
            FyTeks(teks, gaya = if (kecil) FyTema.teks.kecil.copy(fontWeight = FyTema.teks.tebal.fontWeight) else FyTema.teks.tebal, rata = TextAlign.Center)
        }
    }
}

/** Tombol bulat berisi ikon saja. [terisi] = ikon terisi, misalnya hati yang sudah disukai. [ket] wajib karena tidak ada teksnya. */
@Composable
fun FyTombolIkon(ikon: FyGambar, ket: String, onClick: () -> Unit, modifier: Modifier = Modifier, warna: Color = Color.Unspecified, terisi: Boolean = false, aktif: Boolean = true) {
    val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState(); val disorot by sumber.collectIsHoveredAsState()
    val latar = FyTema.warna.surface2
    Box(modifier.size(48.dp).alpha(if (aktif) 1f else 0.35f).clickable(sumber, null, aktif, role = Role.Button, onClick = onClick).tangan(aktif).semantics { contentDescription = ket }.fyFokus(sumber, 99.dp)
        .drawWithContent { if (ditekan || disorot) drawCircle(latar); drawContent() }, Alignment.Center) { FyIkon(ikon, warna = warna, terisi = terisi); FyPetunjuk(ket, sumber) }
}

/** Aksi utama layar, melayang di kanan bawah. Satu per layar. */
@Composable
fun FyFab(teks: String, ikon: FyGambar, onClick: () -> Unit, modifier: Modifier = Modifier, kerja: FyKerja? = null, lebar: Boolean = true) {
    val w = FyTema.warna; val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState(); val sibuk = kerja?.sibuk == true; val sedang = FyTema.bahasa.sedangBekerja
    val tekan by tinggiStiker(sumber, ditekan || sibuk)
    Row(
        modifier.clickable(sumber, null, enabled = !sibuk, role = Role.Button, onClick = onClick).tangan(!sibuk)
            .semantics { if (!lebar) contentDescription = teks; if (sibuk) stateDescription = sedang }
            .fyFokus(sumber, 22.dp).fyStiker(w.blue, 22.dp, 5.dp) { tekan }.defaultMinSize(60.dp, 60.dp).padding(horizontal = 18.dp),
        Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalFyWarnaIsi provides w.onDark) {
            Box(if (kerja != null) Modifier.fySasaran(kerja.sasaran) else Modifier) {
                if (sibuk) FySegelHitung(kerja.kelopak, ukuran = 26.dp, isi = w.onDark, kosong = w.onDark.copy(alpha = 0.35f), tengah = w.blue) else FyIkon(ikon, ukuran = 26.dp)
            }
            if (lebar) FyTeks(teks, gaya = FyTema.teks.tebal)
        }
    }
}
