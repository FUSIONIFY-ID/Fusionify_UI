package id.fusionify.contoh

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule

class AplikasiTest {
    @get:Rule val r = createComposeRule()
    private fun tunggu(teks: String) = r.waitUntil(8000) { r.onAllNodesWithText(teks).fetchSemanticsNodes().isNotEmpty() }

    @Test fun tambahLaluPindahLayar() {
        r.setContent { Box(Modifier.requiredSize(390.dp, 760.dp)) { AplikasiContoh(temaAwal = 1) } }
        r.onNodeWithText("2 dari 6 selesai").assertExists()
        r.onNodeWithText("Tambah").performClick(); tunggu("2 dari 7 selesai")
        for (t in listOf("Komponen", "Ikon", "Formulir", "Setelan", "Pesanan")) { r.onNode(hasText(t) and hasClickAction()).performClick(); r.waitForIdle(); r.onNode(hasText(t) and hasClickAction()).assertIsSelected() }
        r.onNodeWithText("2 dari 7 selesai").assertExists()
    }

    @Test fun cariIkonDanFormulir() {
        r.setContent { Box(Modifier.requiredSize(390.dp, 760.dp)) { AplikasiContoh(awal = 2) } }
        r.onNodeWithContentDescription("Cari, misalnya kopi atau kirim").performTextInput("coffee"); r.waitForIdle()
        r.onNodeWithText("kopi").assertExists(); r.onNodeWithText("beranda").assertDoesNotExist()
        r.onNodeWithContentDescription("Cari, misalnya kopi atau kirim").performTextReplacement("zzzz"); r.onNodeWithText("Tidak ketemu").assertExists(); r.onNodeWithText("Lihat semua").performClick(); r.onNodeWithText("beranda").assertExists()
        r.onNode(hasText("Formulir") and hasClickAction()).performClick()
        r.onNode(hasText("Daftar") and hasClickAction()).performClick(); r.onNodeWithText("Nama wajib diisi").assertExists()
        r.onNodeWithContentDescription("Nama lengkap").performTextInput("Rina"); r.onNodeWithContentDescription("Email").performTextInput("rina@contoh.id"); r.onNodeWithContentDescription("Password").performTextInput("rahasia123")
        r.onNodeWithText("Nama wajib diisi").assertDoesNotExist()
        r.onNode(hasText("Daftar") and hasClickAction()).performClick(); tunggu("Contoh pendaftaran berhasil")
    }

    @Test fun lembarDanDialog() {
        r.setContent { Box(Modifier.requiredSize(390.dp, 760.dp)) { AplikasiContoh(awal = 1) } }
        r.onNodeWithText("Buka lembar bawah").performScrollTo().performClick(); r.waitForIdle()
        r.onNodeWithContentDescription("Nama pemesan").assertExists(); r.onNodeWithContentDescription("Tutup").performClick(); r.waitForIdle(); r.onNodeWithContentDescription("Nama pemesan").assertDoesNotExist()
        r.onNodeWithText("Hapus akun").performScrollTo().performClick(); r.onNodeWithText("Hapus akun?").assertExists(); r.onNodeWithText("Batal").performClick(); r.onNodeWithText("Hapus akun?").assertDoesNotExist()
    }

    private fun klik(t: String) { r.onNode(hasText(t) and hasClickAction()).performScrollTo().performClick(); r.waitForIdle() }
    private fun ada(t: String) = r.onNodeWithText(t).assertExists()
    private fun tidakAda(t: String) = r.onNodeWithText(t).assertDoesNotExist()

    @Test fun keluarAkunLaluMasukLagi() {
        val k = KendaliContoh(4); r.setContent { Box(Modifier.requiredSize(390.dp, 760.dp)) { AplikasiContoh(kendali = k) } }
        klik("Keluar dari akun"); ada("Keluar dari akun ini?"); ada("nama@contoh.id"); r.onNodeWithText("Tetap di sini").performClick(); r.waitForIdle(); tidakAda("Keluar dari akun ini?"); assertEquals(false, k.sudahKeluar)
        klik("Keluar dari akun"); r.onNodeWithText("Keluar").performClick(); r.waitForIdle(); r.onNodeWithContentDescription("Kamu sudah keluar").assertExists(); r.onNodeWithText("Masuk lagi").performClick(); r.waitForIdle(); ada("2 dari 6 selesai")
    }

