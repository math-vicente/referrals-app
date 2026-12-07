package dev.mathvicente.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ReferralsLoadTest {

    /** Contrato da data-source.md e RN-02: conta cada indicação com algum valor UNKNOWN uma só vez. Apoia CA-53 (passo 4). */
    @Test
    fun givenReferralsWithUnknownFields_whenCountingUnknown_thenCountsEachReferralOnce() {
        val load = ReferralsLoad(
            referrals = listOf(
                referral("ind_001", status = ReferralStatus.UNKNOWN),
                referral("ind_002", channel = ReferralChannel.UNKNOWN, paymentMethod = PaymentMethod.UNKNOWN),
                referral("ind_003"),
            ),
            discardedCount = 1,
        )

        assertEquals(2, load.unknownCount)
        assertEquals(1, load.discardedCount)
    }
}
