package id.fusionify.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import id.fusionify.ui.aset.Res
import id.fusionify.ui.aset.afacadflux_extrabold
import id.fusionify.ui.aset.caveat_bold
import id.fusionify.ui.aset.exo2_bold
import id.fusionify.ui.aset.exo2_semibold
import id.fusionify.ui.aset.sansation_bold
import id.fusionify.ui.aset.sansation_regular
import org.jetbrains.compose.resources.Font

/** Gaya teks FUSIONIFY. Afacad Flux = judul, Sansation = isi, Caveat = suara maskot, Exo 2 = angka dan label. */
@Immutable
class FyGayaTeks internal constructor(judul: FontFamily, isi: FontFamily, tangan: FontFamily, angka: FontFamily) {
    private val dasarJudul = TextStyle(fontFamily = judul, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.025).em, lineHeight = 1.02.em)
    val judulL = dasarJudul.copy(fontSize = FyUkuranHuruf.judulL)
    val judulM = dasarJudul.copy(fontSize = FyUkuranHuruf.judulM)
    val judulS = dasarJudul.copy(fontSize = FyUkuranHuruf.judulS, lineHeight = 1.1.em)
    val isi = TextStyle(fontFamily = isi, fontSize = FyUkuranHuruf.teks, lineHeight = 1.5.em)
    val tebal = this.isi.copy(fontWeight = FontWeight.Bold, lineHeight = 1.3.em)
    val kecil = TextStyle(fontFamily = isi, fontSize = 15.sp, lineHeight = 1.4.em)
    val label = TextStyle(fontFamily = angka, fontWeight = FontWeight.SemiBold, fontSize = FyUkuranHuruf.label, letterSpacing = 0.06.em, lineHeight = 1.3.em)
    val angka = TextStyle(fontFamily = angka, fontWeight = FontWeight.Bold, fontSize = 24.sp, fontFeatureSettings = "tnum", lineHeight = 1.1.em)
    val tangan = TextStyle(fontFamily = tangan, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 1.1.em)
}

/** Teks bawaan komponen. Ikut bahasa perangkat (Indonesia atau Inggris), bisa diganti lewat [FyTema]. */
@Immutable
class FyBahasa(
    val dilepas: (String) -> String,
    val tempelLagi: String,
    val sisaWaktu: (Int) -> String,
    val tutup: String,
    val batal: String,
    val lihatSandi: String,
    val sembunyikanSandi: String,
    val sedangBekerja: String,
    val hapusTeks: String,
    val cariPerintah: String,
    val tidakKetemu: String,
    val kecilkan: String,
    val besarkan: String,
    val pulihkan: String,
    val tempelKiri: String,
    val tempelKanan: String,
    val keluarJudul: String,
    val keluarIsi: String,
    val keluar: String,
    val tetapDiSini: String,
    val sudahKeluar: String,
    val sudahKeluarIsi: String,
    val dadah: String,
    val masukLagi: String,
    val tekanLagi: String,
    val belumDisimpan: String,
    val belumDisimpanIsi: String,
    val simpan: String,
    val buang: String,
    val lanjutMengisi: String,
    val gagalSimpan: String,
) {
    companion object {
        val Indonesia = FyBahasa({ "$it dilepas" }, "Tempel lagi", { "Bisa ditempel lagi dalam $it detik" }, "Tutup", "Batal", "Lihat password", "Sembunyikan password", "Sedang diproses", "Hapus tulisan",
            "Cari menu atau perintah", "Tidak ketemu. Coba kata lain.", "Kecilkan", "Penuhi layar", "Kembalikan ukuran", "Tempel di kiri", "Tempel di kanan",
            "Keluar dari akun ini?", "Datamu tetap aman. Nanti kamu perlu masuk lagi di perangkat ini.", "Keluar", "Tetap di sini", "Kamu sudah keluar", "Akunmu sudah tertutup di perangkat ini.", "Dadah!", "Masuk lagi", "Tekan sekali lagi untuk keluar",
            "Belum disimpan", "Ada isian yang belum kamu simpan. Kalau pergi sekarang, isinya hilang.", "Simpan", "Buang", "Lanjut mengisi", "Belum tersimpan. Coba lagi, atau lanjut mengisi dulu.")
        val Inggris = FyBahasa({ "$it removed" }, "Put it back", { "Can be put back within $it seconds" }, "Close", "Cancel", "Show password", "Hide password", "Working", "Clear text",
            "Search menus and commands", "Nothing found. Try another word.", "Minimize", "Maximize", "Restore size", "Snap to left", "Snap to right",
            "Sign out of this account?", "Your data stays safe. You will need to sign in again on this device.", "Sign out", "Stay here", "You are signed out", "Your account is closed on this device.", "Bye!", "Sign in again", "Press again to exit",
            "Not saved yet", "You have changes that are not saved. If you leave now, they are gone.", "Save", "Discard", "Keep editing", "Not saved yet. Try again, or keep editing for now.")
        fun perangkat() = if (Locale.current.language in setOf("id", "in")) Indonesia else Inggris
    }
}

