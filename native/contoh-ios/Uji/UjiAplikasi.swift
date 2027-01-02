import XCTest

/// Membuka aplikasinya di simulator dan memakainya seperti orang: menyentuh, mengetik, menggeser, memutar layar.
/// Foto disimpan ke folder FOTO (diisi lewat TEST_RUNNER_FOTO) kalau ada.
final class UjiAplikasi: XCTestCase {
    let app = XCUIApplication()
    let jejak = NSTemporaryDirectory() + "jejak.txt"

    override func setUp() { continueAfterFailure = false }

    private func buka(_ arg: String...) { app.launchArguments = arg; app.launchEnvironment["JEJAK"] = jejak; app.launch() }

    private func cari(_ teks: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", teks)).firstMatch
    }

    private func berisi(_ teks: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS %@ OR value CONTAINS %@", teks, teks)).firstMatch
    }

    private func ada(_ e: XCUIElement, _ ket: String, _ detik: TimeInterval = 15) {
        if !e.waitForExistence(timeout: detik) { foto("gagal"); XCTFail("\(ket) tidak ada\n\(app.debugDescription)") }
    }

    /// Sentuh menu, lalu pastikan menunya benar-benar terpilih.
    /// Kalau iOS sudah mengirim sentuhannya tapi aplikasinya diam, uji gagal. Kalau simulatornya tidak pernah mengirim, disentuh sekali lagi.
    private func pindah(_ menu: String) {
        ada(cari(menu), "Menu \(menu)")
        for kali in 1...2 {
            let dulu = sampai(); cari(menu).tap(); let t = Date()
            while Date().timeIntervalSince(t) < 10 {
                if cari(menu).isSelected { print(String(format: "PINDAH %@ %.2f detik", menu, Date().timeIntervalSince(t))); return }
                Thread.sleep(forTimeInterval: 0.1)
            }
            if sampai() > dulu || kali == 2 { foto("gagal-pindah"); XCTFail("\(menu) disentuh tapi tidak terpilih. Sentuhan yang sampai: \(sampai() - dulu)\n\(app.debugDescription)"); return }
            print("PINDAH \(menu): simulator tidak mengirim sentuhannya, diulang")
        }
    }

    /// Banyaknya sentuhan yang benar-benar diterima aplikasi dari iOS (dicatat Jejak di ContohApp.swift)
    private func sampai() -> Int { ((try? String(contentsOfFile: jejak, encoding: .utf8)) ?? "").components(separatedBy: "turun ").count - 1 }

    /// Ketik, lalu pastikan tulisannya benar-benar masuk. Kalau tidak, tekan satu tombol di layar supaya ketahuan yang macet simulatornya atau aplikasinya.
    private func ketik(_ teks: String, _ kolom: XCUIElement) {
        app.typeText(teks)
        func isi() -> String { (kolom.value as? String) ?? "" }
        for _ in 0..<10 { if isi().contains(teks) { return }; Thread.sleep(forTimeInterval: 0.5) }
        let dulu = isi(); foto("gagal-ketik"); let t = app.keyboards.keys.matching(NSPredicate(format: "label ==[c] 'r'")).firstMatch
        if t.exists { t.tap() }; Thread.sleep(forTimeInterval: 1); foto("gagal-ketik-tombol")
        let tombol = isi(); app.typeText("abc"); Thread.sleep(forTimeInterval: 1)
        XCTFail("ketikan hilang. isi: '\(dulu)', setelah tombol r: '\(tombol)', setelah ketik lagi: '\(isi())'")
    }

    private func foto(_ nama: String) {
        Thread.sleep(forTimeInterval: 0.8)
        let s = XCUIScreen.main.screenshot()
        let l = XCTAttachment(screenshot: s); l.name = nama; l.lifetime = .keepAlways; add(l)
        if let f = ProcessInfo.processInfo.environment["FOTO"] { try? s.pngRepresentation.write(to: URL(fileURLWithPath: f).appendingPathComponent(nama + ".png")) }
    }

    func testSemuaLayar() {
        buka()
        for (i, n) in ["Pesanan", "Komponen", "Ikon", "Formulir", "Setelan"].enumerated() {
            pindah(n); foto("\(i)-\(n.lowercased())-terang")
        }
    }

    func testGelap() {
        buka("--layar=0", "--gelap"); ada(berisi("Kopi susu"), "Pesanan"); foto("0-pesanan-gelap")
        pindah("Komponen"); foto("1-komponen-gelap")
    }

