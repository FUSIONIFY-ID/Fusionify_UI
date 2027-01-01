package id.fusionify.contoh

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.fusionify.ui.*

private val TUJUAN = listOf(
    FyTujuan("Pesanan", FyGambar.Struk), FyTujuan("Komponen", FyGambar.Lapisan), FyTujuan("Ikon", FyGambar.Kisi),
    FyTujuan("Formulir", FyGambar.Edit), FyTujuan("Setelan", FyGambar.Atur),
)

/** Aplikasi contoh FUSIONIFY UI. Semua isinya contoh, tidak tersambung ke mana pun. */
@Composable
fun AplikasiContoh(awal: Int = 0, temaAwal: Int = 0, temaBerubah: @Composable (gelap: Boolean) -> Unit = {}) {
    var tema by rememberSaveable { mutableIntStateOf(temaAwal) } // 0 sistem, 1 terang, 2 gelap
    var diam by rememberSaveable { mutableStateOf(false) }
    var layar by rememberSaveable { mutableIntStateOf(awal) }
    val gelap = when (tema) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    temaBerubah(gelap)
    val isiTema = @Composable {
        val simpan = rememberSaveableStateHolder(); val pesanan = remember { DaftarPesanan() }
        LayarPesananState(pesanan) { lepas ->
            FyRangka(TUJUAN, layar, { layar = it }, fab = if (layar == 0) { l -> FabPesanan(pesanan, l) } else null) {
                simpan.SaveableStateProvider(layar) {
                    when (layar) { 0 -> LayarPesanan(pesanan, lepas); 1 -> LayarKomponen(); 2 -> LayarIkon(); 3 -> LayarFormulir(); else -> LayarSetelan(tema, { tema = it }, diam, { diam = it }) }
                }
            }
        }
    }
    // Isi contohnya Bahasa Indonesia semua, jadi teks bawaan komponen ikut dikunci supaya tidak campur
    val b = FyBahasa.Indonesia
    if (diam) FyTema(gelap, diam = true, bahasa = b, content = isiTema) else FyTema(gelap, bahasa = b, content = isiTema)
}

/** Layar bergulir dengan satu judul dan satu titik, lebar isi dibatasi supaya tetap enak dibaca di tablet. */
@Composable
internal fun LayarGulir(judul: String, ket: String? = null, content: @Composable ColumnScope.() -> Unit) = FyLayar(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp), Arrangement.spacedBy(16.dp)) {
            FyJudul(judul); if (ket != null) FyTeks(ket, warna = FyTema.warna.ink2)
            content()
        }
    }
}

@Composable
private fun LayarSetelan(tema: Int, onTema: (Int) -> Unit, diam: Boolean, onDiam: (Boolean) -> Unit) = LayarGulir("Setelan") {
    FyTeks("Tema", gaya = FyTema.teks.tebal)
    FySegmen(listOf("Ikut HP", "Terang", "Gelap"), tema, onTema)
    FyKartu { Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { FySakelar(diam, onDiam, "Kurangi gerakan", ket = "Semua langsung di posisi akhir. Artinya tetap sama.") } }
    FyKartu(warna = FyTema.warna.surface) {
        FyIsiBaris("Aplikasi contoh FUSIONIFY UI", ket = "Tidak memakai internet dan tidak menyimpan data apa pun. Semua isinya contoh.", awal = { FyMaskot(FyPose.Kacamata, tinggi = 84.dp) })
    }
}
