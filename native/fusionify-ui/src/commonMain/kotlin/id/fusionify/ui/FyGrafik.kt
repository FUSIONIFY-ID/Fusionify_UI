package id.fusionify.ui

import androidx.compose.ui.graphics.ClipOp
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Satu titik data. [nilai] null = belum ada datanya: digambar sebagai tempat kosong, tidak pernah sebagai nol.
 * [singkat] untuk sumbu bawah ("Sen"), [label] untuk bacaan ("Senin, 4 Januari").
 */
@Immutable
data class FyNilai(val singkat: String, val nilai: Double?, val label: String = singkat)

/** Periode pembanding, misalnya minggu lalu. Digambar sebagai bekas: garis putus-putus. [nilai] sejajar dengan data utamanya. */
@Immutable
data class FyPembanding(val nama: String, val nilai: List<Double?>)

/**
 * Grafik batang. Sentuh atau geser untuk membaca tiap batang; angkanya ditulis di atas grafik, jadi tidak tertutup jari.
 * [tulis] = angka lengkap di bacaan, [tulisSumbu] = angka pendek di sumbu. Nilai yang dipilih pertama kali: data terakhir yang ada.
 */
@Composable
fun FyGrafikBatang(
    judul: String, data: List<FyNilai>, modifier: Modifier = Modifier, pembanding: FyPembanding? = null, tinggi: Dp = 190.dp,
    tulis: (Double) -> String = FyTema.bahasa.let { b -> { v -> b.angka(v, 1) } }, tulisSumbu: (Double) -> String = FyTema.bahasa.let { b -> { v -> b.ringkas(v) } }, onPilih: (Int) -> Unit = {},
) {
    val w = FyTema.warna
    Bidang(judul, data, pembanding, modifier, tinggi, tulis, tulisSumbu, onPilih) { b ->
        val lebar = min(b.lajur * 0.64f, 30.dp.toPx()); val r = min(lebar / 2, 8.dp.toPx())
        fun kotak(i: Int, v: Double, tumbuh: Float): Rect { val x = b.x(i); val y = b.y(v * tumbuh); return Rect(x - lebar / 2, min(y, b.dasar), x + lebar / 2, maxOf(y, b.dasar)) }
        fun batang(k: Rect, naik: Boolean) = Path().apply { val s = CornerRadius(min(r, k.height)); val o = CornerRadius.Zero; addRoundRect(if (naik) RoundRect(k, s, s, o, o) else RoundRect(k, o, o, s, s)) }
        data.forEachIndexed { i, d ->
            val v = d.nilai; val lalu = pembanding?.nilai?.getOrNull(i)
            if (v != null) {
                val k = kotak(i, v, b.tumbuh); val ini = i == b.pilih
                if (k.height < 2.dp.toPx()) drawRect(if (ini) w.blue else w.blueLight, Offset(k.left, b.dasar - 2.dp.toPx()), Size(lebar, 2.dp.toPx())) // nol: garis tipis di dasar
                else { val p = batang(k, v >= 0); drawPath(p, if (ini) w.blue else w.blueLight); if (ini) { val t = TebalGaris.toPx(); drawPath(batang(k.deflate(t / 2), v >= 0), w.edge, style = Stroke(t)) } }
            } else if (lalu == null) lubang(if (i == b.pilih) w.textBlue else w.ink3, Offset(b.x(i) - lebar / 2, b.dasar - 14.dp.toPx()), Size(lebar, 14.dp.toPx()), 6.dp.toPx())
            if (lalu != null && lalu != 0.0) {
                // Bekasnya terbuka di dasar. Di dalam batang yang dipilih cukup garis tingginya, berwarna putih
                val k = kotak(i, lalu, 1f).let { Rect(it.left + 1.dp.toPx(), it.top + if (lalu > 0) 1.dp.toPx() else 0f, it.right - 1.dp.toPx(), it.bottom - if (lalu < 0) 1.dp.toPx() else 0f) }
                val s = min(r, k.height); val ujung = if (lalu > 0) k.top else k.bottom; val dasar = if (lalu > 0) k.bottom else k.top; val arah = if (lalu > 0) 1 else -1
                val p = Path().apply { moveTo(k.left, dasar); lineTo(k.left, ujung + s * arah); quadraticTo(k.left, ujung, k.left + s, ujung); lineTo(k.right - s, ujung); quadraticTo(k.right, ujung, k.right, ujung + s * arah); lineTo(k.right, dasar) }
                if (i == b.pilih && v != null && v != 0.0) { val isi = Path().apply { addRect(kotak(i, v, b.tumbuh)) }; clipPath(isi) { val y = ujung; drawLine(w.onDark, Offset(k.left + 4.dp.toPx(), y), Offset(k.right - 4.dp.toPx(), y), TebalGaris.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))) }; clipPath(isi, ClipOp.Difference) { drawPath(p, w.ink3, style = bekas()) } }
                else drawPath(p, w.ink3, style = bekas())
            }
        }
    }
}

