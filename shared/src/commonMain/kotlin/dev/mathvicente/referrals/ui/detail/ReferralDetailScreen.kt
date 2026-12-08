package dev.mathvicente.referrals.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mathvicente.referrals.presentation.detail.ReferralDetailViewModel

/**
 * O detalhe da indicação, com estado (ADR-0002). É a versão que o app usa: liga o [viewModel] à
 * [ReferralDetailContent], que só desenha.
 * A navegação chama com o [viewModel] da rota e passa em [onBack] a volta à lista.
 *
 * Regras:
 * - Coleta o estado do [viewModel] e liga o reenvio do link a `resendLink()`.
 * - A UI nunca dispara evento de analytics: o ViewModel dispara.
 * - [onBack] volta à lista.
 */
@Composable
internal fun ReferralDetailScreen(viewModel: ReferralDetailViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReferralDetailContent(state = state, onBack = onBack, onResendLink = viewModel::resendLink)
}
