package dev.mathvicente.referrals.ui.debug

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.di.AppContainer
import dev.mathvicente.referrals.di.ScenarioContainerHolder
import dev.mathvicente.referrals.ui.ContainerNavHost
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/**
 * A raiz do build de debug (system-design, Cenários de debug). O app abre na lista de cenários. O toque num
 * cenário abre a Tela de Indicações dos Parceiros, e a seta voltar dela retorna à lista. O voltar do sistema
 * também retorna, porque o `NavHost` da feature não intercepta na raiz.
 *
 * Cada entrada num cenário pede um container novo a [containerFor] e o guarda num [ScenarioContainerHolder] preso
 * à entrada. A entrada é a dona do `NavHost` da feature: ao voltar à lista, o container e os ViewModels da lista
 * e do detalhe são limpos juntos. Entrar de novo abre com os valores visíveis (RN-16) e repete o cenário.
 */
@Composable
public fun DebugApp(
    containerFor: (DebugScenario) -> AppContainer,
    navController: NavHostController = rememberNavController(),
) {
    ReferralsTheme {
        NavHost(navController = navController, startDestination = DebugScenariosRoute) {
            composable<DebugScenariosRoute> {
                DebugScenariosContent(onSelect = { scenario -> navController.navigate(DebugScenarioRoute(scenario)) })
            }
            composable<DebugScenarioRoute> { entry ->
                val scenario = entry.toRoute<DebugScenarioRoute>().scenario
                val holder = viewModel { ScenarioContainerHolder(containerFor(scenario)) }
                ContainerNavHost(
                    container = holder.container,
                    onBack = { navController.popBackStack<DebugScenariosRoute>(inclusive = false) },
                )
            }
        }
    }
}
