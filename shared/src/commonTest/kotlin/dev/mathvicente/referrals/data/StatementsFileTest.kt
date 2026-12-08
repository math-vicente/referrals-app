package dev.mathvicente.referrals.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class StatementsFileTest {

    /**
     * plan.md, passo 3, e verification.md (7.1): o `statements.json` real, lido por `Res.readBytes`,
     * é decodificado sem nenhum descarte: 40 indicações, nenhuma com valor desconhecido.
     */
    @Test
    fun givenRealStatementsFile_whenLoadingThroughResourceSource_thenDecodesAllWithoutDiscards() = runTest {
        val load = ReferralsRepositoryImpl(ResourceReferralsDataSource(), InlineDispatcher).getReferrals()

        assertEquals(40, load.referrals.size)
        assertEquals(0, load.discardedCount)
        assertEquals(0, load.unknownCount)
        assertEquals((1..40).map { "ind_" + it.toString().padStart(3, '0') }, load.referrals.map { it.id }.sorted())
    }
}
