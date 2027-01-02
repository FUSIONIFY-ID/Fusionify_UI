package id.fusionify.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Baris yang dilepas dan masih bisa ditempel lagi. Buat satu per layar dengan [rememberFyLepas], di luar LazyColumn,
 * supaya hitungannya tetap jalan saat barisnya tergulir keluar layar.
 */
@Stable
class FyLepas<K : Any> internal constructor(private val scope: CoroutineScope) {
    internal class Bekas(val sisa: androidx.compose.runtime.MutableFloatState, val jam: Job)
    internal val bekas = mutableStateMapOf<K, Bekas>()
    internal var onHapus: (K) -> Unit = {}
    internal var jeda: () -> Boolean = { false }
    internal var lama: (Int) -> Long = { it * 1000L }

    fun dilepas(kunci: K) = kunci in bekas

    internal fun lepas(kunci: K, detik: Int) {
        if (kunci in bekas) return
        val sisa = mutableFloatStateOf(1f); val total = lama(detik).toFloat()
        bekas[kunci] = Bekas(sisa, scope.launch {
            var habis = 0f
            while (habis < total) { delay(100); if (!jeda()) { habis += 100f; sisa.floatValue = (1 - habis / total).coerceAtLeast(0f) } }
            bekas.remove(kunci); onHapus(kunci)
        })
    }

    /** Batalkan penghapusan */
    fun tempelLagi(kunci: K) { bekas.remove(kunci)?.jam?.cancel() }

    internal fun habiskan() { val sisa = bekas.keys.toList(); bekas.values.forEach { it.jam.cancel() }; bekas.clear(); sisa.forEach { onHapus(it) } }
}

/** [onHapus] dipanggil setelah waktunya habis, atau langsung kalau layarnya ditutup. Hapus datanya di situ, bukan saat dilepas. */
@Composable
fun <K : Any> rememberFyLepas(onHapus: (K) -> Unit): FyLepas<K> {
    val scope = rememberCoroutineScope(); val s = remember { FyLepas<K>(scope) }
    val terbaru by ingatTerbaru(onHapus); val jendela = LocalWindowInfo.current; val akses = LocalAccessibilityManager.current
    s.onHapus = { terbaru(it) }
    s.jeda = { !jendela.isWindowFocused }
    // Pengguna pembaca layar mendapat waktu lebih lama sesuai pengaturan perangkatnya
    s.lama = { d -> akses?.calculateRecommendedTimeoutMillis(d * 1000L, containsIcons = true, containsText = true, containsControls = true) ?: (d * 1000L) }
    DisposableEffect(s) { onDispose { s.habiskan() } }
    return s
}

/**
 * Baris yang bisa dilepas: geser ke kanan, atau panggil `lepas()` dari tombol di dalamnya (tombol wajib ada, geser hanya jalan pintas).
 * Untuk hal yang tidak bisa dikembalikan, pakai [FyDialog].
 */
@Composable
fun <K : Any> FyBarisLepas(keadaan: FyLepas<K>, kunci: K, nama: String, modifier: Modifier = Modifier, detik: Int = 12, content: @Composable (lepas: () -> Unit) -> Unit) {
    val w = FyTema.warna; val b = FyTema.bahasa; val diam = FyTema.diam
    val scope = rememberCoroutineScope(); val x = remember { Animatable(0f) }; val terbang = remember { Animatable(0f) }; val tempel = remember { Animatable(1f) }
    var lebar by remember { mutableFloatStateOf(1f) }; var tadiBekas by remember { mutableStateOf(false) }
    val bekas = keadaan.bekas[kunci]
    LaunchedEffect(bekas == null) {
        if (bekas != null) { tadiBekas = true; return@LaunchedEffect }
        x.snapTo(0f); terbang.snapTo(0f)
        if (tadiBekas) { tadiBekas = false; if (!diam) { tempel.snapTo(0f); tempel.animateTo(1f, spring(0.55f, Spring.StiffnessMediumLow)) } }
    }
    if (bekas != null) {
        val ket = b.sisaWaktu(detik)
        Row(modifier.fillMaxWidth().fyLubang(w.ink3).defaultMinSize(minHeight = 64.dp).padding(start = 14.dp, end = 6.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            FySegelHitung(bekas.sisa.floatValue, 1f, ukuran = 34.dp, tengah = w.paper)
            FyTeks(b.dilepas(nama), Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite; contentDescription = b.dilepas(nama) + ". " + ket }, gaya = FyTema.teks.kecil, warna = w.ink2)
            FyTombolTeks(b.tempelLagi, { keadaan.tempelLagi(kunci) })
        }
        return
    }
    val getar = LocalHapticFeedback.current
    // Terasa sekali saat tarikannya sudah cukup jauh untuk melepas stikernya
    val cukup by remember { derivedStateOf { x.value > min(lebar * 0.32f, 600f) } }
    LaunchedEffect(cukup) { if (cukup) getar.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) }
    val lepas: () -> Unit = { scope.launch { if (!diam) terbang.animateTo(1f, tween(300, easing = FastOutLinearInEasing)); keadaan.lepas(kunci, detik) } }
    Box(
        modifier.fillMaxWidth().onSizeChanged { lebar = it.width.toFloat() }
            .draggable(rememberDraggableState { d -> scope.launch { x.snapTo((x.value + d).coerceAtLeast(0f)) } }, Orientation.Horizontal,
                onDragStopped = { laju -> if (x.value > min(lebar * 0.32f, 600f) || (laju > 2400f && x.value > lebar * 0.1f)) lepas() else x.animateTo(0f, spring(0.55f, Spring.StiffnessMedium)) })
            .graphicsLayer {
                val t = terbang.value; val s = 1.06f - 0.06f * tempel.value
                translationX = x.value + t * lebar * 0.9f; translationY = -t * 30.dp.toPx() - (1 - tempel.value) * 16.dp.toPx()
                rotationZ = x.value / lebar * 7f + t * 12f; alpha = 1f - t * t; scaleX = s; scaleY = s
            }
            .drawWithContent {
                drawContent()
                // Sudut kanan bawah terkelupas makin lebar saat ditarik
                val k = min(x.value / lebar / 0.32f, 1f) * 26.dp.toPx()
                if (k > 1f) { val bawah = size.height - 4.dp.toPx(); val p = Path().apply { moveTo(size.width - k, bawah); lineTo(size.width, bawah - k); lineTo(size.width, size.height); lineTo(size.width - k, size.height); close() }
                    clipPath(p) { drawRect(w.paper) }
                    drawPath(Path().apply { moveTo(size.width - k, bawah); lineTo(size.width, bawah - k); lineTo(size.width - k, bawah - k); close() }, w.edge) }
            },
    ) { content(lepas) }
}
