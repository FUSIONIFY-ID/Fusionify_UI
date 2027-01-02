#!/usr/bin/env python3
"""Pakai APK contoh di emulator atau HP yang tersambung (adb): tombol kembali, isian yang belum disimpan, tanggal, pilihan, kode, keluar akun.
Jalankan: python3 uji.py berkas.apk folder-foto"""
import datetime, re, subprocess, sys, time, xml.etree.ElementTree as ET
from pathlib import Path

APK, FOTO = sys.argv[1], Path(sys.argv[2]); FOTO.mkdir(parents=True, exist_ok=True)
PAKET = "id.fusionify.ui.contoh"

def adb(*a, biner=False):
    r = subprocess.run(["adb", *a], capture_output=True, timeout=90)
    return r.stdout if biner else r.stdout.decode(errors="replace")

def layar():
    for _ in range(5):
        x = adb("exec-out", "uiautomator", "dump", "/dev/tty"); m = re.search(r"<\?xml.*</hierarchy>", x, re.S)
        if m: return list(ET.fromstring(m.group(0)).iter("node"))
        time.sleep(1)
    return []

def cari(t, persis=True): return [n for n in layar() for v in (n.get("text"), n.get("content-desc")) if v and (v == t if persis else t in v)]
def terpilih(t):
    """Compose menaruh nama di simpul anak dan tanda terpilih di induknya, jadi yang dicari: simpul bertanda yang isinya memuat nama itu."""
    return any("true" in (n.get("selected"), n.get("checked")) and any(t in (c.get("text"), c.get("content-desc")) for c in n.iter()) for n in layar())
def foto(n): (FOTO / f"{n}.png").write_bytes(adb("exec-out", "screencap", "-p", biner=True))
def gagal(p): foto("gagal"); print("GAGAL:", p, [n.attrib for n in layar() if "true" in (n.get("selected"), n.get("checked"))][:6], [n.get("text") or n.get("content-desc") for n in layar() if n.get("text") or n.get("content-desc")]); sys.exit(1)

def ada(t, detik=20, persis=True):
    akhir = time.time() + detik
    while time.time() < akhir:
        n = cari(t, persis)
        if n: print("ok   ", t); return n[-1]
        time.sleep(0.5)
    gagal(f"'{t}' tidak muncul")

def hilang(t, detik=10):
    akhir = time.time() + detik
    while time.time() < akhir:
        if not cari(t): print("ok   ", t, "hilang"); return
        time.sleep(0.5)
    gagal(f"'{t}' masih ada")

