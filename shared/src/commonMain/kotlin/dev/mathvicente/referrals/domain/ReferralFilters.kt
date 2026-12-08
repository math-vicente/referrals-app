package dev.mathvicente.referrals.domain

/**
 * Os dois filtros da tela: o de status e o de período. Juntos, eles definem o recorte.
 * O `ReferralsViewModel` guarda o valor atual e troca um campo com `copy` quando o parceiro escolhe uma opção.
 *
 * Regras:
 * - Mudar um filtro não muda o outro (RN-07).
 */
internal data class ReferralFilters(
    val status: StatusFilter,
    val period: PeriodFilter,
) {
    /** Verdadeiro quando os filtros diferem do padrão (RN-08). A barra de filtros usa para mostrar o ponto no funil. */
    val isActive: Boolean get() = this != Default

    companion object {
        /** O filtro padrão: Todos com Todo o período (RN-08). A tela abre com ele, e "Limpar filtros" volta para ele. */
        val Default: ReferralFilters = ReferralFilters(StatusFilter.All, PeriodFilter.ALL_TIME)
    }
}
