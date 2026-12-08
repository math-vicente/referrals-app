package dev.mathvicente.referrals.ui.detail

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.presentation.detail.ReferralDetailUiState
import dev.mathvicente.referrals.ui.referrals.isHeading
import kotlin.test.Test
import kotlin.test.assertEquals

/** O detalhe da indicação (REQ-005, UI-002), sobre o [ReferralDetailContent] sem estado. */
@OptIn(ExperimentalTestApi::class)
class ReferralDetailTest {

    /** CA-44 (RF-30): o detalhe abre com o nome do cliente na barra, como heading, e com a seta "Voltar". */
    @Test
    fun givenLoadedDetail_whenRendered_thenBarShowsNameAsHeading() = runComposeUiTest {
        setDetailContent(loadedDetail())

        onNode(hasText("Gabrielle V") and isHeading).assertIsDisplayed()
        onNodeWithContentDescription("Voltar").assertIsDisplayed()
    }

    /** Apoio a CA-44 (UI-002): sem nome, a barra mostra "Nome não informado", como a lista. */
    @Test
    fun givenDetailWithoutName_whenRendered_thenBarShowsNomeNaoInformado() = runComposeUiTest {
        setDetailContent(loadedDetail(detailUi(name = null)))

        onNode(hasText("Nome não informado") and isHeading).assertIsDisplayed()
    }

    /** CA-45 (RF-32, RN-18, RN-19): uma indicação Válida mostra a fase de comissão confirmada e nenhum botão. */
    @Test
    fun givenValid_whenRendered_thenShowsConfirmedPhaseAndNoButton() = runComposeUiTest {
        setDetailContent(loadedDetail(detailUi(status = ReferralStatus.VALID)))

        onNodeWithText("Sua comissão está confirmada e você não precisa fazer mais nada.").assertIsDisplayed()
        onNodeWithText(RESEND_LINK).assertDoesNotExist()
    }

    /**
     * CA-46 (RF-32, RF-33): uma indicação Pendente, com boleto ou com cartão, mostra o mesmo texto da fase e o
     * botão "Reenviar link ao cliente". A forma de pagamento não muda o texto.
     */
    @Test
    fun givenPendingWithBoletoOrCard_whenRendered_thenShowsPendingPhaseAndResendButton() = runComposeUiTest {
        val state = mutableStateOf(loadedDetail(detailUi(status = ReferralStatus.PENDING, paymentMethod = PaymentMethod.BOLETO)))
        setDetailContent(state)

        listOf(PaymentMethod.BOLETO, PaymentMethod.CARD).forEach { payment ->
            state.value = loadedDetail(detailUi(status = ReferralStatus.PENDING, paymentMethod = payment))
            onNodeWithText(PENDING_PHASE).assertIsDisplayed()
            onNodeWithText(RESEND_LINK).assertIsDisplayed()
        }
    }

    /** CA-47 (RN-18, RN-19): Em análise, Estornada, Inválida e Em atualização mostram o texto da fase e nenhum botão. */
    @Test
    fun givenInReviewReversedInvalidOrUnknown_whenRendered_thenShowsPhaseAndNoButton() = runComposeUiTest {
        val phases = mapOf(
            ReferralStatus.IN_REVIEW to "Estamos conferindo esta indicação, e você só precisa aguardar.",
            ReferralStatus.REVERSED to "A venda foi cancelada e, por isso, a comissão também foi cancelada.",
            ReferralStatus.INVALID to "Esta indicação não cumpriu as regras do programa e não vai gerar comissão.",
            ReferralStatus.UNKNOWN to "O status desta indicação está sendo atualizado, então volte mais tarde.",
        )
        val state = mutableStateOf(loadedDetail(detailUi(status = ReferralStatus.IN_REVIEW)))
        setDetailContent(state)

        phases.forEach { (status, phase) ->
            state.value = loadedDetail(detailUi(status = status))
            onNodeWithText(phase).assertIsDisplayed()
            onNodeWithText(RESEND_LINK).assertDoesNotExist()
        }
    }

