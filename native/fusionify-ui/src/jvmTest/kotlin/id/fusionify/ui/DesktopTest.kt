package id.fusionify.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowState
import java.awt.Point
import java.awt.Rectangle
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Rule

@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
class DesktopTest {
    @get:Rule val r = createComposeRule()

    @Test fun tempatMenempel() {
        val layar = Rectangle(1920, 0, 1367, 768); val area = Rectangle(1920, 0, 1367, 728)
        assertEquals(FyTempel.Kiri, zonaTempel(layar, Point(1920, 300))); assertEquals(FyTempel.Kanan, zonaTempel(layar, Point(3286, 300)))
        assertEquals(FyTempel.Penuh, zonaTempel(layar, Point(2500, 0))); assertNull(zonaTempel(layar, Point(2500, 767)))
        val a = tempatTempel(area, FyTempel.Kiri)!!; val b = tempatTempel(area, FyTempel.Kanan)!!
        assertEquals(a.x + a.width, b.x); assertEquals(area.x + area.width, b.x + b.width); assertEquals(728, b.height); assertNull(tempatTempel(area, FyTempel.Bebas))
    }

    @Test fun jendelaSelaluMuatDiLayar() {
        val kecil = Rectangle(0, 0, 1024, 720)
        assertEquals(Rectangle(0, 0, 1024, 720), muatkan(kecil, Rectangle(-48, -20, 1120, 760)))
        assertEquals(Rectangle(324, 220, 700, 500), muatkan(kecil, Rectangle(900, 600, 700, 500)))
        assertEquals(Rectangle(1930, 40, 800, 600), muatkan(Rectangle(1920, 30, 1366, 738), Rectangle(1930, 40, 800, 600)))
    }

