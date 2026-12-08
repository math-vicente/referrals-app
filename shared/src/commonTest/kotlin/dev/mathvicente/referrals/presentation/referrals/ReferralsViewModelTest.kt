package dev.mathvicente.referrals.presentation.referrals

import dev.mathvicente.referrals.data.FakeReferralsDataSource
import dev.mathvicente.referrals.data.InlineDispatcher
import dev.mathvicente.referrals.data.ReferralsRepositoryImpl
import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.referral
import dev.mathvicente.referrals.presentation.FakeAnalyticsTracker
import dev.mathvicente.referrals.presentation.FakeShareLauncher
import dev.mathvicente.referrals.presentation.PARTNER_LINK
import dev.mathvicente.referrals.presentation.referralsViewModel
import dev.mathvicente.referrals.presentation.repositoryOf
import dev.mathvicente.referrals.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.datetime.LocalDate

class ReferralsViewModelTest {

    private val invite = "invite|${PARTNER_LINK.url}"

    /** CA-25 (RN-21): com uma fonte lenta, a tela fica em Carregando, com os filtros no padrão, até o conteúdo chegar. */
    @Test
    fun givenSlowRepository_whenScreenOpens_thenLoadingUntilContentArrives() = viewModelTest {
        val repository = repositoryOf(referral("ind_001")).apply { latency = 2.seconds }
        val viewModel = referralsViewModel(repository)

        advanceTimeBy(1.seconds)
        assertEquals(ReferralsUiState.Content.Loading, viewModel.state.value.content)
        assertEquals(ReferralFilters.Default, viewModel.state.value.filters)

        advanceUntilIdle()
        assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
    }

    /** CA-26 (RN-21): a fonte falha uma vez; "Tentar novamente" volta para Carregando, relê e mostra o conteúdo. */
    @Test
    fun givenRepositoryFailingOnce_whenRetrying_thenErrorThenLoaded() = viewModelTest {
        val repository = repositoryOf(referral("ind_001")).apply { failure = ReferralsUnavailableException() }
        val viewModel = referralsViewModel(repository)
        advanceUntilIdle()
        assertEquals(ReferralsUiState.Content.Error, viewModel.state.value.content)

        repository.failure = null
        viewModel.retry()
        assertEquals(ReferralsUiState.Content.Loading, viewModel.state.value.content)
        advanceUntilIdle()

        assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
        assertEquals(2, repository.getReferralsCalls)
    }

    /** CA-27 (RN-21): a fonte falha sempre; depois de "Tentar novamente", o Erro volta, e a nova tentativa segue possível. */
    @Test
    fun givenRepositoryAlwaysFailing_whenRetrying_thenErrorAgain() = viewModelTest {
        val repository = repositoryOf().apply { failure = ReferralsUnavailableException() }
        val viewModel = referralsViewModel(repository)
        advanceUntilIdle()

        viewModel.retry()
        advanceUntilIdle()

        assertEquals(ReferralsUiState.Content.Error, viewModel.state.value.content)
        assertEquals(2, repository.getReferralsCalls)
    }

    /** CA-28 (RN-21): um JSON ilegível, pelo repositório real, leva a Erro, e não a Sem indicações. */
    @Test
    fun givenUnreadableJson_whenScreenOpens_thenErrorNotEmpty() = viewModelTest {
        val viewModel = referralsViewModel(ReferralsRepositoryImpl(FakeReferralsDataSource("{ não é json"), InlineDispatcher))
        advanceUntilIdle()

        assertEquals(ReferralsUiState.Content.Error, viewModel.state.value.content)
    }

    /** CA-30 (RN-21, RN-17): o arquivo `[]` leva a Sem indicações, sem missão do dia. */
    @Test
    fun givenEmptyFile_whenScreenOpens_thenEmptyWithoutMission() = viewModelTest {
        val viewModel = referralsViewModel(repositoryOf())
        advanceUntilIdle()

        assertEquals(ReferralsUiState.Content.Empty, viewModel.state.value.content)
        assertFalse(viewModel.state.value.isDailyMissionVisible)
    }

