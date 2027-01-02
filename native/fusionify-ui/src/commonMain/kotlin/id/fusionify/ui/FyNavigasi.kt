package id.fusionify.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ---------- Stiker penanda: berpindah dan meninggalkan bekas ---------- */

@Stable
internal class Penanda {
    val batas = mutableStateMapOf<Int, Rect>()
    var wadah: LayoutCoordinates? = null
    var lama by mutableStateOf<Rect?>(null)
    var p by mutableFloatStateOf(1f)
    var bekas by mutableFloatStateOf(0f)
}

/** Dipasang di wadah. Tiap pilihan memakai [pilihan] di bagian yang ditutup stiker. */
@Composable
private fun Modifier.penanda(s: Penanda, terpilih: Int, sudut: Dp): Modifier {
    val w = FyTema.warna; val diam = FyTema.diam
    var tadi by remember { mutableStateOf(terpilih) }
    if (tadi != terpilih) { s.lama = s.batas[tadi]; tadi = terpilih; if (!diam && s.lama != null) { s.p = 0f; s.bekas = 1f } }
    LaunchedEffect(terpilih) {
        if (s.p >= 1f) return@LaunchedEffect
        launch { delay(430); animate(1f, 0f, animationSpec = tween(190)) { v, _ -> s.bekas = v } }
        animate(0f, 1f, animationSpec = tween(400, easing = FastOutSlowInEasing)) { v, _ -> s.p = v }
    }
    return onGloballyPositioned { s.wadah = it }.drawBehind {
        val b = s.batas[terpilih] ?: return@drawBehind; val a = s.lama
        if (a != null && s.bekas > 0f) lubang(w.ink3.copy(alpha = s.bekas), a.topLeft, a.size, minOf(sudut.toPx(), a.minDimension / 2))
        val r = if (a != null && s.p < 1f) lerp(a, b, s.p) else b; val naik = if (s.p < 1f) sin(s.p * PI.toFloat()) else 0f
        rotate(-3f * naik, r.center) { scale(1 + 0.08f * naik, r.center) { translate(r.left, r.top) { kotakStikerUkuran(w.blue, w.edge, sudut, r.size) } } }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.kotakStikerUkuran(warna: Color, garis: Color, sudut: Dp, uk: Size) {
    val t = TebalGaris.toPx(); val r = minOf(sudut.toPx(), uk.minDimension / 2)
    drawRoundRect(warna, size = uk, cornerRadius = androidx.compose.ui.geometry.CornerRadius(r))
    drawRoundRect(garis, Offset(t / 2, t / 2), Size(uk.width - t, uk.height - t), androidx.compose.ui.geometry.CornerRadius((r - t / 2).coerceAtLeast(0f)), style = androidx.compose.ui.graphics.drawscope.Stroke(t))
}

private fun Modifier.pilihan(s: Penanda, i: Int): Modifier = onGloballyPositioned { k -> s.wadah?.let { w -> if (w.isAttached) { val o = w.localPositionOf(k, Offset.Zero); s.batas[i] = Rect(o, Size(k.size.width.toFloat(), k.size.height.toFloat())) } } }

/* ---------- Segmen dan tab ---------- */

/** Pilihan pendek yang sejajar (2 sampai 4), atau tab yang bisa digulir kalau [gulir] true. */
@Composable
fun FySegmen(pilihan: List<String>, terpilih: Int, onPilih: (Int) -> Unit, modifier: Modifier = Modifier, gulir: Boolean = false) {
    val w = FyTema.warna; val s = remember { Penanda() }; val getar = LocalHapticFeedback.current
    val luar = modifier.drawBehind { kotakStiker(w.surface, w.edge, 99.dp) }.padding(5.dp)
    Row(luar.then(if (gulir) Modifier.horizontalScroll(rememberScrollState(), flingBehavior = fyLuncur()) else Modifier).penanda(s, terpilih, 99.dp).selectableGroup()) {
        pilihan.forEachIndexed { i, teks ->
            val sumber = remember { MutableInteractionSource() }
            Box((if (gulir) Modifier else Modifier.weight(1f)).pilihan(s, i).selectable(i == terpilih, sumber, null, role = Role.Tab) { if (i != terpilih) getar.performHapticFeedback(HapticFeedbackType.SegmentTick); onPilih(i) }.tangan().fyFokus(sumber, 99.dp)
                .defaultMinSize(minHeight = 46.dp).padding(horizontal = 14.dp), Alignment.Center) {
                FyTeks(teks, gaya = FyTema.teks.kecil.copy(fontWeight = FyTema.teks.tebal.fontWeight), warna = if (i == terpilih) w.onDark else w.ink, rata = TextAlign.Center, maksBaris = 1)
            }
        }
    }
}

/* ---------- Navigasi utama ---------- */

@Immutable
data class FyTujuan(val label: String, val ikon: FyGambar, val lencana: Int = 0)

@Composable
private fun ItemNavigasi(t: FyTujuan, i: Int, terpilih: Boolean, s: Penanda, onPilih: () -> Unit, modifier: Modifier, berlabel: Boolean = true) {
    val w = FyTema.warna; val sumber = remember { MutableInteractionSource() }
    Column(modifier.selectable(terpilih, sumber, null, role = Role.Tab, onClick = onPilih).tangan().then(if (berlabel) Modifier else Modifier.semantics { contentDescription = t.label }).fyFokus(sumber, 16.dp).padding(vertical = 8.dp), Arrangement.spacedBy(4.dp), Alignment.CenterHorizontally) {
        Box(Modifier.size(62.dp, 34.dp).pilihan(s, i), Alignment.Center) {
            FyIkon(t.ikon, warna = if (terpilih) w.onDark else w.ink2, terisi = terpilih)
            if (t.lencana > 0) FyLencana(t.lencana, Modifier.align(Alignment.TopEnd))
        }
        if (berlabel) FyTeks(t.label, gaya = FyTema.teks.kecil.copy(fontSize = FyUkuranHuruf.label).let { if (terpilih) it.copy(fontWeight = FyTema.teks.tebal.fontWeight) else it }, warna = if (terpilih) w.ink else w.ink2, rata = TextAlign.Center, maksBaris = 1)
    }
}

/** Navigasi bawah HP, 3 sampai 5 tujuan. */
@Composable
fun FyBarBawah(tujuan: List<FyTujuan>, terpilih: Int, onPilih: (Int) -> Unit, modifier: Modifier = Modifier) {
    val w = FyTema.warna; val s = remember { Penanda() }
    Row(modifier.fillMaxWidth().background(w.card).drawBehind { drawRect(w.edge, size = Size(size.width, TebalGaris.toPx())) }
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)).padding(horizontal = 8.dp).penanda(s, terpilih, 99.dp).selectableGroup()) {
        tujuan.forEachIndexed { i, t -> ItemNavigasi(t, i, i == terpilih, s, { onPilih(i) }, Modifier.weight(1f)) }
    }
}

