import IsiContoh
import SwiftUI
import UIKit
import UIKit.UIGestureRecognizerSubclass

// Hanya pembungkus. Semua layarnya dari native/contoh (Kotlin), sama dengan Android, Windows, dan Linux.
@main
struct ContohApp: App {
    var body: some Scene {
        WindowGroup {
            Layar().ignoresSafeArea() // jarak dari poni, jam, dan papan ketik diatur sendiri oleh komponennya
            #if DEBUG
                .onAppear { Jejak.pasang() }
            #endif
        }
    }
}

private struct Layar: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController { PengendaliContohKt.pengendaliContoh() }
    func updateUIViewController(_ layar: UIViewController, context: Context) {}
}

#if DEBUG
/// Hanya untuk uji: mencatat setiap sentuhan yang benar-benar sampai dari iOS ke file JEJAK.
/// Dengan ini uji bisa membedakan sentuhan yang tidak pernah dikirim simulator dari sentuhan yang diabaikan aplikasi.
private final class Jejak: UIGestureRecognizer, UIGestureRecognizerDelegate {
    private static var berkas: String?

    static func pasang() {
        guard let b = ProcessInfo.processInfo.environment["JEJAK"] else { return }
        berkas = b; FileManager.default.createFile(atPath: b, contents: nil)
        for case let s as UIWindowScene in UIApplication.shared.connectedScenes { for w in s.windows { let j = Jejak(target: nil, action: nil); j.cancelsTouchesInView = false; j.delaysTouchesEnded = false; j.delegate = j; w.addGestureRecognizer(j) } }
        tulis("siap")
    }

    private static func tulis(_ s: String) {
        guard let b = berkas, let f = FileHandle(forWritingAtPath: b) else { return }
        f.seekToEndOfFile(); f.write(Data("\(s)\n".utf8)); f.closeFile()
    }

    func gestureRecognizer(_ g: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith o: UIGestureRecognizer) -> Bool { true }
    private func catat(_ n: String, _ t: Set<UITouch>) { for s in t { let p = s.location(in: nil); Jejak.tulis(String(format: "%@ %.0f,%.0f %.3f", n, p.x, p.y, s.timestamp)) } }
    override func touchesBegan(_ t: Set<UITouch>, with e: UIEvent) { catat("turun", t) }
    override func touchesEnded(_ t: Set<UITouch>, with e: UIEvent) { catat("naik", t); state = .failed }
    override func touchesCancelled(_ t: Set<UITouch>, with e: UIEvent) { catat("batal", t); state = .failed }
}
#endif
