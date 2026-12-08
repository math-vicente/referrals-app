package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * O desenho no topo de uma [StateMessage]: um ícone tingido ou uma ilustração com as próprias cores.
 * Os dois são decorativos: o leitor de tela não lê o desenho.
 */
internal sealed interface StateArt {
    data class Icon(val resource: DrawableResource) : StateArt
    data class Illustration(val resource: DrawableResource) : StateArt
}

/** Um botão de uma [StateMessage]: o [label] do botão e a ação [onClick] do toque. */
internal data class StateAction(val label: String, val onClick: () -> Unit)

/**
 * A mensagem centralizada de um estado sem lista, como Erro, Sem indicações, Sem resultado e Não encontrado
 * (UI-001, UI-002).
 * Serve para explicar o estado ao parceiro e oferecer a próxima ação.
 * Passe o desenho em [art], o [title], o [body] opcional, o botão [primary] e o [secondary] opcional.
 *
 * Regras:
 * - A ordem é: o desenho, o título, o texto, o botão principal e o secundário opcional.
 * - O título é heading e live region educada: o leitor anuncia o título sem mover o foco.
 * - Os botões têm pelo menos 48 dp (RF-26).
 */
@Composable
internal fun StateMessage(
    art: StateArt?,
    title: String,
    body: String?,
    primary: StateAction,
    modifier: Modifier = Modifier,
    secondary: StateAction? = null,
) {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.space.md),
        modifier = modifier.fillMaxWidth().padding(dimens.space.xl),
    ) {
        when (art) {
            is StateArt.Icon -> Icon(
                painter = painterResource(art.resource),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(48.dp),
            )
            is StateArt.Illustration -> Image(
                painter = painterResource(art.resource),
                contentDescription = null,
                modifier = Modifier.size(120.dp),
            )
            null -> Unit
        }
        Text(
            text = title,
            style = ReferralsTheme.type.title,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        )
        if (body != null) {
            Text(
                text = body,
                style = ReferralsTheme.type.body,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Button(
            onClick = primary.onClick,
            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent),
            modifier = Modifier.fillMaxWidth().heightIn(min = dimens.size.touchMin),
        ) {
            Text(text = primary.label, style = ReferralsTheme.type.body, textAlign = TextAlign.Center)
        }
        if (secondary != null) {
            OutlinedButton(
                onClick = secondary.onClick,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accent),
                modifier = Modifier.fillMaxWidth().heightIn(min = dimens.size.touchMin),
            ) {
                Text(text = secondary.label, style = ReferralsTheme.type.body, textAlign = TextAlign.Center)
            }
        }
    }
}
