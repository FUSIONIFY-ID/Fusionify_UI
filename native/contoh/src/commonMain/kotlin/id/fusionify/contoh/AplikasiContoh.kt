package id.fusionify.contoh

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.fusionify.ui.*

internal val TUJUAN = listOf(
    FyTujuan("Pesanan", FyGambar.Struk), FyTujuan("Komponen", FyGambar.Lapisan), FyTujuan("Ikon", FyGambar.Kisi),
    FyTujuan("Formulir", FyGambar.Edit), FyTujuan("Setelan", FyGambar.Atur),
)

/** Aplikasi contoh FUSIONIFY UI. Semua isinya contoh, tidak tersambung ke mana pun. [bingkai] = bungkus tambahan di dalam tema, mis. bilah judul desktop. */
@Composable
fun AplikasiContoh(awal: Int = 0, temaAwal: Int = 0, kendali: KendaliContoh = rememberSaveable(saver = KendaliContoh.Penyimpan) { KendaliContoh(awal, temaAwal) }, bingkai: @Composable (isi: @Composable () -> Unit) -> Unit = { it() }, temaBerubah: @Composable (gelap: Boolean) -> Unit = {}) {
    val k = kendali
    val gelap = when (k.tema) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    temaBerubah(gelap)
    val isiTema = @Composable {
        bingkai {
            if (k.sudahKeluar) { FyPamit({ k.sudahKeluar = false; k.layar = 0 }); return@bingkai }
            val simpan = rememberSaveableStateHolder()
            LayarPesananState(k.pesanan) { lepas ->
                FyRangka(TUJUAN, k.layar, k::pindah, fab = if (k.layar == 0) { l -> FabPesanan(k.pesanan, l) } else null,
                    kakiSisi = { FyIsiBaris("Hai!", ket = "Semua isinya contoh", awal = { FyMaskot(FyPose.Kedip, tinggi = 64.dp) }) }) {
                    FyTekanLagi(k.layar == 0) { k.pindah(0) }
                    simpan.SaveableStateProvider(k.layar) {
                        when (k.layar) { 0 -> LayarPesanan(k.pesanan, lepas); 1 -> LayarKomponen(); 2 -> LayarIkon(); 3 -> LayarFormulir(); else -> if (k.profil) LayarProfil(k) else LayarSetelan(k) }
                    }
                }
            }
        }
        FyKeluarAkun(k.tanyaKeluar, { k.tanyaKeluar = false }, { k.pindah(0); k.sudahKeluar = true }, k.nama, k.email)
        FyPalet(k.palet, { k.palet = false }, k.perintah(gelap))
    }
    // Isi contohnya Bahasa Indonesia semua, jadi teks bawaan komponen ikut dikunci supaya tidak campur
    val b = FyBahasa.Indonesia
    if (k.diam) FyTema(gelap, diam = true, bahasa = b, content = isiTema) else FyTema(gelap, bahasa = b, content = isiTema)
}

/** Layar bergulir dengan satu judul dan satu titik, lebar isi dibatasi supaya tetap enak dibaca di tablet. */
@Composable
internal fun LayarGulir(judul: String, ket: String? = null, content: @Composable ColumnScope.() -> Unit) = FyLayar(Modifier.fillMaxSize()) {
    val gulir = rememberScrollState()
    Column(Modifier.fillMaxSize().verticalScroll(gulir, flingBehavior = fyLuncur()), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp), Arrangement.spacedBy(16.dp)) {
            FyJudul(judul); if (ket != null) FyTeks(ket, warna = FyTema.warna.ink2)
            content()
        }
    }
    Box(Modifier.fillMaxSize()) { FyBilahGulir(gulir) }
}

@Composable
private fun LayarSetelan(k: KendaliContoh) = LayarGulir("Setelan") {
    FyKartu(onClick = { k.profil = true }) { FyIsiBaris(k.nama, ket = "Ubah nama dan email", awal = { FyAvatar(k.nama) }, akhir = { FyIkon(FyGambar.ChevronKanan) }) }
    FyTeks("Tema", gaya = FyTema.teks.tebal)
    FySegmen(listOf("Ikut sistem", "Terang", "Gelap"), k.tema, { k.tema = it })
    FyKartu { Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { FySakelar(k.diam, { k.diam = it }, "Kurangi gerakan", ket = "Semua langsung di posisi akhir. Artinya tetap sama.") } }
    FyTombol("Buka palet perintah", { k.palet = true }, rupa = FyRupa.Garis, ikon = FyGambar.Cari)
    FyTombol("Keluar dari akun", { k.tanyaKeluar = true }, rupa = FyRupa.Garis, ikon = FyGambar.Keluar)
    FyKartu(warna = FyTema.warna.surface) {
        FyIsiBaris("Aplikasi contoh FUSIONIFY UI", ket = "Tidak memakai internet. Yang disimpan hanya ukuran jendela di komputer. Semua isinya contoh.", awal = { FyMaskot(FyPose.Kacamata, tinggi = 84.dp) })
    }
}
