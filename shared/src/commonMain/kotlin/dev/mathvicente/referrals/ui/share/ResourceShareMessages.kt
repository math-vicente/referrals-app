package dev.mathvicente.referrals.ui.share

import dev.mathvicente.referrals.domain.PartnerLink
import dev.mathvicente.referrals.presentation.share.ShareMessages
import org.jetbrains.compose.resources.getString
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.share_message_customer
import referrals.shared.generated.resources.share_message_customer_no_name
import referrals.shared.generated.resources.share_message_partner

/** Lê as mensagens de compartilhamento do `strings.xml` (UI-001, UI-002), fora de um Composable. */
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
