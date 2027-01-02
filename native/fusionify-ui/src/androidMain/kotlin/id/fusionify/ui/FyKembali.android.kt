package id.fusionify.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable actual fun FyKembali(aktif: Boolean, onKembali: () -> Unit) = BackHandler(aktif, onKembali)
