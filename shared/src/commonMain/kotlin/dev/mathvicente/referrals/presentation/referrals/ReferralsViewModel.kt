package dev.mathvicente.referrals.presentation.referrals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralsFilterApplied
import dev.mathvicente.referrals.domain.AnalyticsEvent.ReferralsScreenViewed
import dev.mathvicente.referrals.domain.AnalyticsTracker
import dev.mathvicente.referrals.domain.DayGroup
import dev.mathvicente.referrals.domain.PartnerLink
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralsLoad
import dev.mathvicente.referrals.domain.ReferralsSummary
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.domain.usecase.CalculateReferralsSummaryUseCase
import dev.mathvicente.referrals.domain.usecase.FilterReferralsUseCase
import dev.mathvicente.referrals.domain.usecase.GetReferralsUseCase
import dev.mathvicente.referrals.domain.usecase.GroupReferralsByDayUseCase
import dev.mathvicente.referrals.domain.usecase.HasReferralTodayUseCase
import dev.mathvicente.referrals.presentation.format.DateFormatter
import dev.mathvicente.referrals.presentation.format.MoneyFormatter
import dev.mathvicente.referrals.presentation.share.ShareLauncher
import dev.mathvicente.referrals.presentation.share.ShareMessages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * O ViewModel da Tela de Indicações dos Parceiros (ADR-0002).
 * Serve para ler as indicações, aplicar os filtros e entregar à UI um [ReferralsUiState] pronto.
 * O `AppContainer` cria um ViewModel novo por entrada na tela. A `ReferralsScreen` coleta o [state] e liga
 * cada interação a uma função pública: [retry], [selectStatus], [selectPeriod], [clearFilters],
 * [toggleValuesVisibility] e [shareLink].
 *
 * Regras:
 * - Guarda a lista carregada em memória.
 * - Cada mudança de filtro calcula o recorte uma única vez, e esse recorte alimenta o resumo e os grupos (RN-11).
 * - A troca de filtro nunca relê a fonte.
 * - As regras ficam nos use cases do domínio; aqui só há estado e formatação.
 */
