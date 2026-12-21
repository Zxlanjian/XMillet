package io.github.univers629.millet.ui.screen
import io.github.univers629.millet.ui.component.ProgressiveDialogLayout
import io.github.univers629.millet.ui.component.FoldablePreferenceCard
import io.github.univers629.millet.ui.component.FoldablePreferenceSection
import io.github.univers629.millet.ui.component.MilletDropdownPreference
import io.github.univers629.millet.ui.util.LazySheetMount
import io.github.univers629.millet.ui.util.MilletTopAppBar

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import io.github.univers629.millet.BuildConfig
import io.github.univers629.millet.R
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.univers629.millet.core.BatteryPolicyJournal
import io.github.univers629.millet.core.PrefsKeys
import io.github.univers629.millet.ui.util.ModuleCleanupHelper
import io.github.univers629.millet.ui.BackupRestoreHelper
import io.github.univers629.millet.ui.component.DialogBackHandler
import io.github.univers629.millet.ui.component.MiuixConfirmDialog
import io.github.univers629.millet.ui.di.appUiContainer
import io.github.univers629.millet.ui.theme.LocalEnableBlur
import io.github.univers629.millet.ui.theme.UiThemeState
import io.github.univers629.millet.ui.util.AppLanguage
import io.github.univers629.millet.ui.util.AppUpdateController
import io.github.univers629.millet.ui.util.AppUpdateStatus
import io.github.univers629.millet.ui.util.BlurredBar
import io.github.univers629.millet.ui.util.BugreportHelper
import io.github.univers629.millet.ui.util.PopupBackdropHolder
import io.github.univers629.millet.ui.util.SheetHeaderIconButton
import io.github.univers629.millet.ui.util.rememberBlurBackdrop
import io.github.univers629.millet.ui.util.rememberSheetProgressiveBlur
import io.github.univers629.millet.ui.vm.SettingsUiState
import io.github.univers629.millet.ui.vm.SettingsViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.layerBackdrop
import io.github.univers629.millet.ui.component.XMilletIcons
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Backup
import top.yukonga.miuix.kmp.icon.symbol.BatteryNew100Normal
import top.yukonga.miuix.kmp.icon.symbol.Clear
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.DisplayBrightness
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Import
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.JumpPrevious
import top.yukonga.miuix.kmp.icon.symbol.MediaMuted
import top.yukonga.miuix.kmp.icon.symbol.OutdoorSports
import top.yukonga.miuix.kmp.icon.symbol.Power
import top.yukonga.miuix.kmp.icon.symbol.Prohibit
import top.yukonga.miuix.kmp.icon.symbol.QuietMode
import top.yukonga.miuix.kmp.icon.symbol.RecordingTape
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.icon.symbol.Reset
import top.yukonga.miuix.kmp.icon.symbol.Save
import top.yukonga.miuix.kmp.icon.symbol.Security2
import top.yukonga.miuix.kmp.icon.symbol.Send
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.Slideshow
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.Timer
import top.yukonga.miuix.kmp.icon.symbol.Translate
import top.yukonga.miuix.kmp.icon.symbol.Update
import top.yukonga.miuix.kmp.icon.symbol.ViewWatchOnWrist
import top.yukonga.miuix.kmp.icon.symbol.Waiting
import top.yukonga.miuix.kmp.icon.symbol.Widget
import top.yukonga.miuix.kmp.icon.symbol.Xiaomi
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 设置页入口：连接 [SettingsViewModel] 与纯展示 [SettingsContent]。
 */
