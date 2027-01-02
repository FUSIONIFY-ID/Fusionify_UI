import XCTest

/// Membuka aplikasinya di simulator dan memakainya seperti orang: menyentuh, mengetik, menggeser, memutar layar.
/// Foto disimpan ke folder FOTO (diisi lewat TEST_RUNNER_FOTO) kalau ada.
final class UjiAplikasi: XCTestCase {
    let app = XCUIApplication()

    override func setUp() { continueAfterFailure = false; XCUIDevice.shared.orientation = .portrait }

    private func buka(_ arg: String...) { app.launchArguments = arg; app.launch() }

    private func cari(_ teks: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", teks)).firstMatch
    }

    private func berisi(_ teks: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS %@ OR value CONTAINS %@", teks, teks)).firstMatch
    }

    private func ada(_ e: XCUIElement, _ ket: String, _ detik: TimeInterval = 15) {
        if !e.waitForExistence(timeout: detik) { foto("gagal"); XCTFail("\(ket) tidak ada\n\(app.debugDescription)") }
    }

    /// Sentuh menu, lalu pastikan menunya benar-benar terpilih. Lamanya dicatat; lebih dari 10 detik berarti sentuhannya hilang.
    private func pindah(_ menu: String) {
        ada(cari(menu), "Menu \(menu)"); let t0 = Date(); cari(menu).tap(); let t1 = Date()
        while !cari(menu).isSelected {
            if Date().timeIntervalSince(t1) > 10 { foto("gagal-pindah"); XCTFail("sentuhan ke \(menu) hilang\n\(app.debugDescription)"); return }
            Thread.sleep(forTimeInterval: 0.1)
        }
        print(String(format: "PINDAH %@ %.2f detik setelah disentuh (sentuhannya sendiri %.2f)", menu, Date().timeIntervalSince(t1), t1.timeIntervalSince(t0)))
    }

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
        for _ in 0..<6 where !(t.exists && t.isHittable) { app.swipeUp() }
        t.tap(); ada(cari("Terapkan"), "Isi lembar"); foto("1-lembar")
        cari("Terapkan").tap(); XCTAssertTrue(cari("Terapkan").waitForNonExistence(timeout: 5))
    }

    func testMendatar() {
        buka(); ada(berisi("Kopi susu"), "Pesanan"); XCUIDevice.shared.orientation = .landscapeLeft; Thread.sleep(forTimeInterval: 1.5)
        foto("0-pesanan-mendatar"); XCTAssertTrue(cari("Setelan").isHittable || app.frame.height < 500)
    }

    func testSentuhBerulang() {
        continueAfterFailure = true; let j = NSTemporaryDirectory() + "jejak.txt"; var hilang = 0
        for i in 1...45 {
            let gelap = i % 2 == 0; try? FileManager.default.removeItem(atPath: j)
            app.launchEnvironment["JEJAK"] = j; app.launchArguments = gelap ? ["--gelap"] : []; app.launch()
            ada(cari("Komponen"), "Menu"); cari("Komponen").tap(); let t = Date(); var ok = false
            while Date().timeIntervalSince(t) < 6 { if cari("Komponen").isSelected { ok = true; break }; Thread.sleep(forTimeInterval: 0.1) }
            let isi = (try? String(contentsOfFile: j, encoding: .utf8))?.replacingOccurrences(of: "\n", with: " | ") ?? "tidak ada"
            if !ok { hilang += 1; cari("Komponen").tap(); Thread.sleep(forTimeInterval: 1); let kedua = cari("Komponen").isSelected; let isi2 = (try? String(contentsOfFile: j, encoding: .utf8))?.replacingOccurrences(of: "\n", with: " | ") ?? ""; print("SENTUH \(i) HILANG gelap=\(gelap) jejak=[\(isi)] sentuhan kedua=\(kedua) [\(isi2)]") }
            else { print("SENTUH \(i) ok gelap=\(gelap) jejak=[\(isi)]") }
        }
        print("SENTUH selesai, hilang \(hilang) dari 45")
    }
}
