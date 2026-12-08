package dev.mathvicente.referrals.presentation.share

/**
 * Abre a folha de compartilhamento do sistema com o [text] (RN-20, RN-22). Não depende de rede.
 * As implementações são nativas; cancelar a folha não muda nada na tela (REQ-005).
 */
internal interface ShareLauncher {
    fun share(text: String)
}
