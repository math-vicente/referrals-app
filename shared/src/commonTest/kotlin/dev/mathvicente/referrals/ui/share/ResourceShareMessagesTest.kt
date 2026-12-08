package dev.mathvicente.referrals.ui.share

import dev.mathvicente.referrals.domain.PartnerLink
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** Lê o `strings.xml` real: roda no simulador iOS e no aparelho Android, fora do host (ADR-0004). */
class ResourceShareMessagesTest {

    private val link = PartnerLink("https://example.com/indique/parceiro-demo")
    private val messages = ResourceShareMessages()

    /** UI-001 (mensagem da missão, do Sem indicações e do Erro) e RN-20: só o link, sem valor em dinheiro. */
    @Test
    fun givenLink_whenBuildingPartnerInvite_thenMatchesSpecText() = runTest {
        assertEquals(
            "Conheça e contrate pelo meu link: https://example.com/indique/parceiro-demo",
            messages.partnerInvite(link),
        )
    }

    /** UI-002 (mensagem ao cliente) e RN-20: com o primeiro nome, ou a variante sem nome, e sem valor em dinheiro. */
    @Test
    fun givenFirstNameOrNull_whenBuildingCustomerReminder_thenMatchesSpecText() = runTest {
        assertEquals(
            "Oi, Thay! Segue o link para concluir sua contratação: https://example.com/indique/parceiro-demo",
            messages.customerReminder("Thay", link),
        )
        assertEquals(
            "Oi! Segue o link para concluir sua contratação: https://example.com/indique/parceiro-demo",
            messages.customerReminder(null, link),
        )
    }
}
