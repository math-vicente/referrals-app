package dev.mathvicente.referrals.presentation.detail

import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralGuidance
import dev.mathvicente.referrals.domain.ReferralStatus

/**
 * O estado do detalhe da indicação: Carregando, Não encontrado ou Com conteúdo, os 3 estados da UI-002.
 * Serve para a UI desenhar o detalhe só a partir dele.
 * O [ReferralDetailViewModel] emite o estado no `state`, e a `ReferralDetailScreen` coleta e passa para o
 * `ReferralDetailContent`.
 */
internal sealed interface ReferralDetailUiState {
    data object Loading : ReferralDetailUiState
    data object NotFound : ReferralDetailUiState

    /**
     * O detalhe com a indicação encontrada: os dados em [detail], já formatados.
     * [areValuesHidden] vem do olho (Ocultar valores) da lista (RF-34, RN-16). A UI lê esse valor e aplica a
     * máscara: a máscara é da UI, e não do ViewModel.
     */
    data class Loaded(val detail: ReferralDetailUi, val areValuesHidden: Boolean) : ReferralDetailUiState
}

/**
 * Os dados de uma indicação para o detalhe, já formatados (RF-31).
 * Serve para que a UI só mostre os textos, sem formatar dinheiro nem data.
 * O [ReferralDetailViewModel] monta este objeto a partir da `Referral`, e a UI lê os campos.
 *
 * Regras:
 * - [dateText] e [timeText] são a data e a hora locais. A UI monta "{data} às {hora}".
 * - O texto da fase e o botão de reenvio saem de [guidance] (RN-18, RN-19).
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
