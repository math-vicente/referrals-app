package dev.mathvicente.referrals.presentation.share

/**
 * O primeiro nome da mensagem ao cliente (UI-002): o nome sem os espaços das pontas, até o primeiro espaço.
 * Um nome ausente ou em branco devolve `null`, e a mensagem usa a variante sem nome.
 */
internal fun firstNameOf(name: String?): String? =
    name?.trim()?.takeIf { it.isNotEmpty() }?.split(WHITESPACE)?.first()

private val WHITESPACE = Regex("\\s+")
