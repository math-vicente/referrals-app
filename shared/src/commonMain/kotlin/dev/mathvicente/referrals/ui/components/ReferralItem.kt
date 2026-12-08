package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.presentation.referrals.ReferralItemUi
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.a11y_item
import referrals.shared.generated.resources.a11y_item_no_product
import referrals.shared.generated.resources.a11y_view_details
import referrals.shared.generated.resources.ic_chevron_right
import referrals.shared.generated.resources.name_missing

/**
 * Um item da lista: o cartão de uma indicação dentro do grupo do dia (RF-02).
 * Serve para o parceiro ver a indicação de relance e abrir o detalhe.
 * O `ReferralsContent` passa o [item] do estado, o [hidden] do olho (Ocultar valores) e o [onClick], que abre o
 * detalhe.
 *
 * Regras:
 * - Mostra o ícone da forma de pagamento, o nome, o produto, o canal, o valor, a tag de status e a seta.
 * - Sem produto, a linha do produto some, e a tag fica no lugar.
 * - Para o leitor de tela, o item é um só foco, lido como frase: "{nome}, {status}, {valor}, {produto}, {canal},
 *   {forma de pagamento}", com a ação "ver detalhes" (RF-21, CA-38).
 * - Com fonte grande, o valor e a tag descem para baixo do nome quando não cabem (RF-28).
 */
@Composable
internal fun ReferralItem(item: ReferralItemUi, hidden: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val name = item.name ?: stringResource(Res.string.name_missing)
    val status = stringResource(item.status.label)
    val amount = moneySpokenText(item.amountText, hidden)
    val channel = stringResource(item.channel.label)
    val payment = stringResource(item.paymentMethod.label)
    val sentence = if (item.product != null) {
        stringResource(Res.string.a11y_item, name, status, amount, item.product, channel, payment)
    } else {
        stringResource(Res.string.a11y_item_no_product, name, status, amount, channel, payment)
    }
    val actionLabel = stringResource(Res.string.a11y_view_details)
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    val shape = RoundedCornerShape(dimens.radius.card)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.space.md),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimens.size.touchMin)
            .clip(shape)
            .background(colors.surface)
            .clearAndSetSemantics {
                contentDescription = sentence
                role = Role.Button
                onClick(label = actionLabel) {
                    onClick()
                    true
                }
            }
            .clickable(onClickLabel = actionLabel, role = Role.Button, onClick = onClick)
            .padding(dimens.space.lg),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(40.dp).background(colors.background, CircleShape),
        ) {
            Icon(
                painter = painterResource(item.paymentMethod.icon),
                contentDescription = payment,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(dimens.size.iconSmall),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(dimens.space.xs), modifier = Modifier.weight(1f)) {
            FlowRow(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(dimens.space.xs),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = name,
                    style = ReferralsTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                    modifier = Modifier.padding(end = dimens.space.sm),
                )
                MoneyText(
                    text = item.amountText,
                    hidden = hidden,
                    style = ReferralsTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(dimens.space.xs),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (item.product != null) {
                    Text(
                        text = item.product,
                        style = ReferralsTheme.type.caption,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(end = dimens.space.sm),
                    )
                } else {
                    Spacer(Modifier.width(0.dp))
                }
                StatusTag(status = item.status)
            }
            Text(text = channel, style = ReferralsTheme.type.caption, color = colors.onSurfaceVariant)
        }
        Icon(
            painter = painterResource(Res.drawable.ic_chevron_right),
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(dimens.size.iconSmall),
        )
    }
}
