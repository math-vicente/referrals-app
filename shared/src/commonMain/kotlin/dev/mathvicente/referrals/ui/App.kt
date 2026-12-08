package dev.mathvicente.referrals.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mathvicente.referrals.di.AppContainer
import dev.mathvicente.referrals.ui.referrals.ReferralsScreen
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/**
 * A raiz do app. Até o passo 6, abre só a lista: o toque no item ainda não navega. Até o passo 7, não há
 * seta voltar: a tela é a raiz, como no release.
 */
@Composable
fun App(container: AppContainer) {
    ReferralsTheme {
        ReferralsScreen(
            viewModel = viewModel { container.referralsViewModel() },
            onItemClick = {},
            onBack = null,
        )
    }
}
