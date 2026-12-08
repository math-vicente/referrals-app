package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.a11y_money_hidden
import referrals.shared.generated.resources.money_hidden

/**
 * Um valor em dinheiro, comum às duas telas (UI-001). [text] chega já formatado pelo formatador nativo.
 * Com [hidden], mostra a máscara "R$ ••••", e o leitor de tela lê só "valor oculto" (RN-16, RF-25).
 * Nunca usa `maxLines`: com fonte grande, o valor quebra linha e nunca é cortado (RF-28).
 */
@Composable
internal fun MoneyText(
    text: String,
    hidden: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    if (hidden) {
        val description = stringResource(Res.string.a11y_money_hidden)
        // A Box troca a leitura; o Text da máscara continua na árvore sem merge, para os testes.
        Box(modifier = modifier.clearAndSetSemantics { contentDescription = description }) {
            Text(text = stringResource(Res.string.money_hidden), style = style, color = color)
        }
    } else {
        Text(text = text, style = style, color = color, modifier = modifier)
    }
}

/** O texto que o leitor de tela lê para um valor: o valor formatado, ou "valor oculto" (RF-25). */
@Composable
internal fun moneySpokenText(text: String, hidden: Boolean): String =
    if (hidden) stringResource(Res.string.a11y_money_hidden) else text
