package dev.mathvicente.referrals

import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.mathvicente.referrals.di.androidAppContainer
import dev.mathvicente.referrals.ui.App
import dev.mathvicente.referrals.ui.debug.DebugApp

/**
 * O host Android: a única `Activity` do app, que mostra a feature com Compose.
 *
 * Regras:
 * - A flag de app depurável diz se é debug (system-design, Cenários de debug).
 * - No debug, o app abre a lista de cenários.
 * - No release, a Tela de Indicações dos Parceiros é a raiz.
 */
class MainActivity : ComponentActivity() {

    private val isDebug by lazy { (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0 }

    private val container by lazy { androidAppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            if (isDebug) {
                DebugApp(containerFor = { scenario -> androidAppContainer(applicationContext, scenario) })
            } else {
                App(container)
            }
        }
    }
}