def sentuh(t):
    a, b, c, d = map(int, re.findall(r"\d+", ada(t).get("bounds"))); adb("shell", "input", "tap", str((a + c) // 2), str((b + d) // 2)); time.sleep(0.7)

def gulirKe(t, kali=26):
    """Gulir ke bawah sampai elemennya tampil dan tidak tertutup bar bawah."""
    l, h = map(int, re.findall(r"(\d+)x(\d+)", adb("shell", "wm", "size"))[-1])
    for _ in range(kali):
        n = cari(t)
        if n:
            _, b, _, d = map(int, re.findall(r"\d+", n[-1].get("bounds")))
            if b > h * 0.12 and d < h * 0.72: return
        adb("shell", "input", "swipe", str(l // 2), str(int(h * 0.62)), str(l // 2), str(int(h * 0.40)), "500"); time.sleep(0.9)
    gagal(f"'{t}' tidak ketemu saat digulir")

def kembali(): adb("shell", "input", "keyevent", "4")
def terbuka(): return PAKET in "".join(l for l in adb("shell", "dumpsys", "activity", "activities").splitlines() if "ResumedActivity" in l)
def buka(): adb("shell", "am", "start", "-W", "-n", f"{PAKET}/id.fusionify.contoh.android.UtamaActivity"); ada("2 dari 6 selesai", 60)
def harus(x, p): print("ok   " if x else "", p) if x else gagal(p)
def tertutup():
    for _ in range(20):
        if not terbuka(): return True
        time.sleep(0.3)
    return False

# Peluncur bawaan emulator kadang macet dan kotak pesannya menutupi aplikasi. Kotaknya disembunyikan; macet atau berhentinya aplikasi kita tetap diperiksa lewat log di akhir.
adb("shell", "settings", "put", "global", "hide_error_dialogs", "1"); adb("logcat", "-c")
for n in cari("Wait"): a, b, c, d = map(int, re.findall(r"\d+", n.get("bounds"))); adb("shell", "input", "tap", str((a + c) // 2), str((b + d) // 2)); time.sleep(1)
Path("/tmp/bukti-uji.txt").write_text("bukti contoh\n" * 200); adb("push", "/tmp/bukti-uji.txt", "/sdcard/Download/bukti-uji.txt")
adb("push", str(Path(__file__).resolve().parents[2] / "brand/app-icons/icon-512.png"), "/sdcard/Pictures/foto-uji.png"); adb("shell", "content", "call", "--uri", "content://media", "--method", "scan_volume", "--arg", "external_primary"); time.sleep(2)
print(adb("install", "-r", APK).strip()); adb("shell", "pm", "clear", PAKET); buka(); foto("0-pesanan")

print("== tombol kembali di tujuan pertama")
kembali(); ada("Tekan sekali lagi untuk keluar", 4); foto("kembali-sekali"); harus(terbuka(), "aplikasi masih terbuka setelah sekali tekan")
hilang("Tekan sekali lagi untuk keluar"); kembali(); time.sleep(0.8); harus(terbuka(), "kabarnya sudah hilang, jadi tekanan berikutnya mulai dari awal")
kembali(); harus(tertutup(), "tertutup setelah tekan dua kali berturut-turut")

print("== kembali dari tujuan lain")
buka(); sentuh("Setelan"); ada("Keluar dari akun"); kembali(); ada("2 dari 6 selesai", 6); harus(terbuka(), "pindah ke tujuan pertama, tidak tertutup")

print("== isian yang belum disimpan")
sentuh("Setelan"); sentuh("Nama Akun"); ada("Ubah profil"); kembali(); ada("Keluar dari akun", 6); print("ok    tidak ada yang berubah = tidak ditanya")
sentuh("Nama Akun"); sentuh("Nama"); adb("shell", "input", "text", "Rina"); time.sleep(0.7); foto("mengetik")
kembali(); time.sleep(1)  # yang pertama menutup papan ketik
if not cari("Belum disimpan"): kembali()
ada("Belum disimpan"); foto("belum-disimpan"); sentuh("Lanjut mengisi"); hilang("Belum disimpan"); harus(any("Rina" in (n.get("text") or "") for n in layar()), "ketikannya masih ada")
kembali(); ada("Belum disimpan"); sentuh("Buang"); ada("Keluar dari akun"); ada("Nama Akun")

print("== tanggal, jam, dan pilihan")
BULAN = "Januari Februari Maret April Mei Juni Juli Agustus September Oktober November Desember".split()
HARI = "Senin Selasa Rabu Kamis Jumat Sabtu Minggu".split()
kini = datetime.date.fromisoformat(adb("shell", "date", "+%F").strip()); tuju = datetime.date(kini.year + 1, 3, 15)
teks = f"{HARI[tuju.weekday()]}, 15 Maret {tuju.year}"
sentuh("Komponen"); gulirKe("Tanggal acara"); sentuh("Tanggal acara"); foto("tanggal")
sentuh(f"{BULAN[kini.month - 1]} {kini.year}, Pilih bulan"); foto("segel-bulan"); sentuh("Tahun berikutnya"); sentuh(f"Maret {tuju.year}"); sentuh(teks); hilang(teks)
sentuh("Tanggal acara"); ada(teks); harus(terpilih(teks), "tanggal yang dipilih tersimpan"); kembali(); hilang(teks); harus(terbuka(), "tombol kembali hanya menutup kalendernya")
gulirKe("Jam mulai"); sentuh("Jam mulai"); sentuh("Jam 10"); sentuh("Pakai 10.00"); hilang("Pakai 10.00")
gulirKe("Kota"); sentuh("Kota"); sentuh("Cari"); adb("shell", "input", "text", "solo"); time.sleep(0.8); foto("cari-kota"); sentuh("Surakarta"); time.sleep(0.8)
harus(not cari("Cari"), "daftarnya menutup"); sentuh("Kota"); ada("Surakarta"); foto("kota-terpilih"); harus(terpilih("Surakarta"), "Surakarta tersimpan")
kembali(); time.sleep(0.8)
if cari("Cari"): kembali()  # yang pertama menutup papan ketik
hilang("Cari")

print("== kode verifikasi")
K = "Kode dari SMS, 6 digit"; gulirKe(K); sentuh(K); adb("shell", "input", "text", "123456"); ada("Kodenya belum cocok. Coba cek lagi."); foto("kode-salah")
sentuh(K); adb("shell", "input", "text", "482913"); ada("Kode diterima", 4); foto("kode-benar"); hilang("Kodenya belum cocok. Coba cek lagi."); time.sleep(0.8)  # papan ketik menutup sendiri setelah kodenya benar
if not cari("Setelan"): gagal("bar bawah tidak kembali setelah papan ketik ditutup")

print("== grafik")
gulirKe("Data contoh"); foto("grafik-kpi"); adb("shell", "input", "swipe", "540", "1500", "540", "500", "600"); time.sleep(1); foto("grafik")

print("== unggah file")
gulirKe("Bukti dan dokumen, Pilih file"); sentuh("Bukti dan dokumen, Pilih file"); time.sleep(3); foto("pemilih-file")
if not cari("bukti-uji.txt"):  # dibuka di "Terbaru" yang masih kosong: pindah ke Download
    for n in ("Show roots", "Tampilkan root"):
        if cari(n): sentuh(n); time.sleep(1); break
    for n in ("Downloads", "Download"):
        if cari(n): sentuh(n); time.sleep(2); break
sentuh("bukti-uji.txt"); ada("bukti-uji.txt"); ada("terunggah", 15, persis=False); foto("unggah-selesai")
gulirKe("Anggap internetnya putus"); sentuh("Anggap internetnya putus"); sentuh("Foto produk, Pilih file"); time.sleep(4); foto("pemilih-foto")
f = [n for n in layar() if any(k in (n.get("content-desc") or "") for k in ("Photo taken", "Photo", "Foto", "foto-uji"))] or cari("foto-uji.png")
if not f: gagal("tidak ada foto di pemilih")
a, b, c, d = map(int, re.findall(r"\d+", f[-1].get("bounds"))); adb("shell", "input", "tap", str((a + c) // 2), str((b + d) // 2)); time.sleep(1.5)
ada("Internet terputus. Coba lagi.", 15); foto("unggah-gagal"); sentuh("Anggap internetnya putus")
n = [x for x in layar() if (x.get("content-desc") or "").startswith("Coba lagi: ")]; harus(bool(n), "ada tombol coba lagi"); sentuh(n[0].get("content-desc")); hilang("Internet terputus. Coba lagi."); time.sleep(3); foto("unggah-diulang")
harus(len(cari("terunggah", persis=False)) >= 1, "foto terunggah setelah dicoba lagi")

print("== keluar akun")
sentuh("Setelan")
sentuh("Keluar dari akun"); ada("Keluar dari akun ini?"); foto("keluar-akun"); kembali(); hilang("Keluar dari akun ini?"); ada("Keluar dari akun")
sentuh("Keluar dari akun"); sentuh("Keluar"); ada("Kamu sudah keluar"); foto("pamit"); sentuh("Masuk lagi"); ada("2 dari 6 selesai")
g = adb("logcat", "-d", "-s", "AndroidRuntime:E"); harus("FATAL" not in g, "tidak pernah berhenti tiba-tiba"); harus(f"ANR in {PAKET}" not in adb("logcat", "-d", "-s", "ActivityManager:E"), "tidak pernah macet"); print("SEMUA LOLOS")
