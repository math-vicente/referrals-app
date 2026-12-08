package dev.mathvicente.referrals.presentation.share

import dev.mathvicente.referrals.domain.PartnerLink

/**
 * A fonte dos textos das mensagens de compartilhamento (UI-001, UI-002).
 * Serve para os ViewModels montarem a mensagem sem ler recursos do Compose.
 * O ViewModel chama a função da mensagem e passa o texto devolvido ao `ShareLauncher`.
 *
 * Regras:
 * - Os textos ficam no `strings.xml`. A implementação, que lê os recursos, fica na UI (`ResourceShareMessages`).
 * - As mensagens nunca levam valor em dinheiro (RN-20).
 */
internal interface ShareMessages {

    /**
     * O convite do parceiro: "Conheça e contrate pelo meu link: {link}".
     * É usado na missão do dia, no Sem indicações e no Erro.
     */
    suspend fun partnerInvite(link: PartnerLink): String

    /**
     * O lembrete ao cliente, usado no reenvio do link, no detalhe.
     * Com [firstName] `null`, usa a variante sem nome (UI-002).
     */
    suspend fun customerReminder(firstName: String?, link: PartnerLink): String
}
