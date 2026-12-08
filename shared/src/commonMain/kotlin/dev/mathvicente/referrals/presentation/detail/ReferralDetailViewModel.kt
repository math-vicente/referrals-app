package dev.mathvicente.referrals.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsTracker
import dev.mathvicente.referrals.domain.PartnerLink
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralCalendar
import dev.mathvicente.referrals.domain.ReferralGuidance
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.usecase.GetReferralByIdUseCase
import dev.mathvicente.referrals.presentation.format.DateFormatter
import dev.mathvicente.referrals.presentation.format.MoneyFormatter
import dev.mathvicente.referrals.presentation.share.ShareLauncher
import dev.mathvicente.referrals.presentation.share.ShareMessages
import dev.mathvicente.referrals.presentation.share.firstNameOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * O ViewModel do detalhe da indicação [id] (REQ-005). [valuesHidden] é o olho da lista (RF-34).
 * Registra `referral_detail_opened` uma vez, quando chega em Com conteúdo (CA-56).
 */
internal class ReferralDetailViewModel(
    private val id: String,
    private val valuesHidden: Boolean,
    private val getReferralById: GetReferralByIdUseCase,
    private val calendar: ReferralCalendar,
    private val moneyFormatter: MoneyFormatter,
    private val dateFormatter: DateFormatter,
    private val shareLauncher: ShareLauncher,
    private val shareMessages: ShareMessages,
    private val partnerLink: PartnerLink,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _state = MutableStateFlow<ReferralDetailUiState>(ReferralDetailUiState.Loading)
    val state: StateFlow<ReferralDetailUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Uma releitura que falha também vira Não encontrado: a UI-002 não tem estado de Erro (REQ-005).
            val referral = try {
                getReferralById(id)
            } catch (_: ReferralsUnavailableException) {
                null
            }
            if (referral == null) {
                _state.value = ReferralDetailUiState.NotFound
            } else {
                _state.value = ReferralDetailUiState.Loaded(referral.toUi(), valuesHidden)
                analytics.track(AnalyticsEvent.ReferralDetailOpened(referral.status))
            }
        }
    }

    /** "Reenviar link ao cliente": só existe quando a fase tem a ação, isto é, em Pendente (RN-19). */
    fun resendLink() {
        val loaded = _state.value as? ReferralDetailUiState.Loaded ?: return
        if (!loaded.detail.guidance.hasResendAction) return
        val firstName = firstNameOf(loaded.detail.name)
        analytics.track(AnalyticsEvent.ReferralLinkShared(SharePlacement.DETAIL))
        viewModelScope.launch {
            shareLauncher.share(shareMessages.customerReminder(firstName, partnerLink))
        }
    }

    private fun Referral.toUi(): ReferralDetailUi {
        val local = calendar.localDateTime(createdAt)
        return ReferralDetailUi(
            name = name,
            status = status,
            guidance = ReferralGuidance.of(status),
            amountText = moneyFormatter.format(amount),
            product = product,
            channel = channel,
            paymentMethod = paymentMethod,
            dateText = dateFormatter.formatShortDate(local.date),
            timeText = dateFormatter.formatShortTime(local.time),
        )
    }
}
