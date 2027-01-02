# Changelog

## 1.30.0 · 3 Januari 2027

**Grafik dan unggah file untuk aplikasi** (Android, iPhone, iPad, Windows, Linux).

- **Angka dibaca di atas grafik**, bukan di kotak kecil yang tertutup jari. Sentuh, geser, arahkan tetikus, atau pakai tombol panah. Pembaca layar juga bisa menelusuri tiap datanya.
- `FyGrafikBatang` dan `FyGrafikGaris`: data yang belum ada digambar sebagai tempat kosong, tidak pernah sebagai nol. `FyPembanding` (mis. minggu lalu) digambar sebagai bekas bergaris putus-putus.
- `FyGrafikSegel`: porsi dari keseluruhan berbentuk segel. Sudutnya persis sesuai nilainya, persennya selalu berjumlah 100, dan lebih dari empat bagian digabung jadi "Lainnya" supaya warnanya tetap bisa dibedakan.
- `FyKpi`: kartu angka dengan perubahan dan garis tren kecil. Angkanya mengecil sendiri kalau kartunya sempit.
- `FyUnggah`: pilih file atau foto, di Windows dan Linux juga bisa diseret dari folder. Segel menghitung kemajuan kirim; yang gagal bisa dicoba lagi satu per satu, yang dihapus langsung batal dikirim.
- Di HP, unggahan khusus gambar membuka galeri foto tanpa meminta izin apa pun. Foto iPhone (HEIC) otomatis jadi JPEG.
- Penulisan angka Indonesia dan Inggris: `angka`, `ringkas` (1,2jt), `rupiah`, `ukuranBerkas`.

## 1.29.0 · 2 Januari 2027

**Tanggal, jam, pilihan, dan kode OTP untuk aplikasi** (Android, iPhone, iPad, Windows, Linux).

- **Pemilih bulan berbentuk segel** (`FySegelBulan`): dua belas kelopak, satu kelopak satu bulan. Ketuk nama bulan di kalender untuk membukanya.
- `FyPilihTanggal` dan `FyKalender`: batas awal dan akhir, penanda acara, bisa digeser antarbulan, lengkap dengan papan ketik (panah, Page Up/Down, Home, End, Enter).
- `FyPilihRentang`: rentang tanggal dengan pilihan cepat (hari ini, 7 hari terakhir, bulan lalu, dan lainnya). Dua bulan berdampingan di layar lebar.
- `FyPilihJam`: jam dan menit, dengan batas jam buka.
- `FyPilihCari`: daftar panjang dengan kolom cari, pengelompokan, dan kata lain (ketik "solo", ketemu Surakarta).
- `FyKodeOtp` dan `FyKirimUlang`: kotak kosong bergaris putus-putus, yang terisi jadi stiker. Menerima kode dari SMS dan tempelan seperti "Kode kamu: 482 913". Sisa waktu kirim ulang dihitung segel.
- Di HP semuanya muncul dari bawah, di layar lebar jadi kartu di tengah.
- `FyTanggal`, `FyRentang`, `FyWaktu`: hitungan tanggal tanpa pustaka tambahan.
- `FyTombolIkon` bisa dimatikan (`aktif = false`).
- **Perbaikan di iPhone**: setelah layar digulir, tombol langsung bisa diketuk. Sebelumnya ketukan pertama sering tertelan karena luncurannya masih bergerak pelan setelah terlihat berhenti. Pasang `flingBehavior = fyLuncur()` di setiap daftar dan layar yang digulir.
- **Perbaikan**: pesan galat di bawah kolom tidak lagi tertutup papan ketik. Kolom yang sedang dipakai digulir utuh bersama pesannya.
- Web: kotak OTP yang kosong ikut bergaris putus-putus di halaman `data-hidup`.

## 1.28.0 · 2 Januari 2027

**Keluar dengan tenang**, di web, Android, iPhone, Windows, dan Linux.

- **Keluar akun**: pertanyaan singkat dengan maskot dan akun yang sedang dipakai, lalu halaman "Kamu sudah keluar". Web: `<dialog class="modal tanya">` dan `templates/auth/keluar.html`. Aplikasi: `FyKeluarAkun`, `FyPamit`. Dashboard dan admin sudah memakainya (menu akun dan palet perintah).
- **Isian yang belum disimpan**: simpan, lanjut mengisi, atau buang. Hanya ditanya kalau memang ada yang berubah. Web: `<form data-jaga>` (`js/keluar.js`). Aplikasi: `rememberFyPenjaga`; menutup jendela di Windows dan Linux juga ditanya.
- **Tombol kembali Android** (`FyTekanLagi`): ke tujuan pertama dulu, lalu "Tekan sekali lagi untuk keluar".
- Komponen `FyTanya`: lembar dari bawah di HP, kartu kecil di layar lebar, tombol berjajar di HP mendatar.
- **Perbaikan**: `FyKerja` dari satu layar yang dipakai di dalam dialog bisa membuat tugasnya dianggap gagal (galat "layouts are not part of the same hierarchy").
- **Perbaikan**: `[data-open-modal]` di tautan tidak lagi ikut membuka tautannya, dan fokus kembali ke tombol menu kalau modalnya dibuka dari dropdown.
- Workflow Native sekarang juga memakai APK-nya di emulator Android.

## 1.27.0 · 2 Januari 2027

**iPhone dan iPad**: komponen dan aplikasi contoh yang sama sekarang jalan di iOS (`native/`, tahap 4 Stiker Hidup).

- Aplikasi Xcode tipis di `native/contoh-ios`; semua layarnya dari kode bersama. Bar bawah di iPhone, rel di iPad tegak, sidebar di iPad mendatar.
- `FyTemaPerangkat`: jam, baterai, dan papan ketik iPhone ikut tema yang dipilih di aplikasi.
- "Kurangi Gerakan" ikut pengaturan iPhone dan langsung berubah tanpa membuka ulang aplikasi.
- **Stiker Hidup sekarang terasa di tangan** (iPhone dan Android): getar pendek saat sakelar, centang, atau segmen berpindah, saat tarikan sudah cukup untuk melepas baris, dan saat proses berhasil atau gagal.
- Pintasan di aplikasi contoh juga menerima Cmd untuk papan ketik iPad.
- Rel dan sidebar mulai di bawah bilah status, jadi garisnya tidak lagi memotong tanggal di iPad dan tablet.
- Workflow Native memakai aplikasinya di simulator iPhone dan iPad (sentuh, ketik, geser, putar), memotretnya, lalu membangun `.ipa` tanpa tanda tangan.

## 1.26.0 · 2 Januari 2027

**Windows dan Linux**: komponen dan aplikasi contoh yang sama dengan Android sekarang jalan di desktop (`native/`, tahap 3 Stiker Hidup).

- **Jendela** (`FyJendela`, `FyBingkaiJendela`, `rememberFyJendela`): bilah judul FUSIONIFY. Diseret ke tepi layar, muncul garis putus-putus sebagai tempat kosong yang akan diisi, lalu jendelanya menempel di kiri, kanan, atau memenuhi layar. Ukuran dan posisinya diingat. Bisa juga memakai bilah judul bawaan sistem.
- **Komponen baru untuk semua platform**: `FySisi` (sidebar penuh, otomatis di `FyRangka` mulai 840dp, termasuk tablet Android), `FyPalet` + `FyTombolPalet` (palet perintah), `FyMenu` + `FyWilayahMenu` (menu dan klik kanan), `FyTombolKeyboard`, `FyBilahGulir`.
- **Tetikus dan papan ketik**: stiker terangkat saat disorot, tombol ikon punya petunjuk, cincin fokus hanya muncul untuk papan ketik dan bukan klik.
- "Kurangi gerakan" ikut pengaturan Windows (Efek animasi) dan GNOME.
- Maskot kecil di layar biasa (1x) lebih halus, termasuk di komputer tanpa kartu grafis (`ImageBitmap.diperkecil`).
- Jendela selalu muat di layar saat dibuka, juga di laptop kecil atau setelah ganti monitor.
- Aplikasi contoh desktop `native/contoh-desktop`: pemasang `.msi` dan `.deb`, serta versi tanpa pasang, dibuat GitHub Actions (workflow Native). Di sana aplikasinya dibuka dan difoto di Windows dan Linux.

## 1.25.0 · 2 Januari 2027

- **Digambar ulang supaya lebih berciri FUSIONIFY**: `web` (garis lintang gelombang, titik menyala di tepi), `edit` (pensil menulis gelombang yang berakhir di titik), `folder` (isi bergelombang), dan `awan` (berlekuk seperti segel). Ikon turunannya ikut: `folder-tambah`, `folder-buka`, `awan-unduh`, `awan-unggah`, `awan-putus`, `hujan`, `berawan`. Nama tidak berubah.
- **Delapan ikon koneksi perangkat**: `bluetooth`, `usb`, `kartu-sim`, `hotspot`, `data-seluler`, `nfc`, `kabel-lan`, `router`. Total 341 ikon, 224 punya versi terisi.

