package dev.mathvicente.referrals.ui.components

import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralGuidance
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.StatusFilter
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.channel_ready_delivery
import referrals.shared.generated.resources.channel_referral_link
import referrals.shared.generated.resources.channel_ton_in_hand
import referrals.shared.generated.resources.channel_unknown
import referrals.shared.generated.resources.ic_boleto
import referrals.shared.generated.resources.ic_card
import referrals.shared.generated.resources.ic_payment_unknown
import referrals.shared.generated.resources.payment_boleto
import referrals.shared.generated.resources.payment_card
import referrals.shared.generated.resources.payment_unknown
import referrals.shared.generated.resources.period_all_time
import referrals.shared.generated.resources.period_current_month
import referrals.shared.generated.resources.period_last_180_days
import referrals.shared.generated.resources.period_last_30_days
import referrals.shared.generated.resources.period_last_90_days
import referrals.shared.generated.resources.period_phrase_all_time
import referrals.shared.generated.resources.period_phrase_current_month
import referrals.shared.generated.resources.period_phrase_last_180_days
import referrals.shared.generated.resources.period_phrase_last_30_days
import referrals.shared.generated.resources.period_phrase_last_90_days
import referrals.shared.generated.resources.period_phrase_previous_month
import referrals.shared.generated.resources.period_previous_month
import referrals.shared.generated.resources.phase_awaiting_customer
import referrals.shared.generated.resources.phase_commission_confirmed
import referrals.shared.generated.resources.phase_criteria_not_met
import referrals.shared.generated.resources.phase_sale_reversed
import referrals.shared.generated.resources.phase_status_updating
import referrals.shared.generated.resources.phase_under_review
import referrals.shared.generated.resources.status_all
import referrals.shared.generated.resources.status_in_review
import referrals.shared.generated.resources.status_invalid
import referrals.shared.generated.resources.status_pending
import referrals.shared.generated.resources.status_reversed
import referrals.shared.generated.resources.status_unknown
import referrals.shared.generated.resources.status_valid
import referrals.shared.generated.resources.summary_count_in_review
import referrals.shared.generated.resources.summary_count_invalid
import referrals.shared.generated.resources.summary_count_pending
import referrals.shared.generated.resources.summary_count_reversed
import referrals.shared.generated.resources.summary_count_unknown
import referrals.shared.generated.resources.summary_count_valid

/*
 * Os rótulos fixos de cada enum, lidos do `strings.xml` (system-design, Textos prontos).
 * Servem para ligar cada valor do domínio ao seu texto, num só lugar, para a lista e para o detalhe.
 * Cada propriedade devolve um recurso, e não o texto: leia com `stringResource(status.label)` num Composable.
 *
 * Regras:
 * - Os `when` são exaustivos e sem `else`: um valor novo não compila sem o seu texto.
 */

/** O rótulo do status, usado na tag e nas opções do filtro (RN-01, RN-02). */
internal val ReferralStatus.label: StringResource
    get() = when (this) {
        ReferralStatus.VALID -> Res.string.status_valid
        ReferralStatus.PENDING -> Res.string.status_pending
        ReferralStatus.IN_REVIEW -> Res.string.status_in_review
        ReferralStatus.REVERSED -> Res.string.status_reversed
        ReferralStatus.INVALID -> Res.string.status_invalid
        ReferralStatus.UNKNOWN -> Res.string.status_unknown
    }

/** O rótulo de uma opção do filtro de status: "Todos" ou o rótulo do status escolhido (RN-04). */
internal val StatusFilter.label: StringResource
    get() = when (this) {
        StatusFilter.All -> Res.string.status_all
        is StatusFilter.Only -> status.label
    }

