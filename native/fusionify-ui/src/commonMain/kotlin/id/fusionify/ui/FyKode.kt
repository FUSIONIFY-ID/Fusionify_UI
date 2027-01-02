package id.fusionify.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

/** Yang bukan kode dibuang, jadi menempel "Kode kamu: 482 913" tetap benar. */
internal fun rapikanKode(teks: String, panjang: Int, angka: Boolean) = teks.filter { if (angka) it in '0'..'9' else it.isLetterOrDigit() }.uppercase().take(panjang)

/**
 * Kode verifikasi. Kotak yang masih kosong bergaris putus-putus, yang terisi jadi stiker.
 * Satu kolom asli di baliknya, jadi tempel, hapus, dan isi otomatis dari SMS tetap jalan. [onLengkap] dipanggil sekali begitu kotak terakhir terisi.
 * Kalau kodenya salah, isi [galat] dan kosongkan [nilai].
 */
@Composable
fun FyKodeOtp(nilai: String, onUbah: (String) -> Unit, label: String, modifier: Modifier = Modifier, panjang: Int = 6, onLengkap: (String) -> Unit = {}, galat: String? = null, bantuan: String? = null, angka: Boolean = true, aktif: Boolean = true) {
    val w = FyTema.warna; val g = FyTema.teks; val diam = FyTema.diam; val getar = LocalHapticFeedback.current; val sumber = remember { MutableInteractionSource() }; val fokus by sumber.collectIsFocusedAsState()
    val goyang = remember { Animatable(0f) }; val titik = LocalFyTitik.current; val sasaran = remember { FySasaran() }
    LaunchedEffect(galat) { if (galat != null) { getar.performHapticFeedback(HapticFeedbackType.Reject); if (!diam) goyang.animateTo(0f, keyframes { durationMillis = 400; -8f at 60; 8f at 140; -5f at 220; 4f at 300 }) } }
    if (titik != null) {
        LaunchedEffect(titik, fokus, galat != null) { titik.kolom(sasaran, fokus, galat != null) }
        DisposableEffect(titik) { onDispose { titik.lupakan(sasaran) } }
    }
    Column(modifier.tampilUtuh(fokus, galat).alpha(if (aktif) 1f else 0.5f), Arrangement.spacedBy(8.dp)) {
        Row(Modifier.clearAndSetSemantics { }, Arrangement.spacedBy(7.dp), Alignment.CenterVertically) { FyTeks(label, gaya = g.tebal); Box(Modifier.size(11.dp).fySasaran(sasaran)) }
        BasicTextField(
            TextFieldValue(nilai, TextRange(nilai.length)), { v -> val baru = rapikanKode(v.text, panjang, angka); if (baru != nilai) { onUbah(baru); if (baru.length == panjang) onLengkap(baru) } },
            Modifier.fillMaxWidth().semantics { contentDescription = "$label, $panjang digit"; if (angka) contentType = ContentType.SmsOtpCode; if (galat != null) error(galat) },
            enabled = aktif, singleLine = true, interactionSource = sumber, cursorBrush = SolidColor(Color.Transparent), textStyle = g.isi.copy(color = Color.Transparent, fontSize = 1.sp),
            keyboardOptions = KeyboardOptions(if (angka) KeyboardCapitalization.Unspecified else KeyboardCapitalization.Characters, autoCorrectEnabled = false, keyboardType = if (angka) KeyboardType.Number else KeyboardType.Ascii, imeAction = ImeAction.Done),
            decorationBox = { kolom ->
                BoxWithConstraints(Modifier.graphicsLayer { translationX = goyang.value.dp.toPx() }) {
                    val jarak = 8.dp; val pisah = panjang == 6; val sela = jarak * (panjang - 1) + if (pisah) 18.dp else 0.dp
                    val kotak = ((maxWidth - sela) / panjang).coerceAtMost(54.dp)
                    Row(Modifier.clearAndSetSemantics { }, Arrangement.spacedBy(jarak), Alignment.CenterVertically) {
                        for (i in 0 until panjang) {
                            if (pisah && i == 3) Box(Modifier.width(10.dp).height(2.dp).drawBehind { drawRect(w.line) })
                            val isi = nilai.getOrNull(i); val kini = fokus && i == nilai.length.coerceAtMost(panjang - 1); val garis = if (galat != null) w.danger else if (kini) w.textBlue else w.edge
                            val p by animateFloatAsState(if (isi != null) 1f else 0f, tween(if (diam || isi == null) 0 else 160))
                            Box(Modifier.size(kotak, 60.dp).graphicsLayer { val s = 1f + 0.12f * p * (1 - p) * 4; scaleX = s; scaleY = s }.drawBehind {
                                val alas = androidx.compose.ui.geometry.Size(size.width, size.height - 4.dp.toPx())
                                if (isi == null && !kini) lubang(if (galat != null) w.danger else w.ink3, Offset.Zero, alas, 14.dp.toPx())
                                else {
                                    if (isi != null) drawRoundRect(w.edgeShadow, Offset(0f, 4.dp.toPx()), alas, androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()))
                                    drawRoundRect(if (isi != null) w.surface else w.field, size = alas, cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()))
                                    val t = (if (kini) 3.dp else TebalGaris).toPx(); drawRoundRect(garis, Offset(t / 2, t / 2), androidx.compose.ui.geometry.Size(alas.width - t, alas.height - t), androidx.compose.ui.geometry.CornerRadius(14.dp.toPx() - t / 2), style = androidx.compose.ui.graphics.drawscope.Stroke(t))
                                }
                            }, Alignment.Center) { if (isi != null) FyTeks("$isi", Modifier.graphicsLayer { translationY = -2.dp.toPx() }, g.angka) }
                        }
                    }
                    Box(Modifier.size(1.dp)) { kolom() }
                }
            },
        )
        PesanKolom(galat, bantuan)
    }
}

/** "Belum dapat kode? Kirim ulang" dengan hitung mundur segel. Ganti [kunci] (mis. jumlah kiriman) untuk menghitung dari awal lagi. */
@Composable
fun FyKirimUlang(onKirim: () -> Unit, modifier: Modifier = Modifier, detik: Int = 30, kunci: Any? = null) {
    val b = FyTema.bahasa; var ke by remember(kunci) { mutableIntStateOf(0) }; var sisa by remember(kunci) { mutableIntStateOf(detik) }
    // Dihitung dari jam, bukan dari banyaknya jeda, jadi tetap benar setelah aplikasinya sempat ditinggal membuka SMS
    LaunchedEffect(kunci, ke) { val t0 = TimeSource.Monotonic.markNow(); while (true) { sisa = (detik - t0.elapsedNow().inWholeSeconds.toInt()).coerceAtLeast(0); if (sisa == 0) break; delay(250) } }
    Row(modifier, Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        FyTeks(b.belumDapatKode, gaya = FyTema.teks.kecil, warna = FyTema.warna.ink2)
        if (sisa > 0) { FySegelHitung(sisa, detik, ukuran = 26.dp, tengah = FyTema.warna.paper); FyTeks("${b.kirimUlang} (${sisa / 60}:${(sisa % 60).toString().padStart(2, '0')})", gaya = FyTema.teks.kecil, warna = FyTema.warna.ink2) }
        else FyTombolTeks(b.kirimUlang, { ke++; sisa = detik; onKirim() })
    }
}
