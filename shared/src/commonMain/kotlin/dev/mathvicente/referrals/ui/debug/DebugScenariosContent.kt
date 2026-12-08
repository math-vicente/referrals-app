package dev.mathvicente.referrals.ui.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.ui.components.ReferralsTopBar
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.a11y_debug_scenario
import referrals.shared.generated.resources.debug_scenarios_intro
import referrals.shared.generated.resources.debug_scenarios_title
import referrals.shared.generated.resources.ic_chevron_right

/**
 * A lista de cenários, só no debug (UI-001, Lista de cenários). É a primeira tela do app de debug: dela, o
 * parceiro de teste escolhe em qual cenário abrir a feature.
 * O `DebugApp` chama e passa em [onSelect] a navegação para o cenário tocado.
 *
 * Regras:
 * - Não tem estado: mostra os cenários na ordem da tabela e avisa o toque por [onSelect].
 * - A barra não tem seta, porque a lista é a raiz do debug.
 * - Rola na vertical: com a fonte em 200%, os textos quebram linha e nada é cortado (RF-28).
 */
@Composable
internal fun DebugScenariosContent(onSelect: (DebugScenario) -> Unit, modifier: Modifier = Modifier) {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    Column(modifier = modifier.fillMaxSize().background(colors.background)) {
        ReferralsTopBar(title = stringResource(Res.string.debug_scenarios_title), onBack = null)
        Column(
            verticalArrangement = Arrangement.spacedBy(dimens.space.md),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(dimens.space.lg),
        ) {
            Text(
                text = stringResource(Res.string.debug_scenarios_intro),
                style = ReferralsTheme.type.body,
                color = colors.onSurfaceVariant,
            )
            DebugScenario.entries.forEach { scenario ->
                ScenarioRow(scenario = scenario, onClick = { onSelect(scenario) })
            }
        }
    }
}

/**
 * Uma linha da lista de cenários: o nome e a descrição do [scenario]. O toque chama [onClick].
 *
 * Regras:
 * - Para o leitor de tela, a linha é um só foco, lido como "{nome}. {descrição}", com papel de botão (RF-21, RF-26).
 */
@Composable
private fun ScenarioRow(scenario: DebugScenario, onClick: () -> Unit) {
    val name = stringResource(scenario.label)
    val description = stringResource(scenario.description)
    val sentence = stringResource(Res.string.a11y_debug_scenario, name, description)
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.space.md),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = dimens.size.touchMin)
            .clip(RoundedCornerShape(dimens.radius.card))
            .background(colors.surface)
            .clearAndSetSemantics {
                contentDescription = sentence
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(dimens.space.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.space.xs), modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = ReferralsTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
            )
            Text(text = description, style = ReferralsTheme.type.caption, color = colors.onSurfaceVariant)
        }
        Icon(
            painter = painterResource(Res.drawable.ic_chevron_right),
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(dimens.size.iconSmall),
        )
    }
}
