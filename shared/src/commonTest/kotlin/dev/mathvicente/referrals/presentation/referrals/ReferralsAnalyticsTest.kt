package dev.mathvicente.referrals.presentation.referrals

import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.data.ConsoleAnalyticsTracker
import dev.mathvicente.referrals.data.FakeReferralsDataSource
import dev.mathvicente.referrals.data.InlineDispatcher
import dev.mathvicente.referrals.data.ReferralsRepositoryImpl
import dev.mathvicente.referrals.data.itemJson
import dev.mathvicente.referrals.data.listJson
import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralLinkShared
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralsFilterApplied
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralsScreenViewed
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralsScreenViewed.Content
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.domain.referral
import dev.mathvicente.referrals.presentation.FakeAnalyticsTracker
import dev.mathvicente.referrals.presentation.FakeShareLauncher
import dev.mathvicente.referrals.presentation.PARTNER_LINK
import dev.mathvicente.referrals.presentation.detailViewModel
import dev.mathvicente.referrals.presentation.referralsViewModel
import dev.mathvicente.referrals.presentation.repositoryOf
import dev.mathvicente.referrals.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle

class ReferralsAnalyticsTest {

    /** CA-52: ao sair de Carregando, `referrals_screen_viewed` dispara uma vez, com o conteúdo, a missão e as 3 contagens. */
    @Test
    fun givenLoadSucceeds_whenLeavingLoading_thenScreenViewedOnceWithContentAndCounts() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val repository = repositoryOf(
            referral("ind_001", "2026-03-11T14:00:00Z"),
            referral("ind_002", "2026-03-10T14:00:00Z"),
            discarded = 3,
        )
        val viewModel = referralsViewModel(repository, analytics = analytics)
        advanceUntilIdle()

        viewModel.selectPeriod(PeriodFilter.CURRENT_MONTH)
        viewModel.toggleValuesVisibility()
        viewModel.shareLink(SharePlacement.DAILY_MISSION)
        advanceUntilIdle()

