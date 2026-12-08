package dev.mathvicente.referrals.debug

import dev.mathvicente.referrals.data.FakeReferralsDataSource
import dev.mathvicente.referrals.domain.ReferralCalendar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** O mapeamento de cada cenário para o fuso, o relógio e a fonte (system-design, Cenários de debug). */
class DebugScenarioTest {

    /** RN-03 (verification, Preparação): o fuso de todos os cenários é `America/Sao_Paulo`, seja qual for o do aparelho. */
    @Test
    fun givenAnyScenario_whenReadingTimeZone_thenIsSaoPaulo() {
        DebugScenario.entries.forEach { scenario ->
            assertEquals("America/Sao_Paulo", scenario.timeZone.id, "cenário $scenario")
        }
    }

    /**
     * RN-03 e RN-17 (verification, seções 1 a 5): "hoje" é o dia da tabela, ao meio-dia em São Paulo. O Sem
     * indicação hoje fica em 15/06/2026, e todos os outros em 12/03/2026.
     */
    @Test
    fun givenEachScenario_whenAskingToday_thenMatchesTableAtNoon() {
        val march12 = LocalDate(2026, 3, 12)
        val expected = mapOf(
            DebugScenario.DEFAULT to march12,
            DebugScenario.NO_REFERRAL_TODAY to LocalDate(2026, 6, 15),
            DebugScenario.FIRST_TIME to march12,
            DebugScenario.ERROR_THEN_SUCCESS to march12,
            DebugScenario.SLOW_LOADING to march12,
        )
        assertEquals(DebugScenario.entries.toSet(), expected.keys)

        DebugScenario.entries.forEach { scenario ->
            val calendar = ReferralCalendar(scenario.clock, scenario.timeZone)
            val now = calendar.localDateTime(scenario.clock.now())
            assertEquals(expected.getValue(scenario), calendar.today(), "hoje do cenário $scenario")
            assertEquals(LocalTime(12, 0), now.time, "hora do cenário $scenario")
        }
    }

    /** RN-21 (verification, seções 1 e 2): o Padrão e o Sem indicação hoje leem a fonte de base sem mudar nada. */
    @Test
    fun givenRealFileScenarios_whenReading_thenPassBaseSourceThrough() = runTest {
        listOf(DebugScenario.DEFAULT, DebugScenario.NO_REFERRAL_TODAY).forEach { scenario ->
            val base = FakeReferralsDataSource("""[{"id":"a"}]""")

            assertEquals("""[{"id":"a"}]""", scenario.dataSource(base).read(), "cenário $scenario")
            assertEquals(1, base.reads, "leituras do cenário $scenario")
        }
    }
}
