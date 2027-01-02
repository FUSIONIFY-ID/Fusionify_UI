package id.fusionify.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.fusionify.ui.aset.*
import id.fusionify.ui.aset.Res
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.imageResource

/** Kartu stiker. Dengan [onClick] kartunya bisa ditekan dan menempel rata saat disentuh. */
@Composable
fun FyKartu(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, warna: Color = FyTema.warna.card, sudut: Dp = FySudut.m, jatuh: Dp = if (onClick != null) 5.dp else 4.dp, isi: Color = Color.Unspecified, content: @Composable BoxScope.() -> Unit) {
    val sumber = remember { MutableInteractionSource() }; val ditekan by sumber.collectIsPressedAsState()
    val tekan by tinggiStiker(sumber, ditekan, onClick != null)
    CompositionLocalProvider(LocalFyWarnaIsi provides isi.takeOrElse { FyTema.warna.ink }) {
        Box(modifier.then(if (onClick != null) Modifier.clickable(sumber, null, role = Role.Button, onClick = onClick).tangan().fyFokus(sumber, sudut) else Modifier).fyStiker(warna, sudut, jatuh) { tekan }, content = content)
    }
}

/** Status produk. Tulis apa adanya, jangan dinaikkan. */
enum class FyStatus { Aktif, Beta, Dikembangkan, Direncanakan, Berakhir }

@Composable
fun FyChip(teks: String, status: FyStatus, modifier: Modifier = Modifier) {
    val w = FyTema.warna
    val (latar, tinta) = when (status) { FyStatus.Aktif -> w.goBg to w.go; FyStatus.Beta -> w.betaBg to w.beta; FyStatus.Dikembangkan -> w.wipBg to w.wip; FyStatus.Direncanakan -> w.planBg to w.plan; FyStatus.Berakhir -> w.eosBg to w.eos }
    Row(modifier.background(latar, CircleShape).padding(horizontal = 11.dp, vertical = 5.dp), Arrangement.spacedBy(7.dp), Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).background(tinta, CircleShape)); FyTeks(teks, gaya = FyTema.teks.label, warna = tinta, maksBaris = 1)
    }
}

/** Label wajib untuk angka atau isi contoh. */
@Composable
fun FyLabelContoh(modifier: Modifier = Modifier, teks: String = "Data contoh") =
    FyTeks(teks, modifier.background(FyTema.warna.betaBg, CircleShape).padding(horizontal = 11.dp, vertical = 5.dp), FyTema.teks.label, FyTema.warna.beta, maksBaris = 1)

/** Chip saringan yang bisa dipilih. Terpilih = biru dan rata. */
@Composable
fun FyChipPilih(teks: String, terpilih: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val w = FyTema.warna; val sumber = remember { MutableInteractionSource() }
    Box(modifier.selectable(terpilih, sumber, null, role = Role.Checkbox, onClick = onClick).tangan().fyFokus(sumber, 99.dp).padding(vertical = 4.dp)
        .drawBehind { kotakStiker(if (terpilih) w.blue else w.card, w.edge, 99.dp) }.defaultMinSize(minHeight = 40.dp).padding(horizontal = 15.dp), Alignment.Center) {
        FyTeks(teks, gaya = FyTema.teks.kecil, warna = if (terpilih) w.onDark else w.ink, maksBaris = 1)
    }
}

@Composable
fun FyLencana(jumlah: Int, modifier: Modifier = Modifier) = Box(modifier.background(FyTema.warna.dangerFill, CircleShape).defaultMinSize(20.dp, 20.dp).padding(horizontal = 5.dp), Alignment.Center) {
    FyTeks(if (jumlah > 99) "99+" else jumlah.toString(), gaya = FyTema.teks.label.copy(letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified), warna = FyTema.warna.onDark)
}

/** Tombol berupa teks bergaris bawah, untuk aksi kecil di dalam baris. */
@Composable
fun FyTombolTeks(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, warna: Color = FyTema.warna.textBlueDeep) {
    val sumber = remember { MutableInteractionSource() }
    Box(modifier.clickable(sumber, null, role = Role.Button, onClick = onClick).tangan().fyFokus(sumber, 12.dp).defaultMinSize(48.dp, 48.dp).padding(horizontal = 10.dp), Alignment.Center) {
        FyTeks(teks, gaya = FyTema.teks.kecil.copy(fontWeight = FyTema.teks.tebal.fontWeight, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline), warna = warna, maksBaris = 1)
    }
}

