package id.fusionify.ui

import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Rule

class GulirTest {
    @get:Rule val r = createComposeRule()

    /** Lama luncuran (milidetik) dan jauhnya, untuk dorongan [v] titik per detik. */
    private fun luncur(s: ScrollState, lingkup: CoroutineScope, l: FlingBehavior, v: Float): Pair<Long, Int> {
        r.mainClock.autoAdvance = false; var selesai = false; val dari = s.value; val t0 = r.mainClock.currentTime
        r.runOnUiThread { lingkup.launch { s.scroll { with(l) { performFling(v) } }; selesai = true } }
        while (!selesai && r.mainClock.currentTime - t0 < 9000) { r.mainClock.advanceTimeByFrame(); r.waitForIdle() }
        return r.mainClock.currentTime - t0 to s.value - dari
    }

    /** Putaran uji iPhone 2 Januari 2027: layar meluncur 131 titik (dorongan sekitar 262), ketukan 2,3 detik kemudian hanya menghentikan layar. */
    @Test fun luncuranIphoneSelesaiSaatSudahTerlihatBerhenti() {
        val s = ScrollState(0); lateinit var lingkup: CoroutineScope
        r.setContent { lingkup = rememberCoroutineScope(); Column(Modifier.requiredSize(300.dp, 400.dp).verticalScroll(s)) { Spacer(Modifier.height(20_000.dp)) } }
        r.waitForIdle(); val d = Density(1f)
        val (lama, jauhLama) = luncur(s, lingkup, Luncur(exponentialDecay(2.002f / 4.2f, 1f / 3)), 262f)
        val (baru, jauhBaru) = luncur(s, lingkup, Luncur(lambatIphone(d)), 262f)
        println("bawaan: $lama ms, $jauhLama titik. baru: $baru ms, $jauhBaru titik")
        assertTrue(lama > 2800, "luncuran bawaan ternyata cuma $lama ms"); assertTrue(baru < 1600, "masih $baru ms"); assertTrue(jauhLama - jauhBaru in 0..9, "jauhnya berubah ${jauhLama - jauhBaru} titik")
    }

    @Test fun sisaDoronganDiUjungDikembalikan() {
        val s = ScrollState(0); lateinit var lingkup: CoroutineScope
        r.setContent { lingkup = rememberCoroutineScope(); Column(Modifier.requiredSize(300.dp, 400.dp).verticalScroll(s)) { Spacer(Modifier.height(500.dp)) } }
        r.waitForIdle(); var sisa = -1f; val l = Luncur(lambatIphone(Density(1f)))
        r.runOnUiThread { lingkup.launch { s.scroll { sisa = with(l) { performFling(2000f) } } } }; r.mainClock.advanceTimeBy(3000); r.waitForIdle()
        assertEquals(100, s.value); assertTrue(sisa > 1000f, "sisa $sisa")
    }
}
