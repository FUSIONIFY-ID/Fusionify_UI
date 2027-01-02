package id.fusionify.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/** File yang dipilih orang. Isinya baru dibaca saat [baca] dipanggil, jadi file besar tidak memenuhi memori lebih dulu. */
@Stable
class FyBerkas(val nama: String, val ukuran: Long, private val pembaca: suspend () -> ByteArray) {
    /** Huruf kecil tanpa titik: "pdf" */
    val akhiran = nama.substringAfterLast('.', "").lowercase()
    val berupaGambar get() = akhiran in GAMBAR
    suspend fun baca(): ByteArray = pembaca()

    companion object { val GAMBAR = setOf("jpg", "jpeg", "png", "webp", "heic", "gif") }
}

/** Lempar ini dari fungsi unggah kalau pesannya mau ditulis sendiri, mis. "Kuota penyimpanan penuh". */
class FyGagalUnggah(pesan: String) : Exception(pesan)

enum class FyTahapUnggah { Dipilih, Menunggu, Berjalan, Selesai, Gagal }

/** Satu file di daftar unggahan. */
@Stable
class FyIsiUnggah internal constructor(val berkas: FyBerkas) {
    var tahap by mutableStateOf(FyTahapUnggah.Dipilih); internal set
    /** 0 sampai 1, hanya berarti saat [FyTahapUnggah.Berjalan] */
    var maju by mutableFloatStateOf(0f); internal set
    var galat by mutableStateOf<String?>(null); internal set
    internal var kerja: Job? = null
}

/** Keadaan unggahan. Buat dengan [rememberFyUnggahan]. */
@Stable
class FyUnggahan internal constructor(
    private val scope: CoroutineScope, internal val jenis: Set<String>, internal val maksMb: Double, internal val maksBerkas: Int,
    private val bahasa: () -> FyBahasa, private val getar: HapticFeedback?, private val unggah: () -> (suspend (FyBerkas, (Float) -> Unit) -> Unit)?,
) {
    private val daftar = mutableStateListOf<FyIsiUnggah>()
    val isi: List<FyIsiUnggah> get() = daftar
    /** Alasan file ditolak, atau null */
    var pesan by mutableStateOf<String?>(null); private set
    /** Masih ada yang dikirim. Tahan tombol simpan selama ini benar. */
    val sibuk get() = daftar.any { it.tahap == FyTahapUnggah.Menunggu || it.tahap == FyTahapUnggah.Berjalan }
    /** Semuanya sudah sampai (atau memang hanya dipilih), dan tidak ada yang gagal */
    val beres get() = daftar.isNotEmpty() && daftar.all { it.tahap == FyTahapUnggah.Selesai || it.tahap == FyTahapUnggah.Dipilih }
    internal val penuh get() = maksBerkas > 1 && daftar.size >= maksBerkas
    private val jalur = Semaphore(2) // dua sekaligus: cukup cepat tanpa saling berebut sinyal

    fun tambah(berkas: List<FyBerkas>) {
        val b = bahasa(); val batas = (maksMb * 1024 * 1024).toLong(); val tolak = mutableListOf<String>()
        for (f in berkas) {
            if (jenis.isNotEmpty() && f.akhiran !in jenis) { tolak += b.jenisSalah(f.nama); continue }
            if (f.ukuran > batas) { tolak += b.terlaluBesar(f.nama, b.ukuranBerkas(batas)); continue }
            if (daftar.any { it.berkas.nama == f.nama && it.berkas.ukuran == f.ukuran && it.tahap != FyTahapUnggah.Gagal }) continue
            if (maksBerkas == 1) daftar.toList().forEach(::buang)
            if (daftar.size >= maksBerkas) { tolak += b.kebanyakan(maksBerkas); break }
            val i = FyIsiUnggah(f); daftar += i; if (unggah() != null) kirim(i)
        }
        pesan = tolak.takeIf { it.isNotEmpty() }?.joinToString(". ", postfix = "."); if (tolak.isNotEmpty()) getar?.performHapticFeedback(HapticFeedbackType.Reject)
    }

    /** Batalkan kalau masih dikirim, lalu keluarkan dari daftar. Kalau sudah terunggah, hapus juga di server lewat onBuang. */
    fun buang(i: FyIsiUnggah) { i.kerja?.cancel(); daftar -= i; pesan = null }
    fun ulangi(i: FyIsiUnggah) { if (i.tahap == FyTahapUnggah.Gagal) kirim(i) }
    fun kosongkan() { daftar.toList().forEach(::buang) }

    private fun kirim(i: FyIsiUnggah) {
        val kerjakan = unggah() ?: return
        i.tahap = FyTahapUnggah.Menunggu; i.galat = null; i.maju = 0f
        i.kerja = scope.launch {
            try {
                jalur.withPermit { i.tahap = FyTahapUnggah.Berjalan; kerjakan(i.berkas) { v -> i.maju = v.coerceIn(0f, 1f) } }
                i.maju = 1f; i.tahap = FyTahapUnggah.Selesai; getar?.performHapticFeedback(HapticFeedbackType.Confirm)
            } catch (e: CancellationException) { throw e } catch (e: Throwable) {
                i.galat = (e as? FyGagalUnggah)?.message ?: bahasa().gagalUnggah; i.tahap = FyTahapUnggah.Gagal; getar?.performHapticFeedback(HapticFeedbackType.Reject)
            }
        }
    }
}

