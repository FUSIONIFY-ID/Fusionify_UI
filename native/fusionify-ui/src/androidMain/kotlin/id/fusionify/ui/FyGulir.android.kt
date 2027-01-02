package id.fusionify.ui

import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.runtime.Composable

@Composable
actual fun fyLuncur(): FlingBehavior = ScrollableDefaults.flingBehavior()