## 1.24.0 · 2 Januari 2027

**Ikon terisi**: 219 ikon punya versi isi penuh untuk keadaan aktif atau terpilih. Badannya padat, detailnya jadi lubang, dan titik i tetap menyala dengan celah di sekelilingnya.

- Bentuknya dihitung dari gambar garisnya (`ikon/terisi.mjs`, `scripts/ikon-terisi.mjs`), jadi kalau gambar garis berubah, versi terisinya ikut.
- **Web**: `#ikon-<nama>-terisi` di `ikon/ikon-terisi.svg`, dan `.ikon-pilih` yang berganti sendiri mengikuti `aria-pressed`, `aria-current`, `aria-selected`, atau `:checked`.
- **React**: `<IkonTerisi>` dan `<IkonPilih aktif>`. Datanya file terpisah, jadi tidak ikut termuat kalau tidak dipakai.
- **Android**: `fy_ikon_<nama>_terisi` (XML) dan `FyIkon(..., terisi = true)` (Compose). Bar bawah dan rel samping memakainya otomatis untuk tujuan yang aktif.
- Template `app-mobile.html` memakai ikon terisi di menu yang aktif. Katalog `templates/ikon.html` punya tampilan "Terisi".

## 1.23.0 · 2 Januari 2027

- **Keluarga ikon VPN**: `vpn` digambar ulang jadi kunci berkepala segel, sama artinya dengan ikon VPN di bar status HP. Gambar lamanya (orang di dalam perisai) tetap ada dengan nama yang lebih tepat, `akun-aman`.
- **Sembilan ikon baru**, total 333: `akun-aman`, `vpn-aktif`, `vpn-menyambung`, `vpn-putus`, `terowongan`, `terowongan-terpisah` (split tunneling), `lokasi-server`, `daya`, dan `sakelar-darurat` (kill switch).
- **`react/lucide.tsx`**: `Power` menunjuk `daya`.
- `ikon/README.md`: cara memakai ikon VPN di notifikasi Android.

## 1.22.0 · 2 Januari 2027

**Android**: komponen jadi, bukan lagi hanya token. Tahap 2 Stiker Hidup.

- **Folder baru `native/`** dengan pustaka `fusionify-ui` (Kotlin, Compose Multiplatform, tanpa Material). Satu kode untuk Android, lalu Windows, Linux, dan iPhone di tahap berikutnya.
- Komponen: tombol, FAB, kolom isian, password, pencarian, sakelar, centang, segmen, chip, kartu, baris daftar, bar bawah yang berganti jadi rel mulai 600dp, lembar bawah, dialog, snackbar, progres, avatar segel, maskot, keadaan kosong.
- Stiker Hidup lengkap: stiker penanda yang berpindah dan meninggalkan bekas, titik yang mengikuti kolom dan galat, segel penghitung, tombol bekerja (`FyKerja`), baris yang bisa dilepas dan ditempel lagi (`FyBarisLepas`).
- 324 ikon jadi `FyGambar`, warna jadi `FyTema.warna`; keduanya dibuat otomatis dari sumber yang sama dengan web.
- Tema gelap dan pengaturan "hapus animasi" ikut perangkat. Teks bawaan Indonesia atau Inggris ikut bahasa HP.
- **Aplikasi contoh** dengan lima layar. APK-nya dibuat otomatis oleh workflow baru `native.yml`.

## 1.21.0 · 2 Januari 2027

- **89 ikon baru**, total 324. Digambar sendiri dan lolos `npm run cek:ikon` (kemiripan tertinggi tetap 84%).
  - Kategori baru: **tempat dan perjalanan** (mobil, bus, kereta, pesawat, sepeda, gedung, sekolah, masjid, kasur, dan lainnya), **makanan dan kesehatan**, **cuaca dan alam**.
  - Ekspresi berbentuk segel (`sedih`, `datar`, `kaget`, `marah`, `tertawa`, melengkapi `senyum`), panah miring dan belok, berkas, waktu, alat desain, developer, dan media.
  - Keuangan: `rupiah`, `setor`, `tarik-dana`, `kalkulator`, `timbangan`, `brankas`.
- **`react/lucide.tsx`**: 82 nama lagi dipetakan, dan enam nama lama menunjuk gambar yang lebih tepat: `Building2`, `FolderOpen`, `Frown`, `Languages`, `Radio`, dan `Wand2`.

## 1.20.0 · 1 Januari 2027

- **84 ikon baru**, total 235. Semuanya digambar sendiri dengan ciri titik i, dan lolos `npm run cek:ikon` (tidak ada path identik dengan 7.036 ikon Lucide, Tabler, Heroicons, dan Feather; kemiripan tertinggi 84%).
  - **Toko dan pembayaran** (kategori baru): hadiah, kupon, tas, koin, bank, pengembalian, langganan, pindai, barcode, mahkota.
  - **Kampus dan acara** (kategori baru): wisuda, buku-terbuka, papan-tulis, tugas, catatan, kalender-tambah, kalender-cek, kopi, piala, medali, peta, rute, roket, api.
  - **Perangkat dan jendela** (kategori baru, untuk aplikasi Windows, Linux, Android): laptop, tablet, jam-tangan, tv, papan-ketik, tetikus, pelantang-kepala, baterai, baterai-isi, jendela, jendela-kecilkan, jendela-besarkan, jendela-pulihkan, bilah-samping, keluar-layar-penuh, pasang.
  - Obrolan dan panggilan, menulis dan menyunting, media, developer, keamanan, dan ikon khas `stiker`.
- **`react/lucide.tsx`**: 76 nama lagi dipetakan. Tujuh nama lama kini menunjuk gambar yang lebih tepat: `BookOpen`, `FolderPlus`, `Hash`, `Rocket`, `PanelLeft`, `Tablet`, dan `Webhook`.
- **Perbaikan**: bekas baris yang dilepas di daftar selebar layar HP tidak lagi menempel ke tepi layar.

## 1.19.0 · 1 Januari 2027

**Stiker Hidup**: bahasa gerak FUSIONIFY sendiri, tahap web. Keadaan dibaca dari cara stikernya menempel, bukan dari warna saja. Semua sifat untuk komponen lama bersifat pilihan: tanpa `data-hidup` di `<html>`, halaman yang sudah memakai kit tampil sama dengan 1.18.1 (31 ribuan elemen di 22 halaman dibandingkan di 4 lebar layar).

- **`<html data-hidup>`**: tab, segmen, menu samping, bar bawah, dan rail memakai satu stiker yang berpindah dan meninggalkan bekas garis putus-putus. Sakelar jadi dua lubang dengan satu stiker. Centang kosong berupa lubang, lalu stikernya ditempel.
- **Titik** (`[data-titik]`): titik biru di akhir judul pergi ke kolom yang sedang diisi, merah di kolom yang salah, lalu pulang. Satu titik per layar.
- **Segel penghitung** (`.segel-hitung` + `data-segel`, `data-dari`): dua belas kelopak untuk langkah, kuota, dan sisa waktu. Kelopak ke-12 hanya terisi kalau benar-benar selesai. React: `<SegelHitung>`.
- **Tombol bekerja** (`kerjakan(btn, tugas)`): tombol menempel rata, segel menghitung, titik mengantar hasilnya. Klik ganda ditahan. Kalau gagal, titik merah tinggal di tombol dan error tetap diteruskan.
- **Lepas dan tempel lagi** (`[data-lepas]`): geser baris ke kanan atau tekan tombolnya, lalu ada 12 detik untuk menempelkannya lagi. Hitungan berhenti saat disorot, difokus, atau tab tidak terlihat. Event `fy:lepas`, `fy:tempel`, `fy:hapus`.
- Menyala di template dashboard, admin, aplikasi HP, katalog komponen, dan halaman masuk. Contoh hidup: `templates/komponen.html#hidup`.
- File baru `css/hidup.css` (ikut di `fusionify.css`), `js/hidup.js` (dipanggil otomatis `initControls()`), `js/hidup.d.ts`. Uji `tests/interaksi-hidup.mjs` jalan di Chrome, Firefox, dan Safari.

## 1.18.1 · 30 Desember 2026

Persiapan memindahkan FTVPay ke kit. Aman dinaikkan dari 1.18.0, tidak ada yang berubah tampilannya.

