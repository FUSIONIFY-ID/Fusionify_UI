package id.fusionify.contoh

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat

/** Foto semua layar contoh ke contoh/build/gambar untuk dilihat mata. */
class Gambar {
    private fun foto(nama: String, lebar: Int, tinggi: Int, awal: Int, gelap: Boolean) {
        val k = 2f
        ImageComposeScene((lebar * k).toInt(), (tinggi * k).toInt(), Density(k)) { AplikasiContoh(awal, if (gelap) 2 else 1) }.use { s ->
            var t = 0L; repeat(30) { s.render(t); t += 50_000_000L }
            val f = File(System.getProperty("fy.gambar"), "$nama.png"); f.parentFile.mkdirs()
            f.writeBytes(s.render(t).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }
    }
    @Test fun hp() { for (i in 0..4) for (g in listOf(false, true)) foto("hp-$i-${if (g) "gelap" else "terang"}", 390, if (i == 1) 1700 else 844, i, g) }
    @Test fun tablet() { foto("mendatar-0", 850, 390, 0, false); foto("tablet-0", 900, 700, 0, false); foto("desktop-0", 1280, 800, 0, false); foto("desktop-1", 1280, 1500, 1, true); foto("desktop-4", 1280, 800, 4, false); foto("tablet-2", 1280, 800, 2, true) }
}
