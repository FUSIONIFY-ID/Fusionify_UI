package id.fusionify.contoh

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import id.fusionify.ui.*

/** Keadaan yang dipakai bersama oleh layar, pintasan papan ketik, dan palet perintah. */
@Stable
class KendaliContoh(awal: Int = 0, temaAwal: Int = 0, diamAwal: Boolean = false) {
    var layar by mutableIntStateOf(awal)
    var tema by mutableIntStateOf(temaAwal) // 0 sistem, 1 terang, 2 gelap
    var diam by mutableStateOf(diamAwal)
    var palet by mutableStateOf(false)
    internal val pesanan = DaftarPesanan()
    /** Layar ubah profil sedang dibuka di dalam Setelan */
    var profil by mutableStateOf(false)
    internal var nama by mutableStateOf("Nama Akun"); internal var email by mutableStateOf("nama@contoh.id")
    internal var tanyaKeluar by mutableStateOf(false)
    var sudahKeluar by mutableStateOf(false)
    internal var penjaga: FyPenjaga? = null

    /** Semua perpindahan lewat sini, supaya isian profil yang belum disimpan ditanya dulu. */
    fun pindah(ke: Int) { val p = penjaga; if (p == null) { layar = ke; profil = false } else p.pergi { layar = ke; profil = false } }

    /** Ctrl (atau Cmd di iPad) K = palet, Ctrl 1 sampai 5 = pindah layar, Ctrl N = pesanan baru. */
    fun tombol(e: KeyEvent): Boolean {
        if (e.type != KeyEventType.KeyDown || !(e.isCtrlPressed || e.isMetaPressed) || e.isAltPressed || sudahKeluar) return false
        val angka = listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five).indexOf(e.key)
        when { angka >= 0 -> { palet = false; pindah(angka) }; e.key == Key.K -> palet = !palet; e.key == Key.N -> baru(); else -> return false }
        return true
    }

    private fun baru() { pindah(0); pesanan.tambah() }

    internal fun perintah(gelap: Boolean) = TUJUAN.mapIndexed { i, t -> FyPerintah(t.label, t.ikon, "Menu", "Ctrl ${i + 1}") { pindah(i) } } + listOf(
        FyPerintah("Tambah pesanan contoh", FyGambar.Tambah, "Aksi", "Ctrl N", "baru order") { baru() },
        FyPerintah(if (gelap) "Pakai tema terang" else "Pakai tema gelap", if (gelap) FyGambar.Terang else FyGambar.Gelap, "Aksi", kata = "dark light mode malam siang") { tema = if (gelap) 1 else 2 },
        FyPerintah(if (diam) "Nyalakan gerakan" else "Kurangi gerakan", FyGambar.Atur, "Aksi", kata = "animasi") { diam = !diam },
        FyPerintah("Keluar dari akun", FyGambar.Keluar, "Aksi", kata = "logout sign out") { tanyaKeluar = true },
    )

    companion object { val Penyimpan = listSaver<KendaliContoh, Any>({ listOf(it.layar, it.tema, it.diam) }, { KendaliContoh(it[0] as Int, it[1] as Int, it[2] as Boolean) }) }
}
