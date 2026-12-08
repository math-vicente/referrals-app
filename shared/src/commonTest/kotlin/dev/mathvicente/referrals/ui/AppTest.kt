package dev.mathvicente.referrals.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.mathvicente.referrals.data.FakeReferralsDataSource
import dev.mathvicente.referrals.data.itemJson
import dev.mathvicente.referrals.data.listJson
import dev.mathvicente.referrals.di.testAppContainer
import dev.mathvicente.referrals.ui.debug.awaitNode
import dev.mathvicente.referrals.ui.debug.setContentWithViewModelOwner
import dev.mathvicente.referrals.ui.referrals.isHeading
import kotlin.test.Test

/** A raiz do release (UI-001, Anatomia; system-design, Cenários de debug), sobre o [App] real com um `AppContainer` de teste. */
@OptIn(ExperimentalTestApi::class)
class AppTest {

    /** UI-001, Anatomia (seta voltar): no release, a Tela de Indicações dos Parceiros é a raiz e não tem seta. */
    @Test
    fun givenReleaseApp_whenOpening_thenListIsRootWithoutBackArrow() = runComposeUiTest {
        setContentWithViewModelOwner {
            App(testAppContainer(FakeReferralsDataSource(listJson(itemJson()))))
        }

        awaitNode(hasContentDescription("Ana,", substring = true)).assertIsDisplayed()
        awaitNode(hasText("Indicações") and isHeading).assertIsDisplayed()
        onAllNodesWithContentDescription("Voltar").assertCountEquals(0)
    }
}
