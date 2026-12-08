package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.usecase.CalculateReferralsSummaryUseCase
import dev.mathvicente.referrals.domain.usecase.FilterReferralsUseCase
import dev.mathvicente.referrals.domain.usecase.GroupReferralsByDayUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

/**
 * CA-43: confere os números do `verification.md` sobre o `statements.json` real, no cenário Padrão
 * (hoje = 12/03/2026 em `America/Sao_Paulo`). É o único teste que repete esses números.
 *
 * Regras:
 * - O `commonTest` roda na JVM e no simulador iOS. Por isso, o mesmo teste prova que as duas plataformas
 *   mostram os mesmos grupos, quantidades e valores.
 */
class StatementsOraclesTest {

    private val calendar = calendarAt()
    private val filter = FilterReferralsUseCase(calendar)
    private val group = GroupReferralsByDayUseCase(calendar)
    private val summarize = CalculateReferralsSummaryUseCase()

    private suspend fun realReferrals(): List<Referral> =
        ReferralsRepositoryImpl(ResourceReferralsDataSource(), InlineDispatcher).getReferrals().referrals

    /** O que a tela mostra para um recorte: o resumo (quantidade e centavos), o número de itens e o número de dias. */
    private data class Oracle(val count: Int, val cents: Long, val items: Int, val days: Int)

    private fun slice(referrals: List<Referral>, filters: ReferralFilters): Oracle {
        val slice = filter(referrals, filters)
        val summary = summarize(slice, filters.status)
        return Oracle(summary.count, summary.total.cents, slice.size, group(slice).size)
    }

    /** CA-43, verification.md 1.1, 1.3 e 1.6 a 1.8: o resumo, os itens e os dias de cada período. */
    @Test
    fun givenRealFile_whenSelectingEachPeriod_thenMatchesVerificationNumbers() = runTest {
        val referrals = realReferrals()
        fun period(period: PeriodFilter) = slice(referrals, ReferralFilters(StatusFilter.All, period))

        assertEquals(Oracle(15, 707_000, 40, 32), period(PeriodFilter.ALL_TIME))
        assertEquals(Oracle(4, 366_000, 18, 11), period(PeriodFilter.CURRENT_MONTH))
        assertEquals(Triple(11, 341_000L, 22), period(PeriodFilter.PREVIOUS_MONTH).let { Triple(it.count, it.cents, it.items) })
        assertEquals(Triple(11, 583_000L, 32), period(PeriodFilter.LAST_30_DAYS).let { Triple(it.count, it.cents, it.items) })
        assertEquals(period(PeriodFilter.ALL_TIME), period(PeriodFilter.LAST_90_DAYS))
        assertEquals(period(PeriodFilter.ALL_TIME), period(PeriodFilter.LAST_180_DAYS))
    }

    /** CA-43, verification.md 1.4 e 1.9: o resumo de cada status, em Todo o período e com Mês atual. */
    @Test
    fun givenRealFile_whenSelectingEachStatus_thenMatchesVerificationNumbers() = runTest {
        val referrals = realReferrals()
        fun total(status: ReferralStatus, period: PeriodFilter = PeriodFilter.ALL_TIME): Pair<Int, Long> {
            val filters = ReferralFilters(StatusFilter.Only(status), period)
            val summary = summarize(filter(referrals, filters), filters.status)
            return summary.count to summary.total.cents
        }

        assertEquals(15 to 707_000L, total(ReferralStatus.VALID))
        assertEquals(7 to 217_000L, total(ReferralStatus.PENDING))
        assertEquals(6 to 186_000L, total(ReferralStatus.IN_REVIEW))
        assertEquals(7 to 270_000L, total(ReferralStatus.REVERSED))
        assertEquals(5 to 344_000L, total(ReferralStatus.INVALID))
        assertEquals(4 to 124_000L, total(ReferralStatus.PENDING, PeriodFilter.CURRENT_MONTH))
    }

    /** CA-43, verification.md 1.2 e 1.6: a ordem dos primeiros grupos e a data local da Vanessa Q. */
    @Test
    fun givenRealFile_whenGroupingAllTime_thenFirstGroupsAndLocalDatesMatch() = runTest {
        val groups = group(realReferrals())

        assertEquals(LocalDate(2026, 3, 12), groups[0].date)
        assertEquals(true, groups[0].isToday)
        assertEquals(listOf("Gabrielle V", "Joca C", "Thay S", "Uira S"), groups[0].referrals.map { it.name })
        assertEquals(LocalDate(2026, 3, 11), groups[1].date)
        assertEquals(listOf("Igor C", "Maria A", "João B", "Lucas D"), groups[1].referrals.map { it.name })
        val vanessa = groups.first { day -> day.referrals.any { it.name == "Vanessa Q" } }
        assertEquals(LocalDate(2026, 2, 28), vanessa.date)
    }
}
