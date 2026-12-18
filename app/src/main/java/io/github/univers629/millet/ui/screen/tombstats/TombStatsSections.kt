package io.github.univers629.millet.ui.screen.tombstats

import io.github.univers629.millet.ui.util.txt
import io.github.univers629.millet.ui.component.ProgressiveDialogLayout
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.basic.InputField
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.ui.unit.IntSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.univers629.millet.R
import io.github.univers629.millet.core.StatsEventKind
import io.github.univers629.millet.core.StatsTimeBucket
import io.github.univers629.millet.core.StatsWindow
import io.github.univers629.millet.core.WakeCategory
import io.github.univers629.millet.ui.component.StatsAppIcon
import io.github.univers629.millet.ui.component.StatusTagMiuix
import io.github.univers629.millet.ui.component.WarningCard
import io.github.univers629.millet.ui.component.WarningLevel
import io.github.univers629.millet.ui.model.TombSection
import io.github.univers629.millet.ui.model.AppFreezeStats
import io.github.univers629.millet.ui.model.DozeSessionUiModel
import io.github.univers629.millet.ui.model.DozeSummaryUiModel
import io.github.univers629.millet.ui.model.FreezeStatsSnapshot
import io.github.univers629.millet.ui.model.RankMode
import io.github.univers629.millet.ui.model.StatsRecentEvent
import io.github.univers629.millet.ui.model.allSessionsBackfilled
import io.github.univers629.millet.ui.model.originLabel
import io.github.univers629.millet.ui.model.summaryLabel
import io.github.univers629.millet.ui.theme.isInDarkTheme
import io.github.univers629.millet.ui.util.AppIconCache
import io.github.univers629.millet.ui.util.CardClickLock
import io.github.univers629.millet.ui.util.LocalCardClickLock
import io.github.univers629.millet.ui.util.LazySheetMount
import io.github.univers629.millet.ui.util.PopupBackdropHolder
import io.github.univers629.millet.ui.util.SheetHeaderIconButton
import io.github.univers629.millet.ui.util.rememberSheetProgressiveBlur
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.QuietMode
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 排行搜索收放的统一曲线：搜索行高度、输入框宽度与下方排行卡片的内容高度都走同一个 spring，
 * 收尾时不会出现两条曲线相撞的顿挫。
 */
private val RankSearchSizeSpec: SpringSpec<IntSize> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = IntSize.VisibilityThreshold,
)

/** 搜索收放进度（0 = 收起，1 = 展开）的动画曲线，与 [RankSearchSizeSpec] 同参。 */
private val RankSearchProgressSpec: SpringSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

/** 搜索行（Miuix InputField）的固有高度，行高按进度比例裁切。 */
private val RankSearchFieldHeight = 45.dp

/** 搜索行与上方 Tab 栏、下方排行卡片之间的统一间距。 */
private val RankSearchRowSpacing = 10.dp

/** 搜索行连同它与下方卡片的间距：一起随进度收起，收起结束不会留下空隙。 */
private val RankSearchRowTotalHeight = RankSearchFieldHeight + RankSearchRowSpacing

/** 低于这个进度就当作完全收起：剩余高度不足 0.1dp，直接移出组合。 */
internal const val RankSearchRowEpsilon = 0.002f

/**
 * 搜索行的高度 / 宽度比例。progress 归零（含动画尾部的极小值）时严格返回 0，
 * 保证收起完成后这一行既不占位也不绘制。
 */
internal fun rankSearchRowFraction(progress: Float): Float = when {
    progress.isNaN() || progress <= RankSearchRowEpsilon -> 0f
    progress >= 1f -> 1f
    else -> progress
}

/**
 * 搜索行的整行透明度：前 [RankSearchFadeInFraction] 段完成淡入。
 *
 * 只裁高度的话，收起尾部会留下一条被裁白的输入框顶边（InputField 的 capsule 背景），
 * 看起来就是「闪一条白边」；按同一进度淡出后，行高只剩几 px 时已经完全透明。
 */
internal fun rankSearchRowAlpha(progress: Float): Float =
    (rankSearchRowFraction(progress) / RankSearchFadeInFraction).coerceIn(0f, 1f)

/** 搜索行淡入淡出所占的进度区间。 */
internal const val RankSearchFadeInFraction = 0.35f

/** 搜索行的占位高度（含它与下方卡片的间距）；收起完成后严格为 0，这一行不占位。 */
internal fun rankSearchRowHeight(progress: Float): Dp =
    RankSearchRowTotalHeight * rankSearchRowFraction(progress)

/** 排行模式 Tab 栏的几何参数。 */
private val RankTabHeight = 42.dp
private val RankTabPadding = 3.dp
private val RankTabGap = 3.dp
private val RankTabCornerRadius = 12.dp
private val RankTabIndicatorCornerRadius = 10.dp

/** 排行榜 Tab 指示器的滑动曲线：轻微回弹的 spring，切换干脆但不生硬。 */
private val RankTabIndicatorSpec = spring<Dp>(dampingRatio = 0.78f, stiffness = 420f)

/** 排行榜 Tab 的按压反馈曲线。 */
private val RankTabPressSpec = spring<Float>(dampingRatio = 0.55f, stiffness = 900f)

private fun WakeCategory.displayColor(): Color = when (this) {
    WakeCategory.USER_OPEN -> Color(0xFF4D94FF)
    WakeCategory.NETWORK -> Color(0xFFFF9F0A)
    WakeCategory.BINDER -> Color(0xFFBF5AF2)
    WakeCategory.BROADCAST -> Color(0xFF5AC8FA)
    WakeCategory.SCREEN_ON -> Color(0xFFFFD60A)
    WakeCategory.CHARGING -> Color(0xFF30D158)
    WakeCategory.OTHER -> Color(0xFF98989D)
    WakeCategory.MODULE_OPERATION -> Color(0xFF64D2FF)
    WakeCategory.LAUNCH_MODE -> Color(0xFFFFB86C)
    WakeCategory.ALARM -> Color(0xFFFF6961)
    WakeCategory.SERVICE -> Color(0xFF34C7B8)
}

private fun screenOffAccentColor(): Color = Color(0xFF7D7AFF)

private fun statsSuccessColor(): Color = Color(0xFF30D158)

private fun statsProtectColor(): Color = Color(0xFF5AC8FA)

private fun statsWarningTextColor(): Color = Color(0xFFFF9F0A)