/** Alas dan garis rel atau sidebar. Mulai di bawah bilah status, supaya garisnya tidak memotong jam dan tanggal di iPad dan tablet. */
@Composable
private fun Modifier.alasSisi(w: FyWarna): Modifier {
    val atas = WindowInsets.safeDrawing.getTop(LocalDensity.current).toFloat()
    return drawBehind { val t = TebalGaris.toPx(); val y = Offset(0f, atas); drawRect(w.card, y, Size(size.width, size.height - atas)); drawRect(w.edge, y + Offset(size.width - t, 0f), Size(t, size.height - atas)) }
}

/** Navigasi samping untuk tablet, HP lipat terbuka, dan HP mendatar. Kalau layarnya pendek, labelnya disembunyikan (tetap dibaca pembaca layar). */
@Composable
fun FyRel(tujuan: List<FyTujuan>, terpilih: Int, onPilih: (Int) -> Unit, modifier: Modifier = Modifier) {
    val w = FyTema.warna; val s = remember { Penanda() }
    BoxWithConstraints(modifier.fillMaxHeight().alasSisi(w)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)).width(96.dp)) {
        val cukup = maxHeight >= (with(LocalDensity.current) { FyUkuranHuruf.label.toDp() } * 1.4f + 60.dp) * tujuan.size + 24.dp
        Column(Modifier.verticalScroll(rememberScrollState(), flingBehavior = fyLuncur()).padding(vertical = if (cukup) 12.dp else 4.dp).penanda(s, terpilih, 99.dp).selectableGroup(), Arrangement.spacedBy(if (cukup) 6.dp else 2.dp)) {
            tujuan.forEachIndexed { i, t -> ItemNavigasi(t, i, i == terpilih, s, { onPilih(i) }, Modifier.fillMaxWidth(), cukup) }
        }
    }
}

/** Sidebar penuh untuk laptop, desktop, dan tablet mendatar (mulai 840dp). [kepala] dan [kaki] diam di tempat, daftarnya yang bergulir. */
@Composable
fun FySisi(tujuan: List<FyTujuan>, terpilih: Int, onPilih: (Int) -> Unit, modifier: Modifier = Modifier, kepala: (@Composable () -> Unit)? = null, kaki: (@Composable () -> Unit)? = null) {
    val w = FyTema.warna; val s = remember { Penanda() }
    Column(modifier.fillMaxHeight().alasSisi(w)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)).width(236.dp).padding(horizontal = 12.dp, vertical = 14.dp), Arrangement.spacedBy(12.dp)) {
        kepala?.invoke()
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState(), flingBehavior = fyLuncur()).padding(vertical = 4.dp).penanda(s, terpilih, FySudut.m).selectableGroup(), Arrangement.spacedBy(5.dp)) {
            tujuan.forEachIndexed { i, t ->
                val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState(); val pilih = i == terpilih
                val isi = if (pilih) w.onDark else if (disorot) w.ink else w.ink2
                Row(Modifier.fillMaxWidth().pilihan(s, i).selectable(pilih, sumber, null, role = Role.Tab) { onPilih(i) }.tangan().fyFokus(sumber, FySudut.m)
                    .drawBehind { if (disorot && !pilih) drawRoundRect(w.surface, cornerRadius = sudutPx(FySudut.m)) }.defaultMinSize(minHeight = 48.dp).padding(horizontal = 13.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    FyIkon(t.ikon, warna = isi, terisi = pilih)
                    FyTeks(t.label, Modifier.weight(1f), if (pilih) FyTema.teks.tebal else FyTema.teks.isi.copy(lineHeight = FyTema.teks.tebal.lineHeight), isi, maksBaris = 1)
                    if (t.lencana > 0) FyLencana(t.lencana)
                }
            }
        }
        kaki?.invoke()
    }
}

