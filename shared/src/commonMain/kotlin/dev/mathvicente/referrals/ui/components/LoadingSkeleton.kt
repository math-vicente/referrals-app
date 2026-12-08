package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.loading

/**
 * O Carregando (RF-14): blocos estáticos do resumo e de 3 itens, no tamanho e na posição do conteúdo.
 * Não há animação (UI-001, Movimento). O conjunto é um só nó, que anuncia "Carregando indicações" uma vez;
 * os blocos não são lidos (CA-25).
 */
@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.loading)
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(colors.surface).padding(dimens.space.lg)) {
            SkeletonBlock(width = null, height = SUMMARY_HEIGHT, shape = RoundedCornerShape(dimens.radius.card))
        }
        Column(modifier = Modifier.fillMaxWidth().background(colors.background)) {
            Box(modifier = Modifier.padding(start = dimens.space.lg, top = dimens.space.lg, bottom = dimens.space.sm)) {
                SkeletonBlock(width = 160.dp, height = 16.dp)
            }
            repeat(3) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimens.space.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.space.lg, vertical = dimens.space.xs)
                        .background(colors.surface, RoundedCornerShape(dimens.radius.card))
                        .padding(dimens.space.lg),
                ) {
                    Box(modifier = Modifier.size(40.dp).background(colors.skeleton, CircleShape))
                    Column(verticalArrangement = Arrangement.spacedBy(dimens.space.sm), modifier = Modifier.weight(1f)) {
                        Row {
                            SkeletonBlock(width = 120.dp, height = 18.dp)
                            Spacer(Modifier.weight(1f))
                            SkeletonBlock(width = 72.dp, height = 18.dp)
                        }
                        SkeletonBlock(width = 96.dp, height = 14.dp)
                        SkeletonBlock(width = 112.dp, height = 14.dp)
                    }
                }
            }
        }
    }
}

/** Um bloco estático do skeleton, comum às duas telas. Sem [width], ocupa a largura toda. */
@Composable
internal fun SkeletonBlock(width: Dp?, height: Dp, shape: RoundedCornerShape = RoundedCornerShape(4.dp)) {
    val size = if (width == null) Modifier.fillMaxWidth() else Modifier.width(width)
    Box(modifier = size.height(height).background(ReferralsTheme.colors.skeleton, shape))
}

private val SUMMARY_HEIGHT = 88.dp
