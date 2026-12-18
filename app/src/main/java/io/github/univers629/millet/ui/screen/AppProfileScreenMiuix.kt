package io.github.univers629.millet.ui.screen
import io.github.univers629.millet.ui.util.MilletListPopup
import io.github.univers629.millet.ui.util.MilletMenuItem
import io.github.univers629.millet.ui.util.MilletTopAppBar
import io.github.univers629.millet.ui.util.BarIconButton

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.univers629.millet.R
import io.github.univers629.millet.ui.util.txt
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.univers629.millet.core.FreezeModeLabels
import io.github.univers629.millet.core.OomProtectLevel
import io.github.univers629.millet.core.RootHelper
import io.github.univers629.millet.ui.component.AppFreezeDiagnosisSheetMiuix
import io.github.univers629.millet.ui.component.AppIconImage
import io.github.univers629.millet.ui.component.StatusTagMiuix
import io.github.univers629.millet.ui.component.WarningCard
import io.github.univers629.millet.ui.component.WarningLevel
import io.github.univers629.millet.ui.component.XMilletIcons
import io.github.univers629.millet.ui.di.appUiContainer
import io.github.univers629.millet.ui.theme.LocalEnableBlur
import io.github.univers629.millet.ui.util.BlurredBar
import io.github.univers629.millet.ui.util.rememberBlurBackdrop
import io.github.univers629.millet.ui.vm.AndroidAppProfileSystemBridge
import io.github.univers629.millet.ui.vm.AppProfileUiState
import io.github.univers629.millet.ui.vm.AppProfileViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import io.github.univers629.millet.ui.util.rememberMenuAnchor
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import io.github.univers629.millet.ui.component.MilletDropdownPreference
import top.yukonga.miuix.kmp.icon.symbol.ArrowDown
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.BatteryNew100Normal
import top.yukonga.miuix.kmp.icon.symbol.Blocklist
import top.yukonga.miuix.kmp.icon.symbol.ControlCenter
import top.yukonga.miuix.kmp.icon.symbol.CoolingFan
import top.yukonga.miuix.kmp.icon.symbol.MoreCircle
import top.yukonga.miuix.kmp.icon.symbol.NoNetwork1
import top.yukonga.miuix.kmp.icon.symbol.NotificationsStatusBar
import top.yukonga.miuix.kmp.icon.symbol.Movie
import top.yukonga.miuix.kmp.icon.symbol.RecentTasks
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.SecurityStatus
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 单应用策略详情页入口：连接按 `(packageName, uid)` 作用域化的 [AppProfileViewModel] 与纯展示 [AppProfileContent]。
 */
@Composable
fun AppProfileRoute(
    packageName: String,
    uid: Int,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val container = remember(context) { context.appUiContainer }
    val vm: AppProfileViewModel = viewModel(key = "$packageName:$uid") {
        AppProfileViewModel(
            packageName = packageName,
            uid = uid,
            policyRepo = container.policyRepository,
            runtimeRepo = container.runtimeAndAppsRepository,
            bridge = AndroidAppProfileSystemBridge(container.appContext),
        )
    }
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.toastEvents.collect { msg ->
            Toast.makeText(context, context.txt(msg), Toast.LENGTH_SHORT).show()
        }
    }

    AppProfileContent(
        uiState = uiState,
        onBack = onBack,
        onRefreshProcesses = vm::refreshProcesses,
        onDiagnoseFreeze = vm::diagnoseFreeze,
        onSetWhiteList = vm::setWhiteList,
        onSetMessageApp = vm::setMessageApp,
        onSetNotFreezeWhenHasFgs = vm::setNotFreezeWhenHasFgs,
        onSetDownloadProtect = vm::setDownloadProtect,
        onSetOomProtectLevel = vm::setOomProtectLevel,
        onSetForceFreeze = vm::setForceFreeze,
        onSetBlockThaw = vm::setBlockThaw,
        onSetForbidSyncBinder = vm::setForbidSyncBinder,
        onSetIgnoreNetworkWake = vm::setIgnoreNetworkWake,
    )
}

