package dev.mathvicente.referrals.domain

/** A fonte não pôde ser lida, ou o JSON é ilegível. Leva ao estado Erro (RN-21). Um item ruim nunca lança. */
internal class ReferralsUnavailableException(cause: Throwable? = null) :
    Exception("Referrals unavailable", cause)
