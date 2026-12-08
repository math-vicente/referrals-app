package dev.mathvicente.referrals.platform

import android.content.Context
import android.content.Intent
import dev.mathvicente.referrals.presentation.share.ShareLauncher

/**
 * Abre a folha de compartilhamento do Android, com `ACTION_SEND` e chooser (system-design, Plataforma).
 * Recebe o `applicationContext`, e não uma `Activity`; por isso usa `FLAG_ACTIVITY_NEW_TASK`.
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