/** Inisial di dalam segel, pengganti foto profil. */
@Composable
fun FyAvatar(nama: String, modifier: Modifier = Modifier, ukuran: Dp = 46.dp) {
    val w = FyTema.warna; val huruf = nama.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    Box(modifier.size(ukuran).clearAndSetSemantics { }.drawBehind { drawPath(fySegel(size), w.blue) }, Alignment.Center) { FyTeks(huruf, gaya = FyTema.teks.tebal, warna = w.onDark) }
}

/** Isi baris daftar: ikon atau avatar, judul, keterangan, lalu akhiran (tombol, angka, chip). */
@Composable
fun FyIsiBaris(judul: String, modifier: Modifier = Modifier, ket: String? = null, awal: (@Composable () -> Unit)? = null, akhir: (@Composable () -> Unit)? = null) =
    Row(modifier.fillMaxWidth().defaultMinSize(minHeight = 64.dp).padding(start = 16.dp, end = if (akhir != null) 8.dp else 16.dp, top = 8.dp, bottom = 8.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        awal?.invoke()
        Column(Modifier.weight(1f)) { FyTeks(judul, gaya = FyTema.teks.tebal); if (ket != null) FyTeks(ket, gaya = FyTema.teks.kecil, warna = FyTema.warna.ink2) }
        akhir?.invoke()
    }

/* ---------- Progres ---------- */

@Composable
fun FyKemajuan(nilai: Float, label: String, modifier: Modifier = Modifier) {
    val w = FyTema.warna; val p by animateFloatAsState(nilai.coerceIn(0f, 1f), tween(if (FyTema.diam) 0 else 300))
    Box(modifier.fillMaxWidth().height(16.dp).semantics { contentDescription = label; progressBarRangeInfo = ProgressBarRangeInfo(nilai.coerceIn(0f, 1f), 0f..1f) }.drawBehind {
        kotakStiker(w.surface2, w.edge, 99.dp); if (p > 0f) drawRoundRect(w.blue, Offset(TebalGaris.toPx(), TebalGaris.toPx()), Size(((size.width - 2 * TebalGaris.toPx()) * p).coerceAtLeast(size.height - 2 * TebalGaris.toPx()), size.height - 2 * TebalGaris.toPx()), sudutPx(99.dp))
    })
}

/** Memuat tanpa tahu lamanya: kelopak segel terisi berputar. */
@Composable
fun FyPemuat(modifier: Modifier = Modifier, ukuran: Dp = 48.dp, label: String = FyTema.bahasa.sedangBekerja) {
    var n by remember { mutableIntStateOf(1) }
    LaunchedEffect(Unit) { while (true) { delay(110); n = (n + 1) % 13 } }
    FySegelHitung(n, modifier = modifier.semantics { contentDescription = label; progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }, ukuran = ukuran, tengah = FyTema.warna.paper)
}

/* ---------- Maskot ---------- */

enum class FyPose(internal val gambar: DrawableResource) {
    Senang(Res.drawable.fy_maskot_happy), Kedip(Res.drawable.fy_maskot_wink), Malu(Res.drawable.fy_maskot_shy), Marah(Res.drawable.fy_maskot_angry),
    Lelah(Res.drawable.fy_maskot_tired), Bingung(Res.drawable.fy_maskot_confused), Menangis(Res.drawable.fy_maskot_cry), Kacamata(Res.drawable.fy_maskot_glasses),
    Papan(Res.drawable.fy_maskot_sign), Sambut(Res.drawable.fy_maskot_welcome), Memuat(Res.drawable.fy_maskot_loading), Kosong(Res.drawable.fy_maskot_empty),
    Dibayar(Res.drawable.fy_maskot_paid), GagalBayar(Res.drawable.fy_maskot_pay_failed), Offline(Res.drawable.fy_maskot_offline),
}

@Composable
fun FyMaskot(pose: FyPose, modifier: Modifier = Modifier, tinggi: Dp = 160.dp, ket: String? = null) {
    val g = imageResource(pose.gambar); val px = with(LocalDensity.current) { tinggi.roundToPx() }
    Image(remember(g, px) { BitmapPainter(g.diperkecil(px)) }, ket, modifier.height(tinggi))
}

/**
 * Gambar dikecilkan setengah demi setengah sampai kurang dari dua kali [tinggi] piksel.
 * Sekali kecil langsung jauh membuat garisnya putus-putus, terutama di komputer tanpa kartu grafis.
 */
fun ImageBitmap.diperkecil(tinggi: Int): ImageBitmap {
    var g = this; val cat = Paint().apply { filterQuality = FilterQuality.Low }
    while (tinggi > 0 && g.height >= tinggi * 2 && g.width > 1) {
        val b = ImageBitmap((g.width + 1) / 2, (g.height + 1) / 2)
        Canvas(b).drawImageRect(g, dstSize = IntSize(b.width, b.height), paint = cat); g = b
    }
    return g
}

/** Gelembung bicara maskot, ditulis tangan. */
@Composable
fun FyGelembung(teks: String, modifier: Modifier = Modifier) = Box(modifier.fyStiker(FyTema.warna.card, 18.dp, 3.dp).padding(horizontal = 16.dp, vertical = 9.dp)) { FyTeks(teks, gaya = FyTema.teks.tangan, warna = FyTema.warna.textBlueDeep) }

/** Keadaan kosong, galat, atau selesai: maskot, satu kalimat, satu tombol langkah berikutnya. */
@Composable
fun FyKeadaan(pose: FyPose, judul: String, ket: String, modifier: Modifier = Modifier, aksi: String? = null, onAksi: () -> Unit = {}) =
    Column(modifier.fillMaxWidth().padding(20.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        FyMaskot(pose, tinggi = 150.dp); FyTeks(judul, gaya = FyTema.teks.judulS, rata = TextAlign.Center); FyTeks(ket, Modifier.widthIn(max = 360.dp), warna = FyTema.warna.ink2, rata = TextAlign.Center)
        if (aksi != null) FyTombol(aksi, onAksi, Modifier.padding(top = 6.dp), kecil = true)
    }

/* ---------- Lembar bawah dan dialog ---------- */

internal expect fun sifatLembar(): DialogProperties

/** Lembar dari bawah layar. Ditutup dengan tarik ke bawah, tombol, sentuh di luar, atau tombol kembali. */
@Composable
fun FyLembar(terbuka: Boolean, onTutup: () -> Unit, judul: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    DasarLembar(terbuka, onTutup, judul, modifier, Alignment.Start, { Row(verticalAlignment = Alignment.CenterVertically) { FyJudul(judul, Modifier.weight(1f), FyTema.teks.judulS); FyTombolIkon(FyGambar.Tutup, FyTema.bahasa.tutup, onTutup) } }, content = content)

@Composable
private fun DasarLembar(terbuka: Boolean, onTutup: () -> Unit, judul: String, modifier: Modifier, rata: Alignment.Horizontal, kepala: @Composable () -> Unit, gulir: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    var ada by remember { mutableStateOf(false) }; var naik by remember { mutableStateOf(false) }
    LaunchedEffect(terbuka) { if (terbuka) ada = true else naik = false }
    if (!ada) return
    val lama = if (FyTema.diam) 0 else 240
    Dialog(onTutup, sifatLembar()) {
        LaunchedEffect(Unit) { naik = true }
        val p by animateFloatAsState(if (naik && terbuka) 1f else 0f, tween(lama)) { if (it == 0f) ada = false }
        var tarik by remember { mutableFloatStateOf(0f) }; val w = FyTema.warna
        Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null, onClick = onTutup), Alignment.BottomCenter) {
            FyLayar(sendiri = true, modifier = modifier.statusBarsPadding().padding(top = 24.dp).widthIn(max = 560.dp).fillMaxWidth().graphicsLayer { translationY = (1 - p) * size.height + tarik }
                .drawBehind { val r = FySudut.l; val lebih = size.height + r.toPx(); drawRoundRect(w.card, size = Size(size.width, lebih), cornerRadius = sudutPx(r)); val t = TebalGaris.toPx(); drawRoundRect(w.edge, Offset(t / 2, t / 2), Size(size.width - t, lebih), sudutPx(r), style = Stroke(t)) }
                .clickable(remember { MutableInteractionSource() }, null) { }.semantics { paneTitle = judul }) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(start = 20.dp, end = 20.dp, bottom = 20.dp), Arrangement.spacedBy(14.dp)) {
                    Column(Modifier.fillMaxWidth().draggable(rememberDraggableState { tarik = (tarik + it).coerceAtLeast(0f) }, Orientation.Vertical, onDragStopped = { laju -> if (tarik > 300f || laju > 1800f) onTutup() else tarik = 0f })) {
                        Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp).size(46.dp, 5.dp).background(w.line, CircleShape))
                        kepala()
                    }
                    Column(Modifier.weight(1f, fill = false).then(if (gulir) Modifier.verticalScroll(rememberScrollState(), flingBehavior = fyLuncur()) else Modifier).padding(bottom = 4.dp), Arrangement.spacedBy(14.dp), rata, content)
                }
            }
        }
    }
}