internal class ReferralsViewModel(
    private val getReferrals: GetReferralsUseCase,
    private val filterReferrals: FilterReferralsUseCase,
    private val groupReferralsByDay: GroupReferralsByDayUseCase,
    private val calculateSummary: CalculateReferralsSummaryUseCase,
    private val hasReferralToday: HasReferralTodayUseCase,
    private val moneyFormatter: MoneyFormatter,
    private val dateFormatter: DateFormatter,
    private val shareLauncher: ShareLauncher,
    private val shareMessages: ShareMessages,
    private val partnerLink: PartnerLink,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _state = MutableStateFlow(ReferralsUiState())
    val state: StateFlow<ReferralsUiState> = _state.asStateFlow()

    /**
     * A lista inteira da última leitura, sem filtro. Os filtros calculam o recorte a partir dela.
     * A missão do dia olha esta lista, e não o recorte (RN-17).
     */
    private var referrals: List<Referral> = emptyList()

    init {
        load()
    }

    /**
     * A ação do botão "Tentar novamente", que só existe no Erro.
     * Volta para Carregando e relê a fonte (RF-15). Fora do Erro, não faz nada.
     */
    fun retry() {
        if (_state.value.content == ReferralsUiState.Content.Error) load()
    }

    fun selectStatus(status: StatusFilter) {
        applyFilters(_state.value.filters.copy(status = status)) { ReferralsFilterApplied.Status(status, it) }
    }

    fun selectPeriod(period: PeriodFilter) {
        applyFilters(_state.value.filters.copy(period = period)) { ReferralsFilterApplied.Period(period, it) }
    }

    /** A ação de "Limpar filtros": volta os dois filtros ao padrão, Todos com Todo o período (RN-08). */
    fun clearFilters() {
        applyFilters(ReferralFilters.Default) { ReferralsFilterApplied.Cleared(it) }
    }

    /**
     * A ação do olho (Ocultar valores): troca entre mostrar e mascarar todos os valores em dinheiro.
     *
     * Regras:
     * - Os filtros não mudam a escolha.
     * - A tela abre com os valores visíveis (RN-16).
     */
    fun toggleValuesVisibility() {
        _state.update { it.copy(areValuesHidden = !it.areValuesHidden) }
    }

    /**
     * Compartilha o link do parceiro, com o convite do parceiro, pela folha nativa.
     * A UI chama com o [placement], o lugar do botão tocado. Esse lugar vai no evento `referral_link_shared`.
     * Funciona em qualquer estado, sem nenhuma indicação carregada (RN-22).
     */
    fun shareLink(placement: SharePlacement) {
        analytics.track(AnalyticsEvent.ReferralLinkShared(placement))
        viewModelScope.launch {
            shareLauncher.share(shareMessages.partnerInvite(partnerLink))
        }
    }

    private fun load() {
        _state.update { it.copy(content = ReferralsUiState.Content.Loading, isDailyMissionVisible = false) }
        viewModelScope.launch {
            val load = try {
                getReferrals()
            } catch (_: ReferralsUnavailableException) {
                null
            }
            if (load == null) showError() else showLoad(load)
        }
    }

    private fun showError() {
        referrals = emptyList()
        _state.update { it.copy(content = ReferralsUiState.Content.Error, isDailyMissionVisible = false) }
        analytics.track(ReferralsScreenViewed(ReferralsScreenViewed.Content.ERROR, false, 0, 0, 0))
    }

    private fun showLoad(load: ReferralsLoad) {
        referrals = load.referrals
        val filters = _state.value.filters
        val content = if (referrals.isEmpty()) ReferralsUiState.Content.Empty else contentFor(filters)
        // A missão não aparece em Sem indicações (RN-17).
        // Nos outros estados, ela olha a lista inteira, e não o recorte.
        val isDailyMissionVisible = content != ReferralsUiState.Content.Empty && !hasReferralToday(referrals)
        _state.update { it.copy(content = content, isDailyMissionVisible = isDailyMissionVisible) }
        analytics.track(
            ReferralsScreenViewed(
                content = content.eventContent(),
                dailyMissionVisible = isDailyMissionVisible,
                itemCount = load.referrals.size,
                unknownCount = load.unknownCount,
                discardedCount = load.discardedCount,
            ),
        )
    }

    /**
     * O único ponto que muda os filtros: recebe os [newFilters], calcula o recorte e registra o [event].
     * As funções de filtro públicas chamam esta função, cada uma com o seu evento.
     *
     * Regras:
     * - Sem mudança, nada é recalculado nem registrado (analytics.md).
     * - Sem lista carregada (Carregando, Erro, Sem indicações), a tela não mostra filtros, e nada muda.
     */
    private fun applyFilters(newFilters: ReferralFilters, event: (resultCount: Int) -> AnalyticsEvent) {
        val current = _state.value
        val hasFilters = current.content is ReferralsUiState.Content.Loaded || current.content == ReferralsUiState.Content.NoResults
        if (!hasFilters || newFilters == current.filters) return

        val slice = filterReferrals(referrals, newFilters)
        _state.update { it.copy(filters = newFilters, content = contentFor(slice, newFilters.status)) }
        analytics.track(event(slice.size))
    }

    private fun contentFor(filters: ReferralFilters): ReferralsUiState.Content =
        contentFor(filterReferrals(referrals, filters), filters.status)

    /**
     * Monta o conteúdo da tela a partir de um recorte já calculado.
     *
     * Regras:
     * - Um só recorte para o resumo e para os grupos (RN-11).
     * - Recorte vazio é Sem resultado (RN-21).
     */
    private fun contentFor(slice: List<Referral>, statusFilter: StatusFilter): ReferralsUiState.Content =
        if (slice.isEmpty()) {
            ReferralsUiState.Content.NoResults
        } else {
            ReferralsUiState.Content.Loaded(
                summary = calculateSummary(slice, statusFilter).toUi(),
                groups = groupReferralsByDay(slice).map { it.toUi() },
            )
        }

    private fun ReferralsSummary.toUi() = SummaryUi(status, count, moneyFormatter.format(total))

    private fun DayGroup.toUi() = DayGroupUi(
        date = date,
        dateText = dateFormatter.formatLongDate(date),
        isToday = isToday,
        items = referrals.map { it.toItemUi() },
    )

    private fun Referral.toItemUi() = ReferralItemUi(
        id = id,
        name = name,
        product = product,
        channel = channel,
        paymentMethod = paymentMethod,
        status = status,
        amountText = moneyFormatter.format(amount),
    )

    private fun ReferralsUiState.Content.eventContent(): ReferralsScreenViewed.Content = when (this) {
        is ReferralsUiState.Content.Loaded -> ReferralsScreenViewed.Content.LOADED
        ReferralsUiState.Content.NoResults -> ReferralsScreenViewed.Content.NO_RESULTS
        ReferralsUiState.Content.Empty -> ReferralsScreenViewed.Content.EMPTY
        ReferralsUiState.Content.Error -> ReferralsScreenViewed.Content.ERROR
        ReferralsUiState.Content.Loading -> error("Carregando não é a saída de uma leitura")
    }
}
