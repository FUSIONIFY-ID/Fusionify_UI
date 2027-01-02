package id.fusionify.contoh

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat

/** Foto semua layar contoh ke contoh/build/gambar untuk dilihat mata. */
class Gambar {
    private fun foto(nama: String, lebar: Int, tinggi: Int, awal: Int, gelap: Boolean, siapkan: KendaliContoh.() -> Unit = {}) {
        val k = 2f; val k0 = KendaliContoh(awal, if (gelap) 2 else 1)
        ImageComposeScene((lebar * k).toInt(), (tinggi * k).toInt(), Density(k)) { AplikasiContoh(kendali = k0) }.use { s ->
            var t = 0L; repeat(30) { s.render(t); t += 50_000_000L; if (it == 8) k0.siapkan() }
            val f = File(System.getProperty("fy.gambar"), "$nama.png"); f.parentFile.mkdirs()
            f.writeBytes(s.render(t).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }
    }
    @Test fun hp() { for (i in 0..4) for (g in listOf(false, true)) foto("hp-$i-${if (g) "gelap" else "terang"}", 390, if (i == 1) 1700 else 844, i, g) }
    @Test fun keluar() { for ((n, l, t) in listOf(Triple("hp", 390, 844), Triple("pendek", 850, 390), Triple("laptop", 1100, 720))) { foto("keluar-$n", l, t, 4, n == "laptop") { tanyaKeluar = true }; foto("pamit-$n", l, t, 4, n == "laptop") { sudahKeluar = true } } }
    @Test fun tablet() { foto("mendatar-0", 850, 390, 0, false); foto("tablet-0", 900, 700, 0, false); foto("desktop-0", 1280, 800, 0, false); foto("desktop-1", 1280, 1500, 1, true); foto("desktop-4", 1280, 800, 4, false); foto("tablet-2", 1280, 800, 2, true) }
}
