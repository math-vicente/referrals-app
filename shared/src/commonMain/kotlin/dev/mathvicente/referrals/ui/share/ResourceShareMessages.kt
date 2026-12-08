package dev.mathvicente.referrals.ui.share

import dev.mathvicente.referrals.domain.PartnerLink
import dev.mathvicente.referrals.presentation.share.ShareMessages
import org.jetbrains.compose.resources.getString
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.share_message_customer
import referrals.shared.generated.resources.share_message_customer_no_name
import referrals.shared.generated.resources.share_message_partner

/**
 * A implementação de [ShareMessages] que lê as mensagens de compartilhamento do `strings.xml` (UI-001, UI-002).
 * Serve para que os ViewModels montem o texto da folha de compartilhamento sem conhecer os recursos.
 * O `AppContainer` cria uma instância e a entrega aos ViewModels da lista e do detalhe.
 *
 * Regras:
 * - Lê os textos fora de um Composable, com `getString` suspenso, porque quem chama é um ViewModel.
 */
internal class ResourceShareMessages : ShareMessages {

    override suspend fun partnerInvite(link: PartnerLink): String =
        getString(Res.string.share_message_partner, link.url)

    override suspend fun customerReminder(firstName: String?, link: PartnerLink): String =
        if (firstName == null) {
            getString(Res.string.share_message_customer_no_name, link.url)
        } else {
            getString(Res.string.share_message_customer, firstName, link.url)
        }
}
