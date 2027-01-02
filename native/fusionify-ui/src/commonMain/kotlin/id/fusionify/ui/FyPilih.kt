package id.fusionify.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Satu pilihan. [kata] = kata lain yang ikut dicari, mis. singkatan. [ket] tampil kecil di kanan. */
@Immutable
data class FyPilihan<T>(val nilai: T, val nama: String, val ket: String? = null, val kelompok: String? = null, val kata: String = "", val aktif: Boolean = true)

/** Semua kata yang diketik harus ada, urutannya bebas: "barat bogor" menemukan Bogor di Jawa Barat. */
internal fun <T> cariPilihan(pilihan: List<FyPilihan<T>>, cari: String): List<FyPilihan<T>> {
    val q = cari.trim().lowercase().split(' ').filter { it.isNotEmpty() }; if (q.isEmpty()) return pilihan
    return pilihan.filter { p -> val s = "${p.nama} ${p.ket.orEmpty()} ${p.kelompok.orEmpty()} ${p.kata}".lowercase(); q.all { it in s } }
}

/**
 * Pilihan dengan kolom cari, untuk daftar lebih dari sekitar 10 (kota, bank, bahasa). Aman untuk ribuan baris.
 * Di HP papan ketiknya tidak langsung terbuka, supaya daftarnya terlihat dulu. Di layar lebar langsung bisa mengetik, panah dan Enter untuk memilih.
 */
@Composable
fun <T> FyPilihCari(
    pilihan: List<FyPilihan<T>>, nilai: T?, onPilih: (T) -> Unit, label: String, modifier: Modifier = Modifier, petunjuk: String = label,
    galat: String? = null, bantuan: String? = null, aktif: Boolean = true,
) {
    var buka by remember { mutableStateOf(false) }; val b = FyTema.bahasa; val w = FyTema.warna; val getar = LocalHapticFeedback.current
    val lebar = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } >= FyKelas.sedang
    KolomPilih(pilihan.firstOrNull { it.nilai == nilai }?.nama.orEmpty(), petunjuk, label, FyGambar.ChevronBawah, buka, { buka = true }, modifier, galat, bantuan, aktif)
    WadahPilih(buka, { buka = false }, label, 460.dp, gulir = false) {
        var cari by remember { mutableStateOf("") }; val hasil = remember(cari, pilihan) { cariPilihan(pilihan, cari) }
        // Pilihan tanpa kelompok di atas, lalu per kelompok menurut urutan munculnya
        val urut = remember(hasil) { hasil.groupBy { it.kelompok }.flatMap { it.value } }
        var kini by remember { mutableIntStateOf(urut.indexOfFirst { it.nilai == nilai }.coerceAtLeast(0)) }
        val daftar = rememberLazyListState((kini - 2).coerceAtLeast(0)); val fokus = remember { FocusRequester() }
        fun pilih(p: FyPilihan<T>) { if (!p.aktif) return; if (p.nilai != nilai) { getar.performHapticFeedback(HapticFeedbackType.SegmentTick); onPilih(p.nilai) }; buka = false }
        fun geser(n: Int) { if (urut.isEmpty()) return; var i = kini; repeat(urut.size) { i = (i + n).mod(urut.size); if (urut[i].aktif) { kini = i; return } } }
        LaunchedEffect(Unit) { if (lebar) runCatching { fokus.requestFocus() } }
        LaunchedEffect(cari) { if (cari.isNotEmpty()) { kini = urut.indexOfFirst { it.aktif }.coerceAtLeast(0); daftar.scrollToItem(0) } }
        LaunchedEffect(kini) { val t = daftar.layoutInfo.visibleItemsInfo; if (t.isNotEmpty() && (kini < t.first().index || kini >= t.last().index)) daftar.scrollToItem((kini - 1).coerceAtLeast(0)) }
        FyKolomCari(cari, { cari = it }, b.cari, Modifier.focusRequester(fokus).onPreviewKeyEvent { e ->
            if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (e.key) { Key.DirectionDown -> geser(1); Key.DirectionUp -> geser(-1); Key.Enter, Key.NumPadEnter -> urut.getOrNull(kini)?.let(::pilih); else -> return@onPreviewKeyEvent false }
            true
        })
        // Hanya dibaca pembaca layar: jumlah hasil setelah mengetik
        Box(Modifier.size(1.dp).semantics { if (cari.isNotEmpty()) { liveRegion = LiveRegionMode.Polite; contentDescription = if (urut.isEmpty()) b.tidakAdaYangCocok else b.jumlahPilihan(urut.size) } })
        // Tingginya tetap selama mencari, supaya lembarnya tidak naik turun setiap huruf
        Box(Modifier.weight(1f, fill = false).height(420.dp)) {
            LazyColumn(Modifier.fillMaxWidth(), daftar, flingBehavior = fyLuncur()) {
                if (urut.isEmpty()) item { FyKeadaan(FyPose.Kosong, b.tidakAdaYangCocok, "\"${cari.trim()}\"") }
                itemsIndexed(urut) { i, p ->
                    if (p.kelompok != null && (i == 0 || urut[i - 1].kelompok != p.kelompok)) FyTeks(p.kelompok.uppercase(), Modifier.padding(start = 12.dp, top = if (i == 0) 4.dp else 14.dp, bottom = 4.dp).semantics { heading() }, FyTema.teks.label, w.ink3)
                    val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState(); val terpilih = p.nilai == nilai
                    Row(
                        Modifier.fillMaxWidth().alpha(if (p.aktif) 1f else 0.45f).clickable(sumber, null, p.aktif, role = Role.Button) { pilih(p) }.tangan(p.aktif).fyFokus(sumber, 12.dp, (-3).dp).semantics(mergeDescendants = true) { selected = terpilih }
                            .drawBehind { val tanda = lebar && i == kini; if (tanda || disorot) { drawRoundRect(w.surface, cornerRadius = sudutPx(12.dp)); if (tanda) drawRoundRect(w.blueLight, cornerRadius = sudutPx(12.dp), style = Stroke(1.5.dp.toPx())) } }
                            .defaultMinSize(minHeight = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
                    ) {
                        FyTeks(p.nama, Modifier.weight(1f), if (terpilih) FyTema.teks.tebal else FyTema.teks.isi.copy(lineHeight = FyTema.teks.tebal.lineHeight), if (terpilih) w.textBlueDeep else w.ink)
                        if (p.ket != null) FyTeks(p.ket, gaya = FyTema.teks.kecil, warna = w.ink3)
                        if (terpilih) FyIkon(FyGambar.Cek, warna = w.textBlueDeep, ukuran = 20.dp)
                    }
                }
            }
            FyBilahGulir(daftar)
        }
    }
}

