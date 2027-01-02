package id.fusionify.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Rule

@OptIn(ExperimentalTestApi::class)
class IsianTest {
    @get:Rule val r = createComposeRule()
    private val b = FyBahasa.Indonesia
    private fun layar(isi: @androidx.compose.runtime.Composable () -> Unit) = r.setContent { FyTema(bahasa = b) { Column(Modifier.requiredSize(900.dp, 700.dp)) { isi() } } }

    /** Hitungan kalender sendiri dibandingkan dengan java.time, setiap hari selama 400 tahun (satu putaran penuh kabisat). */
    @Test fun kalenderSamaDenganJava() {
        var j = LocalDate.of(1800, 1, 1); val awal = j.toEpochDay().toInt()
        for (n in 0..146_200) { val t = FyTanggal.dariHari(awal + n); check(t.tahun == j.year && t.bulan == j.monthValue && t.hari == j.dayOfMonth && t.hariKe == awal + n && t.hariPekan == j.dayOfWeek.value % 7) { "$j beda: $t" }; j = j.plusDays(1) }
        assertEquals(LocalDate.now().toString(), FyTanggal.hariIni().iso)
    }

    @Test fun tanggalDanRentang() {
        assertEquals("2027-02-28", FyTanggal(2027, 1, 31).tambahBulan(1).iso); assertEquals("2028-02-29", FyTanggal(2027, 12, 31).tambahBulan(2).iso); assertEquals("2026-12-31", FyTanggal(2027, 3, 31).tambahBulan(-3).iso)
        assertNull(FyTanggal.dariIso("2027-02-30")); assertNull(FyTanggal.dariIso("besok")); assertEquals(FyTanggal(2027, 1, 2), FyTanggal.dariIso("2027-01-02")); assertFailsWith<IllegalArgumentException> { FyTanggal(2027, 13, 1) }
        assertEquals("Sabtu, 2 Januari 2027", FyTanggal(2027, 1, 2).panjang(b))
        val k = FyTanggal(2027, 3, 2)
        assertEquals(listOf("2 Mar 2027", "1 Mar 2027", "24 Feb 2027 s.d. 2 Mar 2027", "1 Feb 2027 s.d. 2 Mar 2027", "1 Mar 2027 s.d. 2 Mar 2027", "1 Feb 2027 s.d. 28 Feb 2027", "1 Jan 2027 s.d. 2 Mar 2027"), FyRentangCepat.entries.map { it.hitung(k).pendek(b) })
        assertEquals(listOf(1, 1, 7, 30), FyRentangCepat.entries.take(4).map { it.hitung(k).jumlahHari })
    }

