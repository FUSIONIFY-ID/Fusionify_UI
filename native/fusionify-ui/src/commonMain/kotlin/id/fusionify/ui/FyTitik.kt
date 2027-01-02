package id.fusionify.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Tempat yang bisa didatangi titik. Pasang dengan [fySasaran] di elemen yang dituju. */
@Stable
class FySasaran {
    internal var koordinat: LayoutCoordinates? by mutableStateOf(null, neverEqualPolicy())
    internal var diSegel = false
}

fun Modifier.fySasaran(sasaran: FySasaran): Modifier = onGloballyPositioned { sasaran.koordinat = it }

/**
 * Titik: satu per layar. Diam di akhir judul ([FyJudul]), pergi ke tempat yang perlu dilihat, merah kalau ada yang salah, lalu pulang.
 * Kolom form dan tombol ber-[FyKerja] memanggilnya sendiri; panggil [ke] hanya untuk kejadian lain.
 */
@Stable
class FyTitik internal constructor(private val scope: CoroutineScope) {
    internal var wadah: LayoutCoordinates? by mutableStateOf(null, neverEqualPolicy())
    internal val rumah = FySasaran()
    internal var diam = false
    private var tujuan: FySasaran by mutableStateOf(rumah)
    private var asal by mutableStateOf(Offset.Zero)
    private var asalSkala = 1f
    private var p by mutableFloatStateOf(1f)
    private var gerak: Job? = null
    private val kolom = LinkedHashMap<FySasaran, Keadaan>()
    private var kerja: FySasaran? = null

    private class Keadaan(val fokus: Boolean, val galat: Boolean)

    /** true selama titik tidak ada di judul */
    var pergi by mutableStateOf(false); private set
    /** true selama titik merah */
    var salah by mutableStateOf(false); private set

    private fun pusat(s: FySasaran): Offset? {
        val w = wadah ?: return null; val k = s.koordinat ?: return null
        if (!w.isAttached || !k.isAttached) return null
        // Dialog dan lembar punya jendela sendiri: titik layar ini tidak bisa sampai ke sana
        if (w.findRootCoordinates() !== k.findRootCoordinates()) return null
        return w.localPositionOf(k, Offset(k.size.width / 2f, k.size.height / 2f))
    }

    private fun skalaTujuan() = if (tujuan.diSegel) 0.6f else 1f

    /** Posisi dan skala sekarang, atau null kalau tujuannya sedang tidak tampil */
    internal fun tempat(): Pair<Offset, Float>? {
        val b = pusat(tujuan) ?: return null
        if (p >= 1f) return b to skalaTujuan()
        val jarak = (b - asal).getDistance(); val busur = sin(p * PI.toFloat())
        val naik = min(260f, 50f + jarak * 0.2f)
        return Offset(asal.x + (b.x - asal.x) * p, asal.y + (b.y - asal.y) * p - busur * naik) to (asalSkala + (skalaTujuan() - asalSkala) * p + busur * 0.45f)
    }
    internal val diSegel get() = tujuan.diSegel && p > 0.6f

    /** Titik pergi ke [sasaran]. [galat] = merah. */
    fun ke(sasaran: FySasaran, galat: Boolean = false) {
        salah = galat
        if (pergi && tujuan === sasaran) return
        val kini = if (pergi) tempat() else pusat(rumah)?.let { it to 1f }
        tujuan = sasaran
        gerak?.cancel()
        if (kini == null || pusat(sasaran) == null || diam) { p = 1f; pergi = sasaran !== rumah; return }
        asal = kini.first; asalSkala = kini.second; p = 0f; pergi = true
        val jarak = (pusat(sasaran)!! - asal).getDistance()
        gerak = scope.launch {
            animate(0f, 1f, animationSpec = tween(min(520f, 260f + jarak * 0.12f).toInt(), easing = CubicBezierEasing(0.45f, 0.05f, 0.35f, 1f))) { v, _ -> p = v }
            if (tujuan === rumah) pergi = false
        }
    }

    /** Kembali jadi titik di akhir judul */
    fun pulang() { if (pergi) ke(rumah) }

