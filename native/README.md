# FUSIONIFY UI native

Komponen FUSIONIFY untuk aplikasi **Android, Windows, Linux, dan iPhone**, ditulis sekali dengan Kotlin dan Compose Multiplatform. Aturannya sama dengan versi web: stiker, titik, segel (lihat "Stiker Hidup" di `DESIGN.md`).

| Folder | Isi | Status |
| --- | --- | --- |
| `fusionify-ui/` | Pustaka komponen. Android dan JVM (Windows, Linux) | siap dipakai |
| `contoh/` | Isi aplikasi contoh, dipakai bersama semua platform | siap |
| `contoh-android/` | Pembungkus Android, hasilnya APK | siap |
| Windows dan Linux | Pembungkus desktop | belum, tahap 3 |
| iPhone | Target iOS dan pembungkusnya | belum, tahap 4, butuh Mac dengan Xcode |

Aplikasi Android lama yang memakai layout XML tetap bisa memakai `tokens/android/res/` (warna, gaya, ikon) tanpa Compose.

## Membangun APK contoh

Butuh JDK 17 atau lebih baru dan Android SDK (`ANDROID_HOME`). Android Studio sudah membawa keduanya.

```bash
cd native
./gradlew :contoh-android:assembleRelease   # hasil: contoh-android/build/outputs/apk/release/
./gradlew jvmTest                           # uji komponen dan foto semua layar ke contoh/build/gambar/
```

APK contoh juga dibuat otomatis di GitHub Actions (workflow **Native**, bagian Artifacts). Kunci tanda tangannya kunci debug komputer yang membangun, jadi kalau pemasangan ditolak karena tanda tangan beda, hapus dulu versi lamanya. Aplikasi sungguhan wajib memakai kunci rilis sendiri yang disimpan di luar repo.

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
| Dasar | `FyTema`, `FyTeks`, `FyIkon` + `FyGambar` (333 ikon), `Modifier.fyStiker`, `Modifier.fyLubang` |
| Titik dan segel | `FyLayar`, `FyJudul`, `FyTitik`, `FySegelHitung`, `FyPemuat`, `FyKerja` |
| Aksi | `FyTombol`, `FyTombolIkon`, `FyTombolTeks`, `FyFab` |
| Isian | `FyKolom`, `FyKolomCari`, `FySakelar`, `FyCentang`, `FySegmen`, `FyChipPilih` |
| Navigasi | `FyRangka` (bar bawah di HP, rel mulai 600dp), `FyBarBawah`, `FyRel`, `LocalFySnackbar` |
| Permukaan | `FyKartu`, `FyIsiBaris`, `FyBarisLepas` + `rememberFyLepas`, `FyLembar`, `FyDialog` |
| Status | `FyChip`, `FyLabelContoh`, `FyLencana`, `FyKemajuan`, `FyAvatar` |
| Maskot | `FyMaskot`, `FyGelembung`, `FyKeadaan` |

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

Pemilih tanggal dan jam, daftar pilihan dengan pencarian, kode OTP, unggah file, slider, carousel, dan grafik. Versi webnya ada di `css/controls.css`. Pembagian layar di engsel HP lipat juga belum; yang sudah baru perpindahan bar bawah ke rel.
