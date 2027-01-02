# FUSIONIFY UI native

Komponen FUSIONIFY untuk aplikasi **Android, Windows, Linux, dan iPhone**, ditulis sekali dengan Kotlin dan Compose Multiplatform. Aturannya sama dengan versi web: stiker, titik, segel (lihat "Stiker Hidup" di `DESIGN.md`).

| Folder | Isi | Status |
| --- | --- | --- |
| `fusionify-ui/` | Pustaka komponen. Android, iOS, dan JVM (Windows, Linux) | siap dipakai |
| `contoh/` | Isi aplikasi contoh, dipakai bersama semua platform | siap |
| `contoh-android/` | Pembungkus Android, hasilnya APK | siap |
| `contoh-desktop/` | Pembungkus Windows dan Linux, hasilnya `.msi`, `.deb`, atau folder tanpa pasang | siap |
| `contoh-ios/` | Pembungkus iPhone dan iPad (Xcode), dengan uji sentuh di simulator | siap, belum dicoba di iPhone asli |

Aplikasi Android lama yang memakai layout XML tetap bisa memakai `tokens/android/res/` (warna, gaya, ikon) tanpa Compose.

## Membangun APK contoh

Butuh JDK 17 atau lebih baru dan Android SDK (`ANDROID_HOME`). Android Studio sudah membawa keduanya.

```bash
cd native
./gradlew :contoh-android:assembleRelease   # hasil: contoh-android/build/outputs/apk/release/
./gradlew jvmTest                           # uji komponen dan foto semua layar ke contoh/build/gambar/
```

APK contoh juga dibuat otomatis di GitHub Actions (workflow **Native**, bagian Artifacts). Kunci tanda tangannya kunci debug komputer yang membangun, jadi kalau pemasangan ditolak karena tanda tangan beda, hapus dulu versi lamanya. Aplikasi sungguhan wajib memakai kunci rilis sendiri yang disimpan di luar repo.

## Membangun aplikasi desktop

```bash
./gradlew :contoh-desktop:run                   # langsung jalankan
./gradlew :contoh-desktop:createDistributable   # folder tanpa pasang, membawa Java sendiri
./gradlew :contoh-desktop:packageMsi            # hanya bisa di Windows
./gradlew :contoh-desktop:packageDeb            # hanya bisa di Linux
```

Keduanya juga dibuat GitHub Actions (workflow **Native**). Pemasangnya belum ditandatangani, jadi Windows SmartScreen akan memperingatkan. Aplikasi sungguhan butuh sertifikat code signing. Paket `.deb` mengikuti versi Ubuntu yang membangunnya (24.04); untuk distro lain pakai versi tanpa pasang.

```kotlin
fun main() = application {
    FyJendela(::exitApplication, "Nama aplikasi", rememberFyJendela("id.fusionify.nama"), ikon = logo, onTombol = ::pintasan) {
        FyTema {
            FyBingkaiJendela("Nama aplikasi", logo, tengah = { sempit -> FyTombolPalet({ palet = true }, sempit = sempit) }) { FyRangka(...) { } }
            FyPalet(palet, { palet = false }, perintah)
        }
    }
}
```

## Membangun aplikasi iPhone dan iPad

Butuh Mac dengan Xcode 16 atau lebih baru dan JDK 17 ke atas. Buka `contoh-ios/Contoh.xcodeproj`, pilih simulator, tekan Run; bagian Kotlin ikut dibangun sendiri. Bangun pertama lama karena mengunduh kompiler iOS.

```bash
./contoh-ios/uji.sh          # bangun, pakai di simulator iPhone dan iPad, foto ke contoh-ios/build/foto/
ULANG=6 ./contoh-ios/uji.sh  # ulangi uji formulir, untuk mencari kegagalan yang kadang muncul
```

Tanpa Mac, semuanya dijalankan GitHub Actions (workflow **Native**, job iphone). Untuk memasang di iPhone asli, pilih Team di Xcode (Signing & Capabilities): akun Apple gratis cukup untuk iPhone sendiri, TestFlight dan App Store butuh Apple Developer Program. File `.ipa` di Artifacts belum ditandatangani, jadi tidak bisa langsung dipasang.

Kompilasi Kotlin untuk iOS bisa dicek di Linux dan Windows: `./gradlew :contoh:compileKotlinIosSimulatorArm64`.

