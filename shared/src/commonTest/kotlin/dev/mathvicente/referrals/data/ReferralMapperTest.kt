package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class ReferralMapperTest {

    /** data-source.md, `id`: ausente, vazio ou em branco descarta o item. */
    @Test
    fun givenMissingOrBlankId_whenMapping_thenDiscardsItem() = runTest {
        val load = loadFrom(listJson(itemJson("id" to null), itemJson("id" to "\"\""), itemJson("id" to "\"  \"")))

        assertEquals(emptyList(), load.referrals)
        assertEquals(3, load.discardedCount)
    }

    /** data-source.md, `id`: um id repetido mantém o primeiro e conta um descarte. */
    @Test
    fun givenDuplicateId_whenMapping_thenKeepsFirstAndCountsDiscard() = runTest {
        val load = loadFrom(listJson(itemJson("name" to "\"Ana\""), itemJson("name" to "\"Bia\"")))

        assertEquals(listOf("Ana"), load.referrals.map { it.name })
        assertEquals(1, load.discardedCount)
    }

    /** data-source.md, `id`: o primeiro válido fica, quando o primeiro com o mesmo id foi descartado. */
    @Test
    fun givenDuplicateIdAfterDiscardedItem_whenMapping_thenKeepsFirstValid() = runTest {
        val load = loadFrom(listJson(itemJson("amount" to null, "name" to "\"Ana\""), itemJson("name" to "\"Bia\"")))

        assertEquals(listOf("Bia"), load.referrals.map { it.name })
        assertEquals(1, load.discardedCount)
    }

    /** data-source.md, `name`: ausente ou em branco vira `null` (a UI mostra "Nome não informado"); o resto perde os espaços das pontas. */
    @Test
    fun givenMissingOrBlankName_whenMapping_thenNameIsNull() = runTest {
        val load = loadFrom(
            listJson(
                itemJson("id" to "\"a\"", "name" to null),
                itemJson("id" to "\"b\"", "name" to "\"\""),
                itemJson("id" to "\"c\"", "name" to "\"   \""),
                itemJson("id" to "\"d\"", "name" to "\" Ana \""),
            ),
        )

        assertEquals(listOf(null, null, null, "Ana"), load.referrals.map { it.name })
        assertEquals(0, load.discardedCount)
    }

    /** data-source.md, `product`: ausente ou vazio vira `null`, e a linha do produto some. */
    @Test
    fun givenMissingOrBlankProduct_whenMapping_thenProductIsNull() = runTest {
        val load = loadFrom(
            listJson(
                itemJson("id" to "\"a\"", "product" to null),
                itemJson("id" to "\"b\"", "product" to "\"\""),
                itemJson("id" to "\"c\"", "product" to "\" \""),
            ),
        )

        assertEquals(listOf(null, null, null), load.referrals.map { it.product })
    }

    /** data-source.md e RN-01: os enums são comparados sem diferenciar maiúsculas, depois de remover os espaços das pontas. */
    @Test
    fun givenEnumsWithCaseAndSpaces_whenMapping_thenMatchesKnownValues() = runTest {
        val load = loadFrom(
            listJson(
                itemJson("id" to "\"a\"", "status" to "\" valid \"", "channel" to "\"Ready_Delivery\"", "paymentMethod" to "\"card\""),
                itemJson("id" to "\"b\"", "status" to "\"in_review\"", "channel" to "\"\\tton_in_hand\\n\""),
            ),
        )

        val (first, second) = load.referrals
        assertEquals(ReferralStatus.VALID, first.status)
        assertEquals(ReferralChannel.READY_DELIVERY, first.channel)
        assertEquals(PaymentMethod.CARD, first.paymentMethod)
        assertEquals(ReferralStatus.IN_REVIEW, second.status)
        assertEquals(ReferralChannel.TON_IN_HAND, second.channel)
        assertEquals(0, load.unknownCount)
    }

    /** data-source.md e RN-02: um valor de enum desconhecido ou ausente vira UNKNOWN, e o item fica. */
    @Test
    fun givenUnknownOrMissingEnums_whenMapping_thenMapsToUnknown() = runTest {
        val load = loadFrom(
            listJson(itemJson("channel" to "\"WHATSAPP\"", "paymentMethod" to null, "status" to "\"IN REVIEW\"")),
        )

        val referral = load.referrals.single()
        assertEquals(ReferralChannel.UNKNOWN, referral.channel)
        assertEquals(PaymentMethod.UNKNOWN, referral.paymentMethod)
        assertEquals(ReferralStatus.UNKNOWN, referral.status)
        assertEquals(0, load.discardedCount)
    }

    /** data-source.md, `amount`, e RN-14: ausente, nulo, negativo ou não numérico descarta o item. */
    @Test
    fun givenMissingNullNegativeOrNonNumericAmount_whenMapping_thenDiscardsItem() = runTest {
        val load = loadFrom(
            listJson(
                itemJson("id" to "\"a\"", "amount" to null),
                itemJson("id" to "\"b\"", "amount" to "null"),
                itemJson("id" to "\"c\"", "amount" to "-10.0"),
                itemJson("id" to "\"d\"", "amount" to "\"310.0\""),
                itemJson("id" to "\"e\"", "amount" to "true"),
                itemJson("id" to "\"f\"", "amount" to "{}"),
            ),
        )

        assertEquals(emptyList(), load.referrals)
        assertEquals(6, load.discardedCount)
    }

    /** RN-14: o `amount` sai do texto original do número JSON, sem passar por ponto flutuante. */
    @Test
    fun givenDecimalAmount_whenMapping_thenConvertsToExactCents() = runTest {
        val load = loadFrom(listJson(itemJson("id" to "\"a\"", "amount" to "0.1"), itemJson("id" to "\"b\"", "amount" to "840.005")))

        assertEquals(listOf(Money(10), Money(84_001)), load.referrals.map { it.amount })
    }

    /** data-source.md, `createdAt`: ausente ou inválido descarta o item; o texto ISO-8601 vira o instante certo. */
    @Test
    fun givenMissingOrInvalidCreatedAt_whenMapping_thenDiscardsItem() = runTest {
        val load = loadFrom(
            listJson(
                itemJson("id" to "\"a\"", "createdAt" to null),
                itemJson("id" to "\"b\"", "createdAt" to "\"ontem\""),
                itemJson("id" to "\"c\"", "createdAt" to "\"2026-03-12\""),
                itemJson("id" to "\"d\"", "createdAt" to "\"2026-03-12T14:42:10Z\""),
                itemJson("id" to "\"e\"", "createdAt" to "\"2026-03-12T11:42:10-03:00\""),
            ),
        )

        val expected = Instant.parse("2026-03-12T14:42:10Z")
        assertEquals(listOf(expected, expected), load.referrals.map { it.createdAt })
        assertEquals(3, load.discardedCount)
    }

    /** data-source.md, "outro campo": um campo desconhecido é ignorado. */
    @Test
    fun givenUnknownFields_whenMapping_thenIgnoresThem() = runTest {
        val load = loadFrom(listJson(itemJson("extra" to "{\"a\":[1,2]}", "commission" to "12.5")))

        assertEquals("ind_001", load.referrals.single().id)
        assertEquals(0, load.discardedCount)
    }

    /** RN-21 e data-source.md: um item que não é objeto, ou que tem um campo de tipo errado, é descartado sem lançar. */
    @Test
    fun givenNonObjectOrWrongTypedItem_whenGettingReferrals_thenDiscardsOnlyThatItem() = runTest {
        val load = loadFrom(
            listJson("42", "null", itemJson("id" to "\"x\"", "name" to "{\"a\":1}"), itemJson("id" to "7"), itemJson()),
        )

        assertEquals(listOf("ind_001"), load.referrals.map { it.id })
        assertEquals(4, load.discardedCount)
    }

    /** data-source.md: o mapper aplica o padrão de cada campo opcional no item mínimo válido. */
    @Test
    fun givenMinimalValidItem_whenMapping_thenAppliesDefaults() = runTest {
        val load = loadFrom("""[{"id":"ind_009","amount":310,"createdAt":"2026-03-12T14:42:10Z"}]""")

        val referral = load.referrals.single()
        assertNull(referral.name)
        assertNull(referral.product)
        assertEquals(Money(31_000), referral.amount)
        assertEquals(ReferralStatus.UNKNOWN, referral.status)
        assertEquals(1, load.unknownCount)
    }
}
