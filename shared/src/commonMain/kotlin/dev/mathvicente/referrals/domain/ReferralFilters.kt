package dev.mathvicente.referrals.domain

/** Os dois filtros da tela. Mudar um não muda o outro (RN-07). */
internal data class ReferralFilters(
    val status: StatusFilter,
    val period: PeriodFilter,
) {
    /** Verdadeiro quando os filtros diferem do padrão (RN-08). */
    val isActive: Boolean get() = this != Default

    companion object {
        /** O filtro padrão, e o destino de "Limpar filtros": Todos com Todo o período (RN-08). */
        val Default: ReferralFilters = ReferralFilters(StatusFilter.All, PeriodFilter.ALL_TIME)
    }
}
