package dev.mathvicente.referrals.presentation.share

/**
 * A ponte para a folha de compartilhamento do sistema (RN-20, RN-22).
 * Serve para os ViewModels compartilharem o link do parceiro sem conhecer Android nem iOS.
 * Chame `share` com o texto pronto da mensagem; a folha nativa abre com esse texto.
 *
 * Regras:
 * - Não depende de rede.
 * - As implementações são nativas: `AndroidShareLauncher` e `IosShareLauncher`.
 * - Cancelar a folha não muda nada na tela (REQ-005).
 */
internal interface ShareLauncher {
    fun share(text: String)
}
