package io.github.univers629.millet.ui.screen
import io.github.univers629.millet.ui.util.MilletListPopup
import io.github.univers629.millet.ui.util.MilletMenuItem
import io.github.univers629.millet.ui.util.rememberMenuAnchor
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import io.github.univers629.millet.ui.util.PopupBackdropHolder
import io.github.univers629.millet.ui.util.MilletTopAppBar
import io.github.univers629.millet.ui.util.BarIconButton
import io.github.univers629.millet.ui.util.LazySheetMount
import io.github.univers629.millet.ui.util.rememberSheetProgressiveBlur
import io.github.univers629.millet.ui.util.sheetScrollOffsetPx

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.univers629.millet.R
import io.github.univers629.millet.ui.util.txt
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.univers629.millet.core.OomProtectLevel
import io.github.univers629.millet.core.PolicyFlag
import io.github.univers629.millet.core.PolicyRules
import io.github.univers629.millet.core.PolicyTemplate
import io.github.univers629.millet.core.PolicyTemplateCodec
import io.github.univers629.millet.ui.component.AppIconImage
import io.github.univers629.millet.ui.component.FlatSquircleRowCard
import io.github.univers629.millet.ui.component.ListLoadingIndicator
import io.github.univers629.millet.ui.component.MiuixConfirmDialog
import io.github.univers629.millet.ui.component.StatusTagMiuix
import io.github.univers629.millet.ui.component.WarningCard
import io.github.univers629.millet.ui.component.WarningLevel
import io.github.univers629.millet.ui.component.rememberListRevealAlpha
import io.github.univers629.millet.ui.component.rememberTransitionSettledListReady
import io.github.univers629.millet.ui.di.appUiContainer
import io.github.univers629.millet.ui.theme.LocalEnableBlur
import io.github.univers629.millet.ui.util.BlurredBar
import io.github.univers629.millet.ui.util.PolicyTemplateApplier
import io.github.univers629.millet.ui.util.rememberBlurBackdrop
import io.github.univers629.millet.ui.vm.PolicyPickerUiState
import io.github.univers629.millet.ui.vm.PolicyTemplateDetailViewModel
import io.github.univers629.millet.ui.vm.PolicyTemplatesViewModel
import io.github.univers629.millet.ui.vm.TemplatePickerCandidate
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.ListView
import top.yukonga.miuix.kmp.icon.symbol.MoreCircle
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.derivedStateOf
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop

// ============================================================================================
// 通用二级页骨架
// ============================================================================================

/**
 * 策略相关二级页的统一骨架：毛玻璃顶栏 + 返回键 + 可滚动列表。
 *
 * 与 `AppProfileScreenMiuix` 的结构保持一致，转场与侧滑返回仍由宿主的 `NavDisplay` 负责。
 */
@Composable
internal fun PolicySubPageScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    popupContent: @Composable () -> Unit = {},
    bottomContent: (@Composable (backdrop: Backdrop, contentUnderTopBar: Boolean) -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val subPageListState = rememberLazyListState()
    // 这一页内容常不满一屏，列表本身滚不动；此时「正在拖动」是页面唯一能提供的重叠信号，
    // 与 OOBE 权限页同一套兜底：已滚过顶部 || 正在拖动，静止时仍是纯图标。
    // 但只认「向上推内容」这一侧：下拉（含顶部回弹）时顶栏按钮不该浮起圆形液态玻璃。
    // 方向由挂在列表上的探针从 nested scroll 的 preScroll 里读，探针只观察不消费。
    var dragUp by remember { mutableStateOf(false) }
    val dragDirectionProbe = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y < 0f) dragUp = true else if (available.y > 0f) dragUp = false
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset = Offset.Zero
        }
    }
    val contentScrolled = {
        subPageListState.canScrollBackward || (subPageListState.isScrollInProgress && dragUp)
    }
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.surface
    val fallbackTabBackdrop = if (bottomContent != null && backdrop == null) rememberLayerBackdrop() else null

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                MilletTopAppBar(
                    color = barColor,
                    title = title,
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
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                    contentScrolledSignal = contentScrolled,
                    bottomContent = {
                        if (bottomContent != null) {
                            val contentUnderTopBar by remember(subPageListState) {
                                derivedStateOf { contentScrolled() }
                            }
                            val tabBackdrop = backdrop ?: fallbackTabBackdrop!!
                            bottomContent.invoke(tabBackdrop, blurActive && contentUnderTopBar)
                        }
                    },
                )
                popupContent()
            }
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                state = subPageListState,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(top = 12.dp)
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    // 探针放在链条最内层：先于任何父级消费看到完整的用户位移，方向判断不受 overscroll /
                    // scrollBehavior 的消费影响；它自身不消费（全部返回 Offset.Zero）。
                    .nestedScroll(dragDirectionProbe),
                contentPadding = innerPadding,
                overscrollEffect = null
            ) {
                content()
                item(key = "policy_sub_page_bottom") {
                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() +
                                24.dp
                        )
                    )
                }
            }
        }
    }
}

