package id.fusionify.ui

import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity

@Composable
actual fun fyLuncur(): FlingBehavior { val d = LocalDensity.current; return remember(d) { Luncur(lambatIphone(d)) } }
