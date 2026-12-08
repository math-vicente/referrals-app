package dev.mathvicente.referrals.domain

/** Filtro de status, de seleção única (RN-04). O padrão é [All] (RN-08). */
internal sealed interface StatusFilter {

    /** Todos os status, inclusive [ReferralStatus.UNKNOWN] (RN-02). */
    data object All : StatusFilter

    /** Só o [status] escolhido. As opções da UI nunca oferecem [ReferralStatus.UNKNOWN] (RN-02). */
    data class Only(val status: ReferralStatus) : StatusFilter

    companion object {
        /** As opções do filtro, na ordem da RN-04: Todos e os 5 status conhecidos, sem [ReferralStatus.UNKNOWN] (RN-02). */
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