internal val LocalFyWarna = staticCompositionLocalOf { FyTerang }
internal val LocalFyGayaTeks = staticCompositionLocalOf<FyGayaTeks> { error("Bungkus layar dengan FyTema { }") }
internal val LocalFyBahasa = staticCompositionLocalOf { FyBahasa.Indonesia }
internal val LocalFyDiam = staticCompositionLocalOf { false }
internal val LocalFyGelap = staticCompositionLocalOf { false }

/** Warna teks dan ikon di permukaan sekarang (mis. putih di atas tombol biru). */
val LocalFyWarnaIsi = staticCompositionLocalOf { Color.Unspecified }

object FyTema {
    val warna: FyWarna @Composable get() = LocalFyWarna.current
    val teks: FyGayaTeks @Composable get() = LocalFyGayaTeks.current
    val bahasa: FyBahasa @Composable get() = LocalFyBahasa.current
    /** true kalau pengguna meminta gerakan dikurangi */
    val diam: Boolean @Composable get() = LocalFyDiam.current
    val gelap: Boolean @Composable get() = LocalFyGelap.current
}

/** Pembungkus wajib di akar aplikasi. Tema gelap dan "kurangi gerakan" ikut pengaturan perangkat. */
@Composable
fun FyTema(
    gelap: Boolean = isSystemInDarkTheme(),
    diam: Boolean = perangkatMintaDiam(),
    bahasa: FyBahasa = remember { FyBahasa.perangkat() },
    content: @Composable () -> Unit,
) {
    val warna = if (gelap) FyGelap else FyTerang
    val judul = FontFamily(Font(Res.font.afacadflux_extrabold, FontWeight.ExtraBold))
    val isi = FontFamily(Font(Res.font.sansation_regular, FontWeight.Normal), Font(Res.font.sansation_bold, FontWeight.Bold))
    val tangan = FontFamily(Font(Res.font.caveat_bold, FontWeight.Bold))
    val angka = FontFamily(Font(Res.font.exo2_semibold, FontWeight.SemiBold), Font(Res.font.exo2_bold, FontWeight.Bold))
    val gaya = remember(judul, isi, tangan, angka) { FyGayaTeks(judul, isi, tangan, angka) }
    CompositionLocalProvider(
        LocalFyWarna provides warna, LocalFyGayaTeks provides gaya, LocalFyBahasa provides bahasa,
        LocalFyDiam provides diam, LocalFyGelap provides gelap, LocalFyWarnaIsi provides warna.ink, content = content,
    )
}

/** Pengaturan "hapus animasi" di Android, "efek animasi" di Windows, "animasi" di GNOME, dan "Kurangi Gerakan" di iPhone. */
@Composable
internal expect fun perangkatMintaDiam(): Boolean
