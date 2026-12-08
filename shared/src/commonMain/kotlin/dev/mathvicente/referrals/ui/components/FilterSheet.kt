package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.clear_filters
import referrals.shared.generated.resources.sheet_filters
import referrals.shared.generated.resources.sheet_period
import referrals.shared.generated.resources.sheet_status

/**
 * Qual folha de filtro está aberta (UI-001): a do chip de período, a do chip de status ou a do funil.
 * A `ReferralsScreen` guarda o valor da folha aberta, e a [FilterSheet] usa o valor para escolher o conteúdo.
 */
internal enum class FilterSheetKind { PERIOD, STATUS, ALL }

/**
 * A folha inferior de filtros, que sobe da base da tela (RF-07, RF-08, RF-11).
 * Serve para o parceiro escolher o período, o status ou os dois.
 * O `ReferralsContent` abre a folha com o [kind] e os [filters] atuais, e passa um callback por ação.
 *
 * Regras:
 * - A folha não decide nada: o toque numa opção chama o callback, e quem chamou aplica o filtro e fecha a
 *   folha (RF-09).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterSheet(
    kind: FilterSheetKind,
    filters: ReferralFilters,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onSelectStatus: (StatusFilter) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Sem meio-termo: a folha abre inteira, para todas as opções caberem com fonte grande. Só os estados
        // Hidden e Expanded são permitidos.
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = ReferralsTheme.colors.surface,
    ) {
        FilterSheetContent(kind, filters, onSelectPeriod, onSelectStatus, onClearFilters)
    }
}

/**
 * O conteúdo de dentro da folha de filtros: o título, os grupos de opções e, na folha Filtros, o botão.
 * Fica separado da [FilterSheet] para que o conteúdo possa ser desenhado sem a folha modal.
 * A [FilterSheet] chama esta função com os mesmos parâmetros que recebeu.
 *
 * Regras:
 * - O período mostra as 6 opções da RN-05.
 * - O status mostra Todos e os 5 status da RN-04, sem "Em atualização" (RN-02).
 * - A opção atual aparece selecionada.
 * - A folha Filtros tem os dois grupos e o botão "Limpar filtros" (RF-11).
 * - Não há quantidade ao lado das opções (REQ-002, Fora de escopo).
 */
@Composable
internal fun FilterSheetContent(
    kind: FilterSheetKind,
    filters: ReferralFilters,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onSelectStatus: (StatusFilter) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = ReferralsTheme.dimens
    val title = when (kind) {
        FilterSheetKind.PERIOD -> Res.string.sheet_period
        FilterSheetKind.STATUS -> Res.string.sheet_status
        FilterSheetKind.ALL -> Res.string.sheet_filters
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(dimens.space.sm),
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = dimens.space.lg, end = dimens.space.lg, bottom = dimens.space.xl),
    ) {
        SheetHeading(title, isGroup = false)
        if (kind == FilterSheetKind.PERIOD || kind == FilterSheetKind.ALL) {
            if (kind == FilterSheetKind.ALL) SheetHeading(Res.string.sheet_period, isGroup = true)
            OptionGroup(
                options = PeriodFilter.entries,
                selected = filters.period,
                label = { it.label },
                onSelect = onSelectPeriod,
            )
        }
        if (kind == FilterSheetKind.STATUS || kind == FilterSheetKind.ALL) {
            if (kind == FilterSheetKind.ALL) SheetHeading(Res.string.sheet_status, isGroup = true)
            OptionGroup(
                options = StatusFilter.Options,
                selected = filters.status,
                label = { it.label },
                onSelect = onSelectStatus,
            )
        }
        if (kind == FilterSheetKind.ALL) {
            OutlinedButton(
                onClick = onClearFilters,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ReferralsTheme.colors.accent),
                modifier = Modifier.fillMaxWidth().heightIn(min = dimens.size.touchMin),
            ) {
                Text(text = stringResource(Res.string.clear_filters), style = ReferralsTheme.type.body)
            }
        }
    }
}

@Composable
private fun SheetHeading(text: StringResource, isGroup: Boolean) {
    val style = if (isGroup) {
        ReferralsTheme.type.caption.copy(fontWeight = FontWeight.SemiBold)
    } else {
        ReferralsTheme.type.title
    }
    Text(
        text = stringResource(text),
        style = style,
        color = if (isGroup) ReferralsTheme.colors.onSurfaceVariant else ReferralsTheme.colors.onSurface,
        modifier = Modifier
            .padding(top = ReferralsTheme.dimens.space.sm)
            .semantics { heading() },
    )
}

/**
 * Um grupo de opções de seleção única, como as opções de período ou de status.
 * Passe as [options], a opção [selected], o rótulo de cada uma em [label] e o [onSelect] do toque.
 *
 * Regras:
 * - Cada linha é um rádio, com o estado selecionado, e o leitor de tela lê esse estado.
 * - Cada linha tem alvo de 48 dp.
 */
@Composable
private fun <T> OptionGroup(
    options: List<T>,
    selected: T,
    label: (T) -> StringResource,
    onSelect: (T) -> Unit,
) {
    val colors = ReferralsTheme.colors
    Column(modifier = Modifier.selectableGroup()) {
        options.forEach { option ->
            val isSelected = option == selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ReferralsTheme.dimens.size.touchMin)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(option) }),
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(selectedColor = colors.accent, unselectedColor = colors.outline),
                )
                Text(
                    text = stringResource(label(option)),
                    style = ReferralsTheme.type.body,
                    color = colors.onSurface,
                    modifier = Modifier.padding(start = ReferralsTheme.dimens.space.sm),
                )
            }
        }
    }
}
