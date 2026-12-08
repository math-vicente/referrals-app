package dev.mathvicente.referrals.ui.referrals

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.presentation.referrals.DayGroupUi
import dev.mathvicente.referrals.presentation.referrals.ReferralItemUi
import dev.mathvicente.referrals.presentation.referrals.ReferralsUiState
import dev.mathvicente.referrals.presentation.referrals.SummaryUi
import dev.mathvicente.referrals.ui.components.FilterSheetKind
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import kotlinx.datetime.LocalDate

/*
 * Os previews da lista: cada estado desenhado na IDE, sem rodar o app nem um ViewModel.
 *
 * Regras:
 * - Os previews montam o estado à mão (ADR-0002).
 * - Os textos de dinheiro e de data imitam a saída dos formatadores nativos em pt-BR. Aqui não se formata nada.
 */

private val previewLoaded = ReferralsUiState.Content.Loaded(
    summary = SummaryUi(ReferralStatus.VALID, count = 4, totalText = "R$ 3.660,00"),
    groups = listOf(
        DayGroupUi(
            date = LocalDate(2026, 3, 12),
            dateText = "12 de março de 2026",
            isToday = true,
            items = listOf(
                ReferralItemUi("1", "Gabrielle V", "T3 Ton Max", ReferralChannel.REFERRAL_LINK, PaymentMethod.BOLETO, ReferralStatus.VALID, "R$ 310,00"),
                ReferralItemUi("2", "Joca C", "T3 Ton Max", ReferralChannel.READY_DELIVERY, PaymentMethod.CARD, ReferralStatus.PENDING, "R$ 310,00"),
            ),
        ),
        DayGroupUi(
            date = LocalDate(2026, 3, 11),
            dateText = "11 de março de 2026",
            isToday = false,
            items = listOf(
                ReferralItemUi("3", null, null, ReferralChannel.TON_IN_HAND, PaymentMethod.UNKNOWN, ReferralStatus.IN_REVIEW, "R$ 200,00"),
                ReferralItemUi("4", "Maria A", "T2 Ton", ReferralChannel.UNKNOWN, PaymentMethod.CARD, ReferralStatus.UNKNOWN, "R$ 150,00"),
            ),
        ),
    ),
)

@Composable
private fun PreviewContent(state: ReferralsUiState, openSheet: FilterSheetKind? = null) {
    ReferralsTheme {
        ReferralsContent(
            state = state,
            openSheet = openSheet,
            onOpenSheet = {},
            onDismissSheet = {},
            onSelectStatus = {},
            onSelectPeriod = {},
            onClearFilters = {},
            onToggleValues = {},
            onRetry = {},
            onShareLink = {},
            onItemClick = {},
            onBack = null,
        )
    }
}

@Preview
@Composable
private fun LoadingPreview() = PreviewContent(ReferralsUiState(content = ReferralsUiState.Content.Loading))

@Preview
@Composable
private fun ErrorPreview() = PreviewContent(ReferralsUiState(content = ReferralsUiState.Content.Error))

@Preview
@Composable
private fun EmptyPreview() = PreviewContent(ReferralsUiState(content = ReferralsUiState.Content.Empty))

@Preview
@Composable
private fun NoResultsPreview() = PreviewContent(
    ReferralsUiState(
        filters = ReferralFilters(StatusFilter.Only(ReferralStatus.PENDING), PeriodFilter.CURRENT_MONTH),
        isDailyMissionVisible = true,
        content = ReferralsUiState.Content.NoResults,
    ),
)

@Preview
@Composable
private fun LoadedPreview() = PreviewContent(ReferralsUiState(content = previewLoaded))

@Preview
@Composable
private fun LoadedWithMissionAndHiddenValuesPreview() = PreviewContent(
    ReferralsUiState(
        filters = ReferralFilters(StatusFilter.All, PeriodFilter.CURRENT_MONTH),
        areValuesHidden = true,
        isDailyMissionVisible = true,
        content = previewLoaded,
    ),
)

@Preview
@Composable
private fun FiltersSheetPreview() = PreviewContent(ReferralsUiState(content = previewLoaded), FilterSheetKind.ALL)
