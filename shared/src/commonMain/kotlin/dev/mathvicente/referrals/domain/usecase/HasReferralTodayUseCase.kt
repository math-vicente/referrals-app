package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralCalendar

/**
 * Diz se alguma indicação tem a data local de hoje (RN-17). Serve para decidir se a missão do dia aparece.
 * O `ReferralsViewModel` chama depois de cada leitura com sucesso. Com `false`, a missão aparece, menos em
 * Sem indicações.
 *
 * Regras:
 * - Recebe a lista inteira, não o recorte: os filtros não mudam a missão do dia.
 */
internal class HasReferralTodayUseCase(private val calendar: ReferralCalendar) {

    operator fun invoke(referrals: List<Referral>): Boolean {
        val today = calendar.today()
        return referrals.any { calendar.localDate(it.createdAt) == today }
    }
}
