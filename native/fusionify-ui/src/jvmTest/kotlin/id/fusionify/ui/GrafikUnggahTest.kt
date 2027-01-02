package id.fusionify.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import org.junit.Rule

@OptIn(ExperimentalTestApi::class)
class GrafikUnggahTest {
    @get:Rule val r = createComposeRule()
    private val b = FyBahasa.Indonesia
    private fun layar(isi: @Composable () -> Unit) = r.setContent { FyTema(diam = true, bahasa = b) { Column(Modifier.requiredSize(500.dp, 740.dp)) { isi() } } }
    private fun keadaan(t: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, t)

    @Test fun angkaDitulisBenar() {
        assertEquals("1.250.000", b.angka(1_250_000.0)); assertEquals("-1.200,5", b.angka(-1200.5, 2)); assertEquals("0", b.angka(-0.2)); assertEquals("1,250,000.75", FyBahasa.Inggris.angka(1_250_000.75, 2)); assertEquals("999", b.angka(999.0)); assertEquals("1", b.angka(0.999, 1))
        assertEquals(listOf("0", "0,5", "9.999", "10rb", "12,5rb", "999rb", "1jt", "1,2jt", "1,5M", "-3jt"), listOf(0.0, 0.5, 9999.0, 10_000.0, 12_500.0, 999_000.0, 999_999.0, 1_234_567.0, 1.5e9, -3e6).map(b::ringkas))
        assertEquals("Rp1.250.000", b.rupiah(1_250_000.0)); assertEquals("-Rp1,3jt", b.rupiah(-1_250_001.0, true)); assertEquals("Rp123.456.789.012", b.rupiah(123_456_789_012.0))
        assertEquals(listOf("0\u00A0KB", "1\u00A0KB", "820\u00A0KB", "1,4\u00A0MB", "5\u00A0MB"), listOf(0L, 10L, 839_680L, 1_468_006L, 5L * 1024 * 1024).map(b::ukuranBerkas))
    }

    @Test fun sumbuSelaluMemuatNolDanSemuaNilai() {
        assertEquals(listOf(0.0, 2.0, 4.0, 6.0, 8.0), garisSkala(2.0, 7.0)); assertEquals(listOf(-5.0, 0.0, 5.0, 10.0), garisSkala(-3.0, 6.0)); assertEquals(listOf(0.0, 1.0), garisSkala(0.0, 0.0))
        val acak = java.util.Random(7); repeat(20_000) { val a = (acak.nextDouble() - 0.4) * Math.pow(10.0, acak.nextInt(12) - 2.0); val c = (acak.nextDouble() - 0.4) * Math.pow(10.0, acak.nextInt(12) - 2.0); val s = garisSkala(minOf(a, c), maxOf(a, c)); check(s.first() <= minOf(a, c) + 1e-6 * (s[1] - s[0]) && s.last() >= maxOf(a, c) - 1e-6 * (s[1] - s[0]) && s.any { it == 0.0 } && s.size in 2..8) { "$a $c $s" } }
    }

    @Test fun persenPas100DanBagianDigabung() {
        assertEquals(listOf(34, 33, 33), persenPas(listOf(1.0, 1.0, 1.0))); val acak = java.util.Random(3); repeat(5000) { assertEquals(100, persenPas(List(1 + acak.nextInt(4)) { acak.nextDouble() * 1000 + 0.001 }).sum()) }
        val (g, ada) = gabungBagian(listOf(FyBagian("a", 1.0), FyBagian("b", 50.0), FyBagian("c", 30.0), FyBagian("d", 2.0), FyBagian("e", 17.0), FyBagian("nol", 0.0)), "Lainnya")
        assertTrue(ada); assertEquals(listOf("b" to 50.0, "c" to 30.0, "e" to 17.0, "Lainnya" to 3.0), g.map { it.nama to it.nilai })
    }

    private val data = listOf(4.0, 7.0, 0.0, 11.0, null).mapIndexed { i, v -> FyNilai("Sen Sel Rab Kam Jum".split(' ')[i], v, "Senin Selasa Rabu Kamis Jumat".split(' ')[i]) }

    @Test fun grafikDibacaDenganSentuhanPapanKetikDanPembacaLayar() {
        layar { FyGrafikBatang("Pesanan", data, pembanding = FyPembanding("Minggu lalu", listOf(1.0, 2.0, null)), tulis = { "${b.angka(it)} buah" }) }
        val k = r.onNode(hasContentDescription("Pesanan: Senin 4 buah", substring = true)); k.assertContentDescriptionEquals("Pesanan: Senin 4 buah, Selasa 7 buah, Rabu 0 buah, Kamis 11 buah, Jumat belum ada data")
        k.assert(keadaan("Kamis, 11 buah")) // dibuka di data terakhir yang ada
        k.performTouchInput { click(Offset(width * 0.28f, height * 0.5f)) }; r.waitForIdle(); k.assert(keadaan("Selasa, 7 buah, Minggu lalu: 2 buah"))
        k.performTouchInput { swipe(Offset(width * 0.28f, height * 0.5f), Offset(width * 0.95f, height * 0.5f), 400) }; r.waitForIdle(); k.assert(keadaan("Jumat, Belum ada data"))
        k.requestFocus(); k.performKeyInput { pressKey(Key.DirectionLeft); pressKey(Key.DirectionLeft) }; k.assert(keadaan("Rabu, 0 buah")); k.performKeyInput { pressKey(Key.MoveHome) }; k.assert(keadaan("Senin, 4 buah, Minggu lalu: 1 buah"))
        k.performSemanticsAction(SemanticsActions.SetProgress) { it(3f) }; r.waitForIdle(); k.assert(keadaan("Kamis, 11 buah"))
        k.performMouseInput { moveTo(Offset(width * 0.14f, 20f)) }; r.waitForIdle(); k.assert(keadaan("Senin, 4 buah, Minggu lalu: 1 buah"))
    }

