package dev.mathvicente.referrals.domain

/**
 * O ponto de registro dos eventos de produto (analytics.md). Serve para medir o uso da tela sem prender o
 * domínio a uma ferramenta de analytics. Os ViewModels chamam [track] com um [AnalyticsEvent].
 *
 * Regras:
 * - Só os ViewModels disparam eventos. A UI nunca chama [track].
 * - A implementação do app é o `ConsoleAnalyticsTracker`, que só imprime a linha.
 */
internal interface AnalyticsTracker {
    fun track(event: AnalyticsEvent)
}

/**
 * Os eventos de produto que a feature registra (analytics.md). Cada subtipo é um evento, com só as propriedades
 * que a spec define. O ViewModel cria o evento e o passa a [AnalyticsTracker.track].
 *
 * Regras:
 * - São tipos selados: um evento novo obriga cada `when` sobre eles a tratar o novo caso.
 * - Nenhum campo é texto livre. O evento nunca leva nome, `id`, valor em dinheiro nem link
 *   (Privacidade, CA-58).
 */
internal sealed interface AnalyticsEvent {

    /**
     * O evento `referrals_screen_viewed`: a lista terminou de carregar. Mede o que o parceiro viu ao abrir a tela.
     *
     * Regras:
     * - É registrado uma vez por leitura, quando a tela sai de Carregando (CA-52, CA-53).
     * - [content] diz o estado em que a tela ficou: com conteúdo, Sem resultado, Sem indicações ou Erro.
     */
    data class ReferralsScreenViewed(
        val content: Content,
        val dailyMissionVisible: Boolean,
        val itemCount: Int,
        val unknownCount: Int,
        val discardedCount: Int,
    ) : AnalyticsEvent {
        enum class Content { LOADED, NO_RESULTS, EMPTY, ERROR }
    }

    /**
     * O evento `referrals_filter_applied`: o filtro mudou. Mede quais filtros o parceiro usa.
     * Cada subtipo diz qual filtro mudou. [resultCount] é o tamanho do recorte depois da mudança (CA-54, CA-55).
     */
    sealed interface ReferralsFilterApplied : AnalyticsEvent {
        val resultCount: Int

        /** O filtro de status mudou: sai como `filter=status`, com o código da opção em `value`. */
        data class Status(val filter: StatusFilter, override val resultCount: Int) : ReferralsFilterApplied

        /** O filtro de período mudou: sai como `filter=period`, com o código da opção em `value`. */
        data class Period(val filter: PeriodFilter, override val resultCount: Int) : ReferralsFilterApplied

        /** O parceiro tocou em "Limpar filtros": sai como `filter=clear`, sem `value`. */
        data class Cleared(override val resultCount: Int) : ReferralsFilterApplied
    }

    /**
     * O evento `referral_detail_opened`: o parceiro abriu o detalhe de uma indicação, com o [status] dela.
     * É registrado uma vez, quando o detalhe carrega a indicação (CA-56).
     */
    data class ReferralDetailOpened(val status: ReferralStatus) : AnalyticsEvent

    /**
     * O evento `referral_link_shared`: o parceiro tocou num botão de compartilhar o link (CA-57).
     * [placement] diz em qual dos lugares da tela fica o botão.
     */
    data class ReferralLinkShared(val placement: SharePlacement) : AnalyticsEvent
}
