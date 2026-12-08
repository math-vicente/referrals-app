package dev.mathvicente.referrals.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralGuidance
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.presentation.detail.ReferralDetailUi
import dev.mathvicente.referrals.presentation.detail.ReferralDetailUiState
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/*
 * As fixtures dos testes de UI do detalhe: os estados, os textos esperados e o gravador dos callbacks.
 *
 * Regras:
 * - Os estados do detalhe são montados à mão, sem ViewModel (ADR-0004).
 * - Os textos de dinheiro e de data imitam a saída dos formatadores nativos em pt-BR: a UI só os mostra.
 * - A fase sai do status, como no ViewModel.
 */

/**
 * Os dados de um detalhe para os testes de UI. Troque só o campo que o teste quer provar.
 * O padrão é a Gabrielle V do verification 1.12: Válida, R$ 310,00, boleto, 12/03/2026 às 11:42.
 */
internal fun detailUi(
    name: String? = "Gabrielle V",
    status: ReferralStatus = ReferralStatus.VALID,
    amountText: String = "R$ 310,00",
    product: String? = "T3 Ton Max",
    channel: ReferralChannel = ReferralChannel.REFERRAL_LINK,
    paymentMethod: PaymentMethod = PaymentMethod.BOLETO,
    dateText: String = "12/03/2026",
    timeText: String = "11:42",
): ReferralDetailUi = ReferralDetailUi(
    name = name,
    status = status,
    guidance = ReferralGuidance.of(status),
    amountText = amountText,
    product = product,
    channel = channel,
    paymentMethod = paymentMethod,
    dateText = dateText,
    timeText = timeText,
)

internal fun loadedDetail(detail: ReferralDetailUi = detailUi(), valuesHidden: Boolean = false): ReferralDetailUiState =
    ReferralDetailUiState.Loaded(detail, valuesHidden)

/** O texto da fase de Pendente (RN-18), como no `strings.xml`. */
internal const val PENDING_PHASE = "O cliente ainda não concluiu a compra. Reenvie o link para ajudar o cliente a concluir."

internal const val RESEND_LINK = "Reenviar link ao cliente"

/** Guarda cada chamada do [ReferralDetailContent], no lugar das funções do ViewModel. O teste confere os contadores. */
internal class DetailCallbacksRecorder {
    var backs = 0
    var resends = 0
}

/**
 * Mostra o [ReferralDetailContent] com o [state] observável, dentro do tema, e devolve o gravador dos callbacks.
 * Mude o [state] para trocar de estado sem recompor do zero. [wrapper] envolve a tela (fonte, largura).
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setDetailContent(
    state: MutableState<ReferralDetailUiState>,
    recorder: DetailCallbacksRecorder = DetailCallbacksRecorder(),
    wrapper: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
): DetailCallbacksRecorder {
    setContent {
        wrapper {
            ReferralsTheme {
                ReferralDetailContent(
                    state = state.value,
                    onBack = { recorder.backs++ },
                    onResendLink = { recorder.resends++ },
                )
            }
        }
    }
    return recorder
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setDetailContent(
    state: ReferralDetailUiState,
    recorder: DetailCallbacksRecorder = DetailCallbacksRecorder(),
    wrapper: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
): DetailCallbacksRecorder = setDetailContent(mutableStateOf(state), recorder, wrapper)
