import IsiContoh
import SwiftUI

// Hanya pembungkus. Semua layarnya dari native/contoh (Kotlin), sama dengan Android, Windows, dan Linux.
@main
struct ContohApp: App {
    var body: some Scene {
        WindowGroup {
            Layar().ignoresSafeArea() // jarak dari poni, jam, dan papan ketik diatur sendiri oleh komponennya
        }
    }
}

private struct Layar: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController { PengendaliContohKt.pengendaliContoh() }
    func updateUIViewController(_ layar: UIViewController, context: Context) {}
}
