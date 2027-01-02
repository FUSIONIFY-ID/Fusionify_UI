// FUSIONIFY UI · sumber Ikon FUSIONIFY (satu-satunya tempat menggambar ikon).
// Setelah mengubah file ini jalankan: npm run build:ikon
//
// Aturan gambar (lihat ikon/README.md):
// - Kisi 24 × 24, isi gambar di dalam 2..22 (garis 2px tidak boleh terpotong).
// - Garis 2px, ujung dan sambungan bulat, tanpa isi. Bentuk dasar hanya path (lingkaran/kotak lewat helper di bawah)
//   supaya bisa dipakai apa adanya di web, React, Android, dan Figma.
// - Ciri khas: TITIK I. Satu bulatan biru muda (`t: [x, y, r]`) di tempat yang punya arti: titik huruf i,
//   ujung garis, lampu, notifikasi, lubang label, ujung antena. Ikon utilitas kecil (tutup, tambah, chevron) tanpa titik.
// - Tidak meniru set ikon lain. Logo sosmed TIDAK digambar di sini: diambil dari paket simple-icons (lihat build-ikon.mjs).

const n = (v) => +v.toFixed(2);
/** Lingkaran sebagai path */
export const c = (cx, cy, r) => `M${n(cx - r)} ${n(cy)}a${r} ${r} 0 1 0 ${n(2 * r)} 0a${r} ${r} 0 1 0 ${n(-2 * r)} 0z`;
/** Kotak bersudut bulat sebagai path */
export const k = (x, y, w, h, r = 2) =>
  `M${n(x + r)} ${y}h${n(w - 2 * r)}a${r} ${r} 0 0 1 ${r} ${r}v${n(h - 2 * r)}a${r} ${r} 0 0 1 ${-r} ${r}h${n(-(w - 2 * r))}a${r} ${r} 0 0 1 ${-r} ${-r}v${n(-(h - 2 * r))}a${r} ${r} 0 0 1 ${r} ${-r}z`;
/** Bintang lima sudut */
const bintang = (cx, cy, R, r) => {
  let d = "";
  for (let i = 0; i < 10; i++) {
    const a = -Math.PI / 2 + (i * Math.PI) / 5, rr = i % 2 ? r : R;
    d += (i ? "L" : "M") + n(cx + rr * Math.cos(a)) + " " + n(cy + rr * Math.sin(a));
  }
  return d + "z";
};
/** Segel 12 lekukan FUSIONIFY, digambar ulang halus (bukan salinan path 100x100) */
export const segel = (cx, cy, R, amp = 0.09) => {
  let d = "";
  const N = 96;
  for (let i = 0; i <= N; i++) {
    const a = (i / N) * Math.PI * 2, rr = R * (1 + amp * Math.cos(12 * a));
    d += (i ? "L" : "M") + n(cx + rr * Math.cos(a)) + " " + n(cy + rr * Math.sin(a));
  }
  return d + "z";
};

/** Garis segel yang terbuka dari sudut a0 sampai a1 (derajat, searah jarum jam dari kanan) */
const segelBuka = (cx, cy, R, amp, a0, a1) => {
  let d = "";
  const N = 80;
  for (let i = 0; i <= N; i++) {
    const a = ((a0 + ((a1 - a0) * i) / N) * Math.PI) / 180, rr = R * (1 + amp * Math.cos(12 * a));
    d += (i ? "L" : "M") + n(cx + rr * Math.cos(a)) + " " + n(cy + rr * Math.sin(a));
  }
  return d;
};
/** Awan berlekuk seperti segel. akhir: "titik" (dasar terbuka, berakhir di titik i), "buka" (dasar kosong), "tutup" */
export const awan = (y, s, akhir = "titik", cx = 12) => {
  const x = (v) => n(cx + (v - 12) * s), v = (a, b) => `${n(a * s)} ${n(b * s)}`, r = (j) => `${n(j * s)} ${n(j * s)} 0 0 1`;
  const atas = `a${r(4)} ${v(-1.5, -7.7)} ${r(3.5)} ${v(4.1, -4.3)} ${r(4.1)} ${v(7.5, 0.9)} ${r(3.4)} ${v(2.5, 4.2)}`;
  return akhir === "titik" ? `M${x(12.7)} ${y}H${x(7)}${atas} ${r(3.6)} ${v(0.6, 5.4)}` : `M${x(7)} ${y}${atas} ${r(3.7)} ${v(-2, 6.9)}${akhir === "tutup" ? "z" : ""}`;
};
/** Titik di lingkaran globe, untuk celah tempat titik i menyala */
const globe = (a, r = 8.8) => [n(12 + r * Math.cos((a * Math.PI) / 180)), n(12 + r * Math.sin((a * Math.PI) / 180))];

/** Kunci VPN berkepala segel, versi kecil dengan ruang untuk tanda keadaan di bawahnya */
const kunciVpn = [segel(7.6, 8.6, 4.8, 0.055), "M12.7 8.6H21", "M17 8.6v2.9", "M21 8.6v2.9"];

/**
 * Daftar ikon. nama: { kat, d: [path…], t?: [x, y, r] (titik i), kata?: "kata kunci pencarian" }
 * Kategori: navigasi, aksi, status, komunikasi, dasbor, toko, acara, perangkat, tempat, sehat, alam, data, tema, khas
 */
