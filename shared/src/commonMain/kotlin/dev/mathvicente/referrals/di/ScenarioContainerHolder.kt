package dev.mathvicente.referrals.di

import androidx.lifecycle.ViewModel

/**
 * Guarda o [container] de uma entrada num cenário de debug (system-design, Cenários de debug). Fica preso à
 * entrada da pilha: sobrevive à rotação e é limpo quando a entrada sai da pilha. Assim, cada entrada tem a sua
 * fonte, o seu repositório e o seu relógio.
 */
internal class ScenarioContainerHolder(val container: AppContainer) : ViewModel()
