package dev.mathvicente.referrals.ui.debug

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.mathvicente.referrals.data.FakeReferralsDataSource
import dev.mathvicente.referrals.data.itemJson
import dev.mathvicente.referrals.data.listJson
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.di.scenarioTestContainer
import dev.mathvicente.referrals.ui.referrals.isHeading
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Prova a raiz do debug (system-design, Cenários de debug), sobre o [DebugApp] real.
 *
 * É um teste de integração (ADR-0004, system-design, Testes):
 * - Cada entrada pede um `AppContainer` real à fábrica, com a fonte do cenário sobre uma fonte falsa, os
 *   formatadores falsos e o relógio do cenário.
 * - O que se prova: a seta da lista volta aos cenários, e cada entrada tem o seu container.
 *   Um estado montado à mão não provaria isso.
 */
@OptIn(ExperimentalTestApi::class)
class DebugNavigationTest {

    /** verification, Preparação 3: o debug abre na lista de cenários, que é a raiz e não tem seta voltar. */
    @Test
    fun givenDebugApp_whenOpening_thenShowsScenarioListWithoutBackArrow() = runComposeUiTest {
        val creations = setDebugApp()

        awaitNode(hasText(SCENARIOS_TITLE) and isHeading).assertIsDisplayed()
        onAllNodesWithContentDescription("Voltar").assertCountEquals(0)
        assertEquals(emptyList(), creations)
    }

    /** UI-001, Anatomia (seta voltar): no debug, a lista tem a seta, e ela volta à lista de cenários. */
    @Test
    fun givenScenarioOpened_whenTappingBackArrow_thenReturnsToScenarioList() = runComposeUiTest {
        setDebugApp()

        openScenario(DebugScenario.DEFAULT)
        awaitNode(hasText("Indicações") and isHeading)
        item().assertIsDisplayed()
        onNodeWithContentDescription("Voltar").performClick()

        awaitNode(hasText(SCENARIOS_TITLE) and isHeading).assertIsDisplayed()
        onAllNodesWithContentDescription("Voltar").assertCountEquals(0)
    }

    /**
     * CA-10 (RN-16): com os valores ocultos, sair da Tela de Indicações dos Parceiros e voltar abre com os valores
     * visíveis. Cada entrada pediu um container novo à fábrica, e com ele um ViewModel novo.
     */
    @Test
    fun givenHiddenValuesInScenario_whenLeavingAndReentering_thenValuesAreVisible() = runComposeUiTest {
        val creations = setDebugApp()

        openScenario(DebugScenario.DEFAULT)
        item()
        onNodeWithContentDescription("Ocultar valores").performClick()
        awaitNode(hasContentDescription("Mostrar valores")).assertIsDisplayed()
        onNodeWithContentDescription("Voltar").performClick()
        openScenario(DebugScenario.DEFAULT)
        item()

        onNodeWithContentDescription("Ocultar valores").assertIsDisplayed()
        onAllNodesWithContentDescription("Mostrar valores").assertCountEquals(0)
        assertEquals(listOf(DebugScenario.DEFAULT, DebugScenario.DEFAULT), creations)
    }

    /**
     * Apoio a CA-26 (verification, seção 4): cada entrada tem a sua fonte. Depois do Erro e de "Tentar novamente",
     * voltar aos cenários e entrar de novo mostra o Erro outra vez.
     */
    @Test
    fun givenErrorThenSuccessScenario_whenReentering_thenErrorShowsAgain() = runComposeUiTest {
        val creations = setDebugApp()

        openScenario(DebugScenario.ERROR_THEN_SUCCESS)
        awaitNode(hasText(ERROR_TITLE)).assertIsDisplayed()
        onNodeWithText("Tentar novamente").performClick()
        item().assertIsDisplayed()
        onNodeWithContentDescription("Voltar").performClick()
        openScenario(DebugScenario.ERROR_THEN_SUCCESS)

        awaitNode(hasText(ERROR_TITLE)).assertIsDisplayed()
        assertEquals(listOf(DebugScenario.ERROR_THEN_SUCCESS, DebugScenario.ERROR_THEN_SUCCESS), creations)
    }

    /** Toca no cenário, na lista de cenários. */
    private fun ComposeUiTest.openScenario(scenario: DebugScenario) {
        awaitNode(hasContentDescription(SCENARIO_SENTENCES.getValue(scenario))).performClick()
    }

    /** A única indicação da fonte falsa, pela frase lida ("Ana, …"). */
    private fun ComposeUiTest.item() = awaitNode(hasContentDescription("Ana,", substring = true))

    /** Mostra o [DebugApp] e devolve os cenários de cada container criado. Cada container tem uma fonte falsa nova. */
    private fun ComposeUiTest.setDebugApp(): List<DebugScenario> {
        val creations = mutableListOf<DebugScenario>()
        setContentWithViewModelOwner {
            DebugApp(
                containerFor = { scenario ->
                    creations += scenario
                    scenarioTestContainer(scenario, base = FakeReferralsDataSource(listJson(itemJson())))
                },
            )
        }
        return creations
    }

    private companion object {
        const val ERROR_TITLE = "Não foi possível carregar suas indicações"
    }
}
