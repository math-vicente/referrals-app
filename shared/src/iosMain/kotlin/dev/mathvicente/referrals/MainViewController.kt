package dev.mathvicente.referrals

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import dev.mathvicente.referrals.di.iosAppContainer
import dev.mathvicente.referrals.ui.App
import dev.mathvicente.referrals.ui.debug.DebugApp

/**
 * O ponto de entrada do host iOS: devolve o controlador que mostra a feature. O `ContentView.swift` chama ao
 * montar a tela.
 *
 * Regras:
 * - O Swift informa [isDebug] pelo `#if DEBUG` (system-design, Cenários de debug).
 * - No debug, o app abre a lista de cenários, e cada entrada num cenário cria o seu container.
 * - No release, o container é criado uma vez, por controlador, e a Tela de Indicações dos Parceiros é a raiz.
 */
public fun MainViewController(isDebug: Boolean): UIViewController = if (isDebug) {
    ComposeUIViewController { DebugApp(containerFor = ::iosAppContainer) }
} else {
    iosAppContainer().let { container -> ComposeUIViewController { App(container) } }
}
