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
 * Serve para abrir a tela num estado difícil de reproduzir, como Erro ou Carregando. A lista de cenários mostra
 * cada entrada. A fábrica do host lê [dataSource], [clock] e [timeZone] para montar o `AppContainer`.
 *
 * Regras:
 * - O fuso de todos é `America/Sao_Paulo`.
 * - "Hoje" é o dia [today] ao meio-dia.
 * - Cada entrada declara a própria fonte, sem `when`.
 * - A feature nunca conhece o cenário. O cenário só troca a fonte e o relógio no `AppContainer`.
 */
public enum class DebugScenario(
    today: LocalDate,
    private val source: (base: ReferralsDataSource) -> ReferralsDataSource,
) {
    /** Padrão: o arquivo real, com hoje = 12/03/2026. Reproduz o layout. */
    DEFAULT(LocalDate(2026, 3, 12), { base -> base }),

    /** Sem indicação hoje: o arquivo real, com hoje = 15/06/2026. Nenhuma indicação é de hoje, e a missão do dia aparece. */
    NO_REFERRAL_TODAY(LocalDate(2026, 6, 15), { base -> base }),

    /** Primeira vez: a lista vazia, que leva a Sem indicações. */
    FIRST_TIME(LocalDate(2026, 3, 12), { EmptyReferralsDataSource() }),

    /** Erro e depois sucesso: a 1ª leitura falha, e "Tentar novamente" lê o arquivo real. */
    ERROR_THEN_SUCCESS(LocalDate(2026, 3, 12), { base -> FailOnceReferralsDataSource(base) }),

    /** Carregamento lento: toda leitura do arquivo real demora 2 s. */
    SLOW_LOADING(LocalDate(2026, 3, 12), { base -> DelayedReferralsDataSource(base) }),
    ;

    /** O fuso de todos os cenários. A fábrica do host o passa ao `AppContainer`. */
    internal val timeZone: TimeZone = TimeZone.of("America/Sao_Paulo")

    /** O relógio fixo do cenário: o dia da tabela, às 12:00 em [timeZone]. A fábrica do host o passa ao `AppContainer`. */
    internal val clock: Clock = FixedScenarioClock(LocalDateTime(today, LocalTime(12, 0)).toInstant(timeZone))

    /**
     * Cria a fonte do cenário sobre [base], que é o arquivo real fora dos testes. Os testes passam uma fonte falsa.
     * Cada chamada cria uma fonte nova, então cada entrada no cenário recomeça do zero.
     */
    internal fun dataSource(base: ReferralsDataSource = ResourceReferralsDataSource()): ReferralsDataSource = source(base)
}

/** O relógio fixo de um cenário: devolve sempre o mesmo [instant] (ADR-0003). Assim, "hoje" não muda durante o uso. */
private class FixedScenarioClock(private val instant: Instant) : Clock {
    override fun now(): Instant = instant
}