    /**
     * CA-48 (RF-33, RN-20): em Pendente, o toque em "Reenviar link ao cliente" chama o reenvio uma vez. A mensagem
     * com o link e sem valor em dinheiro é montada pelo ViewModel e provada no `ReferralDetailViewModelTest`.
     */
    @Test
    fun givenPending_whenTappingResend_thenCallsResendLinkOnce() = runComposeUiTest {
        val recorder = setDetailContent(loadedDetail(detailUi(status = ReferralStatus.PENDING)))

        onNodeWithText(RESEND_LINK).performClick()

        assertEquals(1, recorder.resends)
        assertEquals(0, recorder.backs)
    }

    /** CA-49 (RF-34, RN-16, RF-25): com os valores ocultos, o valor aparece como "R$ ••••" e é lido como "valor oculto". */
    @Test
    fun givenHiddenValues_whenRendered_thenAmountIsMaskedAndReadAsValorOculto() = runComposeUiTest {
        setDetailContent(loadedDetail(detailUi(status = ReferralStatus.PENDING), valuesHidden = true))

        onNodeWithText("R$ ••••", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithContentDescription("Pendente, valor oculto").assertIsDisplayed()
        onNodeWithText("R$ 310,00", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithContentDescription("R$ 310,00", substring = true).assertDoesNotExist()
    }

    /** CA-51 (REQ-005): um `id` que não existe mostra "Não encontramos esta indicação." e "Voltar para a lista", que volta. */
    @Test
    fun givenNotFound_whenRendered_thenShowsMessageAndBackToListCallsOnBack() = runComposeUiTest {
        val recorder = setDetailContent(ReferralDetailUiState.NotFound)

        onNode(hasText("Não encontramos esta indicação.") and isHeading).assertIsDisplayed()
        onNodeWithText("Voltar para a lista").assertIsDisplayed().performClick()

        assertEquals(1, recorder.backs)
    }

    /** Apoio a CA-44 (RF-31, UI-002): as linhas mostram o produto, o canal, a forma de pagamento e "{data} às {hora}". */
    @Test
    fun givenLoaded_whenRendered_thenShowsRowsWithDateAtTime() = runComposeUiTest {
        setDetailContent(loadedDetail())

        listOf(
            "Produto, T3 Ton Max",
            "Canal, Link de indicação",
            "Forma de pagamento, Boleto",
            "Data da indicação, 12/03/2026 às 11:42",
        ).forEach { onNodeWithContentDescription(it).assertIsDisplayed() }
        onNodeWithText("12/03/2026 às 11:42", useUnmergedTree = true).assertIsDisplayed()
    }

    /**
     * Apoio a CA-44 (REQ-005, casos de borda): sem produto, a linha Produto some; o canal e a forma de pagamento
     * desconhecidos mostram "Outro canal" e "Forma de pagamento não informada".
     */
    @Test
    fun givenNoProductAndUnknownChannelAndPayment_whenRendered_thenHidesProductAndShowsFallbacks() = runComposeUiTest {
        setDetailContent(
            loadedDetail(detailUi(product = null, channel = ReferralChannel.UNKNOWN, paymentMethod = PaymentMethod.UNKNOWN)),
        )

        onNodeWithContentDescription("Produto", substring = true).assertDoesNotExist()
        onNodeWithText("Produto", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithContentDescription("Canal, Outro canal").assertIsDisplayed()
        onNodeWithContentDescription("Forma de pagamento, Forma de pagamento não informada").assertIsDisplayed()
    }

    /** Apoio a CA-44 (UI-002, Estados): no Carregando, a barra tem só a seta, sem nome, e o skeleton é anunciado uma vez. */
    @Test
    fun givenLoading_whenRendered_thenBarHasNoNameAndShowsSkeleton() = runComposeUiTest {
        val recorder = setDetailContent(ReferralDetailUiState.Loading)

        onAllNodes(isHeading).assertCountEquals(0)
        onAllNodesWithContentDescription("Carregando indicação").assertCountEquals(1)
        onNodeWithText(RESEND_LINK).assertDoesNotExist()
        onNodeWithContentDescription("Voltar").performClick()

        assertEquals(1, recorder.backs)
    }
}
