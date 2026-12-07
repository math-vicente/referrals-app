package dev.mathvicente.referrals.domain

/** Filtro de status, de seleção única (RN-04). O padrão é [All] (RN-08). */
sealed interface StatusFilter {

    /** Todos os status, inclusive [ReferralStatus.UNKNOWN] (RN-02). */
    data object All : StatusFilter

    /** Só o [status] escolhido. As opções da UI nunca oferecem [ReferralStatus.UNKNOWN] (RN-02). */
    data class Only(val status: ReferralStatus) : StatusFilter
}
