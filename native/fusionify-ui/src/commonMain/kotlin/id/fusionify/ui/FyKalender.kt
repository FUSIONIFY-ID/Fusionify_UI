package id.fusionify.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pilih bulan dengan segel: dua belas kelopak, satu kelopak satu bulan, Januari di arah jam 12.
 * Kelopak terisi dari Januari sampai bulan yang dipilih, sama seperti segel hitungan lain.
 */
@Composable
fun FySegelBulan(tahun: Int, bulan: Int, onUbah: (tahun: Int, bulan: Int, selesai: Boolean) -> Unit, modifier: Modifier = Modifier, min: FyTanggal? = null, maks: FyTanggal? = null) {
    val w = FyTema.warna; val b = FyTema.bahasa; val getar = LocalHapticFeedback.current
    fun boleh(t: Int, m: Int) = (min == null || t * 12 + m >= min.tahun * 12 + min.bulan) && (maks == null || t * 12 + m <= maks.tahun * 12 + maks.bulan)
    val kelopak = 54.dp; val jari = 104.dp; val sisi = jari * 2 + kelopak
    Box(modifier.size(sisi + 4.dp), Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FyTombolIkon(FyGambar.ChevronKiri, b.tahunLalu, { onUbah(tahun - 1, bulan, false) }, aktif = (1..12).any { boleh(tahun - 1, it) })
            FyTeks("$tahun", Modifier.semantics { liveRegion = LiveRegionMode.Polite }, FyTema.teks.angka, rata = TextAlign.Center)
            FyTombolIkon(FyGambar.ChevronKanan, b.tahunDepan, { onUbah(tahun + 1, bulan, false) }, aktif = (1..12).any { boleh(tahun + 1, it) })
        }
        for (m in 1..12) {
            val sudut = (m - 1) * PI / 6 - PI / 2; val pilih = m == bulan; val bisa = boleh(tahun, m); val sumber = remember(m) { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState()
            val besar by animateFloatAsState(if (pilih) 1f else if (disorot && bisa) 0.97f else 0.92f, tween(if (FyTema.diam) 0 else 160))
            Box(Modifier.offset((jari.value * cos(sudut)).dp, (jari.value * sin(sudut)).dp).size(kelopak).alpha(if (bisa) 1f else 0.4f)
                .clickable(sumber, null, bisa, role = Role.Button) { getar.performHapticFeedback(HapticFeedbackType.SegmentTick); onUbah(tahun, m, true) }.tangan(bisa).fyFokus(sumber, 99.dp, 0.dp)
                .semantics { contentDescription = "${b.bulan[m - 1]} $tahun"; selected = pilih }
                .drawBehind {
                    val r = size.minDimension / 2 * besar
                    drawCircle(if (pilih) w.blue else if (m < bulan) w.surface2 else w.surface, r)
                    if (pilih) drawCircle(w.edge, r - 1.dp.toPx(), style = Stroke(TebalGaris.toPx()))
                }, Alignment.Center) {
                FyTeks(b.bulan[m - 1].take(3), Modifier.clearAndSetSemantics { }, FyTema.teks.label.copy(letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified), if (pilih) w.onDark else if (m < bulan) w.textBlueDeep else w.ink2)
            }
        }
    }
}

/**
 * Kalender satu atau dua bulan. Untuk kolom form pakai [FyPilihTanggal] atau [FyPilihRentang]; ini untuk kalender yang selalu terlihat.
 * Papan ketik: panah pindah hari, Page Up/Down pindah bulan, Home/End awal dan akhir bulan, Enter memilih.
 * [penanda] = hari yang diberi titik kecil, mis. hari yang punya acara.
 */
