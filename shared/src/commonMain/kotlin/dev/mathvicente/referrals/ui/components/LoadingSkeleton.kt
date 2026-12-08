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
 * O estado Carregando da lista (RF-14): blocos cinza no lugar do resumo e dos itens, enquanto a fonte é lida.
 * Serve para mostrar o formato da tela antes dos dados, sem a tela pular quando eles chegam.
 * O `ReferralsContent` mostra este skeleton no estado Carregando.
 *
 * Regras:
 * - Os blocos são estáticos: o resumo e 3 itens, no tamanho e na posição do conteúdo.
 * - Não há animação (UI-001, Movimento).
 * - O conjunto é um só nó para o leitor de tela. Ele anuncia "Carregando indicações" uma vez, numa live region
 *   educada (anuncia sem mover o foco). Os blocos não são lidos (CA-25).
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
 * O bloco no lugar do resumo, dentro da área branca do topo. O [LoadingSkeleton] chama este bloco primeiro.
 *
 * Regras:
 * - Usa os paddings da área branca da lista.
 * - O bloco tem a estrutura do `SummaryCard`: o padding, a linha do rótulo, o espaço e a linha do valor.
 * - Cada medida vira pixel em separado, como no cartão real. Assim, o bloco tem a mesma altura do cartão,
 *   sem diferença de 1 px.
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

/**
 * O bloco no lugar do cabeçalho do dia, na área cinza da lista.
 * Usa os paddings e a altura da linha do `DayHeader`, para ocupar o mesmo espaço.
 */
@Composable
internal fun DayHeaderSkeleton() {
    val dimens = ReferralsTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ReferralsTheme.colors.background)
            .padding(start = dimens.space.xl, end = dimens.space.lg, top = dimens.space.lg, bottom = dimens.space.sm),
    ) {
        SkeletonBlock(width = 160.dp, height = lineHeight(ReferralsTheme.type.header))
    }
}

/**
 * O bloco no lugar de um item da lista, com o espaço em volta do cartão, na área cinza.
 * O [LoadingSkeleton] repete este bloco 3 vezes.
 *
 * Regras:
 * - Segue as duas colunas do `ReferralItem`: à esquerda o nome, o produto e o canal; à direita o valor e a tag
 *   (com o padding da tag), cada bloco com a altura da linha real.
 */
@Composable
internal fun ItemSkeleton() {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    val type = ReferralsTheme.type
    val body = lineHeight(type.body)
    val caption = lineHeight(type.caption)
    val tag = lineHeight(type.tag)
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
                SkeletonBlock(width = 120.dp, height = body)
                SkeletonBlock(width = 96.dp, height = caption)
                SkeletonBlock(width = 112.dp, height = caption)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(dimens.space.sm)) {
                SkeletonBlock(width = 72.dp, height = body)
                // O padding vertical da tag, aplicado como no `StatusTag`, para arredondar os pixels igual.
                Box(modifier = Modifier.padding(vertical = dimens.space.xs)) {
                    SkeletonBlock(width = 56.dp, height = tag)
                }
            }
        }
    }
}

/**
 * A altura de uma linha de texto em [style], com a fonte e a escala do aparelho.
 * Os blocos usam esta altura para ter o tamanho do texto real, inclusive com fonte grande.
 */
@Composable
private fun lineHeight(style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(style, density, measurer) {
        with(density) { measurer.measure(text = "", style = style).size.height.toDp() }
    }
}

/**
 * Um bloco cinza estático do skeleton, comum às duas telas.
 * Passe a [width] e a [height] do texto que o bloco substitui. Sem [width], ocupa a largura toda.
 */
@Composable
internal fun SkeletonBlock(width: Dp?, height: Dp, shape: RoundedCornerShape = RoundedCornerShape(4.dp)) {
    val size = if (width == null) Modifier.fillMaxWidth() else Modifier.width(width)
    Box(modifier = size.height(height).background(ReferralsTheme.colors.skeleton, shape))
}

/** Quantos itens o skeleton mostra: o skeleton mostra o resumo e 3 itens (RF-14). */
private const val SKELETON_ITEMS = 3
