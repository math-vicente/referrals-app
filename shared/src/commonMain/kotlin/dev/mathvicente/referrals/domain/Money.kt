package dev.mathvicente.referrals.domain

import kotlin.jvm.JvmInline

/**
 * Valor em dinheiro, sempre em real (BRL), guardado em centavos inteiros (RN-14, RN-15).
 * As somas são em [Long] e nunca arredondam. Nunca use ponto flutuante para valor.
 */
@JvmInline
internal value class Money(val cents: Long) {

    operator fun plus(other: Money): Money = Money(cents + other.cents)

    companion object {
        val ZERO: Money = Money(0L)
    }
}
