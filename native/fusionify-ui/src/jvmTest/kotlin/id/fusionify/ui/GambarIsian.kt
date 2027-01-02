package id.fusionify.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat

/** Foto isian yang sedang terbuka ke build/gambar, untuk dilihat mata. Bukan perbandingan otomatis. */
@OptIn(ExperimentalComposeUiApi::class)
class GambarIsian {
    private fun foto(nama: String, l: Int, t: Int, gelap: Boolean, sentuh: List<Offset>, isi: @Composable () -> Unit) {
        val k = 2f
        ImageComposeScene((l * k).toInt(), (t * k).toInt(), Density(k)) { FyTema(gelap, diam = true, bahasa = FyBahasa.Indonesia) { Box(Modifier.fillMaxSize().background(FyTema.warna.paper)) { FyLayar { Column(Modifier.padding(20.dp), Arrangement.spacedBy(16.dp)) { isi() } } } } }.use { s ->
            var w = 0L; fun maju(n: Int) = repeat(n) { s.render(w); w += 40_000_000L }
            maju(12); for (o in sentuh) { val p = o * k; s.sendPointerEvent(PointerEventType.Press, p); s.sendPointerEvent(PointerEventType.Release, p); maju(14) }
            File("build/gambar").mkdirs(); File("build/gambar/$nama.png").writeBytes(s.render(w).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }
    }
    private val kota = "Bogor Depok Bekasi Bandung Cimahi Cirebon Sukabumi Tasikmalaya Banjar".split(' ').map { FyPilihan(it, it, kelompok = "Jawa Barat") } + "Tangerang Serang Cilegon".split(' ').map { FyPilihan(it, it, ket = "contoh", kelompok = "Banten") }
    private val buka = Offset(150f, 78f)

    @Test fun semua() {
        val t = FyTanggal(2027, 8, 17); val r = FyRentang(FyTanggal(2027, 8, 10), FyTanggal(2027, 8, 24))
        for ((n, l, h, g) in listOf(listOf("hp", 390, 844, false), listOf("hp-gelap", 390, 844, true), listOf("kecil", 344, 700, false), listOf("laptop", 1100, 760, false))) {
            n as String; l as Int; h as Int; g as Boolean
            foto("tanggal-$n", l, h, g, listOf(buka)) { FyPilihTanggal(t, {}, "Tanggal acara", penanda = { it.hari % 9 == 0 }) }
            foto("segel-$n", l, h, g, listOf(buka, if (l < 600) Offset(l / 2f, h - 400f) else Offset(l / 2f, h / 2f - 168f))) { FyPilihTanggal(t, {}, "Tanggal acara") }
            foto("rentang-$n", l, h, g, listOf(buka)) { FyPilihRentang(r, {}, "Periode laporan", cepat = FyRentangCepat.entries) }
            foto("kota-$n", l, h, g, listOf(buka)) { FyPilihCari(kota, "Bandung", {}, "Kota") }
            foto("jam-$n", l, h, g, listOf(buka)) { FyPilihJam(FyWaktu(10, 15), {}, "Jam mulai", min = FyWaktu(8, 0)) }
            foto("kode-$n", l, h, g, emptyList()) { FyKodeOtp("", {}, "Kode kosong"); FyKodeOtp("482", {}, "Terisi sebagian"); FyKodeOtp("", {}, "Salah", galat = "Kodenya belum cocok."); FyKodeOtp("AB12C", {}, "Kode undangan", panjang = 5, angka = false); FyKirimUlang({}) }
        }
    }
}