```kotlin
// iosMain
fun layarUtama() = ComposeUIViewController {
    FyTemaPerangkat(gelap)               // jam dan papan ketik ikut tema; null = ikut sistem
    FyTema(gelap ?: isSystemInDarkTheme()) { FyRangka(...) { } }
}
```

## Menjaga isian yang belum disimpan

```kotlin
val jaga = rememberFyPenjaga(
    berubah = { nama != tersimpan.nama },
    onSimpan = { server.simpan(nama) },   // false atau galat = tetap di layar ini dengan pesan
    onKembali = tutup,                    // tombol kembali Android
)
FyTombol("Kembali", { jaga.pergi(tutup) })
```

Semua jalan keluar dari layar itu, termasuk menu navigasi, lewat `jaga.pergi { ... }`. Menutup jendela di Windows dan Linux ditangani `FyJendela`. Di iPhone tidak ada yang bisa mencegah aplikasi ditutup dari daftar aplikasi, jadi untuk isian panjang simpan juga drafnya.

## Memakai di aplikasi lain

Pasang kit sebagai submodule, lalu di `settings.gradle.kts` aplikasi:

```kotlin
include(":fusionify-ui")
project(":fusionify-ui").projectDir = file("fusionify-ui-kit/native/fusionify-ui")
```

Versi plugin diambil dari version catalog bernama `libs`; samakan isinya dengan `native/gradle/libs.versions.toml`. Lalu `implementation(project(":fusionify-ui"))`.

```kotlin
setContent {
    FyTema {                                  // tema gelap dan "hapus animasi" ikut perangkat
        FyRangka(tujuan, terpilih, { terpilih = it }, fab = { lebar -> FyFab("Tambah", FyGambar.Tambah, ::tambah, lebar = lebar) }) {
            FyLayar { Column { FyJudul("Pesanan"); /* isi */ } }
        }
    }
}
```

## Komponen

| Kelompok | Nama |
| --- | --- |
| Dasar | `FyTema`, `FyTeks`, `FyIkon` + `FyGambar` (341 ikon), `Modifier.fyStiker`, `Modifier.fyLubang` |
| Titik dan segel | `FyLayar`, `FyJudul`, `FyTitik`, `FySegelHitung`, `FyPemuat`, `FyKerja` |
| Aksi | `FyTombol`, `FyTombolIkon`, `FyTombolTeks`, `FyFab` |
| Isian | `FyKolom`, `FyKolomCari`, `FySakelar`, `FyCentang`, `FySegmen`, `FyChipPilih` |
| Tanggal dan jam | `FyPilihTanggal`, `FyPilihRentang` + `FyRentangCepat`, `FyPilihJam`, `FyKalender`, `FySegelBulan`, `FyTanggal`, `FyRentang`, `FyWaktu` |
| Pilihan dan kode | `FyPilihCari` + `FyPilihan` (lebih dari sekitar 10 pilihan), `FyKodeOtp`, `FyKirimUlang` |
| Grafik | `FyGrafikBatang`, `FyGrafikGaris`, `FyGrafikSegel`, `FyKpi`, `FyNilai`, `FyPembanding`, `FyBagian` |
| Unggah | `FyUnggah` + `rememberFyUnggahan`, `FyBerkas`, `FyGagalUnggah`, `rememberFyPilihBerkas` |
| Angka | `FyTema.bahasa.angka()`, `.ringkas()`, `.rupiah()`, `.ukuranBerkas()` |
| Gulir | `fyLuncur()` untuk `flingBehavior` di semua daftar dan layar yang digulir, `FyBilahGulir` |
| Navigasi | `FyRangka` (bar bawah di HP, rel mulai 600dp, sidebar mulai 840dp), `FyBarBawah`, `FyRel`, `FySisi`, `LocalFySnackbar` |
| Tetikus dan papan ketik | `FyMenu`, `FyWilayahMenu` (klik kanan), `FyPalet`, `FyTombolPalet`, `FyTombolKeyboard`, `FyBilahGulir` |
| Jendela (Windows, Linux) | `FyJendela`, `FyBingkaiJendela`, `rememberFyJendela`, `FyTempel` |
| Keluar | `FyTanya`, `FyKeluarAkun`, `FyPamit`, `rememberFyPenjaga` (belum disimpan), `FyTekanLagi` dan `FyKembali` (tombol kembali Android) |
| Permukaan | `FyKartu`, `FyIsiBaris`, `FyBarisLepas` + `rememberFyLepas`, `FyLembar`, `FyDialog` |
| Status | `FyChip`, `FyLabelContoh`, `FyLencana`, `FyKemajuan`, `FyAvatar` |
| Maskot | `FyMaskot`, `FyGelembung`, `FyKeadaan` |

