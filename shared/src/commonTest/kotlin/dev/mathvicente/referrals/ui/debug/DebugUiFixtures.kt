package dev.mathvicente.referrals.ui.debug

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import dev.mathvicente.referrals.debug.DebugScenario

/**
 * O que o leitor de tela lê em cada linha da lista de cenários: "{nome}. {descrição}" (UI-001, Lista de cenários).
 * Os testes acham cada linha por este texto.
 */
internal val SCENARIO_SENTENCES: Map<DebugScenario, String> = linkedMapOf(
    DebugScenario.DEFAULT to "Padrão. Arquivo real. Hoje é 12/03/2026.",
    DebugScenario.NO_REFERRAL_TODAY to "Sem indicação hoje. Arquivo real. Hoje é 15/06/2026.",
    DebugScenario.FIRST_TIME to "Primeira vez. Nenhuma indicação. Hoje é 12/03/2026.",
    DebugScenario.ERROR_THEN_SUCCESS to
        "Erro e depois sucesso. A primeira leitura falha. Tentar novamente carrega a lista. Hoje é 12/03/2026.",
    DebugScenario.SLOW_LOADING to "Carregamento lento. A leitura demora 2 segundos. Hoje é 12/03/2026.",
)

internal const val SCENARIOS_TITLE = "Cenários de debug"

/**
 * Mostra o [content] num teste de UI que cria ViewModels, como o `DebugApp` e a navegação.
 * Fornece um dono de ViewModels (`ViewModelStoreOwner`), se a plataforma do teste não fornecer um.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setContentWithViewModelOwner(content: @Composable () -> Unit) {
    setContent {
        val owner = LocalViewModelStoreOwner.current ?: remember { TestViewModelStoreOwner() }
        CompositionLocalProvider(LocalViewModelStoreOwner provides owner) { content() }
    }
}

/**
 * Espera o nó do [matcher] aparecer, por até 5 s, e o devolve.
 * A espera é necessária porque os ViewModels publicam o estado pelo `viewModelScope`, e a navegação compõe a rota nova.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.awaitNode(matcher: SemanticsMatcher) = run {
    waitUntil(timeoutMillis = 5_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    onNode(matcher)
}

private class TestViewModelStoreOwner : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
}
