package com.smarthome.hume.feature.energy

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.model.EnergyUiState
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.MarqueeText
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlinx.coroutines.launch

/**
 * Thẻ gợi ý tiết kiệm điện — port iOS `InsightsCard` (EnergyConsumeTab+Cards.swift).
 *
 * - Style đúng M3ECard như thẻ gợi ý trang Home (mục 17):
 *   bo 28dp, padding 16dp, nền tertiaryContainer.
 * - Mỗi thẻ hỗ trợ NHIỀU nút action (mục 15): nút chính bên phải (kiểu Home),
 *   nút phụ dạng chip nhỏ dưới dòng mô tả.
 * - Chiều cao co giãn theo nội dung (mục 18): HorizontalPager tự đo theo page,
 *   không fix cứng chiều cao.
 */
@Composable
fun EnergyInsightsCard(
    state: EnergyUiState,
    onInsightAction: (InsightAction) -> Unit,
    risePlayed: MutableSet<String>,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    // Rule-based, thuần túy — tính lại khi state đổi (rẻ, không cần cache phức tạp).
    val insights = remember(state) { EnergyInsightsManager.generateInsights(state) }
    val pagerState = rememberPagerState(pageCount = { insights.size })

    M3ECard(
        modifier = modifier.riseOnce("cons-insights", 400, risePlayed),
        shape = RoundedCornerShape(M3ETokens.Corner.Card),
        // (2026-11-18) Cat them sau title 13pt: padding 16 -> 12dp (-8dp).
        // Detail 2 dong + chip danh muc lam the cao hon iOS 14,8dp (iOS
        // InsightsCard khung co dinh 68, detail 1 dong); cat padding ve
        // bang SuggestCard Home (12dp) + lineHeight detail ve tu nhien
        // 17,1 ben duoi de xuong sat iOS (+1,0dp). Khong cat chip/nut phu
        // (tinh nang muc 15, chi hien o insight solarSurplus).
        contentPadding = M3ETokens.Spacing.Md,
        containerColor = cs.tertiaryContainer,
    ) {
        Column {
            if (insights.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = M3ETokens.Spacing.Sm),
                ) {
                    MsIcon(
                        Ms.check, null,
                        tint = LocalHumeExtraColors.current.success,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(M3ETokens.Spacing.Sm))
                    Text(
                        "Mọi thứ đang tối ưu!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ),
                        color = cs.onTertiaryContainer,
                    )
                }
            } else {
                // Pager cao động theo nội dung từng gợi ý (không fix height).
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    val insight = insights[page]
                    InsightRow(
                        insight = insight,
                        onAction = onInsightAction,
                    )
                }
                if (insights.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = M3ETokens.Spacing.Sm),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        insights.forEachIndexed { i, _ ->
                            val selected = i == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(if (selected) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) cs.onTertiaryContainer
                                        else cs.onTertiaryContainer.copy(alpha = M3ETokens.Alpha.TertiaryText),
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(i) }
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightRow(
    insight: EnergyInsight,
    onAction: (InsightAction) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val sevColor = when (insight.severity) {
        InsightSeverity.Tip -> LocalHumeExtraColors.current.success
        InsightSeverity.Warning -> cs.error
        InsightSeverity.Info -> cs.primary
    }
    // Nút chính (kiểu Home) + các nút phụ
    val primary = insight.actions.firstOrNull { it.isPrimary } ?: insight.actions.firstOrNull()
    val secondary = insight.actions.filter { it != primary }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 2.dp),
    ) {
        // Icon box 40dp, màu theo severity, nền 12% (giống iOS)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(M3ETokens.Corner.XSmall))
                .background(sevColor.copy(alpha = 0.22f)), // disc tonal ro tren the tertiaryContainer
        ) {
            MsIcon(
                insight.glyph.ifBlank { Ms.auto_awesome }, null,
                tint = sevColor,
                modifier = Modifier.size(20.dp), // disc 40 -> glyph 20
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = M3ETokens.Spacing.CardGap),
        ) {
            // Chip nhóm: Cảnh báo / Tiết kiệm / Thông tin — rõ mục đích gợi ý.
            Text(
                insight.categoryLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    lineHeight = M3ETokens.Text.Caption.lineHeight,
                ),
                color = sevColor,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(sevColor.copy(alpha = M3ETokens.Alpha.SeverityBg))
                    .padding(horizontal = M3ETokens.Spacing.Sm, vertical = 2.dp),
            )
            Spacer(Modifier.height(M3ETokens.Spacing.Xs))
            // Tiêu đề = tên thiết bị cụ thể; chạy marquee khi tràn thay vì cắt "...".
            // Title 17pt theo lenh user 18/11 (token CardTitle; iOS
            // InsightsCard dung titleMedium 16pt). MarqueeText bo lineHeight
            // nen line that = tu nhien ~20,7.
            MarqueeText(
                text = insight.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = M3ETokens.Text.CardTitle.fontSize,
                    lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                ),
                color = cs.onTertiaryContainer,
            )
            val detail = buildString {
                append(insight.detail)
                if (insight.saving != null) append(" ${insight.saving}")
            }
            Text(
                detail,
                // (2026-11-18) lineHeight tu nhien 17,1 (= 14 x 1,219, nhu
                // iOS bodyMedium) thay vi M3 mac dinh 20 (-2,9dp/dong,
                // -5,8dp khi detail 2 dong — truong hop thuong gap vi cot
                // giua chi ~178dp). Giu maxLines=2 de khong cat mat cau
                // tiet kiem nhu iOS (iOS lineLimit 1).
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                color = cs.onTertiaryContainer.copy(alpha = M3ETokens.Alpha.SecondaryText),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
            // Các nút phụ: chip nhỏ dưới mô tả (mục 15)
            if (secondary.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Sm),
                    modifier = Modifier.padding(top = M3ETokens.Spacing.Sm),
                ) {
                    secondary.forEach { act ->
                        InsightSecondaryChip(act = act) {
                            haptic()
                            onAction(act)
                        }
                    }
                }
            }
        }
        if (primary != null) {
            Spacer(Modifier.width(M3ETokens.Spacing.Md))
            InsightPrimaryButton(act = primary) {
                haptic()
                onAction(primary)
            }
        }
    }
}