/** Tempat memilih sesuatu: lembar dari bawah di HP, kartu di tengah mulai 600dp. [gulir] false kalau isinya punya daftar yang bergulir sendiri. */
@Composable
internal fun WadahPilih(terbuka: Boolean, onTutup: () -> Unit, judul: String, lebarMaks: Dp, gulir: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val k = LocalWindowInfo.current.containerSize; val lebar = with(LocalDensity.current) { k.width.toDp() }
    val kepala: @Composable () -> Unit = { Row(verticalAlignment = Alignment.CenterVertically) { FyJudul(judul, Modifier.weight(1f), FyTema.teks.judulS); FyTombolIkon(FyGambar.Tutup, FyTema.bahasa.tutup, onTutup) } }
    if (lebar < FyKelas.sedang) DasarLembar(terbuka, onTutup, judul, Modifier, Alignment.Start, kepala, gulir, content)
    else if (terbuka) Dialog(onTutup, sifatLembar()) {
        Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null, onClick = onTutup).padding(24.dp), Alignment.Center) {
            FyLayar(Modifier.widthIn(max = lebarMaks).clickable(remember { MutableInteractionSource() }, null) { }.semantics { paneTitle = judul }, sendiri = true) {
                CompositionLocalProvider(LocalFyWarnaIsi provides FyTema.warna.ink) {
                    Column(Modifier.fyStiker(FyTema.warna.card, FySudut.l, 6.dp).then(if (gulir) Modifier.verticalScroll(rememberScrollState(), flingBehavior = fyLuncur()) else Modifier).padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 20.dp), Arrangement.spacedBy(14.dp)) { kepala(); content() }
                }
            }
        }
    }
}