/** Grafik garis, untuk perubahan dari waktu ke waktu. Data yang kosong memutus garisnya. Lihat [FyGrafikBatang] untuk isiannya. */
@Composable
fun FyGrafikGaris(
    judul: String, data: List<FyNilai>, modifier: Modifier = Modifier, pembanding: FyPembanding? = null, tinggi: Dp = 190.dp,
    tulis: (Double) -> String = FyTema.bahasa.let { b -> { v -> b.angka(v, 1) } }, tulisSumbu: (Double) -> String = FyTema.bahasa.let { b -> { v -> b.ringkas(v) } }, onPilih: (Int) -> Unit = {},
) {
    val w = FyTema.warna
    Bidang(judul, data, pembanding, modifier, tinggi, tulis, tulisSumbu, onPilih) { b ->
        /** Potongan garis yang tidak terputus data kosong */
        fun potong(n: List<Double?>): List<List<Offset>> { val h = mutableListOf<MutableList<Offset>>(); var buka = false; n.forEachIndexed { i, v -> if (v == null) buka = false else { if (!buka) h += mutableListOf<Offset>(); buka = true; h.last() += Offset(b.x(i), b.y(v)) } }; return h }
        fun garis(t: List<Offset>) = Path().apply { t.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) } }
        pembanding?.let { potong(it.nilai.take(data.size)).forEach { t -> if (t.size > 1) drawPath(garis(t), w.ink3, style = bekas()) else drawCircle(w.ink3, 2.dp.toPx(), t[0]) } }
        drawLine(w.ink3, Offset(b.x(b.pilih), 0f), Offset(b.x(b.pilih), b.bawah), 1.dp.toPx())
        clipRectKanan(b.kiri + (size.width - b.kiri) * b.tumbuh) {
            potong(data.map { it.nilai }).forEach { t ->
                if (t.size == 1) { drawCircle(w.blue, 4.dp.toPx(), t[0]); return@forEach }
                val p = garis(t); val luas = Path().apply { addPath(p); lineTo(t.last().x, b.dasar); lineTo(t.first().x, b.dasar); close() }
                drawPath(luas, Brush.verticalGradient(listOf(w.blueLight.copy(alpha = 0.28f), w.blueLight.copy(alpha = 0.03f)), 0f, b.dasar.coerceAtLeast(1f)))
                drawPath(p, w.blue, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        // Titik i berdiri di data yang sedang dibaca. Data kosong: lubang di garis dasar.
        val v = data[b.pilih].nilai; val di = Offset(b.x(b.pilih), if (v != null) b.y(v) else b.dasar)
        if (v != null) { drawCircle(w.card, 10.dp.toPx(), di); drawCircle(w.edge, 8.dp.toPx(), di); drawCircle(w.blueLight, 6.dp.toPx(), di) }
        else { drawCircle(w.card, 8.dp.toPx(), di); drawCircle(w.ink3, 7.dp.toPx(), di, style = bekas()) }
    }
}

private fun DrawScope.bekas() = Stroke(TebalGaris.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
private inline fun DrawScope.clipRectKanan(kanan: Float, isi: DrawScope.() -> Unit) { drawContext.canvas.save(); drawContext.canvas.clipRect(0f, -20f, kanan + 12.dp.toPx(), size.height + 20f); isi(); drawContext.canvas.restore() }

/** Ukuran bidang gambar: dari urutan dan nilai ke piksel. */
internal class Ukur(private val n: Int, val kiri: Float, private val lebar: Float, private val atas: Float, val bawah: Float, private val min: Double, private val maks: Double, val pilih: Int, val tumbuh: Float) {
    val lajur = (lebar - kiri) / n
    val dasar = y(0.0)
    fun x(i: Int) = kiri + lajur * (i + 0.5f)
    fun y(v: Double) = (bawah - (v - min) / (maks - min) * (bawah - atas)).toFloat()
    fun urutan(x: Float) = ((x - kiri) / lajur).toInt().coerceIn(0, n - 1)
}

/** Bacaan di atas, sumbu, lalu gambarnya. Dipakai batang dan garis. */
@Composable
private fun Bidang(judul: String, data: List<FyNilai>, pembanding: FyPembanding?, modifier: Modifier, tinggi: Dp, tulis: (Double) -> String, tulisSumbu: (Double) -> String, onPilih: (Int) -> Unit, gambar: DrawScope.(Ukur) -> Unit) {
    val w = FyTema.warna; val g = FyTema.teks; val b = FyTema.bahasa; val diam = FyTema.diam; val getar = LocalHapticFeedback.current; val kabari by rememberUpdatedState(onPilih)
    val semua = data.mapNotNull { it.nilai } + pembanding?.nilai.orEmpty().take(data.size).filterNotNull()
    if (semua.isEmpty()) { Column(modifier, Arrangement.spacedBy(10.dp)) { FyTeks(judul, gaya = g.kecil, warna = w.ink2); Kosong(tinggi) }; return }
    var pilih by remember(data.size) { mutableIntStateOf(data.indexOfLast { it.nilai != null }.let { if (it < 0) data.lastIndex else it }) }
    val kini = pilih.coerceIn(data.indices); val d = data[kini]; val baca = d.nilai?.let(tulis) ?: b.belumAdaData
    val lalu = pembanding?.nilai?.getOrNull(kini)?.let { "${pembanding.nama}: ${tulis(it)}" }
    fun ke(i: Int, sentuh: Boolean = false) { val j = i.coerceIn(data.indices); if (j != pilih) { pilih = j; if (sentuh) getar.performHapticFeedback(HapticFeedbackType.SegmentTick); kabari(j) } }
    val tumbuh = remember { Animatable(if (diam) 1f else 0f) }; LaunchedEffect(diam) { if (diam) tumbuh.snapTo(1f) else tumbuh.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }

    val skala = remember(semua) { garisSkala(semua.min(), semua.max()) }; val ukurTeks = rememberTextMeasurer(); val kecil = g.label.copy(fontSize = 12.sp, letterSpacing = 0.sp, color = w.ink3)
    val sumber = remember { MutableInteractionSource() }
    Column(modifier, Arrangement.spacedBy(10.dp)) {
        Column(Modifier.clearAndSetSemantics { }) {
            FyTeks(judul, gaya = g.kecil, warna = w.ink2)
            Row(Modifier.defaultMinSize(minHeight = 32.dp), Arrangement.spacedBy(8.dp), Alignment.Bottom) {
                FyTeks(baca, Modifier.alignByBaseline(), if (d.nilai != null) g.angka else g.tebal, w.ink, maksBaris = 1)
                FyTeks(d.label, Modifier.alignByBaseline().weight(1f), g.kecil, w.ink2, maksBaris = 1)
            }
            if (pembanding != null) Row(Modifier.padding(top = 2.dp), Arrangement.spacedBy(7.dp), Alignment.CenterVertically) {
                Canvas(Modifier.size(18.dp, 2.dp)) { drawLine(w.ink3, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), TebalGaris.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))) }
                FyTeks(lalu ?: "${pembanding.nama}: ${b.belumAdaData.lowercase()}", gaya = g.kecil, warna = w.ink2, maksBaris = 1)
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val kiri = remember(skala, kecil) { skala.maxOf { ukurTeks.measure(tulisSumbu(it), kecil).size.width } }
            val sumbuX = remember(data, kecil) { data.map { ukurTeks.measure(it.singkat, kecil) } }
            val ringkasan = remember(data) { data.joinToString(", ") { "${it.label} ${it.nilai?.let(tulis) ?: b.belumAdaData.lowercase()}" } }
            Canvas(
                Modifier.fillMaxWidth().height(tinggi + 24.dp)
                    .semantics {
                        contentDescription = "$judul: $ringkasan"; stateDescription = listOfNotNull("${d.label}, $baca", lalu).joinToString(", ")
                        progressBarRangeInfo = ProgressBarRangeInfo(kini.toFloat(), 0f..data.lastIndex.coerceAtLeast(1).toFloat(), (data.size - 2).coerceAtLeast(0)); setProgress { ke(it.roundToInt()); true }
                    }
                    .onKeyEvent { e ->
                        if (e.type != KeyEventType.KeyDown) false else when (e.key) { Key.DirectionLeft -> { ke(pilih - 1); true }; Key.DirectionRight -> { ke(pilih + 1); true }; Key.MoveHome -> { ke(0); true }; Key.MoveEnd -> { ke(data.lastIndex); true }; else -> false }
                    }
                    .fyFokus(sumber, 12.dp, 2.dp).focusable(interactionSource = sumber)
                    .pointerInput(data.size, kiri) {
                        val awal = kiri + 10.dp.toPx(); val lajur = (size.width - awal) / data.size
                        awaitPointerEventScope { while (true) { val e = awaitPointerEvent(); val p = e.changes.first(); if (p.type == PointerType.Mouse && (e.type == PointerEventType.Move || e.type == PointerEventType.Enter)) ke(((p.position.x - awal) / lajur).toInt()) } }
                    }
                    .pointerInput(data.size, kiri) { val awal = kiri + 10.dp.toPx(); val lajur = (size.width - awal) / data.size; detectTapGestures { ke(((it.x - awal) / lajur).toInt(), true) } }
                    .pointerInput(data.size, kiri) { val awal = kiri + 10.dp.toPx(); val lajur = (size.width - awal) / data.size; detectHorizontalDragGestures { c, _ -> c.consume(); ke(((c.position.x - awal) / lajur).toInt(), true) } },
            ) {
                val bawah = size.height - 24.dp.toPx(); val u = Ukur(data.size, kiri + 10.dp.toPx(), size.width, 8.dp.toPx(), bawah, skala.first(), skala.last(), kini, tumbuh.value)
                for (s in skala) {
                    val y = u.y(s); val t = ukurTeks.measure(tulisSumbu(s), kecil)
                    drawLine(if (s == 0.0) w.ink3 else w.line, Offset(u.kiri, y), Offset(size.width, y), 1.dp.toPx()); drawText(t, topLeft = Offset(kiri - t.size.width.toFloat(), y - t.size.height / 2f))
                }
                gambar(u)
                // Label bawah: yang dipilih selalu tertulis tebal, sisanya sejarang yang dibutuhkan supaya tidak bertabrakan
                val tebal = ukurTeks.measure(data[kini].singkat, kecil.copy(color = w.ink, fontWeight = g.tebal.fontWeight)); fun tempat(x: Float, l: Int) = (x - l / 2f).coerceIn(0f, (size.width - l).coerceAtLeast(0f))
                val xPilih = tempat(u.x(kini), tebal.size.width); val jeda = 12.dp.toPx(); val tiap = ceil((sumbuX.maxOf { it.size.width } + jeda) / u.lajur).toInt().coerceAtLeast(1)
                drawText(tebal, topLeft = Offset(xPilih, bawah + 7.dp.toPx()))
                sumbuX.forEachIndexed { i, t ->
                    val x = tempat(u.x(i), t.size.width)
                    if (i != kini && (data.lastIndex - i) % tiap == 0 && (x + t.size.width + jeda < xPilih || x > xPilih + tebal.size.width + jeda)) drawText(t, topLeft = Offset(x, bawah + 7.dp.toPx()))
                }
            }
        }
    }
}