@Composable
fun AppProfileContent(
    uiState: AppProfileUiState,
    onBack: () -> Unit,
    onRefreshProcesses: () -> Unit,
    onDiagnoseFreeze: () -> Unit = {},
    onSetWhiteList: (Boolean) -> Unit,
    onSetMessageApp: (Boolean) -> Unit,
    onSetNotFreezeWhenHasFgs: (Boolean) -> Unit,
    onSetDownloadProtect: (Boolean) -> Unit = {},
    onSetOomProtectLevel: (OomProtectLevel) -> Unit = {},
    onSetForceFreeze: (Boolean) -> Unit,
    onSetBlockThaw: (Boolean) -> Unit,
    onSetForbidSyncBinder: (Boolean) -> Unit,
    onSetIgnoreNetworkWake: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scrollBehavior = MiuixScrollBehavior()
    val pageListState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.surface
    val showTopPopup = remember { mutableStateOf(false) }
    val menuAnchor = rememberMenuAnchor()

    val app = uiState.app
    val isDualApp = uiState.isDualApp
    val appProcesses = uiState.appProcesses
    val isScanningProcesses = uiState.isScanningProcesses
    val processSnapshotUnavailable = uiState.processSnapshotUnavailable
    val hasScannedProcesses = uiState.hasScannedProcesses
    val inWhite = uiState.inWhite
    val inMessage = uiState.inMessage
    val inForceFreeze = uiState.inForceFreeze
    val inBlockThaw = uiState.inBlockThaw
    val inForbidSync = uiState.inForbidSync
    val inNotFreezeFgs = uiState.inNotFreezeFgs
    val inIgnoreNetworkWake = uiState.inIgnoreNetworkWake
    val systemUnrestricted = uiState.systemUnrestricted
    val systemPolicyLabel = txt(uiState.systemPolicyLabel)
    val isAppFrozen = uiState.isAppFrozen
    val hasRunningProcess = appProcesses.any { it.freezeState == RootHelper.FreezeState.RUNNING }
    val refreshProcesses = onRefreshProcesses
    var showFreezeSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                MilletTopAppBar(
                    color = barColor,
                    title = stringResource(R.string.policy_app_profile_title),
                    navigationIcon = {
                        BarIconButton(onClick = onBack) {
                            val layoutDirection = LocalLayoutDirection.current
                            Icon(
                                modifier = Modifier
                                    .size(28.dp)
                                    .graphicsLayer {
                                        if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                                    },
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                                contentDescription = stringResource(R.string.policy_cd_back),
                                tint = colorScheme.onBackground
                            )
                        }
                    },
                    actions = {
                        BarIconButton(
                            icon = XMilletIcons.Snowflake,
                            contentDescription = if (isAppFrozen) stringResource(R.string.policy_cd_frozen_state) else stringResource(R.string.policy_cd_unfrozen_diagnosis),
                            tint = when {
                                isAppFrozen -> colorScheme.primary
                                hasRunningProcess -> Color(0xFFFF9500)
                                else -> colorScheme.onBackground.copy(alpha = 0.65f)
                            },
                            onClick = { showFreezeSheet = true },
                        )
                        BarIconButton(
                            icon = MiuixIcons.Symbol.MoreCircle,
                            contentDescription = stringResource(R.string.policy_cd_more_actions),
                            onClick = { showTopPopup.value = true },
                            holdDownState = showTopPopup.value,
                            anchor = menuAnchor,
                        )
                    },
                    scrollBehavior = scrollBehavior,
                    contentScrolledSignal = { pageListState.canScrollBackward },
                )
                MilletListPopup(
                    show = showTopPopup.value,
                    anchor = menuAnchor,
                    onDismissRequest = { showTopPopup.value = false },
                    content = {
                        val items = listOf(
                            stringResource(R.string.policy_menu_launch_app),
                            stringResource(R.string.policy_menu_app_details)
                        )
                        items.forEachIndexed { idx, text ->
                            MilletMenuItem(
                                text = text,
                                optionSize = items.size,
                                index = idx,
                                onSelectedIndexChange = {
                                    showTopPopup.value = false
                                    when (idx) {
                                        0 -> {
                                            val launchIntent = context.packageManager
                                                .getLaunchIntentForPackage(app.packageName)
                                            if (launchIntent != null) {
                                                try { context.startActivity(launchIntent) } catch (_: Throwable) {}
                                            } else {
                                                Toast.makeText(context, resources.getString(R.string.policy_toast_no_launcher_entry), Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        1 -> {
                                            val intent = Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", app.packageName, null)
                                            )
                                            try { context.startActivity(intent) } catch (_: Throwable) {}
                                        }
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
            LazyColumn(
                state = pageListState,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(top = 12.dp)
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = innerPadding,
                overscrollEffect = null
            ) {
                item(key = "app_header") {
                    // 1. 顶部应用信息卡片（复刻 KernelSU AppProfileMiuix）
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                        insideMargin = PaddingValues(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIconImage(
                                iconSource = app.iconSource,
                                label = app.appName,
                                modifier = Modifier.size(64.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .padding(start = 12.dp, end = 8.dp)
                                    .weight(1f)
                            ) {
                                Text(
                                    text = app.appName,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight(600),
                                    fontSize = 17.sp,
                                    modifier = Modifier.basicMarquee(),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (app.versionName.isNotEmpty()) {
                                    Text(
                                        text = "${app.versionName} (${app.versionCode})",
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurfaceVariantSummary,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.basicMarquee(),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    text = app.packageName,
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariantSummary,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.basicMarquee(),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (app.isDualApp) {
                                    StatusTagMiuix(
                                        label = stringResource(R.string.policy_tag_dual_app),
                                        backgroundColor = colorScheme.tertiaryContainer,
                                        contentColor = colorScheme.onTertiaryContainer
                                    )
                                }
                                StatusTagMiuix(
                                    label = "UID ${app.uid}",
                                    backgroundColor = colorScheme.primary.copy(alpha = 0.85f),
                                    contentColor = colorScheme.onPrimary
                                )
                                if (app.isSystem) {
                                    StatusTagMiuix(
                                        label = "SYSTEM",
                                        backgroundColor = colorScheme.secondaryContainerVariant,
                                        contentColor = colorScheme.onSecondaryContainerVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. 系统省电策略「无限制」提示卡片
                if (systemUnrestricted) {
                    item(key = "system_unrestricted_warning") {
                        WarningCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp),
                            message = if (inForceFreeze) {
                                stringResource(R.string.policy_profile_unrestricted_warning_force)
                            } else {
                                stringResource(R.string.policy_profile_unrestricted_warning)
                            },
                            level = WarningLevel.Notice
                        )
                    }
                }

                // 3. 应用进程快照
                item(key = "process_snapshot") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallTitle(
                            text = stringResource(R.string.policy_profile_process_snapshot_title, appProcesses.size),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = refreshProcesses,
                            enabled = !isScanningProcesses,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                                contentDescription = stringResource(R.string.policy_cd_refresh_processes),
                                tint = colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                        insideMargin = PaddingValues(14.dp)
                    ) {
                        if (processSnapshotUnavailable && appProcesses.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.policy_profile_snapshot_failed_kept),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        if (appProcesses.isEmpty()) {
                            // 空列表占位保持固定高度，减少扫描期间的布局变化。
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(96.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = when {
                                        isScanningProcesses -> stringResource(R.string.policy_profile_scanning)
                                        processSnapshotUnavailable -> stringResource(R.string.policy_profile_snapshot_unavailable)
                                        !hasScannedProcesses -> stringResource(R.string.policy_profile_snapshot_preparing)
                                        else -> stringResource(R.string.policy_profile_no_process)
                                    },
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = when {
                                        isScanningProcesses -> stringResource(R.string.policy_profile_please_wait)
                                        processSnapshotUnavailable -> stringResource(R.string.policy_profile_snapshot_failed_retry)
                                        !hasScannedProcesses -> stringResource(R.string.policy_profile_snapshot_after_transition)
                                        else -> stringResource(R.string.policy_profile_no_process_hint)
                                    },
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariantSummary
                                )
                            }
                        } else {
                            val totalMemKb = appProcesses.sumOf { it.rssKb }
                            val totalMemFormatted = RootHelper.formatMemSize(totalMemKb)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pluralStringResource(R.plurals.policy_profile_process_count, appProcesses.size, appProcesses.size),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurfaceVariantSummary
                                )
                                if (totalMemFormatted.isNotEmpty()) {
                                    Text(
                                        text = stringResource(R.string.policy_profile_total_memory, totalMemFormatted),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.primary
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                appProcesses.forEachIndexed { index, proc ->
                                    if (index > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(0.6.dp)
                                                .background(colorScheme.outline.copy(alpha = 0.2f))
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // 头部：主/子进程标识 + 进程名 + 冻结/等待状态标签
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            val isMain = proc.processName == app.packageName
                                            Row(
                                                modifier = Modifier.weight(1f, fill = false),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (isMain) stringResource(R.string.policy_profile_main_process) else stringResource(R.string.policy_profile_sub_process),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = if (isMain) colorScheme.primary else colorScheme.onSurfaceVariantSummary
                                                )
                                                Text(
                                                    text = proc.processName,
                                                    fontWeight = FontWeight(600),
                                                    fontSize = 13.5.sp,
                                                    color = colorScheme.onSurface,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.basicMarquee()
                                                )
                                            }

                                            Spacer(Modifier.size(8.dp))

                                            // 冻结状态仅取进程快照，Greeze UID 记账不作为内核事实。
                                            val modeType = proc.freezerType
                                            val modeColor = FreezeModeLabels.colorHex(modeType)
                                            when (proc.freezeState) {
                                                RootHelper.FreezeState.FROZEN -> {
                                                    StatusTagMiuix(
                                                        label = if (modeColor != null) txt(FreezeModeLabels.processLabel(modeType)) else stringResource(R.string.policy_profile_frozen_unknown_mode),
                                                        backgroundColor = if (modeColor != null) Color(modeColor) else colorScheme.primary,
                                                        contentColor = Color.White
                                                    )
                                                }
                                                RootHelper.FreezeState.RUNNING -> {
                                                    StatusTagMiuix(
                                                        label = stringResource(R.string.policy_profile_not_frozen),
                                                        backgroundColor = colorScheme.secondaryContainerVariant,
                                                        contentColor = colorScheme.onSecondaryContainerVariant
                                                    )
                                                }
                                                RootHelper.FreezeState.UNKNOWN -> {
                                                    StatusTagMiuix(
                                                        label = stringResource(R.string.policy_profile_freeze_state_unknown),
                                                        backgroundColor = colorScheme.secondaryContainerVariant,
                                                        contentColor = colorScheme.onSecondaryContainerVariant
                                                    )
                                                }
                                            }
                                        }

                                        // 核心指标行 1：实际物理内存与 PID
                                        val rssText = RootHelper.formatMemSize(proc.rssKb).ifEmpty { "0 KB" }
                                        Text(
                                            text = stringResource(R.string.policy_profile_proc_memory_pid, rssText, proc.pid),
                                            fontSize = 12.sp,
                                            color = colorScheme.onSurfaceVariantSummary
                                        )

                                        // 核心指标行 2：运行时长与内核等待通道
                                        val uptimeText = txt(proc.uptime).ifEmpty { stringResource(R.string.policy_profile_alive) }
                                        Text(
                                            text = stringResource(R.string.policy_profile_proc_uptime_wchan, uptimeText, proc.wchan),
                                            fontSize = 12.sp,
                                            color = colorScheme.onSurfaceVariantSummary.copy(alpha = 0.85f)
                                        )

                                        // 挂载服务展示
                                        if (proc.services.isNotEmpty()) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = pluralStringResource(R.plurals.policy_profile_services_count, proc.services.size, proc.services.size),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colorScheme.primary
                                                )
                                                proc.services.forEach { svc ->
                                                    Text(
                                                        text = "└─ $svc",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = colorScheme.onSurfaceVariantSummary,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.basicMarquee()
                                                    )
                                                }
                                            }
                                        } else {
                                            Text(
                                                text = stringResource(R.string.policy_profile_services_none),
                                                fontSize = 11.sp,
                                                color = colorScheme.onSurfaceVariantSummary.copy(alpha = 0.65f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. 冻结豁免与消息策略组
                item(key = "exemption_policies") {
                    SmallTitle(text = stringResource(R.string.policy_profile_section_exemption))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        SwitchPreference(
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
                            title = stringResource(R.string.policy_profile_white_title),
                            summary = if (isDualApp) {
                                stringResource(R.string.policy_profile_white_summary_dual)
                            } else {
                                stringResource(R.string.policy_profile_white_summary)
                            },
                            checked = inWhite,
                            onCheckedChange = onSetWhiteList
                        )
                        SwitchPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.NotificationsStatusBar),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.policy_profile_message_title),
                            summary = stringResource(R.string.policy_profile_message_summary),
                            checked = inMessage,
                            onCheckedChange = onSetMessageApp
                        )
                        SwitchPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Movie),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.policy_profile_fgs_title),
                            summary = stringResource(R.string.policy_profile_fgs_summary),
                            checked = inNotFreezeFgs,
                            onCheckedChange = onSetNotFreezeWhenHasFgs
                        )
                        val downloadProtectSummary = when {
                            inWhite -> stringResource(R.string.policy_profile_download_summary_in_white)
                            inForceFreeze -> stringResource(R.string.policy_profile_download_summary_force)
                            else -> stringResource(R.string.policy_profile_download_summary)
                        }
                        SwitchPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.ArrowDown),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.policy_profile_download_title),
                            summary = downloadProtectSummary,
                            checked = uiState.inDownloadProtect,
                            onCheckedChange = onSetDownloadProtect
                        )
                        val oomLevel = uiState.oomProtectLevel
                        val oomSummary = when {
                            inWhite -> stringResource(R.string.policy_profile_oom_summary_in_white)
                            oomLevel == OomProtectLevel.OFF ->
                                stringResource(R.string.policy_profile_oom_summary_default)
                            !uiState.postFreezeCompactEnabled ->
                                stringResource(R.string.policy_profile_oom_summary_raised_compact_hint, oomLevel.adj)
                            else ->
                                stringResource(R.string.policy_profile_oom_summary_raised, oomLevel.adj)
                        }
                        MilletDropdownPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.RecentTasks),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.policy_oom_title),
                            summary = oomSummary,
                            items = OomProtectLevel.entries.map { txt(it.label) },
                            selectedIndex = oomLevel.ordinal,
                            onSelectedIndexChange = { index ->
                                onSetOomProtectLevel(OomProtectLevel.fromIndex(index))
                            }
                        )
                    }
                }

                // 5. 强力冻结与解冻压制组（带平滑折叠展开动画）
                item(key = "force_freeze_policies") {
                    SmallTitle(text = stringResource(R.string.policy_section_force))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        SwitchPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.CoolingFan),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.policy_profile_force_title),
                            summary = stringResource(R.string.policy_profile_force_summary),
                            checked = inForceFreeze,
                            onCheckedChange = onSetForceFreeze
                        )
                        AnimatedVisibility(
                            visible = inForceFreeze,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                SwitchPreference(
                                    startAction = {
                                        Icon(
                                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Blocklist),
                                            contentDescription = null,
                                            modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                            tint = colorScheme.onBackground
                                        )
                                    },
                                    title = stringResource(R.string.policy_profile_block_thaw_title),
                                    summary = stringResource(R.string.policy_profile_block_thaw_summary),
                                    checked = inBlockThaw,
                                    onCheckedChange = onSetBlockThaw
                                )
                                SwitchPreference(
                                    startAction = {
                                        Icon(
                                            painter = rememberSymbolPainter(MiuixIcons.Symbol.ControlCenter),
                                            contentDescription = null,
                                            modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                            tint = colorScheme.onBackground
                                        )
                                    },
                                    title = stringResource(R.string.policy_profile_forbid_sync_title),
                                    summary = stringResource(R.string.policy_profile_forbid_sync_summary),
                                    checked = inForbidSync,
                                    onCheckedChange = onSetForbidSyncBinder
                                )
                                SwitchPreference(
                                    startAction = {
                                        Icon(
                                            painter = rememberSymbolPainter(MiuixIcons.Symbol.NoNetwork1),
                                            contentDescription = null,
                                            modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                            tint = colorScheme.onBackground
                                        )
                                    },
                                    title = stringResource(R.string.policy_profile_ignore_network_title),
                                    summary = stringResource(R.string.policy_profile_ignore_network_summary),
                                    checked = inIgnoreNetworkWake,
                                    onCheckedChange = onSetIgnoreNetworkWake
                                )
                            }
                        }
                    }
                }

                // 6. 系统省电策略（只读）
                //    真值来自 Settings.System.MILLET_NO_RESTRICT_APP，进页面自动读取，
                //    没有「绑定 / 初始化」按钮；要改就去系统设置里改。
                item(key = "system_battery_policy") {
                    SmallTitle(text = stringResource(R.string.policy_profile_section_system_battery))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.BatteryNew100Normal),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.policy_profile_current_policy),
                            summary = if (isDualApp) {
                                stringResource(R.string.policy_profile_current_policy_dual, systemPolicyLabel)
                            } else {
                                systemPolicyLabel
                            },
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (_: Throwable) {}
                            }
                        )
                    }

                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() +
                                24.dp
                        )
                    )
                }
            }

            AppFreezeDiagnosisSheetMiuix(
                show = showFreezeSheet,
                appName = app.appName,
                packageName = app.packageName,
                uid = app.uid,
                isFrozen = isAppFrozen,
                appProcesses = appProcesses,
                hasScannedProcesses = hasScannedProcesses,
                isDiagnosing = uiState.isDiagnosingFreeze,
                diagnosisReport = uiState.freezeDiagnosisReport,
                diagnosisError = uiState.freezeDiagnosisError,
                onRunDiagnosis = onDiagnoseFreeze,
                onDismiss = { showFreezeSheet = false },
            )
        }
    }
}
