package dev.mathvicente.referrals.ui.debug

import dev.mathvicente.referrals.debug.DebugScenario
import kotlinx.serialization.Serializable

/** A rota da lista de cenários, o destino inicial do `DebugApp` e raiz do debug (system-design, Cenários de debug). */
@Serializable
internal data object DebugScenariosRoute

/**
 * A rota da Tela de Indicações dos Parceiros aberta num cenário, com um container só desta entrada.
 * Crie com o [DebugScenario] e leia o cenário de volta por [scenario].
 *
 * Regras:
 * - A rota leva o nome do cenário ([scenarioName]), e não o enum. O motivo: a navegação multiplataforma não
 *   tem `NavType` de enum no iOS.
 */
@Serializable
internal data class DebugScenarioRoute(val scenarioName: String) {
    constructor(scenario: DebugScenario) : this(scenario.name)

    val scenario: DebugScenario get() = DebugScenario.valueOf(scenarioName)
}