@Composable
fun FyKalender(
    mulai: FyTanggal?, onPilih: (FyTanggal) -> Unit, modifier: Modifier = Modifier, selesai: FyTanggal? = null, min: FyTanggal? = null, maks: FyTanggal? = null,
    duaBulan: Boolean = false, mulaiSenin: Boolean = false, penanda: (FyTanggal) -> Boolean = { false },
) {
    val w = FyTema.warna; val b = FyTema.bahasa; val kini = remember { FyTanggal.hariIni() }
    fun jepit(t: FyTanggal) = if (min != null && t < min) min else if (maks != null && t > maks) maks else t
    fun boleh(t: FyTanggal) = (min == null || t >= min) && (maks == null || t <= maks)
    var kursor by remember { mutableStateOf(jepit(mulai ?: kini)) }
    var tampil by remember { mutableStateOf(kursor.copy(hari = 1)) }; var segel by remember { mutableStateOf(false) }
    // Pilihan dari luar (mis. pilihan cepat): kalendernya ikut pindah ke sana
    var tadi by remember { mutableStateOf(mulai) }
    if (mulai != tadi) { tadi = mulai; if (mulai != null) { kursor = mulai; val jarak = (mulai.tahun - tampil.tahun) * 12 + mulai.bulan - tampil.bulan; if (jarak !in 0..(if (duaBulan) 1 else 0)) tampil = mulai.copy(hari = 1) } }
    fun adaBulan(t: FyTanggal) = (min == null || t.tambahBulan(1) > min) && (maks == null || t <= maks)
    fun pindahBulan(n: Int) { val t = tampil.tambahBulan(n); if (adaBulan(t) || adaBulan(t.tambahBulan(1)) && duaBulan) tampil = t }
    fun pindahKursor(t: FyTanggal) { kursor = jepit(t); val jarak = (kursor.tahun - tampil.tahun) * 12 + kursor.bulan - tampil.bulan; if (jarak < 0) tampil = kursor.copy(hari = 1) else if (jarak > (if (duaBulan) 1 else 0)) tampil = kursor.copy(hari = 1).tambahBulan(if (duaBulan) -1 else 0) }
    val sumber = remember { MutableInteractionSource() }; val fokus by sumber.collectIsFocusedAsState()
    if (segel) {
        Column(modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
            FyTeks(b.pilihBulan, gaya = FyTema.teks.tebal)
            FySegelBulan(tampil.tahun, tampil.bulan, { t, m, jadi -> tampil = FyTanggal(t, m, 1); if (jadi) { segel = false; kursor = jepit(tampil) } }, min = min, maks = maks)
        }
        return
    }
    Row(
        modifier.focusable(interactionSource = sumber).onPreviewKeyEvent { e ->
            if (!fokus || e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (e.key) {
                Key.DirectionLeft -> pindahKursor(kursor.tambahHari(-1)); Key.DirectionRight -> pindahKursor(kursor.tambahHari(1))
                Key.DirectionUp -> pindahKursor(kursor.tambahHari(-7)); Key.DirectionDown -> pindahKursor(kursor.tambahHari(7))
                Key.PageUp -> pindahKursor(kursor.tambahBulan(-1)); Key.PageDown -> pindahKursor(kursor.tambahBulan(1))
                Key.MoveHome -> pindahKursor(kursor.copy(hari = 1)); Key.MoveEnd -> pindahKursor(kursor.copy(hari = FyTanggal.hariDalamBulan(kursor.tahun, kursor.bulan)))
                Key.Enter, Key.NumPadEnter, Key.Spacebar -> onPilih(kursor)
                else -> return@onPreviewKeyEvent false
            }
            true
        }.pointerInput(duaBulan, min, maks) {
            var jauh = 0f
            detectHorizontalDragGestures({ jauh = 0f }, { if (jauh > 60.dp.toPx()) pindahBulan(-1) else if (jauh < -60.dp.toPx()) pindahBulan(1) }) { c, d -> jauh += d; c.consume() }
        }, Arrangement.spacedBy(26.dp),
    ) {
        val n = if (duaBulan) 2 else 1
        for (k in 0 until n) Column(Modifier.weight(1f)) {
            val awal = tampil.tambahBulan(k)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (k == 0) FyTombolIkon(FyGambar.ChevronKiri, b.bulanLalu, { pindahBulan(-1) }, aktif = adaBulan(tampil.tambahBulan(-1))) else Box(Modifier.size(44.dp))
                val s = remember { MutableInteractionSource() }; val disorot by s.collectIsHoveredAsState(); val judul = "${b.bulan[awal.bulan - 1]} ${awal.tahun}"
                Box(Modifier.weight(1f), Alignment.Center) {
                    Row(Modifier.clickable(s, null, role = Role.Button) { tampil = awal; segel = true }.tangan().fyFokus(s, 99.dp).semantics(mergeDescendants = true) { contentDescription = "$judul, ${b.pilihBulan}"; liveRegion = LiveRegionMode.Polite }
                        .drawBehind { if (disorot) drawRoundRect(w.surface, cornerRadius = sudutPx(99.dp)) }.heightIn(min = 44.dp).padding(horizontal = 14.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
                        FyTeks(judul, Modifier.clearAndSetSemantics { }, FyTema.teks.tebal, maksBaris = 1); FyIkon(FyGambar.ChevronBawah, ukuran = 18.dp, warna = w.ink2)
                    }
                }
                if (k == n - 1) FyTombolIkon(FyGambar.ChevronKanan, b.bulanDepan, { pindahBulan(1) }, aktif = adaBulan(tampil.tambahBulan(n))) else Box(Modifier.size(44.dp))
            }
            val geser = if (mulaiSenin) 1 else 0
            Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp).clearAndSetSemantics { }) { for (i in 0..6) FyTeks(b.hari[(i + geser) % 7].take(3).uppercase(), Modifier.weight(1f), FyTema.teks.label, w.ink3, TextAlign.Center) }
            val pertama = awal.tambahHari(-(awal.hariPekan - geser).mod(7))
            // Selalu enam baris, supaya kalendernya tidak berubah tinggi saat pindah bulan
            for (baris in 0..5) Row(Modifier.fillMaxWidth()) {
                for (i in 0..6) {
                    val t = pertama.tambahHari(baris * 7 + i); val diSini = t.bulan == awal.bulan
                    if (!diSini && duaBulan) Box(Modifier.weight(1f).height(44.dp))
                    else Hari(t, diSini, t == mulai || t == selesai, if (mulai != null && selesai != null && t >= mulai && t <= selesai && mulai != selesai) (if (t == mulai) 1 else if (t == selesai) 2 else 3) else 0, t == kini, fokus && t == kursor && diSini, boleh(t), penanda(t), Modifier.weight(1f)) { kursor = t; onPilih(t) }
                }
            }
        }
    }
}