@Composable
private fun Kosong(tinggi: Dp) = Box(Modifier.fillMaxWidth().height(tinggi).fyLubang(FyTema.warna.ink3), Alignment.Center) { FyTeks(FyTema.bahasa.belumAdaData, gaya = FyTema.teks.kecil, warna = FyTema.warna.ink2) }

/* ---------- Porsi ---------- */

/** Satu bagian dari keseluruhan. */
@Immutable
data class FyBagian(val nama: String, val nilai: Double)

/** Lebih dari empat bagian tidak bisa dibedakan warnanya: tiga terbesar tetap, sisanya digabung. Urutannya tidak diubah. */
internal fun gabungBagian(bagian: List<FyBagian>, lainnya: String): Pair<List<FyBagian>, Boolean> {
    val ada = bagian.filter { it.nilai > 0 }; if (ada.size <= 3) return ada to false
    val besar = ada.indices.sortedByDescending { ada[it].nilai }.take(3).sorted().map { ada[it] }
    return besar + FyBagian(lainnya, ada.sumOf { it.nilai } - besar.sumOf { it.nilai }) to true
}

/** Porsi dari keseluruhan, berbentuk segel. Besar sudutnya persis sesuai nilainya. Sentuh bagian atau keterangannya untuk membaca. */
@Composable
fun FyGrafikSegel(judul: String, bagian: List<FyBagian>, modifier: Modifier = Modifier, ukuran: Dp = 168.dp, tulis: (Double) -> String = FyTema.bahasa.let { b -> { v -> b.angka(v, 1) } }) {
    val w = FyTema.warna; val g = FyTema.teks; val b = FyTema.bahasa; val getar = LocalHapticFeedback.current
    val (isi, gabung) = remember(bagian, b) { gabungBagian(bagian, b.lainnya) }
    if (isi.isEmpty()) { Column(modifier, Arrangement.spacedBy(10.dp)) { FyTeks(judul, gaya = g.kecil, warna = w.ink2); Kosong(ukuran) }; return }
    val total = isi.sumOf { it.nilai }; val persen = remember(isi) { persenPas(isi.map { it.nilai }) }; var pilih by remember(isi.size) { mutableIntStateOf(0) }
    val abu = if (FyTema.gelap) w.edge else w.ink3; val warna = isi.indices.map { if (gabung && it == isi.lastIndex) abu else listOf(w.blue, w.warnFill, w.blueLight)[it] }
    fun tulisPersen(i: Int) = if (persen[i] == 0) "<1%" else "${persen[i]}%"
    fun ke(i: Int) { if (i != pilih) { pilih = i; getar.performHapticFeedback(HapticFeedbackType.SegmentTick) } }
    val angkat = isi.indices.map { animateFloatAsState(if (it == pilih) 1f else 0.93f, tween(if (FyTema.diam) 0 else 180)) }
    val segel = @Composable {
        Box(Modifier.size(ukuran).clearAndSetSemantics { }.pointerInput(isi) {
            detectTapGestures { p ->
                val dx = p.x - size.width / 2f; val dy = p.y - size.height / 2f; if (hypot(dx, dy) > size.width / 2f) return@detectTapGestures
                val s = ((atan2(dx, -dy) / (2 * PI) + 1) % 1) * total; var j = 0.0; ke(isi.indexOfFirst { j += it.nilai; s <= j }.coerceAtLeast(0))
            }
        }.drawBehind {
            val tengah = Offset(size.width / 2, size.height / 2); val dalam = Path().apply { addOval(Rect(tengah, size.minDimension * 0.31f)) }; val cincin = Path.combine(PathOperation.Difference, fySegel(size), dalam); var dari = -90f
            isi.forEachIndexed { i, x ->
                val sapu = (x.nilai / total * 360).toFloat(); scale(angkat[i].value, tengah) { clipPath(cincin) { drawArc(warna[i], dari, sapu, true, tengah - Offset(size.width, size.width), Size(size.width * 2, size.width * 2)) } }; dari += sapu
            }
            if (isi.size > 1) { var a = -90.0; isi.forEach { val rad = a * PI / 180; drawLine(w.card, tengah, tengah + Offset(cos(rad).toFloat(), sin(rad).toFloat()) * (size.width / 2), 3.dp.toPx()); a += it.nilai / total * 360 } }
        }, Alignment.Center) { FyTeks(tulisPersen(pilih), gaya = g.angka, warna = w.ink) }
    }
    val ket = @Composable { m: Modifier ->
        Column(m) { isi.forEachIndexed { i, x ->
            val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState()
            Row(Modifier.fillMaxWidth().selectable(i == pilih, sumber, null, role = Role.RadioButton) { ke(i) }.tangan().fyFokus(sumber, 12.dp, (-2).dp)
                .drawBehind { if (i == pilih || disorot) drawRoundRect(w.surface, cornerRadius = sudutPx(12.dp)) }.defaultMinSize(minHeight = 46.dp).padding(horizontal = 10.dp, vertical = 6.dp), Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
                Box(Modifier.size(13.dp).drawBehind { drawRoundRect(warna[i], cornerRadius = CornerRadius(4.dp.toPx())) })
                FyTeks(x.nama, Modifier.weight(1f), g.kecil, if (i == pilih) w.ink else w.ink2, maksBaris = 2)
                FyTeks("${tulis(x.nilai)} (${tulisPersen(i)})", gaya = g.label.copy(letterSpacing = 0.sp), warna = w.ink, rata = TextAlign.End, maksBaris = 1)
            }
        } }
    }
    Column(modifier, Arrangement.spacedBy(12.dp)) {
        FyTeks(judul, gaya = g.kecil, warna = w.ink2)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= ukuran + 250.dp) Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) { segel(); ket(Modifier.weight(1f)) }
            else Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) { segel(); ket(Modifier.fillMaxWidth()) }
        }
    }
}