    internal fun kolom(s: FySasaran, fokus: Boolean, galat: Boolean) { kolom[s] = Keadaan(fokus, galat); tentukan() }
    internal fun lupakan(s: FySasaran) { kolom.remove(s); if (tujuan === s) tentukan() }
    internal fun bekerja(s: FySasaran) { kerja = s }
    internal fun selesai(gagal: Boolean) { val s = kerja; kerja = null; if (gagal && s != null) ke(s, galat = true) else tentukan() }

    private fun tentukan() {
        if (kerja != null) return
        val fokus = kolom.entries.firstOrNull { it.value.fokus }
        val galat = kolom.entries.filter { it.value.galat }.minByOrNull { pusat(it.key)?.y ?: Float.MAX_VALUE }
        if (fokus != null) ke(fokus.key, fokus.value.galat) else if (galat != null) ke(galat.key, true) else pulang()
    }
}

/** Titik milik layar ini, atau null di luar [FyLayar]. */
val LocalFyTitik = compositionLocalOf<FyTitik?> { null }

/**
 * Satu layar dengan satu titik. Isi pertamanya sebaiknya [FyJudul], karena itu rumah titiknya.
 * Di dalam [FyRangka] titiknya sudah ada (supaya bisa sampai ke tombol melayang), jadi yang ini hanya wadah. [sendiri] = paksa titik baru, mis. di dialog.
 */
@Composable
fun FyLayar(modifier: Modifier = Modifier, sendiri: Boolean = false, content: @Composable () -> Unit) {
    if (!sendiri && LocalFyTitik.current != null) { Box(modifier) { content() }; return }
    val scope = rememberCoroutineScope()
    val titik = remember { FyTitik(scope) }
    titik.diam = FyTema.diam
    val w = FyTema.warna
    Box(modifier.onGloballyPositioned { titik.wadah = it }) {
        CompositionLocalProvider(LocalFyTitik provides titik, content = content)
        Canvas(Modifier.matchParentSize()) {
            if (!titik.pergi) return@Canvas
            val (pos, skala) = titik.tempat() ?: return@Canvas
            if (pos.y < 0f || pos.y > size.height) return@Canvas
            val r = 5.5.dp.toPx() * skala
            if (!titik.diSegel) drawCircle(w.paper, r + 2.5.dp.toPx(), pos)
            drawCircle(if (titik.salah) w.dangerFill else w.blueLight, r, pos)
        }
    }
}

/** Judul layar dengan titik biru muda di akhirnya. Di dalam [FyLayar], titik inilah yang bepergian. */
@Composable
fun FyJudul(teks: String, modifier: Modifier = Modifier, gaya: TextStyle = FyTema.teks.judulM, warna: Color = Color.Unspecified, rumahTitik: Boolean = true) {
    val titik = if (rumahTitik) LocalFyTitik.current else null
    var tata by remember { mutableStateOf<TextLayoutResult?>(null) }
    val biru = FyTema.warna.blueLight
    Box(modifier.clearAndSetSemantics { heading(); contentDescription = teks }) {
        // Huruf titik ditulis tembus pandang supaya ikut pindah baris, lalu bulatannya digambar tepat di atas garis dasar
        BasicText(buildAnnotatedString { append(teks); withStyle(SpanStyle(color = Color.Transparent)) { append(".") } },
            style = gaya.copy(color = warna.takeOrElse { LocalFyWarnaIsi.current }), onTextLayout = { tata = it })
        val t = tata ?: return@Box
        val akhir = t.layoutInput.text.length - 1
        if (akhir < 0) return@Box
        val kotak = t.getBoundingBox(akhir); val dasar = t.getLineBaseline(t.getLineForOffset(akhir))
        with(LocalDensity.current) {
            val d = gaya.fontSize.toPx() * 0.19f
            Box(Modifier.offset { IntOffset((kotak.left + d * 0.15f).roundToInt(), (dasar - d).roundToInt()) }.size(d.toDp())
                .then(if (titik != null) Modifier.fySasaran(titik.rumah) else Modifier)
                .drawBehind { if (titik?.pergi != true) drawCircle(biru) })
        }
    }
}

@Composable
internal fun <T> ingatTerbaru(nilai: T) = rememberUpdatedState(nilai)
