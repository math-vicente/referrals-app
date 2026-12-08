package dev.mathvicente.referrals.platform

import dev.mathvicente.referrals.presentation.share.ShareLauncher
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

/**
 * O compartilhamento do iOS: abre a folha de compartilhamento, com `UIActivityViewController`
 * (system-design, Plataforma). Os ViewModels chamam [share] com o texto da mensagem.
 *
 * Regras:
 * - [presenter] devolve o controlador que apresenta a folha. O padrão é o controlador visível no topo.
 * - Sem controlador, a folha não abre, e nada muda na tela.
 */
internal class IosShareLauncher(
    private val presenter: () -> UIViewController? = ::topViewController,
) : ShareLauncher {

    override fun share(text: String) {
        val host = presenter() ?: return
        val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        // No iPad, a folha é um popover e precisa de uma origem. Sem ela, o app fecha com erro.
        sheet.popoverPresentationController?.sourceView = host.view
        host.presentViewController(sheet, animated = true, completion = null)
    }
}

@Suppress("DEPRECATION")
private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}
