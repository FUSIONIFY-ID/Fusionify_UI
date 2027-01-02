package id.fusionify.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat

/** Foto grafik ke build/gambar, untuk dilihat mata. Angkanya contoh. */
@OptIn(ExperimentalComposeUiApi::class)
class GambarGrafik {
    private fun foto(nama: String, l: Int, t: Int, gelap: Boolean, isi: @Composable () -> Unit) =
        ImageComposeScene(l * 2, t * 2, Density(2f)) { FyTema(gelap, diam = true, bahasa = FyBahasa.Indonesia) { Box(Modifier.fillMaxSize().background(FyTema.warna.paper)) { FyLayar { Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) { isi() } } } } }.use { s ->
            repeat(14) { s.render(it * 40_000_000L); Thread.sleep(25) }; File("build/gambar").mkdirs(); File("build/gambar/$nama.png").writeBytes(s.render(900_000_000L).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }
    private val hari = "Sen Sel Rab Kam Jum Sab Min".split(' '); private val panjang = "Senin Selasa Rabu Kamis Jumat Sabtu Minggu".split(' ')
    private val minggu = listOf(2.0, 4.0, 3.0, 0.0, 7.0, null, null).mapIndexed { i, v -> FyNilai(hari[i], v, panjang[i]) }
    private val lalu = FyPembanding("Minggu lalu", listOf(3.0, 3.0, 5.0, 2.0, 4.0, 6.0, null))
    private val bulan = (1..30).map { FyNilai("$it", if (it in 11..12) null else 180_000.0 + 90_000 * kotlin.math.sin(it / 3.0) + it * 9_000, "$it Januari") }
    private val porsi = listOf(FyBagian("Paket Pro 1 bulan", 46.0), FyBagian("Tambahan kuota", 27.0), FyBagian("Paket Dasar", 18.0), FyBagian("Paket Tahunan", 6.0), FyBagian("Lain", 3.0))

    @Test fun semua() {
        for ((n, l, g) in listOf(Triple("hp", 390, false), Triple("gelap", 390, true), Triple("kecil", 344, false), Triple("laptop", 1000, false))) {
            val b = FyBahasa.Indonesia
            foto("grafik1-$n", l, 760, g) {
                FyKartu { FyGrafikBatang("Pesanan per hari", minggu, Modifier.padding(16.dp), lalu, tulis = { "${b.angka(it)} pesanan" }) }
                FyKartu { FyGrafikGaris("Pemasukan per hari", bulan, Modifier.padding(16.dp), tulis = { b.rupiah(it) }, tulisSumbu = { b.ringkas(it) }) }
            }
            foto("grafik2-$n", l, 900, g) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { FyKpi("Pesanan", "Rp12.840.000", Modifier.weight(1f), FyGambar.Keranjang, 12.4, "dari minggu lalu", utama = true, tren = listOf(2.0, 4.0, 3.0, 6.0, 5.0, 8.0)); FyKpi("Dibatalkan", "18", Modifier.weight(1f), FyGambar.Hapus, 8.0, "dari minggu lalu", naikItuBaik = false, tren = listOf(3.0, 1.0, 2.0, 2.0, 4.0)) }
                FyKartu { FyGrafikSegel("Porsi penjualan", porsi, Modifier.padding(16.dp)) }
                FyKartu { FyGrafikGaris("Untung rugi", listOf(4.0, 2.0, -3.0, -1.0, 5.0, 3.0, 6.0).mapIndexed { i, v -> FyNilai(hari[i], v * 1_000_000, panjang[i]) }, Modifier.padding(16.dp), lalu.copy(nilai = List(7) { 2_000_000.0 }), tinggi = 130.dp, tulis = { b.rupiah(it) }) }
            }
            foto("unggah-$n", l, 760, g) {
                val u = rememberFyUnggahan(setOf("pdf", "jpg", "png", "webp"), maksBerkas = 5, onUnggah = { f, maju -> if ("gagal" in f.nama) throw FyGagalUnggah("Internet terputus. Coba lagi."); if ("jalan" in f.nama) { maju(0.58f); kotlinx.coroutines.awaitCancellation() } })
                androidx.compose.runtime.LaunchedEffect(Unit) { u.tambah(listOf(File("../../mascot").listFiles()!!.first { it.name == "happy-420.webp" }.keFyBerkas()!!) + listOf("bukti-transfer-jalan-nama-panjang-sekali.pdf", "gagal.pdf").map { FyBerkas(it, 1_400_000) { ByteArray(0) } }) }
                FyUnggah(u, "Bukti dan dokumen", bantuan = "Kirim bukti yang jelas terbaca."); FyUnggah(rememberFyUnggahan(FyBerkas.GAMBAR), "Foto produk")
            }
            foto("grafik3-$n", l, 620, g) {
                FyKartu { FyGrafikBatang("Untung rugi", listOf(4.0, 2.0, -3.0, -1.0, 5.0, 3.0, 6.0).mapIndexed { i, v -> FyNilai(hari[i], v, panjang[i]) }, Modifier.padding(16.dp), tinggi = 130.dp) }
                FyKartu { FyGrafikBatang("Belum jalan", hari.map { FyNilai(it, null) }, Modifier.padding(16.dp), tinggi = 120.dp) }
            }
        }
    }
}