/** Nút chính kiểu Home: nền onTertiaryContainer, bo 14dp. */
@Composable
private fun InsightPrimaryButton(
    act: InsightAction,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .pressMorph(
                pressedScale = 0.9f,
                onClick = onClick,
            )
            .clip(RoundedCornerShape(M3ETokens.Corner.Small))
            .background(cs.onTertiaryContainer)
            .padding(
                horizontal = M3ETokens.Spacing.Lg,
                vertical = M3ETokens.Spacing.CardGap,
            ),
    ) {
        Text(
            act.label,
            style = MaterialTheme.typography.labelLarge.copy(
                lineHeight = M3ETokens.Text.ButtonText.lineHeight,
            ),
            color = cs.tertiaryContainer,
            maxLines = 1,
        )
    }
}

/** Nút phụ: chip tonal nhỏ. */
@Composable
private fun InsightSecondaryChip(
    act: InsightAction,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressMorph(pressedScale = 0.92f, onClick = onClick)
            .clip(RoundedCornerShape(M3ETokens.Corner.Small))
            .background(cs.onTertiaryContainer.copy(alpha = M3ETokens.Alpha.SeverityBg))
            .padding(
                horizontal = M3ETokens.Spacing.Md,
                vertical = M3ETokens.Spacing.Sm,
            ),
    ) {
        if (act.glyph.isNotBlank()) {
            MsIcon(
                act.glyph, null,
                tint = cs.onTertiaryContainer,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            act.label,
            style = MaterialTheme.typography.labelMedium.copy(
                lineHeight = M3ETokens.Text.ButtonTextSmall.lineHeight,
            ),
            color = cs.onTertiaryContainer,
            maxLines = 1,
        )
    }
}