    /** CA-31 (RN-20): em Sem indicações, "Compartilhar meu link" abre o compartilhamento com o link do parceiro. */
    @Test
    fun givenEmpty_whenSharingFromEmptyState_thenShareOpensWithPartnerLink() = viewModelTest {
        val share = FakeShareLauncher()
        val viewModel = referralsViewModel(repositoryOf(), share = share)
        advanceUntilIdle()

        viewModel.shareLink(SharePlacement.EMPTY_STATE)
        advanceUntilIdle()

        assertEquals(listOf(invite), share.shared)
    }

    /** CA-29 (RN-22): no Erro, "Compartilhar meu link" funciona sem nenhuma indicação carregada. */
    @Test
    fun givenError_whenSharingFromErrorState_thenShareOpensWithPartnerLink() = viewModelTest {
        val share = FakeShareLauncher()
        val repository = repositoryOf().apply { failure = ReferralsUnavailableException() }
        val viewModel = referralsViewModel(repository, share = share)
        advanceUntilIdle()
        assertEquals(ReferralsUiState.Content.Error, viewModel.state.value.content)

        viewModel.shareLink(SharePlacement.ERROR_STATE)
        advanceUntilIdle()

        assertEquals(listOf(invite), share.shared)
    }

    /** CA-32 (RN-07, RN-21): indicações só de março e Mês atual com hoje em junho levam a Sem resultado, com os filtros. */
    @Test
    fun givenMarchReferralsAndTodayInJune_whenSelectingCurrentMonth_thenNoResultsKeepingFilters() = viewModelTest {
        val viewModel = referralsViewModel(marchOnly(), calendar = calendarAt(JUNE_15_NOON))
        advanceUntilIdle()

        viewModel.selectPeriod(PeriodFilter.CURRENT_MONTH)

        val state = viewModel.state.value
        assertEquals(ReferralsUiState.Content.NoResults, state.content)
        assertEquals(PeriodFilter.CURRENT_MONTH, state.filters.period)
        assertTrue(state.filters.isActive)
    }

    /** CA-33 (RN-08): em Sem resultado, "Limpar filtros" volta os filtros ao padrão, e a lista aparece. */
    @Test
    fun givenNoResults_whenClearingFilters_thenDefaultFiltersAndLoaded() = viewModelTest {
        val viewModel = referralsViewModel(marchOnly(), calendar = calendarAt(JUNE_15_NOON))
        advanceUntilIdle()
        viewModel.selectPeriod(PeriodFilter.CURRENT_MONTH)

        viewModel.clearFilters()

        val state = viewModel.state.value
        assertEquals(ReferralFilters.Default, state.filters)
        val loaded = assertIs<ReferralsUiState.Content.Loaded>(state.content)
        assertEquals(2, loaded.groups.sumOf { it.items.size })
    }

    /** CA-11 (RN-17): sem nenhuma indicação de hoje, a missão do dia aparece. */
    @Test
    fun givenNoReferralToday_whenLoaded_thenDailyMissionVisible() = viewModelTest {
        val viewModel = referralsViewModel(repositoryOf(referral("ind_001", "2026-03-11T14:00:00Z")))
        advanceUntilIdle()

        assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
        assertTrue(viewModel.state.value.isDailyMissionVisible)
    }

    /** CA-12 (RN-17): com uma indicação de hoje e o período Mês anterior, a missão continua oculta. */
    @Test
    fun givenReferralTodayAndPreviousMonth_whenFiltering_thenMissionStaysHidden() = viewModelTest {
        val repository = repositoryOf(referral("ind_001"), referral("ind_002", "2026-02-20T14:00:00Z"))
        val viewModel = referralsViewModel(repository)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isDailyMissionVisible)

        viewModel.selectPeriod(PeriodFilter.PREVIOUS_MONTH)

