package dev.mathvicente.referrals.data

private val JSON_NUMBER = Regex("""(-?)(0|[1-9][0-9]*)(?:\.([0-9]+))?(?:[eE]([+-]?[0-9]+))?""")

/**
 * O limite de dígitos do expoente de um número JSON, como o `7` de `1.0E7`. Serve para não fazer uma conta que
 * estoura a escala. O `parseExponent` compara o expoente lido com este limite antes de calcular.
 *
 * Regras:
 * - Um expoente com mais dígitos que isto já leva a overflow ou a zero. O limite evita estourar a escala.
 * - Positivo: o valor não cabe em [Long], e o resultado é `null`.
 * - Negativo: o valor arredonda para zero, e o expoente vira `-EXPONENT_LIMIT`.
 */
private const val MAX_EXPONENT_DIGITS = 12
/**
 * O expoente que o `parseExponent` devolve, negativo, no lugar de um expoente gigante. Serve para que todo
 * valor arredonde para zero sem estourar a conta: nenhum texto tem tantos dígitos.
 */
private const val EXPONENT_LIMIT = 1_000_000_000_000L

/**
 * Converte o texto de um número JSON em reais para centavos, por conversão decimal exata (RN-14).
 * Serve para que nenhum valor passe por ponto flutuante. O `ReferralMapper` chama com o texto original do
 * `amount`, como `"1234.5"`. Um `null` na volta faz o mapper descartar o item.
 *
 * Regras:
 * - Com mais de 2 casas, arredonda HALF_UP pelo primeiro dígito descartado.
 * - Aceita expoente (`1.0E7`), que é número JSON válido.
 * - `-0` é zero e é aceito; qualquer outro negativo, mesmo que arredonde para 0, devolve `null`.
 * - Texto fora da gramática de número JSON, ou valor que não cabe em [Long], devolve `null`.
 */
internal fun parseCents(text: String): Long? {
    val match = JSON_NUMBER.matchEntire(text) ?: return null
    val (sign, integerPart, fractionPart, exponentPart) = match.destructured

    val digits = (integerPart + fractionPart).trimStart('0')
    if (digits.isEmpty()) return 0L
    if (sign == "-") return null

    val exponent = parseExponent(exponentPart) ?: return null
    // O valor é digits × 10^(exponent − casas). Em centavos, a escala ganha mais 2, porque 1 real = 100 centavos.
    val shift = exponent - fractionPart.length + 2

    return if (shift >= 0) {
        if (digits.length + shift > Long.MAX_VALUE.toString().length) return null
        parseDigits(digits + "0".repeat(shift.toInt()))
    } else {
        // Todos os dígitos caem abaixo de meio centavo, então o valor arredonda para 0.
        if (-shift > digits.length) return 0L
        val dropped = (-shift).toInt()
        val truncated = parseDigits(digits.dropLast(dropped)) ?: return null
        val firstDropped = digits[digits.length - dropped]
        if (firstDropped >= '5') truncated.plusExact(1) else truncated
    }
}

private fun parseExponent(text: String): Long? {
    if (text.isEmpty()) return 0L
    val negative = text.startsWith('-')
    val magnitude = text.trimStart('+', '-').trimStart('0')
    if (magnitude.length > MAX_EXPONENT_DIGITS) return if (negative) -EXPONENT_LIMIT else null
    val value = if (magnitude.isEmpty()) 0L else magnitude.toLong()
    return if (negative) -value else value
}

private fun parseDigits(digits: String): Long? {
    var result = 0L
    for (char in digits) {
        val digit = char - '0'
        if (result > (Long.MAX_VALUE - digit) / 10) return null
        result = result * 10 + digit
    }
    return result
}

private fun Long.plusExact(other: Long): Long? = if (this > Long.MAX_VALUE - other) null else this + other
