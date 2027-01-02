package id.fusionify.ui

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Luncuran setelah layar digeser. Pasang di setiap `verticalScroll`, `horizontalScroll`, `LazyColumn`, dan `LazyVerticalGrid` lewat `flingBehavior = fyLuncur()`.
 *
 * Di iPhone, luncuran bawaan Compose masih bergerak 1 sampai 2 titik per detik lama setelah terlihat berhenti. Selama itu ketukan hanya menghentikan layar,
 * jadi tombolnya terasa harus diketuk dua kali. Yang ini melambat dengan cara yang sama, tapi selesai begitu geraknya tidak terlihat lagi. Di sistem lain: bawaan.
 */
@Composable
expect fun fyLuncur(): FlingBehavior

/** Melambat seperti UIScrollView (sisa 0,998 tiap milidetik), selesai di 16 dp per detik: seperempat titik per gambar. */
internal fun lambatIphone(d: Density): DecayAnimationSpec<Float> = exponentialDecay(2.002f / 4.2f, with(d) { 16.dp.toPx() })

internal class Luncur(private val lambat: DecayAnimationSpec<Float>) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        var lalu = 0f; var sisa = 0f
        AnimationState(0f, initialVelocity).animateDecay(lambat) {
            val geser = value - lalu; val terpakai = scrollBy(geser); lalu = value
            if (abs(geser - terpakai) > 0.5f) { sisa = velocity; cancelAnimation() } // sampai ujung: sisanya untuk pantulan
        }
        return sisa
    }
}