/**
 * [jenis] = akhiran yang boleh, mis. setOf("pdf", "jpg", "png"); kosong = semua. Kalau semuanya gambar, di HP yang terbuka galeri foto.
 * [onUnggah] mengirim satu file ke server dan melaporkan kemajuan aslinya (0 sampai 1); galat apa pun = gagal dan bisa dicoba lagi. Biarkan null kalau filenya dikirim nanti bersama formulir.
 * Pemeriksaan di sini hanya untuk kenyamanan: server tetap wajib memeriksa jenis dan ukurannya sendiri.
 */
@Composable
fun rememberFyUnggahan(jenis: Set<String> = emptySet(), maksMb: Double = 5.0, maksBerkas: Int = 1, onUnggah: (suspend (FyBerkas, (Float) -> Unit) -> Unit)? = null): FyUnggahan {
    val scope = rememberCoroutineScope(); val b by rememberUpdatedState(FyTema.bahasa); val u by rememberUpdatedState(onUnggah); val g = LocalHapticFeedback.current
    return remember(jenis, maksMb, maksBerkas) { FyUnggahan(scope, jenis.map { it.lowercase().trimStart('.') }.toSet().let { if ("jpg" in it || "jpeg" in it) it + setOf("jpg", "jpeg") else it }, maksMb, maksBerkas, { b }, g, { u }) }
}

/** Buka pemilih file milik perangkat. Dipakai [FyUnggah]; panggil sendiri hanya kalau tombolnya ada di tempat lain. */
@Composable
expect fun rememberFyPilihBerkas(jenis: Set<String> = emptySet(), banyak: Boolean = false, onPilih: (List<FyBerkas>) -> Unit): () -> Unit

/** Windows dan Linux: file bisa diseret dari folder ke sini. Di HP tidak melakukan apa-apa. */
@Composable
internal expect fun Modifier.terimaSeretan(aktif: Boolean, onAtas: (Boolean) -> Unit, onJatuh: (List<FyBerkas>) -> Unit): Modifier
internal expect val bisaDiseret: Boolean

/** Gambar kecil untuk pratinjau, sudah tegak sesuai arah kameranya. null = tidak bisa dibaca. */
internal expect fun gambarKecil(isi: ByteArray, sisi: Int): ImageBitmap?

/**
 * Tempat unggah. Area putus-putusnya tempat kosong; file yang masuk jadi stiker, dan segelnya menghitung kemajuan kirim.
 * [onBuang] dipanggil saat orang menghapus file, supaya yang sudah terlanjur sampai ikut dihapus di server.
 */
@Composable
fun FyUnggah(keadaan: FyUnggahan, label: String, modifier: Modifier = Modifier, bantuan: String? = null, galat: String? = null, aktif: Boolean = true, onBuang: (FyIsiUnggah) -> Unit = {}) {
    val w = FyTema.warna; val g = FyTema.teks; val b = FyTema.bahasa; val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState(); val disorot by sumber.collectIsHoveredAsState(); var diAtas by remember { mutableStateOf(false) }
    val buka = rememberFyPilihBerkas(keadaan.jenis, keadaan.maksBerkas > 1) { keadaan.tambah(it) }
    val salah = galat ?: keadaan.pesan; val gagal = salah != null || keadaan.isi.any { it.tahap == FyTahapUnggah.Gagal }
    val titik = LocalFyTitik.current; val sasaran = remember { FySasaran() }
    if (titik != null) { LaunchedEffect(titik, gagal) { titik.kolom(sasaran, false, gagal) }; DisposableEffect(titik) { onDispose { titik.lupakan(sasaran) } } }
    val batas = b.batasBerkas(b.ukuranBerkas((keadaan.maksMb * 1024 * 1024).toLong()), keadaan.maksBerkas) + if (keadaan.jenis.isEmpty()) "" else " (${keadaan.jenis.filter { it != "jpeg" }.joinToString(", ") { it.uppercase() }})"
    Column(modifier.alpha(if (aktif) 1f else 0.5f).terimaSeretan(aktif && !keadaan.penuh, { diAtas = it }) { keadaan.tambah(it) }, Arrangement.spacedBy(8.dp)) {
        Row(Modifier.clearAndSetSemantics { }, Arrangement.spacedBy(7.dp), Alignment.CenterVertically) { FyTeks(label, gaya = g.tebal); Box(Modifier.size(11.dp).fySasaran(sasaran)) }
        if (!keadaan.penuh && !(keadaan.maksBerkas == 1 && keadaan.isi.isNotEmpty())) Column(
            Modifier.fillMaxWidth().clickable(sumber, null, aktif, role = Role.Button, onClick = buka).tangan(aktif).fyFokus(sumber, FySudut.m)
                .semantics(mergeDescendants = true) { contentDescription = "$label, ${b.pilihBerkas}"; stateDescription = batas; if (salah != null) error(salah) }
                .drawBehind {
                    val r = sudutPx(FySudut.m); drawRoundRect(if (diAtas || ditekan || disorot) w.surface2 else w.surface, cornerRadius = r)
                    if (diAtas) kotakStiker(w.surface2, w.textBlue, FySudut.m, 3.dp) else lubang(if (salah != null) w.danger else w.textBlue, Offset.Zero, size, r.x)
                }.padding(horizontal = 18.dp, vertical = 20.dp), Arrangement.spacedBy(5.dp), Alignment.CenterHorizontally,
        ) {
            FyIkon(if (FyBerkas.GAMBAR.containsAll(keadaan.jenis) && keadaan.jenis.isNotEmpty()) FyGambar.Gambar else FyGambar.Unggah, ukuran = 32.dp, warna = w.textBlue)
            FyTeks(if (bisaDiseret) b.seretBerkas else b.pilihBerkas, Modifier.clearAndSetSemantics { }, gaya = g.tebal, warna = w.textBlueDeep, rata = TextAlign.Center); FyTeks(batas, Modifier.clearAndSetSemantics { }, gaya = g.kecil, warna = w.ink2, rata = TextAlign.Center)
        }
        PesanKolom(salah, bantuan)
        keadaan.isi.forEach { i -> key(i) { BarisUnggah(i, keadaan, aktif) { keadaan.buang(i); onBuang(i) } } }
    }
}