        val loaded = assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
        assertEquals(listOf("ind_002"), loaded.groups.flatMap { it.items }.map { it.id })
        assertFalse(viewModel.state.value.isDailyMissionVisible)
    }

    /** CA-13 (RN-20): com a missão visível, "Compartilhar meu link" abre o compartilhamento com o link do parceiro. */
    @Test
    fun givenMissionVisible_whenSharingFromMission_thenShareOpensWithPartnerLink() = viewModelTest {
        val share = FakeShareLauncher()
        val viewModel = referralsViewModel(repositoryOf(referral("ind_001", "2026-03-11T14:00:00Z")), share = share)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isDailyMissionVisible)

        viewModel.shareLink(SharePlacement.DAILY_MISSION)
        advanceUntilIdle()

        assertEquals(listOf(invite), share.shared)
    }

    /**
     * CA-09 (RN-16): o olho marca os valores como ocultos, e as quantidades continuam iguais.
     * O estado guarda o texto formatado; a máscara "R$ ••••" é do `MoneyText`, na UI (system-design).
     */
    @Test
    fun givenLoaded_whenTogglingEye_thenValuesHiddenAndCountsUnchanged() = viewModelTest {
        val viewModel = referralsViewModel(repositoryOf(referral("ind_001"), referral("ind_002")))
        advanceUntilIdle()
        val before = viewModel.state.value
        assertFalse(before.areValuesHidden)

        viewModel.toggleValuesVisibility()

        val after = viewModel.state.value
        assertTrue(after.areValuesHidden)
        assertEquals(before.content, after.content)
        assertEquals(2, assertIs<ReferralsUiState.Content.Loaded>(after.content).summary.count)

        viewModel.toggleValuesVisibility()
        assertFalse(viewModel.state.value.areValuesHidden)
    }

    /** CA-10 (RN-16): com os valores ocultos, trocar o período mantém os valores ocultos. */
    @Test
    fun givenValuesHidden_whenChangingPeriod_thenValuesStayHidden() = viewModelTest {
        val viewModel = referralsViewModel(repositoryOf(referral("ind_001")))
        advanceUntilIdle()
        viewModel.toggleValuesVisibility()

        viewModel.selectPeriod(PeriodFilter.LAST_30_DAYS)
        viewModel.selectStatus(StatusFilter.Only(ReferralStatus.PENDING))

        assertTrue(viewModel.state.value.areValuesHidden)
    }

    /** CA-10 (RN-16): sair da tela e voltar cria um ViewModel novo, que abre com os valores visíveis. */
    @Test
    fun givenValuesHidden_whenScreenReopens_thenValuesVisible() = viewModelTest {
        val repository = repositoryOf(referral("ind_001"))
        val first = referralsViewModel(repository)
        advanceUntilIdle()
        first.toggleValuesVisibility()
        assertTrue(first.state.value.areValuesHidden)

        val reopened = referralsViewModel(repository)
        advanceUntilIdle()

        assertFalse(reopened.state.value.areValuesHidden)
    }

    /**
     * RN-09, RN-10, RN-12, RN-13: o conteúdo leva o resumo de Válidas e os grupos do dia, em ordem,
     * com o dinheiro e a data já formatados pelos formatadores injetados.
     */
    @Test
    fun givenLoad_whenLoaded_thenSummaryAndGroupsAreFormatted() = viewModelTest {
        val today = referral("ind_001", "2026-03-12T14:00:00Z", cents = 31_000)
        val yesterdayValid = referral("ind_002", "2026-03-11T14:00:00Z", cents = 12_000)
        val yesterdayPending = referral("ind_003", "2026-03-11T15:00:00Z", ReferralStatus.PENDING, cents = 50_000)
            .copy(name = null, product = null)
        val viewModel = referralsViewModel(repositoryOf(yesterdayValid, today, yesterdayPending))
        advanceUntilIdle()

        val loaded = assertIs<ReferralsUiState.Content.Loaded>(viewModel.state.value.content)
        assertEquals(SummaryUi(ReferralStatus.VALID, count = 2, totalText = "¤43000"), loaded.summary)
        assertEquals(
            listOf(
                DayGroupUi(LocalDate(2026, 3, 12), "long:2026-03-12", isToday = true, items = listOf(itemOf(today, "¤31000"))),
                DayGroupUi(
                    LocalDate(2026, 3, 11),
                    "long:2026-03-11",
                    isToday = false,
                    items = listOf(itemOf(yesterdayPending, "¤50000"), itemOf(yesterdayValid, "¤12000")),
                ),
            ),
            loaded.groups,
        )
    }

    /**
     * RN-11 (apoia CA-24): em qualquer combinação de filtros, a quantidade do resumo é igual ao número de itens
     * da lista com o status do resumo, e a troca de filtro nunca relê a fonte.
     */
    @Test
    fun givenAnyFilterCombination_whenSelecting_thenSummaryMatchesListAndSourceReadOnce() = viewModelTest {
        val repository = repositoryOf(
            referral("ind_001", "2026-03-12T14:00:00Z", ReferralStatus.VALID),
            referral("ind_002", "2026-03-02T14:00:00Z", ReferralStatus.PENDING),
            referral("ind_003", "2026-02-20T14:00:00Z", ReferralStatus.VALID),
            referral("ind_004", "2026-01-05T14:00:00Z", ReferralStatus.REVERSED),
            referral("ind_005", "2025-10-01T14:00:00Z", ReferralStatus.UNKNOWN),
            referral("ind_006", "2026-03-01T01:30:17Z", ReferralStatus.PENDING),
        )
        val viewModel = referralsViewModel(repository)
        advanceUntilIdle()

        val statuses = listOf(StatusFilter.All) +
            ReferralStatus.entries.filter { it != ReferralStatus.UNKNOWN }.map { StatusFilter.Only(it) }
        for (status in statuses) {
            for (period in PeriodFilter.entries) {
                viewModel.selectStatus(status)
                viewModel.selectPeriod(period)
                val state = viewModel.state.value
                assertEquals(ReferralFilters(status, period), state.filters)
                when (val content = state.content) {
                    is ReferralsUiState.Content.Loaded -> {
                        val items = content.groups.flatMap { it.items }
                        assertEquals(items.count { it.status == content.summary.status }, content.summary.count, "$status $period")
                    }
                    ReferralsUiState.Content.NoResults -> Unit
                    else -> error("estado inesperado em $status $period: $content")
                }
            }
        }
        assertEquals(1, repository.getReferralsCalls)
    }

    /** Ponto 4 da etapa 1 (analytics.md): sem lista carregada, a tela não mostra filtros, e as funções de filtro não mudam nada. */
    @Test
    fun givenLoadingOrErrorOrEmpty_whenSelectingFilters_thenNothingChanges() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val slow = repositoryOf(referral("ind_001")).apply { latency = 2.seconds }
        val failing = repositoryOf().apply { failure = ReferralsUnavailableException() }
        val loading = referralsViewModel(slow, analytics = analytics)
        val error = referralsViewModel(failing, analytics = analytics)
        val empty = referralsViewModel(repositoryOf(), analytics = analytics)
        advanceTimeBy(1.seconds)

        for (viewModel in listOf(loading, error, empty)) {
            val before = viewModel.state.value
            viewModel.selectStatus(StatusFilter.Only(ReferralStatus.PENDING))
            viewModel.selectPeriod(PeriodFilter.CURRENT_MONTH)
            viewModel.clearFilters()
            assertEquals(before, viewModel.state.value)
        }
        assertEquals(ReferralsUiState.Content.Loading, loading.state.value.content)
        assertEquals(ReferralsUiState.Content.Error, error.state.value.content)
        assertEquals(ReferralsUiState.Content.Empty, empty.state.value.content)
        assertTrue(analytics.events.none { it is AnalyticsEvent.ReferralsFilterApplied })
    }

    private fun marchOnly() = repositoryOf(
        referral("ind_001", "2026-03-05T14:00:00Z"),
        referral("ind_002", "2026-03-10T14:00:00Z", ReferralStatus.PENDING),
    )

    private fun itemOf(referral: Referral, amountText: String) = ReferralItemUi(
        id = referral.id,
        name = referral.name,
        product = referral.product,
        channel = referral.channel,
        paymentMethod = referral.paymentMethod,
        status = referral.status,
        amountText = amountText,
    )

    private companion object {
        /** 15/06/2026 às 12:00 em São Paulo. */
        const val JUNE_15_NOON = "2026-06-15T15:00:00Z"
    }
}