/** 应用行：图标 + 名称 + 副标题 + 可选尾随内容，策略页内统一使用。 */
@Composable
internal fun PolicyAppRowCard(
    app: InstalledAppUiModel,
    subtitle: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp)
        .padding(bottom = 10.dp)
    val cardMargin = PaddingValues(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)
    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(
                iconSource = app.iconSource,
                label = app.appName,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(42.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app.appName,
                        fontWeight = FontWeight(550),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (app.isDualApp) {
                        Spacer(Modifier.width(6.dp))
                        StatusTagMiuix(
                            label = stringResource(R.string.policy_tag_dual_app),
                            backgroundColor = colorScheme.tertiaryContainer,
                            contentColor = colorScheme.onTertiaryContainer
                        )
                    }
                }
                Text(
                    text = txt(subtitle),
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    maxLines = 1
                )
            }
            trailing()
        }
    }
    FlatSquircleRowCard(
        modifier = cardModifier,
        onClick = onClick,
        insideMargin = cardMargin,
    ) {
        rowContent()
    }
}

@Composable
private fun oomTemplateLabel(level: OomProtectLevel?): String = when (level) {
    null -> stringResource(R.string.policy_oom_no_change)
    OomProtectLevel.OFF -> txt(OomProtectLevel.OFF.label)
    OomProtectLevel.MODERATE -> txt(OomProtectLevel.MODERATE.shortLabel)
    OomProtectLevel.STRONG -> txt(OomProtectLevel.STRONG.shortLabel)
}

private fun applyResultMessage(
    context: Context,
    describeChanged: (Int) -> String,
    result: PolicyTemplateApplier.Result,
): String = buildString {
    val res = context.resources
    append(describeChanged(result.changed))
    if (result.unchanged > 0) {
        append(res.getQuantityString(R.plurals.policy_apply_result_unchanged, result.unchanged, result.unchanged))
    }
    if (result.skipped > 0) {
        append(res.getQuantityString(R.plurals.policy_apply_result_skipped, result.skipped, result.skipped))
    }
    if (result.pendingBatterySync > 0) {
        append(
            res.getQuantityString(
                R.plurals.policy_apply_result_battery_sync,
                result.pendingBatterySync,
                result.pendingBatterySync,
            )
        )
    }
}

// ============================================================================================
// 模板总览页
// ============================================================================================

/**
 * 策略模板总览页入口：连接 [PolicyTemplatesViewModel] 与纯展示 [PolicyTemplatesContent]。
 */
@Composable
fun PolicyTemplatesRoute(
    onBack: () -> Unit,
    onOpenTemplate: (String) -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val container = remember(context) { context.appUiContainer }
    val vm: PolicyTemplatesViewModel = viewModel {
        PolicyTemplatesViewModel(
            policyRepo = container.policyRepository,
            runtimeRepo = container.runtimeAndAppsRepository,
        )
    }
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    PolicyTemplatesContent(
        templates = uiState.templates,
        usageByTemplate = uiState.usageByTemplate,
        onBack = onBack,
        onOpenTemplate = onOpenTemplate,
        onSaveNewTemplate = { name, flags, oomLevel ->
            val saved = vm.createCustomTemplate(name, flags, oomLevel)
            if (saved != null) {
                Toast.makeText(context, resources.getString(R.string.policy_toast_template_created, context.txt(saved.name)), Toast.LENGTH_SHORT).show()
                onOpenTemplate(saved.id)
            } else {
                Toast.makeText(context, resources.getString(R.string.policy_toast_template_save_failed), Toast.LENGTH_SHORT).show()
            }
        },
    )
}

@Composable
fun PolicyTemplatesContent(
    templates: List<PolicyTemplate>,
    usageByTemplate: Map<String, Int>,
    onBack: () -> Unit,
    onOpenTemplate: (String) -> Unit,
    onSaveNewTemplate: (name: String, flags: Set<PolicyFlag>, oomLevel: OomProtectLevel?) -> Unit,
) {
    var showEditor by remember { mutableStateOf(false) }
    val builtInTemplates = remember(templates) { templates.filter { it.builtIn } }
    val customTemplates = remember(templates) { templates.filterNot { it.builtIn } }

    PolicySubPageScaffold(
        title = stringResource(R.string.policy_templates_title),
        onBack = onBack,
        actions = {
            BarIconButton(
                icon = MiuixIcons.Symbol.Add,
                contentDescription = stringResource(R.string.policy_new_custom_template),
                onClick = { showEditor = true },
            )
        }
    ) {
        item(key = "presets") {
            SmallTitle(text = stringResource(R.string.policy_preset_templates))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp)
            ) {
                builtInTemplates.forEach { template ->
                    TemplateArrowRow(
                        template = template,
                        usage = usageByTemplate[template.id] ?: 0,
                        onClick = { onOpenTemplate(template.id) }
                    )
                }
            }
        }

        item(key = "customs") {
            SmallTitle(text = stringResource(R.string.policy_custom_templates))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp)
            ) {
                customTemplates.forEach { template ->
                    TemplateArrowRow(
                        template = template,
                        usage = usageByTemplate[template.id] ?: 0,
                        onClick = { onOpenTemplate(template.id) }
                    )
                }
                ArrowPreference(
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(24.dp),
                            tint = colorScheme.primary
                        )
                    },
                    title = stringResource(R.string.policy_new_custom_template),
                    summary = stringResource(R.string.policy_new_custom_template_summary),
                    onClick = { showEditor = true }
                )
            }
        }
    }

    PolicyTemplateEditorSheet(
        show = showEditor,
        initial = null,
        existingTemplates = templates,
        onDismiss = { showEditor = false },
        onSave = { name, flags, oomLevel ->
            showEditor = false
            onSaveNewTemplate(name, flags, oomLevel)
        }
    )
}

