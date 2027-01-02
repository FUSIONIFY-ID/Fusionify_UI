package id.fusionify.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Kolom isian. Titik layar datang ke akhir labelnya saat difokus, dan merah selama [galat] berisi pesan.
 * Tampilkan [galat] saat dikirim atau setelah kolomnya ditinggalkan, dan hapus begitu isinya benar.
 */
@Composable
fun FyKolom(
    nilai: String, onUbah: (String) -> Unit, label: String, modifier: Modifier = Modifier, petunjuk: String = "", galat: String? = null, bantuan: String? = null,
    ikon: FyGambar? = null, sandi: Boolean = false, aktif: Boolean = true, satuBaris: Boolean = true, labelTampil: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default, keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val w = FyTema.warna; val g = FyTema.teks; val b = FyTema.bahasa
    val sumber = remember { MutableInteractionSource() }
    val fokus by sumber.collectIsFocusedAsState()
    val titik = if (labelTampil) LocalFyTitik.current else null
    val sasaran = remember { FySasaran() }
    var terlihat by rememberSaveable { mutableStateOf(false) }
    if (titik != null) {
        LaunchedEffect(titik, fokus, galat != null) { titik.kolom(sasaran, fokus, galat != null) }
        DisposableEffect(titik) { onDispose { titik.lupakan(sasaran) } }
    }
    Column(modifier.tampilUtuh(fokus && satuBaris && labelTampil, galat).alpha(if (aktif) 1f else 0.5f), Arrangement.spacedBy(6.dp)) {
        if (labelTampil) Row(Modifier.clearAndSetSemantics { }, verticalAlignment = Alignment.CenterVertically) {
            FyTeks(label, gaya = g.tebal); Spacer(Modifier.width(7.dp)); Box(Modifier.size(11.dp).fySasaran(sasaran))
        }
        BasicTextField(
            nilai, onUbah, Modifier.fillMaxWidth().semantics { contentDescription = label; if (galat != null) error(galat) },
            enabled = aktif, singleLine = satuBaris, interactionSource = sumber, cursorBrush = SolidColor(w.textBlue), textStyle = g.isi.copy(color = w.ink),
            keyboardOptions = if (sandi) keyboardOptions.copy(keyboardType = KeyboardType.Password, autoCorrectEnabled = false) else keyboardOptions, keyboardActions = keyboardActions,
            visualTransformation = if (sandi && !terlihat) PasswordVisualTransformation() else VisualTransformation.None,
            decorationBox = { isi ->
                Row(
                    Modifier.drawBehind { kotakStiker(w.field, if (galat != null) w.danger else if (fokus) w.textBlue else w.edge, FySudut.m, if (fokus) 3.dp else TebalGaris) }
                        .defaultMinSize(minHeight = 54.dp).padding(start = 16.dp, end = if (sandi || ikon == FyGambar.Cari) 4.dp else 16.dp),
                    Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
                ) {
                    if (ikon != null) FyIkon(ikon, warna = w.ink2, ukuran = 22.dp)
                    Box(Modifier.weight(1f).padding(vertical = if (satuBaris) 0.dp else 14.dp), if (satuBaris) Alignment.CenterStart else Alignment.TopStart) {
                        if (nilai.isEmpty() && petunjuk.isNotEmpty()) FyTeks(petunjuk, Modifier.clearAndSetSemantics { }, warna = w.placeholder, maksBaris = 1)
                        isi()
                    }
                    if (sandi) FyTombolIkon(if (terlihat) FyGambar.Sembunyi else FyGambar.Lihat, if (terlihat) b.sembunyikanSandi else b.lihatSandi, { terlihat = !terlihat })
                    else if (ikon == FyGambar.Cari && nilai.isNotEmpty()) FyTombolIkon(FyGambar.Tutup, b.hapusTeks, { onUbah("") })
                }
            },
        )
        PesanKolom(galat, bantuan)
    }
}

