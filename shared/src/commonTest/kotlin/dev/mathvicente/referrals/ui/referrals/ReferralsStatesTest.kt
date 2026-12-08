package dev.mathvicente.referrals.ui.referrals

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.presentation.referrals.ReferralsContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Os 5 estados da tela (REQ-003), sobre o [ReferralsContent] sem estado. O teste de ViewModel prova a transição;
 * este prova o que cada estado desenha e que cada botão chama a função certa.
 */
@OptIn(ExperimentalTestApi::class)
class ReferralsStatesTest {

    /**
     * CA-25 (RF-14): no Carregando, aparecem o skeleton, anunciado uma vez, e os filtros desabilitados. Quando o
     * conteúdo chega, o resumo e a lista ocupam o lugar do skeleton.
     */
    @Test
    fun givenLoading_whenContentArrives_thenSkeletonIsReplacedBySummaryAndList() = runComposeUiTest {
        val state = mutableStateOf(stateOf(ReferralsContent.Loading))
        setReferralsContent(state)

        onAllNodes(hasContentDescription("Carregando indicações")).assertCountEquals(1)
        assertTrue(onNodeWithContentDescription("Carregando indicações").fetchSemanticsNode().children.isEmpty())
        onNodeWithContentDescription("Período, Todo o período").assertIsDisplayed().assertIsNotEnabled()
        onNodeWithContentDescription("Status, Todos").assertIsNotEnabled()
        onNodeWithContentDescription("Filtros").assertIsNotEnabled()
        onNodeWithContentDescription("Ocultar valores").assertIsNotEnabled()

        state.value = loadedState()
        waitForIdle()

        onNodeWithContentDescription("Carregando indicações").assertDoesNotExist()
        onNodeWithContentDescription(SUMMARY_SENTENCE).assertIsDisplayed()
        onNodeWithContentDescription(ITEM_SENTENCE).assertIsDisplayed()
        onNodeWithContentDescription("Período, Todo o período").assertIsEnabled()
    }

    /** CA-26 (RF-15): no Erro, "Tentar novamente" chama a nova leitura; quando o conteúdo chega, a lista aparece. */
    @Test
    fun givenError_whenTappingRetryAndContentArrives_thenRetryCalledAndListShown() = runComposeUiTest {
        val state = mutableStateOf(stateOf(ReferralsContent.Error))
        val recorder = setReferralsContent(state)

        onNodeWithText("Tentar novamente").performClick()
        assertEquals(1, recorder.retries)

        state.value = loadedState()
        waitForIdle()

        onNodeWithText("Tentar novamente").assertDoesNotExist()
        onNodeWithContentDescription(ITEM_SENTENCE).assertIsDisplayed()
    }

    /** CA-27 (RF-15): se a nova tentativa também falha, o Erro volta, com "Tentar novamente" disponível. */
    @Test
    fun givenError_whenRetryFailsAgain_thenErrorStaysWithRetryEnabled() = runComposeUiTest {
        val state = mutableStateOf(stateOf(ReferralsContent.Error))
        val recorder = setReferralsContent(state)

        onNodeWithText("Tentar novamente").performClick()
        assertEquals(1, recorder.retries)
        state.value = stateOf(ReferralsContent.Loading)
        waitForIdle()
        state.value = stateOf(ReferralsContent.Error)
        waitForIdle()

        onNodeWithText("Tentar novamente").assertIsDisplayed().assertIsEnabled()
    }

    /** CA-28 (RN-21): o Erro mostra o título e o texto do Erro, e nunca a mensagem do Sem indicações. */
    @Test
    fun givenError_whenRendered_thenShowsErrorNotEmptyState() = runComposeUiTest {
        setReferralsContent(stateOf(ReferralsContent.Error))

        onNode(hasText("Não foi possível carregar suas indicações") and isHeading).assertIsDisplayed()
        onNodeWithText("Tente novamente em instantes.").assertIsDisplayed()
        onNodeWithText("Sua primeira indicação começa aqui").assertDoesNotExist()
        onNodeWithContentDescription("Período", substring = true).assertDoesNotExist()
    }

    /** CA-29 (RN-22): no Erro, o botão secundário "Compartilhar meu link" compartilha a partir do Erro. */
    @Test
    fun givenError_whenTappingShareLink_thenSharesFromErrorState() = runComposeUiTest {
        val recorder = setReferralsContent(stateOf(ReferralsContent.Error))

        onNodeWithText("Compartilhar meu link").assertIsDisplayed().performClick()

        assertEquals(listOf(SharePlacement.ERROR_STATE), recorder.shares)
    }

