package id.fusionify.contoh

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.fusionify.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal data class Pesanan(val id: Int, val nama: String, val ket: String, val ikon: FyGambar)

@Stable
internal class DaftarPesanan {
    val isi = mutableStateListOf(
        Pesanan(1, "Kopi susu gula aren", "Meja 4", FyGambar.Kopi), Pesanan(2, "Roti bakar cokelat", "Dibawa pulang", FyGambar.Makan),
        Pesanan(3, "Es teh manis", "Meja 2", FyGambar.Gelas), Pesanan(4, "Kue ulang tahun", "Diambil jam 16.00", FyGambar.Kue),
    )
    private var berikut = 5
    var selesai by mutableStateOf(2)
    fun tambah() { isi.add(0, Pesanan(berikut, MENU[berikut % MENU.size], "Meja ${berikut % 9 + 1}", FyGambar.Gelas)); berikut++ }
    private companion object { val MENU = listOf("Jus alpukat", "Cokelat panas", "Teh tarik", "Es jeruk") }
}

/** Di luar perpindahan layar, supaya hitungan "Tempel lagi" tidak terputus saat pindah tujuan. */
@Composable
internal fun LayarPesananState(d: DaftarPesanan, content: @Composable (FyLepas<Int>) -> Unit) = content(rememberFyLepas { id -> d.isi.removeAll { it.id == id } })

@Composable
internal fun FabPesanan(d: DaftarPesanan, lebar: Boolean) {
    val scope = rememberCoroutineScope(); val kerja = rememberFyKerja()
    FyFab("Tambah", FyGambar.Tambah, { scope.launch { kerja.jalankan { maju -> for (i in 1..4) { delay(230); maju(i, 4) }; d.tambah() } } }, kerja = kerja, lebar = lebar)
}

@Composable
internal fun LayarPesanan(d: DaftarPesanan, lepas: FyLepas<Int>) = FyLayar(Modifier.fillMaxSize()) {
    val w = FyTema.warna; val total = d.isi.size + d.selesai; val gulir = rememberLazyListState()
    Box(Modifier.fillMaxSize()) {
    LazyColumn(Modifier.fillMaxSize(), gulir, flingBehavior = fyLuncur(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        item(key = "judul") {
            Row(Modifier.lebar(), Arrangement.SpaceBetween, Alignment.CenterVertically) { FyJudul("Pesanan"); FyLabelContoh() }
        }
        item(key = "ringkas") {
            FyKartu(Modifier.lebar(), warna = w.blue, isi = w.onDark) {
                Row(Modifier.fillMaxWidth().padding(18.dp), Arrangement.spacedBy(18.dp), Alignment.CenterVertically) {
                    FySegelHitung(d.selesai, total, ukuran = 76.dp, isi = w.onDark, kosong = w.onDark.copy(alpha = 0.28f), tengah = w.blue)
                    Column(Modifier.weight(1f)) { FyTeks("${d.selesai} dari $total selesai", gaya = FyTema.teks.judulS); FyTeks("Geser pesanan ke kanan untuk membuangnya.", gaya = FyTema.teks.kecil, warna = w.onDark2) }
                }
            }
        }
        items(d.isi, key = { it.id }) { p ->
            FyBarisLepas(lepas, p.id, p.nama, Modifier.lebar().animateItem()) { buang ->
                FyWilayahMenu({ listOf(FyIsiMenu("Pindah ke atas", FyGambar.Naik, aktif = d.isi.firstOrNull() != p) { d.isi.remove(p); d.isi.add(0, p) }, FyIsiMenu("Buang", FyGambar.Hapus, bahaya = true, pisah = true, onPilih = buang)) }) {
                    FyKartu { FyIsiBaris(p.nama, ket = p.ket, awal = { FyIkon(p.ikon, ukuran = 28.dp) }, akhir = { FyTombolIkon(FyGambar.Hapus, "Buang ${p.nama}", buang, warna = w.ink2) }) }
                }
            }
        }
        if (d.isi.isEmpty()) item(key = "kosong") { Box(Modifier.lebar()) { FyKeadaan(FyPose.Kosong, "Belum ada pesanan", "Tekan Tambah untuk membuat pesanan contoh.") } }
    }
    FyBilahGulir(gulir)
    }
}

private fun Modifier.lebar() = widthIn(max = 680.dp).fillMaxWidth()
