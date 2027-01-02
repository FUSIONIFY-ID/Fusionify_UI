package id.fusionify.contoh

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.fusionify.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val HARI = "Senin Selasa Rabu Kamis Jumat Sabtu Minggu".split(' ')
private val UANG = listOf(320.0, 410.0, 280.0, 365.0, 520.0, 610.0, 450.0, 390.0, 480.0, 555.0).map { it * 1000 }
private val KOTA = listOf(
    "Jawa Barat" to "Bogor Depok Bekasi Bandung Cimahi Cirebon Sukabumi Tasikmalaya Banjar", "Banten" to "Tangerang Serang Cilegon", "Jawa Tengah" to "Semarang Surakarta Magelang Pekalongan Salatiga Tegal",
    "Jawa Timur" to "Surabaya Malang Batu Blitar Kediri Madiun Mojokerto Pasuruan Probolinggo", "Sumatera Utara" to "Medan Binjai Padangsidimpuan Sibolga", "Sulawesi Selatan" to "Makassar Palopo Parepare",
).flatMap { (prov, kota) -> kota.split(' ').map { FyPilihan(it, it, kelompok = prov, kata = if (it == "Surakarta") "solo" else "") } }

@Composable
private fun Bagian(judul: String, isi: @Composable () -> Unit) = Column(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.spacedBy(12.dp)) { FyTeks(judul, gaya = FyTema.teks.judulS); isi() }

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LayarKomponen() {
    val scope = rememberCoroutineScope(); val snackbar = LocalFySnackbar.current
    var tab by rememberSaveable { mutableIntStateOf(0) }; var a by rememberSaveable { mutableStateOf(true) }; var b by rememberSaveable { mutableStateOf(false) }
    var c1 by rememberSaveable { mutableStateOf(true) }; var c2 by rememberSaveable { mutableStateOf(false) }; var saring by rememberSaveable { mutableIntStateOf(0) }
    var lembar by remember { mutableStateOf(false) }; var dialog by remember { mutableStateOf(false) }; var maju by rememberSaveable { mutableFloatStateOf(0.58f) }
    val papan = LocalFocusManager.current; var putus by rememberSaveable { mutableStateOf(false) }
    var tanggal by remember { mutableStateOf<FyTanggal?>(null) }; var rentang by remember { mutableStateOf<FyRentang?>(null) }; var jam by remember { mutableStateOf<FyWaktu?>(null) }
    var kota by rememberSaveable { mutableStateOf<String?>(null) }; var kode by rememberSaveable { mutableStateOf("") }; var salah by remember { mutableStateOf<String?>(null) }
    LayarGulir("Komponen", "Coba sentuh semuanya. Yang melayang bisa ditekan, yang rata sedang dipakai.") {
        val simpan = rememberFyKerja(); val gagal = rememberFyKerja(); var pesan by remember { mutableStateOf<String?>(null) }
        Bagian("Tombol") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FyTombol("Simpan", { scope.launch { simpan.jalankan { m -> for (i in 1..6) { delay(220); m(i, 6) } }; snackbar.tampil("Tersimpan") } }, ikon = FyGambar.Cek, kerja = simpan)
                FyTombol("Coba gagal", { pesan = null; scope.launch { try { gagal.jalankan { delay(1400); error("putus") } } catch (e: IllegalStateException) { pesan = "Tidak tersambung. Coba lagi sebentar lagi." } } }, rupa = FyRupa.Garis, ikon = FyGambar.Kirim, kerja = gagal)
                FyTombol("Hapus akun", { dialog = true }, rupa = FyRupa.Bahaya, ikon = FyGambar.Hapus)
                FyTombol("Mati", {}, aktif = false)
            }
            pesan?.let { FyTeks(it, gaya = FyTema.teks.kecil, warna = FyTema.warna.danger) }
        }
        Bagian("Pilihan") {
            FySegmen(listOf("Hari", "Minggu", "Bulan"), tab, { tab = it })
            FyKartu { Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { FySakelar(a, { a = it }, "Notifikasi pesanan"); FySakelar(b, { b = it }, "Suara"); FyCentang(c1, { c1 = it }, "Kirim struk lewat email"); FyCentang(c2, { c2 = it }, "Ingat pilihan ini") } }
            Row(Modifier.horizontalScroll(rememberScrollState(), flingBehavior = fyLuncur()), Arrangement.spacedBy(8.dp)) { listOf("Semua", "Baru", "Diproses", "Selesai").forEachIndexed { i, t -> FyChipPilih(t, i == saring, { saring = i }) } }
        }
        Bagian("Tanggal, jam, dan pilihan") {
            FyPilihTanggal(tanggal, { tanggal = it }, "Tanggal acara", petunjuk = "Pilih tanggal", min = FyTanggal.hariIni(), bantuan = "Ketuk nama bulannya untuk pindah bulan lewat segel.")
            FyPilihRentang(rentang, { rentang = it }, "Periode laporan", petunjuk = "Pilih periode", cepat = FyRentangCepat.entries)
            FyPilihJam(jam, { jam = it }, "Jam mulai", petunjuk = "Pilih jam", min = FyWaktu(8, 0), maks = FyWaktu(21, 0))
            FyPilihCari(KOTA, kota, { kota = it }, "Kota", petunjuk = "Pilih kota")
        }
        Bagian("Kode verifikasi") {
            FyKodeOtp(kode, { kode = it; salah = null }, "Kode dari SMS", onLengkap = { if (it == "123456") { salah = "Kodenya belum cocok. Coba cek lagi."; kode = "" } else { papan.clearFocus(); snackbar.tampil("Kode diterima") } }, galat = salah, bantuan = "Contoh: 123456 dianggap salah, yang lain diterima.")
            FyKirimUlang({ snackbar.tampil("Ini contoh, tidak ada SMS yang dikirim") })
        }
        Bagian("Grafik") {
            FyLabelContoh(); val bhs = FyTema.bahasa
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FyKpi("Pemasukan", bhs.rupiah(3_840_000.0, pendek = true), Modifier.weight(1f), FyGambar.Dompet, 12.4, "dari minggu lalu", tren = UANG, utama = true)
                FyKpi("Dibatalkan", "3", Modifier.weight(1f), FyGambar.Keranjang, -25.0, "dari minggu lalu", naikItuBaik = false, tren = listOf(4.0, 2.0, 3.0, 1.0, 0.0))
            }
            FyKartu { FyGrafikBatang("Pesanan per hari", listOf(4.0, 7.0, 5.0, 8.0, 11.0, null, null).mapIndexed { i, v -> FyNilai(HARI[i].take(3), v, HARI[i]) }, Modifier.padding(16.dp), FyPembanding("Minggu lalu", listOf(5.0, 4.0, 6.0, 6.0, 9.0, 12.0, 8.0)), tulis = { "${bhs.angka(it)} pesanan" }) }
            FyKartu { FyGrafikGaris("Pemasukan per hari", UANG.mapIndexed { i, v -> FyNilai("${i + 1}", v, "${i + 1} Januari") }, Modifier.padding(16.dp), tulis = { bhs.rupiah(it) }) }
            FyKartu { FyGrafikSegel("Porsi penjualan", listOf(FyBagian("Kopi susu", 46.0), FyBagian("Roti bakar", 27.0), FyBagian("Teh tarik", 18.0), FyBagian("Donat", 6.0), FyBagian("Air mineral", 3.0)), Modifier.padding(16.dp)) }
        }
        Bagian("Unggah file") {
            val kirim: suspend (FyBerkas, (Float) -> Unit) -> Unit = { _, m -> for (i in 1..24) { delay(90); m(i / 24f); if (putus && i == 14) throw FyGagalUnggah("Internet terputus. Coba lagi.") } }
            FyUnggah(rememberFyUnggahan(setOf("pdf", "jpg", "png", "webp", "txt"), maksBerkas = 3, onUnggah = kirim), "Bukti dan dokumen", bantuan = "Ini contoh, tidak ada file yang benar-benar dikirim.")
            FyUnggah(rememberFyUnggahan(FyBerkas.GAMBAR, maksMb = 10.0, onUnggah = kirim), "Foto produk")
            FyCentang(putus, { putus = it }, "Anggap internetnya putus")
        }
        Bagian("Status dan hitungan") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { FyChip("Aktif", FyStatus.Aktif); FyChip("Beta", FyStatus.Beta); FyChip("Dalam pengembangan", FyStatus.Dikembangkan); FyChip("Direncanakan", FyStatus.Direncanakan); FyChip("Layanan berakhir", FyStatus.Berakhir) }
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(18.dp), Alignment.CenterVertically) {
                FySegelHitung(maju, 1f, ukuran = 92.dp, tengah = FyTema.warna.paper)
                Column(Modifier.weight(1f), Arrangement.spacedBy(10.dp)) { FyTeks("${(maju * 100).toInt()}%", gaya = FyTema.teks.angka); FyKemajuan(maju, "Kemajuan contoh"); FyTombol("Tambah", { maju = if (maju >= 1f) 0f else (maju + 0.14f).coerceAtMost(1f) }, kecil = true, rupa = FyRupa.Garis) }
                FyPemuat()
            }
        }
        Bagian("Permukaan") {
            FyKartu(onClick = { snackbar.tampil("Kartu ditekan", "Batalkan") }) { FyIsiBaris("Rina Amelia", ket = "Kartu yang bisa ditekan", awal = { FyAvatar("Rina Amelia") }, akhir = { FyIkon(FyGambar.ChevronKanan) }) }
            FyTombol("Buka lembar bawah", { lembar = true }, Modifier.fillMaxWidth(), FyRupa.Garis, FyGambar.ChevronAtas)
        }
        Bagian("Maskot") { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) { FyMaskot(FyPose.Sambut, tinggi = 170.dp); FyGelembung("Hai, aku juga ada di sini!", Modifier.weight(1f, fill = false).padding(top = 12.dp)) } }
    }
    FyLembar(lembar, { lembar = false }, "Saring pesanan") {
        var x by remember { mutableStateOf("") }
        FyKolom(x, { x = it }, "Nama pemesan", petunjuk = "Contoh: Rina"); FySakelar(a, { a = it }, "Hanya yang belum dibayar"); FyTombol("Terapkan", { lembar = false }, Modifier.fillMaxWidth())
    }
    FyDialog(dialog, { dialog = false }, "Hapus akun?", "Ini hanya contoh, tidak ada yang benar-benar dihapus. Hal yang tidak bisa dibatalkan selalu ditanya dulu.", "Ya, hapus", { snackbar.tampil("Contoh selesai, tidak ada yang dihapus") }, bahaya = true)
}

