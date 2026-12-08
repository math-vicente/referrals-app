package dev.mathvicente.referrals.presentation

import dev.mathvicente.referrals.domain.AnalyticsTracker
import dev.mathvicente.referrals.domain.FakeReferralsRepository
import dev.mathvicente.referrals.domain.PartnerLink
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralCalendar
import dev.mathvicente.referrals.domain.ReferralsLoad
import dev.mathvicente.referrals.domain.ReferralsRepository
import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.usecase.CalculateReferralsSummaryUseCase
import dev.mathvicente.referrals.domain.usecase.FilterReferralsUseCase
import dev.mathvicente.referrals.domain.usecase.GetReferralByIdUseCase
import dev.mathvicente.referrals.domain.usecase.GetReferralsUseCase
import dev.mathvicente.referrals.domain.usecase.GroupReferralsByDayUseCase
import dev.mathvicente.referrals.domain.usecase.HasReferralTodayUseCase
import dev.mathvicente.referrals.presentation.detail.ReferralDetailViewModel
import dev.mathvicente.referrals.presentation.referrals.ReferralsViewModel
import dev.mathvicente.referrals.presentation.share.ShareLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** O link fictício do parceiro (RN-20). Os testes conferem que ele aparece na mensagem compartilhada. */
internal val PARTNER_LINK = PartnerLink("https://example.com/indique/parceiro-demo")

/**
 * Roda um teste de ViewModel com o Main trocado por um [StandardTestDispatcher] (ADR-0004). Use no lugar
 * de `runTest` em todo teste de ViewModel. No fim, o Main volta ao original.
 *
 * Regras:
 * - O `viewModelScope` usa o mesmo relógio virtual do teste: nada roda antes de `advanceUntilIdle()`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun viewModelTest(block: suspend TestScope.() -> Unit): TestResult {
    val dispatcher = StandardTestDispatcher()
    Dispatchers.setMain(dispatcher)
    try {
        return runTest(dispatcher) { block() }
    } finally {
        Dispatchers.resetMain()
    }
}

/** Um repositório falso com estas indicações e [discarded] itens descartados. Atalho para o [FakeReferralsRepository]. */
internal fun repositoryOf(vararg referrals: Referral, discarded: Int = 0): FakeReferralsRepository =
    FakeReferralsRepository(ReferralsLoad(referrals.toList(), discarded))

/**
 * O ViewModel da lista, pronto para teste. Usa os use cases reais do domínio, fakes nativos e relógio fixo
 * em São Paulo. Passe o [repository] e, se o teste precisar conferir, o [share] e o [analytics].
 */
internal fun referralsViewModel(
    repository: ReferralsRepository,
    calendar: ReferralCalendar = calendarAt(),
    share: ShareLauncher = FakeShareLauncher(),
    analytics: AnalyticsTracker = FakeAnalyticsTracker(),
): ReferralsViewModel = ReferralsViewModel(
    getReferrals = GetReferralsUseCase(repository),
    filterReferrals = FilterReferralsUseCase(calendar),
    groupReferralsByDay = GroupReferralsByDayUseCase(calendar),
    calculateSummary = CalculateReferralsSummaryUseCase(),
    hasReferralToday = HasReferralTodayUseCase(calendar),
    moneyFormatter = FakeMoneyFormatter(),
    dateFormatter = FakeDateFormatter(),
    shareLauncher = share,
    shareMessages = FakeShareMessages(),
    partnerLink = PARTNER_LINK,
    analytics = analytics,
)

/**
 * O ViewModel do detalhe da indicação [id], pronto para teste. Usa o use case real, fakes nativos e relógio
 * fixo em São Paulo. Passe o [repository] e, se o teste precisar conferir, o [share] e o [analytics].
 */
internal fun detailViewModel(
    id: String,
    repository: ReferralsRepository,
    valuesHidden: Boolean = false,
    share: ShareLauncher = FakeShareLauncher(),
    analytics: AnalyticsTracker = FakeAnalyticsTracker(),
): ReferralDetailViewModel = ReferralDetailViewModel(
    id = id,
    valuesHidden = valuesHidden,
    getReferralById = GetReferralByIdUseCase(repository),
    calendar = calendarAt(),
    moneyFormatter = FakeMoneyFormatter(),
    dateFormatter = FakeDateFormatter(),
    shareLauncher = share,
    shareMessages = FakeShareMessages(),
    partnerLink = PARTNER_LINK,
    analytics = analytics,
)
