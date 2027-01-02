package id.fusionify.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/** Teks dengan huruf FUSIONIFY. Warna bawaan ikut permukaannya. */
@Composable
fun FyTeks(
    teks: String, modifier: Modifier = Modifier, gaya: TextStyle = FyTema.teks.isi, warna: Color = Color.Unspecified,
    rata: TextAlign = TextAlign.Unspecified, maksBaris: Int = Int.MAX_VALUE,
) = BasicText(teks, modifier, gaya.copy(color = warna.takeOrElse { LocalFyWarnaIsi.current }, textAlign = rata), overflow = TextOverflow.Ellipsis, maxLines = maksBaris)

/* ---------- Ikon ---------- */

/** Ikon FUSIONIFY. [terisi] = versi terisi untuk keadaan aktif (kalau ikonnya punya). [ket] dibaca pembaca layar; biarkan null kalau di sampingnya sudah ada teks. */
@Composable
fun FyIkon(gambar: FyGambar, ket: String? = null, modifier: Modifier = Modifier, ukuran: Dp = 24.dp, warna: Color = Color.Unspecified, titik: Color = Color.Unspecified, terisi: Boolean = false) {
    val isi = terisi && gambar.adaTerisi
    val jalur = remember(gambar, isi) { PathParser().parsePathString(if (isi) gambar.isi else gambar.garis).toPath().apply { if (isi) fillType = PathFillType.EvenOdd } }
    val garis = warna.takeOrElse { LocalFyWarnaIsi.current }
    val bulat = titik.takeOrElse { FyTema.warna.blueLight }
    Canvas(modifier.size(ukuran).then(if (ket != null) Modifier.semantics { contentDescription = ket; role = Role.Image } else Modifier)) {
        scale(size.minDimension / 24f, pivot = Offset.Zero) {
            if (isi) drawPath(jalur, garis) else drawPath(jalur, garis, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            if (gambar.tr > 0f && (!isi || gambar.titikIsi)) drawCircle(bulat, gambar.tr, Offset(gambar.tx, gambar.ty))
        }
    }
}

/* ---------- Segel ---------- */

/** Bentuk segel 12 lekukan FUSIONIFY, mengisi penuh [ukuran]. */
fun fySegel(ukuran: Size, putar: Float = 0f): Path = Path().apply {
    val r = ukuran.minDimension / 2f * (44f / 47.2f); val amp = r * 3.2f / 44f
    for (i in 0..160) {
        val a = i / 160f * 2f * PI.toFloat(); val rr = r + amp * sin(12 * a)
        val x = ukuran.width / 2f + rr * cos(a + putar); val y = ukuran.height / 2f + rr * sin(a + putar)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Nilai jadi jumlah kelopak. Sudah mulai = minimal 1, dan 12 hanya kalau benar-benar selesai. */
fun fyKelopak(nilai: Number, dari: Number = 12): Int {
    val v = nilai.toDouble(); val d = dari.toDouble()
    return if (!(v > 0) || !(d > 0)) 0 else if (v >= d) 12 else floor(v / d * 12).toInt().coerceIn(1, 11)
}

/** Segel penghitung: dua belas kelopak mulai dari arah jam 12. Isi [label] kalau angkanya tidak tertulis di sampingnya. */
@Composable
fun FySegelHitung(
    nilai: Number, dari: Number = 12, modifier: Modifier = Modifier, ukuran: Dp = 40.dp, label: String? = null,
    isi: Color = FyTema.warna.blue, kosong: Color = FyTema.warna.line, tengah: Color = FyTema.warna.card,
) {
    val n = fyKelopak(nilai, dari)
    val arti = if (label == null) Modifier else Modifier.semantics {
        contentDescription = label
        progressBarRangeInfo = ProgressBarRangeInfo(min(nilai.toFloat(), dari.toFloat()).coerceAtLeast(0f), 0f..dari.toFloat().coerceAtLeast(1f))
    }
    Canvas(modifier.size(ukuran).then(arti)) { gambarSegelHitung(n, isi, kosong, tengah) }
}

internal fun DrawScope.gambarSegelHitung(n: Int, isi: Color, kosong: Color, tengah: Color) {
    val s = size.minDimension / 100f
    for (i in 0 until 12) {
        val a = (i * 30 - 75) * PI.toFloat() / 180f
        drawCircle(if (i < n) isi else kosong, 11f * s, Offset((50 + 36 * cos(a)) * s, (50 + 36 * sin(a)) * s))
    }
    drawCircle(tengah, 29f * s, Offset(50 * s, 50 * s))
}

/* ---------- Stiker ---------- */

internal val TebalGaris = 2.dp

internal fun DrawScope.sudutPx(sudut: Dp) = CornerRadius(min(sudut.toPx(), size.minDimension / 2f))

/**
 * Permukaan stiker: garis 2dp dan bayangan pejal ke bawah tanpa blur.
 * [tekan] 0 = melayang, 1 = rata menempel (bayangannya habis). Tinggi bayangan ikut dihitung di tata letak.
 */
@Composable
fun Modifier.fyStiker(warna: Color = FyTema.warna.card, sudut: Dp = FySudut.m, jatuh: Dp = 4.dp, garis: Color = FyTema.warna.edge, tekan: () -> Float = { 0f }): Modifier {
    val bayangan = FyTema.warna.edgeShadow
    return padding(bottom = jatuh)
        .drawBehind { if (jatuh > 0.dp) drawRoundRect(bayangan, Offset(0f, jatuh.toPx()), size, sudutPx(sudut)) }
        .graphicsLayer { translationY = tekan() * jatuh.toPx() }
        .drawBehind { kotakStiker(warna, garis, sudut) }
}

internal fun DrawScope.kotakStiker(warna: Color, garis: Color, sudut: Dp, tebal: Dp = TebalGaris) {
    val t = tebal.toPx(); val r = sudutPx(sudut)
    drawRoundRect(warna, cornerRadius = r)
    drawRoundRect(garis, Offset(t / 2, t / 2), Size(size.width - t, size.height - t), CornerRadius((r.x - t / 2).coerceAtLeast(0f)), style = Stroke(t))
}

/** Garis putus-putus = tempat kosong atau bekas tempelan. Jangan dipakai untuk arti lain. */
fun Modifier.fyLubang(warna: Color, sudut: Dp = FySudut.m): Modifier = drawBehind { lubang(warna, Offset.Zero, size, sudutPx(sudut).x) }

internal fun DrawScope.lubang(warna: Color, pos: Offset, ukuran: Size, radius: Float) {
    val t = TebalGaris.toPx()
    drawRoundRect(warna, pos + Offset(t / 2, t / 2), Size(ukuran.width - t, ukuran.height - t), CornerRadius((radius - t / 2).coerceAtLeast(0f)),
        style = Stroke(t, pathEffect = PathEffect.dashPathEffect(floatArrayOf(t * 2.6f, t * 2.2f))))
}
