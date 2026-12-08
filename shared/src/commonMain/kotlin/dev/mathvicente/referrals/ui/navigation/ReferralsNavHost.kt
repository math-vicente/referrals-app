package dev.mathvicente.referrals.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.mathvicente.referrals.presentation.detail.ReferralDetailViewModel
import dev.mathvicente.referrals.presentation.referrals.ReferralsViewModel
import dev.mathvicente.referrals.ui.detail.ReferralDetailScreen
import dev.mathvicente.referrals.ui.referrals.ReferralsScreen

/**
 * A navegação da feature (system-design, Navegação): a lista e o detalhe, com rotas tipadas.
 *
 * Cada ViewModel é criado pela sua fábrica, com `viewModel { }` dentro da rota, e fica preso à entrada da
 * pilha. A lista continua na pilha enquanto o detalhe está aberto: voltar mantém os filtros, o olho e a
 * rolagem (RF-35). Cada abertura do detalhe cria um ViewModel novo.
 *
 * A seta e o "Voltar para a lista" voltam até a lista; um toque duplo nunca tira a lista da pilha. O voltar
 * do sistema (Android) e o gesto da borda (iOS) são tratados pelo próprio [NavHost].
 *
 * [onBack] é o destino da seta voltar da lista, dado por quem envolve a feature. Sem destino, a lista é a raiz e
 * não tem seta (UI-001, Anatomia).
 */
@Composable
internal fun ReferralsNavHost(
    referralsViewModel: () -> ReferralsViewModel,
    referralDetailViewModel: (ReferralDetailRoute) -> ReferralDetailViewModel,
    navController: NavHostController = rememberNavController(),
    onBack: (() -> Unit)? = null,
) {
    NavHost(navController = navController, startDestination = ReferralsRoute) {
        composable<ReferralsRoute> {
            ReferralsScreen(
                viewModel = viewModel { referralsViewModel() },
                onItemClick = { id, valuesHidden -> navController.navigate(ReferralDetailRoute(id, valuesHidden)) },
                onBack = onBack,
            )
        }
        composable<ReferralDetailRoute> { entry ->
            val route = entry.toRoute<ReferralDetailRoute>()
            ReferralDetailScreen(
                viewModel = viewModel { referralDetailViewModel(route) },
                onBack = { navController.popBackStack<ReferralsRoute>(inclusive = false) },
            )
        }
    }
}
