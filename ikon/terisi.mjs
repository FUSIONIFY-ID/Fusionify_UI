// FUSIONIFY UI · ikon yang punya versi terisi ("-terisi"), untuk keadaan aktif atau terpilih.
// Bentuknya dihitung dari gambar garis di sumber.mjs oleh scripts/ikon-terisi.mjs, jadi kalau gambar garisnya berubah, isinya ikut.
// Setelah mengubah file ini jalankan: npm run build:ikon
//
// Kosong {} = dihitung otomatis. Kalau badannya tidak tertutup di gambar garis, tulis sendiri:
//   badan  : bentuk yang diisi
//   lubang : garis yang jadi lubang di dalam badan (bagian di luar badan tetap garis)
//   potong : garis yang memotong badan sampai ke tepinya, tanpa sisa garis di luar
//   buka   : bentuk yang dibuka seluruhnya (pintu, lensa)
//   luar   : garis biasa yang menempel di badan
//   tempel : tanda yang ditempel di atas badan dengan celah di sekelilingnya (tambah, cek, coret). Bentuk tertutup ikut diisi.
//   akhir  : garis yang dilubangi paling akhir, di atas tempel
//   t      : titik i khusus versi isi; null = tanpa titik
import { IKON, awan, c, k, segel } from "./sumber.mjs";

const g = (nama, ...i) => i.map((x) => IKON[nama].d[x]);
const KALENDER = k(3.5, 5, 17, 16, 2.5);
const DOKUMEN = "M7 3h6.5L19 8.5V19a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z";
const AWAN = awan(15.5, 0.88, "tutup");
const LONCENG = "M6 16.5V11a6 6 0 0 1 12 0v5.5l1.5 2h-15z";
const CORET = "M3.5 3.5l17 17";
const orang = (nama, bahu, ...lain) => ({ badan: [IKON[nama].d[0], IKON[nama].d[1] + bahu], tempel: g(nama, ...lain) });

const OTOMATIS = `perbesar perkecil cari jelajah edit salin simpan arsip filter setelan berhasil info peringatan galat bantuan
kunci buka-kunci lihat jam kalender bintang suka email pesan kirim lokasi dasbor grafik-donat kartu uang struk paket truk tiket label
laporan folder dokumen gambar server kunci-api perisai akun-aman vpn vpn-aktif vpn-menyambung vpn-putus 
lokasi-server sakelar-darurat bot ide terang gelap suara senyap putar kamera awas larang bulat berhenti kerja target pengumuman kotak-masuk
ponsel layar terminal prosesor memori penyimpanan petir cetak kilau sakelar tabungan lapisan buku dokumen-kode lembar-kerja hadiah kupon tas
koin pengembalian langganan mahkota wisuda buku-terbuka papan-tulis catatan kopi piala medali peta roket api mikrofon video tutup-telepon
sematkan senyum diskusi jempol jempol-turun tabel laptop tablet jam-tangan tv papan-ketik tetikus baterai jendela
jendela-pulihkan bilah-samping lewati-maju lewati-mundur galeri palet-warna kuas webhook hujan berawan suhu payung tetes gelas kue
obat olahraga bola mobil bus kereta pesawat parkir sekolah masjid pintu kartu-identitas kontak surat-terbuka koran sedih datar kaget marah
tertawa zip folder-buka kalkulator brankas penghitung-waktu alarm kisi kolom klik penghapus penggaris jaringan wadah otomatis cookie
hotspot nfc kabel-lan router plugin kata-sandi rekam film takarir gambar-dalam-gambar permainan dadu segel fusi stiker maskot`.split(/\s+/);