    /** Menutup jendela: gagal menyimpan = tetap terbuka dengan pesan, berhasil = tertutup, dan tidak ditanya dua kali. */
    @Test fun menutupJendelaMenungguIsian() {
        val pintu = FyPintu(); var kotor by mutableStateOf(true); var bisa = false; var tertutup = 0
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { androidx.compose.runtime.CompositionLocalProvider(LocalFyPintu provides pintu) { Box(Modifier.requiredSize(900.dp, 600.dp)) { rememberFyPenjaga({ kotor }, { bisa }) } } } }
        r.runOnIdle { pintu.lewat { tertutup++ } }; r.waitForIdle(); assertEquals(0, tertutup); r.onNodeWithText("Belum disimpan").assertExists()
        r.onNodeWithText("Simpan").performClick(); r.waitUntil(6000) { r.onAllNodesWithText("Belum tersimpan. Coba lagi, atau lanjut mengisi dulu.").fetchSemanticsNodes().isNotEmpty() }; assertEquals(0, tertutup)
        bisa = true; r.onNodeWithText("Simpan").performClick(); r.waitUntil(6000) { tertutup == 1 }; r.waitForIdle(); r.onNodeWithText("Belum disimpan").assertDoesNotExist()
        kotor = false; r.runOnIdle { pintu.lewat { tertutup++ } }; assertEquals(2, tertutup)
    }

    @Test fun gambarDikecilkanBertahap() {
        val g = androidx.compose.ui.graphics.ImageBitmap(420, 600); assertEquals(600, g.diperkecil(400).height); val k = g.diperkecil(64); assertEquals(75, k.height); assertEquals(53, k.width)
    }

    @Test fun ingatanJendelaRusakDiabaikan() {
        val f = File.createTempFile("jendela", ".properties")
        f.writeText("x=10\ny=20\nlebar=100\ntinggi=900\ntempel=Kanan\n"); assertEquals(Rectangle(10, 20, 360, 900) to FyTempel.Kanan, FyKeadaanJendela.muat(f))
        f.writeText("x=abc\ntempel=Miring"); assertNull(FyKeadaanJendela.muat(f)); f.delete(); assertNull(FyKeadaanJendela.muat(f)); assertEquals(FyTempel.Bebas, FyKeadaanJendela(WindowState(), null).tempel)
    }

    @Test fun efekAnimasiWindows() {
        fun k(v: String) = "\r\nHKEY_CURRENT_USER\\Control Panel\\Desktop\r\n    UserPreferencesMask    REG_BINARY    $v\r\n"
        assertFalse(animasiWindowsMati(k("9E1E078012000000"))); assertTrue(animasiWindowsMati(k("9012078010000000"))); assertFalse(animasiWindowsMati("")); assertFalse(animasiWindowsMati(k("9E")))
    }

    @Test fun menuKlikKananDenganPapanKetik() {
        val jejak = mutableListOf<String>()
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { Box(Modifier.size(600.dp, 400.dp)) { FyWilayahMenu({ listOf(FyIsiMenu("Mati", aktif = false) { jejak += "mati" }, FyIsiMenu("Salin") { jejak += "salin" }, FyIsiMenu("Buang", bahaya = true, pisah = true) { jejak += "buang" }) }) { FyTombol("Baris", { jejak += "klik" }) } } } }
        r.onNodeWithText("Baris").performMouseInput { rightClick() }; r.waitForIdle()
        r.onNodeWithText("Mati").assertExists(); assertTrue(jejak.isEmpty(), "klik kanan tidak boleh menekan tombolnya")
        r.onNodeWithText("Salin").performKeyInput { pressKey(Key.DirectionDown); pressKey(Key.DirectionDown); pressKey(Key.Enter) }; r.waitForIdle()
        assertEquals(listOf("buang"), jejak); r.onNodeWithText("Salin").assertDoesNotExist()
        r.onNodeWithText("Baris").performMouseInput { rightClick() }; r.waitForIdle(); r.onNodeWithText("Salin").performKeyInput { pressKey(Key.Escape) }; r.waitForIdle(); r.onNodeWithText("Salin").assertDoesNotExist()
    }

    @Test fun paletCariLaluEnter() {
        var buka by mutableStateOf(true); var hasil = ""
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { Box(Modifier.requiredSize(900.dp, 600.dp)) { FyPalet(buka, { buka = false }, listOf(FyPerintah("Pesanan", FyGambar.Struk, "Menu") { hasil = "pesanan" }, FyPerintah("Pakai tema gelap", FyGambar.Gelap, "Aksi", kata = "dark") { hasil = "gelap" }, FyPerintah("Pakai tema terang", FyGambar.Terang, "Aksi", kata = "light") { hasil = "terang" })) } } }
        val kolom = r.onNodeWithContentDescription("Cari menu atau perintah"); kolom.assertIsFocused(); kolom.performTextInput("tema dark"); r.waitForIdle()
        r.onNodeWithText("Pesanan").assertDoesNotExist(); r.onNodeWithText("Pakai tema gelap").assertExists()
        kolom.performTextReplacement("zzz"); r.onNodeWithText("Tidak ketemu. Coba kata lain.").assertExists(); kolom.performKeyInput { pressKey(Key.Enter) }; assertEquals("", hasil)
        kolom.performTextReplacement("tema"); r.waitForIdle(); kolom.performKeyInput { pressKey(Key.DirectionDown); pressKey(Key.Enter) }; r.waitForIdle()
        assertEquals("terang", hasil); assertFalse(buka)
    }

    @Test fun petunjukHanyaSaatDisorot() {
        r.mainClock.autoAdvance = false
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { Column(Modifier.size(400.dp)) { FyTombolIkon(FyGambar.Salin, "Salin tautan", {}) } } }
        val t = r.onNodeWithContentDescription("Salin tautan"); r.onNodeWithText("Salin tautan", useUnmergedTree = true).assertDoesNotExist()
        t.performMouseInput { moveTo(center) }; r.mainClock.advanceTimeBy(900); r.onNodeWithText("Salin tautan", useUnmergedTree = true).assertExists()
        t.performMouseInput { click() }; r.mainClock.advanceTimeBy(900); r.onNodeWithText("Salin tautan", useUnmergedTree = true).assertDoesNotExist()
    }
}