    @Test fun dataKosongTidakJadiNol() {
        layar { FyGrafikGaris("Kosong", data.map { it.copy(nilai = null) }); FyGrafikSegel("Porsi", listOf(FyBagian("x", 0.0))); FyGrafikGaris("Satu", listOf(FyNilai("Sen", 5.0))); FyGrafikBatang("Tanpa data", emptyList()) }
        r.onAllNodesWithText("Belum ada data").assertCountEquals(3); r.onNode(hasContentDescription("Satu: Sen 5")).assert(keadaan("Sen, 5"))
    }

    @Test fun segelDisentuhSesuaiSudutnya() {
        layar { FyGrafikSegel("Porsi", listOf(FyBagian("Kopi", 50.0), FyBagian("Teh", 30.0), FyBagian("Roti", 20.0))) }
        r.onNodeWithText("Kopi").assertIsSelected(); r.onNodeWithText("30 (30%)", useUnmergedTree = true).assertExists(); r.onNodeWithText("Roti").performClick(); r.waitForIdle(); r.onNodeWithText("Roti").assertIsSelected(); r.onNodeWithText("Kopi").assertIsNotSelected()
    }

    private fun f(nama: String, ukuran: Long = 1000) = FyBerkas(nama, ukuran) { ByteArray(0) }

    @Test fun fileDitolakDenganAlasan() {
        lateinit var u: FyUnggahan; layar { u = rememberFyUnggahan(setOf("pdf", "JPG"), 1.0, 2); FyUnggah(u, "Bukti") }
        r.runOnIdle { u.tambah(listOf(f("a.exe"), f("besar.pdf", 2_000_000), f("ok.PDF"), f("ok.PDF"), f("foto.jpeg"), f("tiga.pdf"))) }; r.waitForIdle()
        assertEquals(listOf("ok.PDF", "foto.jpeg"), u.isi.map { it.berkas.nama }); r.onNodeWithText("a.exe: jenis file ini tidak bisa dipakai. besar.pdf: lebih besar dari 1\u00A0MB. Paling banyak 2 file.").assertExists()
        r.onNodeWithContentDescription("Bukti, Pilih file").assertDoesNotExist(); assertTrue(u.beres)
        r.onNodeWithContentDescription("Hapus ok.PDF").performClick(); r.waitForIdle(); assertEquals(1, u.isi.size); assertNull(u.pesan); r.onNodeWithContentDescription("Bukti, Pilih file").assertExists()
    }

    @Test fun unggahGagalLaluDicobaLagi() {
        lateinit var u: FyUnggahan; var coba = 0; val gerbang = List(3) { CompletableDeferred<Unit>() }; var dibuang: String? = null
        layar { u = rememberFyUnggahan(maksBerkas = 3, onUnggah = { _, maju -> val n = coba++; maju(0.5f); gerbang[n].await(); if (n == 0) error("putus"); if (n == 1) throw FyGagalUnggah("Kuota penuh") }); FyUnggah(u, "Bukti", onBuang = { dibuang = it.berkas.nama }) }
        r.runOnIdle { u.tambah(listOf(f("a.pdf"))) }; r.waitForIdle(); assertTrue(u.sibuk); r.onNodeWithText("Mengunggah 50%").assertExists()
        gerbang[0].complete(Unit); r.waitForIdle(); r.onNodeWithText("Gagal diunggah. Coba lagi.").assertExists(); assertFalse(u.sibuk); assertFalse(u.beres)
        r.onNodeWithContentDescription("Coba lagi: a.pdf").performClick(); gerbang[1].complete(Unit); r.waitForIdle(); r.onNodeWithText("Kuota penuh").assertExists()
        r.onNodeWithContentDescription("Coba lagi: a.pdf").performClick(); gerbang[2].complete(Unit); r.waitForIdle(); r.onNodeWithText("1\u00A0KB, terunggah").assertExists(); assertTrue(u.beres)
        r.onNodeWithContentDescription("Hapus a.pdf").performClick(); r.waitForIdle(); assertEquals("a.pdf", dibuang); assertTrue(u.isi.isEmpty())
    }

    @Test fun hapusMembatalkanKirimanDanYangMenungguMaju() {
        lateinit var u: FyUnggahan; val batal = mutableListOf<String>(); layar { u = rememberFyUnggahan(maksBerkas = 3, onUnggah = { x, _ -> try { awaitCancellation() } finally { batal += x.nama } }); FyUnggah(u, "Bukti") }
        r.runOnIdle { u.tambah(listOf(f("1.pdf"), f("2.pdf"), f("3.pdf"))) }; r.waitForIdle(); assertEquals(listOf(FyTahapUnggah.Berjalan, FyTahapUnggah.Berjalan, FyTahapUnggah.Menunggu), u.isi.map { it.tahap })
        r.onNodeWithContentDescription("Hapus 1.pdf").performClick(); r.waitForIdle(); assertEquals(listOf("1.pdf"), batal); assertEquals(FyTahapUnggah.Berjalan, u.isi.last().tahap)
    }

    @Test fun gambarAsliDibacaDanDikecilkan() = runBlocking {
        val m = File("../../mascot").listFiles()!!.first { it.name.endsWith("-420.webp") }.keFyBerkas()!!; assertTrue(m.berupaGambar); assertEquals("webp", m.akhiran)
        val g = assertNotNull(gambarKecil(m.baca(), 160)); assertTrue(g.height in 160..320, "tinggi ${g.height}"); assertNull(gambarKecil(byteArrayOf(1, 2, 3), 160)); assertNull(File(".").keFyBerkas())
    }
}