/* ---------- Snackbar ---------- */

@Stable
class FySnackbar internal constructor() {
    internal class Isi(val pesan: String, val aksi: String?, val onAksi: () -> Unit)
    internal var isi by mutableStateOf<Isi?>(null)
    fun tampil(pesan: String, aksi: String? = null, onAksi: () -> Unit = {}) { isi = Isi(pesan, aksi, onAksi) }
}

/** Kabar singkat di bawah layar. Tersedia di dalam [FyRangka]. */
val LocalFySnackbar = staticCompositionLocalOf { FySnackbar() }

@Composable
private fun WadahSnackbar(s: FySnackbar, modifier: Modifier) {
    val w = FyTema.warna; var akhir by remember { mutableStateOf<FySnackbar.Isi?>(null) }
    val kini = s.isi; if (kini != null) akhir = kini
    val p by animateFloatAsState(if (kini != null) 1f else 0f, tween(if (FyTema.diam) 0 else 200))
    LaunchedEffect(kini) { if (kini != null) { delay(if (kini.aksi != null) 7000 else 4000); if (s.isi === kini) s.isi = null } }
    val x = akhir ?: return
    if (p == 0f) return
    Row(modifier.graphicsLayer { alpha = p; translationY = (1 - p) * 40.dp.toPx() }.widthIn(max = 480.dp).background(w.inverseBg, androidx.compose.foundation.shape.RoundedCornerShape(FySudut.m))
        .defaultMinSize(minHeight = 54.dp).padding(start = 18.dp, end = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }, verticalAlignment = Alignment.CenterVertically) {
        FyTeks(x.pesan, Modifier.weight(1f, fill = false).padding(vertical = 12.dp).padding(end = 12.dp), gaya = FyTema.teks.kecil, warna = w.inverseFg)
        if (x.aksi != null) FyTombolTeks(x.aksi, { x.onAksi(); s.isi = null }, warna = w.inverseAccent)
    }
}

/* ---------- Rangka aplikasi ---------- */

/**
 * Kerangka layar: navigasi bawah di HP, rel mulai 600dp, sidebar penuh mulai 840dp. Bar bawah disembunyikan selama papan ketik terbuka.
 * [content] sudah berada di dalam area aman atas.
 */
@Composable
fun FyRangka(tujuan: List<FyTujuan>, terpilih: Int, onPilih: (Int) -> Unit, modifier: Modifier = Modifier, fab: (@Composable (lebar: Boolean) -> Unit)? = null,
    kepalaSisi: (@Composable () -> Unit)? = null, kakiSisi: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    val w = FyTema.warna; val snackbar = remember { FySnackbar() }
    val mengetik = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    BoxWithConstraints(modifier.fillMaxSize().background(w.paper)) {
        val rel = maxWidth >= FyKelas.sedang; val sisi = maxWidth >= FyKelas.lebar && maxHeight >= 480.dp
        val isi = @Composable { m: Modifier ->
            FyLayar(m) { Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(if (rel) WindowInsetsSides.Vertical + WindowInsetsSides.End else WindowInsetsSides.Top + WindowInsetsSides.Horizontal)).imePadding()) {
                CompositionLocalProvider(LocalFySnackbar provides snackbar) {
                    content()
                    Column(Modifier.align(Alignment.BottomEnd).fillMaxWidth().padding(16.dp), Arrangement.spacedBy(12.dp), Alignment.End) {
                        if (fab != null && !mengetik) fab(true)
                        WadahSnackbar(snackbar, Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            } }
        }
        if (rel) Row(Modifier.fillMaxSize()) { if (sisi) FySisi(tujuan, terpilih, onPilih, kepala = kepalaSisi, kaki = kakiSisi) else FyRel(tujuan, terpilih, onPilih); isi(Modifier.weight(1f).fillMaxHeight()) }
        else Column(Modifier.fillMaxSize()) { isi(Modifier.weight(1f).fillMaxWidth()); if (!mengetik) FyBarBawah(tujuan, terpilih, onPilih) }
    }
}