- **15 ikon baru** (total 151): `chevron-awal`, `chevron-akhir`, `lainnya-tegak`, `sakelar`, `jadwal`, `grafik-turun`, `persen`, `tabungan`, `speedometer`, `pengguna-aktif`, `lapisan`, `buku`, `dokumen-kode`, `lembar-kerja`, `server-putus`. Sudah lolos `npm run cek:ikon`.
- **`react/lucide.tsx`**: 33 nama lagi dipetakan (`Wallet`, `Store`, `Upload`, `Gauge`, `BookOpen`, dan lainnya), jadi semua ikon yang dipakai FTVPay punya padanan.
- **Keamanan email**: alamat seperti `//situs-lain`, `/\situs-lain`, atau yang disisipi tab kini ditolak di `email/fy-email.js`. Sebelumnya lolos karena tampak seperti path biasa, padahal browser membukanya sebagai domain lain. Produk yang menyalin file email perlu menyalin ulang.

## 1.18.0 · 23 Desember 2026

Komponen baru dan tampilan layar besar. Tidak ada kelas yang dihapus atau diganti nama. Di lebar sampai 1920px tampilannya sama persis dengan 1.17.1 (posisi dan gaya 30 ribuan elemen di 22 halaman dibandingkan di 4 lebar layar), kecuali kartu testimoni dan isi obrolan di layar sangat lebar (lihat bawah).

- **Layar 2K, 4K, dan TV**: seluruh desain ikut membesar sebanding mulai di atas 1920px, sama dengan fusionify.id. Token baru `--u` (1px, lalu `100vw / 1920`), dan semua ukuran di CSS kit ditulis `calc(N * var(--u))`. Dashboard, admin, chat, dan aplikasi HP (`.app`, `.m-app`, `.chat`) sengaja tidak ikut: ruang lebihnya untuk isi. Mau mematikannya di satu web: `<html data-ukuran="tetap">`.
- **Perlu dicek produk**: CSS tambahan milik produk yang masih px langsung tidak ikut membesar. Tulis dengan pola yang sama, atau pasang `data-ukuran="tetap"` dulu.
- **Pilihan dengan kolom cari**: `<select class="select" data-cari>`. Pencarian mengabaikan aksen, mendukung grup, keterangan (`data-ket`), dan kata kunci (`data-kata`). `<select>` aslinya tetap sumber nilai, jadi validasi, reset, dan mode tanpa JavaScript tetap jalan. React: `<PilihCari>`.
- **Palet perintah**: `<dialog class="palet" data-palet>`, dibuka dengan Ctrl/⌘ + K atau `[data-open-palet]`. Isinya tautan dan tombol biasa. Event `fy:palet`. Terpasang di template dashboard dan admin, menggantikan kolom cari di topbar yang sebelumnya hanya hiasan dan hilang di HP.
- **Rentang tanggal** (`data-range` sudah ada sebelumnya) kini punya pilihan cepat `data-preset="hari-ini,7,30,bulan-ini,bulan-lalu"`, dua bulan berdampingan `data-dua-bulan` mulai 840px, dan pratinjau hari di antaranya saat memilih tanggal selesai.
- **Perbaikan**: kartu testimoni `.quote` tidak lagi menjorok 40px dari grid (margin bawaan `<figure>`), `aria-pressed` kosong di kalender, `.select` yang salah isi kini bergaris merah, isi obrolan tidak melebar tanpa batas di monitor besar.
- Preset Tailwind: `border-edge` dan `max-w-wrap` membaca token. Token aplikasi native tidak berubah.
- Uji baru `tests/interaksi-pilih-palet-rentang.mjs`, uji tata letak ditambah 2560×1440 dan 3840×2160, dan `tests/token.mjs` menolak px langsung.

## 1.17.1 · 22 Desember 2026

Perbaikan aman. Tidak ada kelas, markup, atau token yang berubah.

- **Gelembung maskot di hero tidak lagi terpotong di HP kecil.** Di lebar 420px ke bawah (termasuk layar luar HP lipat 344px) gelembung ditahan dari tepi kiri layar.
- **Menu terbuka benar-benar mengunci gulir.** Sebelumnya tombol End, spasi, dan panah di keyboard masih menggulir halaman di belakang menu.
- **Dependensi dinaikkan**: GSAP 3.15.1, Lenis 1.3.30, Playwright 1.65.2, axe-core 4.14.1. Produk yang memasang GSAP dan Lenis sendiri tidak wajib ikut naik, rentang versinya tetap sama.
- **simple-icons ditahan di 13.21.0**: versi yang lebih baru membuang logo LinkedIn yang dipakai kit.
- Uji: gelembung di 320 sampai 412px dan kunci gulir lewat keyboard.

## 1.17.0 · 6 Desember 2026

Kit disamakan dengan fusionify.id yang live. Cara ceknya: halaman situs dirender dua kali (CSS situs dan CSS kit), lalu gaya terhitung setiap elemen dibandingkan di 12 lebar layar, tanpa JS dan dengan JS. Tidak ada kelas yang dihapus atau diganti nama.

- **Warna merah disamakan**: `--danger` dan `--danger-bg` kini sama dengan fusionify.id (ikut ke email dan spreadsheet). Token baru `--wa` (hijau WhatsApp, terang dan gelap).
- **Nav sama dengan situs**: di atas halaman turun 8px dengan logo rata konten dan tombol rata kanan, lalu kembali saat jadi kapsul. Tombol menu sekarang sampai 1023px (sebelumnya 960px) dan tautan merapat di 1024-1239px. Lingkaran menu HP berpusat tepat di tombol menu (`placeDrawer()`).
- **Hero**: tata letak maskot jadi bawaan dan `.stage` kini anak langsung `.hero-grid`, persis markup situs (markup 1.15 dengan `.hero-media` tetap jalan). Hero penuh mulai 840px, ringkas di 600-839px.
- **Bagian halaman baru, nilainya disalin dari situs**: judul dan keterangan di `.stat`, visi dan misi (`.purpose`, `.missions`), perjalanan `.journey` dengan garis terisi dan kepala maskot yang ikut scroll, tim 4 + 3 (`.team`, inisial `.initials`), FAQ dengan maskot (`.faq-grid`), kontak langsung (`.contact-direct`, tombol salin, jam `[data-clock-time]`), footer dengan wordmark besar dan baris sosmed (`.big`, `.fsocial`), halaman karya (`.case-cover`, `.case-grid`, `.case-facts`, `.metrics`, `.next-case`), daftar kabar (`.posts`, `.post-card`), dan catatan kosong tulisan tangan (`.empty.catatan`).
- **Template baru**: `templates/halaman-perusahaan.html` dan `templates/halaman-karya.html`, lengkap dengan paket SEO, GEO, AIO, AEO. Semua isinya contoh dan berlabel.
- **`initFusionify()`**: Lenis hanya untuk `pointer: fine`, tombol salin punya cadangan kalau clipboard diblokir, jam setempat, garis perjalanan, magnet yang kembali elastis dan memantul saat disentuh.
- `-webkit-backdrop-filter` ditulis sebelum `backdrop-filter` di nav, topbar, dan label cover, supaya minifier tidak membuang baris tanpa awalan.
- **Yang masih berbeda dari situs, dan sengaja**: titik pindah tata letak di 600-699px dan 840-1023px (kit memakai kelas ukuran layar, situs belum), serta momen khas company yang memang tidak dibagikan (segel menutup hero, orbit ekosistem, obrolan bot, footer malam Bogor, loader).
- Uji: dua template baru masuk uji tata letak dan kontras, tanpa JS, layar sentuh, Safari dan Firefox, dan SEO. Uji HP lipat membaca `.stage` langsung.

## 1.16.1 · 2 Desember 2026

Aset baru, tidak ada kelas, markup, atau token yang berubah.

- **Logo putih polos** di `brand/kit/` (SVG + PNG), disalin dari Media Kit fusionify.id: `fusionify-mark-white`, `fusionify-wordmark-all-white`, `fusionify-logo-horizontal-all-white`, `fusionify-logo-vertical-all-white`. Bagian biru segel jadi putih, huruf "fi", titiknya, dan bukaan lensa di huruf O tembus ke latar. Pakai untuk cetak satu warna, watermark, dan latar gelap atau biru. DESIGN.md, README, dan skill `fusionify-brand-style` ikut mencatatnya.

## 1.16.0 · 13 November 2026

Perbaikan dari audit 13 November 2026 (`PETA-KODE.md` bagian 8.5). Tidak ada kelas atau markup yang dihapus atau diganti nama; produk yang naik dari 1.15 tidak perlu mengubah apa pun.

