package dev.mathvicente.referrals.platform

import dev.mathvicente.referrals.presentation.share.ShareLauncher
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

/**
 * Abre a folha de compartilhamento do iOS, com `UIActivityViewController` (system-design, Plataforma).
 * [presenter] devolve o controlador que apresenta a folha; o padrão é o controlador visível no topo.
 */
internal class IosShareLauncher(
    private val presenter: () -> UIViewController? = ::topViewController,
) : ShareLauncher {

    override fun share(text: String) {
        val host = presenter() ?: return
        val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        // No iPad, a folha é um popover e precisa de uma origem.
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
