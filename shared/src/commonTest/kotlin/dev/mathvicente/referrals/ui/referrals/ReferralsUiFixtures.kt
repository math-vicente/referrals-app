package dev.mathvicente.referrals.ui.referrals

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.text.TextLayoutResult
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.presentation.referrals.DayGroupUi
import dev.mathvicente.referrals.presentation.referrals.ReferralItemUi
import dev.mathvicente.referrals.presentation.referrals.ReferralsUiState
import dev.mathvicente.referrals.presentation.referrals.SummaryUi
import dev.mathvicente.referrals.ui.components.FilterSheetKind
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import kotlinx.datetime.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/*
 * As fixtures dos testes de UI da lista: os estados, os textos esperados, o gravador dos callbacks e os
 * matchers.
 *
 * Regras:
 * - Os estados dos testes de UI são montados à mão, sem ViewModel (ADR-0004).
 * - Os textos de dinheiro e de data imitam a saída dos formatadores nativos em pt-BR: a UI só os mostra.
 */

/**
 * Um item da lista para os testes de UI. Troque só o campo que o teste quer provar.
 * O padrão é a Gabrielle V do layout: Válida, boleto, T3 Ton Max, Link de indicação.
 */
internal fun itemUi(
    id: String = "1",
    name: String? = "Gabrielle V",
    product: String? = "T3 Ton Max",
    channel: ReferralChannel = ReferralChannel.REFERRAL_LINK,
    paymentMethod: PaymentMethod = PaymentMethod.BOLETO,
    status: ReferralStatus = ReferralStatus.VALID,
    amountText: String = "R$ 310,00",
): ReferralItemUi = ReferralItemUi(id, name, product, channel, paymentMethod, status, amountText)

/** Um grupo do dia para os testes de UI. O padrão é hoje, 12/03/2026. */
internal fun groupUi(
    date: LocalDate = LocalDate(2026, 3, 12),
    dateText: String = "12 de março de 2026",
    isToday: Boolean = true,
    items: List<ReferralItemUi> = listOf(itemUi()),
): DayGroupUi = DayGroupUi(date, dateText, isToday, items)

internal val SUMMARY: SummaryUi = SummaryUi(ReferralStatus.VALID, count = 15, totalText = "R$ 7.070,00")

/** O que o leitor de tela lê no resumo padrão (RF-24). */
internal const val SUMMARY_SENTENCE = "Indicações válidas, 15. Valor total, R$ 7.070,00"

/** O que o leitor de tela lê no item padrão (RF-21). */
internal const val ITEM_SENTENCE = "Gabrielle V, Válida, R$ 310,00, T3 Ton Max, Link de indicação, Boleto"

internal fun loadedState(
    groups: List<DayGroupUi> = listOf(groupUi()),
    summary: SummaryUi = SUMMARY,
    filters: ReferralFilters = ReferralFilters.Default,
    valuesHidden: Boolean = false,
    dailyMission: Boolean = false,
): ReferralsUiState = ReferralsUiState(
    filters = filters,
    areValuesHidden = valuesHidden,
    isDailyMissionVisible = dailyMission,
    content = ReferralsUiState.Content.Loaded(summary, groups),
)

internal fun noResultsState(
    status: StatusFilter = StatusFilter.All,
    period: PeriodFilter = PeriodFilter.CURRENT_MONTH,
    dailyMission: Boolean = false,
): ReferralsUiState = ReferralsUiState(
    filters = ReferralFilters(status, period),
    isDailyMissionVisible = dailyMission,
    content = ReferralsUiState.Content.NoResults,
)

internal fun stateOf(content: ReferralsUiState.Content): ReferralsUiState = ReferralsUiState(content = content)

/** Guarda cada chamada do [ReferralsContent], no lugar das funções do ViewModel. O teste confere os contadores e as listas. */
internal class ReferralsCallbacksRecorder {
    var retries = 0
    var clears = 0
    var toggles = 0
    var dismissals = 0
    val statuses = mutableListOf<StatusFilter>()
    val periods = mutableListOf<PeriodFilter>()
    val shares = mutableListOf<SharePlacement>()
    val itemClicks = mutableListOf<String>()
    val openedSheets = mutableListOf<FilterSheetKind>()
}

/**
 * Mostra o [ReferralsContent] com o [state] observável, dentro do tema, e devolve o gravador dos callbacks.
 * Mude o [state] para trocar de estado sem recompor do zero. [openSheet] abre uma folha de filtro.
 * [wrapper] envolve a tela (fonte, largura).
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setReferralsContent(
    state: MutableState<ReferralsUiState>,
    openSheet: FilterSheetKind? = null,
    recorder: ReferralsCallbacksRecorder = ReferralsCallbacksRecorder(),
    wrapper: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
): ReferralsCallbacksRecorder {
    setContent {
        wrapper {
            ReferralsTheme {
                ReferralsContent(
                    state = state.value,
                    openSheet = openSheet,
                    onOpenSheet = { recorder.openedSheets += it },
                    onDismissSheet = { recorder.dismissals++ },
                    onSelectStatus = { recorder.statuses += it },
                    onSelectPeriod = { recorder.periods += it },
                    onClearFilters = { recorder.clears++ },
                    onToggleValues = { recorder.toggles++ },
                    onRetry = { recorder.retries++ },
                    onShareLink = { recorder.shares += it },
                    onItemClick = { recorder.itemClicks += it },
                    onBack = null,
                )
            }
        }
    }
    return recorder
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setReferralsContent(
    state: ReferralsUiState,
    openSheet: FilterSheetKind? = null,
    recorder: ReferralsCallbacksRecorder = ReferralsCallbacksRecorder(),
    wrapper: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
): ReferralsCallbacksRecorder = setReferralsContent(mutableStateOf(state), openSheet, recorder, wrapper)

/** Acha um nó com o papel de heading (RF-22). */
internal val isHeading: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)

/** Acha a opção de uma folha: um nó selecionável (RF-07, RF-08). */
internal val isOption: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)

/** O resultado do layout do texto deste nó. Passe-o ao [assertTextIsWhole] para conferir se ele foi cortado (CA-42). */
internal fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
    val results = mutableListOf<TextLayoutResult>()
    val action = checkNotNull(fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action)
    action(results)
    return results.single()
}

/**
 * Confere que o [text] aparece inteiro no [layout], que vem de [textLayout]. Os testes de fonte grande usam
 * esta função (CA-42).
 *
 * Regras:
 * - Nenhuma linha passa da largura do nó.
 * - A altura não cortou nada.
 * - Não há limite de linhas nem reticências.
 * - A última linha termina no fim do texto.
 * - O `hasVisualOverflow` lido pela semântica não serve aqui: num `Text` simples, ele compara a largura máxima
 *   do parágrafo com a largura medida do texto.
 */
internal fun assertTextIsWhole(layout: TextLayoutResult, text: String) {
    assertFalse(layout.didOverflowHeight, "$text foi cortado na altura")
    assertFalse(layout.multiParagraph.didExceedMaxLines, "$text passou do limite de linhas")
    for (line in 0 until layout.lineCount) {
        assertFalse(layout.isLineEllipsized(line), "$text tem reticências na linha $line")
        assertTrue(layout.getLineRight(line) <= layout.size.width + 1f, "$text passou da largura na linha $line")
    }
    assertEquals(text.length, layout.getLineEnd(layout.lineCount - 1, visibleEnd = true), "$text não terminou")
}
