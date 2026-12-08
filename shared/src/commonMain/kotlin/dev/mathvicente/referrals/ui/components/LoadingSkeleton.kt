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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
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
internal fun LoadingSkeleton(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.loading)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        SummarySkeleton()
        DayHeaderSkeleton()
        repeat(SKELETON_ITEMS) { ItemSkeleton() }
    }
}

/**
 * A área branca com o bloco do resumo, nos paddings da área branca da lista. O bloco tem a estrutura do
 * `SummaryCard`: o padding, a linha do rótulo, o espaço e a linha do valor. Cada medida vira pixel em separado,
 * como no cartão real.
 */
@Composable
internal fun SummarySkeleton() {
    val dimens = ReferralsTheme.dimens
    val type = ReferralsTheme.type
    val caption = lineHeight(type.caption)
    val amount = lineHeight(type.amount)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ReferralsTheme.colors.surface)
            .padding(start = dimens.space.lg, end = dimens.space.lg, top = dimens.space.sm, bottom = dimens.space.lg),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimens.space.xs),
            modifier = Modifier
                .fillMaxWidth()
                .background(ReferralsTheme.colors.skeleton, RoundedCornerShape(dimens.radius.card))
                .padding(dimens.space.lg),
        ) {
            Spacer(Modifier.height(caption))
            Spacer(Modifier.height(amount))
        }
    }
}

/** O bloco do cabeçalho do dia, na área cinza, nos paddings e na altura da linha do `DayHeader`. */
@Composable
internal fun DayHeaderSkeleton() {
    val dimens = ReferralsTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ReferralsTheme.colors.background)
            .padding(start = dimens.space.lg, end = dimens.space.lg, top = dimens.space.lg, bottom = dimens.space.sm),
    ) {
        SkeletonBlock(width = 160.dp, height = lineHeight(ReferralsTheme.type.header))
    }
}

/**
 * Um item, com o espaço em volta do cartão, na área cinza. As 3 linhas têm a altura das linhas do `ReferralItem`:
 * o nome e o valor, o produto e a tag (com o padding da tag) e o canal.
 */
@Composable
internal fun ItemSkeleton() {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    val type = ReferralsTheme.type
    val body = lineHeight(type.body)
    val caption = lineHeight(type.caption)
    Box(modifier = Modifier.fillMaxWidth().background(colors.background)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.space.md),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.space.lg, vertical = dimens.space.xs)
                .background(colors.surface, RoundedCornerShape(dimens.radius.card))
                .padding(dimens.space.lg),
        ) {
            Box(modifier = Modifier.size(40.dp).background(colors.skeleton, CircleShape))
            Column(verticalArrangement = Arrangement.spacedBy(dimens.space.xs), modifier = Modifier.weight(1f)) {
                Row {
                    SkeletonBlock(width = 120.dp, height = body)
                    Spacer(Modifier.weight(1f))
                    SkeletonBlock(width = 72.dp, height = body)
                }
                // O padding vertical da tag, aplicado como no `StatusTag`, para arredondar os pixels igual.
                Box(modifier = Modifier.padding(vertical = dimens.space.xs)) {
                    SkeletonBlock(width = 96.dp, height = caption)
                }
                SkeletonBlock(width = 112.dp, height = caption)
            }
        }
    }
}

/** A altura de uma linha de texto em [style], com a fonte e a escala do aparelho. */
@Composable
private fun lineHeight(style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(style, density, measurer) {
        with(density) { measurer.measure(text = "", style = style).size.height.toDp() }
    }
}

/** Um bloco estático do skeleton, comum às duas telas. Sem [width], ocupa a largura toda. */
@Composable
internal fun SkeletonBlock(width: Dp?, height: Dp, shape: RoundedCornerShape = RoundedCornerShape(4.dp)) {
    val size = if (width == null) Modifier.fillMaxWidth() else Modifier.width(width)
    Box(modifier = size.height(height).background(ReferralsTheme.colors.skeleton, shape))
}

/** O skeleton mostra o resumo e 3 itens (RF-14). */
private const val SKELETON_ITEMS = 3