@Composable
internal fun LayarIkon() = FyLayar(Modifier.fillMaxSize()) {
    val w = FyTema.warna; val snackbar = LocalFySnackbar.current; var cari by rememberSaveable { mutableStateOf("") }; var terisi by rememberSaveable { mutableStateOf(0) }
    val hasil = remember(cari, terisi) { val q = cari.trim().lowercase(); FyGambar.entries.filter { (q.isEmpty() || q in it.nama || q in it.kata) && (terisi == 0 || it.adaTerisi) } }
    val gulir = rememberLazyGridState()
    LazyVerticalGrid(GridCells.Adaptive(92.dp), Modifier.fillMaxSize(), gulir, flingBehavior = fyLuncur(), contentPadding = PaddingValues(20.dp, 24.dp, 20.dp, 40.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item(key = "atas", span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(bottom = 10.dp), Arrangement.spacedBy(14.dp)) { FyJudul("${FyGambar.entries.size} ikon"); FyKolomCari(cari, { cari = it }, "Cari, misalnya kopi atau kirim"); FySegmen(listOf("Garis", "Terisi"), terisi, { terisi = it }) }
        }
        items(hasil, key = { it.nama }) { i ->
            Column(Modifier.clickable { snackbar.tampil("FyGambar.${i.name}") }.padding(vertical = 12.dp, horizontal = 2.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
                FyIkon(i, ukuran = 32.dp, terisi = terisi == 1); FyTeks(i.nama.replace('-', ' '), gaya = FyTema.teks.kecil.copy(fontSize = FyUkuranHuruf.label), warna = w.ink2, rata = TextAlign.Center, maksBaris = 2)
            }
        }
        if (hasil.isEmpty()) item(key = "kosong", span = { GridItemSpan(maxLineSpan) }) { FyKeadaan(FyPose.Kosong, "Tidak ketemu", "Coba kata lain, boleh bahasa Inggris juga.", aksi = "Lihat semua", onAksi = { cari = "" }) }
    }
    Box(Modifier.fillMaxSize()) { FyBilahGulir(gulir) }
}

@Composable
internal fun LayarFormulir() {
    val scope = rememberCoroutineScope(); val fokus = LocalFocusManager.current
    var nama by rememberSaveable { mutableStateOf("") }; var email by rememberSaveable { mutableStateOf("") }; var sandi by rememberSaveable { mutableStateOf("") }
    var dikirim by rememberSaveable { mutableStateOf(false) }; var selesai by rememberSaveable { mutableStateOf(false) }
    val gNama = if (nama.isBlank()) "Nama wajib diisi" else null
    val gEmail = if (email.isBlank()) "Email wajib diisi" else if (!Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$").matches(email.trim())) "Format email belum benar" else null
    val gSandi = if (sandi.length < 8) "Minimal 8 karakter" else null
    LayarGulir(if (selesai) "Selesai" else "Daftar akun", if (selesai) null else "Kirim dalam keadaan kosong, lalu lihat titiknya pergi ke mana.") {
        if (selesai) { FyKeadaan(FyPose.Senang, "Contoh pendaftaran berhasil", "Tidak ada data yang dikirim atau disimpan.", aksi = "Ulangi", onAksi = { selesai = false; dikirim = false; nama = ""; email = ""; sandi = "" }); return@LayarGulir }
        val kerja = rememberFyKerja()
        val kirim = {
            dikirim = true; fokus.clearFocus()
            if (gNama == null && gEmail == null && gSandi == null) { scope.launch { kerja.jalankan { delay(1600) }; selesai = true } }
            Unit
        }
        FyKolom(nama, { nama = it }, "Nama lengkap", petunjuk = "Contoh: Rina Amelia", galat = gNama.takeIf { dikirim }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
        FyKolom(email, { email = it }, "Email", petunjuk = "nama@contoh.id", galat = gEmail.takeIf { dikirim }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next))
        FyKolom(sandi, { sandi = it }, "Password", galat = gSandi.takeIf { dikirim }, bantuan = "Minimal 8 karakter", sandi = true, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { kirim() }))
        FyTombol("Daftar", kirim, Modifier.fillMaxWidth(), ikon = FyGambar.Maju, kerja = kerja)
    }
}
