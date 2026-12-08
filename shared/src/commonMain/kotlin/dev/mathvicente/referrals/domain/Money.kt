package dev.mathvicente.referrals.domain

import kotlin.jvm.JvmInline

/**
 * Um valor em dinheiro, sempre em real (BRL), guardado em centavos inteiros (RN-14, RN-15).
 * Serve para que nenhuma conta perca centavos. Crie com `Money(cents)`, some com `+` e comece uma soma
 * com [ZERO]. Para mostrar, passe o valor ao `MoneyFormatter`.
 *
 * Regras:
 * - As somas são em [Long] e nunca arredondam.
 * - Nunca use ponto flutuante para valor.
 */
@JvmInline
internal value class Money(val cents: Long) {

    operator fun plus(other: Money): Money = Money(cents + other.cents)

    companion object {
        val ZERO: Money = Money(0L)
    }
}
