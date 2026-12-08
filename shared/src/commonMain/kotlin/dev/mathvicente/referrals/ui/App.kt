package dev.mathvicente.referrals.ui

import androidx.compose.runtime.Composable
import dev.mathvicente.referrals.di.AppContainer
import dev.mathvicente.referrals.ui.navigation.ReferralsNavHost
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/**
 * A raiz do release: a Tela de Indicações dos Parceiros é a raiz, sem seta voltar (UI-001, Anatomia).
 * No debug, a raiz é o `DebugApp`, e o host escolhe entre os dois (system-design, Cenários de debug).
 */
@Composable
public fun App(container: AppContainer) {
    ReferralsTheme {
        ContainerNavHost(container = container, onBack = null)
    }
}

/** Liga as fábricas de ViewModel do [container] à navegação da feature. [onBack] é o destino da seta da lista. */
@Composable
internal fun ContainerNavHost(container: AppContainer, onBack: (() -> Unit)?) {
    ReferralsNavHost(
        referralsViewModel = container::referralsViewModel,
        referralDetailViewModel = { route -> container.referralDetailViewModel(route.id, route.valuesHidden) },
        onBack = onBack,
    )
}