/** Kolom jam, 24 jam. [langkah] menit 5 berarti 00, 05, 10, dan seterusnya. */
@Composable
fun FyPilihJam(nilai: FyWaktu?, onPilih: (FyWaktu) -> Unit, label: String, modifier: Modifier = Modifier, petunjuk: String = label, langkah: Int = 5, min: FyWaktu? = null, maks: FyWaktu? = null, galat: String? = null, bantuan: String? = null, aktif: Boolean = true) {
    var buka by remember { mutableStateOf(false) }; val b = FyTema.bahasa; val w = FyTema.warna; val getar = LocalHapticFeedback.current
    KolomPilih(nilai?.tulis(b).orEmpty(), petunjuk, label, FyGambar.Jam, buka, { buka = true }, modifier, galat, bantuan, aktif)
    WadahPilih(buka, { buka = false }, label, 360.dp, gulir = false) {
        val daftarMenit = remember(langkah) { (0..59 step langkah.coerceIn(1, 30)).toList() }
        fun boleh(j: Int, m: Int) = FyWaktu(j, m).let { (min == null || it >= min) && (maks == null || it <= maks) }
        // Dibuka di jam yang sudah dipilih, atau 09.00, atau jam pertama yang boleh
        val awal = remember { nilai ?: FyWaktu(9, 0).takeIf { boleh(9, 0) } ?: (0..23).firstNotNullOfOrNull { j -> daftarMenit.firstOrNull { boleh(j, it) }?.let { FyWaktu(j, it) } } ?: FyWaktu(9, 0) }
        var jam by remember { mutableIntStateOf(awal.jam) }; var menit by remember { mutableIntStateOf(awal.menit) }
        Row(Modifier.fillMaxWidth().weight(1f, fill = false), Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
            @Composable fun Lajur(nama: String, isi: List<Int>, pilih: Int, bisa: (Int) -> Boolean, ubah: (Int) -> Unit) = Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                FyTeks(nama.uppercase(), gaya = FyTema.teks.label, warna = w.ink3)
                val posisi = isi.indexOfFirst { it >= pilih }.coerceAtLeast(0); val gulir = rememberLazyListState((posisi - 2).coerceAtLeast(0))
                LazyColumn(Modifier.fillMaxWidth().height(250.dp), gulir, horizontalAlignment = Alignment.CenterHorizontally, flingBehavior = fyLuncur()) {
                    itemsIndexed(isi) { _, n ->
                        val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState(); val ini = n == pilih; val boleh = bisa(n)
                        Box(Modifier.fillMaxWidth().padding(vertical = 2.dp).alpha(if (boleh) 1f else 0.35f).clickable(sumber, null, boleh, role = Role.Button) { getar.performHapticFeedback(HapticFeedbackType.SegmentTick); ubah(n) }.tangan(boleh).fyFokus(sumber, 14.dp, (-3).dp)
                            .semantics { contentDescription = "$nama $n"; selected = ini }
                            .drawBehind { if (ini) kotakStiker(w.blue, w.edge, 14.dp) else if (disorot && boleh) drawRoundRect(w.surface, cornerRadius = sudutPx(14.dp)) }.height(46.dp), Alignment.Center) {
                            FyTeks(n.toString().padStart(2, '0'), Modifier.clearAndSetSemantics { }, FyTema.teks.angka.copy(fontSize = FyUkuranHuruf.lead), if (ini) w.onDark else w.ink)
                        }
                    }
                }
            }
            Lajur(b.jam, (0..23).toList(), jam, { j -> daftarMenit.any { boleh(j, it) } }) { jam = it; if (!boleh(it, menit)) menit = daftarMenit.first { m -> boleh(it, m) } }
            Lajur(b.menit, daftarMenit, menit, { boleh(jam, it) }) { menit = it }
        }
        FyTombol("${b.pakai} ${FyWaktu(jam, menit).tulis(b)}", { onPilih(FyWaktu(jam, menit)); buka = false }, Modifier.fillMaxWidth(), aktif = boleh(jam, menit))
    }
}
