package id.fusionify.contoh

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.fusionify.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Contoh isian yang dijaga: pergi lewat jalan mana pun ditanya dulu, tapi hanya kalau memang ada yang berubah. */
@Composable
internal fun LayarProfil(k: KendaliContoh) {
    var nama by remember { mutableStateOf(k.nama) }; var email by remember { mutableStateOf(k.email) }
    val scope = rememberCoroutineScope(); val kerja = rememberFyKerja(); val kabar = LocalFySnackbar.current
    suspend fun simpan(): Boolean { delay(700); k.nama = nama.trim().ifEmpty { k.nama }; k.email = email.trim(); nama = k.nama; email = k.email; return true }
    val jaga = rememberFyPenjaga({ nama != k.nama || email != k.email }, { simpan() }, onKembali = { k.profil = false })
    DisposableEffect(jaga) { k.penjaga = jaga; onDispose { k.penjaga = null } }
    LayarGulir("Ubah profil", "Ganti sesuatu, lalu coba pergi tanpa menyimpan.") {
        FyKolom(nama, { nama = it }, "Nama", keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
        FyKolom(email, { email = it }, "Email", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done))
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
            FyTombol("Kembali", { jaga.pergi { k.profil = false } }, rupa = FyRupa.Garis, ikon = FyGambar.Kembali)
            FyTombol("Simpan", { scope.launch { kerja.jalankan { simpan() }; kabar.tampil("Tersimpan") } }, Modifier.weight(1f), ikon = FyGambar.Cek, kerja = kerja)
        }
    }
}