@Composable
fun SettingsRoute(
    themeState: UiThemeState,
    bottomInnerPadding: Dp,
    onOpenAppearance: () -> Unit,
    onOpenOobe: () -> Unit,
    onOpenAbout: () -> Unit,
    /** 系统服务是否已激活；未激活时隐藏「全局策略」整组（策略改不动，显示出来只会误导）。 */
    isActivated: Boolean = true,
) {
    val context = LocalContext.current
    val container = remember(context) { context.appUiContainer }
    val vm: SettingsViewModel = viewModel {
        SettingsViewModel(
            policyRepo = container.policyRepository,
            runtimeRepo = container.runtimeAndAppsRepository,
        )
    }
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        uiState = uiState,
        themeState = themeState,
        bottomInnerPadding = bottomInnerPadding,
        onSetBooleanPref = vm::setBooleanPref,
        onSetDetailedLogging = vm::setDetailedLogging,
        onImportBackupJson = { json -> vm.importBackupJson(context, json) },
        onResetToDefaults = { vm.resetToDefaults(context) },
        onCheckForUpdates = {
            AppUpdateController.checkManually(
                context = context,
                currentVersionCode = BuildConfig.VERSION_CODE,
                currentVersionName = BuildConfig.VERSION_NAME,
            )
        },
        onOpenAppearance = onOpenAppearance,
        onOpenOobe = onOpenOobe,
        onOpenAbout = onOpenAbout,
        isActivated = isActivated,
    )
}

