package dev.mathvicente.referrals.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralGuidance
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.presentation.detail.ReferralDetailUi
import dev.mathvicente.referrals.presentation.detail.ReferralDetailUiState
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/*
 * Os previews do detalhe: cada estado desenhado na IDE, sem rodar o app nem um ViewModel.
 *
 * Regras:
 * - Os previews montam o estado à mão (ADR-0002).
 * - Os textos de dinheiro e de data imitam a saída dos formatadores nativos em pt-BR. Aqui não se formata nada.
 */

private val previewPending = ReferralDetailUi(
    name = "Thay S",
    status = ReferralStatus.PENDING,
    guidance = ReferralGuidance.AWAITING_CUSTOMER,
    amountText = "R$ 310,00",
    product = "T3 Ton Max",
    channel = ReferralChannel.REFERRAL_LINK,
    paymentMethod = PaymentMethod.BOLETO,
    dateText = "12/03/2026",
    timeText = "11:42",
)

@Composable
private fun PreviewContent(state: ReferralDetailUiState) {
    ReferralsTheme {
        ReferralDetailContent(state = state, onBack = {}, onResendLink = {})
    }
}

@Preview
@Composable
private fun LoadingPreview() = PreviewContent(ReferralDetailUiState.Loading)

@Preview
@Composable
private fun NotFoundPreview() = PreviewContent(ReferralDetailUiState.NotFound)

@Preview
@Composable
private fun PendingPreview() = PreviewContent(ReferralDetailUiState.Loaded(previewPending, areValuesHidden = false))

@Preview
@Composable
private fun ValidWithHiddenValuesPreview() = PreviewContent(
    ReferralDetailUiState.Loaded(
        previewPending.copy(
            name = "Gabrielle V",
            status = ReferralStatus.VALID,
            guidance = ReferralGuidance.COMMISSION_CONFIRMED,
        ),
        areValuesHidden = true,
    ),
)

@Preview
@Composable
private fun MissingDataPreview() = PreviewContent(
    ReferralDetailUiState.Loaded(
        previewPending.copy(
            name = null,
            status = ReferralStatus.UNKNOWN,
            guidance = ReferralGuidance.STATUS_UPDATING,
            product = null,
            channel = ReferralChannel.UNKNOWN,
            paymentMethod = PaymentMethod.UNKNOWN,
        ),
        areValuesHidden = false,
    ),
)
