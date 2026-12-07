package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.referral
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class GroupReferralsByDayUseCaseTest {

    private val group = GroupReferralsByDayUseCase(calendarAt())

    /** CA-01 (RN-12): 3 dias diferentes viram 3 grupos, do mais recente ao mais antigo. */
    @Test
    fun givenReferralsOnThreeDays_whenGrouping_thenThreeGroupsFromNewestToOldest() {
        val referrals = listOf(
            referral("a", "2026-03-12T14:00:00Z"),
            referral("b", "2026-03-10T14:00:00Z"),
            referral("c", "2026-03-11T14:00:00Z"),
        )

        val groups = group(referrals)

        assertEquals(
            listOf(LocalDate(2026, 3, 12), LocalDate(2026, 3, 11), LocalDate(2026, 3, 10)),
            groups.map { it.date },
        )
    }

    /** CA-02 (RN-03, RN-12): em São Paulo, 2026-03-12T01:40:00Z fica no grupo de 11/03/2026. */
    @Test
    fun givenSaoPauloAndEarlyUtcInstant_whenGrouping_thenReferralFallsOnPreviousLocalDay() {
        val groups = group(listOf(referral("ind_001", "2026-03-12T01:40:00Z")))

        assertEquals(LocalDate(2026, 3, 11), groups.single().date)
    }

    /** CA-03 (RN-12): a ordem do arquivo nunca importa. */
    @Test
    fun givenShuffledReferrals_whenGrouping_thenSameOrderAsSortedInput() {
        val sorted = listOf(
            referral("ind_001", "2026-03-12T14:00:00Z"),
            referral("ind_003", "2026-03-12T10:00:00Z"),
            referral("ind_004", "2026-03-12T10:00:00Z"),
            referral("ind_002", "2026-03-11T20:00:00Z"),
            referral("ind_005", "2026-03-11T09:00:00Z"),
        )
        val expected = group(sorted)
        val shuffles = listOf(sorted.reversed(), listOf(2, 4, 0, 3, 1).map(sorted::get), listOf(3, 1, 4, 2, 0).map(sorted::get))

        shuffles.forEach { assertEquals(expected, group(it)) }
        assertEquals(
            listOf(listOf("ind_001", "ind_003", "ind_004"), listOf("ind_002", "ind_005")),
            expected.map { day -> day.referrals.map { it.id } },
        )
    }

    /** CA-04 (RN-12): no mesmo instante, o id menor vem primeiro. */
    @Test
    fun givenTwoReferralsAtSameInstant_whenGrouping_thenLowerIdComesFirst() {
        val groups = group(
            listOf(
                referral("ind_002", "2026-03-11T14:00:00Z"),
                referral("ind_001", "2026-03-11T14:00:00Z"),
            ),
        )

        assertEquals(listOf("ind_001", "ind_002"), groups.single().referrals.map { it.id })
    }

    /** CA-05, parte de domínio (RN-13, RN-03): só o grupo da data local de hoje é marcado como hoje. */
    @Test
    fun givenReferralOnLocalToday_whenGrouping_thenOnlyThatGroupIsToday() {
        val groups = group(
            listOf(
                referral("ind_001", "2026-03-12T14:00:00Z"),
                referral("ind_002", "2026-03-11T14:00:00Z"),
            ),
        )

        assertEquals(listOf(true, false), groups.map { it.isToday })
    }

    /** CA-05, parte de domínio (RN-03, RN-13): perto da meia-noite, hoje segue a data local, não a de UTC. */
    @Test
    fun givenInstantsAroundLocalMidnight_whenGrouping_thenTodayFollowsLocalDate() {
        val groups = group(
            listOf(
                referral("ind_001", "2026-03-13T02:30:00Z"), // 12/03 23:30 em SP
                referral("ind_002", "2026-03-12T02:00:00Z"), // 11/03 23:00 em SP
            ),
        )

        assertEquals(listOf(LocalDate(2026, 3, 12), LocalDate(2026, 3, 11)), groups.map { it.date })
        assertEquals(listOf(true, false), groups.map { it.isToday })
    }
}
