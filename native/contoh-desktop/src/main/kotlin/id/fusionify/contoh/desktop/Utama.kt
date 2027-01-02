package id.fusionify.contoh.desktop

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.window.application
import id.fusionify.contoh.AplikasiContoh
import id.fusionify.contoh.KendaliContoh
import id.fusionify.ui.FyBingkaiJendela
import id.fusionify.ui.FyJendela
import id.fusionify.ui.FyTombolPalet
import id.fusionify.ui.diperkecil
import id.fusionify.ui.rememberFyJendela
import java.awt.Robot
import java.io.File
import javax.imageio.ImageIO
import kotlin.system.exitProcess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * --foto=berkas.png : buka jendela, foto layarnya, lalu keluar. Dipakai GitHub Actions untuk memastikan aplikasinya benar-benar terbuka (3 = kosong, 4 = keluar layar).
 * --layar=0..4, --gelap, --bingkai-sistem : keadaan awal.
 */
fun main(args: Array<String>) {
    fun nilai(n: String) = args.firstOrNull { it.startsWith("--$n=") }?.substringAfter('=')
    val foto = nilai("foto")
    application(exitProcessOnExit = true) {
        val jendela = rememberFyJendela(if (foto == null) "id.fusionify.ui.contoh" else null)
        val kendali = remember { KendaliContoh(nilai("layar")?.toInt() ?: 0, if ("--gelap" in args) 2 else 0) }
        val gambarLogo = remember { ImageIO.read(Thread.currentThread().contextClassLoader.getResource("fusionify.png")).toComposeImageBitmap() }
        val ikon = remember { BitmapPainter(gambarLogo) }; val logo = remember { BitmapPainter(gambarLogo.diperkecil(40)) }
        FyJendela(::exitApplication, "Aplikasi contoh", jendela, ikon, "--bingkai-sistem" in args, kendali::tombol) {
            AplikasiContoh(kendali = kendali, bingkai = { isi -> FyBingkaiJendela("Aplikasi contoh", logo, { sempit -> FyTombolPalet({ kendali.palet = true }, sempit = sempit) }, isi) })
            if (foto != null) LaunchedEffect(Unit) {
                window.toFront(); delay(6000)
                val gambar = withContext(Dispatchers.IO) { Robot(window.graphicsConfiguration.device).createScreenCapture(window.bounds) }
                val layar = window.graphicsConfiguration.bounds
                // Jendela yang tidak tergambar hasilnya satu warna
                val warna = HashSet<Int>(); for (x in 0 until gambar.width step 7) for (y in 0 until gambar.height step 7) warna += gambar.getRGB(x, y)
                ImageIO.write(gambar, "png", File(foto)); println("foto ${window.bounds} di layar $layar, ${warna.size} warna")
                exitProcess(if (warna.size <= 20) 3 else if (!layar.contains(window.bounds)) 4 else 0)
            }
        }
    }
}
