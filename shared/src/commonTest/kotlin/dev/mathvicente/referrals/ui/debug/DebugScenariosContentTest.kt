package dev.mathvicente.referrals.ui.debug

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.ui.referrals.assertTextIsWhole
import dev.mathvicente.referrals.ui.referrals.isHeading
import dev.mathvicente.referrals.ui.referrals.textLayout
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A lista de cenários do debug (UI-001, Lista de cenários), sobre o [DebugScenariosContent] sem estado. */
@OptIn(ExperimentalTestApi::class)
class DebugScenariosContentTest {

    private val names = listOf("Padrão", "Sem indicação hoje", "Primeira vez", "Erro e depois sucesso", "Carregamento lento")

    /**
     * RF-20 e RF-22 (UI-001, Lista de cenários): o título "Cenários de debug" é heading, e os 5 cenários aparecem na
     * ordem da tabela do system-design, com os textos em pt-BR e sem caixa alta.
     */
    @Test
    fun givenScenarioList_whenShown_thenTitleIsHeadingAndFiveScenariosInTableOrder() = runComposeUiTest {
        setScenarios()

        onNode(hasText(SCENARIOS_TITLE) and isHeading).assertIsDisplayed()
        assertEquals(DebugScenario.entries.toList(), SCENARIO_SENTENCES.keys.toList())
        val tops = SCENARIO_SENTENCES.values.map { sentence ->
            onNodeWithContentDescription(sentence).getUnclippedBoundsInRoot().top
        }
        assertEquals(tops.sorted(), tops, "os cenários não estão na ordem da tabela")
        names.forEach { name ->
            onNodeWithText(name, useUnmergedTree = true).assertExists()
            assertTrue(name != name.uppercase(), "$name está em caixa alta")
        }
    }

    /** UI-001, Lista de cenários: o toque num cenário avisa qual foi escolhido. */
    @Test
    fun givenScenarioList_whenTappingScenario_thenSelectsIt() = runComposeUiTest {
        val selected = setScenarios()

        onNodeWithContentDescription(SCENARIO_SENTENCES.getValue(DebugScenario.ERROR_THEN_SUCCESS)).performClick()

        assertEquals(listOf(DebugScenario.ERROR_THEN_SUCCESS), selected)
    }

    /**
     * RF-21 e RF-26 (UI-001, Lista de cenários): cada linha é um só foco, lido como "{nome}. {descrição}", com papel
     * de botão, ação de toque e pelo menos 48 dp de altura.
     */
    @Test
    fun givenScenarioList_whenReading_thenEachRowIsOneFocusedButtonOf48dp() = runComposeUiTest {
        setScenarios()

        SCENARIO_SENTENCES.values.forEach { sentence ->
            val row = onNodeWithContentDescription(sentence)
            row.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
            row.onChildren().assertCountEquals(0)
        }
    }

    /** RF-28 (apoia CA-42): com a fonte em 200%, o título, a abertura, os nomes e as descrições aparecem inteiros. */
    @Test
    fun givenFontScale200_whenShowingScenarioList_thenNoTextIsCut() = runComposeUiTest {
        setScenarios { content ->
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                Box(modifier = Modifier.requiredSize(width = 360.dp, height = 2400.dp)) { content() }
            }
        }

        val texts = listOf(
            SCENARIOS_TITLE,
            "Escolha um cenário para abrir a Tela de Indicações dos Parceiros. O fuso é o de São Paulo.",
        ) + SCENARIO_SENTENCES.values.flatMap { sentence -> sentence.split(". ", limit = 2).let { listOf(it[0], it[1]) } }
        texts.forEach { text ->
            val node = onNodeWithText(text, useUnmergedTree = true)
            assertTextIsWhole(node.textLayout(), text)
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue(bounds.right - bounds.left <= 360.dp, "$text passou da largura da tela")
        }
        SCENARIO_SENTENCES.values.forEach { sentence ->
            onNodeWithContentDescription(sentence).assertHeightIsAtLeast(48.dp)
        }
    }

    /** Mostra a lista e devolve os cenários escolhidos. [wrapper] envolve a tela (fonte, largura). */
    private fun ComposeUiTest.setScenarios(
        wrapper: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
    ): List<DebugScenario> {
        val selected = mutableListOf<DebugScenario>()
        setContent {
            wrapper {
                ReferralsTheme {
                    DebugScenariosContent(onSelect = { selected += it })
                }
            }
        }
        return selected
    }
}