/** O rótulo da quantidade no resumo, que muda com o status do resumo, como "Indicações válidas" (RN-10). */
internal val ReferralStatus.summaryCountLabel: StringResource
    get() = when (this) {
        ReferralStatus.VALID -> Res.string.summary_count_valid
        ReferralStatus.PENDING -> Res.string.summary_count_pending
        ReferralStatus.IN_REVIEW -> Res.string.summary_count_in_review
        ReferralStatus.REVERSED -> Res.string.summary_count_reversed
        ReferralStatus.INVALID -> Res.string.summary_count_invalid
        ReferralStatus.UNKNOWN -> Res.string.summary_count_unknown
    }

/** O rótulo do período, usado no chip de período e nas opções do filtro (RN-05). */
internal val PeriodFilter.label: StringResource
    get() = when (this) {
        PeriodFilter.ALL_TIME -> Res.string.period_all_time
        PeriodFilter.CURRENT_MONTH -> Res.string.period_current_month
        PeriodFilter.PREVIOUS_MONTH -> Res.string.period_previous_month
        PeriodFilter.LAST_30_DAYS -> Res.string.period_last_30_days
        PeriodFilter.LAST_90_DAYS -> Res.string.period_last_90_days
        PeriodFilter.LAST_180_DAYS -> Res.string.period_last_180_days
    }

/** O período escrito para caber dentro da frase do Sem resultado, como "no mês atual" (UI-001). */
internal val PeriodFilter.phrase: StringResource
    get() = when (this) {
        PeriodFilter.ALL_TIME -> Res.string.period_phrase_all_time
        PeriodFilter.CURRENT_MONTH -> Res.string.period_phrase_current_month
        PeriodFilter.PREVIOUS_MONTH -> Res.string.period_phrase_previous_month
        PeriodFilter.LAST_30_DAYS -> Res.string.period_phrase_last_30_days
        PeriodFilter.LAST_90_DAYS -> Res.string.period_phrase_last_90_days
        PeriodFilter.LAST_180_DAYS -> Res.string.period_phrase_last_180_days
    }

/** O rótulo do canal, a origem da indicação, como "Link de indicação" (data-source.md). */
internal val ReferralChannel.label: StringResource
    get() = when (this) {
        ReferralChannel.REFERRAL_LINK -> Res.string.channel_referral_link
        ReferralChannel.READY_DELIVERY -> Res.string.channel_ready_delivery
        ReferralChannel.TON_IN_HAND -> Res.string.channel_ton_in_hand
        ReferralChannel.UNKNOWN -> Res.string.channel_unknown
    }

/** O nome da forma de pagamento, como "Boleto" ou "Cartão", lido pelo leitor de tela (UI-001). */
internal val PaymentMethod.label: StringResource
    get() = when (this) {
        PaymentMethod.BOLETO -> Res.string.payment_boleto
        PaymentMethod.CARD -> Res.string.payment_card
        PaymentMethod.UNKNOWN -> Res.string.payment_unknown
    }

/**
 * O texto da fase: o que o status significa e o que o parceiro pode fazer.
 * Aparece no bloco "O que eu preciso fazer?" do detalhe (RN-18).
 */
internal val ReferralGuidance.text: StringResource
    get() = when (this) {
        ReferralGuidance.COMMISSION_CONFIRMED -> Res.string.phase_commission_confirmed
        ReferralGuidance.AWAITING_CUSTOMER -> Res.string.phase_awaiting_customer
        ReferralGuidance.UNDER_REVIEW -> Res.string.phase_under_review
        ReferralGuidance.SALE_REVERSED -> Res.string.phase_sale_reversed
        ReferralGuidance.CRITERIA_NOT_MET -> Res.string.phase_criteria_not_met
        ReferralGuidance.STATUS_UPDATING -> Res.string.phase_status_updating
    }

/** O ícone da forma de pagamento, no item da lista. O valor desconhecido tem um ícone neutro (data-source.md). */
internal val PaymentMethod.icon: DrawableResource
    get() = when (this) {
        PaymentMethod.BOLETO -> Res.drawable.ic_boleto
        PaymentMethod.CARD -> Res.drawable.ic_card
        PaymentMethod.UNKNOWN -> Res.drawable.ic_payment_unknown
    }
