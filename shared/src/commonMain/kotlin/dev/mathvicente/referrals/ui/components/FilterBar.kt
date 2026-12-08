package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.a11y_filters
import referrals.shared.generated.resources.a11y_filters_active
import referrals.shared.generated.resources.a11y_hide_values
import referrals.shared.generated.resources.a11y_period_chip
import referrals.shared.generated.resources.a11y_show_values
import referrals.shared.generated.resources.a11y_status_chip
import referrals.shared.generated.resources.ic_calendar
import referrals.shared.generated.resources.ic_chevron_down
import referrals.shared.generated.resources.ic_eye
import referrals.shared.generated.resources.ic_eye_off
import referrals.shared.generated.resources.ic_filter
import referrals.shared.generated.resources.status_chip_default

/**
 * A barra de filtros, fixa abaixo da barra do topo (RF-10, RF-11, RF-23): o chip de período, o chip de status,
 * o funil e o olho (Ocultar valores).
 * Serve para o parceiro ver e trocar os filtros, e para mostrar ou ocultar os valores.
 * O `ReferralsContent` passa os [filters] e o [valuesHidden] do estado. Cada toque chama um callback: os chips
 * e o funil abrem a folha de filtro, e o olho troca os valores.
 *
 * Regras:
 * - O chip de período mostra sempre o período; o de status mostra "Status" em Todos ou o status filtrado.
 *   O chip fora do padrão tem destaque.
 * - O funil mostra um ponto quando algum filtro está ativo (RN-08).
 * - Com [enabled] falso (Carregando), todos os controles ficam desabilitados (RF-14).
 * - Cada controle lê a sua seleção e tem alvo de 48 dp (RF-26).
 */
@Composable
internal fun FilterBar(
    filters: ReferralFilters,
    valuesHidden: Boolean,
    enabled: Boolean,
    onPeriodClick: () -> Unit,
    onStatusClick: () -> Unit,
    onFiltersClick: () -> Unit,
    onToggleValues: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    val periodLabel = stringResource(filters.period.label)
    val statusSelection = stringResource(filters.status.label)
    val statusChipLabel = when (filters.status) {
        StatusFilter.All -> stringResource(Res.string.status_chip_default)
        is StatusFilter.Only -> statusSelection
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(horizontal = dimens.space.sm),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.space.sm),
            modifier = Modifier.weight(1f).padding(start = dimens.space.sm),
        ) {
            FilterChipButton(
                label = periodLabel,
                description = stringResource(Res.string.a11y_period_chip, periodLabel),
                highlighted = filters.period != ReferralFilters.Default.period,
                enabled = enabled,
                leadingIcon = Res.drawable.ic_calendar,
                onClick = onPeriodClick,
            )
            FilterChipButton(
                label = statusChipLabel,
                description = stringResource(Res.string.a11y_status_chip, statusSelection),
                highlighted = filters.status != ReferralFilters.Default.status,
                enabled = enabled,
                leadingIcon = null,
                onClick = onStatusClick,
            )
        }
        TouchIconButton(
            description = stringResource(if (filters.isActive) Res.string.a11y_filters_active else Res.string.a11y_filters),
            onClick = onFiltersClick,
            enabled = enabled,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_filter),
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(dimens.size.icon).alpha(if (enabled) 1f else DISABLED_ALPHA),
            )
            if (filters.isActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 9.dp, y = (-9).dp)
                        .size(8.dp)
                        .background(colors.accent, CircleShape),
                )
            }
        }
        TouchIconButton(
            description = stringResource(if (valuesHidden) Res.string.a11y_show_values else Res.string.a11y_hide_values),
            onClick = onToggleValues,
            enabled = enabled,
        ) {
            Icon(
                painter = painterResource(if (valuesHidden) Res.drawable.ic_eye_off else Res.drawable.ic_eye),
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(dimens.size.icon).alpha(if (enabled) 1f else DISABLED_ALPHA),
            )
        }
    }
}

/**
 * Um chip da barra de filtros: mostra a seleção atual e, no toque, chama [onClick] para abrir a folha.
 * A [FilterBar] cria um chip para o período e outro para o status.
 *
 * Regras:
 * - É um só nó para o leitor de tela (um só foco), lido como "{filtro}, {seleção}" (RF-23).
 * - O alvo de toque é de 48 dp.
 * - Com [highlighted], o chip tem o destaque de filtro fora do padrão.
 */
@Composable
private fun FilterChipButton(
    label: String,
    description: String,
    highlighted: Boolean,
    enabled: Boolean,
    leadingIcon: DrawableResource?,
    onClick: () -> Unit,
) {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    val shape = RoundedCornerShape(dimens.radius.chip)
    val content = if (highlighted) colors.onAccentContainer else colors.onSurface
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .heightIn(min = dimens.size.touchMin)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                if (enabled) {
                    onClick {
                        onClick()
                        true
                    }
                } else {
                    disabled()
                }
            }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.space.xs),
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .clip(shape)
                .background(if (highlighted) colors.accentContainer else colors.surface)
                .border(1.dp, if (highlighted) colors.accent else colors.outline, shape)
                .padding(horizontal = dimens.space.md, vertical = dimens.space.sm),
        ) {
            if (leadingIcon != null) {
                Icon(painterResource(leadingIcon), contentDescription = null, tint = content, modifier = Modifier.size(dimens.size.iconSmall))
            }
            Text(text = label, style = ReferralsTheme.type.caption, color = content)
            Icon(
                painterResource(Res.drawable.ic_chevron_down),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(dimens.size.iconSmall),
            )
        }
    }
}

private const val DISABLED_ALPHA = 0.38f
