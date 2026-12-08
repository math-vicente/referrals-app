package dev.mathvicente.referrals.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.ui.referrals.assertTextIsWhole
import dev.mathvicente.referrals.ui.referrals.isHeading
import dev.mathvicente.referrals.ui.referrals.textLayout
import kotlin.test.Test
import kotlin.test.assertTrue

/** A acessibilidade do detalhe (UI-002, REQ-004), sobre o [ReferralDetailContent] sem estado. */
@OptIn(ExperimentalTestApi::class)
class ReferralDetailAccessibilityTest {

    /**
     * Apoio a CA-44 (UI-002, Componentes): a seta é um botão lido como "Voltar", e "O que eu preciso fazer?" é
     * heading.
     * O texto da fase é um nó próprio, logo abaixo do título.
     */
    @Test
    fun givenLoaded_whenScreenReaderReads_thenBackIsVoltarAndPhaseTitleIsHeading() = runComposeUiTest {
        setDetailContent(loadedDetail(detailUi(status = ReferralStatus.PENDING)))

        onNodeWithContentDescription("Voltar")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        val title = onNode(hasText("O que eu preciso fazer?") and isHeading)
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val phase = onNodeWithText(PENDING_PHASE).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(phase.top >= title.bottom, "o texto da fase deveria vir depois do título")
    }

    /** Apoio a CA-49 (UI-002, Acessibilidade): o status e o valor são lidos juntos, num só foco: "{status}, {valor}". */
    @Test
    fun givenLoaded_whenScreenReaderFocuses_thenStatusAndAmountAreOneNode() = runComposeUiTest {
        setDetailContent(loadedDetail(detailUi(status = ReferralStatus.PENDING)))

        onNodeWithContentDescription("Pendente, R$ 310,00").assertIsDisplayed()
        onNodeWithText("Pendente").assertDoesNotExist()
        onNodeWithText("R$ 310,00").assertDoesNotExist()
        onNodeWithText("Pendente", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("R$ 310,00", useUnmergedTree = true).assertIsDisplayed()
    }

    /** Apoio a CA-44 (UI-002, Componentes): cada linha é um só foco, lido como "{rótulo}, {valor}". */
    @Test
    fun givenLoaded_whenScreenReaderFocuses_thenEachRowIsOneNode() = runComposeUiTest {
        setDetailContent(loadedDetail())

        listOf("Produto", "T3 Ton Max", "Canal", "Link de indicação").forEach { part ->
            onNodeWithText(part).assertDoesNotExist()
            onNodeWithText(part, useUnmergedTree = true).assertIsDisplayed()
        }
        listOf(
            "Produto, T3 Ton Max",
            "Canal, Link de indicação",
            "Forma de pagamento, Boleto",
            "Data da indicação, 12/03/2026 às 11:42",
        ).forEach { onNodeWithContentDescription(it).assertIsDisplayed() }
    }

    /**
     * Apoio a CA-42 no detalhe (RF-26, RF-28, UI-002): com a fonte em 200%, o rótulo e o valor da linha empilham
     * quando não cabem, nenhum texto é cortado, e o botão e a seta têm pelo menos 48 dp.
     */
    @Test
    fun givenFontScale200_whenRendered_thenRowsStackNothingIsCutAndButtonIs48dp() = runComposeUiTest {
        val detail = detailUi(status = ReferralStatus.PENDING, paymentMethod = PaymentMethod.UNKNOWN)
        setDetailContent(loadedDetail(detail)) { content ->
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                Box(modifier = Modifier.requiredSize(width = 360.dp, height = 2400.dp)) { content() }
            }
        }

        val label = onNodeWithText("Forma de pagamento", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val value = onNodeWithText("Forma de pagamento não informada", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(value.top >= label.bottom, "o valor deveria descer para baixo do rótulo")

        listOf(
            "R$ 310,00",
            "T3 Ton Max",
            "Link de indicação",
            "Forma de pagamento não informada",
            "12/03/2026 às 11:42",
            PENDING_PHASE,
        ).forEach { text ->
            val node = onNodeWithText(text, useUnmergedTree = true)
            assertTextIsWhole(node.textLayout(), text)
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue(bounds.right <= 360.dp, "$text passou da largura da tela")
        }

        listOf(onNodeWithText(RESEND_LINK), onNodeWithContentDescription("Voltar")).forEach { target ->
            target.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        }
    }
}
