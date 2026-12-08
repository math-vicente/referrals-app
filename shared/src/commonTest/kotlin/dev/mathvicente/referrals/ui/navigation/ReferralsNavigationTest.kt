package dev.mathvicente.referrals.ui.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.referral
import dev.mathvicente.referrals.presentation.detailViewModel
import dev.mathvicente.referrals.presentation.referralsViewModel
import dev.mathvicente.referrals.presentation.repositoryOf
import dev.mathvicente.referrals.ui.referrals.isHeading
import dev.mathvicente.referrals.ui.referrals.isOption
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Prova a navegação entre a lista e o detalhe (REQ-005, system-design, Navegação), sobre o [ReferralsNavHost].
 *
 * É um teste de integração (ADR-0004, system-design, Testes):
 * - Os ViewModels são reais, montados pelas fixtures com fakes, use cases reais e relógio fixo, sem o `AppContainer`.
 * - O que se prova é o escopo do ViewModel na entrada da pilha: quando ele é criado e quando é mantido.
 *   Um estado montado à mão fora do `NavHost` não provaria isso.
 */
@OptIn(ExperimentalTestApi::class)
class ReferralsNavigationTest {

    /** CA-44 (RF-30): o toque numa indicação da lista abre o detalhe com o nome dela na barra. */
    @Test
    fun givenList_whenTappingItem_thenDetailOpensWithNameInBar() = runComposeUiTest {
        val recorder = setNavHost()

        item("1").performClick()

        awaitNode(hasText("Cliente 1") and isHeading).assertIsDisplayed()
        assertEquals(listOf(ReferralDetailRoute("1", valuesHidden = false)), recorder.detailRoutes)
    }

    /** Apoio a CA-49 (RF-34): a rota leva o olho da lista, e o detalhe abre com o valor mascarado. */
    @Test
    fun givenHiddenValuesOnList_whenOpeningDetail_thenRouteCarriesHiddenValues() = runComposeUiTest {
        val recorder = setNavHost()

        onNodeWithContentDescription("Ocultar valores").performClick()
        item("1").performClick()

        awaitNode(hasText("Cliente 1") and isHeading)
        assertEquals(listOf(ReferralDetailRoute("1", valuesHidden = true)), recorder.detailRoutes)
        onNodeWithContentDescription("Pendente, valor oculto").assertIsDisplayed()
    }

    /**
     * CA-50 (RF-35, RN-16): com um filtro ativo e os valores ocultos, abrir o detalhe e voltar mostra a lista com
     * os mesmos filtros e o mesmo olho. O ViewModel da lista é o mesmo: a fábrica foi chamada uma vez só.
     */
    @Test
    fun givenActiveFilterAndHiddenValues_whenOpeningDetailAndGoingBack_thenListKeepsFiltersAndValues() = runComposeUiTest {
        val recorder = setNavHost()

        onNodeWithContentDescription("Status, Todos").performClick()
        awaitNode(hasText("Pendente") and isOption).performClick()
        awaitNode(hasContentDescription("Status, Pendente"))
        onNodeWithContentDescription("Ocultar valores").performClick()
        item("1").performClick()
        awaitNode(hasText("Cliente 1") and isHeading)
        onNodeWithContentDescription("Voltar").performClick()

        awaitNode(hasContentDescription("Status, Pendente")).assertIsDisplayed()
        onNodeWithContentDescription("Filtros, com filtros ativos").assertIsDisplayed()
        onNodeWithContentDescription("Mostrar valores").assertIsDisplayed()
        onNodeWithContentDescription("Indicações pendentes, 10. Valor total, valor oculto").assertIsDisplayed()
        assertEquals(1, recorder.listCreations)
    }

    /** RF-35 (apoia CA-50): voltar do detalhe mantém a posição de rolagem da lista. */
    @Test
    fun givenScrolledList_whenOpeningDetailAndGoingBack_thenKeepsScrollPosition() = runComposeUiTest {
        setNavHost()

        onNode(hasScrollToKeyAction()).performScrollToKey("18")
        val before = item("18").assertIsDisplayed().getUnclippedBoundsInRoot()
        item("18").performClick()
        awaitNode(hasText("Cliente 18") and isHeading)
        onNodeWithContentDescription("Voltar").performClick()

        val after = awaitNode(hasContentDescription("Cliente 18,", substring = true))
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue((after.top - before.top).value in -1f..1f, "a lista voltou em outra posição: ${before.top} → ${after.top}")
    }

    /** O item da indicação [id] na lista, pela frase lida ("Cliente 1, …"). */
    private fun ComposeUiTest.item(id: String) =
        awaitNode(hasContentDescription("Cliente $id,", substring = true))

    /** Espera o nó aparecer: os ViewModels publicam o estado pelo `viewModelScope`. */
    private fun ComposeUiTest.awaitNode(matcher: SemanticsMatcher) = run {
        waitUntil(timeoutMillis = 5_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        onNode(matcher)
    }

    /**
     * Mostra o [ReferralsNavHost] com 20 indicações de hoje: as de `id` ímpar são Pendentes, e as pares, Válidas.
     * Se a plataforma do teste não fornecer um dono de ViewModels, o teste fornece um.
     */
    private fun ComposeUiTest.setNavHost(): NavRecorder {
        val recorder = NavRecorder()
        val repository = repositoryOf(
            *(1..20).map { id ->
                referral(id = "$id", status = if (id % 2 == 1) ReferralStatus.PENDING else ReferralStatus.VALID)
            }.toTypedArray(),
        )
        setContent {
            val owner = LocalViewModelStoreOwner.current ?: remember { TestViewModelStoreOwner() }
            CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                ReferralsTheme {
                    ReferralsNavHost(
                        referralsViewModel = {
                            recorder.listCreations++
                            referralsViewModel(repository)
                        },
                        referralDetailViewModel = { route ->
                            recorder.detailRoutes += route
                            detailViewModel(route.id, repository, valuesHidden = route.valuesHidden)
                        },
                    )
                }
            }
        }
        return recorder
    }

    private class NavRecorder {
        var listCreations = 0
        val detailRoutes = mutableListOf<ReferralDetailRoute>()
    }

    private class TestViewModelStoreOwner : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }
}
