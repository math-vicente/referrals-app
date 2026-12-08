package dev.mathvicente.referrals.debug

import dev.mathvicente.referrals.data.FakeReferralsDataSource
import dev.mathvicente.referrals.data.InlineDispatcher
import dev.mathvicente.referrals.data.ReferralsRepositoryImpl
import dev.mathvicente.referrals.data.itemJson
import dev.mathvicente.referrals.data.listJson
import dev.mathvicente.referrals.domain.ReferralCalendar
import dev.mathvicente.referrals.presentation.referrals.ReferralsUiState
import dev.mathvicente.referrals.presentation.referrals.ReferralsViewModel
import dev.mathvicente.referrals.presentation.referralsViewModel
import dev.mathvicente.referrals.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent

/**
 * Prova que cada cenário de debug abre a lista no estado certo (plan.md, passo 7).
 *
 * Como o teste monta a tela:
 * - O `ReferralsViewModel` é real, com o repositório real.
 * - A fonte do cenário envolve uma fonte falsa, e o calendário é o do cenário.
 * - A fonte falsa tem uma indicação de 12/03/2026, às 11:42 em São Paulo.
 * - O arquivo real não é lido aqui. Os números dele ficam no verification.md.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DebugScenarioStatesTest {

    /** Apoio a CA-12 (verification 1.1): no Padrão, há indicação hoje, e a missão do dia fica oculta. */
    @Test
    fun givenDefaultScenario_whenOpening_thenLoadedWithoutDailyMission() = viewModelTest {
        val viewModel = openScenario(DebugScenario.DEFAULT)
        advanceUntilIdle()

        assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
        assertFalse(viewModel.state.value.isDailyMissionVisible)
    }

    /** CA-11 (RN-17, verification 2.1): no Sem indicação hoje, nenhuma indicação é de hoje, e a missão do dia aparece. */
    @Test
    fun givenNoReferralTodayScenario_whenOpening_thenDailyMissionIsVisible() = viewModelTest {
        val viewModel = openScenario(DebugScenario.NO_REFERRAL_TODAY)
        advanceUntilIdle()

        assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
        assertTrue(viewModel.state.value.isDailyMissionVisible)
    }

    /** CA-30 (RN-21, verification 3.1): o Primeira vez abre em Sem indicações, sem missão. */
    @Test
    fun givenFirstTimeScenario_whenOpening_thenEmpty() = viewModelTest {
        val viewModel = openScenario(DebugScenario.FIRST_TIME)
        advanceUntilIdle()

        assertEquals(ReferralsUiState.Content.Empty, viewModel.state.value.content)
        assertFalse(viewModel.state.value.isDailyMissionVisible)
    }

    /** CA-26 (RF-15, verification 4.1 e 4.3): o Erro e depois sucesso abre no Erro, e "Tentar novamente" mostra o conteúdo. */
    @Test
    fun givenErrorThenSuccessScenario_whenOpeningAndRetrying_thenErrorThenLoaded() = viewModelTest {
        val viewModel = openScenario(DebugScenario.ERROR_THEN_SUCCESS)
        advanceUntilIdle()
        assertEquals(ReferralsUiState.Content.Error, viewModel.state.value.content)

        viewModel.retry()
        advanceUntilIdle()

        assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
    }

    /** CA-25 (RF-14, verification 5.1): o Carregamento lento fica em Carregando por 2 s e depois mostra o conteúdo. */
    @Test
    fun givenSlowLoadingScenario_whenOpening_thenLoadingForTwoSecondsThenLoaded() = viewModelTest {
        val viewModel = openScenario(DebugScenario.SLOW_LOADING)

        advanceTimeBy(1_999.milliseconds)
        runCurrent()
        assertEquals(ReferralsUiState.Content.Loading, viewModel.state.value.content)

        advanceTimeBy(1.milliseconds)
        runCurrent()
        assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
    }

    /** Abre a lista no [scenario]: o ViewModel começa a ler na criação, no Main de teste. */
    private fun openScenario(scenario: DebugScenario): ReferralsViewModel {
        val source = scenario.dataSource(base = FakeReferralsDataSource(listJson(itemJson())))
        return referralsViewModel(
            repository = ReferralsRepositoryImpl(source, InlineDispatcher),
            calendar = ReferralCalendar(scenario.clock, scenario.timeZone),
        )
    }
}
