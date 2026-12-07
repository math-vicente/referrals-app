package dev.mathvicente.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReferralGuidanceTest {

    /** CA-45, parte de domínio (RN-18, RN-19): Válida tem a fase de comissão confirmada e nenhuma ação. */
    @Test
    fun givenValidStatus_whenGettingGuidance_thenCommissionConfirmedWithoutAction() {
        val guidance = ReferralGuidance.of(ReferralStatus.VALID)

        assertEquals(ReferralGuidance.COMMISSION_CONFIRMED, guidance)
        assertFalse(guidance.hasResendAction)
    }

    /** CA-46, parte de domínio (RN-18, RN-19): Pendente, com boleto ou cartão, tem a mesma fase e a ação de reenvio. */
    @Test
    fun givenPendingWithBoletoOrCard_whenGettingGuidance_thenResendLinkAction() {
        val boleto = referral("ind_001", status = ReferralStatus.PENDING, paymentMethod = PaymentMethod.BOLETO)
        val card = referral("ind_002", status = ReferralStatus.PENDING, paymentMethod = PaymentMethod.CARD)

        listOf(boleto, card).forEach {
            val guidance = ReferralGuidance.of(it.status)
            assertEquals(ReferralGuidance.AWAITING_CUSTOMER, guidance)
            assertTrue(guidance.hasResendAction)
        }
    }

    /** CA-47, parte de domínio (RN-18, RN-19): os outros status têm fase própria e nenhuma ação. */
    @Test
    fun givenOtherStatuses_whenGettingGuidance_thenOwnPhaseWithoutAction() {
        val expected = mapOf(
            ReferralStatus.IN_REVIEW to ReferralGuidance.UNDER_REVIEW,
            ReferralStatus.REVERSED to ReferralGuidance.SALE_REVERSED,
            ReferralStatus.INVALID to ReferralGuidance.CRITERIA_NOT_MET,
            ReferralStatus.UNKNOWN to ReferralGuidance.STATUS_UPDATING,
        )

        expected.forEach { (status, phase) ->
            val guidance = ReferralGuidance.of(status)
            assertEquals(phase, guidance)
            assertFalse(guidance.hasResendAction)
        }
        val allPhases = ReferralStatus.entries.map { ReferralGuidance.of(it) }
        assertEquals(ReferralStatus.entries.size, allPhases.toSet().size)
        assertEquals(1, allPhases.count { it.hasResendAction })
    }
}
