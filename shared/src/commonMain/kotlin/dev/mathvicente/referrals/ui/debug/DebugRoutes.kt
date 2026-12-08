package dev.mathvicente.referrals.ui.debug

import dev.mathvicente.referrals.debug.DebugScenario
import kotlinx.serialization.Serializable

/** A lista de cenários, raiz do debug (system-design, Cenários de debug). */
@Serializable
internal data object DebugScenariosRoute

/**
 * A Tela de Indicações dos Parceiros aberta num cenário, com um container só desta entrada. A rota leva o nome do
 * cenário, e não o enum: a navegação multiplataforma não tem `NavType` de enum no iOS.
 */
@Serializable
internal data class DebugScenarioRoute(val scenarioName: String) {
    constructor(scenario: DebugScenario) : this(scenario.name)

    val scenario: DebugScenario get() = DebugScenario.valueOf(scenarioName)
}
