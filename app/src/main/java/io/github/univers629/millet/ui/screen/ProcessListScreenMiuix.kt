package io.github.univers629.millet.ui.screen
import io.github.univers629.millet.ui.util.MilletRefreshTexts
import io.github.univers629.millet.ui.util.MilletListPopup
import io.github.univers629.millet.ui.util.MilletMenuItem
import top.yukonga.miuix.kmp.icon.symbol.SecurityStatus
import top.yukonga.miuix.kmp.preference.ArrowPreference
import io.github.univers629.millet.ui.component.MilletDropdownPreference
import io.github.univers629.millet.ui.util.MilletTopAppBar
import io.github.univers629.millet.ui.util.BarIconButton


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.univers629.millet.R
import io.github.univers629.millet.ui.util.txt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.univers629.millet.core.FreezeModeLabels
import io.github.univers629.millet.ui.component.AppIconImage
import io.github.univers629.millet.ui.component.FlatSquircleRowCard
import io.github.univers629.millet.ui.component.ListLoadingIndicator
import io.github.univers629.millet.ui.component.StatusTagMiuix
import io.github.univers629.millet.ui.di.appUiContainer
import io.github.univers629.millet.ui.theme.LocalEnableBlur
import io.github.univers629.millet.ui.util.BlurredBar
import io.github.univers629.millet.ui.util.rememberBlurBackdrop
import io.github.univers629.millet.ui.vm.ProcessFilterMode
import io.github.univers629.millet.ui.vm.ProcessListUiState
import io.github.univers629.millet.ui.vm.ProcessListViewModel
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import io.github.univers629.millet.ui.util.rememberMenuAnchor
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.MoreCircle
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 进程列表入口：连接 [ProcessListViewModel] 与纯展示 [ProcessListContent]。
 */
@Composable
fun ProcessListRoute(
    isCurrentPage: Boolean,
    bottomInnerPadding: Dp,
    onOpenAppProfile: (packageName: String, uid: Int) -> Unit,
    onOpenApps: () -> Unit = {},
) {
    val context = LocalContext.current
    val runtimeRepo = remember(context) { context.appUiContainer.runtimeAndAppsRepository }
    val vm: ProcessListViewModel = viewModel { ProcessListViewModel(runtimeRepo) }
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    ProcessListContent(
        uiState = uiState.copy(
            isRefreshing = uiState.isRefreshing && isCurrentPage,
            isInitialLoading = uiState.isInitialLoading && isCurrentPage,
        ),
        bottomInnerPadding = bottomInnerPadding,
        onFilterIndexChange = vm::setFilterIndex,
        onSearchQueryChange = vm::setSearchQuery,
        onToggleShowSystemApps = vm::toggleShowSystemApps,
        onRefresh = vm::refresh,
        onThawAll = vm::thawAll,
        onOpenAppProfile = onOpenAppProfile,
        onOpenApps = onOpenApps,
    )
}