- **Aman untuk SSR**: `js/theme.js`, `js/controls.js`, dan `js/app.js` tidak lagi menyentuh `document`/`matchMedia` saat diimpor, jadi bisa diimpor di Next.js (server component, SSR) dan frontmatter Astro tanpa error `document is not defined`. Uji baru `tests/ssr.mjs` mengimpor semua modul di Node.
- **`initFusionify()` dan `initApp()` tahan dipanggil berkali-kali** (Astro View Transitions, navigasi SPA, HMR): pemanggilan kedua mengembalikan objek yang sama dan hanya memasang interaksi ke elemen baru, bukan menumpuk listener scroll, kursor, suara, dan toast. `initTheme()` juga.
- **Bilah browser HP ikut tema**: saat tombol tema ditekan, semua `<meta name="theme-color">` disamakan dengan tema yang dipilih (sebelumnya tetap mengikuti tema sistem).
- **Paket SEO, GEO, AIO, AEO di template**: `landing-produk`, `acara`, `status`, `dokumentasi`, `legal/privasi`, `legal/syarat` kini membawa `meta robots` (max-snippet, max-image-preview), `canonical`, `hreflang` id/en/x-default, Open Graph 1200x630, `twitter:card`, dan JSON-LD `@graph` (WebSite, WebPage/Event/TechArticle, Organization FUSIONIFY dengan kontak publik, BreadcrumbList, FAQPage yang sama persis dengan FAQ yang tampil). Halaman masuk, dashboard, admin, chat, error, dan katalog diberi `noindex`. Baru: `snippets/seo-head.html`, folder `seo/` (`robots.txt` yang mengizinkan bot AI tanpa Content-Signal, `sitemap.xml` dengan hreflang dan lastmod, `llms.txt`, panduan langkah di luar kode), dan uji `tests/seo.mjs`.
- **Token fondasi baru** (ikut ke `tokens.json` dan semua platform native):
  - Lapisan `--z-sticky`, `--z-laci`, `--z-menu`, `--z-nav`, `--z-fab`, `--z-popover`, `--z-dialog`, `--z-skip`, `--z-kursor`, `--z-toast`, `--z-snackbar`, `--z-offline`, `--z-tirai`. Semua z-index global di CSS kit kini memakai token (nilainya sama, tampilan tidak berubah).
  - Durasi `--dur-1` sampai `--dur-6` (0,2 sampai 0,7 detik). 106 durasi transisi di CSS kit kini memakai token.
  - Skala huruf `--fs-label`, `--fs-kecil`, `--fs-teks`, `--fs-lead`, `--fs-judul-s`, `--fs-judul-m`, `--fs-judul-l` untuk komponen dan produk baru (komponen lama dipindah bertahap). Native: `FyTextSize` (Flutter, Compose), `Fy.TextSize` (SwiftUI), `fy.fontSize` (React Native), `fy_text_*` (Android XML). `tokens.json` juga mendapat `spacing` dan `fontSize`.
- **Format standar W3C Design Tokens 2025.10**: `tokens/fusionify.tokens.json` (warna srgb terang/gelap, dimensi, durasi, kurva, huruf) untuk Figma Variables lewat plugin, Tokens Studio, dan Style Dictionary.
- **Huruf cadangan berukuran setara**: `Afacad Flux Fallback`, `Sansation Fallback`, `Exo 2 Fallback` (Arial dengan `size-adjust` dan `ascent/descent-override` yang dihitung dari metrik huruf asli) masuk ke `--f-head`, `--f-body`, `--f-num`, jadi judul dan paragraf tidak meloncat saat huruf asli selesai dimuat.
- **Mode kontras tinggi**: dukungan `forced-colors` (chip status, isi progres, switch, titik i, fokus tetap terlihat di mode kontras tinggi Windows) dan `prefers-contrast: more` (teks sekunder dan garis dipertegas).
- `.form-stack` (form satu kolom di sheet dan modal) pindah ke kit (`product.css`). Sebelumnya hanya ada di `app-mobile.html`, jadi form daftar di `acara.html` kehilangan jarak antarkolom.
- Contoh akhiran input `@domain` ditulis di dalam backtick (GitHub membacanya sebagai mention akun dan memasang akun asing di daftar Contributors rilis), dan `npm run release` menolak catatan rilis berisi `@kata` di luar backtick. Dari PR #2.
- **Rilis otomatis**: workflow Rilis kini berjalan setiap push ke `main`. Kalau versi di `package.json` belum punya rilis, workflow menguji, membuat tag `vX.Y.Z`, zip, dan GitHub Release sendiri. Versi lama yang tag-nya terlewat dirilis dari tab Actions > Rilis > Run workflow (versi + commit, opsi lewati uji).
- **CI**: job baru "safari dan firefox" (`tests/peramban-lain.mjs`, mesin WebKit dan Firefox: tanpa error JS, tanpa scroll horizontal, tombol tema, menu HP), wajib lulus; hasil pertamanya 112 cek hijau. Job generator ikut menjalankan `seo` dan `ssr`.
- **CI dikunci ke `ubuntu-24.04`**: `ubuntu-latest` di GitHub Actions sudah pindah ke Ubuntu 26.04 yang belum didukung Playwright 1.56, sehingga semua uji gagal di langkah pasang browser. Naikkan bersamaan dengan Playwright nanti.
- **Uji lebih tahan**: `tests/layar-sentuh.mjs` mengalihkan GSAP dan Lenis dari CDN ke `node_modules` (helper baru `cdnLokal()` di `tests/_env.mjs`), jadi tidak gagal saat CDN lambat atau terblokir. Uji lisensi mencakup domain partner `trustarystore.id` dan `trustary.store` yang sudah ada di `js/lisensi.js` sejak 6 November.
- Dokumen: komentar basi soal posisi kursor di `components.css`, README tidak lagi menyebut repo privat (visibilitas repo diputuskan pemilik), daftar domain di AGENTS/README/SKILL merujuk ke `js/lisensi.js` sebagai satu-satunya sumber.

## 1.15.0 · 9 November 2026

Kit sekarang bisa tampil beda per kategori produk, rapi di semua ukuran layar termasuk HP lipat, dan dashboard tidak lagi kebesaran. Tidak ada kelas atau markup yang dihapus atau diganti nama. Yang terasa tanpa mengubah apa pun: titik pindah tata letak bergeser ke kelas ukuran layar (lihat di bawah) dan sidebar aplikasi jadi rel ikon di 600-839px.

- **Gaya per kategori** (`css/gaya.css`, ikut dimuat `fusionify.css`): `<html data-gaya="toko|tenang|jasa|teknis">`, tanpa atribut tetap `stiker`. Hanya mengubah token: tebal garis, kedalaman bayangan pejal, sudut, besar judul, jarak antarseksi. Gaya `tenang` dan `teknis` otomatis tanpa kursor segel dan efek magnet (opsi baru `cursor`/`magnet` di `initFusionify`).
- **Komponen hero** (`.hero`, product.css) dengan lima pola. `pola-maskot` sama persis dengan hero fusionify.id (judul dua baris tinta dan biru dengan titik bulat, `.hero-cta`, angka `.hero-meta`, `.scroll-hint`, dan maskot papan interaktif `.stage` yang malu, kedip, ngambek, dan ngantuk; perilakunya diporting dari fusionify.id ke `initFusionify()`), lalu `pola-pratinjau` (bingkai produk + lapisan bertumpuk), `pola-demo` (layar HP dengan alur percakapan yang berjalan sendiri), `pola-tengah` (judul di tengah + deret karya), `pola-cari` (kolom cari besar + topik), plus suara `grr`/`snore`. Menutup temuan 16. `demo/index.html`, `templates/landing-produk.html`, dan `templates/gaya.html` kini memakai hero ini.
- **Template baru `templates/gaya.html`**: katalog lima gaya dan pola hero (`?gaya=...`).
- **Kelas ukuran layar ala Material 3**: ringkas < 600, sedang 600-839, lebar 840-1199, besar 1200-1599, sangat besar >= 1600. Token `--kelas-*`, `kelasLayar` di token native (Flutter `FyKelas`, Swift `Fy.Kelas`, Compose `FyKelas`, RN, dimen Android `fy_kelas_*`), `screens` Tailwind v3 dan `--breakpoint-*` v4. Semua breakpoint CSS dan JS dipetakan ke kelas ini (sebelumnya 12 angka berbeda); tersisa `420px`/`350px` untuk layar sangat sempit dan nav web 961px.
- **`js/kelas.js`**: `html[data-kelas]`, `html[data-lipat]` (kiri-kanan/atas-bawah saat layar HP lipat terbagi engsel), event `fy:kelas`. Dipanggil otomatis.
- **HP lipat**: dengan `@media (horizontal-viewport-segments: 2)` hero menaruh teks dan media di kedua sisi engsel, chat menaruh daftar di kiri dan isi di kanan.
- **Sidebar aplikasi**: laci di ringkas, rel ikon berlabel di sedang (baru), penuh mulai lebar (sebelumnya laci sampai 960px). Rail `.m-app` mulai 600px (sebelumnya 700px), chat berdampingan mulai 840px (sebelumnya 900px).
- **Mode padat** `data-kepadatan="padat"` untuk dashboard dan admin: teks 15px, sidebar 232px, panel dan tabel datar 1px, KPI berbayangan tipis, tabel rapat. Dipasang di template dashboard dan admin.
- Token `--angkat` (pengali bayangan pejal) dan `--edge-width` kini dipakai di semua garis dan bayangan stiker komponen; `--h-hero`, `--h-sec`, `--sec-y` bisa diatur gaya.
- Uji: `tests/kelas-lipat-gaya.mjs` (kelas, sidebar, padat, gaya, emulasi engsel HP lipat). Ukuran uji tata letak bertambah 344×882, 600×960, 673×841, 841×673; layar sentuh 344×882 dan 673×841.
- CI: uji per PR dibagi ke 5 job paralel (tata letak terang, tata letak gelap, tanpa JS, sentuh dan interaksi, generator); `npm test -- a,b` menerima beberapa saringan dan `FY_SKEMA` membatasi tema di uji tata letak. Batas waktu rilis dinaikkan ke 90 menit.
- README: contoh kunci versi diperbarui (tag `v1.14.0` tidak pernah di-push).