@Composable
private fun TemplateArrowRow(
    template: PolicyTemplate,
    usage: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.ListView),
            contentDescription = null,
            modifier = Modifier
                .padding(end = 16.dp)
                .size(24.dp),
            tint = colorScheme.onBackground,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = txt(template.name),
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                template.badge?.let { badge ->
                    StatusTagMiuix(
                        label = txt(badge),
                        backgroundColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                        fontSize = 10.sp,
                    )
                }
            }
            Text(
                text = txt(PolicyFlag.describe(template.flags, template.oomLevel)),
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Text(
            text = if (usage > 0) pluralStringResource(R.plurals.policy_template_usage, usage, usage) else stringResource(R.string.policy_template_unused),
            fontSize = 13.sp,
            color = if (usage > 0) colorScheme.primary else colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(end = 4.dp),
        )
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
            contentDescription = null,
            tint = colorScheme.onSurfaceVariantActions,
            modifier = Modifier.size(16.dp),
        )
    }
}

// ============================================================================================
// 模板子页面
// ============================================================================================

/**
 * 策略模板详情页入口：连接按 `templateId` 作用域化的 [PolicyTemplateDetailViewModel]。
 */
@Composable
fun PolicyTemplateDetailRoute(
    templateId: String,
    onBack: () -> Unit,
    onOpenAppProfile: (InstalledAppUiModel) -> Unit,
) {
    val context = LocalContext.current
    val container = remember(context) { context.appUiContainer }
    val vm: PolicyTemplateDetailViewModel = viewModel(key = templateId) {
        PolicyTemplateDetailViewModel(
            templateId = templateId,
            policyRepo = container.policyRepository,
            runtimeRepo = container.runtimeAndAppsRepository,
        )
    }
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val pickerUiState by vm.pickerUiState.collectAsStateWithLifecycle()

    PolicyTemplateDetailContent(
        template = uiState.template,
        allTemplates = uiState.allTemplates,
        users = uiState.users,
        pickerUiState = pickerUiState,
        onBack = onBack,
        onOpenAppProfile = onOpenAppProfile,
        onSetPickerOpen = vm::setPickerOpen,
        onPickerQueryChange = vm::setPickerQuery,
        onTogglePickerIncludeSystem = vm::togglePickerIncludeSystem,
        onApplyFlags = { targets, flags, oomLevel -> vm.applyTemplate(context, targets, flags, oomLevel) },
        onSaveTemplate = vm::saveCustomTemplate,
        onDeleteTemplate = vm::deleteCustomTemplate,
    )
}