/** Kolom yang isinya dipilih, bukan diketik: seluruh kolomnya satu tombol. [terbuka] = tempat memilihnya sedang tampil. */
@Composable
internal fun KolomPilih(isi: String, petunjuk: String, label: String, ikon: FyGambar, terbuka: Boolean, onBuka: () -> Unit, modifier: Modifier, galat: String?, bantuan: String?, aktif: Boolean) {
    val w = FyTema.warna; val g = FyTema.teks; val sumber = remember { MutableInteractionSource() }
    val titik = LocalFyTitik.current; val sasaran = remember { FySasaran() }
    if (titik != null) {
        LaunchedEffect(titik, terbuka, galat != null) { titik.kolom(sasaran, terbuka, galat != null) }
        DisposableEffect(titik) { onDispose { titik.lupakan(sasaran) } }
    }
    Column(modifier.alpha(if (aktif) 1f else 0.5f), Arrangement.spacedBy(6.dp)) {
        Row(Modifier.clearAndSetSemantics { }, verticalAlignment = Alignment.CenterVertically) { FyTeks(label, gaya = g.tebal); Spacer(Modifier.width(7.dp)); Box(Modifier.size(11.dp).fySasaran(sasaran)) }
        Row(
            Modifier.fillMaxWidth().clickable(sumber, null, aktif, role = Role.DropdownList, onClick = onBuka).tangan(aktif).fyFokus(sumber, FySudut.m)
                .semantics(mergeDescendants = true) { contentDescription = label; stateDescription = isi.ifEmpty { petunjuk }; if (galat != null) error(galat) }
                .drawBehind { kotakStiker(w.field, if (galat != null) w.danger else if (terbuka) w.textBlue else w.edge, FySudut.m, if (terbuka) 3.dp else TebalGaris) }
                .defaultMinSize(minHeight = 54.dp).padding(start = 16.dp, end = 14.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
        ) {
            FyTeks(isi.ifEmpty { petunjuk }, Modifier.weight(1f).clearAndSetSemantics { }, warna = if (isi.isEmpty()) w.placeholder else w.ink, maksBaris = 1)
            FyIkon(ikon, warna = w.textBlue, ukuran = 22.dp)
        }
        PesanKolom(galat, bantuan)
    }
}

/** Saat kolomnya dipakai, seluruhnya digulir masuk layar termasuk pesan di bawahnya. Tanpa ini pesan galatnya tertutup papan ketik, karena yang dijaga sistem cuma kotak isiannya. */
@Composable
internal fun Modifier.tampilUtuh(dipakai: Boolean, galat: String?): Modifier {
    val bawa = remember { BringIntoViewRequester() }; var ukuran by remember { mutableStateOf(IntSize.Zero) }
    val papan = WindowInsets.ime; val d = LocalDensity.current
    LaunchedEffect(dipakai, galat) {
        if (dipakai) snapshotFlow { papan.getBottom(d) to ukuran }.collectLatest { (_, u) -> delay(80); bawa.bringIntoView(Rect(0f, 0f, u.width.toFloat(), u.height + with(d) { 14.dp.toPx() })) }
    }
    return bringIntoViewRequester(bawa).onSizeChanged { ukuran = it }
}

@Composable
internal fun PesanKolom(galat: String?, bantuan: String?) {
    val w = FyTema.warna; val g = FyTema.teks
    if (galat != null) Row(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
        FyIkon(FyGambar.Galat, ukuran = 18.dp, warna = w.danger, titik = w.danger); FyTeks(galat, gaya = g.kecil, warna = w.danger)
    } else if (bantuan != null) FyTeks(bantuan, gaya = g.kecil, warna = w.ink2)
}

/** Kolom cari satu baris, tanpa label yang terlihat. */
@Composable
fun FyKolomCari(nilai: String, onUbah: (String) -> Unit, petunjuk: String, modifier: Modifier = Modifier) =
    FyKolom(nilai, onUbah, petunjuk, modifier, petunjuk, ikon = FyGambar.Cari, labelTampil = false)

@Composable
private fun BarisPilih(nyala: Boolean, onUbah: (Boolean) -> Unit, peran: Role, label: String, ket: String?, modifier: Modifier, aktif: Boolean, kontrolDulu: Boolean, kontrol: @Composable () -> Unit) {
    val sumber = remember { MutableInteractionSource() }; val getar = LocalHapticFeedback.current
    Row(
        modifier.alpha(if (aktif) 1f else 0.5f).toggleable(nyala, sumber, null, aktif, peran) { getar.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff); onUbah(it) }.tangan(aktif).fyFokus(sumber, 12.dp).defaultMinSize(minHeight = 52.dp).padding(vertical = 6.dp),
        Arrangement.spacedBy(14.dp), Alignment.CenterVertically,
    ) {
        if (kontrolDulu) kontrol()
        Column(Modifier.weight(1f)) {
            FyTeks(label, gaya = if (ket != null) FyTema.teks.tebal else FyTema.teks.isi)
            if (ket != null) FyTeks(ket, gaya = FyTema.teks.kecil, warna = FyTema.warna.ink2)
        }
        if (!kontrolDulu) kontrol()
    }
}

