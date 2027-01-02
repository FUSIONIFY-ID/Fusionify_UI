package id.fusionify.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.junit.Rule

class KomponenTest {
    @get:Rule val r = createComposeRule()

    @Test fun kelopakJujur() {
        assertEquals(listOf(0, 1, 11, 12, 12, 0, 6), listOf(fyKelopak(0, 200), fyKelopak(1, 200), fyKelopak(199, 200), fyKelopak(200, 200), fyKelopak(250, 200), fyKelopak(5, 0), fyKelopak(50, 100)))
    }

    /** Tombol bekerja di dalam dialog, sedangkan titiknya milik layar di belakangnya. */
    @Test fun kerjaDariLayarLainTidakGalat() {
        var hasil = ""
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { FyLayar { Column { FyJudul("Layar"); val kerja = rememberFyKerja(); val scope = rememberCoroutineScope()
            androidx.compose.ui.window.Dialog(onDismissRequest = {}) { FyTombol("Kirim", { scope.launch { hasil = try { kerja.jalankan { delay(300) }; "selesai" } catch (e: Throwable) { "$e" } } }, kerja = kerja) } } } } }
        r.onNodeWithText("Kirim").performClick(); r.waitUntil(5000) { hasil != "" }; assertEquals("selesai", hasil)
    }

    @Test fun semuaIkonTerbaca() {
        val p = androidx.compose.ui.graphics.vector.PathParser()
        for (i in FyGambar.entries) {
            val b = p.parsePathString(i.garis).toPath().getBounds()
            assertTrue(b.left >= 1.3f && b.top >= 1.3f && b.right <= 22.7f && b.bottom <= 22.7f, "${i.nama} keluar kisi: $b")
            if (i.adaTerisi) { val s = p.parsePathString(i.isi).toPath().getBounds(); assertTrue(s.left >= .4f && s.top >= .4f && s.right <= 23.6f && s.bottom <= 23.6f && s.width > 6f, "${i.nama} terisi keluar kisi: $s") }
            if (i.tr > 0) assertTrue(i.tx - i.tr >= 1.5f && i.tx + i.tr <= 22.8f && i.ty - i.tr >= 1.5f && i.ty + i.tr <= 22.8f, "titik ${i.nama} keluar kisi")
        }
        assertEquals(FyGambar.entries.size, FyGambar.entries.map { it.nama }.toSet().size)
    }

    @Test fun titikMengikutiKolomDanGalat() {
        lateinit var titik: FyTitik; var email by mutableStateOf(""); var kirim by mutableStateOf(false)
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { FyLayar(Modifier.size(360.dp, 600.dp)) { titik = LocalFyTitik.current!!; Column {
            FyJudul("Masuk"); FyKolom(email, { email = it }, "Email", galat = if (kirim && '@' !in email) "Email belum benar" else null); FyKolom("", {}, "Nama"); FyTombol("Kirim", { kirim = true })
        } } } }
        assertFalse(titik.pergi)
        r.onNodeWithContentDescription("Email").performClick(); r.waitForIdle()
        assertTrue(titik.pergi && !titik.salah)
        r.onNodeWithText("Kirim").performClick(); r.waitForIdle()
        r.onNodeWithText("Email belum benar").assertExists(); assertTrue(titik.salah)
        r.onNodeWithContentDescription("Email").performTextInput("rina@contoh.id"); r.waitForIdle()
        r.onNodeWithText("Email belum benar").assertDoesNotExist(); assertFalse(titik.salah)
    }

    @Test fun tombolBekerjaSekaliDanGalatDiteruskan() {
        lateinit var titik: FyTitik; var jalan = 0; var pesan = ""
        r.mainClock.autoAdvance = false
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { FyLayar(Modifier.size(360.dp, 400.dp)) { titik = LocalFyTitik.current!!; val s = rememberCoroutineScope(); val k = rememberFyKerja(); Column {
            FyJudul("Simpan"); FyTombol("Simpan data", { s.launch { try { k.jalankan { jalan++; delay(1000); error("putus") } } catch (e: IllegalStateException) { pesan = e.message!! } } }, kerja = k)
        } } } }
        val b = r.onNodeWithText("Simpan data"); b.performClick(); r.mainClock.advanceTimeBy(400)
        b.assertIsNotEnabled(); b.performClick(); r.mainClock.advanceTimeBy(300)
        assertTrue(titik.pergi); assertEquals(1, jalan)
        r.mainClock.advanceTimeBy(1500)
        assertEquals("putus", pesan); assertTrue(titik.salah); b.assertIsEnabled()
    }

    @Test fun lepasTempelLagiLaluHabis() {
        val isi = mutableStateListOf("Kopi", "Teh"); val dihapus = mutableListOf<String>(); var tampil by mutableStateOf(true)
        r.mainClock.autoAdvance = false
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { if (tampil) { val l = rememberFyLepas<String> { dihapus += it; isi -= it }; l.jeda = { false }; Column(Modifier.size(360.dp, 400.dp)) { isi.forEach { n -> androidx.compose.runtime.key(n) { FyBarisLepas(l, n, n) { lepas -> FyKartu { FyIsiBaris(n, akhir = { FyTombolIkon(FyGambar.Hapus, "Buang $n", lepas) }) } } } } } } } }
        r.onNodeWithContentDescription("Buang Kopi").performClick(); r.mainClock.advanceTimeBy(700)
        r.onNodeWithText("Kopi dilepas", substring = true).assertExists(); assertTrue(dihapus.isEmpty())
        r.onNodeWithText("Tempel lagi").performClick(); r.mainClock.advanceTimeBy(900)
        r.onNodeWithText("Kopi").assertExists(); r.mainClock.advanceTimeBy(14000); assertTrue(dihapus.isEmpty(), "yang sudah ditempel lagi tidak boleh terhapus")
        // Geser pendek kembali, geser jauh melepas
        r.onNodeWithText("Teh").performTouchInput { down(centerLeft); moveBy(androidx.compose.ui.geometry.Offset(60f, 0f)); up() }; r.mainClock.advanceTimeBy(900)
        r.onNodeWithText("Tempel lagi").assertDoesNotExist()
        r.onNodeWithText("Teh").performTouchInput { down(centerLeft); repeat(10) { moveBy(androidx.compose.ui.geometry.Offset(26f, 0f)) }; advanceEventTime(300); up() }; r.mainClock.advanceTimeBy(900)
        r.onNodeWithText("Tempel lagi").assertExists(); r.mainClock.advanceTimeBy(13000)
        assertEquals(listOf("Teh"), dihapus); assertEquals(listOf("Kopi"), isi.toList())
        // Layar ditutup saat masih menunggu: penghapusan tetap dijalankan
        r.onNodeWithContentDescription("Buang Kopi").performClick(); r.mainClock.advanceTimeBy(700); tampil = false; r.mainClock.advanceTimeBy(200)
        assertEquals(listOf("Teh", "Kopi"), dihapus)
    }

    @Test fun pilihanDibacaPembacaLayar() {
        r.setContent { FyTema(bahasa = FyBahasa.Indonesia) { var i by remember { mutableStateOf(0) }; var s by remember { mutableStateOf(false) }; Column { FySegmen(listOf("Hari", "Bulan"), i, { i = it }); FySakelar(s, { s = it }, "Suara"); FySegelHitung(3, 8, label = "Langkah") } } }
        r.onNodeWithText("Bulan").assertIsNotSelected().performClick().assertIsSelected()
        r.onNodeWithText("Suara").assertIsOff().performClick().assertIsOn()
        r.onNodeWithContentDescription("Langkah").assertRangeInfoEquals(androidx.compose.ui.semantics.ProgressBarRangeInfo(3f, 0f..8f))
    }
}
