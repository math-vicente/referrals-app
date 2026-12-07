package dev.mathvicente.referrals.ui.referrals

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ReferralsScreenTest {

    /**
     * Teste de exemplo do passo 1 (ADR-0004): prova o `runComposeUiTest` no simulador iOS e no
     * emulador Android. Antecipa o título de CA-39.
     */
    @Test
    fun givenReferralsScreen_whenOpened_thenShowsTitleAsHeading() = runComposeUiTest {
        setContent { ReferralsScreen() }

        onNode(hasText("Indicações") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .assertIsDisplayed()
    }
}
