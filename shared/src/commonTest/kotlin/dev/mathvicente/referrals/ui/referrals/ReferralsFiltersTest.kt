package dev.mathvicente.referrals.ui.referrals

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.ui.components.FilterSheetKind
import kotlin.test.Test
import kotlin.test.assertEquals

/** A barra de filtros e as folhas (REQ-002), sobre o [ReferralsContent] sem estado. */
@OptIn(ExperimentalTestApi::class)
class ReferralsFiltersTest {

    /** Apoio a RF-07, RF-08 e RF-11: cada chip abre a sua folha, e o funil abre a folha Filtros. */
    @Test
    fun givenLoaded_whenTappingChipsAndFunnel_thenOpensMatchingSheet() = runComposeUiTest {
        val recorder = setReferralsContent(loadedState())

        onNodeWithContentDescription("Período, Todo o período").performClick()
        onNodeWithContentDescription("Status, Todos").performClick()
        onNodeWithContentDescription("Filtros").performClick()

        assertEquals(listOf(FilterSheetKind.PERIOD, FilterSheetKind.STATUS, FilterSheetKind.ALL), recorder.openedSheets)
    }

    /**
     * Apoio a CA-17 (RF-07, RF-09): a folha de período tem só as 6 opções de período, com a atual selecionada.
     * O toque numa opção aplica o período e fecha a folha.
     */
    @Test
    fun givenPeriodSheetOpen_whenTappingOption_thenSelectsPeriodAndDismisses() = runComposeUiTest {
        val recorder = setReferralsContent(loadedState(), openSheet = FilterSheetKind.PERIOD)

        onNode(hasText("Período") and isHeading).assertIsDisplayed()
        onAllNodes(isOption).assertCountEquals(6)
        onNode(hasText("Todo o período") and isOption).assertIsSelected()
        onNode(hasText("Mês atual") and isOption).assertIsNotSelected()
        onNodeWithText("Todos").assertDoesNotExist()

        onNode(hasText("Mês atual") and isOption).performClick()

        assertEquals(listOf(PeriodFilter.CURRENT_MONTH), recorder.periods)
        assertEquals(1, recorder.dismissals)
    }

    /**
     * Apoio a CA-16 (RF-08, RF-09): a folha de status tem Todos e os 5 status, sem "Em atualização" (RN-02).
     * O toque numa opção aplica o status e fecha a folha.
     */
    @Test
    fun givenStatusSheetOpen_whenTappingOption_thenSelectsStatusAndDismisses() = runComposeUiTest {
        val recorder = setReferralsContent(loadedState(), openSheet = FilterSheetKind.STATUS)

        onAllNodes(isOption).assertCountEquals(6)
        onNode(hasText("Todos") and isOption).assertIsSelected()
        listOf("Válida", "Pendente", "Em análise", "Estornada", "Inválida").forEach { label ->
            onNode(hasText(label) and isOption).assertExists()
        }
        onNode(hasText("Em atualização") and isOption).assertDoesNotExist()
        onNode(hasText("Mês atual") and isOption).assertDoesNotExist()

        onNode(hasText("Pendente") and isOption).performClick()

        assertEquals(listOf<StatusFilter>(StatusFilter.Only(ReferralStatus.PENDING)), recorder.statuses)
        assertEquals(1, recorder.dismissals)
    }

    /** Apoio a CA-23 (RF-11, RF-12): a folha Filtros tem os dois grupos e "Limpar filtros", que limpa e fecha. */
    @Test
    fun givenFiltersSheetOpen_whenTappingClear_thenClearsAndDismisses() = runComposeUiTest {
        val filters = ReferralFilters(StatusFilter.Only(ReferralStatus.PENDING), PeriodFilter.CURRENT_MONTH)
        val recorder = setReferralsContent(loadedState(filters = filters), openSheet = FilterSheetKind.ALL)

        onNode(hasText("Filtros") and isHeading).assertIsDisplayed()
        onNode(hasText("Período") and isHeading).assertExists()
        onNode(hasText("Status") and isHeading).assertExists()
        onAllNodes(isOption).assertCountEquals(12)
        onNode(hasText("Mês atual") and isOption).assertIsSelected()
        onNode(hasText("Pendente") and isOption).assertIsSelected()

        onNodeWithText("Limpar filtros").performScrollTo().performClick()

        assertEquals(1, recorder.clears)
        assertEquals(1, recorder.dismissals)
    }

    /**
     * Apoio a CA-15, CA-16 e CA-23 (RF-10, RF-23): os chips leem o filtro e a seleção, o funil diz se há filtro
     * ativo, e o olho diz a ação. O toque no olho chama a troca.
     */
    @Test
    fun givenActiveFiltersAndHiddenValues_whenRendered_thenControlsDescribeSelection() = runComposeUiTest {
        val state = mutableStateOf(loadedState())
        val recorder = setReferralsContent(state)

        onNodeWithContentDescription("Período, Todo o período").assertIsDisplayed()
        onNodeWithContentDescription("Status, Todos").assertIsDisplayed()
        onNodeWithContentDescription("Filtros").assertIsDisplayed()
        onNodeWithContentDescription("Ocultar valores").assertIsDisplayed()

        state.value = loadedState(
            filters = ReferralFilters(StatusFilter.Only(ReferralStatus.PENDING), PeriodFilter.CURRENT_MONTH),
            valuesHidden = true,
        )
        waitForIdle()

        onNodeWithContentDescription("Período, Mês atual").assertIsDisplayed()
        onNodeWithContentDescription("Status, Pendente").assertIsDisplayed()
        onNodeWithContentDescription("Filtros, com filtros ativos").assertIsDisplayed()
        onNodeWithContentDescription("Mostrar valores").assertIsDisplayed().performClick()

        assertEquals(1, recorder.toggles)
    }
}
