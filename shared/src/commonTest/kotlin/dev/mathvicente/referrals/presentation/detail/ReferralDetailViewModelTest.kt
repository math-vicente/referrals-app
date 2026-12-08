package dev.mathvicente.referrals.presentation.detail

import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralDetailOpened
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralLinkShared
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralGuidance
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.referral
import dev.mathvicente.referrals.presentation.FakeAnalyticsTracker
import dev.mathvicente.referrals.presentation.FakeShareLauncher
import dev.mathvicente.referrals.presentation.PARTNER_LINK
import dev.mathvicente.referrals.presentation.detailViewModel
import dev.mathvicente.referrals.presentation.repositoryOf
import dev.mathvicente.referrals.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle

class ReferralDetailViewModelTest {

    private val pending = referral("ind_001", "2026-03-12T14:42:10Z", ReferralStatus.PENDING, cents = 31_000)
        .copy(name = "Thay S")

    /** RF-31 e RN-03: o detalhe vai de Carregando a Com conteúdo, com a data e a hora locais de São Paulo já formatadas. */
    @Test
    fun givenExistingReferral_whenOpening_thenLoadingThenLoadedWithLocalDateTime() = viewModelTest {
        val viewModel = detailViewModel(pending.id, repositoryOf(pending))
        assertEquals(ReferralDetailUiState.Loading, viewModel.state.value)

        advanceUntilIdle()

        val expected = ReferralDetailUi(
            name = "Thay S",
            status = ReferralStatus.PENDING,
            guidance = ReferralGuidance.AWAITING_CUSTOMER,
            amountText = "¤31000",
            product = "T3 Ton Max",
            channel = ReferralChannel.REFERRAL_LINK,
            paymentMethod = PaymentMethod.BOLETO,
            dateText = "short:2026-03-12",
            timeText = "time:11:42:10",
        )
        assertEquals(ReferralDetailUiState.Loaded(expected, areValuesHidden = false), viewModel.state.value)
    }

    /** CA-56: abrir o detalhe de uma indicação Pendente registra `referral_detail_opened` uma vez, com `status=pending`. */
    @Test
    fun givenPendingReferral_whenDetailLoads_thenDetailOpenedOnceWithPending() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        detailViewModel(pending.id, repositoryOf(pending), analytics = analytics)
        advanceUntilIdle()
        advanceUntilIdle()

        assertEquals<List<AnalyticsEvent>>(listOf(ReferralDetailOpened(ReferralStatus.PENDING)), analytics.events)
    }

    /** RF-34 e RN-16 (apoia CA-49): o detalhe respeita o olho da lista. */
    @Test
    fun givenValuesHidden_whenOpening_thenLoadedKeepsValuesHidden() = viewModelTest {
        val viewModel = detailViewModel(pending.id, repositoryOf(pending), valuesHidden = true)
        advanceUntilIdle()

        assertTrue(assertIs<ReferralDetailUiState.Loaded>(viewModel.state.value).areValuesHidden)
    }

    /** REQ-005 (apoia CA-51): um `id` que não existe leva a Não encontrado, sem evento. */
    @Test
    fun givenMissingId_whenOpening_thenNotFoundWithoutEvent() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val viewModel = detailViewModel("ind_999", repositoryOf(pending), analytics = analytics)
        advanceUntilIdle()

        assertEquals(ReferralDetailUiState.NotFound, viewModel.state.value)
        assertTrue(analytics.events.isEmpty())
    }

    /** REQ-005: se a lista não estava carregada e a releitura falha, o detalhe mostra Não encontrado. */
    @Test
    fun givenRepositoryUnavailable_whenOpening_thenNotFound() = viewModelTest {
        val analytics = FakeAnalyticsTracker()
        val repository = repositoryOf(pending).apply { getReferralFailure = ReferralsUnavailableException() }
        val viewModel = detailViewModel(pending.id, repository, analytics = analytics)
        advanceUntilIdle()

        assertEquals(ReferralDetailUiState.NotFound, viewModel.state.value)
        assertEquals(1, repository.getReferralCalls)
        assertTrue(analytics.events.isEmpty())
    }

    /**
     * CA-57 (RN-19, RN-20): o reenvio em Pendente compartilha a mensagem ao cliente com o primeiro nome e registra
     * `placement=detail`. Também prova CA-48: a mensagem leva o link do parceiro, e nenhum valor em dinheiro.
     */
    @Test
    fun givenPending_whenResendingLink_thenSharesCustomerMessageAndTracksDetail() = viewModelTest {
        val share = FakeShareLauncher()
        val analytics = FakeAnalyticsTracker()
        val viewModel = detailViewModel(pending.id, repositoryOf(pending), share = share, analytics = analytics)
        advanceUntilIdle()

        viewModel.resendLink()
        advanceUntilIdle()

        assertEquals(listOf("remind|Thay|${PARTNER_LINK.url}"), share.shared)
        assertEquals(ReferralLinkShared(SharePlacement.DETAIL), analytics.events.last())
    }

    /** UI-002: sem nome, o reenvio usa a variante sem nome da mensagem. */
    @Test
    fun givenPendingWithoutName_whenResendingLink_thenSharesNoNameMessage() = viewModelTest {
        val share = FakeShareLauncher()
        val unnamed = pending.copy(name = null)
        val viewModel = detailViewModel(unnamed.id, repositoryOf(unnamed), share = share)
        advanceUntilIdle()

        viewModel.resendLink()
        advanceUntilIdle()

        assertEquals(listOf("remind|null|${PARTNER_LINK.url}"), share.shared)
    }

    /** RN-19: só o Pendente tem ação; em outro status, o reenvio não compartilha nem registra nada. */
    @Test
    fun givenNonPending_whenResendingLink_thenNothingShared() = viewModelTest {
        val share = FakeShareLauncher()
        val analytics = FakeAnalyticsTracker()
        val valid = pending.copy(status = ReferralStatus.VALID)
        val viewModel = detailViewModel(valid.id, repositoryOf(valid), share = share, analytics = analytics)
        advanceUntilIdle()

        viewModel.resendLink()
        advanceUntilIdle()

        assertTrue(share.shared.isEmpty())
        assertEquals<List<AnalyticsEvent>>(listOf(ReferralDetailOpened(ReferralStatus.VALID)), analytics.events)
    }
}
