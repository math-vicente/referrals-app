package dev.mathvicente.referrals.domain

/**
 * O link do parceiro: o endereço que ele compartilha para indicar clientes (RN-20).
 * Vem da montagem de dependências, no `AppContainer`. Os ViewModels o põem na mensagem, e a folha nativa
 * de compartilhamento o envia.
 */
internal data class PartnerLink(val url: String)
