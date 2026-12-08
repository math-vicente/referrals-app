package dev.mathvicente.referrals.di

import androidx.lifecycle.ViewModel

/**
 * Guarda o [container] de uma entrada num cenário de debug (system-design, Cenários de debug). É um ViewModel
 * da entrada da pilha de navegação. O `DebugApp` o cria com `viewModel { }` a cada entrada num cenário.
 *
 * Regras:
 * - Fica preso à entrada da pilha: sobrevive à rotação e é limpo quando a entrada sai da pilha.
 * - Assim, cada entrada tem a sua fonte, o seu repositório e o seu relógio.
 */
internal class ScenarioContainerHolder(val container: AppContainer) : ViewModel()
