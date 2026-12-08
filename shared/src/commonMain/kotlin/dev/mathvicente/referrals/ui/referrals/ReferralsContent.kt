package dev.mathvicente.referrals.ui.referrals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.presentation.referrals.DayGroupUi
import dev.mathvicente.referrals.presentation.referrals.ReferralsUiState
import dev.mathvicente.referrals.presentation.referrals.SummaryUi
import dev.mathvicente.referrals.ui.components.DailyMissionCard
import dev.mathvicente.referrals.ui.components.DayHeader
import dev.mathvicente.referrals.ui.components.FilterBar
import dev.mathvicente.referrals.ui.components.FilterSheet
import dev.mathvicente.referrals.ui.components.FilterSheetKind
import dev.mathvicente.referrals.ui.components.LoadingSkeleton
import dev.mathvicente.referrals.ui.components.ReferralItem
import dev.mathvicente.referrals.ui.components.ReferralsTopBar
import dev.mathvicente.referrals.ui.components.StateAction
import dev.mathvicente.referrals.ui.components.StateArt
import dev.mathvicente.referrals.ui.components.StateMessage
import dev.mathvicente.referrals.ui.components.SummaryCard
import dev.mathvicente.referrals.ui.components.label
import dev.mathvicente.referrals.ui.components.phrase
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.clear_filters
import referrals.shared.generated.resources.empty_body
import referrals.shared.generated.resources.empty_title
import referrals.shared.generated.resources.error_body
import referrals.shared.generated.resources.error_title
import referrals.shared.generated.resources.ic_error
import referrals.shared.generated.resources.illustration_empty
import referrals.shared.generated.resources.no_results_body_period
import referrals.shared.generated.resources.no_results_body_status_period
import referrals.shared.generated.resources.no_results_title
import referrals.shared.generated.resources.referrals_title
import referrals.shared.generated.resources.retry
import referrals.shared.generated.resources.share_my_link

/**
 * A Tela de Indicações dos Parceiros, sem estado próprio (ADR-0002). Desenha a tela a partir de um
 * [ReferralsUiState] pronto.
 * Serve de alvo para os previews e os testes de UI, que montam o [state] à mão. No app, a [ReferralsScreen]
 * chama com o estado do ViewModel e liga cada callback a uma função dele.
 *
 * Regras:
 * - Lê o [state] e chama os callbacks. Não filtra, não agrupa, não soma e não formata (AGENTS.md, Arquitetura).
 * - A barra e os filtros ficam fixos no topo. O resumo, a missão e os grupos do dia rolam juntos.
 * - [openSheet] é a folha aberta, guardada pela [ReferralsScreen]. O toque numa opção chama o filtro e depois
 *   [onDismissSheet], que fecha a folha (RF-09).
 * - [listState] é a rolagem da lista, guardada pela [ReferralsScreen] (RF-35).
 */