@Composable
private fun PolicyTemplateDetailContent(
    template: PolicyTemplate?,
    allTemplates: List<PolicyTemplate>,
    users: List<InstalledAppUiModel>,
    pickerUiState: PolicyPickerUiState,
    onBack: () -> Unit,
    onOpenAppProfile: (InstalledAppUiModel) -> Unit,
    onSetPickerOpen: (Boolean) -> Unit,
    onPickerQueryChange: (String) -> Unit,
    onTogglePickerIncludeSystem: () -> Unit,
    onApplyFlags: (List<InstalledAppUiModel>, Set<PolicyFlag>, OomProtectLevel?) -> PolicyTemplateApplier.Result,
    onSaveTemplate: (name: String, flags: Set<PolicyFlag>, oomLevel: OomProtectLevel?) -> PolicyTemplate?,
    onDeleteTemplate: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    if (template == null) {
        PolicySubPageScaffold(title = stringResource(R.string.policy_templates_title), onBack = onBack) {
            item(key = "missing") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    onClick = onBack,
                    showIndication = true
                ) {
                    BasicComponent(
                        title = stringResource(R.string.policy_template_missing),
                        summary = stringResource(R.string.policy_template_missing_summary)
                    )
                }
            }
        }
        return
    }

    var showPicker by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingRemoval by remember { mutableStateOf<List<InstalledAppUiModel>?>(null) }
    var pendingResync by remember { mutableStateOf<Triple<List<InstalledAppUiModel>, Set<PolicyFlag>, OomProtectLevel?>?>(null) }
    val usersReady = rememberTransitionSettledListReady()
    val usersAlpha = rememberListRevealAlpha(usersReady)
    val closeIconPainter = rememberSymbolPainter(MiuixIcons.Symbol.Close1)

    fun openPicker() {
        onSetPickerOpen(true)
        showPicker = true
    }

    fun closePicker() {
        showPicker = false
        onSetPickerOpen(false)
    }

    fun applyTo(
        targets: List<InstalledAppUiModel>,
        flags: Set<PolicyFlag>,
        oomLevel: OomProtectLevel?,
        describeChanged: (Int) -> String,
    ) {
        if (targets.isEmpty()) return
        val result = onApplyFlags(targets, flags, oomLevel)
        Toast.makeText(context, applyResultMessage(context, describeChanged, result), Toast.LENGTH_LONG).show()
    }

    val showTopPopup = remember { mutableStateOf(false) }
    val menuAnchor = rememberMenuAnchor()
    PolicySubPageScaffold(
        title = txt(template.name),
        onBack = onBack,
        actions = {
            if (!template.builtIn) {
                BarIconButton(
                    icon = MiuixIcons.Symbol.MoreCircle,
                    contentDescription = stringResource(R.string.policy_template_actions),
                    onClick = { showTopPopup.value = true },
                    holdDownState = showTopPopup.value,
                    anchor = menuAnchor,
                )
            }
        },
        popupContent = {
            if (!template.builtIn) {
                MilletListPopup(
                    show = showTopPopup.value,
                    anchor = menuAnchor,
                    onDismissRequest = { showTopPopup.value = false },
                    content = {
                        val items = listOf(stringResource(R.string.policy_edit_template), stringResource(R.string.policy_delete_template))
                        items.forEachIndexed { idx, text ->
                            MilletMenuItem(
                                text = text,
                                optionSize = items.size,
                                index = idx,
                                onSelectedIndexChange = {
                                    showTopPopup.value = false
                                    when (idx) {
                                        0 -> showEditor = true
                                        1 -> showDeleteConfirm = true
                                    }
                                }
                            )
                        }
                    }
                )
            }
        }
    ) {
        // 1. 模板头部
        item(key = "header") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
                insideMargin = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.secondaryContainerVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.ListView),
                            contentDescription = null,
                            tint = colorScheme.onSecondaryContainerVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = txt(template.name),
                                fontSize = 17.sp,
                                fontWeight = FontWeight(600),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            template.badge?.let { badge ->
                                StatusTagMiuix(
                                    label = txt(badge),
                                    backgroundColor = colorScheme.primaryContainer,
                                    contentColor = colorScheme.onPrimaryContainer,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusTagMiuix(
                                label = if (template.builtIn) stringResource(R.string.policy_tag_preset) else stringResource(R.string.policy_tag_custom),
                                backgroundColor = colorScheme.secondaryContainerVariant,
                                contentColor = colorScheme.onSecondaryContainerVariant
                            )
                            StatusTagMiuix(
                                label = pluralStringResource(R.plurals.policy_template_in_use, users.size, users.size),
                                backgroundColor = if (users.isEmpty()) Color.Transparent else colorScheme.primary,
                                contentColor = if (users.isEmpty()) colorScheme.onSurfaceVariantSummary else colorScheme.onPrimary,
                                borderColor = if (users.isEmpty()) colorScheme.outline else null
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = txt(template.description),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colorScheme.onSurfaceVariantSummary
                )
            }
        }

        // 2. 风险提示
        item(key = "warnings") {
            if (PolicyFlag.WHITE in template.flags) {
                WarningCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                    message = stringResource(R.string.policy_template_warning_white),
                    level = WarningLevel.Notice
                )
            }
            if (PolicyFlag.IGNORE_NETWORK_WAKE in template.flags) {
                WarningCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                    message = stringResource(R.string.policy_template_warning_ignore_network),
                    level = WarningLevel.Notice
                )
            }
        }

        // 3. 包含的策略
        item(key = "flags") {
            SmallTitle(text = stringResource(R.string.policy_template_included))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 6.dp)
            ) {
                PolicyFlag.entries.forEach { flag ->
                    val on = flag in template.flags
                    BasicComponent(
                        title = txt(flag.label),
                        summary = txt(flag.summary),
                        endActions = {
                            StatusTagMiuix(
                                label = if (on) stringResource(R.string.policy_state_on) else stringResource(R.string.policy_state_off),
                                backgroundColor = if (on) colorScheme.primary else Color.Transparent,
                                contentColor = if (on) colorScheme.onPrimary else colorScheme.onSurfaceVariantSummary,
                                borderColor = if (on) null else colorScheme.outline,
                                fontSize = 10.sp
                            )
                        }
                    )
                }
                BasicComponent(
                    title = stringResource(R.string.policy_oom_title),
                    summary = if (template.oomLevel == null) {
                        stringResource(R.string.policy_template_oom_keep)
                    } else {
                        stringResource(R.string.policy_template_oom_set, oomTemplateLabel(template.oomLevel))
                    },
                    endActions = {
                        val specifiesOom = template.oomLevel != null
                        StatusTagMiuix(
                            label = oomTemplateLabel(template.oomLevel),
                            backgroundColor = if (specifiesOom) colorScheme.secondaryContainerVariant else Color.Transparent,
                            contentColor = if (specifiesOom) colorScheme.onSecondaryContainerVariant else colorScheme.onSurfaceVariantSummary,
                            borderColor = if (specifiesOom) null else colorScheme.outline,
                            fontSize = 10.sp
                        )
                    }
                )
            }
            Text(
                text = stringResource(R.string.policy_template_off_removed_hint),
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        // 4. 批量操作
        item(key = "actions") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    text = stringResource(R.string.policy_remove_all),
                    onClick = { pendingRemoval = users },
                    enabled = users.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = ::openPicker,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary()
                ) {
                    Text(
                        text = stringResource(R.string.policy_batch_apply),
                        color = colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 5. 正在使用的应用
        item(key = "users_title") {
            SmallTitle(text = stringResource(R.string.policy_template_users_title, users.size))
        }
        if (!usersReady) {
            item(key = "users_loading", contentType = "loading") {
                ListLoadingIndicator(label = null)
            }
        } else if (users.isEmpty()) {
            item(key = "users_empty") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    onClick = ::openPicker,
                    showIndication = true
                ) {
                    BasicComponent(
                        title = stringResource(R.string.policy_template_no_users),
                        summary = stringResource(R.string.policy_template_no_users_summary)
                    )
                }
            }
        } else {
            items(
                items = users,
                key = { "user:${it.packageName}:${it.uid}" },
                contentType = { "template_user_card" },
            ) { app ->
                PolicyAppRowCard(
                    app = app,
                    subtitle = if (app.isDualApp) "${app.packageName} · UID ${app.uid}" else app.packageName,
                    onClick = { onOpenAppProfile(app) },
                    modifier = Modifier.graphicsLayer { alpha = usersAlpha.value },
                    trailing = {
                        IconButton(
                            onClick = { pendingRemoval = listOf(app) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                painter = closeIconPainter,
                                contentDescription = stringResource(R.string.policy_remove_policy),
                                tint = colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
            }
        }
    }

    PolicyAppPickerSheet(
        show = showPicker,
        template = template,
        pickerUiState = pickerUiState,
        onQueryChange = onPickerQueryChange,
        onToggleIncludeSystem = onTogglePickerIncludeSystem,
        onDismiss = ::closePicker,
        onConfirm = { selected ->
            closePicker()
            applyTo(selected, template.flags, template.oomLevel) {
                context.resources.getQuantityString(R.plurals.policy_applied_to, it, context.txt(template.name), it)
            }
        }
    )

    PolicyTemplateEditorSheet(
        show = showEditor,
        initial = template,
        existingTemplates = allTemplates,
        onDismiss = { showEditor = false },
        onSave = { name, flags, oomLevel ->
            showEditor = false
            val previousUsers = users
            val saved = onSaveTemplate(name, flags, oomLevel)
            if (saved == null) {
                Toast.makeText(context, resources.getString(R.string.policy_toast_template_save_failed), Toast.LENGTH_SHORT).show()
            } else {
                if ((saved.flags != template.flags || saved.oomLevel != template.oomLevel) && previousUsers.isNotEmpty()) {
                    // 组合变了：已套用旧组合的应用不会自动跟随，交给用户决定是否同步。
                    pendingResync = Triple(previousUsers, saved.flags, saved.oomLevel)
                } else {
                    Toast.makeText(context, resources.getString(R.string.policy_toast_template_saved), Toast.LENGTH_SHORT).show()
                }
            }
        }
    )

    val removal = pendingRemoval
    val removalCount = removal?.size ?: 0
    val removalMain = pluralStringResource(R.plurals.policy_remove_dialog_message, removalCount, removalCount)
    val removalOomNote = stringResource(R.string.policy_remove_dialog_oom_note)
    val removalWhiteNote = stringResource(R.string.policy_remove_dialog_white_note)
    MiuixConfirmDialog(
        show = removal != null,
        title = stringResource(R.string.policy_remove_policy),
        message = buildString {
            append(removalMain)
            if (template.oomLevel != null && template.oomLevel != OomProtectLevel.OFF) {
                append(removalOomNote)
            }
            if (PolicyFlag.WHITE in template.flags) append(removalWhiteNote)
        },
        confirmText = stringResource(R.string.policy_remove),
        onConfirm = {
            val targets = removal.orEmpty()
            pendingRemoval = null
            val resetOom = if (template.oomLevel != null && template.oomLevel != OomProtectLevel.OFF) {
                OomProtectLevel.OFF
            } else {
                null
            }
            applyTo(targets, emptySet(), resetOom) {
                context.resources.getQuantityString(R.plurals.policy_removed_from, it, it)
            }
        },
        onDismiss = { pendingRemoval = null }
    )

    val resync = pendingResync
    MiuixConfirmDialog(
        show = resync != null,
        title = stringResource(R.string.policy_resync_dialog_title),
        message = (resync?.first?.size ?: 0).let { n ->
            pluralStringResource(R.plurals.policy_resync_dialog_message, n, n)
        },
        confirmText = stringResource(R.string.policy_sync),
        dismissText = stringResource(R.string.policy_not_now),
        onConfirm = {
            val pending = resync
            pendingResync = null
            if (pending != null) {
                applyTo(pending.first, pending.second, pending.third) {
                    context.resources.getQuantityString(R.plurals.policy_synced_to, it, it)
                }
            }
        },
        onDismiss = { pendingResync = null }
    )

    MiuixConfirmDialog(
        show = showDeleteConfirm,
        title = stringResource(R.string.policy_delete_template),
        message = stringResource(R.string.policy_delete_template_message, txt(template.name)),
        confirmText = stringResource(R.string.policy_delete),
        onConfirm = {
            showDeleteConfirm = false
            onDeleteTemplate()
            onBack()
        },
        onDismiss = { showDeleteConfirm = false }
    )
}

// ============================================================================================
// 编辑器 BottomSheet
// ============================================================================================

/**
 * 自定义模板编辑器。
 *
 * 开关联动全部经由 [PolicyRules.toggle]，与应用配置页逐条一致；依附强制冻结的三项
 * 在强制冻结关闭时禁用，和配置页的折叠区行为对应。
 */
@Composable
internal fun PolicyTemplateEditorSheet(
    show: Boolean,
    initial: PolicyTemplate?,
    existingTemplates: List<PolicyTemplate>,
    onDismiss: () -> Unit,
    onSave: (name: String, flags: Set<PolicyFlag>, oomLevel: OomProtectLevel?) -> Unit,
) {
    LazySheetMount(show = show) { onDismissFinished ->
        PolicyTemplateEditorSheetMounted(
            show = show,
            initial = initial,
            existingTemplates = existingTemplates,
            onDismiss = onDismiss,
            onDismissFinished = onDismissFinished,
            onSave = onSave,
        )
    }
}

@Composable
private fun PolicyTemplateEditorSheetMounted(
    show: Boolean,
    initial: PolicyTemplate?,
    existingTemplates: List<PolicyTemplate>,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit,
    onSave: (name: String, flags: Set<PolicyFlag>, oomLevel: OomProtectLevel?) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var flags by remember { mutableStateOf(initial?.flags.orEmpty()) }
    var oomLevel by remember { mutableStateOf(initial?.oomLevel) }
    LaunchedEffect(show, initial?.id) {
        if (show) {
            name = initial?.name.orEmpty()
            flags = initial?.flags.orEmpty()
            oomLevel = initial?.oomLevel
        }
    }

    val effectiveOom = if (PolicyFlag.WHITE in flags && oomLevel != null && oomLevel != OomProtectLevel.OFF) {
        OomProtectLevel.OFF
    } else {
        oomLevel
    }
    val context = LocalContext.current
    val trimmed = name.trim()
    val others = existingTemplates.filter { it.id != initial?.id }
    // 内置模板名称是 Tx 编码，按当前语言解析后再比对，避免与界面上看到的名称重名。
    val duplicateName = others.firstOrNull { it.name == trimmed || context.txt(it.name) == trimmed }
    val sameCombo = others.firstOrNull { flags.isNotEmpty() && it.flags == flags && it.oomLevel == effectiveOom }
    val blockingError = when {
        trimmed.isEmpty() -> stringResource(R.string.policy_editor_error_empty_name)
        duplicateName != null -> stringResource(R.string.policy_editor_error_duplicate, txt(duplicateName.name))
        flags.isEmpty() -> stringResource(R.string.policy_editor_error_no_flag)
        else -> null
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(show) {
        if (show) scrollState.scrollTo(0)
    }
    val backdrop = PopupBackdropHolder.current
    val progressiveBlur = rememberSheetProgressiveBlur(backdrop)

    GlassBottomSheet(
        backdrop = backdrop,
        show = show,
        title = if (initial == null) stringResource(R.string.policy_new_custom_template) else stringResource(R.string.policy_edit_template),
        defaultWindowInsetsPadding = false,
        insideMargin = DpSize(16.dp, 0.dp),
        progressiveBlur = progressiveBlur,
        scrollOffset = { scrollState.value.toFloat() },
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
    ) { innerPadding ->
        val dismissState = LocalDismissState.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.ime
                        .union(WindowInsets.navigationBars)
                        .union(WindowInsets.captionBar)
                        .only(WindowInsetsSides.Bottom)
                )
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState)
                    .padding(innerPadding)
            ) {
                TemplateNameField(
                    value = name,
                    onValueChange = { name = it }
                )
                SmallTitle(text = stringResource(R.string.policy_section_exemption))
                Card(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        PolicyFlag.WHITE,
                        PolicyFlag.MESSAGE,
                        PolicyFlag.NOT_FREEZE_FGS,
                        PolicyFlag.DOWNLOAD_PROTECT,
                    ).forEach { flag ->
                        SwitchPreference(
                            title = txt(flag.label),
                            summary = txt(flag.summary),
                            checked = flag in flags,
                            onCheckedChange = { checked ->
                                val nextFlags = PolicyRules.toggle(flags, flag, checked)
                                flags = nextFlags
                                if (PolicyFlag.WHITE in nextFlags && oomLevel != null && oomLevel != OomProtectLevel.OFF) {
                                    oomLevel = OomProtectLevel.OFF
                                }
                            }
                        )
                    }
                }
                SmallTitle(text = stringResource(R.string.policy_section_force))
                Card(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        PolicyFlag.FORCE_FREEZE,
                        PolicyFlag.BLOCK_THAW,
                        PolicyFlag.FORBID_SYNC,
                        PolicyFlag.IGNORE_NETWORK_WAKE,
                    ).forEach { flag ->
                        val enabled = !flag.dependsOnForceFreeze || PolicyFlag.FORCE_FREEZE in flags
                        SwitchPreference(
                            title = txt(flag.label),
                            summary = txt(flag.summary),
                            checked = flag in flags,
                            enabled = enabled,
                            onCheckedChange = { checked -> flags = PolicyRules.toggle(flags, flag, checked) }
                        )
                    }
                }
                SmallTitle(text = stringResource(R.string.policy_oom_title_optional))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(12.dp),
                ) {
                    val oomChoices: List<Pair<OomProtectLevel?, String>> = listOf(
                        null to stringResource(R.string.policy_oom_no_change),
                        OomProtectLevel.OFF to txt(OomProtectLevel.OFF.label),
                        OomProtectLevel.MODERATE to txt(OomProtectLevel.MODERATE.label),
                        OomProtectLevel.STRONG to txt(OomProtectLevel.STRONG.label),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for ((choice, label) in oomChoices) {
                            val allowed = PolicyFlag.WHITE !in flags || choice == null || choice == OomProtectLevel.OFF
                            PickerChip(
                                text = label,
                                selected = effectiveOom == choice,
                                onClick = { if (allowed) oomLevel = choice }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (PolicyFlag.WHITE in flags) {
                            stringResource(R.string.policy_editor_oom_white_hint)
                        } else {
                            stringResource(R.string.policy_editor_oom_keep_hint)
                        },
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                    )
                }
                Spacer(Modifier.height(6.dp))
            }
            val hint = when {
                blockingError != null -> blockingError
                sameCombo != null -> stringResource(R.string.policy_editor_hint_same_combo, txt(sameCombo.name))
                initial != null && (flags != initial.flags || effectiveOom != initial.oomLevel) ->
                    stringResource(R.string.policy_editor_hint_changed)
                else -> stringResource(R.string.policy_editor_hint_selected, txt(PolicyFlag.describe(flags, effectiveOom)))
            }
            Text(
                text = hint,
                fontSize = 12.sp,
                color = if (blockingError != null) colorScheme.error else colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    text = stringResource(R.string.policy_cancel),
                    onClick = {
                        onDismiss()
                        dismissState?.invoke()
                    },
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    text = stringResource(R.string.policy_save),
                    onClick = {
                        onSave(trimmed, flags, effectiveOom)
                        dismissState?.invoke()
                    },
                    enabled = blockingError == null,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary()
                )
            }
        }
    }
}

