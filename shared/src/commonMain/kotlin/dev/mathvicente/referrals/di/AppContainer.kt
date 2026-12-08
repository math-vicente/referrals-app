package dev.mathvicente.referrals.di

import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.data.ConsoleAnalyticsTracker
import dev.mathvicente.referrals.data.ReferralsDataSource
import dev.mathvicente.referrals.data.ReferralsRepositoryImpl
import dev.mathvicente.referrals.data.ResourceReferralsDataSource
import dev.mathvicente.referrals.domain.AnalyticsTracker
import dev.mathvicente.referrals.domain.PartnerLink
import dev.mathvicente.referrals.domain.ReferralCalendar
import dev.mathvicente.referrals.domain.ReferralsRepository
import dev.mathvicente.referrals.domain.usecase.CalculateReferralsSummaryUseCase
import dev.mathvicente.referrals.domain.usecase.FilterReferralsUseCase
import dev.mathvicente.referrals.domain.usecase.GetReferralByIdUseCase
import dev.mathvicente.referrals.domain.usecase.GetReferralsUseCase
import dev.mathvicente.referrals.domain.usecase.GroupReferralsByDayUseCase
import dev.mathvicente.referrals.domain.usecase.HasReferralTodayUseCase
import dev.mathvicente.referrals.presentation.detail.ReferralDetailViewModel
import dev.mathvicente.referrals.presentation.format.DateFormatter
import dev.mathvicente.referrals.presentation.format.MoneyFormatter
import dev.mathvicente.referrals.presentation.referrals.ReferralsViewModel
import dev.mathvicente.referrals.presentation.share.ShareLauncher
import dev.mathvicente.referrals.ui.share.ResourceShareMessages
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.TimeZone

/**
 * O container de dependências da feature: monta as dependências à mão, sem biblioteca de DI
 * (system-design, Montagem de dependências). Serve para criar cada ViewModel com as suas peças.
 * O host cria o container pelas fábricas de `androidMain` e `iosMain`. A navegação chama
 * [referralsViewModel] e [referralDetailViewModel].
 *
 * Regras:
 * - É o único lugar que conhece o relógio e o fuso do sistema. Ele os entrega ao `ReferralCalendar`.
 * - Os padrões de [dataSource], [clock] e [timeZone] são os do release: o arquivo real, o relógio real e o fuso
 *   do aparelho.
 * - Os cenários de debug trocam só esses três parâmetros.
 * - [parseDispatcher] tira a decodificação do JSON da thread principal. Os testes passam um dispatcher na mesma
 *   thread.
 * - As capacidades nativas (formatadores e compartilhamento) chegam do host, pelas fábricas de `androidMain` e
 *   `iosMain`.
 */
public class AppContainer internal constructor(
    private val moneyFormatter: MoneyFormatter,
    private val dateFormatter: DateFormatter,
    private val shareLauncher: ShareLauncher,
    analyticsPlatform: AnalyticsPlatform,
    dataSource: ReferralsDataSource = ResourceReferralsDataSource(),
    clock: Clock = Clock.System,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    parseDispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    /** O link fixo e fictício do parceiro (RN-20). As duas telas o compartilham. */
    private val partnerLink = PartnerLink("https://example.com/indique/parceiro-demo")

    private val calendar = ReferralCalendar(clock, timeZone)
    private val repository: ReferralsRepository = ReferralsRepositoryImpl(dataSource, parseDispatcher)
    private val analytics: AnalyticsTracker = ConsoleAnalyticsTracker(analyticsPlatform)
    private val shareMessages = ResourceShareMessages()

    /**
     * Cria o ViewModel da Tela de Indicações dos Parceiros. A navegação chama a cada entrada na tela.
     * Um ViewModel novo por entrada na tela: sair e voltar abre com os valores visíveis (RN-16).
     */
    internal fun referralsViewModel(): ReferralsViewModel = ReferralsViewModel(
        getReferrals = GetReferralsUseCase(repository),
        filterReferrals = FilterReferralsUseCase(calendar),
        groupReferralsByDay = GroupReferralsByDayUseCase(calendar),
        calculateSummary = CalculateReferralsSummaryUseCase(),
        hasReferralToday = HasReferralTodayUseCase(calendar),
        moneyFormatter = moneyFormatter,
        dateFormatter = dateFormatter,
        shareLauncher = shareLauncher,
        shareMessages = shareMessages,
        partnerLink = partnerLink,
        analytics = analytics,
    )

    /**
     * Cria o ViewModel do detalhe da indicação [id]. A navegação chama a cada abertura do detalhe.
     *
     * Regras:
     * - Um ViewModel novo por abertura do detalhe.
     * - [valuesHidden] leva o olho da lista (Ocultar valores) para o detalhe (RF-34).
     * - Usa o MESMO [repository] da lista: o detalhe acha a indicação na lista já carregada.
     */
    internal fun referralDetailViewModel(id: String, valuesHidden: Boolean): ReferralDetailViewModel = ReferralDetailViewModel(
        id = id,
        valuesHidden = valuesHidden,
        getReferralById = GetReferralByIdUseCase(repository),
        calendar = calendar,
        moneyFormatter = moneyFormatter,
        dateFormatter = dateFormatter,
        shareLauncher = shareLauncher,
        shareMessages = shareMessages,
        partnerLink = partnerLink,
        analytics = analytics,
    )
}