    @Test fun isianBelumDisimpanDitanya() {
        val k = KendaliContoh(4); k.profil = true; r.setContent { Box(Modifier.requiredSize(390.dp, 760.dp)) { AplikasiContoh(kendali = k) } }
        r.runOnIdle { k.pindah(0) }; r.waitForIdle(); tidakAda("Belum disimpan"); assertEquals(0, k.layar)
        r.runOnIdle { k.layar = 4; k.profil = true }; r.waitForIdle(); r.onNodeWithContentDescription("Nama").performTextReplacement("Rina")
        r.onNode(hasText("Ikon") and hasClickAction()).performClick(); r.waitForIdle(); ada("Belum disimpan"); assertEquals(4, k.layar)
        r.onNodeWithText("Lanjut mengisi").performClick(); r.waitForIdle(); tidakAda("Belum disimpan"); assertEquals(true, k.profil)
        klik("Kembali"); r.onNodeWithText("Buang").performClick(); r.waitForIdle(); assertEquals("Nama Akun", k.nama); assertEquals(false, k.profil)
        r.runOnIdle { k.profil = true }; r.waitForIdle(); r.onNodeWithContentDescription("Nama").performTextReplacement("Rina"); klik("Kembali")
        r.onNode(hasText("Simpan") and hasClickAction() and hasAnyAncestor(isDialog())).performClick(); r.waitUntil(8000) { k.nama == "Rina" && !k.profil }
    }

    /** HP mendatar: semua tujuan tetap terlihat walau layarnya pendek. */
    @Test fun relDiLayarPendek() {
        r.setContent { Box(Modifier.requiredSize(800.dp, 340.dp)) { AplikasiContoh() } }
        for (t in listOf("Pesanan", "Komponen", "Ikon", "Formulir", "Setelan")) { val b = r.onNode(hasContentDescription(t) and hasClickAction()).assertIsDisplayed().getBoundsInRoot(); assertEquals(true, b.bottom - b.top >= 48.dp, "$t terpotong: $b") }
    }

    /** Lebar 840dp ke atas: sidebar penuh, dan palet bisa menjalankan semua menu. */
    @Test fun sisiDanPalet() {
        val k = KendaliContoh(temaAwal = 1)
        r.setContent { Box(Modifier.requiredSize(1100.dp, 720.dp)) { AplikasiContoh(kendali = k) } }
        r.onNodeWithText("Semua isinya contoh").assertIsDisplayed(); r.onNode(hasText("Ikon") and hasClickAction()).performClick().assertIsSelected()
        k.palet = true; r.waitForIdle(); val kolom = r.onNodeWithContentDescription("Cari menu atau perintah")
        kolom.performTextInput("order"); r.waitForIdle(); r.onNodeWithText("Tambah pesanan contoh").performClick(); r.waitForIdle()
        r.onNodeWithText("2 dari 7 selesai").assertExists(); assertEquals(false, k.palet)
    }

    /** HP sempit dengan huruf diperbesar: semua tombol utama tetap bisa ditekan dan tidak keluar layar. */
    @Test fun hurufBesarDiLayarSempit() {
        r.setContent { CompositionLocalProvider(LocalDensity provides Density(1f, 1.6f)) { Box(Modifier.requiredSize(320.dp, 640.dp)) { AplikasiContoh(awal = 3) } } }
        val n = r.onNode(hasText("Daftar") and hasClickAction()).performScrollTo().assertIsDisplayed().getBoundsInRoot()
        assertEquals(true, n.right - n.left <= 320.dp)
    }
}
