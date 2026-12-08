package dev.mathvicente.referrals.domain

/**
 * O erro de leitura: a fonte não pôde ser lida, ou o JSON é ilegível. O repositório lança, e o ViewModel
 * pega e mostra o estado Erro (RN-21).
 *
 * Regras:
 * - Um item ruim nunca lança: o item é descartado, e os outros aparecem.
 */
internal class ReferralsUnavailableException(cause: Throwable? = null) :
    Exception("Referrals unavailable", cause)
