package id.fusionify.contoh.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import id.fusionify.contoh.AplikasiContoh

class UtamaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AplikasiContoh(temaBerubah = { gelap ->
                // Ikon bar status ikut tema yang dipilih di dalam aplikasi, bukan hanya tema sistem
                SideEffect {
                    val bening = android.graphics.Color.TRANSPARENT
                    val gaya = if (gelap) SystemBarStyle.dark(bening) else SystemBarStyle.light(bening, bening)
                    enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
                }
            })
        }
    }
}