Tanggal, pilihan, dan kode:

```kotlin
var tanggal by remember { mutableStateOf<FyTanggal?>(null) }
FyPilihTanggal(tanggal, { tanggal = it }, "Tanggal acara", min = FyTanggal.hariIni())
FyPilihCari(kota.map { FyPilihan(it.kode, it.nama, kelompok = it.provinsi) }, pilih, { pilih = it }, "Kota")
FyKodeOtp(kode, { kode = it; galat = null }, "Kode dari SMS", onLengkap = { periksa(it) }, galat = galat)
```

Kirim ke server dengan `tanggal.iso` (`2027-08-17`) dan `jam.iso` (`09:30`), bukan teks yang tampil. Kalau kodenya salah, isi `galat` dan kosongkan `kode`.

Grafik dan unggah:

```kotlin
val b = FyTema.bahasa
FyGrafikBatang("Pemasukan per hari", hari.map { FyNilai(it.singkat, it.jumlah, it.tanggal) }, tulis = { b.rupiah(it) }) // jumlah null = belum ada data

val bukti = rememberFyUnggahan(setOf("pdf", "jpg", "png"), maksBerkas = 3) { file, maju -> api.kirim(file.nama, file.baca(), maju) }
FyUnggah(bukti, "Bukti transfer", onBuang = { hapusDiServer(it.berkas) })
FyTombol("Kirim", { ... }, aktif = !bukti.sibuk && bukti.beres)
```

Laporkan kemajuan asli lewat `maju`. Jenis dan ukuran file tetap wajib diperiksa lagi di server. Beri `FyLabelContoh()` selama angkanya masih contoh.

Proses dari tombol:

```kotlin
val kerja = rememberFyKerja()
FyTombol("Simpan", kerja = kerja, onClick = {
    scope.launch {
        try { kerja.jalankan { maju -> simpan(); maju(1, 2); kirim(); maju(2, 2) } }
        catch (e: IOException) { pesan = "Tidak tersambung. Coba lagi." }   // titik merah tinggal di tombol, pesannya kamu yang tulis
    }
})
```

Baris yang bisa dilepas dan ditempel lagi (buat `rememberFyLepas` di luar `LazyColumn`):

```kotlin
val lepas = rememberFyLepas<Int> { id -> hapusDiServer(id) }          // dipanggil setelah 12 detik, atau saat layar ditutup
items(pesanan, key = { it.id }) { p ->
    FyBarisLepas(lepas, p.id, p.nama) { buang ->
        FyKartu { FyIsiBaris(p.nama, akhir = { FyTombolIkon(FyGambar.Hapus, "Buang ${p.nama}", buang) }) }
    }
}
```

## Aturan

- Warna hanya dari `FyTema.warna`, teks hanya dari `FyTema.teks`. `FyToken.kt` dan `FyIkonData.kt` dibuat otomatis (`node scripts/build-tokens.mjs`, `npm run build:ikon`), jangan diedit.
- Huruf dan maskot diambil dari `tokens/fonts-ttf/` dan `mascot/` saat membangun, jadi tidak ada salinan kedua.
- Satu titik per layar. `FyRangka` sudah membuatnya; dialog dan lembar punya sendiri.
- Tidak memakai Material. Jangan mencampur komponen Material di layar yang sama.
- Ubah komponen = tambah ujinya di `fusionify-ui/src/jvmTest`.

## Yang belum ada

Slider, carousel, dan stepper (form bertahap). Versi webnya ada di `css/controls.css`. Di desktop: pintasan Windows + panah tidak menempelkan jendela (pakai seret, klik dua kali, atau klik kanan di bilah judul), dan tema "ikut sistem" di Linux tergantung desktopnya. Pembagian layar di engsel HP lipat juga belum; yang sudah baru perpindahan bar bawah ke rel.
