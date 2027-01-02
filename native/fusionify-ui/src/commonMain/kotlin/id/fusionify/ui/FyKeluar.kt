package id.fusionify.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Tombol atau gerakan kembali. Hanya ada di Android; di platform lain tidak melakukan apa-apa. */
@Composable
expect fun FyKembali(aktif: Boolean = true, onKembali: () -> Unit)

/* ---------- Keluar akun ---------- */

/** "Keluar dari akun ini?" Isi [nama] dan [email] supaya orang yang punya beberapa akun tidak salah keluar. */
@Composable
fun FyKeluarAkun(terbuka: Boolean, onTutup: () -> Unit, onKeluar: () -> Unit, nama: String? = null, email: String? = null) {
    val b = FyTema.bahasa; val w = FyTema.warna
    FyTanya(terbuka, onTutup, b.keluarJudul, b.keluarIsi, FyPose.Malu, tambahan = if (nama == null) null else { {
        Row(Modifier.padding(top = 4.dp).background(w.surface, CircleShape).padding(start = 8.dp, top = 7.dp, end = 18.dp, bottom = 7.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            FyAvatar(nama, ukuran = 38.dp)
            Column { FyTeks(nama, gaya = FyTema.teks.kecil.copy(fontWeight = FyTema.teks.tebal.fontWeight), maksBaris = 1); if (email != null) FyTeks(email, gaya = FyTema.teks.kecil, warna = w.ink2, maksBaris = 1) }
        }
    } }) { m ->
        FyTombol(b.keluar, { onTutup(); onKeluar() }, m, ikon = FyGambar.Keluar)
        FyTombol(b.tetapDiSini, onTutup, m, FyRupa.Garis)
    }
}

/** Layar setelah keluar akun. */
@Composable
fun FyPamit(onMasuk: () -> Unit, modifier: Modifier = Modifier) {
    val b = FyTema.bahasa
    FyLayar(modifier.fillMaxSize().background(FyTema.warna.paper)) { BoxWithConstraints(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
        val pendek = maxHeight < 440.dp
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState(), flingBehavior = fyLuncur()).padding(24.dp), Arrangement.spacedBy(10.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
            if (!pendek) FyGelembung(b.dadah); FyMaskot(FyPose.Sambut, tinggi = if (pendek) 120.dp else 200.dp)
            FyJudul(b.sudahKeluar); FyTeks(b.sudahKeluarIsi, Modifier.widthIn(max = 360.dp), warna = FyTema.warna.ink2, rata = TextAlign.Center)
            FyTombol(b.masukLagi, onMasuk, Modifier.padding(top = 8.dp).widthIn(min = 220.dp))
        }
    } }
}

/* ---------- Menutup aplikasi dengan tombol kembali (Android) ---------- */

/**
 * Kembali dari layar mana pun ke tujuan pertama dulu ([keAwal]), lalu "Tekan sekali lagi untuk keluar", baru aplikasinya tertutup.
 * Panggil sekali di dalam [FyRangka], sebelum isi layarnya. Di platform lain tidak melakukan apa-apa.
 */
@Composable
fun FyTekanLagi(diAwal: Boolean = true, keAwal: () -> Unit = {}) {
    val kabar = LocalFySnackbar.current; val teks = FyTema.bahasa.tekanLagi; var siap by remember { mutableStateOf(false) }
    FyKembali(!diAwal, keAwal)
    FyKembali(diAwal && !siap) { siap = true; kabar.tampil(teks) }
    // Sama lamanya dengan kabarnya: selama tulisannya terlihat, janjinya berlaku
    LaunchedEffect(siap) { if (siap) { delay(4000); siap = false } }
}

/* ---------- Isian yang belum disimpan ---------- */

/** Pintu keluar aplikasi. [FyJendela] memakainya supaya menutup jendela juga bertanya kalau ada isian yang belum disimpan. */
@Stable
class FyPintu {
    internal val penjaga = mutableStateListOf<FyPenjaga>()
    fun lewat(pergi: () -> Unit) = lewat(emptySet(), pergi)
    private fun lewat(sudah: Set<FyPenjaga>, pergi: () -> Unit) { val p = penjaga.lastOrNull { it !in sudah && it.berubah }; if (p == null) pergi() else p.pergi { lewat(sudah + p, pergi) } }
}

val LocalFyPintu = staticCompositionLocalOf<FyPintu?> { null }

/** Penjaga satu layar isian. Buat dengan [rememberFyPenjaga]. */
@Stable
class FyPenjaga internal constructor() {
    internal var cek: () -> Boolean = { false }
    internal var tujuan by mutableStateOf<(() -> Unit)?>(null)
    val berubah get() = cek()
    /** Pakai ini untuk semua jalan keluar dari layarnya. Kalau tidak ada yang berubah, langsung pergi tanpa ditanya. */
    fun pergi(ke: () -> Unit) { if (berubah) tujuan = ke else ke() }
}

/**
 * Bertanya sebelum isian yang belum disimpan hilang: simpan, lanjut mengisi, atau buang.
 * [berubah] dibandingkan dengan data terakhir yang tersimpan. [onSimpan] mengembalikan false (atau melempar galat) kalau gagal, dan orangnya tetap di layar itu.
 * [onKembali] = tujuan tombol kembali Android.
 */
@Composable
fun rememberFyPenjaga(berubah: () -> Boolean, onSimpan: suspend () -> Boolean, onKembali: (() -> Unit)? = null): FyPenjaga {
    val p = remember { FyPenjaga() }; p.cek = berubah; val pintu = LocalFyPintu.current; val b = FyTema.bahasa
    DisposableEffect(pintu, p) { pintu?.penjaga?.add(p); onDispose { pintu?.penjaga?.remove(p) } }
    FyKembali(onKembali != null) { p.pergi { onKembali?.invoke() } }
    val scope = rememberCoroutineScope(); val getar = LocalHapticFeedback.current; val kerja = remember(getar) { FyKerja(null, getar) }; var gagal by remember { mutableStateOf(false) }
    val tutup = { if (!kerja.sibuk) { p.tujuan = null; gagal = false } }
    FyTanya(p.tujuan != null, tutup, b.belumDisimpan, b.belumDisimpanIsi, tambahan = if (!gagal) null else { { FyTeks(b.gagalSimpan, Modifier.semantics { liveRegion = LiveRegionMode.Assertive }, gaya = FyTema.teks.kecil.copy(fontWeight = FyTema.teks.tebal.fontWeight), warna = FyTema.warna.danger, rata = TextAlign.Center) } }) { m ->
        FyTombol(b.simpan, {
            val ke = p.tujuan; gagal = false
            scope.launch {
                try { kerja.jalankan { check(onSimpan()) }; p.tujuan = null; ke?.invoke() } catch (e: CancellationException) { throw e } catch (e: Throwable) { e.printStackTrace(); gagal = true }
            }
        }, m, kerja = kerja)
        FyTombol(b.lanjutMengisi, tutup, m, FyRupa.Garis, aktif = !kerja.sibuk)
        FyTombolTeks(b.buang, { if (!kerja.sibuk) { val ke = p.tujuan; tutup(); ke?.invoke() } }, m)
    }
    return p
}