/** 统计主体：概览 → 息屏 → 原因 → 时段 → 拦截 → 排行 → 最近动态 → 页脚 */
internal fun LazyListScope.statsContent(
    snap: FreezeStatsSnapshot,
    visibleSections: Set<String> = TombSection.allIds,
    rankModeIndex: Int,
    onRankModeChange: (Int) -> Unit,
    onOpenDetail: (AppFreezeStats) -> Unit,
) {
    item(key = "summary_grid") {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    title = stringResource(R.string.stats_tile_freezes),
                    value = formatCount(snap.freezeCount),
                    unit = pluralStringResource(R.plurals.stats_unit_times, snap.freezeCount),
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    title = stringResource(R.string.stats_tile_background_wakes),
                    value = formatCount(snap.backgroundWakeCount),
                    unit = pluralStringResource(R.plurals.stats_unit_times, snap.backgroundWakeCount),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    title = stringResource(R.string.stats_tile_intercepted_wakes),
                    value = formatCount(snap.interceptCount),
                    unit = pluralStringResource(R.plurals.stats_unit_times, snap.interceptCount),
                    modifier = Modifier.weight(1f),
                    accent = true,
                )
                val backgroundWakeAppCount = snap.apps.asSequence()
                    .filter { it.backgroundWakeCount > 0 }
                    .map { it.uid }
                    .distinct()
                    .count()
                StatTile(
                    title = stringResource(R.string.stats_tile_background_wake_apps),
                    value = formatCount(backgroundWakeAppCount),
                    unit = pluralStringResource(R.plurals.stats_unit_apps, backgroundWakeAppCount),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    item(key = "screen_off_banner") {
        ScreenOffBanner(snap)
    }

    if ("native_records" in visibleSections) item(key = "native_records") {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            insideMargin = PaddingValues(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.stats_system_records),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        R.string.stats_freeze_thaw_counts,
                        formatCount(snap.freezeCount),
                        formatCount(snap.totalWakeCount),
                    ),
                    fontSize = 13.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }

    if ("wake_reasons" in visibleSections) item(key = "wake_reasons") {
        SmallTitle(text = stringResource(R.string.stats_thaw_records_by_reason))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            insideMargin = PaddingValues(16.dp),
        ) {
            WakeReasonSection(snap.wakeByCategory)
        }
    }

    if (snap.buckets.isNotEmpty() && "time_distribution" in visibleSections) {
        item(key = "time_distribution") {
            SmallTitle(
                text = stringResource(
                    if (snap.window == StatsWindow.TODAY) R.string.stats_thaw_records_hourly else R.string.stats_thaw_records_daily,
                ),
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                insideMargin = PaddingValues(16.dp),
            ) {
                TimeDistributionSection(
                    window = snap.window,
                    buckets = snap.buckets,
                )
            }
        }
    }

    if ("doze" in visibleSections) item(key = "doze_attribution") {
        DozeAttributionCard(
            summary = snap.dozeSummary,
            apps = snap.apps,
            onOpenDetail = onOpenDetail,
        )
    }

    if ("intervention" in visibleSections) item(key = "interventions") {
        SmallTitle(text = stringResource(R.string.stats_section_intervention))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            insideMargin = PaddingValues(16.dp),
        ) {
            InterventionSection(snap)
        }
    }

    if ("rank" in visibleSections) item(key = "app_ranking") {
        AppRankSection(
            apps = snap.apps,
            modeIndex = rankModeIndex,
            onModeIndexChange = onRankModeChange,
            onOpenDetail = onOpenDetail,
        )
    }

    if (snap.recent.isNotEmpty() && "recent" in visibleSections) {
        item(key = "recent_events") {
            RecentEventsSection(
                events = snap.recent,
                apps = snap.apps,
                onOpenDetail = onOpenDetail,
            )
        }
    }

    item(key = "footer") {
        StatsFooter(snap)
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    Card(
        modifier = modifier.height(IntrinsicSize.Min),
        insideMargin = PaddingValues(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = value,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (accent) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = unit,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun ScreenOffBanner(snap: FreezeStatsSnapshot) {
    val count = snap.screenOffWakeCount
    val interval = if (count > 0 && snap.screenOffMillis > 0) snap.screenOffMillis / count else 0L
    val accent = screenOffAccentColor()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.QuietMode),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = pluralStringResource(R.plurals.stats_screen_off_records, count, formatCount(count)),
                    style = rememberStatsHeadlineStyle(),
                )
                Text(
                    text = when {
                        count == 0 -> stringResource(R.string.stats_screen_off_none)
                        interval > 0 -> stringResource(R.string.stats_screen_off_interval, formatInterval(interval))
                        else -> stringResource(R.string.stats_screen_off_note)
                    },
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

@Composable
private fun DozeAttributionCard(
    summary: DozeSummaryUiModel,
    apps: List<AppFreezeStats>,
    onOpenDetail: (AppFreezeStats) -> Unit,
) {
    val appsByUid = remember(apps) { apps.associateBy { it.uid } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        insideMargin = PaddingValues(16.dp),
    ) {
        if (summary.sessionCount == 0) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.stats_doze_empty_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.stats_doze_empty_summary),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
            return@Card
        }

        val dropPerHourText = when {
            summary.unpluggedDurationMillis >= 180_000L -> {
                val hours = summary.unpluggedDurationMillis / 3_600_000f
                "%.1f%%/h".format(Locale.ROOT, summary.netBatteryDropPct / hours)
            }
            summary.unpluggedDurationMillis > 0L -> stringResource(R.string.stats_doze_drop_under_3min)
            summary.recentSessions.any { it.chargedDuringSession } -> stringResource(R.string.stats_doze_drop_charging)
            else -> stringResource(R.string.stats_doze_drop_pending)
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.surfaceContainerHighest)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(stringResource(R.string.stats_doze_duration), fontSize = 12.sp, color = colorScheme.onSurfaceVariantSummary)
                    Text(
                        text = formatDuration(summary.totalDurationMillis),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.stats_doze_sessions_maintenance, summary.sessionCount, summary.maintenanceCount),
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.surfaceContainerHighest)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(stringResource(R.string.stats_doze_net_drop), fontSize = 12.sp, color = colorScheme.onSurfaceVariantSummary)
                    Text(
                        text = dropPerHourText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = if (summary.cpuSource == io.github.univers629.millet.core.CpuStatSource.NONE) {
                            stringResource(R.string.stats_doze_source_history)
                        } else {
                            stringResource(R.string.stats_doze_source, txt(summary.cpuSource.label))
                        },
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (summary.allSessionsBackfilled()) {
                Text(
                    text = stringResource(R.string.stats_doze_all_backfilled),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }

            if (summary.apps.isNotEmpty()) {
                val topApps = summary.apps.take(5)
                val maxCpu = topApps.maxOfOrNull { it.cpuMillis }?.coerceAtLeast(1L) ?: 1L
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.stats_doze_top_cpu, topApps.size),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariantSummary,
                    )
                    topApps.forEach { app ->
                        val matched = appsByUid[app.uid]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .then(if (matched != null) Modifier.clickable { onOpenDetail(matched) } else Modifier)
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatsAppIcon(
                                iconSource = app.iconSource,
                                members = app.members,
                                label = app.label,
                                modifier = Modifier.padding(end = 10.dp).size(30.dp),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = txt(app.label),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "%.1fs".format(Locale.ROOT, app.cpuMillis / 1000f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colorScheme.onSurface,
                                    )
                                }
                                ProgressLine(
                                    fraction = (app.cpuMillis.toFloat() / maxCpu).coerceIn(0.05f, 1f),
                                    color = screenOffAccentColor(),
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = if (summary.cpuSource == io.github.univers629.millet.core.CpuStatSource.NONE) {
                        stringResource(R.string.stats_doze_no_cpu_history)
                    } else {
                        stringResource(R.string.stats_doze_no_cpu_delta)
                    },
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }

            if (summary.recentSessions.isNotEmpty()) {
                DozeRecentSessionsSection(summary.recentSessions)
            }
        }
    }
}

/**
 * 深睡归因「最近待机分段」折叠区。
 *
 * 与设置页 [io.github.univers629.millet.ui.component.FoldablePreferenceSection] 保持同一套展开模型：
 * 1. 独立子组合收敛展开态与箭头旋转，避免点击与动画帧触发外层指标卡和 Top 应用图标重组；
 * 2. 折叠容器不设父级 `spacedBy`，将顶部间距放入 [AnimatedVisibility] 内部随高度平滑插值，
 *    消除首尾帧跳变；
 * 3. 使用与折叠卡片一致的无回弹 spring + 淡入淡出，并接入 [LocalCardClickLock] 防止动画中途连点抖动。
 */
@Composable
private fun DozeRecentSessionsSection(sessions: List<DozeSessionUiModel>) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val clickLock = LocalCardClickLock.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "dozeSessionArrow",
    )
    // 时长单位与会话摘要随语言变化，在组合内现算（最多 6 行，开销可忽略）。
    val rows = sessions.take(6).map { s ->
        "${formatClock(s.startMillis)}–${formatClock(s.endMillis)} · ${formatDuration(s.durationMillis)}" to txt(s.summaryLabel())
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                ) {
                    if (clickLock.tryAcquire(CardClickLock.ExpandWindowMillis)) {
                        expanded = !expanded
                    }
                }
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.stats_doze_recent_sessions, sessions.size),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.primary,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                contentDescription = stringResource(R.string.stats_doze_recent_sessions_desc),
                tint = colorScheme.onSurfaceVariantSummary,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = arrowRotation },
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow, IntSize.VisibilityThreshold),
                expandFrom = Alignment.Top,
            ) + fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
            exit = shrinkVertically(
                animationSpec = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium, IntSize.VisibilityThreshold),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(spring(stiffness = Spring.StiffnessMedium)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rows.forEach { (timeRange, summaryText) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = timeRange,
                            fontSize = 12.sp,
                            color = colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = summaryText,
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WakeReasonSection(wake: Map<WakeCategory, Int>) {
    val total = wake.values.sum()
    val safeTotal = total.coerceAtLeast(1)
    val bgCount = remember(wake) { wake.entries.sumOf { if (it.key.isBackground) it.value else 0 } }
    val userCount = wake[WakeCategory.USER_OPEN] ?: 0
    val launchCount = wake[WakeCategory.LAUNCH_MODE] ?: 0
    val moduleCount = wake[WakeCategory.MODULE_OPERATION] ?: 0
    val passiveCount = launchCount + moduleCount
    // 排序只跟入参有关，缓存下来避免每次重组都重排。
    val ordered = remember(wake) { wake.entries.filter { it.value > 0 }.sortedByDescending { it.value } }
    // displayColor() 是 @Composable，不能塞进 remember 里，只能每次重组现算。
    val segments = ordered.map { it.key.displayColor() to it.value.toFloat() }
    // 进度条整段只播一次生长动画：700ms 后新进入组合的行直接显示满值，
    // 否则滚动中每行都重播 550ms 补间，叠加起来就是下滑掉帧。
    var animateBars by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(700)
        animateBars = false
    }

    Column(Modifier.fillMaxWidth()) {
        if (total > 0) {
            // 两行排布：摘要与「解冻记录」不再各占一半争宽，16sp 也不会折行。
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = pluralStringResource(R.plurals.stats_thaw_records_count, total, formatCount(total)),
                    style = rememberStatsHeadlineStyle(),
                )
                Spacer(Modifier.height(4.dp))
                val wakeSummary = stringResource(R.string.stats_wake_summary, formatCount(bgCount), formatCount(userCount))
                val passiveLabel = when {
                    launchCount > 0 && moduleCount > 0 -> stringResource(R.string.stats_passive_launch_module)
                    moduleCount > 0 -> stringResource(R.string.stats_wake_module_operation)
                    else -> stringResource(R.string.stats_passive_launch)
                }
                val passiveText = formatCount(passiveCount)
                Text(
                    text = buildString {
                        append(wakeSummary)
                        if (passiveCount > 0) {
                            append(" · $passiveLabel $passiveText")
                        }
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
            Spacer(Modifier.height(10.dp))
        }
        SegmentedBar(
            segments = segments,
            animateOnEnter = animateBars,
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        )
        Spacer(Modifier.height(14.dp))
        ordered.forEach { (cat, n) ->
            val pct = n * 100f / safeTotal
            val pctText = if (pct < 1f) "<1%" else "${"%.0f".format(Locale.ROOT, pct)}%"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(cat.displayColor()),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = txt(cat.label),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatCount(n),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = pctText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    color = colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.width(42.dp),
                )
            }
        }
        if (ordered.isEmpty()) {
            Text(stringResource(R.string.stats_no_thaw_records), fontSize = 13.sp, color = colorScheme.onSurfaceVariantSummary)
        }
    }
}