/** Sakelar: dua lubang, satu stiker. Lubang yang kosong terlihat sebagai bekas tempelan. */
@Composable
fun FySakelar(nyala: Boolean, onUbah: (Boolean) -> Unit, label: String, modifier: Modifier = Modifier, ket: String? = null, aktif: Boolean = true) {
    val w = FyTema.warna; val gelap = FyTema.gelap
    val p by animateFloatAsState(if (nyala) 1f else 0f, tween(if (FyTema.diam) 0 else 240))
    BarisPilih(nyala, onUbah, Role.Switch, label, ket, modifier, aktif, false) {
        Canvas(Modifier.size(56.dp, 32.dp)) {
            val d = 26.dp.toPx(); val jalan = size.width - d; val y = 1.dp.toPx()
            lubang(w.ink3, Offset(if (p < 0.5f) jalan else 0f, y), Size(d, d), d / 2)
            val angkat = sin(p * PI.toFloat()); val r = d / 2 * (1 + 0.14f * angkat); val pusat = Offset(jalan * p + d / 2, y + d / 2 - 4.dp.toPx() * angkat)
            drawCircle(w.edgeShadow, r, pusat + Offset(0f, 3.dp.toPx() * (1 + angkat)))
            drawCircle(if (p >= 0.5f) w.blue else w.card, r, pusat)
            drawCircle(if (gelap && p < 0.5f) w.ink3 else w.edge, r - 1.dp.toPx(), pusat, style = Stroke(TebalGaris.toPx())) // di tema gelap garis biasa terlalu samar di atas kartu
        }
    }
}

/** Centang: lubang kosong, lalu stikernya ditempel. */
@Composable
fun FyCentang(nyala: Boolean, onUbah: (Boolean) -> Unit, label: String, modifier: Modifier = Modifier, aktif: Boolean = true) {
    val w = FyTema.warna
    val p by animateFloatAsState(if (nyala) 1f else 0f, tween(if (FyTema.diam || !nyala) 0 else 220))
    BarisPilih(nyala, onUbah, Role.Checkbox, label, null, modifier, aktif, true) {
        Box(Modifier.size(28.dp).fyLubang(w.ink3, 9.dp)) {
            if (nyala) Canvas(Modifier.matchParentSize().graphicsLayer { val s = 1.45f - 0.45f * p; scaleX = s; scaleY = s; rotationZ = -10f * (1 - p); alpha = p.coerceAtLeast(0.2f) }) {
                kotakStiker(w.blue, w.edge, 9.dp); val s = size.width / 28f
                drawPath(Path().apply { moveTo(8 * s, 14.4f * s); lineTo(12.4f * s, 18.8f * s); lineTo(20.2f * s, 9.8f * s) }, w.onDark, style = Stroke(2.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}
