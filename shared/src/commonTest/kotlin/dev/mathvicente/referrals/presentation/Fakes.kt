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

/** Guarda cada texto enviado à folha de compartilhamento (ADR-0004). */
internal class FakeShareLauncher : ShareLauncher {
    val shared = mutableListOf<String>()
    override fun share(text: String) {
        shared += text
    }
}

/** Guarda cada evento recebido (analytics.md, Implementação). */
internal class FakeAnalyticsTracker : AnalyticsTracker {
    val events = mutableListOf<AnalyticsEvent>()
    override fun track(event: AnalyticsEvent) {
        events += event
    }
}

/** Formata como `¤{centavos}`: deixa claro no teste que o texto saiu do formatador. */
internal class FakeMoneyFormatter : MoneyFormatter {
    override fun format(money: Money): String = "¤${money.cents}"
}

/** Formata como `long:{data}`, `short:{data}` e `time:{hora}`, no formato ISO. */
internal class FakeDateFormatter : DateFormatter {
    override fun formatLongDate(date: LocalDate): String = "long:$date"
    override fun formatShortDate(date: LocalDate): String = "short:$date"
    override fun formatShortTime(time: LocalTime): String = "time:$time"
}

/** Monta `invite|{link}` e `remind|{primeiro nome}|{link}`, sem ler recurso. */
internal class FakeShareMessages : ShareMessages {
    override suspend fun partnerInvite(link: PartnerLink): String = "invite|${link.url}"
    override suspend fun customerReminder(firstName: String?, link: PartnerLink): String =
        "remind|$firstName|${link.url}"
}