## 1.14.2 · 9 November 2026

Perbaikan kursor segel. Tidak ada kelas atau markup yang berubah.

- Cincin kursor tidak lagi tertinggal jauh dari titik. Posisinya dulu ditulis lewat `transform`, padahal ukurannya diatur properti `scale`; translate di dalam `transform` ikut diperkecil 0,63 sehingga cincin melayang di arah pojok kiri atas (paling kentara di Safari macOS). `js/motion.js` sekarang memakai properti `translate`.
- `.cursor .ring` mendapat `will-change: translate`.
- Uji baru di `tests/interaksi-kursor-menu-tema.mjs`: pusat cincin harus sama dengan titik kursor.

## 1.14.1 · 2 November 2026

Aturan maskot dirapikan setelah dibandingkan langsung dengan gambar asli di folder Drive MASCOT. Tidak ada kelas, file, atau gambar yang berubah.

- **Pipi tidak merah**: aturan "pipi merah" diganti. Gambar asli hanya punya semburat pink sangat tipis; rona merah hanya untuk emosi malu atau marah (pose `shy`, `angry`).
- **Alis wajib ikut emosi**: naik saat kaget atau penasaran, ujung dalam naik saat memelas, menukik saat fokus atau marah.
- **Proporsi chibi**: pose baru wajib mengikuti proporsi pose badan penuh lama (kepala besar, kaki pendek, celana longgar, lutut ditekuk).
- Diperbarui di DESIGN.md, AGENTS.md, `mascot/POSE-BARU.md`, `skills/fusionify-brand-style/SKILL.md`, dan FUSIONIFY-UI-KONTEKS.md.

## 1.14.0 · 31 Oktober 2026

Perapian besar dari audit `PETA-KODE.md` (bagian 8). Tidak ada kelas publik yang dihapus atau diganti nama.

- **Kursor dan foto tim kembali benar**: progres lingkaran `.ring` tidak lagi mewarnai cincin kursor (`.cursor .ring`) dan bingkai foto tim (`.person .ph .ring`) jadi cakram biru. Aturannya dibatasi dengan `:where()` (spesifisitas tetap rendah) plus reset di kedua komponen.
- **Gerak hanya transform/opacity** (pola yang sama dengan fusionify.id):
  - Menu HP: lingkaran biru sekarang `.drawer::before` 300vmax yang di-`scale`, berpusat tepat di tombol menu (`--menu-cx`, `--menu-cy`), bukan transisi `clip-path`. Isi menu memudar naik; `visibility` ditunda sampai lingkaran selesai menutup.
  - Cincin kursor: ukuran tetap 70px, kecil/besar lewat properti `scale` (tidak lagi transisi `width/height/margin`). Status ditekan (`.down`) kini benar-benar terlihat.
  - Nav: kapsul kaca pindah ke `.nav::before` yang muncul dengan opacity; turun 6px lewat transform. Tidak ada lagi transisi `padding`, `top`, `box-shadow`, `background`.
  - Hover `.btn`, `a.card`, `a.svc`, `.product-card`, `.fab`, `.input`/`.select`/`.textarea`, `.input-group`, `.appbar`, kolom cari aplikasi: bayangan dan latar berubah seketika, hanya transform yang beranimasi.
- **Token baru** (terang dan gelap, ikut token native): `--on-dark`, `--on-dark-2`, `--danger-fill`, `--warn-fill`, `--online`, `--night-ink`, `--night-ink-2`, `--night-ink-3`, `--night-link`, `--night-line`, `--night-line-2`, `--code-fg`, `--code-muted`, `--code-line`, `--code-edge`, `--code-btn`, `--code-btn-hover`, `--code-str`, `--code-key`, `--code-num`. Semua hex di CSS komponen (tombol bahaya, badge, meter password, footer produk, blok kode, lightbox, dll.) kini lewat token. `.msg.me .msg-card` ikut tema.
- `--seal-mask` pindah ke `tokens.css`, jadi `components.css`/`controls.css` bisa dimuat tanpa `product.css`.
- Kelas baru `.fcols .fname` untuk nama produk di footer (menggantikan `style="…color:#fff…"` di semua template).
- Panah `.select` terbaca di mode gelap.
- `initFusionify()` di domain yang belum terdaftar mengembalikan objek berbentuk sama berisi fungsi kosong (seperti `initApp()`), jadi `fy.toast(…)` tidak melempar error.
- `initApp()` kini menjeda animasi tanpa henti di luar layar (`.spinner`, `.skel`, `.progress.indeterminate`, `.typing`, `[data-pause]`), termasuk elemen yang ditambah belakangan. `.idle` juga menjeda elemennya sendiri.
- Validasi `initApp()` mengenal `pattern` dan `min`/`max` (`data-msg-pattern`, `data-msg-range`), sama dengan stepper. Keputusan "kolom kosong baru ditandai saat kirim" dicatat di AGENTS.md.
- Teks buatan JS bisa dilokalkan: snackbar, lightbox, bagikan, hitung mundur, dan picker mengikuti `<html lang>` (id/en) dan bisa ditimpa `data-label-*`.
- `[data-ics]` dengan `data-start` kosong/tidak valid tidak lagi melempar `RangeError` (dilewati + `console.warn`).
- Label dari atribut (picker, titik carousel, tautan notifikasi) di-escape sebelum masuk `innerHTML`.
- Template: teks Inggris di halaman Indonesia diganti ("Login" jadi "Masuk", judul katalog "Unggah file", "Memuat & progres", "Kolom cari dengan saran"); gradien grafik dashboard memakai token.
- `package.json` `exports` dilengkapi (`./react/lucide`, `./react/ikon-data`, `./react/tailwind-v4.css`, `./react/*`, `./js/ikon-inline`, `./js/seal.d.ts`, tipe untuk `./js/seal`, `./email/*`). Skrip baru `npm run cek:token`.
- Preset Tailwind v3/v4 memetakan `--bintang`, `--placeholder`, `--seal-tint`, `--hero-glow`, `--inverse-accent`, dan semua token baru.
- **Uji**: baru `tests/token.mjs` (dua blok gelap identik, tanpa hex di CSS komponen, setiap `var()` terdefinisi, warna email sama dengan token) dan `tests/interaksi-kursor-menu-tema.mjs` (kursor dengan mouse, bingkai foto tim, progres lingkaran, menu HP 375/390/820, nav, tema gelap lewat tombol + kontras axe di 8 halaman). `tanpa-js-dan-kurangi-gerak` mencakup 500, offline, maintenance, daftar, lupa password, atur ulang password; `layar-sentuh` mencakup bayar QRIS, masuk, lupa/atur ulang password, 404, 500, maintenance, status, dokumentasi, privasi. Uji lisensi mengecek bentuk stub. `build-tokens.mjs` menolak dua blok gelap yang berbeda.
- Dokumen: AGENTS (letak `.progress`/`.btn.danger` di controls.css, `js/seal.d.ts`, `scripts/mascot-import.py`, daftar event lengkap termasuk `fy:thread`, `fy:ics`, `fy:snackbar-action`, `fy:theme`, pola gerak bersama), DESIGN (token baru, gerak, duplikasi bagian aplikasi HP digabung), README (contoh versi, daftar `scripts/`, uji), THIRD_PARTY_NOTICES (Playwright, axe-core, Pillow), judul seksi kosong di `app.css` dihapus.

## 1.13.0 · 29 Oktober 2026

Komponen yang sebelumnya belum ada di kit, terutama untuk web toko (Premiumify), komunitas (StudyDate), dan layanan email (TMail):