@Composable
private fun TemplateNameField(
    value: String,
    onValueChange: (String) -> Unit,
) {
    // 输入框自己持有文本，外层 value 只在外部重置（切换模板/重新打开）时同步进来
    val state = rememberTextFieldState(value)
    LaunchedEffect(value) {
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { onValueChange(it) }
    }
    BasicTextField(
        state = state,
        lineLimits = TextFieldLineLimits.SingleLine,
        // 长度上限交给输入变换，超出部分直接截断而不是让调用方再 take 一次
        inputTransformation = InputTransformation.maxLengthTrim(PolicyTemplateCodec.MAX_NAME_LENGTH),
        textStyle = TextStyle(
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = colorScheme.onSurface
        ),
        cursorBrush = SolidColor(colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .heightIn(min = 48.dp)
            .background(colorScheme.surfaceContainerHigh, RoundedCornerShape(14.dp)),
        decorator = TextFieldDecorator { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (state.text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.policy_editor_name_placeholder, PolicyTemplateCodec.MAX_NAME_LENGTH),
                        fontSize = 15.sp,
                        color = colorScheme.onSurfaceVariantSummary
                    )
                }
                innerTextField()
            }
        }
    )
}

// ============================================================================================
// 应用选择 BottomSheet
// ============================================================================================

