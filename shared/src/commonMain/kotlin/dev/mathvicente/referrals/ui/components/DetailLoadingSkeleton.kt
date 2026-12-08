package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.detail_loading

/**
 * O estado Carregando do detalhe (UI-002): blocos cinza no lugar do conteúdo, enquanto a indicação é buscada.
 * Serve para mostrar o formato da tela antes dos dados, sem a tela pular quando eles chegam.
 * O `ReferralDetailContent` mostra este skeleton no estado Carregando.
 *
 * Regras:
 * - Os blocos são estáticos: a tag, o valor e 4 linhas, na posição do conteúdo.
 * - Não há animação.
 * - O conjunto é um só nó para o leitor de tela. Ele anuncia "Carregando indicação" uma vez, numa live region
 *   educada (anuncia sem mover o foco). Os blocos não são lidos.
 */
@Composable
internal fun DetailLoadingSkeleton(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.detail_loading)
    val dimens = ReferralsTheme.dimens
    Column(
        verticalArrangement = Arrangement.spacedBy(dimens.space.xl),
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            }
            .padding(dimens.space.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            SkeletonBlock(width = 80.dp, height = 28.dp, shape = RoundedCornerShape(dimens.radius.chip))
            Spacer(Modifier.weight(1f))
            SkeletonBlock(width = 112.dp, height = 26.dp)
        }
        repeat(4) {
            Row(modifier = Modifier.fillMaxWidth()) {
                SkeletonBlock(width = 120.dp, height = 18.dp)
                Spacer(Modifier.weight(1f))
                SkeletonBlock(width = 96.dp, height = 18.dp)
            }
        }
    }
}
