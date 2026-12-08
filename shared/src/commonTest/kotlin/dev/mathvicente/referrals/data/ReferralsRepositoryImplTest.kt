package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.ReferralsLoad
import dev.mathvicente.referrals.domain.ReferralsSummary
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.usecase.CalculateReferralsSummaryUseCase
import dev.mathvicente.referrals.domain.usecase.FilterReferralsUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlinx.coroutines.test.runTest

class ReferralsRepositoryImplTest {

    /** CA-28 (RN-21): um JSON ilegível leva a Erro, e não a Sem indicações. */
    @Test
    fun givenUnreadableJson_whenGettingReferrals_thenThrowsReferralsUnavailable() = runTest {
        val repository = ReferralsRepositoryImpl(FakeReferralsDataSource("{not json"), InlineDispatcher)

        assertFailsWith<ReferralsUnavailableException> { repository.getReferrals() }
    }

    /** CA-28 (RN-21): um JSON que não é uma lista leva a Erro, e nunca a uma lista vazia. */
    @Test
    fun givenJsonThatIsNotAList_whenGettingReferrals_thenThrowsReferralsUnavailable() = runTest {
        listOf("""{"items":[]}""", "null", "\"x\"", "42", "").forEach { text ->
            val repository = ReferralsRepositoryImpl(FakeReferralsDataSource(text), InlineDispatcher)

            assertFailsWith<ReferralsUnavailableException>("texto \"$text\"") { repository.getReferrals() }
        }
    }

    /** RN-21 (apoia CA-26 e CA-27): uma falha de leitura da fonte vira ReferralsUnavailableException, com a causa. */
    @Test
    fun givenFailingSource_whenGettingReferrals_thenThrowsReferralsUnavailable() = runTest {
        val failure = IllegalStateException("disk")
        val repository = ReferralsRepositoryImpl(FakeReferralsDataSource(failure = failure), InlineDispatcher)

        val error = assertFailsWith<ReferralsUnavailableException> { repository.getReferrals() }
        assertSame(failure, error.cause)
    }

    /** RN-21 (apoia CA-30): o arquivo `[]` é uma lista vazia, não um erro. */
    @Test
    fun givenEmptyList_whenGettingReferrals_thenReturnsEmptyLoad() = runTest {
        assertEquals(ReferralsLoad(emptyList(), discardedCount = 0), loadFrom("[]"))
    }

    /** RN-21 e REQ-003: quando todos os itens são descartados, a leitura é vazia (Sem indicações), com os descartes contados. */
    @Test
    fun givenAllItemsDiscarded_whenGettingReferrals_thenReturnsEmptyLoadWithDiscards() = runTest {
        assertEquals(ReferralsLoad(emptyList(), discardedCount = 2), loadFrom("""[{"id":""},{}]"""))
    }

    /** CA-34 (RN-02): um item com status `CHARGEBACK` vira UNKNOWN e continua na lista. */
    @Test
    fun givenChargebackStatus_whenGettingReferrals_thenMapsToUnknownAndKeepsItem() = runTest {
        val load = loadFrom(chargebackJson)

        assertEquals(listOf("ind_001", "ind_002"), load.referrals.map { it.id })
        assertEquals(ReferralStatus.UNKNOWN, load.referrals[1].status)
        assertEquals(0, load.discardedCount)
        assertEquals(1, load.unknownCount)
    }

    /** CA-34 (RN-02, RN-09, RN-10): o item `CHARGEBACK` aparece só em Todos, some com qualquer status filtrado e não muda o resumo. */
    @Test
    fun givenChargebackItem_whenFilteringAndSummarizing_thenShowsOnlyInAllAndStaysOutOfSummary() = runTest {
        val referrals = loadFrom(chargebackJson).referrals
        val filter = FilterReferralsUseCase(calendarAt())
        val summarize = CalculateReferralsSummaryUseCase()
        val validSummary = ReferralsSummary(ReferralStatus.VALID, count = 1, total = Money(31_000))

        val all = filter(referrals, ReferralFilters.Default)
        assertEquals(listOf("ind_001", "ind_002"), all.map { it.id })
        assertEquals(validSummary, summarize(all, StatusFilter.All))

        ReferralStatus.entries.filter { it != ReferralStatus.UNKNOWN }.forEach { status ->
            val only = StatusFilter.Only(status)
            val slice = filter(referrals, ReferralFilters(only, PeriodFilter.ALL_TIME))
            assertEquals(false, slice.any { it.id == "ind_002" }, "status $status")
        }
        val validOnly = StatusFilter.Only(ReferralStatus.VALID)
        assertEquals(validSummary, summarize(filter(referrals, ReferralFilters(validOnly, PeriodFilter.ALL_TIME)), validOnly))
    }

    /** CA-35 (RN-14, RN-21): um item sem `amount` e outro com `createdAt` inválido somem, e os outros aparecem. */
    @Test
    fun givenItemWithoutAmountAndItemWithInvalidDate_whenGettingReferrals_thenDropsBothAndKeepsOthers() = runTest {
        val load = loadFrom(
            listJson(
                itemJson(),
                itemJson("id" to "\"ind_002\"", "amount" to null),
                itemJson("id" to "\"ind_003\"", "createdAt" to "\"ontem\""),
                itemJson("id" to "\"ind_004\""),
            ),
        )

        assertEquals(listOf("ind_001", "ind_004"), load.referrals.map { it.id })
        assertEquals(2, load.discardedCount)
    }

    /** data-source.md, Repositório: o detalhe usa a lista em memória e não relê a fonte. */
    @Test
    fun givenLoadedList_whenGettingReferralById_thenUsesMemoryWithoutRereading() = runTest {
        val source = FakeReferralsDataSource(listJson(itemJson(), itemJson("id" to "\"ind_002\"")))
        val repository = ReferralsRepositoryImpl(source, InlineDispatcher)
        repository.getReferrals()

        assertEquals("ind_002", repository.getReferral("ind_002")?.id)
        assertNull(repository.getReferral("ind_999"))
        assertEquals(1, source.reads)
    }

    /** data-source.md, Repositório: sem lista em memória, o detalhe relê a fonte uma vez. */
    @Test
    fun givenNoLoadedList_whenGettingReferralById_thenReadsSourceOnce() = runTest {
        val source = FakeReferralsDataSource(listJson(itemJson()))
        val repository = ReferralsRepositoryImpl(source, InlineDispatcher)

        assertEquals("ind_001", repository.getReferral("ind_001")?.id)
        assertNull(repository.getReferral("ind_999"))
        assertEquals(1, source.reads)
    }

    /**
     * data-source.md, Fonte: cada chamada de [ReferralsRepositoryImpl.getReferrals] relê o arquivo, como o
     * "Tentar novamente" pede. Uma falha nessa releitura não apaga a última lista: o detalhe ainda acha a indicação.
     */
    @Test
    fun givenRetry_whenGettingReferralsAgain_thenRereadsSource() = runTest {
        val source = FakeReferralsDataSource(listJson(itemJson()))
        val repository = ReferralsRepositoryImpl(source, InlineDispatcher)
        repository.getReferrals()

        source.failure = IllegalStateException("offline")
        assertFailsWith<ReferralsUnavailableException> { repository.getReferrals() }
        assertEquals("ind_001", repository.getReferral("ind_001")?.id)
        assertEquals(2, source.reads)
    }

    private val chargebackJson = listJson(itemJson(), itemJson("id" to "\"ind_002\"", "status" to "\"CHARGEBACK\""))
}
