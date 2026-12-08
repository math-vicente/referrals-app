import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Self.Context) -> UIViewController {
        MainViewControllerKt.MainViewController(isDebug: ComposeView.isDebug)
    }

    /// No debug, o app abre a lista de cenários; no release, a Tela de Indicações dos Parceiros.
    #if DEBUG
    private static let isDebug = true
    #else
    private static let isDebug = false
    #endif

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