@Composable
private fun BarisUnggah(i: FyIsiUnggah, keadaan: FyUnggahan, aktif: Boolean, buang: () -> Unit) {
    val w = FyTema.warna; val g = FyTema.teks; val b = FyTema.bahasa; val f = i.berkas; val persen = (i.maju * 100).toInt(); val gagal = i.tahap == FyTahapUnggah.Gagal; val kirim = i.tahap == FyTahapUnggah.Menunggu || i.tahap == FyTahapUnggah.Berjalan
    var gambar by remember(f) { mutableStateOf<ImageBitmap?>(null) }
    // Foto lebih dari 20 MB tidak dipratinjau: membacanya penuh ke memori bisa menutup aplikasi di HP kecil
    LaunchedEffect(f) { if (f.berupaGambar && f.ukuran < 20L * 1024 * 1024) gambar = try { withContext(Dispatchers.Default) { gambarKecil(f.baca(), 160) } } catch (e: CancellationException) { throw e } catch (e: Throwable) { null } }
    Row(Modifier.fillMaxWidth().fyStiker(w.card, FySudut.m, 3.dp, if (gagal) w.danger else w.edge).padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).clearAndSetSemantics { }, Alignment.Center) {
            val kecil = gambar
            if (kirim) FySegelHitung(i.maju, 1f, ukuran = 48.dp)
            else if (kecil != null) Image(kecil, null, Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
            else Box(Modifier.size(52.dp).drawBehind { drawRoundRect(w.surface, cornerRadius = sudutPx(12.dp)) }, Alignment.Center) { FyTeks(f.akhiran.take(4).uppercase().ifEmpty { "FILE" }, gaya = g.label.copy(letterSpacing = 0.sp), warna = w.textBlueDeep, maksBaris = 1) }
        }
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite; if (i.tahap == FyTahapUnggah.Berjalan) progressBarRangeInfo = ProgressBarRangeInfo(i.maju, 0f..1f) }) {
            FyTeks(f.nama, gaya = g.tebal, maksBaris = 1)
            val ukuran = b.ukuranBerkas(f.ukuran)
            val ket = when (i.tahap) { FyTahapUnggah.Dipilih -> ukuran; FyTahapUnggah.Menunggu -> b.menunggu; FyTahapUnggah.Berjalan -> b.mengunggah(persen); FyTahapUnggah.Selesai -> "$ukuran, ${b.terunggah.lowercase()}"; FyTahapUnggah.Gagal -> i.galat.orEmpty() }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                if (i.tahap == FyTahapUnggah.Selesai) FyIkon(FyGambar.Cek, ukuran = 16.dp, warna = w.go); FyTeks(ket, gaya = g.kecil, warna = if (gagal) w.danger else w.ink2, maksBaris = if (gagal) 4 else 1)
            }
        }
        if (gagal) FyTombolIkon(FyGambar.Ulangi, "${b.cobaLagi}: ${f.nama}", { keadaan.ulangi(i) }, aktif = aktif)
        FyTombolIkon(FyGambar.Tutup, b.buangBerkas(f.nama), buang, aktif = aktif)
    }
}