@Composable
internal fun ReferralsContent(
    state: ReferralsUiState,
    openSheet: FilterSheetKind?,
    onOpenSheet: (FilterSheetKind) -> Unit,
    onDismissSheet: () -> Unit,
    onSelectStatus: (StatusFilter) -> Unit,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onClearFilters: () -> Unit,
    onToggleValues: () -> Unit,
    onRetry: () -> Unit,
    onShareLink: (SharePlacement) -> Unit,
    onItemClick: (id: String) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val colors = ReferralsTheme.colors
    val filterBar: @Composable (enabled: Boolean) -> Unit = { enabled ->
        FilterBar(
            filters = state.filters,
            valuesHidden = state.areValuesHidden,
            enabled = enabled,
            onPeriodClick = { onOpenSheet(FilterSheetKind.PERIOD) },
            onStatusClick = { onOpenSheet(FilterSheetKind.STATUS) },
            onFiltersClick = { onOpenSheet(FilterSheetKind.ALL) },
            onToggleValues = onToggleValues,
        )
    }

    Column(modifier = modifier.fillMaxSize().background(colors.background)) {
        ReferralsTopBar(title = stringResource(Res.string.referrals_title), onBack = onBack)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val content = state.content) {
                ReferralsUiState.Content.Loading -> Column(modifier = Modifier.fillMaxSize()) {
                    filterBar(false)
                    LoadingSkeleton()
                }
                ReferralsUiState.Content.Error -> CenteredMessage {
                    StateMessage(
                        art = StateArt.Icon(Res.drawable.ic_error),
                        title = stringResource(Res.string.error_title),
                        body = stringResource(Res.string.error_body),
                        primary = StateAction(stringResource(Res.string.retry), onRetry),
                        secondary = StateAction(stringResource(Res.string.share_my_link)) {
                            onShareLink(SharePlacement.ERROR_STATE)
                        },
                    )
                }
                ReferralsUiState.Content.Empty -> CenteredMessage {
                    StateMessage(
                        art = StateArt.Illustration(Res.drawable.illustration_empty),
                        title = stringResource(Res.string.empty_title),
                        body = stringResource(Res.string.empty_body),
                        primary = StateAction(stringResource(Res.string.share_my_link)) {
                            onShareLink(SharePlacement.EMPTY_STATE)
                        },
                    )
                }
                ReferralsUiState.Content.NoResults -> Column(modifier = Modifier.fillMaxSize()) {
                    filterBar(true)
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        if (state.isDailyMissionVisible) {
                            WhiteArea {
                                DailyMissionCard(onShare = { onShareLink(SharePlacement.DAILY_MISSION) })
                            }
                        }
                        StateMessage(
                            art = null,
                            title = stringResource(Res.string.no_results_title),
                            body = noResultsMessage(state.filters),
                            primary = StateAction(stringResource(Res.string.clear_filters), onClearFilters),
                        )
                    }
                }
                is ReferralsUiState.Content.Loaded -> Column(modifier = Modifier.fillMaxSize()) {
                    filterBar(true)
                    LoadedList(
                        summary = content.summary,
                        groups = content.groups,
                        valuesHidden = state.areValuesHidden,
                        isDailyMissionVisible = state.isDailyMissionVisible,
                        onShareFromMission = { onShareLink(SharePlacement.DAILY_MISSION) },
                        onItemClick = onItemClick,
                        listState = listState,
                    )
                }
            }
        }
    }

    val filtersAvailable = state.content is ReferralsUiState.Content.Loaded || state.content == ReferralsUiState.Content.NoResults
    if (openSheet != null && filtersAvailable) {
        FilterSheet(
            kind = openSheet,
            filters = state.filters,
            onSelectPeriod = {
                onSelectPeriod(it)
                onDismissSheet()
            },
            onSelectStatus = {
                onSelectStatus(it)
                onDismissSheet()
            },
            onClearFilters = {
                onClearFilters()
                onDismissSheet()
            },
            onDismiss = onDismissSheet,
        )
    }
}

@Composable
private fun LoadedList(
    summary: SummaryUi,
    groups: List<DayGroupUi>,
    valuesHidden: Boolean,
    isDailyMissionVisible: Boolean,
    onShareFromMission: () -> Unit,
    onItemClick: (String) -> Unit,
    listState: LazyListState,
) {
    val dimens = ReferralsTheme.dimens
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        item(key = "summary") {
            WhiteArea {
                SummaryCard(summary = summary, hidden = valuesHidden)
                if (isDailyMissionVisible) DailyMissionCard(onShare = onShareFromMission)
            }
        }
        groups.forEach { group ->
            item(key = "day-${group.date}") {
                DayHeader(dateText = group.dateText, isToday = group.isToday)
            }
            items(group.items, key = { it.id }) { item ->
                ReferralItem(
                    item = item,
                    hidden = valuesHidden,
                    onClick = { onItemClick(item.id) },
                    modifier = Modifier.padding(horizontal = dimens.space.lg, vertical = dimens.space.xs),
                )
            }
        }
        item(key = "bottom") {
            Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = dimens.space.lg))
        }
    }
}

/** A área branca do topo, que envolve o resumo e a missão com o fundo e os paddings da UI-001 (UI-001, Anatomia). */
@Composable
private fun WhiteArea(content: @Composable () -> Unit) {
    val dimens = ReferralsTheme.dimens
    Column(
        verticalArrangement = Arrangement.spacedBy(dimens.space.md),
        modifier = Modifier
            .fillMaxWidth()
            .background(ReferralsTheme.colors.surface)
            .padding(start = dimens.space.lg, end = dimens.space.lg, top = dimens.space.sm, bottom = dimens.space.lg),
    ) {
        content()
    }
}

@Composable
private fun CenteredMessage(content: @Composable () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ReferralsTheme.colors.surface)
            .verticalScroll(rememberScrollState()),
    ) {
        content()
    }
}

/**
 * A frase do Sem resultado, que diz ao parceiro quais filtros deixaram o recorte vazio (RF-17, UI-001).
 * Com status Todos, cita só o período. Com um status filtrado, cita o status e o período.
 */
@Composable
private fun noResultsMessage(filters: ReferralFilters): String {
    val period = stringResource(filters.period.phrase)
    return when (val status = filters.status) {
        StatusFilter.All -> stringResource(Res.string.no_results_body_period, period)
        is StatusFilter.Only -> stringResource(Res.string.no_results_body_status_period, stringResource(status.status.label), period)
    }
}
