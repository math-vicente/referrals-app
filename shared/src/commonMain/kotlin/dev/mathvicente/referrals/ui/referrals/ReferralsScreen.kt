package dev.mathvicente.referrals.ui.referrals

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mathvicente.referrals.presentation.referrals.ReferralsViewModel
import dev.mathvicente.referrals.ui.components.FilterSheetKind

/**
 * A Tela de Indicações dos Parceiros, com estado (ADR-0002). É a versão que o app usa: liga o [viewModel]
 * à [ReferralsContent], que só desenha.
 * A navegação chama com o [viewModel] da rota. Passe em [onItemClick] a abertura do detalhe e em [onBack] o
 * destino da seta voltar.
 *
 * Regras:
 * - Coleta o estado do [viewModel] e liga cada interação a uma função dele.
 * - Guarda só estado de UI (system-design): a folha de filtro aberta e a rolagem da lista (veja abaixo).
 * - A UI nunca dispara evento de analytics: o ViewModel dispara.
 * - [onItemClick] abre o detalhe (RF-06, RF-30), ligado pela navegação, com o olho (Ocultar valores) atual.
 *   Assim, o detalhe respeita o olho da lista (RF-34).
 * - [onBack] é o destino da seta voltar. Sem destino, a tela é a raiz e não tem seta.
 * - A posição da lista fica num `LazyListState` guardado aqui, salvo com a entrada da pilha. Assim, voltar do
 *   detalhe mantém a rolagem (RF-35).
 */
@Composable
internal fun ReferralsScreen(
    viewModel: ReferralsViewModel,
    onItemClick: (id: String, valuesHidden: Boolean) -> Unit,
    onBack: (() -> Unit)?,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var openSheet by rememberSaveable { mutableStateOf<FilterSheetKind?>(null) }
    val listState = rememberLazyListState()

    ReferralsContent(
        state = state,
        openSheet = openSheet,
        onOpenSheet = { openSheet = it },
        onDismissSheet = { openSheet = null },
        onSelectStatus = viewModel::selectStatus,
        onSelectPeriod = viewModel::selectPeriod,
        onClearFilters = viewModel::clearFilters,
        onToggleValues = viewModel::toggleValuesVisibility,
        onRetry = viewModel::retry,
        onShareLink = viewModel::shareLink,
        onItemClick = { id -> onItemClick(id, state.areValuesHidden) },
        onBack = onBack,
        listState = listState,
    )
}