export const IKON = {
  // ---------- Navigasi ----------
  beranda: { kat: "navigasi", kata: "home rumah awal", d: ["M3 11 12 3.5l9 7.5", "M5 9.5V20a1 1 0 0 0 1 1h3.5v-5.5h5V21H18a1 1 0 0 0 1-1V9.5"], t: [12, 10.6, 1.6] },
  menu: { kat: "navigasi", kata: "hamburger daftar", d: ["M4 6.5h16", "M4 12h16", "M4 17.5h10"], t: [19.2, 17.5, 1.6] },
  perbesar: { kat: "navigasi", kata: "zoom in perbesar tambah", d: [c(10.5, 10.5, 6.5), "M15.4 15.4l2.6 2.6", "M10.5 8v5", "M8 10.5h5"], t: [20, 20, 1.5] },
  perkecil: { kat: "navigasi", kata: "zoom out perkecil kurang", d: [c(10.5, 10.5, 6.5), "M15.4 15.4l2.6 2.6", "M8 10.5h5"], t: [20, 20, 1.5] },
  cari: { kat: "navigasi", kata: "search temukan", d: [c(10.5, 10.5, 6.5), "M15.4 15.4 20 20"], t: [8.4, 8.4, 1.4] },
  kembali: { kat: "navigasi", kata: "back panah kiri", d: ["M16.5 12H5", "M10.5 6C9.4 8.6 7.6 10.6 5 12c2.6 1.4 4.4 3.4 5.5 6"], t: [20.2, 12, 1.6] },
  maju: { kat: "navigasi", kata: "next panah kanan lanjut", d: ["M7.5 12H19", "M13.5 6c1.1 2.6 2.9 4.6 5.5 6-2.6 1.4-4.4 3.4-5.5 6"], t: [3.8, 12, 1.6] },
  naik: { kat: "navigasi", kata: "up panah atas", d: ["M12 16.5V5", "M6 10.5C8.6 9.4 10.6 7.6 12 5c1.4 2.6 3.4 4.4 6 5.5"], t: [12, 20.2, 1.6] },
  turun: { kat: "navigasi", kata: "down panah bawah", d: ["M12 7.5V19", "M6 13.5c2.6 1.1 4.6 2.9 6 5.5 1.4-2.6 3.4-4.4 6-5.5"], t: [12, 3.8, 1.6] },
  "chevron-bawah": { kat: "navigasi", kata: "buka dropdown", d: ["M6 9.5 12 15.5l6-6"] },
  "chevron-kanan": { kat: "navigasi", kata: "lanjut detail", d: ["M9.5 6 15.5 12l-6 6"] },
  "chevron-kiri": { kat: "navigasi", kata: "sebelumnya", d: ["M14.5 6 8.5 12l6 6"] },
  tutup: { kat: "navigasi", kata: "close silang x", d: ["M6 6l12 12", "M18 6 6 18"] },
  "tautan-luar": { kat: "navigasi", kata: "external buka tab baru", d: ["M14 3.5h6.5V10", "M20.5 3.5 11 13", "M18 14v4.5a2 2 0 0 1-2 2H5.5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2H10"], t: [7.6, 16.4, 1.5] },
  jelajah: { kat: "navigasi", kata: "explore kompas temukan", d: [segel(12, 12, 8.8, 0.08), "M15.4 8.6 13.5 13.5 8.6 15.4 10.5 10.5z"], t: [12, 12, 1.1] },
  lainnya: { kat: "navigasi", kata: "more opsi titik tiga", d: [c(5, 12, 1), c(12, 12, 1)], t: [19, 12, 2] },

  // ---------- Aksi ----------
  tambah: { kat: "aksi", kata: "plus baru add", d: ["M12 5v14", "M5 12h14"] },
  kurang: { kat: "aksi", kata: "minus", d: ["M5 12h14"] },
  edit: { kat: "aksi", kata: "ubah pensil tulis", d: ["M4.5 17.5l.9-4.6 8.9-8.9a2.5 2.5 0 0 1 3.5 0l.2.2a2.5 2.5 0 0 1 0 3.5l-8.9 8.9z", "M12.2 6.1l3.7 3.7", "M9.8 20.7c1.9-1.6 3.7 1.3 5.6 0"], t: [19.4, 20.1, 1.6] },
  hapus: { kat: "aksi", kata: "delete buang sampah", d: ["M4 7h16", "M9.5 3.5h5", "M6 7l1 13a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1l1-13", "M10 11v5.5", "M14 11v5.5"] },
  salin: { kat: "aksi", kata: "copy duplikat", d: [k(8.5, 8.5, 12, 12, 2.5), "M15.5 8.5V6a2.5 2.5 0 0 0-2.5-2.5H6A2.5 2.5 0 0 0 3.5 6v7A2.5 2.5 0 0 0 6 15.5h2.5"], t: [14.5, 14.5, 1.6] },
  unduh: { kat: "aksi", kata: "download simpan", d: ["M12 3.5v11", "M7 10c1.9.9 3.6 2.4 5 4.5 1.4-2.1 3.1-3.6 5-4.5", "M4 20h12"], t: [19.6, 20, 1.6] },
  unggah: { kat: "aksi", kata: "upload kirim berkas", d: ["M12 15V4", "M7 8.5C8.9 7.6 10.6 6.1 12 4c1.4 2.1 3.1 3.6 5 4.5", "M4 20h12"], t: [19.6, 20, 1.6] },
  bagikan: { kat: "aksi", kata: "share sebar", d: [c(18, 5.5, 2.5), c(6, 12, 2.5), "M8.2 10.8l7.6-4.1", "M8.2 13.2l7.6 4.1"], t: [18, 18.5, 2.5] },
  simpan: { kat: "aksi", kata: "bookmark tandai", d: ["M6.5 3.5h11a1 1 0 0 1 1 1V21l-6.5-4.5L5.5 21V4.5a1 1 0 0 1 1-1z"], t: [12, 9.5, 1.6] },
  arsip: { kat: "aksi", kata: "archive simpan kotak", d: [k(3, 4, 18, 5, 1.5), "M5 9v9.5a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V9", "M9.5 13.5h3"], t: [15.2, 13.5, 1.3] },
  rotasi: { kat: "aksi", kata: "rotate putar gambar foto", d: ["M19.5 12a7.5 7.5 0 1 1-2.2-5.3", "M19.5 3.5v4h-4"], t: [12, 12, 1.5] },
  atur: { kat: "aksi", kata: "slider filter penyesuaian", d: ["M4 7h9.5", "M19.5 7H20", c(16.5, 7, 2.5), "M4 17h.5", "M10.5 17H20", c(7.5, 17, 2.5)], t: [16.5, 7, 1.2] },
  filter: { kat: "aksi", kata: "saring corong", d: ["M3.5 5h17l-6.5 7.5V19l-4 2v-8.5z"] },
  urut: { kat: "aksi", kata: "sort urutkan", d: ["M7 16.5V4.5", "M3.5 8C5 7.3 6.2 6.1 7 4.5 7.8 6.1 9 7.3 10.5 8", "M17 7.5v12", "M13.5 16c1.5.7 2.7 1.9 3.5 3.5.8-1.6 2-2.8 3.5-3.5"], t: [7, 20.2, 1.4] },
  segarkan: { kat: "aksi", kata: "refresh muat ulang sinkron", d: ["M20 11a8 8 0 0 0-14.6-4.4", "M4.5 3.5v4h4", "M4 13a8 8 0 0 0 14.6 4.4", "M19.5 20.5v-4h-4"], t: [12, 12, 1.6] },
  setelan: { kat: "aksi", kata: "settings pengaturan gear", d: [segel(12, 12, 8.4, 0.11), c(12, 12, 3.2)], t: [12, 12, 1.2] },
  keluar: { kat: "aksi", kata: "logout sign out", d: ["M9.5 20.5H6A2.5 2.5 0 0 1 3.5 18V6A2.5 2.5 0 0 1 6 3.5h3.5", "M15 16.5l4.5-4.5L15 7.5", "M19.5 12H10"] },
  masuk: { kat: "aksi", kata: "login sign in", d: ["M14.5 3.5H18A2.5 2.5 0 0 1 20.5 6v12a2.5 2.5 0 0 1-2.5 2.5h-3.5", "M10 16.5l4.5-4.5L10 7.5", "M14.5 12H4"] },

  // ---------- Status ----------
  dibaca: { kat: "status", kata: "read terbaca centang dua", d: ["M2.5 12.8l3.6 3.7L13 8.5", "M11.5 15.6l1 .9L20 8"] },
  cek: { kat: "status", kata: "check centang berhasil", d: ["M5 12.5l4.5 4.5L19 7.5"] },
  berhasil: { kat: "status", kata: "sukses centang lingkaran ok", d: [segel(12, 12, 8.8, 0.08), "M8.2 12.4l2.6 2.6 5-5.4"] },
  info: { kat: "status", kata: "informasi i", d: [segel(12, 12, 8.8, 0.08), "M12 11v5.5"], t: [12, 7.7, 1.5] },
  peringatan: { kat: "status", kata: "warning awas segitiga", d: ["M10.3 4.2a2 2 0 0 1 3.4 0l7.3 12.6a2 2 0 0 1-1.7 3H4.7a2 2 0 0 1-1.7-3z", "M12 9.5v4"], t: [12, 16.6, 1.4] },
  galat: { kat: "status", kata: "error gagal silang", d: [segel(12, 12, 8.8, 0.08), "M9.2 9.2l5.6 5.6", "M14.8 9.2l-5.6 5.6"] },
  bantuan: { kat: "status", kata: "help tanya faq", d: [segel(12, 12, 8.8, 0.08), "M9.4 9.6a2.7 2.7 0 1 1 3.9 2.4c-.8.4-1.3 1.1-1.3 2V14.4"], t: [12, 17.4, 1.4] },
  kunci: { kat: "status", kata: "lock aman privat", d: [k(4.5, 10, 15, 11, 2.5), "M8 10V7a4 4 0 0 1 8 0v3"], t: [12, 15.5, 1.7] },
  "buka-kunci": { kat: "status", kata: "unlock terbuka", d: [k(4.5, 10, 15, 11, 2.5), "M8 10V7a4 4 0 0 1 7.8-1.2"], t: [12, 15.5, 1.7] },
  lihat: { kat: "status", kata: "mata tampil eye", d: ["M2.5 12S6 5 12 5s9.5 7 9.5 7-3.5 7-9.5 7-9.5-7-9.5-7z", c(12, 12, 3.2)], t: [12, 12, 1.4] },
  sembunyi: { kat: "status", kata: "mata tutup hide", d: ["M3.5 3.5l17 17", "M10.6 5.1Q11.3 5 12 5c6 0 9.5 7 9.5 7a17 17 0 0 1-2.5 3.3", "M6.6 6.6A16 16 0 0 0 2.5 12s3.5 7 9.5 7a9.6 9.6 0 0 0 5.3-1.6", "M10 10a3 3 0 0 0 4 4"] },
  jam: { kat: "status", kata: "waktu clock riwayat", d: [segel(12, 12, 8.8, 0.08), "M12 12V7.6", "M12 12l3.4 2.2"], t: [12, 12, 1.4] },
  kalender: { kat: "status", kata: "tanggal jadwal date", d: [k(3.5, 5, 17, 16, 2.5), "M3.5 10h17", "M8 3v4", "M16 3v4"], t: [15.5, 15.5, 1.7] },
  lonceng: { kat: "status", kata: "notifikasi bell pemberitahuan", d: ["M6 16.5V11a6 6 0 0 1 9.2-5.1", "M18 11v5.5l1.5 2h-15L6 16.5", "M10 21h4"], t: [18.5, 6, 2] },
  bintang: { kat: "status", kata: "favorit star rating", d: [bintang(12, 12.6, 9, 4)] },
  suka: { kat: "status", kata: "hati like love", d: ["M12 20s-8-4.6-8-10.4A4.4 4.4 0 0 1 12 7a4.4 4.4 0 0 1 8 2.6C20 15.4 12 20 12 20z"] },

  // ---------- Komunikasi ----------
  email: { kat: "komunikasi", kata: "surel mail amplop", d: [k(3, 5, 18, 14, 3.5), "M4 8.5c3.2 2.6 5.6 4 8 4s4.8-1.4 8-4"], t: [12, 16, 1.3] },
  pesan: { kat: "komunikasi", kata: "chat obrolan balon", d: ["M5 4.5h14a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-8l-5 4v-4H5a2 2 0 0 1-2-2v-9a2 2 0 0 1 2-2z", "M8 11h.01", "M12 11h.01"], t: [16, 11, 1.2] },
  telepon: { kat: "komunikasi", kata: "phone hp telpon", d: ["M5 3.5h3.5l2 5L8 10a11 11 0 0 0 6 6l1.5-2.5 5 2V19a2 2 0 0 1-2 2A16.5 16.5 0 0 1 3 5.5a2 2 0 0 1 2-2"], t: [18.4, 5.6, 1.6] },
  kirim: { kat: "komunikasi", kata: "send pesawat kertas", d: ["M20.5 3.5 10 14", "M20.5 3.5 14 20.5l-4-6.5-6.5-4z"] },
  lokasi: { kat: "komunikasi", kata: "alamat pin peta map", d: ["M12 21s-7-6-7-11.5a7 7 0 0 1 14 0C19 15 12 21 12 21z"], t: [12, 9.5, 2.3] },
  web: { kat: "komunikasi", kata: "globe internet situs bahasa", d: [`M${globe(-21).join(" ")}A8.8 8.8 0 1 1 ${globe(-69).join(" ")}`, "M3.4 12c2.87 2 5.73-2 8.6 0s5.73 2 8.6 0", "M12 3.2c-4.8 5-4.8 12.6 0 17.6 3.7-3.8 4.6-8.6 2.9-13"], t: [...globe(-45), 1.7] },
  lampiran: { kat: "komunikasi", kata: "attach klip lampirkan file", d: ["M16 8.5v8a4 4 0 0 1-8 0V6.5a2.5 2.5 0 0 1 5 0v9.5a1 1 0 0 1-2 0V8.5"] },
  tautan: { kat: "komunikasi", kata: "link url sambungan", d: ["M9.5 8H7a4 4 0 0 0 0 8h2.5", "M14.5 8H17a4 4 0 0 1 0 8h-2.5"], t: [12, 12, 1.6] },
  "tanda-tangan": { kat: "komunikasi", kata: "signature paraf", d: ["M3.5 17c2.5 0 3.5-9 6-9 2 0 0 7 2.5 7 1.6 0 2-3 3.5-3 1 0 1.4 1.5 2.5 1.5", "M3.5 20.5h12"], t: [19.6, 20.5, 1.5] },

  // ---------- Dasbor ----------
  dasbor: { kat: "dasbor", kata: "dashboard ringkasan grid", d: [k(3.5, 3.5, 7, 9, 2), k(13.5, 3.5, 7, 5, 2), k(13.5, 11.5, 7, 9, 2), k(3.5, 15.5, 7, 5, 2)] },
  "grafik-batang": { kat: "dasbor", kata: "chart bar statistik", d: ["M6.5 16v-5", "M11.5 16V6", "M16.5 16V9", "M3.5 20h12.5"], t: [19.6, 20, 1.6] },
  "grafik-tren": { kat: "dasbor", kata: "chart line naik pertumbuhan", d: ["M3.5 16.5l5-5 4 3 6-6.5", "M3.5 20.5h17"], t: [20, 6.4, 1.8] },
  "grafik-donat": { kat: "dasbor", kata: "pie porsi persen", d: ["M11 4a8.5 8.5 0 1 0 9 9h-9z", "M14.5 3.3A8.5 8.5 0 0 1 20.7 9.5h-6.2z"] },
  aktivitas: { kat: "dasbor", kata: "pulse detak monitor", d: ["M3 12h3.5l3-7 4.5 14 3-7H21"] },
  dompet: { kat: "dasbor", kata: "wallet saldo", d: ["M18.5 7V5.5a1.5 1.5 0 0 0-1.5-1.5H5.5a2 2 0 0 0 0 4H19a1.5 1.5 0 0 1 1.5 1.5v10A1.5 1.5 0 0 1 19 21H5.5A2 2 0 0 1 3.5 19V6", "M20.5 12H16a2 2 0 0 0 0 4h4.5"], t: [16.2, 14, 1.2] },
  kartu: { kat: "dasbor", kata: "card pembayaran debit kredit", d: [k(2.5, 5, 19, 14, 2.5), "M2.5 10h19", "M6 15h4"], t: [17, 15, 1.5] },
  uang: { kat: "dasbor", kata: "rupiah tunai cash", d: [k(2.5, 6, 19, 12, 2.5), c(12, 12, 3), "M6 9.5v.01", "M18 14.5v.01"], t: [12, 12, 1.3] },
  qr: { kat: "dasbor", kata: "qris scan pindai bayar", d: ["M3.5 8V5.5a2 2 0 0 1 2-2H8", "M16 3.5h2.5a2 2 0 0 1 2 2V8", "M20.5 16v2.5a2 2 0 0 1-2 2H16", "M8 20.5H5.5a2 2 0 0 1-2-2V16", k(7.5, 7.5, 3.5, 3.5, 1), k(13, 7.5, 3.5, 3.5, 1), k(7.5, 13, 3.5, 3.5, 1)], t: [14.8, 14.8, 1.6] },
  struk: { kat: "dasbor", kata: "invoice nota tagihan receipt", d: ["M5.5 3.5h13V21l-2.6-1.5L13.3 21 12 20.2 10.7 21l-2.6-1.5L5.5 21z", "M9 8h6", "M9 12h6", "M9 16h2.5"], t: [14.6, 16, 1.4] },
  keranjang: { kat: "dasbor", kata: "cart belanja pesanan", d: ["M3 4h2.4l2.3 11h10.8l2-8H6.5", c(9, 19.5, 1.5)], t: [17, 19.5, 1.7] },
  toko: { kat: "dasbor", kata: "store merchant warung", d: ["M4.5 9l1.5-5h12l1.5 5", "M4.5 9a2.5 2.5 0 0 0 5 0 2.5 2.5 0 0 0 5 0 2.5 2.5 0 0 0 5 0", "M5.5 12.2V20h13v-7.8", "M10 20v-4.5h4V20"] },
  paket: { kat: "dasbor", kata: "box produk kiriman", d: ["M12 3l8.5 4.5v9L12 21l-8.5-4.5v-9z", "M3.5 7.5 12 12l8.5-4.5", "M12 12v9", "M7.8 5.3l8.4 4.5"] },
  truk: { kat: "dasbor", kata: "pengiriman kurir logistik", d: ["M2.5 6h11v10h-11z", "M13.5 9.5h4l3.5 3.5v3h-7.5", c(7, 18, 2), c(17, 18, 2)] },
  gudang: { kat: "dasbor", kata: "warehouse stok inventaris", d: ["M3 20.5V9l9-5 9 5v11.5", "M7 20.5V13h10v7.5", "M7 16.8h10"] },
  pengguna: { kat: "dasbor", kata: "user akun profil orang", d: [c(12, 8, 4), "M4.5 20.5a7.5 7.5 0 0 1 15 0"] },
  tim: { kat: "dasbor", kata: "grup pengguna users", d: [c(9, 8, 3.5), "M2.5 20a6.5 6.5 0 0 1 13 0", "M16 4.6a3.5 3.5 0 0 1 0 6.8", "M18 13.8a6.5 6.5 0 0 1 3.5 6.2"] },
  tiket: { kat: "dasbor", kata: "acara event ticket kupon", d: ["M3.5 7a1 1 0 0 1 1-1h15a1 1 0 0 1 1 1v3a2 2 0 0 0 0 4v3a1 1 0 0 1-1 1h-15a1 1 0 0 1-1-1v-3a2 2 0 0 0 0-4z", "M15 6v1.5", "M15 11.25v1.5", "M15 16.5V18"], t: [9, 12, 1.6] },
  label: { kat: "dasbor", kata: "tag kategori harga", d: ["M3.5 11.5V4.5a1 1 0 0 1 1-1h7l9 9-8.5 8.5z"], t: [8, 8, 1.6] },
  laporan: { kat: "dasbor", kata: "report papan klip", d: [k(5, 4.5, 14, 16.5, 2.5), "M9 3h6v3H9z", "M8.5 11h7", "M8.5 15h4"], t: [15.6, 15, 1.4] },

  // ---------- Data dan teknis ----------
  folder: { kat: "data", kata: "map direktori", d: ["M3 7a2 2 0 0 1 2-2h3c2.6 0 2.6 2.7 5.2 2.7H19a2 2 0 0 1 2 2V18a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z", "M3 12.2c3-2 6 2 9 0s6-2 9 0"], t: [16.8, 16.2, 1.5] },
  dokumen: { kat: "data", kata: "file berkas halaman", d: ["M19 14.5V5a2 2 0 0 0-2-2H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h7.5z", "M19 14.5h-3.5a1.5 1.5 0 0 0-1.5 1.5v5", "M8.5 8h7", "M8.5 11.5h3.5"], t: [15.2, 11.5, 1.3] },
  gambar: { kat: "data", kata: "foto image galeri", d: [k(3, 4, 18, 16, 2.5), "M3.5 17l5-5 4 4 2.5-2.5 5.5 5.5"], t: [15.5, 9, 1.8] },
  kode: { kat: "data", kata: "code developer api", d: ["M8 7l-5 5 5 5", "M16 7l5 5-5 5", "M13.5 5l-3 14"] },
  server: { kat: "data", kata: "hosting vps mesin", d: [k(3, 3.5, 18, 7.5, 2.5), k(3, 13, 18, 7.5, 2.5), "M7 16.75h.01", "M11 7.25h6", "M11 16.75h6"], t: [7, 7.25, 1.3] },
  database: { kat: "data", kata: "basis data db penyimpanan", d: ["M4 6c0-1.7 3.6-3 8-3s8 1.3 8 3-3.6 3-8 3-8-1.3-8-3z", "M4 6v12c0 1.7 3.6 3 8 3s8-1.3 8-3V6", "M4 12.5c1.3.8 2.7 1.1 4 .7s2.7-1.1 4-.7 2.7 1.1 4 .7 2.7-.7 4-.4"], t: [12, 6, 1.3] },
  awan: { kat: "data", kata: "cloud hosting", d: [awan(19, 1)], t: [16.7, 19, 1.7] },
  "kunci-api": { kat: "data", kata: "key token akses", d: [c(8, 15.5, 4.5), "M11.2 12.3 19.5 4", "M16 7.5l2.5 2.5", "M13.8 9.7l2 2"], t: [8, 15.5, 1.5] },
  perisai: { kat: "data", kata: "keamanan shield proteksi", d: ["M12 3l8 3v6c0 4.6-3.4 8.3-8 9-4.6-.7-8-4.4-8-9V6z", "M9 12l2.2 2.2L15.5 10"] },
  // ---------- Tambahan 1.25: koneksi perangkat ----------
  bluetooth: { kat: "perangkat", kata: "nirkabel headset speaker sambungkan", d: ["M4.5 8.2l8 7.6-4 3.7v-15l4 3.7-8 7.6", "M15.9 9.3a4.6 4.6 0 0 1 0 5.4"], t: [20.7, 12, 1.6] },
  usb: { kat: "perangkat", kata: "kabel data colokan flashdisk", d: [k(8, 8.5, 8, 7.5, 2), "M9.8 8.5V4a1 1 0 0 1 1-1h2.4a1 1 0 0 1 1 1v4.5", "M12 16v1.3c0 2.6-4 1.5-4 3.7"], t: [12, 12.25, 1.5] },
  "kartu-sim": { kat: "perangkat", kata: "sim card operator provider esim", d: ["M10.5 3H17a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V8.5z", k(8.5, 10.5, 7, 7, 1.5), "M12 10.5v2"], t: [12, 15, 1.3] },
  hotspot: { kat: "perangkat", kata: "tethering bagikan internet", d: [k(8.5, 10.5, 7, 10.5, 2), "M4.7 12.5a8 8 0 0 1 2.8-6.5", "M19.3 12.5a8 8 0 0 0-2.8-6.5", "M10.2 4.4c1.2-.4 2.4-.4 3.6 0"], t: [12, 17.6, 1.4] },
  "data-seluler": { kat: "perangkat", kata: "mobile data kuota paket internet", d: ["M7.5 20V5", "M3.5 8.8C5.2 8 6.5 6.7 7.5 5c1 1.7 2.3 3 4 3.8", "M16.5 4v11", "M12.5 15.2c1.7.8 3 2.1 4 3.8 1-1.7 2.3-3 4-3.8"], t: [12.4, 20.4, 1.5] },
  nfc: { kat: "perangkat", kata: "tap dekatkan bayar kartu", d: [k(3, 3.5, 9.5, 17, 2.5), "M16 8.5a6 6 0 0 1 0 7", "M19 6a10.5 10.5 0 0 1 0 12"], t: [7.75, 16.7, 1.4] },
  "kabel-lan": { kat: "perangkat", kata: "ethernet port rj45 jaringan kabel", d: ["M5 20.5V9.5a2 2 0 0 1 2-2h1.5V5.5a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v2H17a2 2 0 0 1 2 2v11z", "M9 20.5v-3.5", "M15 20.5v-3.5", "M12 20.5v-3.5"], t: [12, 11.5, 1.5] },
  router: { kat: "perangkat", kata: "modem wifi rumah akses poin", d: [k(3, 13.5, 18, 7, 2.2), "M7 13.5V10", "M17 13.5V10", "M9.5 6.8c1.4-1.7 3.6-1.7 5 0", "M7 17h.01", "M10.5 17h.01"], t: [16.8, 17, 1.4] },
  "akun-aman": { kat: "data", kata: "akun terlindungi pengguna perisai privasi", d: ["M12 3l8 3v6c0 4.6-3.4 8.3-8 9-4.6-.7-8-4.4-8-9V6z", "M8.5 16a3.5 3.5 0 0 1 7 0"], t: [12, 10, 1.8] },
  vpn: { kat: "data", kata: "kunci tunnel aman koneksi sistem bar status", d: [segel(7.9, 12, 5.1, 0.055), "M13.3 12H21", "M17 12v3.2", "M21 12v3.2"], t: [7.9, 12, 1.6] },
  "vpn-aktif": { kat: "data", kata: "vpn tersambung terhubung connected", d: [...kunciVpn, "M13.2 18.2l2.4 2.4 4.8-4.9"], t: [7.6, 8.6, 1.5] },
  "vpn-menyambung": { kat: "data", kata: "vpn menghubungkan connecting proses", d: [...kunciVpn, "M12.5 18.6h.01", "M16.5 18.6h.01", "M20.5 18.6h.01"], t: [7.6, 8.6, 1.5] },
  "vpn-putus": { kat: "data", kata: "vpn terputus mati disconnected", d: [...kunciVpn, "M14.6 16l4.8 4.8", "M19.4 16l-4.8 4.8"], t: [7.6, 8.6, 1.5] },
  terowongan: { kat: "data", kata: "tunnel tunneling jalur", d: ["M3 20.5V12a9 9 0 0 1 18 0v8.5", "M8 20.5l1.8-4.7", "M16 20.5l-1.8-4.7"], t: [12, 11.2, 1.9] },
  "terowongan-terpisah": { kat: "data", kata: "split tunneling sebagian aplikasi jalur ganda", d: [k(10.5, 3.5, 10.5, 7, 3.5), "M3 12h1.5C7.5 12 6.8 7 10.5 7", "M4.5 12c3 0 2.5 5.5 6.5 5.5h9.5", "M17.8 14.8c.5 1.5 1.4 2.3 2.7 2.7-1.3.4-2.2 1.2-2.7 2.7"], t: [15.75, 7, 1.6] },
  "lokasi-server": { kat: "data", kata: "pilih negara wilayah region server", d: ["M12 13.2S7.3 9.6 7.3 6.9a4.7 4.7 0 0 1 9.4 0c0 2.7-4.7 6.3-4.7 6.3z", k(3, 16, 18, 5, 2), "M7 18.5h.01", "M11 18.5h6"], t: [12, 6.9, 1.5] },
  daya: { kat: "data", kata: "power nyala mati hidupkan sambungkan tombol", d: [segelBuka(12, 12.6, 8.1, 0.07, -58, 238), "M12 7v5.2"], t: [12, 3.8, 1.6] },
  "sakelar-darurat": { kat: "data", kata: "kill switch putus internet blokir aman", d: ["M12 3l8 3v6c0 4.6-3.4 8.3-8 9-4.6-.7-8-4.4-8-9V6z", "M9.4 10a3.9 3.9 0 1 0 5.2 0", "M12 10.3v2"], t: [12, 7.9, 1.3] },
  bot: { kat: "data", kata: "robot otomatis telegram ai", d: [k(4, 8, 16, 12, 3.5), "M12 8V5.6", "M9 13.2v1.6", "M15 13.2v1.6", "M2.5 13v3", "M21.5 13v3"], t: [12, 3.6, 1.7] },
  ide: { kat: "data", kata: "lampu bohlam inspirasi", d: ["M9 18h6", "M10 21h4", "M12 3a6 6 0 0 0-3.6 10.8c.7.5 1.1 1.3 1.1 2.1V16h5v-.1c0-.8.4-1.6 1.1-2.1A6 6 0 0 0 12 3z"], t: [12, 9, 1.6] },

  // ---------- Tema dan media ----------
  terang: { kat: "tema", kata: "matahari light siang", d: [segel(12, 12, 5.4, 0.14), "M12 2.6h.01", "M21.4 12h.01", "M12 21.4h.01", "M2.6 12h.01", "M5.4 5.4h.01", "M18.6 18.6h.01", "M5.4 18.6h.01"], t: [18.6, 5.4, 1.3] },
  gelap: { kat: "tema", kata: "bulan dark malam", d: ["M20 14.5A8.5 8.5 0 1 1 9.5 4a7 7 0 0 0 10.5 10.5z"], t: [17.5, 5.5, 1.4] },
  suara: { kat: "tema", kata: "volume speaker audio", d: ["M4 9v6h4l5 4V5L8 9H4z", "M16.5 9.5a3.5 3.5 0 0 1 0 5", "M19 7a7 7 0 0 1 0 10"] },
  senyap: { kat: "tema", kata: "mute bisu", d: ["M4 9v6h4l5 4V5L8 9H4z", "M17 9.5l4 5", "M21 9.5l-4 5"] },
  putar: { kat: "tema", kata: "play mulai video", d: ["M7 5v14a1 1 0 0 0 1.5.9l11-7a1 1 0 0 0 0-1.8l-11-7A1 1 0 0 0 7 5z"] },
  jeda: { kat: "tema", kata: "pause berhenti", d: ["M8.5 5v14", "M15.5 5v14"] },
  kamera: { kat: "tema", kata: "foto camera", d: ["M3 8.5a2 2 0 0 1 2-2h2.5L9 4.5h6l1.5 2H19a2 2 0 0 1 2 2V18a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z", c(12, 13, 3.8)], t: [17.8, 9.2, 1.1] },

  // ---------- Tambahan 1.12 (kebutuhan web produk) ----------
  memuat: { kat: "status", kata: "loading loader proses tunggu", d: ["M12 3.5a8.5 8.5 0 1 0 8.5 8.5"], t: [17.6, 6.2, 1.5] },
  awas: { kat: "status", kata: "alert error tanda seru perhatian", d: [segel(12, 12, 8.8, 0.08), "M12 7.6v5.2"], t: [12, 16.4, 1.4] },
  larang: { kat: "status", kata: "ban blokir dilarang nonaktif", d: [segel(12, 12, 8.8, 0.08), "M7.3 7.3l9.4 9.4"] },
  bulat: { kat: "status", kata: "circle radio titik pilihan", d: [segel(12, 12, 7.6, 0.07)] },
  "chevron-atas": { kat: "navigasi", kata: "tutup lipat ke atas", d: ["M6 14.5 12 8.5l6 6"] },
  "layar-penuh": { kat: "navigasi", kata: "maximize perbesar penuh fullscreen", d: ["M4 9V4.5a.5.5 0 0 1 .5-.5H9", "M15 4h4.5a.5.5 0 0 1 .5.5V9", "M20 15v4.5a.5.5 0 0 1-.5.5H15", "M9 20H4.5a.5.5 0 0 1-.5-.5V15"], t: [12, 12, 1.6] },
  pegangan: { kat: "navigasi", kata: "grip drag seret geser", d: ["M9.5 5h.01", "M14.5 5h.01", "M9.5 12h.01", "M14.5 12h.01", "M9.5 19h.01"], t: [14.5, 19, 1.3] },
  tukar: { kat: "aksi", kata: "swap pindah transfer bolak balik", d: ["M5 8h13", "M14.5 4.5c.9 1.6 2 2.7 3.5 3.5-1.5.8-2.6 1.9-3.5 3.5", "M19 16H6", "M9.5 12.5c-.9 1.6-2 2.7-3.5 3.5 1.5.8 2.6 1.9 3.5 3.5"] },
  berhenti: { kat: "tema", kata: "stop hentikan", d: [k(6, 6, 12, 12, 2.5)] },
  "tambah-pengguna": { kat: "dasbor", kata: "user plus undang anggota", d: [c(10, 8, 3.8), "M3.5 20.5a6.5 6.5 0 0 1 11.2-4.5", "M18.5 13v6", "M15.5 16h6"] },
  kerja: { kat: "dasbor", kata: "briefcase bisnis tas kantor", d: [k(3, 7, 18, 13, 2.5), "M9 7V5.5A1.5 1.5 0 0 1 10.5 4h3A1.5 1.5 0 0 1 15 5.5V7", "M3 12.5h7", "M14 12.5h7"], t: [12, 12.5, 1.5] },
  target: { kat: "dasbor", kata: "sasaran tujuan goal", d: [segel(12, 12, 8.8, 0.08), c(12, 12, 4.6)], t: [12, 12, 1.7] },
  pengumuman: { kat: "komunikasi", kata: "megaphone broadcast siaran promosi", d: ["M3.5 10v4a1 1 0 0 0 1 1H7l7 4.5v-15L7 9H4.5a1 1 0 0 0-1 1z", "M7 15l1.2 5h2.3"], t: [19, 12, 1.7] },
  kutipan: { kat: "komunikasi", kata: "quote testimoni kutip", d: ["M5 17c2.5-1 3.5-3 3.5-5.5V7.5h-4v4h4", "M14 17c2.5-1 3.5-3 3.5-5.5V7.5h-4v4h4"] },
  "kotak-masuk": { kat: "komunikasi", kata: "inbox pesan masuk", d: ["M3.5 13.5l2.6-7.3A2 2 0 0 1 8 5h8a2 2 0 0 1 1.9 1.2l2.6 7.3", "M3.5 13.5V18a2 2 0 0 0 2 2h13a2 2 0 0 0 2-2v-4.5h-5l-1.5 2.5h-4l-1.5-2.5z"] },
  ponsel: { kat: "komunikasi", kata: "hp smartphone tablet perangkat mobile", d: [k(6.5, 2.5, 11, 19, 2.5), "M10.5 5.5h3"], t: [12, 18, 1.3] },
  layar: { kat: "data", kata: "monitor desktop komputer perangkat", d: [k(2.5, 3.5, 19, 13, 2.5), "M8.5 20.5h7", "M12 16.5v4"], t: [17.4, 12.6, 1.2] },
  terminal: { kat: "data", kata: "console cli perintah shell", d: [k(2.5, 4, 19, 16, 2.5), "M6.5 9.5l3 2.5-3 2.5", "M11.5 15h3"], t: [17.4, 15, 1.3] },
  prosesor: { kat: "data", kata: "cpu chip processor", d: [k(6, 6, 12, 12, 2.5), "M9.5 3v3", "M14.5 3v3", "M9.5 18v3", "M14.5 18v3", "M3 9.5h3", "M3 14.5h3", "M18 9.5h3", "M18 14.5h3"], t: [12, 12, 2] },
  memori: { kat: "data", kata: "ram memory memori", d: [k(2.5, 7, 19, 9, 2), "M6.5 10v3", "M10 10v3", "M13.5 10v3", "M5.5 16v2.5", "M18.5 16v2.5"], t: [17.6, 11.5, 1.3] },
  penyimpanan: { kat: "data", kata: "disk hard drive storage ssd", d: [k(3, 13, 18, 7, 2.5), "M5.5 13l2.2-6.6A2 2 0 0 1 9.6 5h4.8a2 2 0 0 1 1.9 1.4L18.5 13", "M7 16.5h4"], t: [17, 16.5, 1.3] },
  sinyal: { kat: "data", kata: "wifi online koneksi internet", d: ["M4 10.5a11.5 11.5 0 0 1 16 0", "M7.6 14.2a6.5 6.5 0 0 1 8.8 0"], t: [12, 18.3, 1.9] },
  "sinyal-putus": { kat: "data", kata: "wifi off offline terputus", d: ["M4 10.5a11.5 11.5 0 0 1 16 0", "M7.6 14.2a6.5 6.5 0 0 1 8.8 0", "M3.5 3.5l17 17"], t: [12, 18.3, 1.9] },
  petir: { kat: "data", kata: "zap kilat cepat instan energi", d: ["M13.5 3 6 13h5.5L10 21l8-10.5h-5.5z"] },
  uji: { kat: "data", kata: "flask lab eksperimen percobaan", d: ["M9.5 3h5", "M10.5 3v6L4.8 18.3A1.8 1.8 0 0 0 6.4 21h11.2a1.8 1.8 0 0 0 1.6-2.7L13.5 9V3", "M7 14.5h10"], t: [12, 17.6, 1.4] },
  perbaiki: { kat: "aksi", kata: "wrench servis perawatan alat", d: ["M15 3.5a5 5 0 0 0-4.7 6.7L4 16.5A2.1 2.1 0 0 0 7 19.5l6.3-6.3A5 5 0 0 0 20 8.5l-3.3 1.2-2.4-2.4L15.5 4"] },
  cetak: { kat: "aksi", kata: "print printer", d: ["M7 8.5V3.5h10v5", k(3, 8.5, 18, 8.5, 2.5), "M7 14h10v6.5H7z"], t: [16, 11.5, 1.2] },
  kilau: { kat: "aksi", kata: "sparkles ai otomatis ajaib", d: ["M11 3.5c.6 4.2 2.8 6.4 7 7-4.2.6-6.4 2.8-7 7-.6-4.2-2.8-6.4-7-7 4.2-.6 6.4-2.8 7-7z", "M18.5 15.5v4", "M16.5 17.5h4"], t: [19, 4.5, 1.5] },
  tebal: { kat: "aksi", kata: "bold huruf tebal editor", d: ["M7 4.5h5.5a3.75 3.75 0 0 1 0 7.5H7z", "M7 12h6.5a4 4 0 0 1 0 8H7z"] },
  miring: { kat: "aksi", kata: "italic huruf miring editor", d: ["M10 4.5h8", "M6 19.5h8", "M14.5 4.5l-5 15"] },
  coret: { kat: "aksi", kata: "strikethrough coret editor", d: ["M16.5 6.5c-.8-1.3-2.5-2-4.4-2-2.6 0-4.4 1.4-4.4 3.4 0 1.5 1 2.4 2.6 3.1", "M4 12h16", "M14.3 14c1.2.6 2 1.5 2 2.9 0 2-1.9 3.5-4.5 3.5-2 0-3.8-.9-4.6-2.4"] },
  daftar: { kat: "aksi", kata: "list poin bullet editor", d: ["M4.5 6.5h.01", "M4.5 17.5h.01", "M9 6.5h11", "M9 12h11", "M9 17.5h11"], t: [4.5, 12, 1.4] },
  "daftar-angka": { kat: "aksi", kata: "ordered list nomor urut editor", d: ["M3.5 4.5h1.5v5", "M3.5 9.5h3", "M3.5 14.5c.4-.6 1-1 1.7-1 .9 0 1.6.6 1.6 1.4 0 1.3-3.3 2.6-3.3 4.1h3.3", "M10.5 6.5h10", "M10.5 12h10", "M10.5 17.5h10"] },

  // ---------- Tambahan 1.18.1 (kebutuhan dasbor FTVPay) ----------
  "chevron-awal": { kat: "navigasi", kata: "halaman pertama awal paling kiri", d: ["M18.5 6 12.5 12l6 6", "M11 6 5 12l6 6"] },
  "chevron-akhir": { kat: "navigasi", kata: "halaman terakhir akhir paling kanan", d: ["M5.5 6 11.5 12l-6 6", "M13 6l6 6-6 6"] },
  "lainnya-tegak": { kat: "navigasi", kata: "more opsi titik tiga vertikal", d: [c(12, 5, 1), c(12, 12, 1)], t: [12, 19, 2] },
  sakelar: { kat: "aksi", kata: "toggle switch nyala mati aktifkan", d: [k(2.5, 6.5, 19, 11, 5.5), c(8, 12, 2.2)], t: [16.6, 12, 1.3] },
  jadwal: { kat: "status", kata: "kalender jam terjadwal otomatis calendar clock", d: ["M20.5 10V7.5A2.5 2.5 0 0 0 18 5H6a2.5 2.5 0 0 0-2.5 2.5v11A2.5 2.5 0 0 0 6 21h4", "M3.5 10h9", "M8 3v4", "M16 3v4", segel(16.8, 16.8, 4.7, 0.04), "M16.8 15v1.8l1.3.8"], t: [7.8, 14.4, 1.4] },
  "grafik-turun": { kat: "dasbor", kata: "chart line turun rugi penurunan", d: ["M3.5 5.5l5 5.5 4-3 6 6", "M3.5 20.5h17"], t: [20, 15.6, 1.8] },
  persen: { kat: "dasbor", kata: "percent potongan biaya diskon", d: ["M18 5.5 6 18.5", c(7.2, 7, 2.8), c(16.8, 17, 2.8)], t: [16.8, 17, 1.1] },
  tabungan: { kat: "dasbor", kata: "piggy bank celengan simpanan keuntungan", d: ["M4 12.5C4 9 7.3 6.5 11.5 6.5c1 0 2 .1 2.9.4L17.5 5v3.6c1 .8 1.7 1.7 2.1 2.9H21.5v4h-2.2c-.5.8-1.2 1.5-2 2V20.5h-3v-1.6c-1.6.3-3.6.3-5.2 0v1.6H6v-3.2c-1.3-1.2-2-2.8-2-4.8z", "M9.5 10c1.2-.4 2.5-.5 3.8-.2"], t: [16, 11.8, 1.2] },
  speedometer: { kat: "dasbor", kata: "gauge batas kecepatan limit rate performa", d: ["M5.8 19a9 9 0 1 1 12.4 0", "M12 13.5l4-4.6", "M6.5 13h.01", "M8.2 8.8h.01", "M17.5 13h.01"], t: [12, 13.5, 1.8] },
  "pengguna-aktif": { kat: "dasbor", kata: "user check disetujui terverifikasi", d: [c(10, 8, 3.8), "M3.5 20.5a6.5 6.5 0 0 1 11-4.7", "M14.5 18.2l2.2 2.2 4.3-4.8"] },
  lapisan: { kat: "data", kata: "layers tumpukan paket tingkat", d: ["M12 3.5 3.5 8 12 12.5 20.5 8z", "M3.5 12.2 12 16.7l8.5-4.5", "M3.5 16.3l6 3.2"], t: [12.6, 20.4, 1.5] },
  buku: { kat: "data", kata: "book dokumentasi panduan baca", d: ["M12 6.5C10 4.9 7.2 4.3 3.5 4.5v13.2c3.7-.2 6.5.5 8.5 2.1 2-1.6 4.8-2.3 8.5-2.1V4.5c-3.7-.2-6.5.4-8.5 2z", "M12 10.5v9.3", "M6.5 8.6c1 0 1.9.2 2.7.5", "M6.5 12.2c1 0 1.9.2 2.7.5"], t: [16.2, 10, 1.3] },
  "dokumen-kode": { kat: "data", kata: "file code berkas program sdk", d: ["M19 14.5V5a2 2 0 0 0-2-2H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h7.5z", "M19 14.5h-3.5a1.5 1.5 0 0 0-1.5 1.5v5", "M10 7.5 7.8 9.8 10 12", "M14 7.5l2.2 2.3L14 12"], t: [9, 16.6, 1.3] },
  "lembar-kerja": { kat: "data", kata: "spreadsheet excel csv tabel ekspor", d: ["M19 14.5V5a2 2 0 0 0-2-2H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h7.5z", "M19 14.5h-3.5a1.5 1.5 0 0 0-1.5 1.5v5", "M5 8h14", "M10.5 8v13", "M5 13h9"], t: [14.8, 10.6, 1.2] },
  "server-putus": { kat: "data", kata: "server crash mati gangguan down", d: ["M8.5 11h-3A2.5 2.5 0 0 1 3 8.5V6a2.5 2.5 0 0 1 2.5-2.5h13A2.5 2.5 0 0 1 21 6v2.5a2.5 2.5 0 0 1-2.5 2.5h-1", "M7.5 20.5h-2A2.5 2.5 0 0 1 3 18v-2.5A2.5 2.5 0 0 1 5.5 13", "M17 20.5h1.5A2.5 2.5 0 0 0 21 18v-2.5a2.5 2.5 0 0 0-2.5-2.5", "M13.5 7.5l-3 5h3.5l-3 5.5"], t: [7, 7.25, 1.3] },

  // ---------- Tambahan 1.20: toko dan pembayaran ----------
  hadiah: { kat: "toko", kata: "gift kado bonus promo", d: ["M4.5 11v8a2 2 0 0 0 2 2h11a2 2 0 0 0 2-2v-8", "M3 7h18v4H3z", "M12 11v10", "M12 7C9.3 7 7 6.1 7 4.5c0-1.9 3.6-2.2 5 2.5 1.4-4.7 5-4.4 5-2.5C17 6.1 14.7 7 12 7z"], t: [12, 7, 1.6] },
  kupon: { kat: "toko", kata: "voucher diskon coupon promo kode", d: ["M5 5.5h14a2 2 0 0 1 2 2V10a2 2 0 0 0 0 4v2.5a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V14a2 2 0 0 0 0-4V7.5a2 2 0 0 1 2-2z", "M9 15l6-6", "M14.8 14.8h.01"], t: [9.2, 9.2, 1.5] },
  tas: { kat: "toko", kata: "shopping bag belanja", d: ["M5.5 8h13l1 11.2a1.6 1.6 0 0 1-1.6 1.8H6.1a1.6 1.6 0 0 1-1.6-1.8z", "M8.5 11V6.5a3.5 3.5 0 0 1 7 0V11"], t: [12, 15.6, 1.6] },
  koin: { kat: "toko", kata: "coin poin reward uang receh", d: [c(9, 9, 6), "M16.04 9.09A6 6 0 1 1 9.09 16.04"], t: [9, 9, 1.8] },
  bank: { kat: "toko", kata: "transfer rekening gedung virtual account", d: ["M3 10l9-6 9 6z", "M5.5 13.5V17", "M10 13.5V17", "M14 13.5V17", "M18.5 13.5V17", "M3.5 20.5h17"], t: [12, 7.7, 1.2] },
  pengembalian: { kat: "toko", kata: "refund retur uang kembali", d: ["M5 3.5v17l2.3-1.6 2.4 1.6 2.3-1.6 2.3 1.6 2.4-1.6 2.3 1.6v-17z", "M9 11h4.2a2.4 2.4 0 0 1 0 4.8H11.5", "M11 8.4c-.4 1.1-1 2-2 2.6 1 .6 1.6 1.5 2 2.6"], t: [15, 7.4, 1.3] },
  langganan: { kat: "toko", kata: "subscription berulang perpanjang bulanan", d: [k(3.5, 5, 17, 16, 2.5), "M8 3v4", "M16 3v4", "M15 12.2a3.8 3.8 0 1 0 .6 3"], t: [15.5, 12, 1.5] },
  pindai: { kat: "toko", kata: "scan kamera bidik", d: ["M3.5 8.8A5.3 5.3 0 0 1 8.8 3.5", "M15.2 3.5a5.3 5.3 0 0 1 5.3 5.3", "M20.5 15.2a5.3 5.3 0 0 1-5.3 5.3", "M8.8 20.5a5.3 5.3 0 0 1-5.3-5.3", "M6 12h8"], t: [17.6, 12, 1.6] },
  barcode: { kat: "toko", kata: "kode batang sku produk", d: ["M4 5v14", "M8 5v14", "M12 5v9.5", "M16 5v14", "M20 5v14"], t: [12, 18.4, 1.5] },
  mahkota: { kat: "toko", kata: "crown premium vip", d: ["M4.5 19 3 8.5l5 3.5 4-7 4 7 5-3.5L19.5 19z"], t: [12, 15.2, 1.5] },

  // ---------- Tambahan 1.20: kampus dan acara ----------
  wisuda: { kat: "acara", kata: "graduation kampus mahasiswa toga kuliah", d: ["M12 4.5 2.5 9l9.5 4.5L21.5 9z", "M6.5 11.5V16c1.5 1.6 3.4 2.4 5.5 2.4s4-.8 5.5-2.4v-4.5", "M20.5 9.8v4.4"], t: [20.5, 17.2, 1.5] },
  "buku-terbuka": { kat: "acara", kata: "open book baca belajar materi", d: ["M12 7C9.8 5.2 6.8 4.6 3 4.8v13.4c3.8-.2 6.8.4 9 2.2 2.2-1.8 5.2-2.4 9-2.2V4.8c-3.8-.2-6.8.4-9 2.2z", "M12 11v9"], t: [12, 7.4, 1.5] },
  "papan-tulis": { kat: "acara", kata: "presentasi kelas presentation webinar", d: [k(3, 4, 18, 11.5, 2), "M8 21l4-5.5 4 5.5", "M7 8.5h6.5"], t: [16.3, 11.6, 1.4] },
  tugas: { kat: "acara", kata: "checklist to do clipboard pekerjaan", d: ["M9 4.5H7A2.5 2.5 0 0 0 4.5 7v11.5A2.5 2.5 0 0 0 7 21h10a2.5 2.5 0 0 0 2.5-2.5V7A2.5 2.5 0 0 0 17 4.5h-2", "M9 3h6v3.5H9z", "M8 11.8l1.3 1.3 2.4-2.7", "M8 16.8l1.3 1.3 2.4-2.7", "M14.8 16.8h1.2"], t: [15.4, 11.8, 1.4] },
  catatan: { kat: "acara", kata: "note sticky memo", d: ["M5.5 3.5h13a2 2 0 0 1 2 2V14l-6.5 6.5H5.5a2 2 0 0 1-2-2v-13a2 2 0 0 1 2-2z", "M14 20.5V16a2 2 0 0 1 2-2h4.5", "M8 8.5h8"], t: [8.6, 13, 1.5] },
  "kalender-tambah": { kat: "acara", kata: "add event buat acara", d: ["M20.5 11.5v-4A2.5 2.5 0 0 0 18 5H6a2.5 2.5 0 0 0-2.5 2.5v11A2.5 2.5 0 0 0 6 21h5", "M3.5 10h17", "M8 3v4", "M16 3v4", "M17.5 14.5v6.5", "M14.3 17.7h6.5"], t: [8, 14.5, 1.5] },
  "kalender-cek": { kat: "acara", kata: "terdaftar hadir confirmed", d: ["M20.5 11.5v-4A2.5 2.5 0 0 0 18 5H6a2.5 2.5 0 0 0-2.5 2.5v11A2.5 2.5 0 0 0 6 21h5", "M3.5 10h17", "M8 3v4", "M16 3v4", "M13.8 17.8l2.6 2.7 4.8-5.5"], t: [8, 14.5, 1.5] },
  kopi: { kat: "acara", kata: "coffee nongkrong kafe istirahat", d: ["M4 9.5h13v5.5a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5z", "M17 11h1a2.8 2.8 0 0 1 0 5.6h-1.3", "M8 3.2c-1 1.2 1 1.9 0 3.2"], t: [12.8, 4.9, 1.5] },
  piala: { kat: "acara", kata: "trophy juara menang lomba", d: ["M7.5 4h9v6a4.5 4.5 0 0 1-9 0z", "M7.5 5.5H4V7a4 4 0 0 0 3.8 4", "M16.5 5.5H20V7a4 4 0 0 1-3.8 4", "M12 14.5V18", "M8 20.5h8"], t: [12, 8.6, 1.5] },
  medali: { kat: "acara", kata: "medal penghargaan pencapaian badge", d: [segel(12, 15, 5.4, 0.09), "M9 9.2 5.8 3h4.4L12 6.8 13.8 3h4.4L15 9.2"], t: [12, 15, 1.7] },
  peta: { kat: "acara", kata: "map lokasi maps", d: ["M3.5 6.2 8.5 4l7 2.6 5-2.1v13.2l-5 2.3-7-2.6-5 2.2z", "M8.5 4v6", "M15.5 14v6"], t: [12, 12, 1.7] },
  rute: { kat: "acara", kata: "route jalan arah perjalanan", d: [c(6, 18, 2.5), "M8.5 18H15a3.5 3.5 0 0 0 0-7H9a3.5 3.5 0 0 1 0-7h5.5"], t: [18.4, 4.2, 2.2] },
  roket: { kat: "acara", kata: "rocket luncur launch mulai", d: ["M12 2.8c3.4 2.3 5 5.6 5 9.2v4H7v-4c0-3.6 1.6-6.9 5-9.2z", "M7 12.5 4 16v3l3-1.5", "M17 12.5l3 3.5v3l-3-1.5", "M10 19.5V21", "M14 19.5V21"], t: [12, 10, 1.8] },
  api: { kat: "acara", kata: "fire trending populer hangat streak", d: ["M12 3c.5 3.4 6 5.2 6 10.8a6 6 0 0 1-12 0c0-2.3 1-4 2.4-5.2.3 1.6 1 2.4 2 2.7C10 8.4 10.5 5.3 12 3z"], t: [12, 15.6, 1.7] },

  // ---------- Tambahan 1.20: obrolan dan panggilan ----------
  mikrofon: { kat: "komunikasi", kata: "mic rekam suara", d: [k(9, 2.8, 6, 11, 3), "M5.5 11.2a6.5 6.5 0 0 0 13 0"], t: [12, 20.6, 1.5] },
  "mikrofon-mati": { kat: "komunikasi", kata: "mic off mute bisu", d: ["M9 9v1.8a3 3 0 0 0 4.9 2.3", "M15 10V5.8a3 3 0 0 0-5.7-1.3", "M5.5 11.2a6.5 6.5 0 0 0 10.3 5.3", "M18.5 11.2c0 1-.2 1.9-.6 2.7", "M3.5 3.5l17 17"], t: [12, 20.6, 1.5] },
  video: { kat: "komunikasi", kata: "video call panggilan rapat meeting", d: [k(2.8, 5.5, 10.8, 13, 4), "M16.9 12 21.2 7.8v8.4z"], t: [8.2, 12, 1.7] },
  "video-mati": { kat: "komunikasi", kata: "video off kamera mati", d: ["M5.4 5.8a4 4 0 0 0-2.6 3.7v5a4 4 0 0 0 4 4h2.8a4 4 0 0 0 3.6-2.3", "M9.4 5.5a4 4 0 0 1 4.2 4v.6", "M16.9 12 21.2 7.8v8.4z", "M3.5 3.5l17 17"], t: [6.8, 12.4, 1.5] },
  "tutup-telepon": { kat: "komunikasi", kata: "hang up akhiri panggilan", d: ["M3 13.4C3 11.5 7 9 12 9s9 2.5 9 4.4V16l-5 .8-.8-3.2c-2-.6-4.4-.6-6.4 0L8 16.8 3 16z"] },
  balas: { kat: "komunikasi", kata: "reply jawab", d: ["M4 10.5h9a7 7 0 0 1 7 6.3", "M9.5 5C8.4 7.5 6.6 9.4 4 10.5c2.6 1.1 4.4 3 5.5 5.5"], t: [20, 19.8, 1.6] },
  teruskan: { kat: "komunikasi", kata: "forward kirim ulang", d: ["M20 10.5h-9a7 7 0 0 0-7 6.3", "M14.5 5c1.1 2.5 2.9 4.4 5.5 5.5-2.6 1.1-4.4 3-5.5 5.5"], t: [4, 19.8, 1.6] },
  sebut: { kat: "komunikasi", kata: "mention at tag orang", d: [c(12, 12, 4.2), "M16.2 12v1a2.4 2.4 0 0 0 4.8 0v-1A9 9 0 1 0 4.21 16.5"], t: [7.4, 19.6, 1.7] },
  tagar: { kat: "komunikasi", kata: "hashtag topik kanal channel", d: ["M10 4 8 20", "M17 4l-2 16", "M4.5 9.3h15.5", "M4 15h8.5"], t: [19, 15, 1.6] },
  sematkan: { kat: "komunikasi", kata: "pin tempel atas", d: ["M8.8 3.5h6.4l-.9 6.2 3.2 3v2.1H6.5v-2.1l3.2-3z", "M12 14.8v2.4"], t: [12, 20.3, 1.6] },
  senyum: { kat: "komunikasi", kata: "emoji smile ekspresi", d: [segel(12, 12, 8.8, 0.07), "M8 13.6a4.6 4.6 0 0 0 8 0", "M9 9.2v.7"], t: [15, 9.5, 1.4] },
  diskusi: { kat: "komunikasi", kata: "forum obrolan grup chat", d: ["M4.5 3.5h9A1.5 1.5 0 0 1 15 5v6a1.5 1.5 0 0 1-1.5 1.5H8l-3.5 3v-3A1.5 1.5 0 0 1 3 11V5a1.5 1.5 0 0 1 1.5-1.5z", "M18.8 8.5A2 2 0 0 1 21 10.5V16a2 2 0 0 1-2 2v3l-3.5-3h-3.3a2 2 0 0 1-1.7-1"], t: [9, 8, 1.5] },
  jempol: { kat: "komunikasi", kata: "like thumbs up setuju bagus", d: ["M7.8 11 11.8 3.5a2.4 2.4 0 0 1 2.4 2.9L13.5 9.5h4.9a2 2 0 0 1 2 2.4L19 18.7a2 2 0 0 1-2 1.6H7.8z", "M3.8 14.4v5.9"], t: [3.8, 11, 1.5] },
  "jempol-turun": { kat: "komunikasi", kata: "dislike thumbs down tidak setuju", d: ["M7.8 13 11.8 20.5a2.4 2.4 0 0 0 2.4-2.9L13.5 14.5h4.9a2 2 0 0 0 2-2.4L19 5.3a2 2 0 0 0-2-1.6H7.8z", "M3.8 9.6V3.7"], t: [3.8, 13, 1.5] },
  bendera: { kat: "status", kata: "flag laporkan report tandai", d: ["M5.5 21V4c4-2 7.5 2 13.5 0v10c-6 2-9.5-2-13.5 0"], t: [12.2, 9, 1.6] },
  "lonceng-mati": { kat: "status", kata: "bell off bisukan notifikasi", d: ["M6.1 9.8A6 6 0 0 0 6 11v5.5l-1.5 2h11.3", "M8.6 6.1A6 6 0 0 1 18 11v3.2", "M3.5 3.5l17 17"], t: [12, 21, 1.4] },

  // ---------- Tambahan 1.20: menulis dan menyunting ----------
  urungkan: { kat: "aksi", kata: "undo batalkan kembali", d: ["M4 8.8h11a5.2 5.2 0 0 1 0 10.4", "M8.5 4.3C7.6 6.4 6.1 7.9 4 8.8c2.1.9 3.6 2.4 4.5 4.5"], t: [11.2, 19.2, 1.6] },
  ulangi: { kat: "aksi", kata: "redo maju lagi", d: ["M20 8.8H9a5.2 5.2 0 0 0 0 10.4", "M15.5 4.3c.9 2.1 2.4 3.6 4.5 4.5-2.1.9-3.6 2.4-4.5 4.5"], t: [12.8, 19.2, 1.6] },
  gunting: { kat: "aksi", kata: "cut potong scissors", d: [c(6.3, 18, 2.7), c(17.7, 18, 2.7), "M7.9 15.8 17 3.5", "M16.1 15.8 7 3.5"], t: [12, 10.3, 1.3] },
  tempel: { kat: "aksi", kata: "paste clipboard salinan", d: ["M9 4.5H7A2.5 2.5 0 0 0 4.5 7v11.5A2.5 2.5 0 0 0 7 21h10a2.5 2.5 0 0 0 2.5-2.5V7A2.5 2.5 0 0 0 17 4.5h-2", "M9 3h6v3.5H9z", "M12 12.5v5", "M8.8 14.4c1.4.6 2.5 1.6 3.2 3.1.7-1.5 1.8-2.5 3.2-3.1"], t: [12, 10.2, 1.3] },
  potong: { kat: "aksi", kata: "crop gambar foto", d: ["M7 2.8V15a2 2 0 0 0 2 2h12.2", "M2.8 7H7", "M11 7h4a2 2 0 0 1 2 2v4", "M17 17v4.2"], t: [12, 12, 1.6] },
  "garis-bawah": { kat: "aksi", kata: "underline editor", d: ["M7 4v7a5 5 0 0 0 10 0V4", "M5 20.5h10"], t: [18.8, 20.5, 1.5] },
  judul: { kat: "aksi", kata: "heading huruf besar editor", d: ["M5.5 4.5v15", "M15.5 4.5v15", "M5.5 12h10"], t: [20, 18.2, 1.7] },
  "rata-kiri": { kat: "aksi", kata: "align left editor", d: ["M4 5h16", "M4 9.7h9", "M4 14.3h14", "M4 19h6"], t: [13.8, 19, 1.5] },
  "rata-tengah": { kat: "aksi", kata: "align center editor", d: ["M4 5h16", "M8 9.7h8", "M5.5 14.3h13"], t: [12, 19, 1.6] },
  "rata-kanan": { kat: "aksi", kata: "align right editor", d: ["M4 5h16", "M11 9.7h9", "M6 14.3h14", "M14 19h6"], t: [10.2, 19, 1.5] },
  tabel: { kat: "aksi", kata: "table kolom baris editor", d: [k(3.5, 4.5, 17, 15.5, 2.5), "M3.5 9.7h17", "M9.5 9.7V20", "M13 14.8h4"], t: [6.5, 14.8, 1.2] },
  "dokumen-tambah": { kat: "aksi", kata: "new file berkas baru", d: ["M19 11.5v-3L13.5 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h4.5", "M13.5 3v5.5H19", "M17.5 15v6", "M14.5 18h6"], t: [9, 13, 1.5] },
  "folder-tambah": { kat: "aksi", kata: "new folder baru", d: ["M21 12V9.7a2 2 0 0 0-2-2h-5.8C10.6 7.7 10.6 5 8 5H5a2 2 0 0 0-2 2v11a2 2 0 0 0 2 2h7", "M18 15.5V21", "M15.2 18.2h5.6"], t: [7.4, 12.4, 1.5] },

  // ---------- Tambahan 1.20: perangkat dan jendela desktop ----------
  laptop: { kat: "perangkat", kata: "notebook komputer jinjing", d: [k(4.5, 4.5, 15, 10.5, 2), "M2.8 19h13"], t: [19.4, 19, 1.7] },
  tablet: { kat: "perangkat", kata: "ipad tab layar sentuh", d: [k(4.5, 2.8, 15, 18.4, 2.5), "M10 6.2h4"], t: [12, 17.6, 1.5] },
  "jam-tangan": { kat: "perangkat", kata: "smartwatch watch", d: [c(12, 12, 5.8), "M8.8 7.2 9.5 2.8h5l.7 4.4", "M8.8 16.8l.7 4.4h5l.7-4.4", "M12 9.4V12"], t: [13.6, 13.2, 1.2] },
  tv: { kat: "perangkat", kata: "televisi smart tv", d: [k(3, 7.5, 18, 12.5, 2.5), "M8 3.2l4 4.3 4-4.3", "M7 16h6"], t: [17, 16, 1.5] },
  "papan-ketik": { kat: "perangkat", kata: "keyboard pintasan shortcut", d: [k(2.8, 6, 18.4, 12, 2.5), "M6.8 10.2h.01", "M10.3 10.2h.01", "M13.8 10.2h.01", "M8.5 14.2h7"], t: [17.3, 10.2, 1.3] },
  tetikus: { kat: "perangkat", kata: "mouse klik", d: [k(6, 3, 12, 18, 6), "M6 11.5h12"], t: [12, 7.3, 1.5] },
  "pelantang-kepala": { kat: "perangkat", kata: "headphone headset dukungan musik", d: ["M3.8 15.5v-3.2a8.2 8.2 0 0 1 16.4 0v3.2", k(2.8, 14, 4.4, 6.5, 1.8), "M18.2 14h1.2a1.8 1.8 0 0 1 1.8 1.8v1.7a3 3 0 0 1-3 3h-2.4", "M16.8 14v3.5"], t: [13, 20.5, 1.5] },
  baterai: { kat: "perangkat", kata: "battery daya", d: [k(2.8, 7.5, 15, 9, 2.5), "M6.5 11v2", "M10 11v2"], t: [20.8, 12, 1.5] },
  "baterai-isi": { kat: "perangkat", kata: "charging isi daya", d: ["M7 7.5H5.3A2.5 2.5 0 0 0 2.8 10v4a2.5 2.5 0 0 0 2.5 2.5h.9", "M13.6 7.5h1.7a2.5 2.5 0 0 1 2.5 2.5v4a2.5 2.5 0 0 1-2.5 2.5h-2.2", "M10.8 7 7.6 12.2h4.8L9.2 17.4"], t: [20.8, 12, 1.5] },
  jendela: { kat: "perangkat", kata: "window aplikasi desktop", d: [k(3, 4, 18, 16, 2.5), "M3 9.2h18", "M10 6.6h7.5"], t: [6.6, 6.6, 1.1] },
  "jendela-kecilkan": { kat: "perangkat", kata: "minimize window", d: ["M5 17h9.5"], t: [18.6, 17, 1.6] },
  "jendela-besarkan": { kat: "perangkat", kata: "maximize window", d: ["M5 11.5V7a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2h-4.5"], t: [7.2, 16.8, 2] },
  "jendela-pulihkan": { kat: "perangkat", kata: "restore window", d: [k(4, 9, 11, 11, 2.2), "M9 5.2A2.2 2.2 0 0 1 10.8 4h7A2.2 2.2 0 0 1 20 6.2v7a2.2 2.2 0 0 1-1.2 1.9"], t: [9.5, 14.5, 1.6] },
  "bilah-samping": { kat: "perangkat", kata: "sidebar panel menu", d: [k(3, 4, 18, 16, 2.5), "M10 4v16", "M14 9h3.5", "M14 13h2"], t: [6.5, 9, 1.2] },
  "keluar-layar-penuh": { kat: "perangkat", kata: "exit fullscreen kecilkan", d: ["M9.5 4v3.5a2 2 0 0 1-2 2H4", "M14.5 4v3.5a2 2 0 0 0 2 2H20", "M20 14.5h-3.5a2 2 0 0 0-2 2V20", "M4 14.5h3.5a2 2 0 0 1 2 2V20"], t: [12, 12, 1.4] },
  pasang: { kat: "perangkat", kata: "install aplikasi apk pwa", d: ["M17.5 8.5V5a2.2 2.2 0 0 0-2.2-2.2H7.2A2.2 2.2 0 0 0 5 5v14a2.2 2.2 0 0 0 2.2 2.2h8.1a2.2 2.2 0 0 0 2.2-2.2v-.5", "M17.5 13.5H11", "M14.2 10c-.7 1.6-1.8 2.8-3.4 3.5 1.6.7 2.7 1.9 3.4 3.5"], t: [20.8, 13.5, 1.5] },

  // ---------- Tambahan 1.20: media ----------
  "lewati-maju": { kat: "tema", kata: "skip next lagu berikutnya", d: ["M5 5.5v13l9-6.5z", "M18.5 5.5v9"], t: [18.5, 18, 1.6] },
  "lewati-mundur": { kat: "tema", kata: "skip previous lagu sebelumnya", d: ["M19 5.5v13L10 12z", "M5.5 5.5v9"], t: [5.5, 18, 1.6] },
  acak: { kat: "tema", kata: "shuffle random", d: ["M3.5 7H6c5 0 5.5 10 11 10h3", "M3.5 17H6c1.6 0 2.7-1 3.6-2.4", "M17.3 4c.7 1.4 1.8 2.4 3.2 3-1.4.6-2.5 1.6-3.2 3", "M17.3 14c.7 1.4 1.8 2.4 3.2 3-1.4.6-2.5 1.6-3.2 3"], t: [15, 8, 1.6] },
  "putar-ulang": { kat: "tema", kata: "repeat loop ulang lagu", d: ["M4 12.5V10a4 4 0 0 1 4-4h11.5", "M16.2 2.8c.7 1.5 1.8 2.6 3.3 3.2-1.5.6-2.6 1.7-3.3 3.2", "M20 11.5V14a4 4 0 0 1-4 4H4.5", "M7.8 14.8C7.1 16.3 6 17.4 4.5 18c1.5.6 2.6 1.7 3.3 3.2"], t: [12, 12, 1.6] },
  galeri: { kat: "tema", kata: "gallery album foto", d: [k(3, 7, 14, 13.5, 2.5), "M7.5 3.5H18a3 3 0 0 1 3 3v9.5", "M3.5 17.5l3.8-3.8 3 3 1.7-1.7 4 4"], t: [12.6, 11, 1.4] },
  musik: { kat: "tema", kata: "music lagu audio nada", d: ["M9 17.5V5.5l10-2v12", c(6.5, 17.5, 2.5)], t: [16.8, 15.7, 2.6] },
  "palet-warna": { kat: "tema", kata: "palette warna desain color", d: ["M12 3a9 9 0 1 0 0 18c1.6 0 2.2-1 1.8-2.2-.5-1.6.4-2.8 2.2-2.8h2a3.3 3.3 0 0 0 3-3.4C21 7 17 3 12 3z", "M8.6 8.6h.01", "M7.4 13.2h.01"], t: [14.6, 8, 1.6] },
  kuas: { kat: "tema", kata: "brush lukis desain", d: ["M20 4c-5 2-9 5.4-11 9.5l2.5 2.5C15.6 14 18.6 9.5 20 4z", "M8.5 14.5c-2.4-.2-3.7 1.2-3.8 3-.1 1.4-.6 2.3-1.7 3 3.6.8 7.4-.2 7.5-3.8"], t: [16.6, 18.6, 1.6] },

  // ---------- Tambahan 1.20: developer dan keamanan ----------
  cabang: { kat: "data", kata: "git branch versi kode", d: [c(6.5, 5.5, 2.3), c(6.5, 18.5, 2.3), "M6.5 7.8v8.4", "M17.5 10c0 3.4-3 4.2-6.5 4.5-2.6.2-4.5.8-4.5 1.7"], t: [17.5, 6.4, 2.5] },
  gabung: { kat: "data", kata: "git merge pull request", d: [c(6.5, 5.5, 2.3), c(6.5, 18.5, 2.3), "M6.5 7.8v8.4", "M6.5 8c.6 4.3 3.8 6.5 8 6.5"], t: [17.8, 14.5, 2.5] },
  kutu: { kat: "data", kata: "bug error masalah debug", d: ["M8 9.5h8v5a4 4 0 0 1-8 0z", "M9 9.5V8a3 3 0 0 1 6 0v1.5", "M3.8 7.5 8 10.4", "M20.2 7.5 16 10.4", "M3.2 14.5H8", "M20.8 14.5H16", "M4.5 21l4.2-3.6", "M19.5 21l-4.2-3.6"], t: [12, 13.6, 1.4] },
  webhook: { kat: "data", kata: "hook integrasi callback api", d: [c(12, 6, 2.7), c(5.7, 17.5, 2.7), "M10.6 8.4 7 15.1", "M13.4 8.4l3.2 6", "M8.4 17.5h6.6"], t: [18.3, 17.5, 2.7] },
  "sidik-jari": { kat: "data", kata: "fingerprint biometrik", d: ["M4 15.5c.4-1.2.5-2.3.5-3.5a7.5 7.5 0 0 1 13.2-4.9", "M19.4 10.7c.2 2 .1 3.9-.2 5.8", "M7.2 19c.6-2.2.8-4.5.8-7a4 4 0 0 1 8 0c0 2.8-.3 5.5-1.1 8", "M12 15c-.1 2-.4 4-1.1 6"], t: [12, 11.8, 1.4] },
  wajah: { kat: "data", kata: "face id biometrik verifikasi muka", d: ["M3.5 8.8A5.3 5.3 0 0 1 8.8 3.5", "M15.2 3.5a5.3 5.3 0 0 1 5.3 5.3", "M20.5 15.2a5.3 5.3 0 0 1-5.3 5.3", "M8.8 20.5a5.3 5.3 0 0 1-5.3-5.3", "M9 9.6v1.2", "M8.6 14.6c2 1.9 4.8 1.9 6.8 0"], t: [15, 10.2, 1.4] },

  // ---------- Tambahan 1.21: cuaca dan alam ----------
  hujan: { kat: "alam", kata: "rain cuaca basah", d: [awan(14.5, .8, "tutup"), "M8 18v2.5", "M16 18v2.5"], t: [12, 19.2, 1.6] },
  berawan: { kat: "alam", kata: "cloudy cerah mendung cuaca", d: [awan(20, .78, "tutup", 11), "M12.6 5.3a4.4 4.4 0 0 1 7.3 4.3"], t: [20.9, 3.9, 1.4] },
  badai: { kat: "alam", kata: "storm petir hujan cuaca", d: ["M7.5 15a4.2 4.2 0 0 1-.6-8.4 5.5 5.5 0 0 1 10.6 1.1 3.7 3.7 0 0 1 0 7.3", "M12.8 11.5 10 16h4l-2.6 4.8"], t: [17.4, 19.2, 1.6] },
  salju: { kat: "alam", kata: "snow dingin beku es", d: ["M12 3v18", "M4.2 7.5l15.6 9", "M19.8 7.5l-15.6 9", "M9.3 4 12 6.4 14.7 4", "M9.3 20l2.7-2.4 2.7 2.4"], t: [12, 12, 2.1] },
  angin: { kat: "alam", kata: "wind cuaca udara", d: ["M3 9h10.5a2.8 2.8 0 1 0-2.7-3.6", "M3 13.5h14.5a2.8 2.8 0 1 1-2.7 3.6", "M3 18h5"], t: [11.2, 18, 1.5] },
  suhu: { kat: "alam", kata: "temperature termometer panas", d: ["M7.5 13.5V6a2.5 2.5 0 0 1 5 0v7.5a4.5 4.5 0 1 1-5 0z", "M17 6h3.5", "M17 10h2"], t: [10, 17.2, 1.8] },
  payung: { kat: "alam", kata: "umbrella hujan lindung asuransi", d: ["M3 12.5a9 9 0 0 1 18 0z", "M12 12.5v6a2.3 2.3 0 0 1-4.6 0"], t: [12, 8.6, 1.5] },
  daun: { kat: "alam", kata: "leaf alam ramah lingkungan eco", d: ["M5.2 18.5c-1.7-7.8 2.8-13.5 14.8-14 .5 10.5-5 16-12.5 14", "M4 21c1.5-4.5 4.5-8 9-10"], t: [15.8, 8.6, 1.4] },
  tetes: { kat: "alam", kata: "drop air cair", d: ["M12 3c3.6 4.2 6 7.4 6 11a6 6 0 0 1-12 0c0-3.6 2.4-6.8 6-11z", "M12 17a3 3 0 0 0 2.6-2"], t: [10, 13.4, 1.4] },

  // ---------- Tambahan 1.21: makanan dan kesehatan ----------
  makan: { kat: "sehat", kata: "restaurant restoran sendok garpu food", d: ["M7.5 12v9", "M4.5 3v5a3.6 3.6 0 0 0 6 0V3", "M17.5 21V3c-2.6 1.5-3.7 5-3.7 9.5h3.7"], t: [7.5, 4.4, 1.4] },
  gelas: { kat: "sehat", kata: "drink minum jus es", d: ["M6 7h12l-1.4 12.2a2 2 0 0 1-2 1.8H9.4a2 2 0 0 1-2-1.8z", "M12 7l1.5-4H17"], t: [12, 14, 1.6] },
  kue: { kat: "sehat", kata: "cake ulang tahun birthday", d: ["M4 20.5V13a2.5 2.5 0 0 1 2.5-2.5h11A2.5 2.5 0 0 1 20 13v7.5z", "M12 10.5V7.2", "M4 15.6c2 1.6 3.4-1 5.3 0s3.4 1 5.4 0 3.3-1.6 5.3 0"], t: [12, 4.3, 1.6] },
  obat: { kat: "sehat", kata: "pill medicine kapsul farmasi", d: ["M5 12.5 12.5 5a4.6 4.6 0 0 1 6.5 6.5L11.5 19A4.6 4.6 0 0 1 5 12.5z", "M8.7 8.8l6.5 6.5"], t: [14.8, 9.2, 1.3] },
  detak: { kat: "sehat", kata: "health jantung kesehatan heart rate", d: ["M13 19.8l-1 .7C7 17 3 13.6 3 9.2A4.7 4.7 0 0 1 12 7a4.7 4.7 0 0 1 9 2.2c0 1.4-.4 2.7-1.1 3.9", "M6.5 12.5H10l1.5-2.6 2.2 4.6 1-2h1.6"], t: [17, 17.6, 1.6] },
  olahraga: { kat: "sehat", kata: "gym dumbbell fitness barbel", d: ["M9 12h6", k(5, 6, 4, 12, 1.6), k(15, 6, 4, 12, 1.6), "M2.4 10.5v3", "M21.6 10.5v3"] },
  bola: { kat: "sehat", kata: "football soccer sepak bola", d: [segel(12, 12, 8.8, 0.05), "M12 8l3.8 2.8-1.4 4.4H9.6l-1.4-4.4z", "M12 8V4", "M15.8 10.8l3.8-1.2", "M14.4 15.2l2.3 3.2", "M9.6 15.2l-2.3 3.2", "M8.2 10.8 4.4 9.6"], t: [12, 12, 1.2] },

  // ---------- Tambahan 1.21: tempat dan perjalanan ----------
  mobil: { kat: "tempat", kata: "car kendaraan antar", d: ["M4 17.5v-5.3l2.2-5A2 2 0 0 1 8 6h8a2 2 0 0 1 1.8 1.2l2.2 5v5.3z", "M4 12h16", "M6.8 17.5V20", "M17.2 17.5V20", "M8 14.8h.01"], t: [16, 14.8, 1.2] },
  bus: { kat: "tempat", kata: "transportasi umum angkutan", d: [k(4.5, 3.5, 15, 14.5, 2.5), "M4.5 11.5h15", "M7.5 18v2.5", "M16.5 18v2.5", "M8.2 14.8h.01"], t: [15.8, 14.8, 1.3] },
  kereta: { kat: "tempat", kata: "train krl commuter mrt", d: ["M7.5 3.5h9A2.5 2.5 0 0 1 19 6v8.5a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V6a2.5 2.5 0 0 1 2.5-2.5z", "M5 10.5h14", "M8.5 17.5 6 21", "M15.5 17.5 18 21"], t: [12, 14, 1.5] },
  pesawat: { kat: "tempat", kata: "plane flight terbang travel", d: ["M12 2.8c1.2 0 1.8 1.3 1.8 2.8v3.6l7 4.3v2.2l-7-2v3.6l2.2 1.7v1.8L12 19.8l-4 1V19l2.2-1.7v-3.6l-7 2v-2.2l7-4.3V5.6c0-1.5.6-2.8 1.8-2.8z"], t: [12, 7.2, 1.1] },
  sepeda: { kat: "tempat", kata: "bike bicycle gowes", d: [c(6, 16, 3.6), c(18, 16, 3.6), "M6 16l3.8-6.8h5.4L18 16", "M9.8 9.2l3 6.8H6", "M8.2 6h3", "M15.2 9.2 14 5.5h2.6"], t: [18, 16, 1.4] },
  parkir: { kat: "tempat", kata: "parking tempat parkir", d: [k(3.5, 3.5, 17, 17, 4.5), "M9.5 16.5v-9h3.3a3 3 0 0 1 0 6H9.5"], t: [15.6, 16.2, 1.3] },
  gedung: { kat: "tempat", kata: "building kantor perusahaan office", d: ["M5 21V5a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v16", "M15 10h3a2 2 0 0 1 2 2v9", "M3 21h18", "M8.5 7.5h3", "M8.5 11.5h3"], t: [10, 16.3, 1.6] },
  sekolah: { kat: "tempat", kata: "school kampus universitas", d: ["M4 21v-9l8-5 8 5v9z", "M12 7V3h4", "M10 21v-4h4v4"], t: [12, 12.6, 1.5] },
  masjid: { kat: "tempat", kata: "mosque ibadah salat musala", d: ["M5 21v-7h14v7z", "M6.5 14c0-3.5 3-4.5 5.5-7 2.5 2.5 5.5 3.5 5.5 7", "M10 21v-1.6a2 2 0 0 1 4 0V21"], t: [12, 3.9, 1.6] },
  kasur: { kat: "tempat", kata: "bed hotel kos tidur penginapan", d: ["M3 19.5v-6A2.5 2.5 0 0 1 5.5 11h13a2.5 2.5 0 0 1 2.5 2.5v6", "M3 16h18", "M5.5 11V7a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v4"], t: [12, 8.2, 1.5] },
  pintu: { kat: "tempat", kata: "door masuk ruangan", d: ["M13.5 21 6 18.6V5.9L13.5 3z", "M13.5 5H17a1.5 1.5 0 0 1 1.5 1.5V21", "M13.5 21h7.5", "M3 18.6h3"], t: [10.3, 12, 1.3] },

  // ---------- Tambahan 1.21: orang dan ekspresi ----------
  "pengguna-hapus": { kat: "komunikasi", kata: "remove user keluarkan anggota", d: [c(9.5, 7.5, 3.8), "M3 20a6.6 6.6 0 0 1 12.6-2.6", "M15.5 11.5H21"], t: [19, 19, 1.6] },
  "kartu-identitas": { kat: "komunikasi", kata: "id card ktp ktm kyc", d: [k(3, 5, 18, 14, 2.5), c(8.6, 10.3, 1.8), "M5.9 15.8a2.9 2.9 0 0 1 5.4 0", "M14.5 10H18"], t: [15.2, 14.2, 1.4] },
  penyamaran: { kat: "komunikasi", kata: "incognito anonim rahasia privat", d: ["M3 11.5h18", "M6.5 11.5 7.8 5.6c.3-1.1 1.1-1.6 2.2-1.3l2 .6 2-.6c1.1-.3 1.9.2 2.2 1.3l1.3 5.9", c(7.3, 17.2, 2.7), c(16.7, 17.2, 2.7), "M10 16.7c1.2-.7 2.8-.7 4 0"], t: [16.7, 17.2, 1.2] },
  kontak: { kat: "komunikasi", kata: "contacts buku alamat", d: [k(5, 3, 15, 18, 2.5), c(12.5, 9.3, 2.3), "M8.8 16a3.9 3.9 0 0 1 7.4 0", "M3 8h3", "M3 16h3"] },
  "surat-terbuka": { kat: "komunikasi", kata: "email dibuka newsletter", d: ["M3.5 10 12 3.5l8.5 6.5V18a2 2 0 0 1-2 2h-13a2 2 0 0 1-2-2z", "M3.5 10.8 12 16l8.5-5.2"], t: [12, 10.2, 1.7] },
  koran: { kat: "komunikasi", kata: "news berita kabar artikel", d: ["M4 5.5A1.5 1.5 0 0 1 5.5 4h10A1.5 1.5 0 0 1 17 5.5V18a2 2 0 0 0 2 2H6a2 2 0 0 1-2-2z", "M17 9.5h3.5v9a1.5 1.5 0 0 1-1.5 1.5", "M7.5 8h6", "M7.5 16h6"], t: [8.7, 12, 1.5] },
  sedih: { kat: "komunikasi", kata: "sad emoji kecewa", d: [segel(12, 12, 8.8, 0.07), "M8 16a4.6 4.6 0 0 1 8 0", "M9 9.2v.7"], t: [15, 9.5, 1.4] },
  datar: { kat: "komunikasi", kata: "neutral emoji biasa saja", d: [segel(12, 12, 8.8, 0.07), "M8.5 15h7", "M9 9.2v.7"], t: [15, 9.5, 1.4] },
  kaget: { kat: "komunikasi", kata: "surprised emoji wow", d: [segel(12, 12, 8.8, 0.07), c(12, 15.2, 1.6), "M9 9v.7"], t: [15, 9.3, 1.4] },
  marah: { kat: "komunikasi", kata: "angry emoji kesal", d: [segel(12, 12, 8.8, 0.07), "M8 16a4.6 4.6 0 0 1 8 0", "M7.6 8.8l2.6 1.4", "M16.4 8.8l-2.6 1.4"] },
  tertawa: { kat: "komunikasi", kata: "laugh emoji lucu ngakak", d: [segel(12, 12, 8.8, 0.07), "M7.6 13h8.8a4.4 4.4 0 0 1-8.8 0z", "M7.8 9.9c.5-1 1.7-1 2.2 0"], t: [15, 9.4, 1.4] },

  // ---------- Tambahan 1.21: panah ----------
  "naik-kanan": { kat: "navigasi", kata: "arrow up right diagonal", d: ["M7.8 16.2 17 7", "M9 6.2c2.9.9 5.5 1.1 8 .8-.3 2.5-.1 5.1.8 8"], t: [5.3, 18.7, 1.6] },
  "naik-kiri": { kat: "navigasi", kata: "arrow up left diagonal", d: ["M16.2 16.2 7 7", "M15 6.2c-2.9.9-5.5 1.1-8 .8.3 2.5.1 5.1-.8 8"], t: [18.7, 18.7, 1.6] },
  "turun-kanan": { kat: "navigasi", kata: "arrow down right diagonal", d: ["M7.8 7.8 17 17", "M17.8 9c-.9 2.9-1.1 5.5-.8 8-2.5-.3-5.1-.1-8 .8"], t: [5.3, 5.3, 1.6] },
  "turun-kiri": { kat: "navigasi", kata: "arrow down left diagonal", d: ["M16.2 7.8 7 17", "M6.2 9c.9 2.9 1.1 5.5.8 8 2.5-.3 5.1-.1 8 .8"], t: [18.7, 5.3, 1.6] },
  "belok-kanan": { kat: "navigasi", kata: "turn right arah rute", d: ["M5.5 17.5V13a4 4 0 0 1 4-4H19", "M14 4.2c1 2.1 2.7 3.8 5 4.8-2.3 1-4 2.7-5 4.8"], t: [5.5, 20.3, 1.6] },
  "belok-kiri": { kat: "navigasi", kata: "turn left arah rute", d: ["M18.5 17.5V13a4 4 0 0 0-4-4H5", "M10 4.2C9 6.3 7.3 8 5 9c2.3 1 4 2.7 5 4.8"], t: [18.5, 20.3, 1.6] },
  pindah: { kat: "navigasi", kata: "move geser segala arah", d: ["M12 8V3.2", "M12 16v4.8", "M8 12H3.2", "M16 12h4.8", "M9.6 5.4 12 3l2.4 2.4", "M9.6 18.6 12 21l2.4-2.4", "M5.4 9.6 3 12l2.4 2.4", "M18.6 9.6 21 12l-2.4 2.4"], t: [12, 12, 1.8] },

  // ---------- Tambahan 1.21: berkas dan keuangan ----------
  zip: { kat: "data", kata: "archive kompres rar berkas", d: ["M13.5 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8.5z", "M13.5 3v5.5H19", "M9.6 3v1.6", "M8.2 7.8h2.8", "M8.2 11.2h2.8", "M9.6 11.2v3"], t: [9.6, 16.6, 1.8] },
  "dokumen-cek": { kat: "data", kata: "file disetujui verified berkas", d: ["M19 11.5v-3L13.5 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h4", "M13.5 3v5.5H19", "M14 18l2.4 2.5 4.6-5.2"], t: [9, 13, 1.5] },
  "dokumen-cari": { kat: "data", kata: "file search tinjau audit", d: ["M19 10.5v-2L13.5 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h3.5", "M13.5 3v5.5H19", c(16, 16.4, 2.8), "M18.2 18.6 20.6 21"], t: [9, 12.5, 1.5] },
  "folder-buka": { kat: "data", kata: "open folder direktori", d: ["M3.5 17V7a2 2 0 0 1 2-2H8c2.4 0 2.4 2.5 4.8 2.5H17a2 2 0 0 1 2 2V11", "M6.6 11h14.6l-2.3 7.6a2 2 0 0 1-1.9 1.4H4.6a1 1 0 0 1-1-1.3z"], t: [12.4, 15.5, 1.5] },
  kalkulator: { kat: "toko", kata: "calculator hitung", d: [k(5, 3, 14, 18, 2.5), "M8.7 7.5h6.6", "M8.7 12.4h.01", "M12 12.4h.01", "M15.3 12.4h.01", "M8.7 16.6h.01", "M12 16.6h.01"], t: [15.3, 16.6, 1.4] },
  setor: { kat: "toko", kata: "deposit isi saldo top up", d: ["M4 14.5V18a2.5 2.5 0 0 0 2.5 2.5h11A2.5 2.5 0 0 0 20 18v-3.5", "M12 9.5V16", "M8.5 12.5c1.5.7 2.7 1.9 3.5 3.5.8-1.6 2-2.8 3.5-3.5"], t: [12, 5.2, 2.2] },
  "tarik-dana": { kat: "toko", kata: "withdraw pencairan cairkan saldo", d: ["M4 14.5V18a2.5 2.5 0 0 0 2.5 2.5h11A2.5 2.5 0 0 0 20 18v-3.5", "M12 16.5V9", "M8.5 12.5C10 11.8 11.2 10.6 12 9c.8 1.6 2 2.8 3.5 3.5"], t: [12, 4.4, 2.2] },
  rupiah: { kat: "toko", kata: "idr rp mata uang harga", d: ["M4 17.5V5.5h3.8a3.3 3.3 0 0 1 0 6.6H4", "M7.6 12.1l3.2 5.4", "M14.5 20.8V10.5", "M14.5 14a3 3 0 1 1 6 0 3 3 0 0 1-6 0"] },
  timbangan: { kat: "toko", kata: "legal hukum adil syarat banding", d: ["M12 7.5v13", "M8 20.5h8", "M5.2 7.5h13.6", "M2.8 14a2.4 2.4 0 0 0 4.8 0L5.2 7.5z", "M16.4 14a2.4 2.4 0 0 0 4.8 0l-2.4-6.5z"], t: [12, 4.2, 1.6] },
  brankas: { kat: "toko", kata: "safe vault simpanan aman", d: [k(3.5, 4, 17, 15, 2.5), c(10.8, 11.5, 3.5), "M7 19v2", "M17 19v2", "M17 9.5v4"], t: [10.8, 11.5, 1.4] },
  podium: { kat: "acara", kata: "peringkat leaderboard ranking juara", d: ["M3.5 20.5V14H9v6.5", "M9 14V8.8h6v11.7", "M15 12.2h5.5v8.3", "M3.5 20.5h17"], t: [12, 4.9, 1.8] },

  // ---------- Tambahan 1.21: waktu dan status ----------
  "kotak-cek": { kat: "status", kata: "checkbox pilih selesai", d: ["M20.5 12.5v4a4 4 0 0 1-4 4h-9a4 4 0 0 1-4-4v-9a4 4 0 0 1 4-4H14", "M8 11.2l3.8 3.8 8.7-9.5"], t: [17.2, 4.2, 1.4] },
  "jam-pasir": { kat: "status", kata: "hourglass menunggu tunggu", d: ["M6 3.5h12", "M6 20.5h12", "M7.5 3.5v3C7.5 9.1 12 10.1 12 12s-4.5 2.9-4.5 5.5v3", "M16.5 3.5v3c0 2.6-4.5 3.6-4.5 5.5s4.5 2.9 4.5 5.5v3"], t: [12, 17.5, 1.5] },
  "penghitung-waktu": { kat: "status", kata: "stopwatch timer durasi", d: [c(12, 13.5, 7.3), "M9.5 2.8h5", "M12 13.5v-4"], t: [19, 5.4, 1.6] },
  alarm: { kat: "status", kata: "weker pengingat bangun reminder", d: [c(12, 13, 7), "M12 9.2V13", "M3.2 6.6 6 4", "M20.8 6.6 18 4"], t: [14.4, 14.4, 1.4] },
  "awan-unduh": { kat: "data", kata: "cloud download", d: [awan(15.5, .88, "buka"), "M12 10.5v7", "M8.8 14.4c1.4.6 2.5 1.6 3.2 3.1.7-1.5 1.8-2.5 3.2-3.1"], t: [12, 20.6, 1.4] },
  "awan-unggah": { kat: "data", kata: "cloud upload cadangan backup", d: [awan(15.5, .88, "buka"), "M12 17.5v-6.5", "M8.8 14.1c1.4-.6 2.5-1.6 3.2-3.1.7 1.5 1.8 2.5 3.2 3.1"], t: [12, 20.6, 1.4] },
  "awan-putus": { kat: "data", kata: "cloud off offline tidak sinkron", d: ["M15 19H7a4 4 0 0 1-1.5-7.7", "M9.6 7a4.1 4.1 0 0 1 7.5.9 3.4 3.4 0 0 1 2.5 4.2 3.7 3.7 0 0 1 1.1 3.4", "M3.5 3.5l17 17"], t: [9.3, 14.8, 1.4] },

  // ---------- Tambahan 1.21: desain dan antarmuka ----------
  kisi: { kat: "aksi", kata: "grid tampilan kotak", d: [k(3.5, 3.5, 7, 7, 2), k(13.5, 3.5, 7, 7, 2), k(3.5, 13.5, 7, 7, 2)], t: [17, 17, 3.2] },
  kolom: { kat: "aksi", kata: "columns kanban tata letak", d: [k(3.5, 4, 17, 16, 2.5), "M9.2 4v16", "M14.8 4v10"], t: [14.8, 17, 1.3] },
  klik: { kat: "aksi", kata: "cursor pointer tekan kursor", d: ["M9 9l3.9 11.5 2.2-5 5-2.3z", "M9 3v2", "M3 9h2", "M4.8 4.8l1.4 1.4"], t: [13.8, 4.8, 1.5] },
  tangan: { kat: "komunikasi", kata: "hand angkat tangan stop izin", d: ["M8 12.5V7a1.5 1.5 0 0 1 3 0v4", "M11 10.5V4.6a1.5 1.5 0 0 1 3 0v5.9", "M14 10.5V6.4a1.5 1.5 0 0 1 3 0V11", "M17 10.5V9a1.5 1.5 0 0 1 3 0v5.5a6.5 6.5 0 0 1-6.5 6.5h-.8c-2.4 0-3.9-1-5.2-3L4.3 14a1.6 1.6 0 0 1 2.6-1.8L8 13.6"], t: [13.4, 15.4, 1.5] },
  huruf: { kat: "aksi", kata: "font tipografi typeface teks", d: ["M3.5 18.5 8.8 5.5l5.3 13", "M5.5 14h6.6", c(18, 15.8, 2.7), "M20.7 13v5.5"], t: [18, 15.8, 1.1] },
  bahasa: { kat: "aksi", kata: "language translate terjemahan", d: ["M3.5 6h10", "M8.5 3.6V6", "M11.5 6c-.8 4-3.6 7-7.5 8.5", "M6 9.5c.8 1.7 2.2 3.1 4 4", "M12.5 20.5l4-9.5 4 9.5", "M13.8 17.5h5.4"], t: [18.8, 5.6, 1.7] },
  "tongkat-sihir": { kat: "aksi", kata: "magic wand otomatis ai rapikan", d: ["M4 20l9.6-9.6", "M16.8 2.8v1.4", "M21.2 7.2h-1.4", "M20 11l-.8-.8", "M12.8 3.4l.8.8"], t: [16.6, 7.4, 2] },
  penghapus: { kat: "aksi", kata: "eraser hapus desain", d: ["M8.5 20 3.8 15.3a1.8 1.8 0 0 1 0-2.6l8.6-8.6a1.8 1.8 0 0 1 2.6 0l5 5a1.8 1.8 0 0 1 0 2.6L11.7 20z", "M8.2 8.4l7.4 7.4", "M11.7 20h4.8"], t: [19.8, 20, 1.5] },
  pipet: { kat: "aksi", kata: "eyedropper color picker ambil warna", d: ["M12 7l5 5", "M13 8l-8 8-1 4 4-1 8-8", "M14.5 7.5l2-2.6a2.5 2.5 0 0 1 3.6 3.6l-2.6 2"], t: [19.6, 19.6, 1.6] },
  penggaris: { kat: "aksi", kata: "ruler ukur ukuran", d: [k(2.8, 7.5, 18.4, 9, 2), "M7 7.5V11", "M11 7.5v5", "M15 7.5V11"], t: [18, 13, 1.3] },

  // ---------- Tambahan 1.21: developer dan media ----------
  json: { kat: "data", kata: "braces kurung kurawal objek kode", d: ["M9 4H8a2.5 2.5 0 0 0-2.5 2.5v3A2.5 2.5 0 0 1 3 12a2.5 2.5 0 0 1 2.5 2.5v3A2.5 2.5 0 0 0 8 20h1", "M15 4h1a2.5 2.5 0 0 1 2.5 2.5v3A2.5 2.5 0 0 0 21 12a2.5 2.5 0 0 0-2.5 2.5v3A2.5 2.5 0 0 1 16 20h-1"], t: [12, 12, 1.8] },
  komit: { kat: "data", kata: "git commit riwayat versi", d: [segel(12, 12, 4.2, 0.07), "M2.8 12h4.4", "M16.8 12h4.4"], t: [12, 12, 1.5] },
  jaringan: { kat: "data", kata: "network topologi hierarki struktur", d: [k(9, 3, 6, 5.5, 1.5), k(3, 15.5, 6, 5.5, 1.5), "M12 8.5V12", "M6 15.5V14a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v.8"], t: [18, 18.2, 2.8] },
  wadah: { kat: "data", kata: "container docker kontainer", d: [k(3, 6, 18, 12, 2), "M7.5 9.8v4.4", "M12 9.8v4.4"], t: [16.5, 12, 1.5] },
  otomatis: { kat: "data", kata: "workflow automation alur kerja", d: [k(3, 3.5, 6.5, 6.5, 2), "M6.2 10v4.5a3 3 0 0 0 3 3h3.5", "M14.5 6.8h6", k(14, 14.2, 6.5, 6.5, 2)], t: [17.2, 17.4, 1.3] },
  rss: { kat: "data", kata: "feed langganan kabar blog", d: ["M4.5 4.5a15 15 0 0 1 15 15", "M4.5 11a8.5 8.5 0 0 1 8.5 8.5"], t: [6.4, 17.6, 2.2] },
  cookie: { kat: "data", kata: "kuki privasi persetujuan", d: ["M20.9 11.5A9 9 0 1 1 12.5 3.1a3.5 3.5 0 0 0 4 4.3 3.6 3.6 0 0 0 4.4 4.1z", "M8.5 10h.01", "M9.5 15.5h.01"], t: [14.6, 14.4, 1.6] },
  plugin: { kat: "data", kata: "puzzle ekstensi addon integrasi", d: ["M10 4.5a2 2 0 0 1 4 0V6h4a1.5 1.5 0 0 1 1.5 1.5V11H18a2.1 2.1 0 0 0 0 4.2h1.5v3.3A1.5 1.5 0 0 1 18 20H6a1.5 1.5 0 0 1-1.5-1.5v-11A1.5 1.5 0 0 1 6 6h4z"], t: [10.5, 13, 1.7] },
  "kata-sandi": { kat: "data", kata: "password pin kode otp", d: [k(2.8, 7, 18.4, 10, 3), "M7 12h.01", "M10.4 12h.01", "M17.2 10.2v3.6"], t: [13.8, 12, 1.3] },
  rekam: { kat: "tema", kata: "record rekaman", d: [segel(12, 12, 8.8, 0.07)], t: [12, 12, 3.6] },
  siaran: { kat: "tema", kata: "live broadcast streaming langsung podcast", d: ["M8.2 16a5.6 5.6 0 0 1 0-8", "M15.8 8a5.6 5.6 0 0 1 0 8", "M5 18.8a9.8 9.8 0 0 1 0-13.6", "M19 5.2a9.8 9.8 0 0 1 0 13.6"], t: [12, 12, 2.2] },
  film: { kat: "tema", kata: "movie bioskop video", d: [k(3, 4, 18, 16, 2.5), "M8 4v16", "M16 4v16", "M3 12h5", "M16 12h5"], t: [12, 12, 1.6] },
  takarir: { kat: "tema", kata: "subtitle caption teks", d: ["M5.5 4.5h13A2.5 2.5 0 0 1 21 7v8a2.5 2.5 0 0 1-2.5 2.5H14l-2 2.7-2-2.7H5.5A2.5 2.5 0 0 1 3 15V7a2.5 2.5 0 0 1 2.5-2.5z", "M7 13.3h5", "M15.5 13.3H17", "M7 9.2h2"], t: [13.2, 9.2, 1.4] },
  "gambar-dalam-gambar": { kat: "tema", kata: "picture in picture pip melayang", d: ["M21 9.5V7a2.5 2.5 0 0 0-2.5-2.5h-13A2.5 2.5 0 0 0 3 7v10a2.5 2.5 0 0 0 2.5 2.5H9", k(12.5, 13, 8.5, 6.5, 1.6)], t: [7.2, 8.8, 1.5] },
  permainan: { kat: "tema", kata: "game gamepad joystick main", d: ["M7.5 7h9a5 5 0 0 1 4.9 4.1l.6 4a2.6 2.6 0 0 1-4.6 2L15.5 15h-7l-1.9 2.1a2.6 2.6 0 0 1-4.6-2l.6-4A5 5 0 0 1 7.5 7z", "M8.5 9.5v3", "M7 11h3"], t: [15.8, 11, 1.5] },
  dadu: { kat: "tema", kata: "dice acak permainan undian", d: [k(4, 4, 16, 16, 3.5), "M8.4 8.4h.01", "M15.6 15.6h.01", "M8.4 15.6h.01", "M15.6 8.4h.01"], t: [12, 12, 1.6] },

  // ---------- Khas FUSIONIFY ----------
  segel: { kat: "khas", kata: "fusionify logo lencana badge", d: [segel(12, 12, 8.6, 0.1)], t: [12, 12, 2] },
  "titik-i": { kat: "khas", kata: "fusionify i huruf", d: ["M12 10.5v9"], t: [12, 5.2, 2.2] },
  fusi: { kat: "khas", kata: "fuse ideas gabung kolaborasi", d: [c(9, 12, 5.8), c(15, 12, 5.8)], t: [12, 12, 1.6] },
  stiker: { kat: "khas", kata: "sticker tempel lepas stiker hidup", d: ["M20.98 12.6A9 9 0 1 0 12.6 20.98C12.6 16.4 16.4 12.6 20.98 12.6z", "M20.98 12.6 12.6 20.98"], t: [8.8, 9.4, 1.7] },
  progres: { kat: "khas", kata: "build progress tangga naik tumbuh", d: ["M3.5 20.5h4.5V16h4.5v-4.5h4.5V7"], t: [17, 3.8, 1.8] },
  maskot: { kat: "khas", kata: "kepala karakter fusionify", d: [c(12, 13.5, 7.5), "M4.8 11.6c2.8 0 4.8-1.4 5.8-3.6 1 2.2 4 3.6 8.6 3.6", "M12 6c-.7-1.5-.1-2.8 1.4-3.3", "M9.4 14.4v1.2", "M14.6 14.4v1.2"], t: [15.2, 2.9, 1.3] },
};

/** Logo sosmed: diambil dari paket simple-icons (CC0). Merek dagang milik pemiliknya masing-masing. */
export const SOSMED = {
  instagram: "siInstagram", tiktok: "siTiktok", whatsapp: "siWhatsapp", telegram: "siTelegram", x: "siX",
  youtube: "siYoutube", linkedin: "siLinkedin", facebook: "siFacebook", threads: "siThreads",
  github: "siGithub", discord: "siDiscord", shopee: "siShopee", "google-play": "siGoogleplay",
};

export const KATEGORI = { navigasi: "Navigasi", aksi: "Aksi", status: "Status", komunikasi: "Komunikasi", dasbor: "Dasbor", toko: "Toko dan pembayaran", acara: "Kampus dan acara", perangkat: "Perangkat dan jendela", tempat: "Tempat dan perjalanan", sehat: "Makanan dan kesehatan", alam: "Cuaca dan alam", data: "Data dan teknis", tema: "Tema dan media", khas: "Khas FUSIONIFY", sosmed: "Media sosial" };
