package dev.mathvicente.referrals.presentation.detail

import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralGuidance
import dev.mathvicente.referrals.domain.ReferralStatus

/** Os 3 estados do detalhe (UI-002). */
internal sealed interface ReferralDetailUiState {
    data object Loading : ReferralDetailUiState
    data object NotFound : ReferralDetailUiState

    /** [areValuesHidden] vem do olho da lista (RF-34, RN-16). A máscara é da UI. */
    data class Loaded(val detail: ReferralDetailUi, val areValuesHidden: Boolean) : ReferralDetailUiState
}

/**
 * Os dados do detalhe, já formatados (RF-31). [dateText] e [timeText] são a data e a hora locais;
 * a UI monta "{data} às {hora}". O texto da fase e o botão saem de [guidance] (RN-18, RN-19).
 */
internal data class ReferralDetailUi(
    val name: String?,
    val status: ReferralStatus,
    val guidance: ReferralGuidance,
    val amountText: String,
    val product: String?,
    val channel: ReferralChannel,
    val paymentMethod: PaymentMethod,
    val dateText: String,
    val timeText: String,
)
