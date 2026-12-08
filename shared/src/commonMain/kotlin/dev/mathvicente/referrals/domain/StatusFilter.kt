package dev.mathvicente.referrals.domain

/**
 * O filtro de status: "Todos" ou um único status (RN-04). Limita o recorte e decide o status do resumo.
 * A folha de filtro mostra as [Options]. O valor escolhido vai em [ReferralFilters.status].
 *
 * Regras:
 * - A seleção é única (RN-04).
 * - O padrão é [All] (RN-08).
 */
internal sealed interface StatusFilter {

    /** A opção "Todos": deixa passar todos os status, inclusive [ReferralStatus.UNKNOWN] (RN-02). */
    data object All : StatusFilter

    /** Deixa passar só o [status] escolhido. As opções da UI nunca oferecem [ReferralStatus.UNKNOWN] (RN-02). */
    data class Only(val status: ReferralStatus) : StatusFilter

    companion object {
        /**
         * As opções que a folha de filtro mostra, na ordem da RN-04: Todos e os 5 status conhecidos.
         * Não inclui [ReferralStatus.UNKNOWN] (RN-02).
         */
        val Options: List<StatusFilter> = listOf(All) +
            listOf(
                ReferralStatus.VALID,
                ReferralStatus.PENDING,
                ReferralStatus.IN_REVIEW,
                ReferralStatus.REVERSED,
                ReferralStatus.INVALID,
            ).map(::Only)
    }
}
