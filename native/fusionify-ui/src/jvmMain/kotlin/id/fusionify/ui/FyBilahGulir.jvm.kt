package id.fusionify.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
private fun gaya() = ScrollbarStyle(minimalHeight = 48.dp, thickness = 8.dp, shape = CircleShape, hoverDurationMillis = 120, unhoverColor = FyTema.warna.blueLight.copy(alpha = 0.55f), hoverColor = FyTema.warna.blue)

private fun BoxScope.tempat() = Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(vertical = 6.dp, horizontal = 4.dp)

@Composable actual fun BoxScope.FyBilahGulir(keadaan: ScrollState) = VerticalScrollbar(rememberScrollbarAdapter(keadaan), tempat(), style = gaya())
@Composable actual fun BoxScope.FyBilahGulir(keadaan: LazyListState) = VerticalScrollbar(rememberScrollbarAdapter(keadaan), tempat(), style = gaya())
@Composable actual fun BoxScope.FyBilahGulir(keadaan: LazyGridState) = VerticalScrollbar(rememberScrollbarAdapter(keadaan), tempat(), style = gaya())
