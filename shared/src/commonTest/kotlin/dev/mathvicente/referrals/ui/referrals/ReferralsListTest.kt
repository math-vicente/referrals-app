package dev.mathvicente.referrals.ui.referrals

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.mathvicente.referrals.domain.SharePlacement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** O item da lista e a missão do dia (REQ-001), sobre o [ReferralsContent] sem estado. */
@OptIn(ExperimentalTestApi::class)
class ReferralsListTest {

    /**
     * CA-14 (RF-02): uma indicação Válida com boleto mostra o ícone de boleto, o nome, o produto, o canal,
     * o valor e a tag "Válida". Os textos visíveis ficam na árvore sem merge, porque o item é um só foco.
     */
    @Test
    fun givenValidBoletoItem_whenRendered_thenShowsIconNameProductChannelAmountAndTag() = runComposeUiTest {
        setReferralsContent(loadedState())

        onNode(hasContentDescription("Boleto"), useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("Gabrielle V", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("T3 Ton Max", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("Link de indicação", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("R$ 310,00", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("Válida", useUnmergedTree = true).assertIsDisplayed()
    }

    /** Apoio a CA-14 (RF-02): sem nome, aparece "Nome não informado"; sem produto, a linha do produto some. */
    @Test
    fun givenItemWithoutNameAndProduct_whenRendered_thenShowsNameFallbackWithoutProductLine() = runComposeUiTest {
        setReferralsContent(loadedState(groups = listOf(groupUi(items = listOf(itemUi(name = null, product = null))))))

        onNodeWithText("Nome não informado", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("T3 Ton Max", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("Válida", useUnmergedTree = true).assertIsDisplayed()
    }

    /**
     * Apoio a CA-11 e CA-13 (RF-05): a missão visível aparece abaixo do resumo, com o título como heading, e o
     * botão compartilha a partir da missão.
     */
    @Test
    fun givenMissionVisible_whenTappingShare_thenSharesFromDailyMission() = runComposeUiTest {
        val recorder = setReferralsContent(loadedState(dailyMission = true))

        val summary = onNodeWithContentDescription(SUMMARY_SENTENCE).assertIsDisplayed().getBoundsInRoot()
        val mission = onNode(hasText("Missão do dia") and isHeading).assertIsDisplayed().getBoundsInRoot()
        assertTrue(mission.top >= summary.bottom, "a missão deveria ficar abaixo do resumo")

        onNodeWithText("Compartilhar meu link").performClick()

        assertEquals(listOf(SharePlacement.DAILY_MISSION), recorder.shares)
    }
}
