# Third-party notices

Kode di repo ini ditulis oleh FUSIONIFY. Pihak ketiga yang dipakai:

| Bagian | Lisensi |
| --- | --- |
| Lenis (peer dependency) | MIT |
| GSAP + ScrollTrigger (peer dependency) | Standard "No Charge" GSAP License (gratis, termasuk komersial) |
| Afacad Flux, Sansation, Caveat, Exo 2 (`fonts/`, via Fontsource) | SIL Open Font License 1.1 |
| Huruf yang sama dalam bentuk TTF statis (`tokens/fonts-ttf/`), dikonversi dari file `fonts/` (subset latin, satu ketebalan per file) untuk aplikasi native | SIL Open Font License 1.1 |
| Huruf TTF yang sama ditanam di template Word (`dokumen/office/*.docx`) | SIL Open Font License 1.1 (penanaman di dokumen diizinkan) |
| docx (dev dependency, pembuat template Word di `scripts/dokumen/word.cjs`) | MIT |
| pptxgenjs dan JSZip bawaannya (dev dependency, pembuat template PowerPoint di `scripts/dokumen/slide.cjs`) | MIT |
| openpyxl (Python, pembuat template Excel di `scripts/dokumen/sheet.py`, tidak ikut dikirim) | MIT |
| React, React DOM, @types/react, @types/react-dom (dev dependency, uji `react/`; produk memasang React sendiri) | MIT |
| TypeScript (dev dependency, cek tipe `react/index.tsx`) | Apache License 2.0 |
| simple-icons 13.21.0 (dev dependency): path logo media sosial di `ikon/sosmed/`, `ikon/ikon.svg` (`sosmed-*`), `ikon/png/sosmed-*.png`, `react/ikon-data.ts`, dan `fy_sosmed_*.xml`. Logonya merek dagang milik pemilik masing-masing (Meta, ByteDance, Telegram, X Corp., Google, Microsoft/LinkedIn, GitHub, Discord, Shopee); dipakai hanya untuk menautkan akun resmi, sesuai panduan merek mereka | CC0 1.0 (data ikon); hak merek tetap pada pemiliknya |
| pathkit-wasm 1.0.0 (dev dependency, hanya untuk menghitung bentuk ikon terisi saat build; tidak ikut ke produk) | BSD-3-Clause |
| Ikon FUSIONIFY (`ikon/sumber.mjs`, `ikon/terisi.mjs` dan semua turunannya) | Digambar sendiri oleh FUSIONIFY |
| Compose Multiplatform dan pustaka resources-nya (JetBrains), AndroidX Compose dan Activity (Google), Kotlin stdlib dan kotlinx.coroutines (JetBrains): dipakai `native/`, ikut di dalam APK dan aplikasi desktop. Aplikasi desktop juga membawa OpenJDK (GPL 2.0 dengan Classpath Exception, teksnya ikut di folder `runtime/legal`) dan Skia lewat Skiko (BSD-3-Clause, Apache-2.0). Gradle wrapper (`native/gradle/wrapper/`) dipakai saat membangun | Apache License 2.0 |
| Playwright (dev dependency, menjalankan uji `tests/` dan membuat PDF/PNG di `scripts/build-*.mjs`; tidak ikut dikirim) | Apache License 2.0 |
| axe-core (dev dependency, disuntik ke halaman hanya saat uji kontras dan aksesibilitas; tidak ikut dikirim) | Mozilla Public License 2.0 |
| Pillow (Python, dipakai `scripts/mascot-import.py` untuk memotong dan mengecilkan pose maskot; tidak ikut dikirim) | MIT-CMU (HPND) |
