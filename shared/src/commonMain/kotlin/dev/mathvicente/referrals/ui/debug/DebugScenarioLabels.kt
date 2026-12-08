package dev.mathvicente.referrals.ui.debug

import dev.mathvicente.referrals.debug.DebugScenario
import org.jetbrains.compose.resources.StringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.debug_scenario_default
import referrals.shared.generated.resources.debug_scenario_default_description
import referrals.shared.generated.resources.debug_scenario_error_then_success
import referrals.shared.generated.resources.debug_scenario_error_then_success_description
import referrals.shared.generated.resources.debug_scenario_first_time
import referrals.shared.generated.resources.debug_scenario_first_time_description
import referrals.shared.generated.resources.debug_scenario_no_referral_today
import referrals.shared.generated.resources.debug_scenario_no_referral_today_description
import referrals.shared.generated.resources.debug_scenario_slow_loading
import referrals.shared.generated.resources.debug_scenario_slow_loading_description

/*
 * Os textos de cada cenário de debug, lidos do `strings.xml` (UI-001, Lista de cenários). Dão o nome e a
 * descrição de cada linha da lista de cenários.
 * Leia com `stringResource(scenario.label)` e `stringResource(scenario.description)`.
 *
 * Regras:
 * - Os `when` são exaustivos e sem `else`: um cenário novo não compila sem os seus textos.
 * - Só a lista de cenários usa estes rótulos.
 */

/** O nome do cenário, como na tabela do system-design. É o título da linha na lista de cenários. */
internal val DebugScenario.label: StringResource
    get() = when (this) {
        DebugScenario.DEFAULT -> Res.string.debug_scenario_default
        DebugScenario.NO_REFERRAL_TODAY -> Res.string.debug_scenario_no_referral_today
        DebugScenario.FIRST_TIME -> Res.string.debug_scenario_first_time
        DebugScenario.ERROR_THEN_SUCCESS -> Res.string.debug_scenario_error_then_success
        DebugScenario.SLOW_LOADING -> Res.string.debug_scenario_slow_loading
    }

/**
 * A descrição do cenário: o que ele faz e qual é o "hoje" dele. Aparece abaixo do nome, na lista de cenários.
 * A data é texto fixo e repete o relógio do cenário. Se o relógio mudar, mude também este texto.
 */
internal val DebugScenario.description: StringResource
    get() = when (this) {
        DebugScenario.DEFAULT -> Res.string.debug_scenario_default_description
        DebugScenario.NO_REFERRAL_TODAY -> Res.string.debug_scenario_no_referral_today_description
        DebugScenario.FIRST_TIME -> Res.string.debug_scenario_first_time_description
        DebugScenario.ERROR_THEN_SUCCESS -> Res.string.debug_scenario_error_then_success_description
        DebugScenario.SLOW_LOADING -> Res.string.debug_scenario_slow_loading_description
    }
