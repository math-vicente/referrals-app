package dev.mathvicente.referrals.domain

/** Registra eventos de produto (analytics.md). Só os ViewModels disparam eventos. */
internal interface AnalyticsTracker {
    fun track(event: AnalyticsEvent)
}

/**
 * Os eventos de produto (analytics.md). São tipos selados, sem nenhum campo de texto livre:
 * nunca levam nome, `id`, valor em dinheiro nem link (Privacidade, CA-58).
 */
internal sealed interface AnalyticsEvent {

    /** `referrals_screen_viewed`: uma vez por leitura, quando a tela sai de Carregando (CA-52, CA-53). */
    data class ReferralsScreenViewed(
        val content: Content,
        val dailyMissionVisible: Boolean,
        val itemCount: Int,
        val unknownCount: Int,
        val discardedCount: Int,
    ) : AnalyticsEvent {
        enum class Content { LOADED, NO_RESULTS, EMPTY, ERROR }
    }

    /** `referrals_filter_applied`: o filtro mudou. [resultCount] é o tamanho do recorte (CA-54, CA-55). */
    sealed interface ReferralsFilterApplied : AnalyticsEvent {
        val resultCount: Int

        /** `filter=status`, com o código da opção em `value`. */
        data class Status(val filter: StatusFilter, override val resultCount: Int) : ReferralsFilterApplied

        /** `filter=period`, com o código da opção em `value`. */
        data class Period(val filter: PeriodFilter, override val resultCount: Int) : ReferralsFilterApplied

        /** `filter=clear`, sem `value`. */
        data class Cleared(override val resultCount: Int) : ReferralsFilterApplied
    }

    /** `referral_detail_opened`: uma vez, quando o detalhe carrega a indicação (CA-56). */
    data class ReferralDetailOpened(val status: ReferralStatus) : AnalyticsEvent

    /** `referral_link_shared`: o parceiro tocou num botão de compartilhar o link (CA-57). */
    data class ReferralLinkShared(val placement: SharePlacement) : AnalyticsEvent
}