        assertEquals(
            listOf(ReferralsScreenViewed(Content.LOADED, dailyMissionVisible = true, 2, 0, 3)),
            analytics.events.filterIsInstance<ReferralsScreenViewed>(),
        )
    }

    /** CA-52: o arquivo `[]` registra `content=empty`, sem missão e com as contagens em 0. */
    @Test
    fun givenEmptyFile_whenLeavingLoading_thenScreenViewedEmpty() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        referralsViewModel(repositoryOf(), analytics = analytics)
        advanceUntilIdle()

        assertEquals<List<AnalyticsEvent>>(listOf(ReferralsScreenViewed(Content.EMPTY, false, 0, 0, 0)), analytics.events)
    }

    /** CA-52 (analytics.md): o evento sai em cada leitura; Erro leva contagens em 0, e a nova tentativa registra o conteúdo. */
    @Test
    fun givenErrorThenRetrySucceeds_whenLoading_thenScreenViewedOncePerAttempt() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val repository = repositoryOf(referral("ind_001")).apply { failure = ReferralsUnavailableException() }
        val viewModel = referralsViewModel(repository, analytics = analytics)
        advanceUntilIdle()

        repository.failure = null
        viewModel.retry()
        advanceUntilIdle()

        assertEquals<List<AnalyticsEvent>>(
            listOf(
                ReferralsScreenViewed(Content.ERROR, false, 0, 0, 0),
                ReferralsScreenViewed(Content.LOADED, false, 1, 0, 0),
            ),
            analytics.events,
        )
    }

    /** CA-53: um item de status desconhecido e um item sem `amount` dão `unknown_count=1` e `discarded_count=1`. */
    @Test
    fun givenFileWithUnknownStatusAndMissingAmount_whenLoaded_thenUnknownOneDiscardedOne() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val json = listJson(
            itemJson(),
            itemJson("id" to "\"ind_002\"", "status" to "\"CHARGEBACK\""),
            itemJson("id" to "\"ind_003\"", "amount" to null),
        )
        referralsViewModel(ReferralsRepositoryImpl(FakeReferralsDataSource(json), InlineDispatcher), analytics = analytics)
        advanceUntilIdle()

        assertEquals<List<AnalyticsEvent>>(listOf(ReferralsScreenViewed(Content.LOADED, false, 2, 1, 1)), analytics.events)
    }

    /** CA-54 (RN-11): escolher Pendente registra `filter=status`, `value=pending` e o tamanho do recorte. */
    @Test
    fun givenLoaded_whenSelectingPending_thenFilterAppliedWithPendingAndResultCount() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val repository = repositoryOf(
            referral("ind_001", status = ReferralStatus.PENDING),
            referral("ind_002", status = ReferralStatus.PENDING),
            referral("ind_003", status = ReferralStatus.VALID),
        )
        val viewModel = referralsViewModel(repository, analytics = analytics)
        advanceUntilIdle()

        viewModel.selectStatus(StatusFilter.Only(ReferralStatus.PENDING))

        assertEquals(ReferralsFilterApplied.Status(StatusFilter.Only(ReferralStatus.PENDING), 2), analytics.events.last())
    }

    /** CA-54 (RN-11): escolher um período registra `filter=period`, com o código do período e o tamanho do recorte. */
    @Test
    fun givenLoaded_whenSelectingCurrentMonth_thenFilterAppliedWithPeriodCode() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val repository = repositoryOf(referral("ind_001", "2026-03-05T14:00:00Z"), referral("ind_002", "2026-02-05T14:00:00Z"))
        val viewModel = referralsViewModel(repository, analytics = analytics)
        advanceUntilIdle()

        viewModel.selectPeriod(PeriodFilter.CURRENT_MONTH)

        assertEquals(ReferralsFilterApplied.Period(PeriodFilter.CURRENT_MONTH, 1), analytics.events.last())
    }

    /** CA-55 (RN-08): "Limpar filtros" com um filtro ativo registra `filter=clear`, com o tamanho do recorte padrão. */
    @Test
    fun givenActiveFilter_whenClearingFilters_thenFilterAppliedClear() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val repository = repositoryOf(
            referral("ind_001"),
            referral("ind_002", status = ReferralStatus.PENDING),
            referral("ind_003", "2026-01-05T14:00:00Z"),
        )
        val viewModel = referralsViewModel(repository, analytics = analytics)
        advanceUntilIdle()
        viewModel.selectStatus(StatusFilter.Only(ReferralStatus.PENDING))

        viewModel.clearFilters()

        assertEquals(ReferralsFilterApplied.Cleared(3), analytics.events.last())
    }

    /** analytics.md: escolher a opção já selecionada, ou limpar com os filtros no padrão, não registra evento. */
    @Test
    fun givenCurrentOption_whenSelectingItAgainOrClearingDefault_thenNoEvent() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val viewModel = referralsViewModel(repositoryOf(referral("ind_001")), analytics = analytics)
        advanceUntilIdle()

        viewModel.selectStatus(StatusFilter.All)
        viewModel.selectPeriod(PeriodFilter.ALL_TIME)
        viewModel.clearFilters()
        viewModel.selectPeriod(PeriodFilter.LAST_30_DAYS)
        viewModel.selectPeriod(PeriodFilter.LAST_30_DAYS)

        assertEquals(
            listOf(ReferralsFilterApplied.Period(PeriodFilter.LAST_30_DAYS, 1)),
            analytics.events.filterIsInstance<ReferralsFilterApplied>(),
        )
    }

    /** CA-57 (RN-20): compartilhar pela missão, pelo Sem indicações ou pelo Erro registra o `placement` de cada lugar. */
    @Test
    fun givenEachListPlacement_whenSharing_thenLinkSharedWithThatPlacement() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val loaded = referralsViewModel(repositoryOf(referral("ind_001", "2026-03-11T14:00:00Z")), analytics = analytics)
        val empty = referralsViewModel(repositoryOf(), analytics = analytics)
        val error = referralsViewModel(
            repositoryOf().apply { failure = ReferralsUnavailableException() },
            analytics = analytics,
        )
        advanceUntilIdle()

        loaded.shareLink(SharePlacement.DAILY_MISSION)
        empty.shareLink(SharePlacement.EMPTY_STATE)
        error.shareLink(SharePlacement.ERROR_STATE)

        assertEquals(
            listOf(
                ReferralLinkShared(SharePlacement.DAILY_MISSION),
                ReferralLinkShared(SharePlacement.EMPTY_STATE),
                ReferralLinkShared(SharePlacement.ERROR_STATE),
            ),
            analytics.events.filterIsInstance<ReferralLinkShared>(),
        )
    }

    /**
     * CA-58 (analytics.md, Privacidade): depois de todas as interações das duas telas, nenhuma linha impressa
     * pelo `ConsoleAnalyticsTracker` real contém o nome, o `id`, o valor em dinheiro ou o link.
     */
    @Test
    fun givenAllInteractions_whenTracking_thenNoEventCarriesPersonalData() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val share = FakeShareLauncher()
        val secret = referral("ind_secreto_42", "2026-03-11T14:00:00Z", ReferralStatus.PENDING, cents = 98_765)
            .copy(name = "Zélia Quaresma")
        val repository = repositoryOf(secret)
        val list = referralsViewModel(repository, share = share, analytics = analytics)
        val empty = referralsViewModel(repositoryOf(), share = share, analytics = analytics)
        val error = referralsViewModel(
            repositoryOf().apply { failure = ReferralsUnavailableException() },
            share = share,
            analytics = analytics,
        )
        advanceUntilIdle()

        list.selectStatus(StatusFilter.Only(ReferralStatus.PENDING))
        list.selectPeriod(PeriodFilter.CURRENT_MONTH)
        list.toggleValuesVisibility()
        list.clearFilters()
        list.shareLink(SharePlacement.DAILY_MISSION)
        empty.shareLink(SharePlacement.EMPTY_STATE)
        error.shareLink(SharePlacement.ERROR_STATE)
        error.retry()
        val detail = detailViewModel(secret.id, repository, valuesHidden = true, share = share, analytics = analytics)
        advanceUntilIdle()
        detail.resendLink()
        advanceUntilIdle()

        val lines = mutableListOf<String>()
        val console = ConsoleAnalyticsTracker(AnalyticsPlatform.ANDROID, sink = { lines += it })
        analytics.events.forEach(console::track)

        assertTrue("remind|Zélia|${PARTNER_LINK.url}" in share.shared, "o dado sensível deveria ter chegado ao share")
        assertEquals(analytics.events.size, lines.size)
        val forbidden = listOf("Zélia", "Quaresma", secret.id, "98765", "987,65", "R$", "¤", PARTNER_LINK.url, "example.com")
        for (line in lines) {
            for (text in forbidden) assertFalse(text in line, "\"$text\" vazou em: $line")
        }
    }
}