@Composable
private fun PolicyAppPickerSheet(
    show: Boolean,
    template: PolicyTemplate,
    pickerUiState: PolicyPickerUiState,
    onQueryChange: (String) -> Unit,
    onToggleIncludeSystem: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (List<InstalledAppUiModel>) -> Unit,
) {
    LazySheetMount(show = show) { onDismissFinished ->
        PolicyAppPickerSheetMounted(
            show = show,
            template = template,
            pickerUiState = pickerUiState,
            onQueryChange = onQueryChange,
            onToggleIncludeSystem = onToggleIncludeSystem,
            onDismiss = onDismiss,
            onDismissFinished = onDismissFinished,
            onConfirm = onConfirm,
        )
    }
}

@Composable
private fun PolicyAppPickerSheetMounted(
    show: Boolean,
    template: PolicyTemplate,
    pickerUiState: PolicyPickerUiState,
    onQueryChange: (String) -> Unit,
    onToggleIncludeSystem: () -> Unit,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit,
    onConfirm: (List<InstalledAppUiModel>) -> Unit,
) {
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sheetListReady by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(show) {
        if (show) {
            selected = emptySet()
            sheetListReady = false
            // 留出弹窗滑入首帧后再挂载候选列表；不可在此处调用 listState.scrollToItem(0)，
            // 否则 LazyColumn 尚未挂载会导致挂起死锁，列表永远停在加载指示器。
            withFrameNanos { }
            sheetListReady = true
        }
    }

    val candidates = pickerUiState.candidates
    val query = pickerUiState.query
    val includeSystem = pickerUiState.includeSystem
    val isPickerBusy = !sheetListReady || pickerUiState.isLoading
    val selectedCount = selected.size
    val okIconPainter = rememberSymbolPainter(MiuixIcons.Symbol.Ok)
    val listMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.5f).dp
    val backdrop = PopupBackdropHolder.current
    val progressiveBlur = rememberSheetProgressiveBlur(backdrop)
    // 保持 scrollOffset lambda 引用稳定并在内部读取 Compose State，
    // 避免重组时反复取消重建 GlassBottomSheet 内部的滚动监听协程或捕获旧状态。
    val hasScrollableListState = rememberUpdatedState(!isPickerBusy && candidates.isNotEmpty())
    val sheetScrollOffset = remember(listState, hasScrollableListState) {
        { if (hasScrollableListState.value) listState.sheetScrollOffsetPx() else 0f }
    }

    GlassBottomSheet(
        backdrop = backdrop,
        show = show,
        title = stringResource(R.string.policy_picker_title, txt(template.name)),
        // IME 与导航栏内边距放在弹窗内容内部，确保键盘顶起动画期间毛玻璃底板始终延展到底边无漏空。
        defaultWindowInsetsPadding = false,
        insideMargin = DpSize(16.dp, 0.dp),
        progressiveBlur = progressiveBlur,
        scrollOffset = sheetScrollOffset,
        headerBottomContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                MiuixCapsuleSearchBar(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = stringResource(R.string.policy_picker_search_placeholder)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PickerChip(
                        text = stringResource(R.string.policy_picker_include_system),
                        selected = includeSystem,
                        onClick = onToggleIncludeSystem
                    )
                    Spacer(Modifier.weight(1f))
                    PickerChip(
                        text = stringResource(R.string.policy_picker_select_all),
                        selected = false,
                        onClick = { selected = selected + candidates.map { it.key } }
                    )
                    PickerChip(
                        text = stringResource(R.string.policy_picker_clear),
                        selected = false,
                        onClick = { selected = emptySet() }
                    )
                }
            }
        },
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
    ) { innerPadding ->
        val dismissState = LocalDismissState.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.ime
                        .union(WindowInsets.navigationBars)
                        .union(WindowInsets.captionBar)
                        .only(WindowInsetsSides.Bottom)
                )
                .padding(bottom = 16.dp)
        ) {
            if (isPickerBusy) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 160.dp, max = listMaxHeight)
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    ListLoadingIndicator(
                        modifier = Modifier.padding(vertical = 0.dp),
                        label = stringResource(R.string.policy_picker_loading),
                    )
                }
            } else if (candidates.isEmpty()) {
                val emptyText = when {
                    query.isBlank() -> stringResource(R.string.policy_picker_empty)
                    pickerUiState.alreadyUsingMatchCount > 0 ->
                        pluralStringResource(
                            R.plurals.policy_picker_already_using,
                            pickerUiState.alreadyUsingMatchCount,
                            pickerUiState.alreadyUsingMatchCount,
                            txt(template.name),
                        )
                    else -> stringResource(R.string.policy_picker_no_match)
                }
                Text(
                    text = emptyText,
                    fontSize = 14.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(horizontal = 12.dp, vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = innerPadding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = listMaxHeight + innerPadding.calculateTopPadding())
                ) {
                    items(
                        items = candidates,
                        key = { "pick:${it.key}" },
                        contentType = { "picker_app" },
                    ) { candidate ->
                        val key = candidate.key
                        val checked = key in selected
                        PickerAppRow(
                            candidate = candidate,
                            checked = checked,
                            okIconPainter = okIconPainter,
                            onToggle = { selected = if (checked) selected - key else selected + key },
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val chosen = selected.mapNotNull { pickerUiState.eligibleByKey[it] }
                    onConfirm(chosen)
                    dismissState?.invoke()
                },
                enabled = selectedCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                colors = ButtonDefaults.buttonColorsPrimary()
            ) {
                Text(
                    text = if (selectedCount > 0) pluralStringResource(R.plurals.policy_picker_apply_to, selectedCount, selectedCount) else stringResource(R.string.policy_picker_select_apps),
                    color = colorScheme.onPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PickerAppRow(
    candidate: TemplatePickerCandidate,
    checked: Boolean,
    okIconPainter: Painter,
    onToggle: () -> Unit,
) {
    val app = candidate.app
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SelectionIndicator(checked = checked, okIconPainter = okIconPainter)
        AppIconImage(
            iconSource = app.iconSource,
            label = app.appName,
            modifier = Modifier
                .padding(start = 12.dp, end = 12.dp)
                .size(38.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (app.isDualApp) stringResource(R.string.policy_app_name_dual, app.appName) else app.appName,
                    fontWeight = FontWeight(550),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (candidate.recommended) {
                    StatusTagMiuix(
                        label = stringResource(R.string.policy_tag_recommended),
                        backgroundColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                        fontSize = 10.sp,
                    )
                }
                if (app.isSystem) {
                    StatusTagMiuix(
                        label = "SYSTEM",
                        backgroundColor = colorScheme.secondaryContainerVariant,
                        contentColor = colorScheme.onSecondaryContainerVariant,
                    )
                }
            }
            Text(
                text = txt(candidate.stateLabel),
                fontSize = 12.sp,
                color = if (!candidate.isConfigured) {
                    colorScheme.onSurfaceVariantSummary
                } else {
                    colorScheme.primary
                },
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun PickerChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) colorScheme.primary else colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariantSummary
        )
    }
}

/** 自绘勾选指示器：不依赖 Miuix `Checkbox` 的签名（不同版本差异较大）。 */
@Composable
private fun SelectionIndicator(
    checked: Boolean,
    okIconPainter: Painter,
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (checked) colorScheme.primary else Color.Transparent)
            .then(
                if (checked) Modifier else Modifier.border(1.5.dp, colorScheme.outline, CircleShape)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                painter = okIconPainter,
                contentDescription = null,
                tint = colorScheme.onPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
