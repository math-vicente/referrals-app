package dev.mathvicente.referrals.presentation.share

import dev.mathvicente.referrals.domain.PartnerLink

/**
 * Os textos das mensagens de compartilhamento (UI-001, UI-002). Os textos ficam no `strings.xml`, e a
 * implementação, que lê os recursos, fica na UI. As mensagens nunca levam valor em dinheiro (RN-20).
 */
internal interface ShareMessages {

    /** Missão do dia, Sem indicações e Erro: "Conheça e contrate pelo meu link: {link}". */
    suspend fun partnerInvite(link: PartnerLink): String

    /** Reenvio ao cliente, no detalhe. Com [firstName] `null`, usa a variante sem nome (UI-002). */
    suspend fun customerReminder(firstName: String?, link: PartnerLink): String
}