- **Navigasi web**: `.breadcrumb` (di HP hanya dua tingkat terakhir), `.pagination` bernomor, `.accordion` serbaguna.
- **Form**: `.input-group` + `.addon` (awalan Rp/ikon, akhiran `@domain` atau tombol), `.qty` jumlah dengan batas min/max (`[data-qty]`), `.kbd`.
- **Toko**: `.product-card` + `.product-grid` (dua kolom di HP, label diskon, stok habis), `.harga` dengan harga coret, `.rating` (bisa pecahan) dan `.rating-input`, `.countdown` hitung mundur ke tanggal (`[data-tenggat]`), `.gallery` + lightbox (panah keyboard, geser di HP, Esc).
- **Linimasa** `.timeline` untuk riwayat pesanan dan status (selesai, sekarang, gagal).
- **Pengumuman** `.announce` yang bisa ditutup (diingat per id) dan **persetujuan cookie** `.consent` (pilihan disimpan, event `fy:consent`, `pilihanCookie()`).
- Token baru `--bintang` (terang dan gelap), ikut ke token native.
- React: `Remah`, `Rating`, `Harga`, `KartuProduk`, `Linimasa`, `HitungMundur`, `Kbd`, `rupiah()`. Baru `react/lucide.tsx`: nama komponen ala lucide-react yang menggambar Ikon FUSIONIFY, untuk memindahkan produk lama cukup dengan mengganti impor.
- Contoh hidup di `templates/komponen.html`, uji baru `tests/interaksi-toko-dan-navigasi.mjs` (33 pemeriksaan), uji React mencakup komponen baru.

## 1.12.0 · 28 Oktober 2026

- **33 ikon baru** untuk kebutuhan web produk dan panel admin (total 136):
  - status: `memuat`, `awas`, `larang`, `bulat`
  - navigasi: `chevron-atas`, `layar-penuh`, `pegangan`
  - aksi: `tukar`, `perbaiki`, `cetak`, `kilau`
  - editor teks: `tebal`, `miring`, `coret`, `daftar`, `daftar-angka`
  - media: `berhenti`
  - dasbor: `tambah-pengguna`, `kerja`, `target`
  - komunikasi: `pengumuman`, `kutipan`, `kotak-masuk`, `ponsel`
  - data: `layar`, `terminal`, `prosesor`, `memori`, `penyimpanan`, `sinyal`, `sinyal-putus`, `petir`, `uji`
- Semua digambar sendiri dan lolos `npm run cek:ikon` (tanpa path identik, kemiripan tertinggi tetap di bawah 85%).

## 1.11.1 · 28 Oktober 2026

- Ikon terakhir yang masih digambar manual di `controls.js` ikut diganti Ikon FUSIONIFY: tombol perkecil, perbesar, dan putar di pemotong foto profil, serta panah urut di judul kolom tabel.
- Ikon baru: `perbesar`, `perkecil`, `rotasi`. Total 103 ikon, semua lolos `npm run cek:ikon`.
- `js/ikon-inline.js` menambah `isi(nama)` dan `svgIkon(isi, kelas)` untuk ikon gabungan (mis. dua ikon yang bergantian tampil seperti panah urut).

## 1.11.0 · 27 Oktober 2026

- **Template kit kini memakai Ikon FUSIONIFY.** 262 ikon SVG yang dulu ditulis manual di 22 template dan demo diganti `<svg class="ikon"><use href="#ikon-…"/></svg>`, jadi kit tidak lagi melanggar aturannya sendiri. Yang sengaja tetap inline: ikon menu dan speaker di nav (bagiannya dianimasikan) dan logo Google.
- Ikon baru: `jelajah`, `arsip`, `dibaca` (centang dua untuk pesan terbaca), `lampiran`, `tautan`. Total 100 ikon. Semua lolos `npm run cek:ikon`.
- `npm run build:ikon` sekarang juga mengisi **sprite per halaman** di setiap template dan demo (hanya simbol yang dipakai, di antara penanda `IKON-SPRITE`) dan menolak nama ikon yang tidak ada.
- `js/ikon-inline.js` (dibuat otomatis): ikon lengkap untuk elemen yang dibuat JavaScript. `controls.js` memakainya untuk tombol carousel, tombol hapus chip, dan tanda pesan terbaca/terkirim.

## 1.10.2 · 27 Oktober 2026

- Kode perusahaan di nomor dokumen diganti dari `FDS` menjadi `FI` (FUSIONIFY): `{urut}/{kode}/FI/{bulan romawi}/{tahun}`, contoh `007/SRT/FI/X/2026`. FI dipakai karena lebih umum daripada singkatan nama PT, jadi tetap berlaku kalau nama badan hukum berubah. Berlaku di template cetak, template Office, `dokumen/README.md`, AGENTS, dan skill.

## 1.10.1 · 27 Oktober 2026

- **Ikon makin khas FUSIONIFY**: ikon status (info, berhasil, galat, bantuan, jam) kini memakai lingkaran segel bergelombang; semua panah memakai mata panah melengkung; email, database, dokumen, dan matahari digambar ulang.
- `npm run cek:ikon` (`scripts/cek-orisinal-ikon.mjs`): membandingkan semua ikon dengan 7.036 ikon Lucide, Tabler, Heroicons, dan Feather. Hasil: tidak ada path identik, kemiripan tertinggi 84%. Set pembanding diunduh ke `.cache/` dan tidak ikut repo.

## 1.10.0 · 27 Oktober 2026

- **Ikon FUSIONIFY** (`ikon/`, panduan `ikon/README.md`): 95 ikon digambar sendiri dengan ciri khas **titik i** biru muda, garis 2px bulat di kisi 24. Kategori navigasi, aksi, status, komunikasi, dasbor (dompet, kartu, QR, struk, keranjang, toko, paket, truk, gudang, tim, tiket, laporan, grafik), data dan teknis (server, database, bot, VPN, kunci API), tema dan media, serta ikon khas (segel, titik i, fusi, progres, maskot).
- **Logo media sosial** satu warna dari simple-icons (CC0): Instagram, TikTok, WhatsApp, Telegram, X, YouTube, LinkedIn, Facebook, Threads, GitHub, Discord, Shopee, Google Play. Hanya untuk menautkan akun resmi.
- CSS baru di `components.css`: `.ikon` (+ `.polos`, `.ikon-16/20/24/32`, `--ikon-titik`), `.ikon-stiker` (`.biru`, `.tint`, `.kecil`), `.ikon-segel` (`.biru`), `.sosmed`.
- `npm run build:ikon` membuat SVG satuan, sprite `ikon/ikon.svg`, `ikon/ikon.json`, PNG email, `react/ikon-data.ts`, dan vector drawable Android (`fy_ikon_*`, `fy_sosmed_*`).
- React: `Ikon`, `IkonSosmed`, `IkonStiker`, `IkonSegel`, `TautanSosmed`, tipe `NamaIkon` dan `NamaSosmed`.
- Katalog `templates/ikon.html`: cari, ganti tampilan (garis, stiker, segel, biru), klik untuk menyalin kode.
- Uji baru `tests/ikon.mjs` (sinkron dengan sumber, ikon di dalam kisi aman, katalog), `tests/react.mjs` mencakup ikon.

## 1.9.0 · 27 Oktober 2026

- **Halaman produk siap pakai** (kelas baru di `css/product.css`):
  - `templates/bayar-qris.html`: halaman bayar QRIS dengan jumlah + salin, kode QR, batas waktu WIB dan hitung mundur, cek status otomatis tiap 5 detik, serta keadaan berhasil, kedaluwarsa, dan gagal bermaskot (`data-pay-state`). Pratinjau keadaan dengan `?status=`.
  - `templates/status.html`: status layanan dengan banner kondisi, uptime 90 hari per layanan (30 hari di HP), dan riwayat gangguan. Data contoh berlabel.
  - `templates/dokumentasi.html`: dokumentasi developer dengan menu samping (lipatan di HP), contoh kode bertab dan tombol salin, lencana metode, tabel parameter/error, daftar isi yang mengikuti bacaan.
  - `templates/legal/privasi.html` dan `syarat.html`: kerangka Kebijakan Privasi (mengacu UU 27/2022 PDP) dan Syarat & Ketentuan. Bukan nasihat hukum.
