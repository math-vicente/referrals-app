package dev.mathvicente.referrals.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import dev.mathvicente.referrals.presentation.detail.ReferralDetailUi
import dev.mathvicente.referrals.presentation.detail.ReferralDetailUiState
import dev.mathvicente.referrals.ui.components.DetailLoadingSkeleton
import dev.mathvicente.referrals.ui.components.DetailRow
import dev.mathvicente.referrals.ui.components.MoneyText
import dev.mathvicente.referrals.ui.components.PhaseCard
import dev.mathvicente.referrals.ui.components.ReferralDetailTopBar
import dev.mathvicente.referrals.ui.components.StateAction
import dev.mathvicente.referrals.ui.components.StateArt
import dev.mathvicente.referrals.ui.components.StateMessage
import dev.mathvicente.referrals.ui.components.StatusTag
import dev.mathvicente.referrals.ui.components.label
import dev.mathvicente.referrals.ui.components.moneySpokenText
import dev.mathvicente.referrals.ui.components.text
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.a11y_detail_status_amount
import referrals.shared.generated.resources.back_to_list
import referrals.shared.generated.resources.detail_channel
import referrals.shared.generated.resources.detail_created_at
import referrals.shared.generated.resources.detail_date_time
import referrals.shared.generated.resources.detail_payment_method
import referrals.shared.generated.resources.detail_product
import referrals.shared.generated.resources.ic_error
import referrals.shared.generated.resources.name_missing
import referrals.shared.generated.resources.not_found_title
import referrals.shared.generated.resources.resend_link

/**
 * O detalhe da indicação, sem estado próprio (ADR-0002). Desenha os 3 estados do detalhe a partir de um
 * [ReferralDetailUiState] pronto.
 * Serve de alvo para os previews e os testes de UI, que montam o [state] à mão. No app, a
 * [ReferralDetailScreen] chama com o estado do ViewModel.
 *
 * Regras:
 * - Lê o [state] e chama os callbacks. Não formata dinheiro nem data: os textos chegam prontos.
 * - [onBack] é a seta da barra e o "Voltar para a lista" do Não encontrado.
 * - [onResendLink] é o botão "Reenviar link ao cliente". Ele só aparece quando a fase tem a ação, isto é,
 *   em Pendente (RN-19).
 */
@Composable
internal fun ReferralDetailContent(
    state: ReferralDetailUiState,
    onBack: () -> Unit,
    onResendLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(ReferralsTheme.colors.surface)) {
        when (state) {
            ReferralDetailUiState.Loading -> {
                ReferralDetailTopBar(name = null, onBack = onBack)
                DetailLoadingSkeleton()
            }
            ReferralDetailUiState.NotFound -> {
                ReferralDetailTopBar(name = null, onBack = onBack)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                ) {
                    StateMessage(
                        art = StateArt.Icon(Res.drawable.ic_error),
                        title = stringResource(Res.string.not_found_title),
                        body = null,
                        primary = StateAction(stringResource(Res.string.back_to_list), onBack),
                    )
                }
            }
            is ReferralDetailUiState.Loaded -> {
                ReferralDetailTopBar(
                    name = state.detail.name ?: stringResource(Res.string.name_missing),
                    onBack = onBack,
                )
                LoadedDetail(detail = state.detail, valuesHidden = state.areValuesHidden, onResendLink = onResendLink)
            }
        }
    }
}

/**
 * O corpo do detalhe em Com conteúdo, na ordem da anatomia da UI-002: status e valor, as linhas, a fase e o botão.
 * A coluna rola. Por isso, o botão fica logo abaixo da fase, e não fixo no rodapé.
 */
@Composable
private fun LoadedDetail(detail: ReferralDetailUi, valuesHidden: Boolean, onResendLink: () -> Unit) {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    Column(
        verticalArrangement = Arrangement.spacedBy(dimens.space.lg),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimens.space.lg)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        StatusAndAmount(detail = detail, valuesHidden = valuesHidden)
        Column {
            if (detail.product != null) {
                DetailRow(label = stringResource(Res.string.detail_product), value = detail.product)
            }
            DetailRow(label = stringResource(Res.string.detail_channel), value = stringResource(detail.channel.label))
            DetailRow(
                label = stringResource(Res.string.detail_payment_method),
                value = stringResource(detail.paymentMethod.label),
            )
            DetailRow(
                label = stringResource(Res.string.detail_created_at),
                value = stringResource(Res.string.detail_date_time, detail.dateText, detail.timeText),
            )
        }
        PhaseCard(text = stringResource(detail.guidance.text))
        if (detail.guidance.hasResendAction) {
            Button(
                onClick = onResendLink,
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent),
                modifier = Modifier.fillMaxWidth().heightIn(min = dimens.size.touchMin),
            ) {
                Text(text = stringResource(Res.string.resend_link), style = ReferralsTheme.type.body, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * A linha do topo do detalhe: a tag de status e o valor da indicação.
 *
 * Regras:
 * - O leitor de tela lê os dois juntos, num só foco: "{status}, {valor}".
 * - Com o olho (Ocultar valores) ativo, o valor aparece mascarado e é lido como "valor oculto" (RF-34, RN-16).
 * - Com fonte grande, o valor desce para baixo da tag, porque a linha é um `FlowRow`.
 */
@Composable
private fun StatusAndAmount(detail: ReferralDetailUi, valuesHidden: Boolean) {
    val spoken = stringResource(
        Res.string.a11y_detail_status_amount,
        stringResource(detail.status.label),
        moneySpokenText(detail.amountText, valuesHidden),
    )
    val dimens = ReferralsTheme.dimens
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(dimens.space.sm),
        itemVerticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken },
    ) {
        StatusTag(status = detail.status, modifier = Modifier.padding(end = dimens.space.lg))
        MoneyText(
            text = detail.amountText,
            hidden = valuesHidden,
            style = ReferralsTheme.type.amount,
            color = ReferralsTheme.colors.onSurface,
        )
    }
}
