package dev.mathvicente.referrals.presentation.share

/**
 * Devolve o primeiro nome do cliente, usado na mensagem de reenvio do link (UI-002).
 * O `ReferralDetailViewModel` chama com o nome da indicação e passa o resultado para a mensagem.
 *
 * Regras:
 * - O primeiro nome é o nome sem os espaços das pontas, até o primeiro espaço.
 * - Um nome ausente ou em branco devolve `null`, e a mensagem usa a variante sem nome.
 */
internal fun firstNameOf(name: String?): String? =
    name?.trim()?.takeIf { it.isNotEmpty() }?.split(WHITESPACE)?.first()

private val WHITESPACE = Regex("\\s+")
