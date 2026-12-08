package dev.mathvicente.referrals.debug

import dev.mathvicente.referrals.data.FakeReferralsDataSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** As fontes dos cenários de debug (system-design, Cenários de debug). */
@OptIn(ExperimentalCoroutinesApi::class)
class ScenarioDataSourcesTest {

    /** Apoio a CA-30 (RN-21): o Primeira vez devolve a lista vazia e nem lê a fonte de base. */
    @Test
    fun givenEmptySource_whenReading_thenReturnsEmptyListWithoutReadingBase() = runTest {
        val base = FakeReferralsDataSource("""[{"id":"a"}]""")
        val source = DebugScenario.FIRST_TIME.dataSource(base)

        assertEquals("[]", source.read())
        assertEquals("[]", source.read())
        assertEquals(0, base.reads)
    }

    /** Apoio a CA-26 (RN-21): só a 1ª leitura falha; as seguintes leem a fonte de base. */
    @Test
    fun givenFailOnceSource_whenReadingThreeTimes_thenOnlyFirstFails() = runTest {
        val base = FakeReferralsDataSource("""[{"id":"a"}]""")
        val source = FailOnceReferralsDataSource(base)

        assertFailsWith<IllegalStateException> { source.read() }
        assertEquals("""[{"id":"a"}]""", source.read())
        assertEquals("""[{"id":"a"}]""", source.read())
        assertEquals(2, base.reads)
    }

    /** Apoio a CA-25 (RF-14): toda leitura espera 2 s de tempo virtual, com `delay` de coroutine, e depois lê a base. */
    @Test
    fun givenDelayedSource_whenReading_thenEachReadTakesTwoVirtualSeconds() = runTest {
        val base = FakeReferralsDataSource("[]")
        val source = DelayedReferralsDataSource(base)

        val first = async { source.read() }
        advanceTimeBy(1_999.milliseconds)
        runCurrent()
        assertFalse(first.isCompleted, "a leitura terminou antes de 2 s")
        assertEquals(0, base.reads)
        advanceTimeBy(1.milliseconds)
        runCurrent()
        assertTrue(first.isCompleted, "a leitura não terminou em 2 s")
        assertEquals("[]", first.await())

        source.read()
        assertEquals(4_000, currentTime)
        assertEquals(2, base.reads)
    }
}
