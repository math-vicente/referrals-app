package dev.mathvicente.referrals.presentation

import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsTracker
import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.domain.PartnerLink
import dev.mathvicente.referrals.presentation.format.DateFormatter
import dev.mathvicente.referrals.presentation.format.MoneyFormatter
import dev.mathvicente.referrals.presentation.share.ShareLauncher
import dev.mathvicente.referrals.presentation.share.ShareMessages
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Folha de compartilhamento falsa (ADR-0004). Fica no lugar da folha nativa nos testes.
 * Guarda cada texto enviado à folha em [shared], na ordem. O teste confere o texto sem abrir nada.
 */
internal class FakeShareLauncher : ShareLauncher {
    val shared = mutableListOf<String>()
    override fun share(text: String) {
        shared += text
    }
}

/**
 * Analytics falso. Fica no lugar do `ConsoleAnalyticsTracker` nos testes.
 * Guarda cada evento recebido em [events], na ordem (analytics.md, Implementação).
 */
internal class FakeAnalyticsTracker : AnalyticsTracker {
    val events = mutableListOf<AnalyticsEvent>()
    override fun track(event: AnalyticsEvent) {
        events += event
    }
}

/**
 * Formatador de dinheiro falso. Fica no lugar do formatador nativo nos testes de ViewModel.
 * Formata como `¤{centavos}`: deixa claro no teste que o texto saiu do formatador.
 */
internal class FakeMoneyFormatter : MoneyFormatter {
    override fun format(money: Money): String = "¤${money.cents}"
}

/**
 * Formatador de data falso. Fica no lugar do formatador nativo nos testes de ViewModel.
 * Formata como `long:{data}`, `short:{data}` e `time:{hora}`, no formato ISO. O prefixo diz qual função foi usada.
 */
internal class FakeDateFormatter : DateFormatter {
    override fun formatLongDate(date: LocalDate): String = "long:$date"
    override fun formatShortDate(date: LocalDate): String = "short:$date"
    override fun formatShortTime(time: LocalTime): String = "time:$time"
}

/**
 * Mensagens de compartilhamento falsas. Ficam no lugar do `ResourceShareMessages` nos testes de ViewModel.
 * Montam `invite|{link}` e `remind|{primeiro nome}|{link}`, sem ler recurso. Assim, o teste vê cada parte da mensagem.
 */
internal class FakeShareMessages : ShareMessages {
    override suspend fun partnerInvite(link: PartnerLink): String = "invite|${link.url}"
    override suspend fun customerReminder(firstName: String?, link: PartnerLink): String =
        "remind|$firstName|${link.url}"
}
