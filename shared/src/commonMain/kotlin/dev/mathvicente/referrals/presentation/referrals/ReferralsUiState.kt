package dev.mathvicente.referrals.presentation.referrals

import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import kotlinx.datetime.LocalDate

/**
 * O estado único da Tela de Indicações dos Parceiros (ADR-0002).
 * Serve para a UI desenhar a tela só a partir dele, sem calcular nada.
 * O [ReferralsViewModel] emite o estado no `state`, e a `ReferralsScreen` coleta e passa para o
 * `ReferralsContent`.
 *
 * Regras:
 * - Os filtros, o olho (Ocultar valores) e a missão do dia ficam fora do selado, para sobreviver às trocas
 *   de conteúdo. O selado é a interface [Content]. Uma troca de conteúdo é, por exemplo, de Com conteúdo
 *   para Sem resultado: os filtros continuam os mesmos.
 */
internal data class ReferralsUiState(
    val filters: ReferralFilters = ReferralFilters.Default,
    val areValuesHidden: Boolean = false,
    val isDailyMissionVisible: Boolean = false,
    val content: Content = Content.Loading,
) {
    /**
     * O conteúdo da tela, num dos 5 estados (RN-21): Carregando, Erro, Sem indicações, Sem resultado e
     * Com conteúdo. O nome completo é `ReferralsUiState.Content`.
     * Fica aninhado para não se confundir com o Composable `ReferralsContent`.
     */
    sealed interface Content {
        data object Loading : Content
        data object Error : Content
        data object Empty : Content
        data object NoResults : Content
        data class Loaded(val summary: SummaryUi, val groups: List<DayGroupUi>) : Content
    }
}

/**
 * O resumo do recorte, pronto para a tela: o status do resumo, a quantidade e o valor total (RN-09, RN-10).
 * O `ReferralsViewModel` monta este objeto, e o `SummaryCard` mostra.
 *
 * Regras:
 * - O rótulo da quantidade vem do `strings.xml`, pelo [status].
 * - [totalText] é sempre o valor formatado: a máscara de valor oculto é da UI (RN-16).
 */
internal data class SummaryUi(
    val status: ReferralStatus,
    val count: Int,
    val totalText: String,
)

/**
 * Um grupo do dia, pronto para a tela: a data local, a data por extenso e as indicações do dia (RN-12, RN-13).
 * O `ReferralsViewModel` monta os grupos, e a lista mostra cada um sob um `DayHeader`.
 * Quando [isToday] é verdadeiro, a UI monta "Hoje, {dateText}".
 */
internal data class DayGroupUi(
    val date: LocalDate,
    val dateText: String,
    val isToday: Boolean,
    val items: List<ReferralItemUi>,
)

/**
 * Um item da lista, pronto para a tela (RF-02).
 * O `ReferralsViewModel` monta o item, e o `ReferralItem` mostra. O [id] abre o detalhe no toque.
 *
 * Regras:
 * - Os rótulos de canal, forma de pagamento e status vêm do `strings.xml`, por enum.
 * - [name] `null` vira "Nome não informado" na UI.
 * - [amountText] é sempre o valor formatado: a máscara de valor oculto é da UI.
 */
internal data class ReferralItemUi(
    val id: String,
    val name: String?,
    val product: String?,
    val channel: ReferralChannel,
    val paymentMethod: PaymentMethod,
    val status: ReferralStatus,
    val amountText: String,
)