/** [pita] 0 = di luar rentang, 1 = awal, 2 = akhir, 3 = di tengah */
@Composable
private fun Hari(t: FyTanggal, diSini: Boolean, pilih: Boolean, pita: Int, kini: Boolean, kursor: Boolean, bisa: Boolean, penanda: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val w = FyTema.warna; val b = FyTema.bahasa; val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState()
    val p by animateFloatAsState(if (pilih) 1f else 0f, tween(if (FyTema.diam || !pilih) 0 else 180))
    Box(
        modifier.height(44.dp).alpha(if (bisa) 1f else 0.35f).clickable(sumber, null, bisa, role = Role.Button, onClick = onClick).tangan(bisa)
            .semantics { contentDescription = t.panjang(b) + if (kini) ", ${b.hariIni}" else ""; selected = pilih || pita > 0 }
            .drawBehind {
                val r = size.minDimension / 2 - 2.dp.toPx(); val c = Offset(size.width / 2, size.height / 2)
                if (pita > 0) { val x = if (pita == 1) c.x else 0f; val x2 = if (pita == 2) c.x else size.width; drawRect(w.surface2, Offset(x, c.y - r), Size(x2 - x, r * 2)) }
                if (disorot && bisa && !pilih) drawCircle(w.surface, r, c)
                if (p > 0f) { drawCircle(w.blue, r * (1.25f - 0.25f * p), c); drawCircle(w.edge, r * (1.25f - 0.25f * p) - 1.dp.toPx(), c, style = Stroke(TebalGaris.toPx())) }
                else if (kini) drawCircle(w.blueLight, r - 1.dp.toPx(), c, style = Stroke(TebalGaris.toPx()))
                if (kursor) drawCircle(w.blueLight, r + 2.dp.toPx(), c, style = Stroke(3.dp.toPx()))
                if (penanda) drawCircle(if (pilih) w.onDark else w.blueLight, 2.5.dp.toPx(), Offset(c.x, size.height - 8.dp.toPx()))
            }, Alignment.Center,
    ) { FyTeks("${t.hari}", Modifier.clearAndSetSemantics { }, FyTema.teks.angka.copy(fontSize = FyUkuranHuruf.kecil * 1.1f), if (pilih) w.onDark else if (pita > 0) w.textBlueDeep else if (diSini) w.ink else w.ink3) }
}