    @Test fun pilihTanggalLewatSegelBulan() {
        var t by mutableStateOf<FyTanggal?>(FyTanggal(2027, 1, 15)); layar { FyPilihTanggal(t, { t = it }, "Tanggal acara", min = FyTanggal(2027, 1, 10), maks = FyTanggal(2027, 8, 20)) }
        r.onNodeWithContentDescription("Tanggal acara").assert(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.StateDescription, "15 Jan 2027")).performClick(); r.waitForIdle()
        r.onNodeWithContentDescription("Sabtu, 9 Januari 2027").assertIsNotEnabled(); r.onNodeWithContentDescription("Jumat, 15 Januari 2027").assertIsSelected()
        r.onNodeWithContentDescription("Januari 2027, Pilih bulan").performClick(); r.waitForIdle()
        r.onNodeWithContentDescription("September 2027").assertIsNotEnabled(); r.onNodeWithContentDescription("Tahun berikutnya").assertIsNotEnabled(); r.onNodeWithContentDescription("Agustus 2027").performClick(); r.waitForIdle()
        r.onNodeWithContentDescription("Sabtu, 21 Agustus 2027").assertIsNotEnabled(); r.onNodeWithContentDescription("Selasa, 17 Agustus 2027").performClick(); r.waitForIdle()
        assertEquals("2027-08-17", t?.iso); r.onNodeWithContentDescription("Selasa, 17 Agustus 2027").assertDoesNotExist()
        r.onNodeWithContentDescription("Tanggal acara").performClick(); r.waitForIdle(); r.onNodeWithText("Hapus").performClick(); r.waitForIdle(); assertNull(t)
    }

    @Test fun kalenderDenganPapanKetik() {
        var t: FyTanggal? = null; layar { FyKalender(FyTanggal(2027, 1, 31), { t = it }, Modifier.semanticsTag()) }
        val k = r.onNodeWithTag("kal"); k.requestFocus(); r.waitForIdle()
        k.performKeyInput { pressKey(Key.PageDown); pressKey(Key.Enter) }; assertEquals("2027-02-28", t?.iso)
        k.performKeyInput { pressKey(Key.DirectionRight); pressKey(Key.DirectionDown); pressKey(Key.Enter) }; assertEquals("2027-03-08", t?.iso)
        k.performKeyInput { pressKey(Key.MoveHome); pressKey(Key.DirectionLeft); pressKey(Key.Enter) }; assertEquals("2027-02-28", t?.iso)
    }
    private fun Modifier.semanticsTag() = then(Modifier.testTag("kal"))

    @Test fun rentangTerbalikDirapikan() {
        var n by mutableStateOf<FyRentang?>(FyRentang(FyTanggal(2027, 1, 4), FyTanggal(2027, 1, 6))); layar { FyPilihRentang(n, { n = it }, "Periode", cepat = listOf(FyRentangCepat.HariIni)) }
        r.onNodeWithContentDescription("Periode").performClick(); r.waitForIdle(); r.onNodeWithContentDescription("Rabu, 20 Januari 2027").performClick(); r.waitForIdle()
        r.onNodeWithText("Pilih tanggal selesai").assertExists(); r.onNodeWithText("Pakai").assertIsNotEnabled(); r.onNodeWithContentDescription("Selasa, 12 Januari 2027").performClick(); r.waitForIdle()
        r.onNodeWithContentDescription("Jumat, 15 Januari 2027").assertIsSelected(); assertEquals(4, n!!.mulai.hari); r.onNodeWithText("Pakai").performClick(); r.waitForIdle(); assertEquals("12 Jan 2027 s.d. 20 Jan 2027", n?.pendek(b))
    }

    @Test fun cariPilihan() {
        val isi = listOf(FyPilihan("bgr", "Bogor", kelompok = "Jawa Barat"), FyPilihan("slo", "Surakarta", kelompok = "Jawa Tengah", kata = "solo"), FyPilihan("bks", "Bekasi", kelompok = "Jawa Barat", aktif = false)) + (1..2000).map { FyPilihan("x$it", "Kota $it", kelompok = "Lain") }
        assertEquals(listOf("bgr"), cariPilihan(isi, " barat BOG").map { it.nilai }); assertEquals(listOf("slo"), cariPilihan(isi, "solo").map { it.nilai }); assertEquals(isi.size, cariPilihan(isi, "  ").size)
        var k by mutableStateOf<String?>(null); layar { FyPilihCari(isi, k, { k = it }, "Kota") }
        r.onNodeWithContentDescription("Kota").performClick(); r.waitForIdle(); r.onNodeWithText("JAWA BARAT").assertExists(); val c = r.onNodeWithContentDescription("Cari")
        c.assertIsFocused(); c.performTextInput("zzz"); r.waitForIdle(); r.onAllNodesWithText("Tidak ada yang cocok").assertCountEquals(1)
        c.performTextReplacement("jawa"); r.waitForIdle(); c.performKeyInput { pressKey(Key.DirectionDown); pressKey(Key.Enter) }; r.waitForIdle() // Bekasi mati, jadi dilewati
        assertEquals("slo", k); r.onNodeWithContentDescription("Cari").assertDoesNotExist()
        r.onNodeWithContentDescription("Kota").performClick(); r.waitForIdle(); r.onNodeWithContentDescription("Cari").performTextInput("1999"); r.waitForIdle(); r.onNodeWithText("Kota 1999").performClick(); r.waitForIdle(); assertEquals("x1999", k)
    }

    @Test fun jamDalamBatas() {
        var j by mutableStateOf<FyWaktu?>(null); layar { FyPilihJam(j, { j = it }, "Jam mulai", min = FyWaktu(9, 30), maks = FyWaktu(21, 0)) }
        r.onNodeWithContentDescription("Jam mulai").performClick(); r.waitForIdle(); r.onNodeWithText("Pakai 09.30").assertIsEnabled()
        r.onNodeWithContentDescription("Menit 25").assertIsNotEnabled(); r.onNodeWithContentDescription("Jam 10").performClick(); r.onNodeWithContentDescription("Menit 25").assertIsEnabled().performClick(); r.waitForIdle(); r.onNodeWithText("Pakai 10.25").performClick(); r.waitForIdle(); assertEquals("10:25", j?.iso)
    }

    /** Pesan galat pernah tersembunyi di balik papan ketik iPhone: yang digulir masuk layar cuma kotaknya. */
    @Test fun pesanGalatIkutTampil() {
        var galat by mutableStateOf<String?>(null)
        layar { Column(Modifier.requiredSize(400.dp, 130.dp).verticalScroll(rememberScrollState())) { Spacer(Modifier.height(400.dp)); FyKodeOtp("", { }, "Kode", galat = galat); FyKolom("", { }, "Nama", galat = galat?.let { "Nama salah" }); Spacer(Modifier.height(600.dp)) } }
        r.onNodeWithContentDescription("Kode, 6 digit").requestFocus(); r.waitForIdle(); galat = "Belum cocok"; r.mainClock.advanceTimeBy(1500); r.waitForIdle(); r.onNodeWithText("Belum cocok").assertIsDisplayed()
        r.onNodeWithContentDescription("Nama").requestFocus(); r.mainClock.advanceTimeBy(1500); r.waitForIdle(); r.onNodeWithText("Nama salah").assertIsDisplayed()
    }

    @Test fun kodeOtp() {
        assertEquals("482913", rapikanKode("Kode kamu: 482 913. Jangan dibagikan", 6, true)); assertEquals("AB12C", rapikanKode("ab-12c9", 5, false)); assertEquals("", rapikanKode("١٢٣", 6, true))
        var v by mutableStateOf(""); var lengkap = mutableListOf<String>(); var galat by mutableStateOf<String?>(null)
        layar { FyKodeOtp(v, { v = it; galat = null }, "Kode", onLengkap = { lengkap += it; if (it == "123456") { galat = "Salah"; v = "" } }, galat = galat) }
        val k = r.onNodeWithContentDescription("Kode, 6 digit"); k.performTextInput("12a"); r.waitForIdle(); assertEquals("12", v); k.performTextInput("3456"); r.waitForIdle()
        assertEquals(listOf("123456"), lengkap); assertEquals("", v); r.onNodeWithText("Salah").assertExists()
        k.performTextInput("99 88 77"); r.waitForIdle(); assertEquals("998877", v); r.onNodeWithText("Salah").assertDoesNotExist(); assertEquals(2, lengkap.size); k.performTextInput("1"); r.waitForIdle(); assertEquals(2, lengkap.size)
    }
}