    func testMengisiFormulir() {
        buka("--layar=3"); ada(cari("Daftar"), "Tombol Daftar"); cari("Daftar").tap()
        ada(berisi("Nama wajib diisi"), "Pesan nama kosong"); foto("3-formulir-salah")
        let k = app.textFields.allElementsBoundByIndex + app.textViews.allElementsBoundByIndex
        XCTAssertGreaterThanOrEqual(k.count, 1, app.debugDescription)
        k[0].tap(); ada(app.keyboards.firstMatch, "Papan ketik")
        ketik("Rina Amelia", k[0]); foto("3-formulir-mengetik")
        app.typeText("\n"); app.typeText("rina@contoh.id\n"); app.typeText("rahasia123\n")
        ada(berisi("Contoh pendaftaran berhasil"), "Layar selesai"); foto("3-formulir-selesai")
    }

    func testBuangLaluTempelLagi() {
        buka(); let kopi = berisi("Kopi susu"); ada(kopi, "Baris kopi")
        let mulai = kopi.coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.5))
        mulai.press(forDuration: 0.05, thenDragTo: mulai.withOffset(CGVector(dx: 230, dy: 0)))
        ada(cari("Tempel lagi"), "Tempel lagi"); foto("0-pesanan-dilepas")
        cari("Tempel lagi").tap(); ada(berisi("Kopi susu"), "Kopi kembali")
    }

    func testLembarBawah() {
        buka("--layar=1"); let t = cari("Buka lembar bawah")
        gulirKe(t, "Tombol lembar bawah")
        t.tap(); ada(cari("Terapkan"), "Isi lembar"); foto("1-lembar")
        cari("Terapkan").tap(); XCTAssertTrue(cari("Terapkan").waitForNonExistence(timeout: 5))
    }

    func testKeluarDanBelumDisimpan() {
        buka("--layar=4"); ada(cari("Keluar dari akun"), "Tombol keluar"); cari("Keluar dari akun").tap()
        ada(cari("Tetap di sini"), "Pertanyaan keluar"); foto("4-keluar-akun"); cari("Tetap di sini").tap(); XCTAssertTrue(cari("Tetap di sini").waitForNonExistence(timeout: 5))
        berisi("Ubah nama dan email").tap(); ada(cari("Ubah profil"), "Layar profil")
        let k = app.textFields.allElementsBoundByIndex + app.textViews.allElementsBoundByIndex
        k[0].tap(); ada(app.keyboards.firstMatch, "Papan ketik"); ketik("Rina", k[0]); cari("Kembali").tap()
        ada(cari("Belum disimpan"), "Pertanyaan belum disimpan"); foto("4-belum-disimpan"); cari("Lanjut mengisi").tap(); XCTAssertTrue(cari("Lanjut mengisi").waitForNonExistence(timeout: 5))
        XCTAssertTrue(((k[0].value as? String) ?? "").contains("Rina"), "ketikan harus tetap ada")
        cari("Kembali").tap(); ada(cari("Buang"), "Tombol buang"); cari("Buang").tap(); ada(cari("Keluar dari akun"), "Kembali ke Setelan")
        cari("Keluar dari akun").tap(); ada(cari("Keluar"), "Tombol keluar di pertanyaan"); cari("Keluar").tap(); ada(cari("Kamu sudah keluar"), "Layar pamit"); foto("4-pamit")
        cari("Masuk lagi").tap(); ada(berisi("Kopi susu"), "Masuk lagi")
    }

    /// Gulir sampai tampil, tunggu sampai terlihat diam (kurang dari 1 titik dalam 0,3 detik). Setelah itu satu ketukan harus cukup: layar yang diam-diam masih meluncur akan menelannya.
    private func gulirKe(_ e: XCUIElement, _ ket: String) {
        func diam() { for _ in 0..<20 { let y = e.exists ? e.frame.minY : 0; Thread.sleep(forTimeInterval: 0.3); if e.exists && abs(e.frame.minY - y) < 1 { return } } }
        for _ in 0..<26 {
            diam()
            if e.exists && e.isHittable && e.frame.minY > app.frame.height * 0.12 && e.frame.maxY < app.frame.height * 0.72 { return }
            // Sudah terlewat = balik arah
            let naik = e.exists && e.frame.minY < app.frame.height * 0.12; let dari = naik ? 0.45 : 0.68, ke = naik ? 0.6 : 0.38
            app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: dari)).press(forDuration: 0.05, thenDragTo: app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: ke)))
        }
        foto("gagal-gulir"); XCTFail("\(ket) tidak ketemu saat digulir\n\(app.debugDescription)")
    }

    func testTanggalDanPilihan() {
        buka("--layar=1"); let bulan = "Januari Februari Maret April Mei Juni Juli Agustus September Oktober November Desember".split(separator: " ")
        let k = Calendar(identifier: .gregorian).dateComponents([.year, .month], from: Date()); let tahun = k.year! + 1
        let tanggal = cari("Tanggal acara"); gulirKe(tanggal, "Kolom tanggal"); tanggal.tap()
        let judul = cari("\(bulan[k.month! - 1]) \(k.year!), Pilih bulan"); ada(judul, "Kalender"); foto("1-tanggal"); judul.tap()
        ada(cari("Tahun berikutnya"), "Segel bulan"); foto("1-segel-bulan"); cari("Tahun berikutnya").tap(); ada(cari("Maret \(tahun)"), "Kelopak Maret"); cari("Maret \(tahun)").tap()
        ada(berisi(", 15 Maret \(tahun)"), "Hari 15"); berisi(", 15 Maret \(tahun)").tap(); ada(berisi("15 Mar \(tahun)"), "Tanggal terpilih")
        let kota = cari("Kota"); gulirKe(kota, "Kolom kota"); kota.tap(); ada(cari("Cari"), "Kolom cari"); cari("Cari").tap(); ada(app.keyboards.firstMatch, "Papan ketik"); app.typeText("solo")
        ada(cari("Surakarta"), "Surakarta"); foto("1-cari-kota"); cari("Surakarta").tap(); XCTAssertTrue(cari("Cari").waitForNonExistence(timeout: 5)); ada(berisi("Surakarta"), "Kota terpilih")
    }

    func testKodeVerifikasi() {
        buka("--layar=1"); let kode = cari("Kode dari SMS, 6 digit"); gulirKe(kode, "Kolom kode"); kode.tap(); ada(app.keyboards.firstMatch, "Papan ketik")
        app.typeText("123456"); let pesan = cari("Kodenya belum cocok. Coba cek lagi."); ada(pesan, "Pesan kode salah"); foto("1-kode-salah")
        XCTAssertLessThan(pesan.frame.maxY, app.keyboards.firstMatch.frame.minY, "pesan galat tertutup papan ketik")
        app.typeText("482913"); ada(berisi("Kode diterima"), "Kode diterima"); foto("1-kode-benar")
    }

    func testGrafikDanUnggah() {
        buka("--layar=1"); let g = berisi("Pesanan per hari: Senin"); gulirKe(cari("Data contoh"), "Bagian grafik"); foto("1-grafik-kpi")
        ada(g, "Grafik batang"); app.swipeUp(); Thread.sleep(forTimeInterval: 1.5); foto("1-grafik")
        // Pemilih dokumen terbuka dan bisa dibatalkan
        let file = cari("Bukti dan dokumen, Pilih file"); gulirKe(file, "Unggah file"); file.tap(); Thread.sleep(forTimeInterval: 8); foto("1-pemilih-file")
        // Jendela pemilih milik iOS: tombolnya belum tentu terbaca dari sini, jadi ada cadangan lewat posisi
        let batal = app.buttons.matching(NSPredicate(format: "label IN {'Cancel', 'Batal', 'Close', 'Tutup', 'close'}")).firstMatch
        if batal.exists && batal.isHittable { batal.tap() } else { app.coordinate(withNormalizedOffset: CGVector(dx: 0.905, dy: 0.126)).tap() }
        Thread.sleep(forTimeInterval: 2); foto("1-pemilih-file-ditutup")
        // Foto dari galeri bawaan simulator
        let foto1 = cari("Foto produk, Pilih file"); gulirKe(foto1, "Unggah foto"); foto1.tap(); Thread.sleep(forTimeInterval: 8); foto("1-galeri")
        let gambar = app.images.matching(NSPredicate(format: "label BEGINSWITH 'Photo' OR label BEGINSWITH 'Foto'")).firstMatch
        if gambar.exists && gambar.isHittable { gambar.tap() } else { app.coordinate(withNormalizedOffset: CGVector(dx: 0.17, dy: 0.33)).tap() }
        ada(berisi("terunggah"), "Foto terunggah", 40); foto("1-unggah")
    }

    func testMendatar() {
        buka(); ada(berisi("Kopi susu"), "Pesanan"); XCUIDevice.shared.orientation = .landscapeLeft; defer { XCUIDevice.shared.orientation = .portrait }; Thread.sleep(forTimeInterval: 1.5)
        foto("0-pesanan-mendatar"); XCTAssertTrue(cari("Setelan").isHittable || app.frame.height < 500)
    }
}