/** Kolom tanggal. Begitu harinya disentuh, tanggalnya terpilih dan kalendernya tertutup. */
@Composable
fun FyPilihTanggal(
    nilai: FyTanggal?, onPilih: (FyTanggal?) -> Unit, label: String, modifier: Modifier = Modifier, petunjuk: String = label, min: FyTanggal? = null, maks: FyTanggal? = null,
    galat: String? = null, bantuan: String? = null, aktif: Boolean = true, bisaKosong: Boolean = true, mulaiSenin: Boolean = false, penanda: (FyTanggal) -> Boolean = { false },
) {
    var buka by remember { mutableStateOf(false) }; val b = FyTema.bahasa
    KolomPilih(nilai?.pendek(b).orEmpty(), petunjuk, label, FyGambar.Kalender, buka, { buka = true }, modifier, galat, bantuan, aktif)
    WadahPilih(buka, { buka = false }, label, 420.dp) {
        FyKalender(nilai, { onPilih(it); buka = false }, min = min, maks = maks, mulaiSenin = mulaiSenin, penanda = penanda)
        val kini = remember { FyTanggal.hariIni() }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            if (bisaKosong && nilai != null) FyTombolTeks(b.hapusPilihan, { onPilih(null); buka = false }) else Box(Modifier)
            if ((min == null || kini >= min) && (maks == null || kini <= maks)) FyTombolTeks(b.hariIni, { onPilih(kini); buka = false })
        }
    }
}

/**
 * Kolom rentang tanggal: sentuh hari mulai, lalu hari selesai, lalu "Pakai". Terbalik juga boleh, urutannya dirapikan sendiri.
 * Dua bulan berdampingan mulai 840dp. [cepat] = pilihan cepat untuk laporan.
 */
@Composable
fun FyPilihRentang(
    nilai: FyRentang?, onPilih: (FyRentang?) -> Unit, label: String, modifier: Modifier = Modifier, petunjuk: String = label, min: FyTanggal? = null, maks: FyTanggal? = null,
    cepat: List<FyRentangCepat> = emptyList(), galat: String? = null, bantuan: String? = null, aktif: Boolean = true, mulaiSenin: Boolean = false,
) {
    var buka by remember { mutableStateOf(false) }; val b = FyTema.bahasa
    val lebar = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }; val dua = lebar >= FyKelas.lebar
    KolomPilih(nilai?.pendek(b).orEmpty(), petunjuk, label, FyGambar.Kalender, buka, { buka = true }, modifier, galat, bantuan, aktif)
    WadahPilih(buka, { buka = false }, label, if (dua) 760.dp else 420.dp) {
        var awal by remember { mutableStateOf(nilai?.mulai) }; var akhir by remember { mutableStateOf(nilai?.selesai) }
        if (cepat.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(), flingBehavior = fyLuncur()), Arrangement.spacedBy(8.dp)) {
            cepat.forEach { c ->
                val r = remember(c, min, maks) { c.hitung().let { r -> val m = if (min != null && r.mulai < min) min else r.mulai; val s = if (maks != null && r.selesai > maks) maks else r.selesai; if (m <= s) FyRentang(m, s) else null } }
                if (r != null) FyChipPilih(b.rentangCepat[c.ordinal], r.mulai == awal && r.selesai == akhir, { awal = r.mulai; akhir = r.selesai })
            }
        }
        FyKalender(awal, { t -> val a = awal; if (a == null || akhir != null) { awal = t; akhir = null } else if (t < a) { akhir = a; awal = t } else akhir = t }, selesai = akhir, min = min, maks = maks, duaBulan = dua, mulaiSenin = mulaiSenin)
        val a = awal; val z = akhir
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            FyTeks(if (a == null) b.pilihMulai else if (z == null) b.pilihSelesai else FyRentang(a, z).pendek(b), Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, FyTema.teks.kecil, FyTema.warna.ink2)
            if (a != null) FyTombolTeks(b.hapusPilihan, { awal = null; akhir = null; onPilih(null) })
            FyTombol(b.pakai, { onPilih(FyRentang(a!!, z!!)); buka = false }, aktif = a != null && z != null, kecil = true)
        }
    }
}