@Composable
private fun TimeDistributionSection(
    window: StatsWindow,
    buckets: List<StatsTimeBucket>,
) {
    var selected by remember(window) { mutableIntStateOf(-1) }
    val onColor = colorScheme.primary
    val offColor = screenOffAccentColor()
    // 峰值与峰值下标只跟分桶数据有关，缓存起来避免每次重组都重算一遍。
    val maxTotal = remember(buckets) { buckets.maxOfOrNull { it.total } ?: 0 }
    val peakIndex = remember(buckets, maxTotal) {
        if (maxTotal > 0) buckets.indices.maxByOrNull { buckets[it].total } ?: -1 else -1
    }
    val showIndex = if (selected in buckets.indices) selected else peakIndex

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.weight(1f)) {
                if (showIndex >= 0) {
                    val b = buckets[showIndex]
                    val bucketName = if (buckets.size == 24) {
                        stringResource(R.string.stats_bucket_hour, b.label)
                    } else {
                        bucketLabel(b.label)
                    }
                    val head = stringResource(
                        if (selected in buckets.indices) R.string.stats_bucket_selected else R.string.stats_bucket_peak,
                        bucketName,
                    )
                    val totalText = pluralStringResource(R.plurals.stats_bucket_total, b.total, formatCount(b.total))
                    Text(
                        text = "$head  $totalText",
                        style = rememberStatsHeadlineStyle(),
                    )
                    Text(
                        text = stringResource(R.string.stats_bucket_on_off, formatCount(b.screenOnWakes), formatCount(b.screenOffWakes)),
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.stats_bucket_no_peak),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariantSummary,
                    )
                    Text(
                        text = stringResource(R.string.stats_bucket_hint),
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
            if (maxTotal > 0) {
                Text(
                    text = stringResource(R.string.stats_bucket_peak_value, formatCount(maxTotal)),
                    fontSize = 11.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        StackedBarChart(
            window = window,
            buckets = buckets,
            selectedIndex = selected,
            onSelect = { selected = if (selected == it) -1 else it },
            onColor = onColor,
            offColor = offColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
        )
        Spacer(Modifier.height(6.dp))
        if (buckets.size == 24) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                listOf("00", "06", "12", "18", "23").forEach { h ->
                    Text(
                        text = h,
                        fontSize = 10.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        } else {
            Row(Modifier.fillMaxWidth()) {
                buckets.forEach { b ->
                    Text(
                        text = bucketLabel(b.label),
                        fontSize = 10.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendDot(onColor, stringResource(R.string.stats_wake_screen_on))
            Spacer(Modifier.width(16.dp))
            LegendDot(offColor, stringResource(R.string.stats_screen_off))
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, color = colorScheme.onSurfaceVariantSummary)
    }
}

@Composable
private fun InterventionSection(snap: FreezeStatsSnapshot) {
    val rules = snap.interceptByRule.entries.filter { it.value > 0 }.sortedByDescending { it.value }
    val maxRule = rules.maxOfOrNull { it.value }?.coerceAtLeast(1) ?: 1
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (rules.isEmpty()) {
            Text(stringResource(R.string.stats_no_intercepts), fontSize = 13.sp, color = colorScheme.onSurfaceVariantSummary)
        } else {
            rules.forEach { (rule, n) ->
                Column {
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            txt(rule.label),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatCount(n), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                    }
                    Spacer(Modifier.height(4.dp))
                    ProgressLine(fraction = n.toFloat() / maxRule, color = colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniMetric(stringResource(R.string.stats_event_protect), snap.protectedCount, Modifier.weight(1f))
            MiniMetric(stringResource(R.string.stats_event_kill_blocked), snap.killBlockedCount, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniMetric(
    label: String,
    value: Int?,
    modifier: Modifier = Modifier,
    containerColor: Color = colorScheme.surfaceContainerHighest,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(label, fontSize = 12.sp, color = colorScheme.onSurfaceVariantSummary)
        Text(value?.let { formatCount(it) } ?: "—", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = colorScheme.onSurface)
    }
}

private const val RANK_HEAD_COUNT = 10
private const val RANK_ICON_PREWARM_LIMIT = 24

@Composable
private fun AppRankSection(
    apps: List<AppFreezeStats>,
    modeIndex: Int,
    onModeIndexChange: (Int) -> Unit,
    onOpenDetail: (AppFreezeStats) -> Unit,
) {
    var searchVisible by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var hideSystemApps by rememberSaveable { mutableStateOf(false) }
    val mode = RankMode.entries.getOrElse(modeIndex) { RankMode.WAKE }
    val hasSystemApps = remember(apps) { apps.any { it.isSystem } }
    val focusManager = LocalFocusManager.current

    val baseSorted = remember(apps, mode) {
        when (mode) {
            RankMode.WAKE -> apps.filter { it.backgroundWakeCount > 0 }
                .sortedByDescending { it.backgroundWakeCount }
            RankMode.FROZEN -> apps.filter { it.frozenMillis > 0 }.sortedByDescending { it.frozenMillis }
            RankMode.INTERCEPT -> apps.filter { it.interceptCount > 0 }.sortedByDescending { it.interceptCount }
            RankMode.SYSTEM_RECORDS -> apps.filter { it.freezeCount > 0 || it.wakeByCategory.values.any { count -> count > 0 } }
                .sortedByDescending { it.freezeCount.toLong() + it.wakeByCategory.values.sumOf { count -> count.toLong() } }
        }
    }
    val sorted = remember(baseSorted, hideSystemApps) {
        if (hideSystemApps) baseSorted.filter { !it.isSystem } else baseSorted
    }
    // 搜索收放只用一个进度值：它同时驱动搜索行高度、输入框宽度与下方排行卡片位移。
    // 搜索按钮固定在标题行里，不参与动画、也不再 Crossfade 互换图标，所以收尾不会出现图标复位或跳动。
    val searchProgress by animateFloatAsState(
        targetValue = if (searchVisible) 1f else 0f,
        animationSpec = RankSearchProgressSpec,
        label = "rankSearchProgress",
    )
    // 收起动画期间继续保留过滤结果，等进度真正归零后才清空查询词并恢复完整排行，
    // 避免动画进行到一半时列表先跳变。
    val searchSettledCollapsed = !searchVisible && searchProgress <= 0.001f
    val activeQuery = if (searchSettledCollapsed) "" else searchQuery
    LaunchedEffect(searchSettledCollapsed) {
        if (searchSettledCollapsed && searchQuery.isNotEmpty()) {
            searchQuery = ""
        }
    }
    val filtered = remember(sorted, activeQuery) {
        val q = activeQuery.trim().lowercase()
        if (q.isEmpty()) sorted
        else sorted.filter {
            it.label.lowercase().contains(q) ||
                it.packageName.lowercase().contains(q) ||
                it.uid.toString().contains(q)
        }
    }
    val maxValue = remember(sorted, mode) {
        sorted.maxOfOrNull { rankValue(it, mode) }?.coerceAtLeast(1f) ?: 1f
    }
    val head = remember(filtered, activeQuery) {
        if (activeQuery.isNotBlank()) filtered else filtered.take(RANK_HEAD_COUNT)
    }
    val tail = remember(filtered, activeQuery) {
        if (activeQuery.isNotBlank() || filtered.size <= RANK_HEAD_COUNT) emptyList() else filtered.drop(RANK_HEAD_COUNT)
    }
    // 排行进度条整段只播一次生长动画：700ms 后新进入组合的行直接显示满值，
    // 避免滚动时每行都重播 550ms 补间。
    var animateBars by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(700)
        animateBars = false
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 28.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.stats_section_rank),
                style = MiuixTheme.textStyles.subtitle,
                color = colorScheme.onBackgroundVariant,
                modifier = Modifier.weight(1f),
            )
            if (hasSystemApps) {
                IconButton(
                    onClick = { hideSystemApps = !hideSystemApps },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Filter),
                        contentDescription = stringResource(if (hideSystemApps) R.string.stats_show_system_apps else R.string.stats_hide_system_apps),
                        tint = if (hideSystemApps) colorScheme.primary else colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (baseSorted.isNotEmpty()) {
                IconButton(
                    onClick = {
                        val next = !searchVisible
                        searchVisible = next
                        if (!next) focusManager.clearFocus()
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    // 图标固定在标题行末尾，只用配色表达开合状态，避免切换图标造成的位置跳动。
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
                        contentDescription = stringResource(if (searchVisible) R.string.stats_collapse_search else R.string.stats_search_rank),
                        tint = if (searchVisible) colorScheme.primary else colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(RankSearchRowSpacing))

        RankModeTabRow(
            tabs = RankMode.entries.map { txt(it.label) },
            selectedIndex = modeIndex,
            onSelect = onModeIndexChange,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        Spacer(Modifier.height(RankSearchRowSpacing))

        // 搜索行高度与输入框宽度共用同一个 progress，收起结束时行高为 0 才移出组合，因此不会跳变。
        RankSearchField(
            progress = searchProgress,
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) {
            if (head.isEmpty()) {
                if (activeQuery.isNotBlank()) {
                    BasicComponent(
                        title = stringResource(R.string.stats_search_no_match),
                        summary = stringResource(R.string.stats_search_clear_hint),
                        onClick = { searchQuery = "" },
                    )
                } else {
                    BasicComponent(
                        title = stringResource(R.string.stats_no_data),
                        summary = stringResource(R.string.stats_no_data_summary),
                    )
                }
            }
            head.forEachIndexed { i, app ->
                key(app.uid) {
                    RankRow(
                        rank = i + 1,
                        app = app,
                        mode = mode,
                        fraction = rankValue(app, mode) / maxValue,
                        animateOnEnter = animateBars,
                        onClick = { onOpenDetail(app) },
                    )
                }
            }
            if (tail.isNotEmpty()) {
                RankOverflowSection(
                    tail = tail,
                    totalCount = filtered.size,
                    mode = mode,
                    maxValue = maxValue,
                    onOpenDetail = onOpenDetail,
                )
            }
        }
    }
}

/**
 * 排行第 11 名及以后的折叠区。
 *
 * 将展开状态收敛在独立子组合内，避免点击切换重组上方 Tab 栏与前 10 名；
 * 使用 [AnimatedVisibility] 替代外层 `Card.animateContentSize`，消除收起首帧内容瞬移与双 spring 抢夺，
 * 并在折叠态预先缓存前一批应用图标以降低首次展开首帧耗时。
 */
@Composable
private fun RankOverflowSection(
    tail: List<AppFreezeStats>,
    totalCount: Int,
    mode: RankMode,
    maxValue: Float,
    onOpenDetail: (AppFreezeStats) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val clickLock = LocalCardClickLock.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) -90f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "rankMoreArrow",
    )
    val context = LocalContext.current
    val iconSizePx = with(LocalDensity.current) { 48.dp.roundToPx() }
    LaunchedEffect(tail, iconSizePx) {
        for (app in tail.take(RANK_ICON_PREWARM_LIMIT)) {
            val src = app.iconSource ?: continue
            if (AppIconCache.getCached(src, iconSizePx) == null) {
                AppIconCache.loadIcon(context, src, iconSizePx)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = RankSearchSizeSpec,
                expandFrom = Alignment.Top,
            ) + fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
            exit = shrinkVertically(
                animationSpec = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium, IntSize.VisibilityThreshold),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(spring(stiffness = Spring.StiffnessMedium)),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                tail.forEachIndexed { offset, app ->
                    key(app.uid) {
                        RankRow(
                            rank = RANK_HEAD_COUNT + offset + 1,
                            app = app,
                            mode = mode,
                            fraction = rankValue(app, mode) / maxValue,
                            animateOnEnter = false,
                            onClick = { onOpenDetail(app) },
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                ) {
                    if (clickLock.tryAcquire(CardClickLock.ExpandWindowMillis)) {
                        expanded = !expanded
                    }
                }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (expanded) {
                    stringResource(R.string.stats_collapse)
                } else {
                    pluralStringResource(R.plurals.stats_view_all_apps, totalCount, totalCount)
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.primary,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                contentDescription = stringResource(if (expanded) R.string.stats_collapse else R.string.stats_view_all),
                tint = colorScheme.onSurfaceVariantSummary,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = arrowRotation },
            )
        }
    }
}

/**
 * 排行搜索行：行高 = [RankSearchRowTotalHeight] × [rankSearchRowFraction]，
 * 输入框宽度 = 可用宽度 × 同一比例，整行透明度按 [rankSearchRowAlpha] 收尾。
 *
 * 收起尾部只裁高度会残留一条被裁白的输入框顶边，所以最后一段同时把整行淡出；
 * 高度里已经包含它与下方卡片的间距，比例归零后直接移出组合，这一行完全不留位。
 */
@Composable
private fun RankSearchField(
    progress: Float,
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fraction = rankSearchRowFraction(progress)
    if (fraction <= 0f) return
    val rowAlpha = rankSearchRowAlpha(progress)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(rankSearchRowHeight(progress))
            .graphicsLayer { alpha = rowAlpha }
            .clipToBounds(),
        contentAlignment = Alignment.TopStart,
    ) {
        // 输入框保持固有高度与展开态，由外层同时按比例裁切高度、收缩宽度。
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                .height(RankSearchFieldHeight),
        ) {
            InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = { },
                expanded = true,
                onExpandedChange = { },
                label = stringResource(R.string.stats_search_hint),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * 排行模式的等分 Tab 栏：Miuix 轨道 + 单个滑动指示器。
 *
 * - 指示器用 spring 平滑滑到目标项，不再硬切；
 * - 四项等宽由 [BoxWithConstraints] 现场计算，窄屏下四个汉字也不会被截断；
 * - 每个 Tab 持有自己的 interactionSource，按下时轻微缩放作为按压反馈；
 * - 不使用 Material TabRow 的下划线指示器。
 */
@Composable
private fun RankModeTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(RankTabHeight)
            .squircleBackground(color = colorScheme.surface, cornerRadius = RankTabCornerRadius),
    ) {
        val safeIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
        val tabWidth = if (tabs.isEmpty()) {
            0.dp
        } else {
            ((maxWidth - RankTabPadding * 2 - RankTabGap * (tabs.size - 1)) / tabs.size).coerceAtLeast(0.dp)
        }
        val indicatorOffset by animateDpAsState(
            targetValue = RankTabPadding + (tabWidth + RankTabGap) * safeIndex,
            animationSpec = RankTabIndicatorSpec,
            label = "rankTabIndicator",
        )
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset, y = RankTabPadding)
                .size(width = tabWidth, height = RankTabHeight - RankTabPadding * 2)
                .squircleBackground(color = colorScheme.surfaceContainer, cornerRadius = RankTabIndicatorCornerRadius),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(RankTabPadding),
            horizontalArrangement = Arrangement.spacedBy(RankTabGap),
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = index == safeIndex
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val pressScale by animateFloatAsState(
                    targetValue = if (pressed) 0.93f else 1f,
                    animationSpec = RankTabPressSpec,
                    label = "rankTabPress$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        }
                        .squircleClip(cornerRadius = RankTabIndicatorCornerRadius)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = StatsHeadlineFontSize,
                        fontWeight = StatsHeadlineFontWeight,
                        color = if (selected) colorScheme.onBackground else colorScheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }
            }
        }
    }
}

private fun rankValue(app: AppFreezeStats, mode: RankMode): Float = when (mode) {
    RankMode.WAKE -> app.backgroundWakeCount.toFloat()
    RankMode.FROZEN -> app.frozenMillis.toFloat()
    RankMode.INTERCEPT -> app.interceptCount.toFloat()
    RankMode.SYSTEM_RECORDS -> app.freezeCount.toFloat() + app.wakeByCategory.values.sumOf { it.toDouble() }.toFloat()
}

@Composable
private fun RankRow(
    rank: Int,
    app: AppFreezeStats,
    mode: RankMode,
    fraction: Float,
    animateOnEnter: Boolean,
    onClick: () -> Unit,
) {
    val barFraction = fraction.coerceIn(0.03f, 1f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString(),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (rank <= 3) colorScheme.primary else colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.width(22.dp),
        )
        StatsAppIcon(
            iconSource = app.iconSource,
            members = app.members,
            label = app.label,
            modifier = Modifier
                .padding(end = 12.dp)
                .size(38.dp),
        )
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = txt(app.label),
                        fontSize = 15.sp,
                        fontWeight = FontWeight(550),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (app.members.size > 1) SharedUidTag()
                    if (app.isDualApp) {
                        StatusTagMiuix(
                            label = stringResource(R.string.stats_tag_dual),
                            contentColor = colorScheme.primary,
                            backgroundColor = colorScheme.primary.copy(alpha = 0.12f),
                            fontSize = 10.sp,
                            paddingValues = PaddingValues(horizontal = 5.dp, vertical = 1.dp),
                        )
                    } else if (app.isSystem) {
                        StatusTagMiuix(
                            label = stringResource(R.string.stats_tag_system),
                            contentColor = colorScheme.onSurfaceVariantSummary,
                            backgroundColor = colorScheme.surfaceContainerHigh,
                            fontSize = 10.sp,
                            paddingValues = PaddingValues(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (mode) {
                        RankMode.WAKE -> pluralStringResource(
                            R.plurals.stats_times,
                            app.backgroundWakeCount,
                            formatCount(app.backgroundWakeCount),
                        )
                        RankMode.FROZEN -> formatDuration(app.frozenMillis)
                        RankMode.INTERCEPT -> pluralStringResource(
                            R.plurals.stats_times,
                            app.interceptCount,
                            formatCount(app.interceptCount),
                        )
                        RankMode.SYSTEM_RECORDS -> stringResource(
                            R.string.stats_rank_freeze_thaw,
                            formatCount(app.freezeCount),
                            formatCount(app.wakeByCategory.values.sum()),
                        )
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                )
            }
            Spacer(Modifier.height(5.dp))
            if (mode == RankMode.WAKE) {
                // 过滤与排序只跟 app 有关，缓存下来；配色依赖主题色（@Composable），只能每次现算。
                val wakeEntries = remember(app) {
                    app.wakeByCategory.entries
                        .filter { it.key.isBackground && it.value > 0 }
                        .sortedByDescending { it.value }
                }
                val segs = wakeEntries.map { it.key.displayColor() to it.value.toFloat() }
                SegmentedBar(
                    segments = segs,
                    fillFraction = barFraction,
                    animateOnEnter = animateOnEnter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                )
            } else {
                ProgressLine(fraction = barFraction, color = colorScheme.primary)
            }
            if (mode == RankMode.FROZEN && app.observedMillis > 0) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.stats_frozen_ratio, "%.0f".format(Locale.ROOT, app.frozenRatio * 100)),
                    fontSize = 11.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

@Composable
private fun SharedUidTag() {
    StatusTagMiuix(
        label = stringResource(R.string.stats_tag_shared),
        contentColor = colorScheme.primary,
        backgroundColor = colorScheme.primary.copy(alpha = 0.12f),
        fontSize = 10.sp,
        paddingValues = PaddingValues(horizontal = 5.dp, vertical = 1.dp),
    )
}

@Composable
private fun RecentEventsSection(
    events: List<StatsRecentEvent>,
    apps: List<AppFreezeStats>,
    onOpenDetail: (AppFreezeStats) -> Unit,
) {
    val visibleEvents = remember(events) { events.sortedByDescending { it.timeMillis }.take(15) }
    val appsByUid = remember(apps) { apps.associateBy { it.uid } }
    Column(Modifier.fillMaxWidth()) {
        SmallTitle(text = stringResource(R.string.stats_recent_records, visibleEvents.size))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(top = 6.dp),
            insideMargin = PaddingValues(vertical = 6.dp),
        ) {
            visibleEvents.forEach { e ->
                val matchedApp = appsByUid[e.uid]
                RecentEventRow(
                    e = e,
                    onClick = matchedApp?.let { app -> { onOpenDetail(app) } },
                )
            }
        }
    }
}

@Composable
private fun RecentEventRow(
    e: StatsRecentEvent,
    onClick: (() -> Unit)? = null,
) {
    val (tagText, tagColor) = when (e.kind) {
        StatsEventKind.FREEZE -> stringResource(R.string.stats_tag_freeze_record) to colorScheme.primary
        StatsEventKind.THAW -> (e.category?.let { txt(it.label) } ?: stringResource(R.string.stats_tag_thaw_record)) to
            (e.category?.displayColor() ?: colorScheme.onSurfaceVariantSummary)
        StatsEventKind.INTERCEPT -> stringResource(R.string.stats_event_intercept) to statsSuccessColor()
        StatsEventKind.PROTECT -> stringResource(R.string.stats_event_protect) to statsProtectColor()
        StatsEventKind.KILL_BLOCKED -> stringResource(R.string.stats_event_kill_blocked) to colorScheme.error
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatsAppIcon(
            iconSource = e.iconSource,
            members = e.members,
            label = e.label,
            modifier = Modifier
                .padding(end = 10.dp)
                .size(28.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = txt(e.label),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (e.members.size > 1) SharedUidTag()
                if (e.isDualApp) {
                    StatusTagMiuix(
                        label = stringResource(R.string.stats_tag_dual),
                        contentColor = colorScheme.primary,
                        backgroundColor = colorScheme.primary.copy(alpha = 0.12f),
                        fontSize = 10.sp,
                        paddingValues = PaddingValues(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
            val subText = buildString {
                append(formatClockSeconds(e.timeMillis))
                if (e.rawReason.isNotBlank()) append(" · ").append(e.rawReason)
            }
            Text(
                text = subText,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        val originText = txt(originLabel(e.origin))
        val ruleText = if (e.kind == StatsEventKind.INTERCEPT && e.rule != null) txt(e.rule.label) else null
        val detail = buildString {
            if (originText != tagText) {
                append(originText).append(" · ")
            }
            append(tagText)
            if (ruleText != null) append(" · ").append(ruleText)
        }
        StatusTagMiuix(
            label = detail,
            contentColor = tagColor,
            backgroundColor = tagColor.copy(alpha = 0.14f),
        )
    }
}

@Composable
private fun StatsFooter(snap: FreezeStatsSnapshot) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val mem = if (snap.memoryBytes > 0) {
            " · " + stringResource(R.string.stats_footer_memory, ((snap.memoryBytes + 1023) / 1024).toString())
        } else {
            ""
        }
        Text(
            text = stringResource(
                R.string.stats_footer_since,
                formatDateTime(snap.sinceMillis),
                formatClock(snap.generatedAtMillis),
            ) + mem,
            fontSize = 12.sp,
            color = colorScheme.onSurfaceVariantSummary,
        )
        Text(
            text = stringResource(R.string.stats_footer_note),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = colorScheme.onSurfaceVariantSummary,
        )
        snap.sourceNote?.let {
            Text(text = txt(it), fontSize = 12.sp, color = statsWarningTextColor())
        }
    }
}

@Composable
internal fun LoadingStateCard(active: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        insideMargin = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (active) {
                InfiniteProgressIndicator(color = colorScheme.primary)
                Spacer(Modifier.width(12.dp))
            }
            Column {
                Text(
                    text = stringResource(if (active) R.string.stats_loading_title else R.string.stats_loading_idle_title),
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(if (active) R.string.stats_loading_summary else R.string.stats_loading_idle_summary),
                    style = MiuixTheme.textStyles.body2,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

@Composable
internal fun StatsStateCard(
    title: String,
    summary: String,
    primaryLabel: String? = null,
    onPrimaryClick: () -> Unit = {},
    secondaryLabel: String? = null,
    onSecondaryClick: () -> Unit = {},
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        insideMargin = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
            )
            Text(
                text = summary,
                style = MiuixTheme.textStyles.body2,
                color = colorScheme.onSurfaceVariantSummary,
            )
            if (primaryLabel != null || secondaryLabel != null) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (secondaryLabel != null) {
                        TextButton(
                            text = secondaryLabel,
                            onClick = onSecondaryClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (primaryLabel != null) {
                        TextButton(
                            text = primaryLabel,
                            onClick = onPrimaryClick,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SampleBanner(onExit: () -> Unit) {
    WarningCard(
        message = stringResource(R.string.stats_sample_banner),
        level = WarningLevel.Notice,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        onClick = onExit,
        action = {
            Spacer(Modifier.width(8.dp))
            StatusTagMiuix(
                label = stringResource(R.string.stats_sample_exit),
                backgroundColor = statsWarningTextColor().copy(alpha = 0.16f),
                contentColor = statsWarningTextColor(),
                fontSize = 10.sp,
                paddingValues = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
            )
        },
    )
}

@Composable
internal fun MethodologyDialog(
    show: Boolean,
    onDismiss: () -> Unit,
) {
    OverlayDialog(
        show = show,
        onDismissRequest = onDismiss,
    ) {
        val dismissState = LocalDismissState.current
        ProgressiveDialogLayout(
            title = stringResource(R.string.stats_methodology_title),
            footer = {
                TextButton(
                    text = stringResource(R.string.stats_got_it),
                    onClick = {
                        onDismiss()
                        dismissState?.invoke()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            },
        ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.stats_methodology_app_counts),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariantSummary,
            )
            Text(
                text = stringResource(R.string.stats_methodology_system_records),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariantSummary,
            )
            Text(
                text = stringResource(R.string.stats_methodology_reasons),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariantSummary,
            )
            Text(
                text = stringResource(R.string.stats_methodology_frozen_time),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariantSummary,
            )
            Text(
                text = stringResource(R.string.stats_methodology_doze),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariantSummary,
            )
        }
        }
    }
}

@Composable
internal fun AppStatsDetailSheet(
    app: AppFreezeStats?,
    updatedAtMillis: Long?,
    refreshFailed: Boolean,
    onDismiss: () -> Unit,
    onOpenAppProfile: (AppFreezeStats) -> Unit,
) {
    var last by remember { mutableStateOf<AppFreezeStats?>(null) }
    if (app != null) last = app
    val a = last ?: return

    LazySheetMount(show = app != null) { onDismissFinished ->
        AppStatsDetailSheetMounted(
            app = app,
            displayed = a,
            updatedAtMillis = updatedAtMillis,
            refreshFailed = refreshFailed,
            onDismiss = onDismiss,
            onDismissFinished = onDismissFinished,
            onOpenAppProfile = onOpenAppProfile,
        )
    }
}

@Composable
private fun AppStatsDetailSheetMounted(
    app: AppFreezeStats?,
    displayed: AppFreezeStats,
    updatedAtMillis: Long?,
    refreshFailed: Boolean,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit,
    onOpenAppProfile: (AppFreezeStats) -> Unit,
) {
    val a = displayed
    val navBottomPadding: Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
        WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
    val scrollState = rememberScrollState()
    LaunchedEffect(app?.uid) {
        if (app != null) scrollState.scrollTo(0)
    }
    val backdrop = PopupBackdropHolder.current
    val progressiveBlur = rememberSheetProgressiveBlur(backdrop)

    GlassBottomSheet(
        backdrop = backdrop,
        show = app != null,
        insideMargin = DpSize(16.dp, 0.dp),
        progressiveBlur = progressiveBlur,
        scrollOffset = { scrollState.value.toFloat() },
        endAction = {
            val dismissState = LocalDismissState.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.width(44.dp))
                Text(
                    text = txt(a.label),
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    fontSize = MiuixTheme.textStyles.title4.fontSize,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                SheetHeaderIconButton(
                    progressiveBlur = progressiveBlur,
                    icon = MiuixIcons.Symbol.Close1,
                    contentDescription = stringResource(R.string.stats_close),
                    onClick = {
                        onDismiss()
                        dismissState?.invoke()
                    },
                )
            }
        },
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = navBottomPadding + 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState)
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatsAppIcon(
                        iconSource = a.iconSource,
                        members = a.members,
                        label = a.label,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(44.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (a.members.size > 1) {
                                pluralStringResource(R.plurals.stats_shared_uid_members, a.members.size, a.members.size)
                            } else {
                                a.packageName.ifBlank { stringResource(R.string.stats_package_unresolved) }
                            },
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "UID ${a.uid}",
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                            if (a.members.size > 1) SharedUidTag()
                            if (a.isDualApp) {
                                StatusTagMiuix(
                                    label = stringResource(R.string.stats_tag_dual),
                                    contentColor = colorScheme.primary,
                                    backgroundColor = colorScheme.primary.copy(alpha = 0.12f),
                                    fontSize = 10.sp,
                                    paddingValues = PaddingValues(horizontal = 5.dp, vertical = 1.dp),
                                )
                            } else if (a.isSystem) {
                                StatusTagMiuix(
                                    label = stringResource(R.string.stats_tag_system),
                                    contentColor = colorScheme.onSurfaceVariantSummary,
                                    backgroundColor = colorScheme.surfaceContainerHigh,
                                    fontSize = 10.sp,
                                    paddingValues = PaddingValues(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }

                if (a.members.size > 1) {
                    Card(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.stats_shared_members_note), fontSize = 13.sp, color = colorScheme.onSurfaceVariantSummary)
                            a.members.forEach { member ->
                                Column {
                                    Text(txt(member.label), fontSize = 14.sp, color = colorScheme.onSurface)
                                    Text(member.packageName, fontSize = 12.sp, color = colorScheme.onSurfaceVariantSummary)
                                }
                            }
                        }
                    }
                }

                updatedAtMillis?.let {
                    Text(
                        text = stringResource(
                            if (refreshFailed) R.string.stats_detail_refresh_failed else R.string.stats_detail_updated,
                            formatClock(it),
                        ),
                        fontSize = 12.sp,
                        color = if (refreshFailed) statsWarningTextColor() else colorScheme.onSurfaceVariantSummary,
                    )
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniMetric(stringResource(R.string.stats_metric_app_freezes), a.freezeCount, Modifier.weight(1f), containerColor = colorScheme.surfaceContainer)
                    MiniMetric(stringResource(R.string.stats_metric_app_wakes), a.backgroundWakeCount, Modifier.weight(1f), containerColor = colorScheme.surfaceContainer)
                    MiniMetric(stringResource(R.string.stats_metric_intercepts), a.interceptCount, Modifier.weight(1f), containerColor = colorScheme.surfaceContainer)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.stats_system_records), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colorScheme.onSurface)
                        Text(
                            stringResource(
                                R.string.stats_freeze_thaw_counts,
                                formatCount(a.freezeCount),
                                formatCount(a.wakeByCategory.values.sum()),
                            ),
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariantSummary,
                        )
                        Text(stringResource(R.string.stats_detail_thaw_note), fontSize = 12.sp, color = colorScheme.onSurfaceVariantSummary)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.stats_detail_frozen_duration), fontSize = 14.sp, color = colorScheme.onSurface, modifier = Modifier.weight(1f))
                            Text(
                                text = formatDuration(a.frozenMillis),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface,
                            )
                        }
                        if (a.observedMillis > 0) {
                            ProgressLine(fraction = a.frozenRatio, color = colorScheme.primary)
                            Text(
                                text = stringResource(
                                    R.string.stats_frozen_ratio,
                                    "%.0f".format(Locale.ROOT, a.frozenRatio * 100),
                                ) + " · " + pluralStringResource(
                                    R.plurals.stats_foreground_records,
                                    a.userOpenCount,
                                    formatCount(a.userOpenCount),
                                ),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                        } else if (a.userOpenCount > 0) {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.stats_foreground_records_note,
                                    a.userOpenCount,
                                    formatCount(a.userOpenCount),
                                ),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                        }
                        if (a.protectedCount > 0 || a.killBlockedCount > 0) {
                            Text(
                                text = stringResource(
                                    R.string.stats_detail_protect_kill,
                                    formatCount(a.protectedCount),
                                    formatCount(a.killBlockedCount),
                                ),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.stats_thaw_records_by_reason), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colorScheme.onSurface)
                        WakeReasonSection(a.wakeByCategory)
                    }
                }

                val rules = a.interceptByRule.entries.filter { it.value > 0 }.sortedByDescending { it.value }
                if (rules.isNotEmpty() || a.topRawReasons.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            rules.forEach { (r, n) ->
                                Row(Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.stats_detail_intercept_rule, txt(r.label)), fontSize = 13.sp, color = colorScheme.onSurface, modifier = Modifier.weight(1f))
                                    Text(formatCount(n), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colorScheme.onSurface)
                                }
                            }
                            if (a.topRawReasons.isNotEmpty()) {
                                Text(
                                    text = stringResource(R.string.stats_detail_top_reasons),
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariantSummary,
                                    modifier = Modifier.padding(top = if (rules.isNotEmpty()) 6.dp else 0.dp),
                                )
                                a.topRawReasons.forEach { (reason, n) ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = formatRawThawReason(reason),
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = formatCount(n),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            val canOpenProfile = a.packageName.isNotBlank() && !a.packageName.startsWith("uid:")
            Button(
                onClick = { onOpenAppProfile(a) },
                modifier = Modifier.fillMaxWidth(),
                enabled = canOpenProfile,
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                Text(
                    text = when {
                        a.members.size > 1 -> stringResource(R.string.stats_detail_shared_profile)
                        canOpenProfile -> stringResource(R.string.stats_detail_open_profile)
                        else -> stringResource(R.string.stats_detail_no_package, a.uid)
                    },
                    style = MiuixTheme.textStyles.button,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun SegmentedBar(
    segments: List<Pair<Color, Float>>,
    modifier: Modifier = Modifier,
    fillFraction: Float = 1f,
    animateOnEnter: Boolean = true,
) {
    val track = colorScheme.surfaceContainerHighest
    // 生长动画只给「首次进入组合」用：调用方在整段动画结束后把 animateOnEnter 置 false，
    // 之后滚动中新进入组合的行直接以满值绘制，不再各自重播 550ms 补间。
    val progress = remember { Animatable(if (animateOnEnter) 0f else 1f) }
    LaunchedEffect(animateOnEnter) {
        if (progress.value < 1f) {
            if (animateOnEnter) {
                progress.animateTo(1f, tween(550))
            } else {
                // 动画途中被要求停止时快速收尾，避免整条进度条硬跳。
                progress.animateTo(1f, tween(80))
            }
        }
    }
    val clampedFill = fillFraction.coerceIn(0f, 1f)

    Canvas(modifier = modifier.clip(RoundedCornerShape(50))) {
        drawRect(track)
        val total = segments.sumOf { it.second.toDouble() }.toFloat()
        if (total <= 0f || clampedFill <= 0f) return@Canvas
        val gap = 2.dp.toPx()
        var x = 0f
        val activeW = size.width * clampedFill * progress.value
        segments.forEachIndexed { i, (color, value) ->
            val segW = activeW * value / total
            val drawW = if (i < segments.lastIndex) (segW - gap).coerceAtLeast(0f) else segW
            if (drawW > 0f) {
                drawRect(color = color, topLeft = Offset(x, 0f), size = Size(drawW, size.height))
            }
            x += segW
        }
    }
}

@Composable
private fun ProgressLine(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val track = colorScheme.surfaceContainerHighest
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
    ) {
        val r = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(color = track, cornerRadius = r)
        val w = size.width * fraction.coerceIn(0f, 1f)
        if (w > 0f) {
            drawRoundRect(
                color = color,
                size = Size(w, size.height),
                cornerRadius = r,
            )
        }
    }
}

@Composable
private fun StackedBarChart(
    window: StatsWindow,
    buckets: List<StatsTimeBucket>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onColor: Color,
    offColor: Color,
    modifier: Modifier = Modifier,
) {
    val grid = colorScheme.dividerLine
    val progress = remember(window) { Animatable(0f) }
    LaunchedEffect(window) { progress.animateTo(1f, tween(650)) }
    val maxTotal = (buckets.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)

    Canvas(
        modifier = modifier.pointerInput(buckets.size) {
            detectTapGestures { pos ->
                if (buckets.isEmpty()) return@detectTapGestures
                val idx = (pos.x / (size.width.toFloat() / buckets.size)).toInt().coerceIn(0, buckets.lastIndex)
                onSelect(idx)
            }
        },
    ) {
        for (i in 0..2) {
            val y = size.height * i / 2f
            drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        if (buckets.isEmpty()) return@Canvas
        val slot = size.width / buckets.size
        val barW = (slot * 0.6f).coerceAtMost(28.dp.toPx())
        val corner = CornerRadius(barW / 3f, barW / 3f)
        val clipPath = Path()

        buckets.forEachIndexed { i, b ->
            val offH = size.height * b.screenOffWakes / maxTotal * progress.value
            val onH = size.height * b.screenOnWakes / maxTotal * progress.value
            val totalH = offH + onH
            if (totalH <= 0f) return@forEachIndexed

            val alpha = if (selectedIndex == -1 || selectedIndex == i) 1f else 0.35f
            val left = slot * i + (slot - barW) / 2f
            val top = size.height - totalH

            clipPath.rewind()
            clipPath.addRoundRect(
                RoundRect(
                    rect = Rect(left, top, left + barW, size.height),
                    topLeft = corner,
                    topRight = corner,
                    bottomLeft = CornerRadius.Zero,
                    bottomRight = CornerRadius.Zero,
                ),
            )
            clipPath(clipPath) {
                if (offH > 0f) {
                    drawRect(
                        color = offColor.copy(alpha = alpha),
                        topLeft = Offset(left, size.height - offH),
                        size = Size(barW, offH),
                    )
                }
                if (onH > 0f) {
                    drawRect(
                        color = onColor.copy(alpha = alpha),
                        topLeft = Offset(left, top),
                        size = Size(barW, onH),
                    )
                }
            }
        }
    }
}

/** 原始解冻理由 → 中文/本地化释义的资源 id；认不出的理由返回 null，原样显示。 */
@StringRes
private fun rawThawReasonLabelRes(reason: String): Int? {
    if (reason.isBlank() || '（' in reason || '(' in reason) return null
    val name = io.github.univers629.millet.core.FreezeReasonClassifier.normalizeReason(reason)
    return when {
        name == "packet" -> R.string.stats_raw_reason_packet
        name.startsWith("check binder") -> R.string.stats_raw_reason_check_binder
        name.startsWith("sync binder") -> R.string.stats_raw_reason_sync_binder
        name == "fg important" -> R.string.stats_raw_reason_fg_important
        name == "same uid" -> R.string.stats_raw_reason_same_uid
        name == "bf" -> R.string.stats_raw_reason_binder_full
        name == "net change" -> R.string.stats_raw_reason_net_change
        name == "network connect" -> R.string.stats_raw_reason_network_connect
        name == "signal iso" -> R.string.stats_raw_reason_signal_iso
        name == "signal" || name.startsWith("signal other") -> R.string.stats_raw_reason_signal_other
        name == "broadcast" || name == "broadcast cl" || name == "bc action" -> R.string.stats_raw_reason_broadcast
        name == "mipush" -> R.string.stats_raw_reason_mipush
        name == "notifi" -> R.string.stats_raw_reason_notification
        name == "pendingnotify" || name == "pending notify" -> R.string.stats_raw_reason_pending_notify
        name == "activity front" || name.contains("tofront") -> R.string.stats_raw_reason_activity_front
        name.startsWith("activity start") -> R.string.stats_raw_reason_activity_start
        name == "activity resume" -> R.string.stats_raw_reason_activity_resume
        name == "fg activity" -> R.string.stats_raw_reason_fg_activity
        name == "multitask" -> R.string.stats_raw_reason_multitask
        name == "freeformmode" || name == "freeform mode" -> R.string.stats_raw_reason_freeform
        name == "smallw" || name == "small win" -> R.string.stats_raw_reason_small_window
        name == "focus" -> R.string.stats_raw_reason_focus
        name == "process start" -> R.string.stats_raw_reason_process_start
        name == "display on" -> R.string.stats_raw_reason_display_on
        name == "virtualdisplay" || name == "virtual display" -> R.string.stats_raw_reason_virtual_display
        name == "carwith cast" -> R.string.stats_raw_reason_carwith_cast
        name == "app function" -> R.string.stats_raw_reason_app_function
        name == "ui bar" -> R.string.stats_raw_reason_ui_bar
        name == "launch mode" -> R.string.stats_raw_reason_launch_mode
        name == "cmd thuid" -> R.string.stats_raw_reason_cmd_thuid
        name == "cmd thpid" -> R.string.stats_raw_reason_cmd_thpid
        name == "shell thaw all" -> R.string.stats_raw_reason_shell_thaw_all
        name.contains("mediabutton") || name.contains("media button") -> R.string.stats_raw_reason_media_button
        name.startsWith("receiver") -> R.string.stats_raw_reason_receiver
        name == "alarm" -> R.string.stats_raw_reason_alarm
        name == "excute service" || name == "execute service" -> R.string.stats_raw_reason_execute_service
        name == "startservice" || name == "start service" -> R.string.stats_raw_reason_start_service
        name == "bind service" -> R.string.stats_raw_reason_bind_service
        name == "provider" -> R.string.stats_raw_reason_provider
        name == "audiofocus" || name == "audio focus" -> R.string.stats_raw_reason_audio_focus
        name == "bluetooth" -> R.string.stats_raw_reason_bluetooth
        name == "keycode" -> R.string.stats_raw_reason_keycode
        name == "adj" -> R.string.stats_raw_reason_adj
        name == "backing" -> R.string.stats_raw_reason_backing
        name == "bandwidth" -> R.string.stats_raw_reason_bandwidth
        name == "screen on" -> R.string.stats_raw_reason_screen_on
        name == "fromsystem" || name == "from system" -> R.string.stats_raw_reason_from_system
        else -> null
    }
}

@Composable
@ReadOnlyComposable
private fun formatRawThawReason(reason: String): String {
    val labelRes = rawThawReasonLabelRes(reason) ?: return reason
    return stringResource(R.string.stats_raw_reason_with_label, reason, stringResource(labelRes))
}

/** 统计页数字格式化所用的资源；读 [LocalConfiguration] 让语言切换时重组。 */
@Composable
@ReadOnlyComposable
private fun statsResources(): Resources {
    LocalConfiguration.current
    return LocalContext.current.resources
}

private fun statsLocale(res: Resources): Locale =
    res.configuration.locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()

/**
 * 计数格式化：中文按「万」进位（12.3万），其它语言按 K / M 进位（12.3K）。
 * 「万」只在中文语言下出现，属于数字记法而非可翻译文案。
 */
private fun formatCount(res: Resources, n: Int): String {
    val locale = statsLocale(res)
    return if (locale.language == "zh") {
        when {
            n >= 100_000 -> "%.1f万".format(Locale.ROOT, n / 10_000f)
            n >= 10_000 -> "%.2f万".format(Locale.ROOT, n / 10_000f)
            else -> "%,d".format(Locale.ROOT, n)
        }
    } else {
        when {
            n >= 1_000_000 -> "%.1fM".format(locale, n / 1_000_000f)
            n >= 10_000 -> "%.1fK".format(locale, n / 1_000f)
            else -> "%,d".format(locale, n)
        }
    }
}

@Composable
@ReadOnlyComposable
private fun formatCount(n: Int): String = formatCount(statsResources(), n)

private fun formatDuration(res: Resources, ms: Long): String {
    val locale = statsLocale(res)
    if (ms <= 0L) return res.getString(R.string.stats_duration_minutes, "0")
    val h = ms / 3_600_000f
    return when {
        h >= 100f -> res.getString(R.string.stats_duration_hours, "%.0f".format(locale, h))
        h >= 1f -> res.getString(R.string.stats_duration_hours, "%.1f".format(locale, h))
        ms >= 60_000L -> res.getString(R.string.stats_duration_minutes, "%.0f".format(locale, ms / 60_000f))
        else -> res.getString(R.string.stats_duration_seconds, "${(ms / 1000L).coerceAtLeast(1)}")
    }
}

@Composable
@ReadOnlyComposable
private fun formatDuration(ms: Long): String = formatDuration(statsResources(), ms)

@Composable
@ReadOnlyComposable
private fun formatInterval(ms: Long): String {
    val res = statsResources()
    val min = ms / 60_000L
    return when {
        min >= 60 -> res.getString(R.string.stats_duration_hours, "%.1f".format(statsLocale(res), ms / 3_600_000f))
        min >= 1 -> res.getString(R.string.stats_duration_minutes, "$min")
        else -> res.getString(R.string.stats_duration_seconds, "${(ms / 1000L).coerceAtLeast(1)}")
    }
}

/**
 * 「近 7 天」日柱标签：新版后端下发 Tx 编码的星期，旧版（重启前仍在跑的旧 dex）下发中文
 * 「周一」…「周日」，这里把旧串映射成当前语言的星期缩写。
 */
@Composable
@ReadOnlyComposable
private fun bucketLabel(label: String): String {
    val legacyRes = when (label) {
        "周一" -> R.string.stats_weekday_mon
        "周二" -> R.string.stats_weekday_tue
        "周三" -> R.string.stats_weekday_wed
        "周四" -> R.string.stats_weekday_thu
        "周五" -> R.string.stats_weekday_fri
        "周六" -> R.string.stats_weekday_sat
        "周日" -> R.string.stats_weekday_sun
        else -> null
    }
    return if (legacyRes != null) stringResource(legacyRes) else txt(label)
}

internal fun formatClock(ms: Long): String = SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(ms))

private fun formatClockSeconds(ms: Long): String = SimpleDateFormat("HH:mm:ss", Locale.CHINA).format(Date(ms))

internal fun formatDateTime(ms: Long): String = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA).format(Date(ms))
