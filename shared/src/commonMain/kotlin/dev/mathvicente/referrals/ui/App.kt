package dev.mathvicente.referrals.ui

import androidx.compose.runtime.Composable
import dev.mathvicente.referrals.di.AppContainer
import dev.mathvicente.referrals.ui.navigation.ReferralsNavHost
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/**
 * A raiz do app: liga as fábricas de ViewModel do [container] à navegação. Até o passo 7, não há seta
 * voltar na lista: a lista é a raiz, como no release.
 */
@Composable
fun App(container: AppContainer) {
    ReferralsTheme {
        ReferralsNavHost(
            referralsViewModel = container::referralsViewModel,
            referralDetailViewModel = { route -> container.referralDetailViewModel(route.id, route.valuesHidden) },
        )
    }
}