/**
 * Pertanyaan singkat dengan maskot: lembar dari bawah di HP, kartu kecil di tengah mulai 600dp.
 * [tombol] ditulis dari yang utama. Jawaban yang aman selalu ada, dan sama dengan menutupnya ([onTutup]).
 */
@Composable
fun FyTanya(terbuka: Boolean, onTutup: () -> Unit, judul: String, isi: String, pose: FyPose? = FyPose.Bingung, tambahan: (@Composable () -> Unit)? = null, tombol: @Composable (Modifier) -> Unit) {
    val k = LocalWindowInfo.current.containerSize; val (lebar, tinggi) = with(LocalDensity.current) { k.width.toDp() to k.height.toDp() }
    val badan: @Composable ColumnScope.() -> Unit = {
        if (pose != null && tinggi >= 480.dp) FyMaskot(pose, tinggi = 120.dp)
        Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) { FyTeks(judul, gaya = FyTema.teks.judulS, rata = TextAlign.Center); FyTeks(isi, warna = FyTema.warna.ink2, rata = TextAlign.Center); tambahan?.invoke() }
        // HP mendatar: tombolnya berjajar supaya semuanya terlihat
        if (tinggi >= 480.dp) Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) { tombol(Modifier.fillMaxWidth()) } else Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) { tombol(Modifier.weight(1f)) }
    }
    if (lebar < FyKelas.sedang) DasarLembar(terbuka, onTutup, judul, Modifier, Alignment.CenterHorizontally, { Box(Modifier.height(8.dp)) }, content = badan)
    else if (terbuka) Dialog(onTutup, if (tinggi < 480.dp) sifatLembar() else DialogProperties()) {
        FyKartu(Modifier.widthIn(max = if (tinggi < 480.dp) 560.dp else 400.dp).semantics { paneTitle = judul }, sudut = FySudut.l, jatuh = 6.dp) { FyLayar(sendiri = true) { Column(Modifier.verticalScroll(rememberScrollState(), flingBehavior = fyLuncur()).padding(22.dp), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally, badan) } }
    }
}

/** Konfirmasi untuk hal yang tidak bisa dibatalkan. */
@Composable
fun FyDialog(terbuka: Boolean, onTutup: () -> Unit, judul: String, isi: String, setuju: String, onSetuju: () -> Unit, bahaya: Boolean = false, pose: FyPose? = if (bahaya) FyPose.Bingung else null) {
    if (!terbuka) return
    Dialog(onDismissRequest = onTutup) {
        FyKartu(Modifier.widthIn(max = 400.dp).semantics { paneTitle = judul }, sudut = FySudut.l, jatuh = 6.dp) {
            Column(Modifier.verticalScroll(rememberScrollState(), flingBehavior = fyLuncur()).padding(22.dp), Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally) {
                if (pose != null) FyMaskot(pose, tinggi = 120.dp)
                FyTeks(judul, gaya = FyTema.teks.judulS, rata = TextAlign.Center); FyTeks(isi, warna = FyTema.warna.ink2, rata = TextAlign.Center)
                FyTombol(setuju, { onSetuju(); onTutup() }, Modifier.fillMaxWidth().padding(top = 6.dp), if (bahaya) FyRupa.Bahaya else FyRupa.Utama)
                FyTombol(FyTema.bahasa.batal, onTutup, Modifier.fillMaxWidth(), FyRupa.Garis)
            }
        }
    }
}
