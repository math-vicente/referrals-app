package dev.mathvicente.referrals

import androidx.compose.ui.window.ComposeUIViewController
import dev.mathvicente.referrals.di.iosAppContainer
import dev.mathvicente.referrals.ui.App

/** O ponto de entrada do host iOS: cria o container uma vez, por controlador. */
fun MainViewController() = iosAppContainer().let { container ->
    ComposeUIViewController { App(container) }
}