@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    themeState: UiThemeState,
    bottomInnerPadding: Dp,
    onSetBooleanPref: (String, Boolean) -> Unit,
    onSetDetailedLogging: (Boolean) -> Unit,
    onImportBackupJson: suspend (String) -> Boolean,
    onResetToDefaults: suspend () -> Boolean,
    onCheckForUpdates: () -> Unit = {},
    onOpenAppearance: () -> Unit = {},
    onOpenOobe: () -> Unit = {},
    onOpenAbout: () -> Unit,
    /** 系统服务是否已激活；未激活时隐藏「全局策略」整组。 */
    isActivated: Boolean = true,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scrollBehavior = MiuixScrollBehavior()
    val pageListState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.surface

    val prefs = uiState.prefs
    val disableKill = prefs.disableKill
    val disableCharge = prefs.disableCharge
    val disableScreenOnThaw = prefs.disableScreenOnThaw
    val blockPowerSaveWhitelist = prefs.blockAddPowerSaveWhitelistApps
    val freezeDualApp = prefs.freezeDualApp
    val postFreezeCompact = prefs.postFreezeCompact
    val blockBgWake = prefs.blockBgWake
    val deferFrozenPeriodic = prefs.deferFrozenPeriodic
    val lmTakeover = prefs.lmTakeover
    val isLog = prefs.isLog
    val simplifyLog = prefs.simplifyLog
    val enableDoze = prefs.enableDoze
    val skipStateCheck = prefs.skipStateCheck
    val disableMotionListener = prefs.disableMotionListener
    val updateStatus = uiState.updateStatus
    val availableUpdateVersion = uiState.availableUpdateVersion

    var showRebootNotice by remember { mutableStateOf(false) }

    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showCleanupSheet by remember { mutableStateOf(false) }
    var showSendLogDialog by remember { mutableStateOf(false) }
    var showConfigMenu by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val configScope = rememberCoroutineScope()
    val createBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            isLoading = true
            configScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val json = BackupRestoreHelper.exportToJson(context)
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            output.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error(resources.getString(R.string.settings_error_cannot_write_target))
                    }
                    Toast.makeText(context, resources.getString(R.string.settings_toast_backup_saved), Toast.LENGTH_SHORT).show()
                } catch (t: Throwable) {
                    Toast.makeText(context, resources.getString(R.string.settings_toast_save_failed, t.message.orEmpty()), Toast.LENGTH_LONG).show()
                } finally {
                    isLoading = false
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isLoading = true
            configScope.launch {
                try {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            input.bufferedReader(Charsets.UTF_8).readText()
                        }.orEmpty()
                    }
                    if (json.isBlank()) {
                        Toast.makeText(context, resources.getString(R.string.settings_toast_import_failed_empty), Toast.LENGTH_LONG).show()
                        return@launch
                    }
                    val synced = onImportBackupJson(json)
                    val msg = if (synced) {
                        resources.getString(R.string.settings_toast_import_synced)
                    } else {
                        resources.getString(R.string.settings_toast_import_local)
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                } catch (e: Throwable) {
                    Toast.makeText(context, resources.getString(R.string.settings_toast_import_failed, e.message.orEmpty()), Toast.LENGTH_LONG).show()
                } finally {
                    isLoading = false
                }
            }
        }
    }

    if (showRebootNotice) {
        MiuixConfirmDialog(
            show = true,
            title = stringResource(R.string.settings_reboot_title),
            message = stringResource(R.string.settings_reboot_message),
            confirmText = stringResource(R.string.settings_got_it),
            dismissText = null,
            onConfirm = { showRebootNotice = false },
            onDismiss = { showRebootNotice = false }
        )
    }

    if (showResetConfirmDialog) {
        MiuixConfirmDialog(
            show = true,
            title = stringResource(R.string.settings_reset_defaults),
            message = stringResource(R.string.settings_reset_message),
            confirmText = stringResource(R.string.settings_reset_confirm),
            dismissText = stringResource(R.string.settings_cancel),
            onConfirm = {
                showResetConfirmDialog = false
                isLoading = true
                configScope.launch {
                    try {
                        val synced = onResetToDefaults()
                        val msg = if (synced) {
                            resources.getString(R.string.settings_toast_reset_synced)
                        } else {
                            resources.getString(R.string.settings_toast_reset_local)
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    } catch (e: Throwable) {
                        Toast.makeText(context, resources.getString(R.string.settings_toast_reset_failed, e.message.orEmpty()), Toast.LENGTH_LONG).show()
                    } finally {
                        isLoading = false
                    }
                }
            },
            onDismiss = { showResetConfirmDialog = false }
        )
    }

    LoadingDialogMiuix(show = isLoading)

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                MilletTopAppBar(
                    color = barColor,
                    title = stringResource(R.string.settings_title),
                    scrollBehavior = scrollBehavior,
                    contentScrolledSignal = { pageListState.canScrollBackward },
                )
            }
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                state = pageListState,
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = innerPadding,
                overscrollEffect = null
            ) {
                item {
                    SmallTitle(
                        text = stringResource(R.string.settings_section_appearance),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        MilletDropdownPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Theme),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_color_mode),
                            items = listOf(
                                stringResource(R.string.settings_follow_system),
                                stringResource(R.string.settings_color_mode_light),
                                stringResource(R.string.settings_color_mode_dark),
                            ),
                            selectedIndex = themeState.darkMode,
                            onSelectedIndexChange = { themeState.updateDarkMode(it) }
                        )

                        var languageIndex by remember { mutableIntStateOf(AppLanguage.currentIndex(context)) }
                        val followSystemLabel = stringResource(R.string.settings_follow_system)
                        MilletDropdownPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Translate),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_language),
                            items = AppLanguage.nativeNames.mapIndexed { i, name ->
                                if (i == 0) followSystemLabel else name
                            },
                            selectedIndex = languageIndex,
                            onSelectedIndexChange = { idx ->
                                if (idx != languageIndex) {
                                    languageIndex = idx
                                    // 平台会随后重建 Activity，以新语言重新加载界面。
                                    AppLanguage.apply(context, idx)
                                }
                            }
                        )

                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Widget),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_theme_settings),
                            summary = stringResource(R.string.settings_theme_settings_summary),
                            onClick = onOpenAppearance
                        )
                    }

                    if (isActivated) {
                        SmallTitle(text = stringResource(R.string.settings_section_global_policy))
                        val isAndroid14Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            FoldablePreferenceSection(
                                title = stringResource(R.string.settings_millet_policy),
                                summary = stringResource(R.string.settings_enabled_count, listOf(
                                    disableKill,
                                    disableCharge,
                                    disableScreenOnThaw,
                                    blockPowerSaveWhitelist,
                                    freezeDualApp,
                                    postFreezeCompact,
                                ).count { it }, 6),
                                icon = MiuixIcons.Symbol.Xiaomi,
                            ) {
                            SwitchPreference(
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
                                title = stringResource(R.string.settings_disable_kill_title),
                                summary = stringResource(R.string.settings_disable_kill_summary),
                                checked = disableKill,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.DISABLE_KILL, it) }
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Power),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_disable_charge_title),
                                summary = stringResource(R.string.settings_disable_charge_summary),
                                checked = disableCharge,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.DISABLE_CHARGE, it) }
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.DisplayBrightness),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_screen_on_thaw_title),
                                summary = stringResource(R.string.settings_screen_on_thaw_summary),
                                checked = disableScreenOnThaw,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.DISABLE_SCREEN_ON_THAW, it) }
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Prohibit),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_block_whitelist_title),
                                summary = stringResource(R.string.settings_block_whitelist_summary),
                                checked = blockPowerSaveWhitelist,
                                onCheckedChange = {
                                    onSetBooleanPref(PrefsKeys.BLOCK_ADD_POWER_SAVE_WHITELIST_APPS, it)
                                }
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Slideshow),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_dual_app_title),
                                summary = stringResource(R.string.settings_dual_app_summary),
                                checked = freezeDualApp,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.FREEZE_DUAL_APP, it) }
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Clear),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_post_freeze_compact_title),
                                summary = stringResource(R.string.settings_post_freeze_compact_summary),
                                checked = postFreezeCompact,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.POST_FREEZE_COMPACT, it) }
                            )
                            }
                            FoldablePreferenceSection(
                                title = stringResource(R.string.settings_greeze_policy),
                                summary = stringResource(R.string.settings_enabled_count, listOf(
                                    blockBgWake,
                                    deferFrozenPeriodic,
                                    lmTakeover,
                                ).count { it }, 3),
                                icon = XMilletIcons.Snowflake,
                            ) {
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.MediaMuted),
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 8.dp).size(24.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                title = stringResource(R.string.settings_block_bg_wake_title),
                                summary = if (isAndroid14Plus) {
                                    stringResource(R.string.settings_block_bg_wake_summary_14)
                                } else {
                                    stringResource(R.string.settings_block_bg_wake_summary_legacy)
                                },
                                checked = blockBgWake,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.BLOCK_BG_WAKE, it) },
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Waiting),
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 8.dp).size(24.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                title = stringResource(R.string.settings_defer_periodic_title),
                                summary = stringResource(R.string.settings_defer_periodic_summary),
                                checked = deferFrozenPeriodic,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.DEFER_FROZEN_PERIODIC, it) },
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.PlayArrow),
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 8.dp).size(24.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                title = stringResource(R.string.settings_lm_takeover_title),
                                summary = stringResource(R.string.settings_lm_takeover_summary),
                                checked = lmTakeover,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.LM_TAKEOVER, it) },
                            )
                            }
                            FoldablePreferenceSection(
                                title = stringResource(R.string.settings_doze_policy),
                                summary = stringResource(R.string.settings_enabled_count, listOf(enableDoze, skipStateCheck, disableMotionListener).count { it }, 3),
                                icon = MiuixIcons.Symbol.QuietMode,
                            ) {
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Timer),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_enable_doze_title),
                                summary = stringResource(R.string.settings_enable_doze_summary),
                                checked = enableDoze,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.ENABLE_DOZE, it) }
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.JumpPrevious),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_skip_state_check_title),
                                summary = stringResource(R.string.settings_skip_state_check_summary),
                                checked = skipStateCheck,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.SKIP_STATE_CHECK, it) }
                            )
                            SwitchPreference(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.OutdoorSports),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(24.dp),
                                        tint = colorScheme.onBackground
                                    )
                                },
                                title = stringResource(R.string.settings_motion_title),
                                summary = stringResource(R.string.settings_motion_summary),
                                checked = disableMotionListener,
                                onCheckedChange = { onSetBooleanPref(PrefsKeys.DISABLE_MOTION_LISTENER, it) }
                            )
                            }
                        }
                    }

                    SmallTitle(text = stringResource(R.string.settings_section_logs))
                    FoldablePreferenceCard(
                        title = stringResource(R.string.settings_logs_card),
                        summary = stringResource(R.string.settings_enabled_count, listOf(isLog, simplifyLog).count { it }, 2),
                        icon = MiuixIcons.Symbol.ViewWatchOnWrist,
                    ) {
                        SwitchPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Report),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_detailed_log_title),
                            summary = stringResource(R.string.settings_detailed_log_summary),
                            checked = isLog,
                            onCheckedChange = onSetDetailedLogging
                        )
                        SwitchPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.RecordingTape),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_tomb_log_title),
                            summary = stringResource(R.string.settings_tomb_log_summary),
                            checked = simplifyLog,
                            onCheckedChange = {
                                onSetBooleanPref(PrefsKeys.SIMPLIFY_LOG, it)
                                showRebootNotice = true
                            }
                        )
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Send),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_send_log),
                            summary = stringResource(R.string.settings_send_log_summary),
                            onClick = { showSendLogDialog = true }
                        )
                    }

                    SmallTitle(text = stringResource(R.string.settings_section_about))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Backup),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_config_backup),
                            summary = stringResource(R.string.settings_config_backup_summary),
                            onClick = { showConfigMenu = true }
                        )
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Security2),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_permission_wizard),
                            summary = stringResource(R.string.settings_permission_wizard_summary),
                            onClick = onOpenOobe
                        )
                        val updateSummary = when (updateStatus) {
                            AppUpdateStatus.Checking -> stringResource(R.string.settings_update_checking)
                            AppUpdateStatus.Available -> if (!availableUpdateVersion.isNullOrBlank()) {
                                stringResource(R.string.settings_update_available_version, availableUpdateVersion)
                            } else {
                                stringResource(R.string.settings_update_available)
                            }
                            AppUpdateStatus.UpToDate -> stringResource(R.string.settings_update_up_to_date, BuildConfig.VERSION_NAME)
                            AppUpdateStatus.Failed -> stringResource(R.string.settings_update_failed)
                            AppUpdateStatus.Idle -> stringResource(R.string.settings_update_idle)
                        }
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Update),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_check_update),
                            summary = updateSummary,
                            onClick = onCheckForUpdates
                        )
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Info),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onBackground
                                )
                            },
                            title = stringResource(R.string.settings_about_app),
                            summary = "${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE})",
                            onClick = onOpenAbout
                        )
                    }

                    Spacer(Modifier.height(bottomInnerPadding))
                }
            }

            ConfigActionsDialog(
                show = showConfigMenu,
                onDismissRequest = { showConfigMenu = false },
                onBackup = { createBackupLauncher.launch(BugreportHelper.buildBackupFileName()) },
                onRestore = { importLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                onShare = {
                    configScope.launch {
                        isLoading = true
                        try {
                            val file = withContext(Dispatchers.IO) {
                                BugreportHelper.createBackupCacheFile(context)
                            }
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${BuildConfig.APPLICATION_ID}.fileprovider",
                                file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                clipData = ClipData.newRawUri(file.name, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, resources.getString(R.string.settings_share_backup_chooser)))
                        } catch (t: Throwable) {
                            Toast.makeText(context, resources.getString(R.string.settings_toast_share_failed, t.message.orEmpty()), Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onExport = {
                    configScope.launch {
                        isLoading = true
                        try {
                            val name = withContext(Dispatchers.IO) {
                                exportBackupToDownloads(context)
                            }
                            Toast.makeText(context, resources.getString(R.string.settings_toast_exported, name), Toast.LENGTH_SHORT).show()
                        } catch (t: Throwable) {
                            Toast.makeText(context, resources.getString(R.string.settings_toast_export_failed, t.message.orEmpty()), Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onReset = { showResetConfirmDialog = true },
                onCleanupResidue = { showCleanupSheet = true },
            )
            CleanupResidueSheet(
                show = showCleanupSheet,
                onDismissRequest = { showCleanupSheet = false },
                onRunCleanup = { revertBattery, launchUninstall ->
                    showCleanupSheet = false
                    configScope.launch {
                        isLoading = true
                        try {
                            val result = ModuleCleanupHelper.runCleanup(
                                context = context,
                                revertBatteryPolicies = revertBattery,
                                pausePersistence = launchUninstall,
                            )
                            Toast.makeText(context, result.summary, Toast.LENGTH_LONG).show()
                            if (result.success && launchUninstall) {
                                val uninstallIntent = Intent(
                                    Intent.ACTION_DELETE,
                                    Uri.parse("package:${context.packageName}")
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                try { context.startActivity(uninstallIntent) } catch (_: Throwable) {}
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
            )
            SendLogSheet(
                show = showSendLogDialog,
                onDismissRequest = { showSendLogDialog = false },
                onSetLoading = { isLoading = it }
            )
        }
    }
}

@Composable
private fun LoadingDialogMiuix(show: Boolean) {
    OverlayDialog(
        show = show,
        onDismissRequest = { },
        content = {
            DialogBackHandler { }
            val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
            NavigationBackHandler(
                state = navEventState,
                isBackEnabled = true,
                onBackCompleted = { },
            )
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    InfiniteProgressIndicator(
                        color = colorScheme.onBackground
                    )
                    Text(
                        modifier = Modifier.padding(start = 12.dp),
                        text = stringResource(R.string.settings_processing),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    )
}

@Composable
private fun SendLogSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSetLoading: (Boolean) -> Unit,
) {
    LazySheetMount(show = show) { onDismissFinished ->
        SendLogSheetMounted(
            show = show,
            onDismissRequest = onDismissRequest,
            onDismissFinished = onDismissFinished,
            onSetLoading = onSetLoading,
        )
    }
}

@Composable
private fun SendLogSheetMounted(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
    onSetLoading: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gzip")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            onSetLoading(true)
            try {
                withContext(Dispatchers.IO) {
                    val bugreport = BugreportHelper.getBugreportFile(context)
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        bugreport.inputStream().use { input -> input.copyTo(output) }
                    } ?: error(resources.getString(R.string.settings_error_cannot_write_target))
                }
                Toast.makeText(context, resources.getString(R.string.settings_toast_log_saved), Toast.LENGTH_SHORT).show()
            } catch (t: Throwable) {
                Toast.makeText(context, resources.getString(R.string.settings_toast_save_failed, t.message.orEmpty()), Toast.LENGTH_LONG).show()
            } finally {
                onSetLoading(false)
            }
        }
    }

    // 与「配置与备份」同款底部面板：GlassBottomSheet 采样全局弹窗背景源，
    // 关闭背景模糊时 PopupBackdropHolder 为 null，面板自动回退为不透明底色。
    val dismissState = LocalDismissState.current
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val bodyMaxHeight = (screenHeight * 0.66f).coerceIn(280.dp, 580.dp)
    val scrollState = rememberScrollState()
    LaunchedEffect(show) {
        if (show) scrollState.scrollTo(0)
    }
    val backdrop = PopupBackdropHolder.current
    val progressiveBlur = rememberSheetProgressiveBlur(backdrop)

    GlassBottomSheet(
        backdrop = backdrop,
        show = show,
        title = stringResource(R.string.settings_send_log),
        insideMargin = DpSize(20.dp, 8.dp),
        progressiveBlur = progressiveBlur,
        scrollOffset = { scrollState.value.toFloat() },
        endAction = {
            SheetHeaderIconButton(
                progressiveBlur = progressiveBlur,
                icon = MiuixIcons.Symbol.Close1,
                contentDescription = stringResource(R.string.settings_close),
                onClick = {
                    onDismissRequest()
                    dismissState?.invoke()
                },
            )
        },
        onDismissRequest = {
            onDismissRequest()
            dismissState?.invoke()
        },
        onDismissFinished = onDismissFinished,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = bodyMaxHeight + innerPadding.calculateTopPadding())
                    .verticalScroll(scrollState)
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ConfigActionRow(stringResource(R.string.settings_save_log), MiuixIcons.Symbol.Save) {
                    createDocumentLauncher.launch(BugreportHelper.buildBugreportFileName())
                    onDismissRequest()
                }
                ConfigActionRow(stringResource(R.string.settings_send_log), MiuixIcons.Symbol.Share) {
                    scope.launch {
                        onDismissRequest()
                        onSetLoading(true)
                        try {
                            val file = withContext(Dispatchers.IO) {
                                BugreportHelper.getBugreportFile(context)
                            }
                            val uri: Uri = FileProvider.getUriForFile(
                                context,
                                "${BuildConfig.APPLICATION_ID}.fileprovider",
                                file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/gzip"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                clipData = ClipData.newRawUri(file.name, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, resources.getString(R.string.settings_send_log)))
                        } catch (t: Throwable) {
                            Toast.makeText(context, resources.getString(R.string.settings_toast_share_failed, t.message.orEmpty()), Toast.LENGTH_LONG).show()
                        } finally {
                            onSetLoading(false)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    text = stringResource(R.string.settings_cancel),
                    onClick = {
                        onDismissRequest()
                        dismissState?.invoke()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
@Composable
private fun ConfigActionsDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onReset: () -> Unit,
    onCleanupResidue: () -> Unit,
) {
    LazySheetMount(show = show) { onDismissFinished ->
        ConfigActionsDialogMounted(
            show = show,
            onDismissRequest = onDismissRequest,
            onDismissFinished = onDismissFinished,
            onBackup = onBackup,
            onRestore = onRestore,
            onShare = onShare,
            onExport = onExport,
            onReset = onReset,
            onCleanupResidue = onCleanupResidue,
        )
    }
}

@Composable
private fun ConfigActionsDialogMounted(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onReset: () -> Unit,
    onCleanupResidue: () -> Unit,
) {
    // 与「运行环境与服务检测」同款底部面板：GlassBottomSheet 采样全局弹窗背景源，
    // 关闭背景模糊时 PopupBackdropHolder 为 null，面板自动回退为不透明底色。
    val dismissState = LocalDismissState.current
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val bodyMaxHeight = (screenHeight * 0.66f).coerceIn(280.dp, 580.dp)
    val scrollState = rememberScrollState()
    LaunchedEffect(show) {
        if (show) scrollState.scrollTo(0)
    }
    val backdrop = PopupBackdropHolder.current
    val progressiveBlur = rememberSheetProgressiveBlur(backdrop)

    GlassBottomSheet(
        backdrop = backdrop,
        show = show,
        title = stringResource(R.string.settings_config_backup),
        // 20dp：标题、右上关闭按钮与整段行内容都跟着向内收，不再贴屏幕边缘。
        insideMargin = DpSize(20.dp, 8.dp),
        progressiveBlur = progressiveBlur,
        scrollOffset = { scrollState.value.toFloat() },
        endAction = {
            SheetHeaderIconButton(
                progressiveBlur = progressiveBlur,
                icon = MiuixIcons.Symbol.Close1,
                contentDescription = stringResource(R.string.settings_close),
                onClick = {
                    onDismissRequest()
                    dismissState?.invoke()
                },
            )
        },
        onDismissRequest = {
            onDismissRequest()
            dismissState?.invoke()
        },
        onDismissFinished = onDismissFinished,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = bodyMaxHeight + innerPadding.calculateTopPadding())
                    .verticalScroll(scrollState)
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ConfigActionRow(stringResource(R.string.settings_backup_config), MiuixIcons.Symbol.Backup) {
                    onDismissRequest()
                    onBackup()
                }
                ConfigActionRow(stringResource(R.string.settings_restore_config), MiuixIcons.Symbol.Import) {
                    onDismissRequest()
                    onRestore()
                }
                ConfigActionRow(stringResource(R.string.settings_share_backup), MiuixIcons.Symbol.Share) {
                    onDismissRequest()
                    onShare()
                }
                ConfigActionRow(stringResource(R.string.settings_export_downloads), MiuixIcons.Symbol.Download) {
                    onDismissRequest()
                    onExport()
                }
                ConfigActionRow(stringResource(R.string.settings_reset_defaults), MiuixIcons.Symbol.Reset) {
                    onDismissRequest()
                    onReset()
                }
                ConfigActionRow(stringResource(R.string.settings_cleanup_residue_action), MiuixIcons.Symbol.Clear) {
                    onDismissRequest()
                    onCleanupResidue()
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    text = stringResource(R.string.settings_cancel),
                    onClick = {
                        onDismissRequest()
                        dismissState?.invoke()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CleanupResidueSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onRunCleanup: (revertBatteryPolicies: Boolean, launchUninstall: Boolean) -> Unit,
) {
    LazySheetMount(show = show) { onDismissFinished ->
        CleanupResidueSheetMounted(
            show = show,
            onDismissRequest = onDismissRequest,
            onDismissFinished = onDismissFinished,
            onRunCleanup = onRunCleanup,
        )
    }
}

@Composable
private fun CleanupResidueSheetMounted(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
    onRunCleanup: (revertBatteryPolicies: Boolean, launchUninstall: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val trackedBatteryCount = remember(show) {
        if (show) BatteryPolicyJournal.readAll(context).size else 0
    }
    var revertBattery by remember(show) { mutableStateOf(trackedBatteryCount > 0) }
    val scrollState = rememberScrollState()
    LaunchedEffect(show) {
        if (show) scrollState.scrollTo(0)
    }
    val configuration = LocalConfiguration.current
    val bodyMaxHeight = (configuration.screenHeightDp.dp * 0.56f).coerceIn(220.dp, 460.dp)
    val backdrop = PopupBackdropHolder.current
    val progressiveBlur = rememberSheetProgressiveBlur(backdrop)

    GlassBottomSheet(
        backdrop = backdrop,
        show = show,
        title = stringResource(R.string.settings_cleanup_residue),
        insideMargin = DpSize(20.dp, 8.dp),
        progressiveBlur = progressiveBlur,
        scrollOffset = { scrollState.value.toFloat() },
        endAction = {
            val dismissState = LocalDismissState.current
            SheetHeaderIconButton(
                progressiveBlur = progressiveBlur,
                icon = MiuixIcons.Symbol.Close1,
                contentDescription = stringResource(R.string.settings_close),
                onClick = {
                    onDismissRequest()
                    dismissState?.invoke()
                },
            )
        },
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
    ) { innerPadding ->
        val dismissState = LocalDismissState.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = bodyMaxHeight + innerPadding.calculateTopPadding())
                    .verticalScroll(scrollState)
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_cleanup_description),
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    SwitchPreference(
                        title = stringResource(R.string.settings_cleanup_revert_title),
                        summary = if (trackedBatteryCount > 0) {
                            pluralStringResource(R.plurals.settings_cleanup_revert_tracked, trackedBatteryCount, trackedBatteryCount)
                        } else {
                            stringResource(R.string.settings_cleanup_revert_none)
                        },
                        checked = revertBattery,
                        enabled = trackedBatteryCount > 0,
                        onCheckedChange = { revertBattery = it },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = stringResource(R.string.settings_cleanup_only),
                    onClick = {
                        dismissState?.invoke()
                        onRunCleanup(revertBattery, false)
                    },
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(R.string.settings_cleanup_uninstall),
                    onClick = {
                        dismissState?.invoke()
                        onRunCleanup(revertBattery, true)
                    },
                    modifier = Modifier.weight(1f),
                    colors = top.yukonga.miuix.kmp.basic.ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

@Composable
private fun ConfigActionRow(
    title: String,
    icon: VariableSymbol,
    onClick: () -> Unit,
) {
    ArrowPreference(
        title = title,
        startAction = {
            Icon(
                painter = rememberSymbolPainter(icon),
                contentDescription = null,
                modifier = Modifier.padding(end = 16.dp).size(24.dp),
                tint = colorScheme.onSurface,
            )
        },
        onClick = onClick,
        // 面板自身已留 20dp 内边距，行再固定 8dp：图标 / 标题 / 右侧箭头合计距屏幕边约 28dp。
        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 14.dp),
    )
}

/** 把配置 JSON 写入系统下载目录，返回文件名；失败抛异常并回收半成品 MediaStore 记录。 */
private fun exportBackupToDownloads(context: Context): String {
    val fileName = BugreportHelper.buildBackupFileName()
    val json = BackupRestoreHelper.exportToJson(context)
    val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
        put(MediaStore.Downloads.MIME_TYPE, "application/json")
        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.Downloads.IS_PENDING, 1)
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        ?: error(context.getString(R.string.settings_error_cannot_create_download))
    try {
        resolver.openOutputStream(uri)?.use { output ->
            output.write(json.toByteArray(Charsets.UTF_8))
        } ?: error(context.getString(R.string.settings_error_cannot_write_download))
        val finishValues = ContentValues().apply {
            put(MediaStore.Downloads.IS_PENDING, 0)
        }
        resolver.update(uri, finishValues, null, null)
        return fileName
    } catch (t: Throwable) {
        try {
            resolver.delete(uri, null, null)
        } catch (_: Throwable) {
        }
        throw t
    }
}