@Composable
fun ProcessListContent(
    uiState: ProcessListUiState,
    bottomInnerPadding: Dp,
    onFilterIndexChange: (Int) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleShowSystemApps: () -> Unit,
    onRefresh: () -> Unit,
    onThawAll: () -> Unit,
    onOpenAppProfile: (packageName: String, uid: Int) -> Unit,
    onOpenApps: () -> Unit = {},
) {
    val scrollBehavior = MiuixScrollBehavior()
    val pageListState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.surface
    val pullToRefreshState = rememberPullToRefreshState()
    var showTopPopup by remember { mutableStateOf(false) }
    val menuAnchor = rememberMenuAnchor()
    val nextIconPainter = rememberSymbolPainter(MiuixIcons.Symbol.Next)

    val filteredProcesses = uiState.filteredProcesses
    val totalProcessCount = uiState.totalProcessCount
    val frozenCount = uiState.frozenCount
    val runningCount = uiState.runningCount
    val partialCount = uiState.partialCount
    val filterIndex = uiState.filterIndex
    val searchQuery = uiState.searchQuery
    val showSystemApps = uiState.showSystemApps
    val isRefreshing = uiState.isRefreshing
    val snapshotUnavailable = uiState.snapshotUnavailable

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                MilletTopAppBar(
                    color = barColor,
                    title = stringResource(R.string.main_proc_title, filteredProcesses.size),
                    actions = {
                        BarIconButton(
                            icon = MiuixIcons.Symbol.Refresh,
                            contentDescription = stringResource(R.string.main_proc_cd_refresh),
                            onClick = onRefresh,
                        )
                        BarIconButton(
                            icon = MiuixIcons.Symbol.MoreCircle,
                            contentDescription = stringResource(R.string.main_more_actions),
                            onClick = { showTopPopup = true },
                            holdDownState = showTopPopup,
                            anchor = menuAnchor,
                        )
                    },
                    scrollBehavior = scrollBehavior,
                    contentScrolledSignal = { pageListState.canScrollBackward },
                )
                MilletListPopup(
                    show = showTopPopup,
                    anchor = menuAnchor,
                    onDismissRequest = { showTopPopup = false },
                    content = {
                        val menuItems = listOf(
                            stringResource(R.string.main_proc_menu_thaw_all),
                            stringResource(R.string.main_proc_menu_rescan),
                            stringResource(if (showSystemApps) R.string.main_hide_system_apps else R.string.main_show_system_apps),
                        )
                        menuItems.forEachIndexed { idx, text ->
                            MilletMenuItem(
                                text = text,
                                optionSize = menuItems.size,
                                index = idx,
                                onSelectedIndexChange = {
                                    showTopPopup = false
                                    when (idx) {
                                        0 -> onThawAll()
                                        1 -> onRefresh()
                                        2 -> onToggleShowSystemApps()
                                    }
                                }
                            )
                        }
                    }
                )
            }
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            PullToRefresh(
                isRefreshing = isRefreshing,
                pullToRefreshState = pullToRefreshState,
                onRefresh = onRefresh,
                refreshTexts = MilletRefreshTexts,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 6.dp
                ),
            ) {
                LazyColumn(
                    state = pageListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .scrollEndHaptic()
                        .overScrollVertical()
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                        .padding(horizontal = 12.dp),
                    contentPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding(),
                        bottom = bottomInnerPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    overscrollEffect = null
                ) {
                    item {
                        Spacer(Modifier.height(0.dp))
                    }

                    // 1. Miuix 胶囊搜索框
                    item {
                        MiuixCapsuleSearchBar(
                            query = searchQuery,
                            onQueryChange = onSearchQueryChange,
                            placeholder = stringResource(R.string.main_proc_search_placeholder),
                            horizontalPadding = 0.dp,
                            topPadding = 4.dp,
                            // 搜索栏的语义边界比视觉胶囊高约 1.3dp，补 1dp 让「搜索→筛选」
                            // 与 10dp 行距对齐（440dpi 实测 28px）
                            bottomPadding = 1.dp
                        )
                    }

                    // 2. 应用策略入口卡片（从底栏移到筛选上方）
                    item(key = "apps_entry") {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            ArrowPreference(
                                title = stringResource(R.string.main_app_policies),
                                summary = stringResource(R.string.main_proc_apps_entry_summary),
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.SecurityStatus),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                onClick = onOpenApps,
                            )
                        }
                    }

                    // 3. 状态筛选（下拉，避免与切页手势冲突）
                    if (snapshotUnavailable) {
                        item {
                            BasicComponent(
                                title = stringResource(R.string.main_proc_snapshot_unavailable_title),
                                summary = stringResource(R.string.main_proc_snapshot_unavailable_summary),
                            )
                        }
                    }
                    item(key = "process_filter") {
                        val filterLabels = ProcessFilterMode.entries.map { stringResource(it.labelRes) }
                        val filterItems = remember(totalProcessCount, frozenCount, runningCount, partialCount, filterLabels) {
                            ProcessFilterMode.entries.map { mode ->
                                val count = when (mode) {
                                    ProcessFilterMode.ALL -> totalProcessCount
                                    ProcessFilterMode.FROZEN -> frozenCount
                                    ProcessFilterMode.RUNNING -> runningCount
                                    ProcessFilterMode.PARTIAL -> partialCount
                                    ProcessFilterMode.UNKNOWN ->
                                        (totalProcessCount - frozenCount - runningCount - partialCount).coerceAtLeast(0)
                                }
                                "${filterLabels[mode.ordinal]} ($count)"
                            }
                        }
                        // 下拉选择代替横向胶囊条：不再与左右切页手势争抢横向拖动
                        Card(modifier = Modifier.fillMaxWidth()) {
                            MilletDropdownPreference(
                                title = stringResource(R.string.main_proc_filter_title),
                                items = filterItems,
                                selectedIndex = filterIndex.coerceIn(0, ProcessFilterMode.entries.lastIndex),
                                onSelectedIndexChange = onFilterIndexChange,
                            )
                        }
                    }

                    // 3. 进程卡片列表
                    if (uiState.isInitialLoading) {
                        item(key = "process_loading", contentType = "loading") {
                            ListLoadingIndicator(label = stringResource(R.string.main_proc_scanning))
                        }
                    } else if (filteredProcesses.isEmpty()) {
                        item(key = "process_empty") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                onClick = {
                                    onSearchQueryChange("")
                                    onFilterIndexChange(0)
                                    onRefresh()
                                },
                                showIndication = true
                            ) {
                                BasicComponent(
                                    title = stringResource(
                                        if (snapshotUnavailable) R.string.main_proc_empty_unavailable
                                        else if (totalProcessCount == 0) R.string.main_proc_empty_none
                                        else R.string.main_proc_empty_no_match
                                    ),
                                    summary = stringResource(
                                        if (totalProcessCount == 0) R.string.main_proc_empty_rescan_hint
                                        else R.string.main_tap_reset_search_filter
                                    )
                                )
                            }
                        }
                    } else {
                        items(
                            items = filteredProcesses,
                            key = { "${it.packageName}:${it.uid}" },
                            contentType = { if (it.isFrozen) "process_card_frozen" else "process_card_active" },
                        ) { proc ->
                            ProcessItemRowCard(
                                proc = proc,
                                nextIconPainter = nextIconPainter,
                                onClick = { onOpenAppProfile(proc.packageName, proc.uid) },
                            )
                        }
                    }

                    item(key = "process_list_bottom") {
                        Spacer(Modifier.height(bottomInnerPadding))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProcessItemRowCard(
    proc: RunningProcessUiModel,
    nextIconPainter: Painter,
    onClick: () -> Unit,
) {
    val processCountText = pluralStringResource(R.plurals.main_proc_count, proc.processCount, proc.processCount)
    val frozenCountText = pluralStringResource(R.plurals.main_proc_frozen_count, proc.frozenCount, proc.frozenCount)
    val descText = remember(processCountText, frozenCountText, proc.frozenCount, proc.formattedMemSize) {
        buildString {
            append(processCountText)
            if (proc.frozenCount > 0) {
                append(" · $frozenCountText")
            }
            if (proc.formattedMemSize.isNotEmpty()) {
                append(" · ${proc.formattedMemSize}")
            }
        }
    }
    FlatSquircleRowCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        insideMargin = ProcessRowCardInsideMargin,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(
                iconSource = proc.iconSource,
                label = proc.appName,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(46.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = proc.appName,
                    fontWeight = FontWeight(550),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = descText,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    maxLines = 1
                )
                Text(
                    text = "${proc.packageName} · UID: ${proc.uid}",
                    fontSize = 11.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // 冻结状态与冻结方式固定在右侧，避免长包名把标签挤出可视区域
            Row(
                modifier = Modifier.padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (proc.isDualApp) {
                    StatusTagMiuix(
                        label = stringResource(R.string.main_tag_dual),
                        backgroundColor = colorScheme.tertiaryContainer,
                        contentColor = colorScheme.onTertiaryContainer
                    )
                }
                if (proc.isFrozen) {
                    StatusTagMiuix(
                        label = stringResource(R.string.main_frozen),
                        backgroundColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                } else {
                    StatusTagMiuix(
                        label = when {
                            proc.frozenCount > 0 && proc.unknownCount > 0 -> stringResource(R.string.main_proc_partial_rest_unknown)
                            proc.frozenCount > 0 -> stringResource(R.string.main_partially_frozen)
                            proc.unknownCount > 0 -> stringResource(R.string.main_proc_state_unknown)
                            else -> stringResource(R.string.main_running)
                        },
                        backgroundColor = colorScheme.secondaryContainerVariant,
                        contentColor = colorScheme.onSecondaryContainerVariant
                    )
                }
                if (proc.isFrozen) {
                    if (proc.freezerTypes.isEmpty()) {
                        StatusTagMiuix(
                            label = stringResource(R.string.main_proc_freeze_mode_unknown),
                            backgroundColor = colorScheme.secondaryContainerVariant,
                            contentColor = colorScheme.onSecondaryContainerVariant
                        )
                    } else {
                        for (fType in proc.freezerTypes) {
                            val modeColor = FreezeModeLabels.colorHex(fType)
                            StatusTagMiuix(
                                label = txt(FreezeModeLabels.shortLabel(fType)),
                                backgroundColor = if (modeColor != null) {
                                    Color(modeColor)
                                } else {
                                    colorScheme.secondaryContainerVariant
                                },
                                contentColor = if (modeColor != null) {
                                    Color.White
                                } else {
                                    colorScheme.onSecondaryContainerVariant
                                }
                            )
                        }
                    }
                }
            }
            Icon(
                painter = nextIconPainter,
                contentDescription = stringResource(R.string.main_proc_cd_details),
                tint = colorScheme.onSurfaceVariantSummary.copy(alpha = 0.5f),
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(16.dp)
            )
        }
    }
}

private val ProcessRowCardInsideMargin = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