export const TERISI = {
  ...Object.fromEntries(OTOMATIS.map((n) => [n, {}])),
  beranda: { badan: ["M5 9.3 12 3.5l7 5.8V20a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1z"], luar: g("beranda", 0), buka: ["M10.2 23v-6.3a1 1 0 0 1 1-1h1.6a1 1 0 0 1 1 1V23z"] },
  database: { badan: ["M4 6c0-1.7 3.6-3 8-3s8 1.3 8 3v12c0 1.7-3.6 3-8 3s-8-1.3-8-3z"], lubang: ["M4 6.5c0 1.7 3.6 3 8 3s8-1.3 8-3", "M4 14.5c1.3.8 2.7 1.1 4 .7s2.7-1.1 4-.7 2.7 1.1 4 .7 2.7-.7 4-.4"] },
  web: { badan: [c(12, 12, 8.8)], lubang: g("web", 1, 2) },
  "kartu-sim": { badan: g("kartu-sim", 0), buka: [k(8, 10.5, 8, 7, 1.8)] },
  awan: { badan: [awan(19, 1, "tutup")] },
  pengguna: orang("pengguna", "z"),
  tim: { badan: [IKON.tim.d[0], IKON.tim.d[1] + "z"], luar: g("tim", 2, 3) },
  "tambah-pengguna": { badan: [c(10, 8, 3.8), "M3.5 20.5a6.5 6.5 0 0 1 13 0z"], tempel: g("tambah-pengguna", 2, 3) },
  "pengguna-aktif": { badan: [c(10, 8, 3.8), "M3.5 20.5a6.5 6.5 0 0 1 13 0z"], tempel: g("pengguna-aktif", 2) },
  "pengguna-hapus": { badan: [c(9.5, 7.5, 3.8), "M3 20a6.5 6.5 0 0 1 13 0z"], luar: g("pengguna-hapus", 2) },
  lonceng: { badan: [LONCENG], luar: g("lonceng", 2) },
  "lonceng-mati": { badan: [LONCENG], tempel: [CORET] },
  telepon: { badan: [IKON.telepon.d[0] + "z"] },
  dompet: { badan: ["M5.5 4H17a1.5 1.5 0 0 1 1.5 1.5V8h.5a1.5 1.5 0 0 1 1.5 1.5v10A1.5 1.5 0 0 1 19 21H5.5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z"], lubang: ["M6.3 8h9.7", IKON.dompet.d[1]] },
  keranjang: { badan: ["M6.4 7h14.1l-2 8H7.7z", c(9, 19.5, 1.5)], luar: ["M3 4h2.4l2.3 11"] },
  toko: { badan: ["M6 4h12l1.5 5c0 .8-.4 1.5-1 2v9h-13v-9c-.6-.5-1-1.2-1-2z"], lubang: g("toko", 1), buka: ["M10.4 22v-5h3.2v5z"] },
  gudang: { badan: [IKON.gudang.d[0] + "z"], potong: ["M7 23V13h10v10", "M7 16.8h10"] },
  hapus: { badan: ["M6.2 10h11.6L17 20a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1z"], lubang: ["M10 13.3v4", "M14 13.3v4"], luar: g("hapus", 0, 1) },
  bendera: { badan: ["M5.5 4c4-2 7.5 2 13.5 0v10c-6 2-9.5-2-13.5 0z"], luar: ["M5.5 21V4"] },
  tugas: { badan: [k(4.5, 4.5, 15, 16.5, 2.5)], lubang: g("tugas", 2, 3, 4), tempel: ["M9.5 3h5v2.8h-5z"] },
  "kalender-tambah": { badan: [KALENDER], lubang: g("kalender-tambah", 1, 2, 3), tempel: g("kalender-tambah", 4, 5) },
  "kalender-cek": { badan: [KALENDER], lubang: g("kalender-cek", 1, 2, 3), tempel: g("kalender-cek", 4) },
  jadwal: { badan: [KALENDER], lubang: ["M3.5 10h17", ...g("jadwal", 2, 3)], tempel: [segel(16.8, 16.8, 4.7, 0.04)], akhir: ["M16.8 14.7v2.1l1.4.9"] },
  "dokumen-tambah": { badan: [DOKUMEN], lubang: g("dokumen-tambah", 1), tempel: g("dokumen-tambah", 2, 3) },
  "dokumen-cek": { badan: [DOKUMEN], lubang: g("dokumen-cek", 1), tempel: g("dokumen-cek", 2) },
  "dokumen-cari": { badan: [DOKUMEN], lubang: g("dokumen-cari", 1), tempel: g("dokumen-cari", 2, 3) },
  "folder-tambah": { badan: ["M5 5h3c2.6 0 2.6 2.7 5.2 2.7H19a2 2 0 0 1 2 2V18a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z"], tempel: g("folder-tambah", 1, 2) },
  gedung: { badan: ["M5 21V5a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v16z", "M18 10a2 2 0 0 1 2 2v9h-2z"], lubang: g("gedung", 3, 4), luar: g("gedung", 2) },
  kasur: { badan: ["M7.5 5h9a2 2 0 0 1 2 2v1h-13V7a2 2 0 0 1 2-2z", "M5.5 11h13a2.5 2.5 0 0 1 2.5 2.5V16H3v-2.5A2.5 2.5 0 0 1 5.5 11z"], luar: ["M3 19.5V16", "M21 19.5V16"] },
  daun: { badan: [IKON.daun.d[0] + "z"], lubang: g("daun", 1) },
  "kotak-cek": { badan: [k(3.5, 3.5, 17, 17, 4)], lubang: ["M7.8 12.3l3 3 5.4-5.9"], t: null },
  "jam-pasir": { badan: ["M7.5 3.5h9v3C16.5 9.1 12 10.1 12 12c0-1.9-4.5-2.9-4.5-5.5z", "M7.5 20.5v-3C7.5 14.9 12 13.9 12 12c0 1.9 4.5 2.9 4.5 5.5v3z"], luar: g("jam-pasir", 0, 1) },
  "awan-unduh": { badan: [AWAN], tempel: g("awan-unduh", 1, 2) },
  "awan-unggah": { badan: [AWAN], tempel: g("awan-unggah", 1, 2) },
  "awan-putus": { badan: [AWAN], tempel: [CORET], t: null },
  "baterai-isi": { badan: [k(2.8, 7.5, 15, 9, 2.5)], lubang: ["M10.9 9.2 8.4 12.1h4.2l-2.5 2.8"] },
  podium: { badan: ["M3.5 14H7v6.5H3.5z", "M10 8.8h4v11.7h-4z", "M17 12.2h3.5v8.3H17z"] },
  speedometer: { badan: [IKON.speedometer.d[0] + "z"], lubang: g("speedometer", 1, 2, 3, 4) },
  terowongan: { badan: [IKON.terowongan.d[0] + "z"], potong: ["M7.7 22l2.1-6.2", "M16.3 22l-2.1-6.2"] },
  uji: { badan: ["M10.5 3v6L4.8 18.3A1.8 1.8 0 0 0 6.4 21h11.2a1.8 1.8 0 0 0 1.6-2.7L13.5 9V3z"], potong: ["M3 14.5h18"], luar: g("uji", 0) },
  perbaiki: { badan: [IKON.perbaiki.d[0] + "z"] },
  sembunyi: { badan: ["M2.5 12S6 5 12 5s9.5 7 9.5 7-3.5 7-9.5 7-9.5-7-9.5-7z"], buka: [c(12, 12, 3.2)], tempel: [CORET] },
  "mikrofon-mati": { badan: [IKON.mikrofon.d[0]], luar: ["M5.5 11.2a6.5 6.5 0 0 0 13 0"], tempel: [CORET] },
  "video-mati": { badan: [k(2.8, 5.5, 10.8, 13, 4), IKON["video-mati"].d[2]], tempel: [CORET], t: null },
};
