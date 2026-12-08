package dev.mathvicente.referrals.ui.referrals

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import dev.mathvicente.referrals.ui.components.StatusTag
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A acessibilidade da lista (REQ-004, UI-001), sobre o [ReferralsContent] sem estado. */
@OptIn(ExperimentalTestApi::class)
class ReferralsAccessibilityTest {

    /**
     * CA-38 (RF-21): o item é um só foco, lido como frase: nome, status, valor, produto, canal e forma de
     * pagamento, com a ação "ver detalhes". O toque abre o detalhe pelo `id`.
     */
    @Test
    fun givenItem_whenScreenReaderFocuses_thenReadsOneSentenceWithDetailsAction() = runComposeUiTest {
        val recorder = setReferralsContent(loadedState())

        val item = onNodeWithContentDescription(ITEM_SENTENCE).assertIsDisplayed()
        assertEquals("ver detalhes", item.fetchSemanticsNode().config[SemanticsActions.OnClick].label)
        onNodeWithText("Gabrielle V").assertDoesNotExist()
        onNodeWithText("Válida").assertDoesNotExist()

        item.performClick()

        assertEquals(listOf("1"), recorder.itemClicks)
    }

    /** Apoio a CA-38 (RF-21, RF-25): sem nome e sem produto, e com os valores ocultos, a frase usa os textos de apoio. */
    @Test
    fun givenHiddenValuesAndMissingNameAndProduct_whenScreenReaderFocuses_thenReadsFallbacks() = runComposeUiTest {
        val item = itemUi(name = null, product = null, paymentMethod = PaymentMethod.CARD, status = ReferralStatus.PENDING)
        setReferralsContent(loadedState(groups = listOf(groupUi(items = listOf(item))), valuesHidden = true))

        onNodeWithContentDescription("Nome não informado, Pendente, valor oculto, Link de indicação, Cartão")
            .assertIsDisplayed()
    }

    /**
     * CA-39 (RF-22): o título da tela e cada cabeçalho de dia são headings. O cabeçalho aparece em caixa alta,
     * mas o leitor de tela lê o texto sem caixa alta.
     */
    @Test
    fun givenTodayAndPastGroups_whenRendered_thenTitleAndDayHeadersAreHeadings() = runComposeUiTest {
        val past = groupUi(
            date = LocalDate(2026, 3, 11),
            dateText = "11 de março de 2026",
            isToday = false,
            items = listOf(itemUi(id = "2", name = "Igor C")),
        )
        setReferralsContent(loadedState(groups = listOf(groupUi(), past)))

        onNode(hasText("Indicações") and isHeading).assertIsDisplayed()
        onNode(hasContentDescription("Hoje, 12 de março de 2026") and isHeading).assertIsDisplayed()
        onNode(hasContentDescription("11 de março de 2026") and isHeading).assertExists()
        onNodeWithText("HOJE, 12 DE MARÇO DE 2026").assertDoesNotExist()
        onNodeWithContentDescription("HOJE", substring = true).assertDoesNotExist()
        onNodeWithText("HOJE, 12 DE MARÇO DE 2026", useUnmergedTree = true).assertIsDisplayed()
    }

    /** CA-40 (RF-25): com os valores ocultos, o resumo é lido com "valor oculto", e a máscara aparece no lugar dos valores. */
    @Test
    fun givenHiddenValues_whenFocusingTotal_thenReadsValorOculto() = runComposeUiTest {
        setReferralsContent(loadedState(valuesHidden = true))

        onNodeWithContentDescription("Indicações válidas, 15. Valor total, valor oculto").assertIsDisplayed()
        onNodeWithContentDescription("R$ 7.070,00", substring = true).assertDoesNotExist()
        onNodeWithContentDescription("R$ 310,00", substring = true).assertDoesNotExist()
        onAllNodesWithText("R$ ••••", useUnmergedTree = true).assertCountEquals(2)
        onNodeWithText("R$ 7.070,00", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("R$ 310,00", useUnmergedTree = true).assertDoesNotExist()
    }

    /** CA-41 (RF-27): para qualquer status, inclusive o desconhecido, a tag mostra o rótulo em texto, além da cor. */
    @Test
    fun givenEachStatus_whenRendered_thenTagShowsLabelText() = runComposeUiTest {
        setContent {
            ReferralsTheme {
                Column { ReferralStatus.entries.forEach { StatusTag(it) } }
            }
        }

        listOf("Válida", "Pendente", "Em análise", "Estornada", "Inválida", "Em atualização").forEach { label ->
            onNodeWithText(label).assertIsDisplayed()
        }
    }

    /**
     * CA-42 (RF-26, RF-28): com a fonte em 200%, o valor total e o valor do item aparecem inteiros, sem corte,
     * o resumo empilha as duas colunas, e os alvos de toque têm pelo menos 48 dp.
     */
    @Test
    fun givenFontScale200_whenRendered_thenAmountsAreWholeAndTargetsAtLeast48dp() = runComposeUiTest {
        setReferralsContent(loadedState(dailyMission = true)) { content ->
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                Box(modifier = Modifier.requiredSize(width = 360.dp, height = 2400.dp)) { content() }
            }
        }

        listOf("R$ 7.070,00", "R$ 310,00").forEach { amount ->
            val node = onNodeWithText(amount, useUnmergedTree = true)
            assertTextIsWhole(node.textLayout(), amount)
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue(bounds.right - bounds.left <= 360.dp, "$amount passou da largura da tela")
        }

        val countLabel = onNodeWithText("Indicações válidas", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val totalLabel = onNodeWithText("Valor total", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(totalLabel.top >= countLabel.bottom, "o resumo deveria empilhar as colunas")

        listOf(
            onNodeWithContentDescription("Período, Todo o período"),
            onNodeWithContentDescription("Status, Todos"),
            onNodeWithContentDescription("Filtros"),
            onNodeWithContentDescription("Ocultar valores"),
            onNodeWithContentDescription(ITEM_SENTENCE),
            onNodeWithText("Compartilhar meu link"),
        ).forEach { target ->
            target.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        }
    }

    /**
     * O texto aparece inteiro: nenhuma linha passa da largura do nó, a altura não cortou nada, não há limite de
     * linhas nem reticências, e a última linha termina no fim do texto. O `hasVisualOverflow` lido pela semântica
     * não serve aqui: num `Text` simples, ele compara a largura máxima do parágrafo com a largura medida do texto.
     */
    private fun assertTextIsWhole(layout: TextLayoutResult, text: String) {
        assertFalse(layout.didOverflowHeight, "$text foi cortado na altura")
        assertFalse(layout.multiParagraph.didExceedMaxLines, "$text passou do limite de linhas")
        for (line in 0 until layout.lineCount) {
            assertFalse(layout.isLineEllipsized(line), "$text tem reticências na linha $line")
            assertTrue(layout.getLineRight(line) <= layout.size.width + 1f, "$text passou da largura na linha $line")
        }
        assertEquals(text.length, layout.getLineEnd(layout.lineCount - 1, visibleEnd = true), "$text não terminou")
    }

    /** Apoio a CA-24 (RF-24): o resumo é uma live region educada, anunciada quando um filtro muda. */
    @Test
    fun givenLoaded_whenRendered_thenSummaryIsPoliteLiveRegion() = runComposeUiTest {
        setReferralsContent(loadedState())

        onNodeWithContentDescription(SUMMARY_SENTENCE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }
}