- `data-copy` kosong di dalam `.code-block` menyalin isi kodenya; `initApp()` sekarang juga mendukung `data-copy`. Daftar isi `[data-toc]` baru di `controls.js`.
- `.sample-note` dipindah dari `app.css` ke `product.css` supaya bisa dipakai halaman web.
- **Grafis media sosial dan OG image** (`grafis/`, panduan `grafis/README.md`): post 1080×1080, potret 1080×1350, story/sampul Reels-TikTok 1080×1920, OG 1200×630, banner X dan LinkedIn. Teks diganti lewat JSON atau parameter URL. `npm run build:grafis` membuat PNG dan menolak teks yang keluar kanvas atau tertutup maskot.
- **Dokumen cetak baru**: sertifikat A4 mendatar (kode `SER`, tanpa maskot secara bawaan karena dokumen resmi), e-tiket acara 210×99 mm dengan QR, dan kartu nama 90×55 mm depan-belakang.
- **Tanda tangan email**: `tandaTangan()` di `email/fy-email.js`, pratinjau `email/contoh/tanda-tangan.html`, aset `email/aset/fusionify-mark-112.png`.
- Uji baru `tests/grafis.mjs` dan `tests/interaksi-halaman-produk.mjs`; halaman baru masuk uji tata letak, kontras, tanpa JS, dan kurangi gerak.

## 1.8.0 · 27 Oktober 2026

- **Template email** (`email/`, panduan `email/README.md`): `renderEmail()` tanpa dependensi untuk Node, Deno, Bun, dan browser, tabel inline yang aman di Gmail/Outlook, teks polos otomatis, semua isian di-escape, tautan non-http jadi `#`. Sembilan template siap pakai: kode verifikasi, atur ulang password, selamat datang, pengajuan disetujui/ditolak, pembayaran berhasil/gagal, status penarikan (rekening otomatis disamarkan), pemberitahuan. PNG maskot ringan di `email/aset/`, pratinjau di `email/contoh/` (`npm run build:email`).
- **React + Tailwind** (`react/`, panduan `react/README.md`): komponen TSX tipis di atas kelas kit (`Tombol`, `Chip`, `Kartu`, `Judul`, `Kicker`, `Lead`, `Seksi`, `Wrap`, `Segel`, `Maskot`, `KepalaMaskot`, `Gelembung`, `PanggungMaskot`, `Keadaan`, `BadgeProduk`, `FyAset`), preset Tailwind v3 dan token Tailwind v4, semuanya memakai variabel kit sehingga mode gelap ikut. `js/seal.d.ts` untuk TypeScript.
- **Template perjanjian** (kode `PRJ`): `dokumen/cetak/perjanjian.html` (3 halaman, paraf, kotak materai dua pihak, lampiran) dan `dokumen/office/FUSIONIFY-Perjanjian.docx` (pasal tidak terpotong di pergantian halaman). Kerangka umum, bukan nasihat hukum.
- Uji baru `tests/email.mjs` dan `tests/react.mjs`; `tests/dokumen.mjs` mencakup perjanjian.
- AGENTS, DESIGN, README, dan skill punya bagian Email dan React.

## 1.7.0 · 26 Oktober 2026

- **Template dokumen resmi** di folder baru `dokumen/` (panduan `dokumen/README.md`), semuanya memakai token, huruf, logo, segel, dan maskot kit:
  - **HTML → PDF** (`dokumen/cetak/`): surat resmi, invoice, penawaran harga, kuitansi A5, dokumen umum (proposal/laporan) dengan sampul, dan slide 16:9 lima layout. Gaya bersama `cetak.css` mengimpor `css/tokens.css`.
  - `dokumen/cetak/dokumen.js`: jumlah, subtotal, diskon, pajak, total, terbilang Rupiah, format `Rp1.500.000`, tanggal Indonesia, dan gambar segel. Skrip biasa, jalan juga saat file dibuka langsung dari disk.
  - **Word**: `FUSIONIFY-Surat.docx` (kop surat di header, nomor/lampiran/perihal, tanda tangan, tembusan) dan `FUSIONIFY-Dokumen.docx` (sampul, judul, daftar, tabel status, kotak catatan). Huruf FUSIONIFY ditanam di file.
  - **PowerPoint**: `FUSIONIFY-Slide.pptx` terstruktur dengan warna tema FUSIONIFY dan layout `FY Judul`, `FY Bagian`, `FY Isi`, `FY Judul saja`, `FY Angka`, `FY Penutup`, termasuk kartu stiker dan grafik berwarna kit.
  - **Excel**: `FUSIONIFY-Spreadsheet.xlsx` dengan sheet Panduan, Invoice berformula, Anggaran (rencana vs realisasi, merah bila lewat 100%), dan Daftar (status resmi kit dengan warnanya, filter, validasi).
- Isian yang wajib diganti selalu berlatar kuning muda (`--beta-bg`) di semua format.
- Penomoran dokumen `{urut}/{SRT|INV|PNW|KWT|PRJ}/FDS/{bulan romawi}/{tahun}`.
- `scripts/build-dokumen.mjs` (`npm run build:dokumen`): cetak template ke PDF; `--final` menolak teks yang belum diganti dan isi yang keluar halaman. `npm run build:office` membuat ulang template Office.
- Pratinjau PDF di `dokumen/contoh/`. Uji baru `tests/dokumen.mjs`.
- Uji `interaksi-otp-upload.mjs` menunggu snackbar sampai 3 detik (rilis 1.6.4 gagal di GitHub Actions karena cek terlalu cepat).
- AGENTS, DESIGN, README, dan skill punya bagian Dokumen.

## 1.6.4 · 25 Oktober 2026

- **Scroll HP lebih ringan** (disamakan dengan fusionify.id): Lenis hanya dibuat untuk mouse/trackpad. Di layar sentuh, termasuk HP dalam mode "Situs desktop", `initFusionify()` memakai scroll bawaan browser, jadi ScrollTrigger tidak lagi di-update dua kali per scroll.
- `ScrollTrigger.config({ ignoreMobileResize: true })`: address bar HP yang muncul/hilang tidak lagi memicu refresh semua trigger.
- `lockScroll(on)` baru (ikut dikembalikan `initFusionify()`): mengunci scroll lewat Lenis kalau ada, kalau tidak lewat kelas `html.scroll-lock`. Menu HP sekarang benar-benar mengunci halaman di layar sentuh.
- `scrollTo()` tanpa Lenis memakai scroll halus bawaan (mati saat kurangi gerakan) dengan jarak 20px dari atas, sama seperti versi Lenis.
- AGENTS, DESIGN, dan skill diperbarui dengan aturan ini.

## 1.6.3 · 22 Oktober 2026

- Skill `skills/fusionify-brand-style/SKILL.md` disamakan dengan versi terbaru: folder Drive MASCOT, aturan Motion (Framer Motion), catatan neo-brutalism, dan daftar komponen Figma lengkap.

## 1.6.2 · 22 Oktober 2026

- **Library Figma dilengkapi**: komponen `Langkah stepper` + `Stepper`, `Sel judul tabel` (Urut = Tidak/Naik/Turun) + `Baris tabel` + `Tabel`, `Gelembung pesan` (Saya/Lawan) + `Sedang mengetik` + `Kolom tulis` + `Contoh obrolan`, `Foto profil` (Inisial/Foto) + `Pemotong foto`. Semua terikat variabel warna, sehingga tampil benar di mode Terang dan Gelap. Pratinjau keduanya ada di frame "Pratinjau komponen tambahan".
- README: daftar komponen Figma diperbarui.

## 1.6.1 · 22 Oktober 2026

- Domain partner `premiumify.my.id` dan `studydate.id` (beserta subdomainnya) ditambahkan ke `DOMAIN_RESMI`, sehingga kit berjalan penuh di sana. Lisensi dan uji ikut diperbarui.
- **Skill AI agent** di `skills/fusionify-brand-style/SKILL.md`: pasang di Claude Code, Codex, Cursor, Copilot, Gemini CLI, dan agent lain dengan `npx skills add FUSIONIFY-ID/Fusionify_UI`.
- **Enam pose maskot baru terpasang**: `welcome`, `loading`, `empty`, `paid`, `pay-failed`, `offline` (masing-masing `.webp` 720px dan `-420.webp`). Sudah dipakai di `offline.html`, contoh keadaan di `komponen.html` (kosong, memuat, pembayaran berhasil/gagal, offline), dan keadaan selesai daftar.
- README: tabel isi diperbarui (lisensi, template baru, tests, scripts, skills).

## 1.6.0 · 22 Oktober 2026