/* ---------- Angka ringkasan ---------- */

/**
 * Kartu angka. [perubahan] dalam persen terhadap [periode]; warnanya hijau kalau membaik. [naikItuBaik] = false untuk hal seperti pembatalan.
 * [tren] = garis kecil tanpa sumbu, null memutus garisnya. [utama] = kartu biru, paling banyak satu per layar.
 */
@Composable
fun FyKpi(label: String, nilai: String, modifier: Modifier = Modifier, ikon: FyGambar? = null, perubahan: Double? = null, periode: String = "", naikItuBaik: Boolean = true, tren: List<Double?> = emptyList(), utama: Boolean = false) {
    val w = FyTema.warna; val g = FyTema.teks; val b = FyTema.bahasa; val isi = if (utama) w.onDark else w.ink; val redup = if (utama) w.onDark2 else w.ink2
    val adaTren = tren.count { it != null } > 1
    val garis = @Composable {
        Canvas(Modifier.size(72.dp, 30.dp)) {
            val n = tren.filterNotNull(); val r = (n.max() - n.min()).takeIf { it > 0 } ?: 1.0; val t = 4.dp.toPx(); var lalu: Offset? = null; var akhir = Offset.Zero
            tren.forEachIndexed { i, v ->
                val p = v?.let { Offset(t + (size.width - 2 * t) * i / (tren.size - 1), (size.height - t - (it - n.min()) / r * (size.height - 2 * t)).toFloat()) }; val l = lalu
                if (p != null && l != null) drawLine(if (utama) w.onDark2 else w.blueLight, l, p, 2.dp.toPx(), StrokeCap.Round); if (p != null) akhir = p; lalu = p
            }
            drawCircle(if (utama) w.onDark else w.blue, t, akhir)
        }
    }
    FyKartu(modifier, warna = if (utama) w.blue else w.card, isi = isi) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(16.dp).semantics(mergeDescendants = true) { }) {
            val lega = maxWidth >= 220.dp // kartu sempit: garis kecilnya turun ke baris bawah supaya angkanya tidak terpotong
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { if (ikon != null) FyIkon(ikon, ukuran = 20.dp, warna = if (utama) w.onDark else w.textBlue); FyTeks(label, gaya = g.kecil, warna = redup, maksBaris = 1) }
                Row(Modifier.fillMaxWidth().height(34.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) { // tinggi tetap: kartu berdampingan tetap sejajar walau angkanya mengecil
                    BasicText(nilai, Modifier.weight(1f), g.angka.copy(color = isi), maxLines = 1, softWrap = false, autoSize = TextAutoSize.StepBased(15.sp, 28.sp, 1.sp)); if (adaTren && lega) garis()
                }
                if (perubahan != null || adaTren && !lega) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    if (perubahan != null) {
                        val tetap = abs(perubahan) < 0.05; val naik = perubahan > 0; val (latar, tinta) = if (tetap) w.eosBg to w.eos else if (naik == naikItuBaik) w.goBg to w.go else w.dangerBg to w.danger; val tulis = "${b.angka(abs(perubahan), 1)}%"
                        Row(Modifier.background(latar, CircleShape).padding(horizontal = 9.dp, vertical = 4.dp).clearAndSetSemantics { contentDescription = if (tetap) tulis else "${if (naik) b.naik else b.turun} $tulis" }, Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
                            if (!tetap) FyIkon(if (naik) FyGambar.Naik else FyGambar.Turun, ukuran = 14.dp, warna = tinta, titik = tinta); FyTeks(tulis, gaya = g.label.copy(letterSpacing = 0.sp), warna = tinta, maksBaris = 1)
                        }
                        if (periode.isNotEmpty() && lega) FyTeks(periode, gaya = g.kecil, warna = redup, maksBaris = 1)
                    }
                    if (adaTren && !lega) { Spacer(Modifier.weight(1f)); garis() }
                }
                if (periode.isNotEmpty() && !lega) FyTeks(periode, gaya = g.kecil, warna = redup, maksBaris = 1)
            }
        }
    }
}