    /** CA-30 (RF-16): Sem indicações mostra o convite e o botão de compartilhar, sem filtros, resumo ou missão. */
    @Test
    fun givenEmpty_whenRendered_thenShowsInviteWithoutFiltersOrSummary() = runComposeUiTest {
        setReferralsContent(stateOf(ReferralsContent.Empty).copy(isDailyMissionVisible = false))

        onNode(hasText("Sua primeira indicação começa aqui") and isHeading).assertIsDisplayed()
        onNodeWithText(
            "Compartilhe seu link com um cliente. Quando ele contratar, você acompanha tudo por aqui e vê quanto vai receber.",
        ).assertIsDisplayed()
        onNodeWithText("Compartilhar meu link").assertIsDisplayed()
        onNodeWithContentDescription("Período", substring = true).assertDoesNotExist()
        onNodeWithContentDescription("Status", substring = true).assertDoesNotExist()
        onNodeWithContentDescription("Filtros", substring = true).assertDoesNotExist()
        onNodeWithContentDescription("Ocultar valores").assertDoesNotExist()
        onNodeWithText("Valor total", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("Missão do dia").assertDoesNotExist()
    }

    /** CA-31 (RN-20): em Sem indicações, "Compartilhar meu link" compartilha a partir do Sem indicações. */
    @Test
    fun givenEmpty_whenTappingShareLink_thenSharesFromEmptyState() = runComposeUiTest {
        val recorder = setReferralsContent(stateOf(ReferralsContent.Empty))

        onNodeWithText("Compartilhar meu link").performClick()

        assertEquals(listOf(SharePlacement.EMPTY_STATE), recorder.shares)
    }

    /** CA-32 (RF-17): Sem resultado mantém os filtros visíveis e mostra a mensagem com o período e "Limpar filtros". */
    @Test
    fun givenNoResultsWithCurrentMonth_whenRendered_thenShowsFiltersMessageAndClearButton() = runComposeUiTest {
        setReferralsContent(noResultsState(period = PeriodFilter.CURRENT_MONTH))

        onNodeWithContentDescription("Período, Mês atual").assertIsDisplayed().assertIsEnabled()
        onNodeWithContentDescription("Status, Todos").assertIsDisplayed()
        onNode(hasText("Nenhuma indicação encontrada") and isHeading).assertIsDisplayed()
        onNodeWithText("Não há indicações no mês atual.").assertIsDisplayed()
        onNodeWithText("Limpar filtros").assertIsDisplayed()
        onNodeWithText("Valor total", useUnmergedTree = true).assertDoesNotExist()
    }

    /** Apoio a CA-32 (RF-17): com status e período, a mensagem cita os dois, e a missão visível continua na tela. */
    @Test
    fun givenNoResultsWithStatusAndPeriodAndMission_whenRendered_thenMessageNamesBothAndMissionShown() =
        runComposeUiTest {
            setReferralsContent(
                noResultsState(
                    status = StatusFilter.Only(ReferralStatus.PENDING),
                    period = PeriodFilter.PREVIOUS_MONTH,
                    dailyMission = true,
                ),
            )

            onNodeWithText("Não há indicações com status Pendente no mês anterior.").assertIsDisplayed()
            onNode(hasText("Missão do dia") and isHeading).assertIsDisplayed()
            onNodeWithContentDescription("Status, Pendente").assertIsDisplayed()
        }

    /** CA-33 (RF-12): em Sem resultado, "Limpar filtros" chama a limpeza; com os filtros no padrão, a lista aparece. */
    @Test
    fun givenNoResults_whenTappingClearFilters_thenClearCalledAndListShown() = runComposeUiTest {
        val state = mutableStateOf(noResultsState(period = PeriodFilter.CURRENT_MONTH))
        val recorder = setReferralsContent(state)

        onNodeWithText("Limpar filtros").performClick()
        assertEquals(1, recorder.clears)

        state.value = loadedState()
        waitForIdle()

        onNodeWithContentDescription(ITEM_SENTENCE).assertIsDisplayed()
        onNodeWithContentDescription("Período, Todo o período").assertIsDisplayed()
        onNodeWithContentDescription("Status, Todos").assertIsDisplayed()
        onNodeWithText("Limpar filtros").assertDoesNotExist()
    }
}