- **Kunci domain** (`js/lisensi.js`): kit hanya berjalan di `fusionify.id`, `fusionify.biz.id`, dan subdomainnya (plus localhost untuk pengembangan). Di domain lain interaksi dan animasi tidak dijalankan, konten tetap terbaca, dan konsol menampilkan peringatan. Lisensi diperbarui.
- **Halaman 500, offline, dan perawatan** dengan maskot (`templates/500.html`, `offline.html`, `maintenance.html`). Halaman offline memuat ulang sendiri begitu tersambung.
- **Keadaan kosong, error, dan offline** di dalam panel (`.state`, `.state.error`, `.state.offline`, `.state.sm`) dan **bilah offline otomatis** (`[data-offline-bar]`) yang muncul saat koneksi putus. Sudah dipasang di dashboard, admin, aplikasi HP, dan chat.
- **Foto profil dengan pemotong bulat** (`[data-avatar-crop]`): geser, perbesar (slider, roda mouse, cubit, tombol +/-), putar 90°, hasil persegi 512px WebP langsung menggantikan file di form. Batal mengembalikan foto sebelumnya.
- **Library Figma** (https://www.figma.com/design/av0M9IuzYKJTiUWJsYTS3i): variabel warna dengan mode Terang dan Gelap (nama dan kode sama dengan `css/tokens.css`), radius dan jarak, 10 gaya teks, 3 gaya bayangan stiker, ikon, dan komponen (tombol, chip status, chip filter, input, kartu, saklar, lencana, avatar, navigation bar bawah, item notifikasi) plus halaman fondasi dan pratinjau terang/gelap.
- Token baru di `tokens.css` supaya sama dengan Figma: `--r-pill`, `--sp-xs` sampai `--sp-2xl`, `--edge-width`, `--touch-min`.

## 1.5.0 · 22 Oktober 2026

- **Stepper / form bertahap** (`form[data-wizard]`, `.stepper`, `.wizard-step`): tombol Lanjut hanya mengecek kolom di langkah aktif, Kembali menyimpan isian, judul langkah difokus untuk pembaca layar, di HP hanya lingkaran plus teks "Langkah 2 dari 3".
- **Tabel bisa diurutkan** (`table[data-sort]`, `th[data-sort-key]` = teks, `num`, `date`): klik judul kolom, klik lagi untuk membalik. Paham angka Rupiah dan tanggal Indonesia ("12 Okt 2026"). `aria-sort` terpasang. Tabel pengguna di `admin.html` sudah memakai ini.
- **Pusat notifikasi** (`[data-notif]`, `.notif-panel`): lonceng dengan angka, filter Semua / Belum dibaca, tandai semua dibaca, panah atas/bawah, Esc, di HP muncul dari bawah. Sudah dipasang di `dashboard.html`, `admin.html`, dan `app-mobile.html`.
- **Uji otomatis** (`tests/`, `npm test`) dan **GitHub Actions** (`.github/workflows/uji.yml`): setiap push dicek di 8 ukuran layar, terang dan gelap, kontras axe, layar sentuh, tanpa JavaScript, kurangi gerakan, dan semua interaksi.
- **Rilis bernomor versi** (`.github/workflows/rilis.yml`, `npm run release`): push tag `v1.5.0` menguji ulang, membuat zip, dan menerbitkan GitHub Release. Cara mengunci versi di web produk ada di README.
- **Pose maskot baru (draf)**: selamat datang, memuat, kosong, sukses bayar, gagal bayar, offline. Belum dipasang; daftar dan cara pasangnya di `mascot/POSE-BARU.md`, plus `scripts/mascot-import.py`.
- Perbaikan: `.empty[hidden]` sekarang benar-benar tersembunyi; panel di dalam app bar yang sticky tidak lagi tertutup navigation bar dan FAB.

## 1.4.0 · 22 Oktober 2026

- **Kode OTP** (`.otp`, `[data-otp]`, `otpError()`): kotak per digit, tempel dan isi otomatis dari SMS langsung terbagi, mode huruf+angka, keadaan salah, plus hitung mundur kirim ulang (`[data-countdown]`). Template baru `auth/verifikasi.html`.
- **Upload file** (`.upload`, `[data-upload]`): pilih atau seret, cek jenis dan ukuran, pratinjau foto, hapus, progres unggah, file tetap masuk ke form biasa.
- **Chat** (`templates/chat.html`, `[data-chat]`): daftar obrolan + isi obrolan, di HP layar penuh dan ikut tombol back Android, kolom tulis yang tumbuh sendiri, indikator mengetik, kartu acara di dalam pesan.
- **Halaman detail acara** (`templates/acara.html`): poster, tambah ke kalender (`[data-ics]`, file .ics asli), buka di Maps, pendaftaran lewat bottom sheet, tiket, bagikan (`[data-share]`).
- **Android Kotlin/Java dengan XML** (`tokens/android/res/`): warna terang/gelap, ukuran, huruf, drawable stiker, tema `Theme.Fusionify`.
- Token Flutter sudah dicek dengan `flutter analyze` (tanpa masalah) dan `flutter build web`.
- `.ev-date` dipindah ke `app.css` supaya bisa dipakai di semua halaman aplikasi.

## 1.3.0 · 22 Oktober 2026

- **Komponen kontrol lengkap** (`css/controls.css`, `js/controls.js`): button group, split button, FAB, extended FAB, FAB menu, app bar HP, navigation bar bawah, navigation rail, bottom sheet (bisa ditarik), side sheet, modal layar penuh di HP, carousel (tidak berputar sendiri), slider dan slider dua ujung, tooltip, list, chip filter/aksi/input, spinner segel, progress lingkaran dan tanpa angka, skeleton, snackbar dengan tombol aksi, search bar dengan saran, date picker (tunggal dan rentang), time picker, floating toolbar, badge. Dropdown, modal, dan tab dipindah dari `app.css` ke sini supaya bisa dipakai juga di web publik.
- **Siap aplikasi HP**: semua input 16px di layar sentuh (iOS tidak lagi memperbesar halaman), tanpa jeda ketuk ganda, area aman notch, `snippets/pwa-head.html` + `manifest.webmanifest`, ikon aplikasi di `brand/app-icons/`.
- **Token untuk aplikasi native** (`tokens/`): JSON, Flutter, SwiftUI, Jetpack Compose, React Native, plus huruf TTF statis. Dibuat otomatis dengan `node scripts/build-tokens.mjs`.
- Template baru: `templates/komponen.html` (katalog) dan `templates/app-mobile.html` (aplikasi HP).

## 1.2.0 · 21 Oktober 2026

- **Mode gelap** untuk semua komponen: token tema baru (`--card`, `--field`, `--edge`, `--edge-shadow`, `--text-blue`, dll.), ikut sistem secara bawaan, tombol `[data-theme-toggle]` menyimpan pilihan, tanpa kedip putih saat halaman dimuat. Kelas `.only-light` / `.only-dark`.
- **Komponen aplikasi** (`css/app.css`, `js/app.js`): sidebar + topbar, KPI, grafik batang/garis/donat, panel, tabel dengan filter dan aksi, pagination, avatar, switch, dropdown, modal, tab, progress, feed, toast.
- **Halaman masuk, daftar, lupa password, atur ulang password** dengan validasi, meter kekuatan password, dan keadaan berhasil.
- **Template dashboard pengguna dan dashboard admin** (data contoh berlabel).
- Perbaikan: teks pembaca layar di dalam tabel yang bisa digeser tidak lagi membuat halaman melebar di HP; pesan error form tidak lagi membuat tombol "loncat" saat diklik.
- Perubahan: kartu harga kini selalu `.plans > .plan` (sebelumnya `.plan` bentrok dengan chip status `.chip.plan`).

## 1.1.1 · 21 Oktober 2026

- Perbaikan penting: dengan "kurangi gerakan" aktif, konten `data-reveal` dan judul `data-split` dulu tidak tampil. Sekarang langsung tampil.
- Kontras teks terang di atas biru dinaikkan ke minimal 4.5:1 (kicker, lead, kartu biru, angka, langkah, harga unggulan, CTA).
- `.table-wrap` wajib `tabindex="0" role="region" aria-label` supaya bisa digeser pakai keyboard.
- Ditambahkan aturan layar sangat kecil (≤420px, ≤350px) dan scrollbar FUSIONIFY yang sebelumnya ketinggalan dari fusionify.id.
- Cadangan untuk Safari lama (iOS 15 ke bawah): `overflow-x: hidden` sebelum `clip`, `100vh` sebelum `100svh`.

## 1.1.0 · 21 Oktober 2026

- `css/product.css`: form, kartu layanan, daftar fitur, langkah, tabel harga + tab segmen, testimoni, CTA band, catatan, tabel data, tag, keadaan kosong/404, kepala halaman produk.
- `templates/landing-produk.html` dan `templates/404.html`.
- Titik biru di akhir judul (`.dot`) tidak lagi turun sendirian ke baris baru.
- `html { overflow-x: clip }` supaya hiasan besar tidak memicu scroll horizontal.

## 1.0.0 · 21 Oktober 2026

- Rilis pertama, diambil dari fusionify.id: token, base, komponen, `initFusionify()`, `seal()`, snippet head/sprite/body, font, logo (termasuk logo vertikal dan legacy FTV), maskot, badge produk, halaman demo.
- Sudah memuat perbaikan performa fusionify.id: kursor hanya menyentuh DOM saat bergerak, jeda animasi di luar layar, transisi halaman yang menutup layar ultra-lebar tanpa kedipan.
