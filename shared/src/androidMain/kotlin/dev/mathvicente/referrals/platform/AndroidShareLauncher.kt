package dev.mathvicente.referrals.platform

import android.content.Context
import android.content.Intent
import dev.mathvicente.referrals.presentation.share.ShareLauncher

/**
 * O compartilhamento do Android: abre a folha de compartilhamento, com `ACTION_SEND` e chooser
 * (system-design, Plataforma). Os ViewModels chamam [share] com o texto da mensagem.
 *
 * Regras:
 * - Recebe o `applicationContext`, e não uma `Activity`. Por isso usa `FLAG_ACTIVITY_NEW_TASK`: o Android exige
 *   essa flag para abrir uma tela fora de uma `Activity`.
 */
internal class AndroidShareLauncher(private val context: Context) : ShareLauncher {

    override fun share(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
