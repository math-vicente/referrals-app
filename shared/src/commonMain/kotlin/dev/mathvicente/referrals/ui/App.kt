package dev.mathvicente.referrals.ui

import androidx.compose.runtime.Composable
import dev.mathvicente.referrals.di.AppContainer
import dev.mathvicente.referrals.ui.navigation.ReferralsNavHost
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/**
 * A raiz do app no build de release. Abre direto a Tela de Indicações dos Parceiros, com o tema da feature.
 * O host chama com o [container] do release, criado uma vez.
 *
 * Regras:
 * - A Tela de Indicações dos Parceiros é a raiz, sem seta voltar (UI-001, Anatomia).
 * - No debug, a raiz é o `DebugApp`, e o host escolhe entre os dois (system-design, Cenários de debug).
 */
@Composable
public fun App(container: AppContainer) {
    ReferralsTheme {
        ContainerNavHost(container = container, onBack = null)
    }
}

/**
 * A navegação da feature, ligada a um [container]. Entrega ao [ReferralsNavHost] as fábricas de ViewModel
 * do [container], para que cada tela crie o seu ViewModel.
 * Usada pelo [App] (release) e pelo `DebugApp` (cada cenário). Passe em [onBack] o destino da seta da lista,
 * ou `null` quando a lista é a raiz.
 */
@Composable
internal fun ContainerNavHost(container: AppContainer, onBack: (() -> Unit)?) {
    ReferralsNavHost(
        referralsViewModel = container::referralsViewModel,
        referralDetailViewModel = { route -> container.referralDetailViewModel(route.id, route.valuesHidden) },
        onBack = onBack,
    )
}
