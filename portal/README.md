# Prototipe portal Fusionify UI

Pratinjau tahap pertama untuk dokumentasi setingkat M3, memakai aset dan CSS Fusionify UI yang sudah ada. Tidak ada konfigurasi deploy, DNS, autentikasi, atau dependensi baru.

Dari root repo, jalankan `python3 -m http.server 8080`, lalu buka `http://localhost:8080/portal/`. Jangan membuka HTML dengan skema `file://`, karena skrip memakai ES modules.

- Navigasi: Komponen, Fondasi, Pola, dan Aset; sidebar desktop dan menu pada HP.
- Fondasi: sampel font, warna bertoken, dan ikon orisinal. Katalog diringkas per kategori dan menunjukkan cakupan Web/React.
- Lima spesifikasi: Tombol, Kolom input, Dialog, Navigasi, Snackbar.
- Setiap halaman: navigasi isi, demo, varian, kode, aksesibilitas, dan status dukungan platform.
- Lanjutan: [validasi penerapan di FUSIONIFY Bot dan StudyDate](PILOT.md); perluas katalog per keluarga; validasi Figma dan native; baru sambungkan portal ke domain yang diotorisasi.

Prototipe tidak mengubah komponen inti atau mengklaim kesetaraan React/native. `noindex` bukan kontrol akses.

## Uji

Jalankan `npm ci`, `npx playwright install chromium`, lalu `npm test -- portal`. Test merender enam halaman dalam mode terang/gelap di 375 dan 1280 px dan mengecek kontrol inti.
