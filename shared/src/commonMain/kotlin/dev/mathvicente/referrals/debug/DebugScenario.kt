package dev.mathvicente.referrals.debug

import dev.mathvicente.referrals.data.ReferralsDataSource
import dev.mathvicente.referrals.data.ResourceReferralsDataSource
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

/**
 * Um cenário de debug: uma combinação de fonte e relógio, só no build de debug (system-design, Cenários de debug).
 * O fuso de todos é `America/Sao_Paulo`, e "hoje" é o dia [today] ao meio-dia. Cada entrada declara a própria
 * fonte, sem `when`: a feature nunca conhece o cenário, que só troca a fonte e o relógio no `AppContainer`.
 */
public enum class DebugScenario(
    today: LocalDate,
    private val source: (base: ReferralsDataSource) -> ReferralsDataSource,
) {
    /** O arquivo real, com hoje = 12/03/2026: reproduz o layout. */
    DEFAULT(LocalDate(2026, 3, 12), { base -> base }),

    /** O arquivo real, com hoje = 15/06/2026: nenhuma indicação hoje, e a missão do dia aparece. */
    NO_REFERRAL_TODAY(LocalDate(2026, 6, 15), { base -> base }),

    /** A lista vazia: Sem indicações. */
    FIRST_TIME(LocalDate(2026, 3, 12), { EmptyReferralsDataSource() }),

    /** A 1ª leitura falha, e "Tentar novamente" lê o arquivo real. */
    ERROR_THEN_SUCCESS(LocalDate(2026, 3, 12), { base -> FailOnceReferralsDataSource(base) }),

    /** Toda leitura do arquivo real demora 2 s. */
    SLOW_LOADING(LocalDate(2026, 3, 12), { base -> DelayedReferralsDataSource(base) }),
    ;

    /** O fuso de todos os cenários. */
    internal val timeZone: TimeZone = TimeZone.of("America/Sao_Paulo")

    /** O relógio fixo do cenário: o dia da tabela, às 12:00 em [timeZone]. */
    internal val clock: Clock = FixedScenarioClock(LocalDateTime(today, LocalTime(12, 0)).toInstant(timeZone))

    /** A fonte do cenário sobre [base], que é o arquivo real fora dos testes. Cada chamada cria uma fonte nova. */
    internal fun dataSource(base: ReferralsDataSource = ResourceReferralsDataSource()): ReferralsDataSource = source(base)
}

/** O relógio fixo de um cenário: sempre o mesmo [instant] (ADR-0003). */
private class FixedScenarioClock(private val instant: Instant) : Clock {
    override fun now(): Instant = instant
}
