package dev.mathvicente.referrals.presentation.referrals

import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import kotlinx.datetime.LocalDate

/**
 * O estado único da Tela de Indicações dos Parceiros (ADR-0002). Os filtros, o olho e a missão do dia
 * ficam fora do selado, para sobreviver às trocas de conteúdo.
 */
data class ReferralsUiState(
    val filters: ReferralFilters = ReferralFilters.Default,
    val areValuesHidden: Boolean = false,
    val isDailyMissionVisible: Boolean = false,
    val content: ReferralsContent = ReferralsContent.Loading,
)

/** Os 5 estados da tela (RN-21). */
sealed interface ReferralsContent {
    data object Loading : ReferralsContent
    data object Error : ReferralsContent
    data object Empty : ReferralsContent
    data object NoResults : ReferralsContent
    data class Loaded(val summary: SummaryUi, val groups: List<DayGroupUi>) : ReferralsContent
}

/**
 * O resumo do recorte (RN-09, RN-10). O rótulo da quantidade vem do `strings.xml`, pelo [status].
 * [totalText] é sempre o valor formatado: a máscara de valor oculto é da UI (RN-16).
 */
data class SummaryUi(
    val status: ReferralStatus,
    val count: Int,
    val totalText: String,
)

/** Um grupo do dia (RN-12, RN-13). A UI monta "Hoje, {dateText}" quando [isToday]. */
data class DayGroupUi(
    val date: LocalDate,
    val dateText: String,
    val isToday: Boolean,
    val items: List<ReferralItemUi>,
)

/**
 * Um item da lista (RF-02). Os rótulos de canal, forma de pagamento e status vêm do `strings.xml`, por enum.
 * [name] `null` vira "Nome não informado" na UI. [amountText] é sempre o valor formatado.
 */
data class ReferralItemUi(
    val id: String,
    val name: String?,
    val product: String?,
    val channel: ReferralChannel,
    val paymentMethod: PaymentMethod,
    val status: ReferralStatus,
    val amountText: String,
)
