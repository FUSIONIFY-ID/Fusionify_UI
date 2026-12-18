# Pilot adopsi: FUSIONIFY Bot dan StudyDate

Tujuannya menguji bahwa satu sistem bisa menghasilkan dua produk yang terasa satu keluarga tanpa memaksa visual identik. Dokumen ini adalah rencana uji, bukan hasil pengujian produk.

| Produk | Alur pertama | Yang dipertahankan | Yang diuji bersama |
| --- | --- | --- | --- |
| FUSIONIFY Bot | Admin mengubah stok, mengonfirmasi, lalu menerima hasil | Gaya kategori toko, bahasa operasional, penekanan pada aksi order | Urutan navigasi, input dan galat, tombol aksi, dialog, snackbar |
| StudyDate | Pengguna mengubah preferensi, mengonfirmasi, lalu menerima hasil | Palet produk dan identitas kampus; jangan ganti biru lokal dengan biru induk tanpa keputusan desain | Navigasi adaptif, fokus keyboard, pembacaan status, varian terang/gelap |

## Aturan penerapan

- **Wajib sama:** perilaku keyboard dan sentuh, struktur fokus dialog, aksesibilitas label/galat, semantik state, dan penggunaan token untuk warna/layout.
- **Boleh berbeda:** palet aksen yang disetujui, tingkat kepadatan, ikon produk, serta penggunaan maskot sesuai konteks.
- **Khusus company:** orbit ekosistem, pembuka dengan segel, dan footer Bogor tidak perlu disalin ke produk.
- **Bar lulus:** uji 375 px dan desktop dalam dua tema, cek navigasi keyboard, tampilkan galat serta pemulihannya, dan catat versi kit. Cek perangkat nyata dan pembaca layar sebelum mengklaim parity native.
- Pilot dilakukan pada branch produk terpisah. Jangan sentuh checkout live, akun pelanggan, atau produk di luar cakupan.
