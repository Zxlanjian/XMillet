package io.github.univers629.millet.ui.screen
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import io.github.univers629.millet.ui.component.ProgressiveDialogLayout
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import io.github.univers629.millet.ui.util.MilletSmallTopAppBar
import io.github.univers629.millet.ui.util.BlurredBar
import io.github.univers629.millet.ui.util.BarIconButton

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import io.github.univers629.millet.BuildConfig
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.univers629.millet.R
import io.github.univers629.millet.ui.component.DialogBackHandler
import io.github.univers629.millet.ui.component.StatusTagMiuix
import io.github.univers629.millet.ui.component.effect.BgEffectBackground
import io.github.univers629.millet.ui.theme.LocalEnableBlur
import io.github.univers629.millet.ui.util.AboutPhoneUtils
import io.github.univers629.millet.ui.util.rememberBlurBackdrop
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.icon.MiuixIcons
import io.github.univers629.millet.ui.component.XMilletIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.HtmlViewer
import top.yukonga.miuix.kmp.icon.symbol.MyDevice
import top.yukonga.miuix.kmp.icon.symbol.SecurityStatus
import top.yukonga.miuix.kmp.icon.symbol.SuperXiaoai
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 关于主界面（对齐 InstallerX-Revived / HyperCeiler / HyperOS 规范）：
 * - 只有主界面具备沉浸式状态栏与动态背景光效，下滑滚动时动效淡出；
 * - 图标区域无背景卡片、无外层光圈，居中呈现动态色彩 Logo、标题与版本号；
 * - 所有卡片为标准 Miuix 透光卡片，卡片内不同行自然排列，无横线分割；
 * - 卡片每行左侧图标无多余高亮配色，与普通行保持一致。
 */
@Composable
fun AboutScreenMiuix(
    onBack: () -> Unit,
    onOpenKnowledge: () -> Unit,
    onOpenRepo: () -> Unit,
    onOpenLicenses: () -> Unit,
) {
    val colorScheme = MiuixTheme.colorScheme
    val layoutDirection = LocalLayoutDirection.current
    val density = LocalDensity.current
    val isDark = colorScheme.surface.luminance() < 0.5f
    // 统一模糊开关只影响卡片等毛玻璃；Logo 与标题承载 Logo Blend，属于品牌区，
    // 恒保留采样，否则关闭模糊后这两处会退化成纯白/纯色，和设计的流光断层。
    val logoBackdrop = rememberBlurBackdrop(enableBlur = true)
    val backdrop = if (LocalEnableBlur.current) logoBackdrop else null
    // 顶栏另用一层采样源：它必须录到整页内容（动态背景 + Logo + 列表），
    // 否则渐进模糊只有一层平滑渐变可采，看起来就像「高透明度高斯模糊」而不是顶部实、向下渐隐。
    // Logo 采样 [logoBackdrop]，卡片采样受开关控制的 [backdrop]（同一实例，只录一次）。
    val barBackdrop = rememberBlurBackdrop(LocalEnableBlur.current)

    val versionLabel = remember { "${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE})" }
    val deviceModel = remember { AboutPhoneUtils.getDeviceModel() }
    val androidVersion = remember { AboutPhoneUtils.getAndroidVersion() }
    val osVersion = remember { AboutPhoneUtils.getOsVersion() }

    val lazyListState = rememberLazyListState()
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    var logoHeightPx by remember { mutableIntStateOf(0) }
    var logoHeightDp by remember { mutableStateOf(260.dp) }
    // 弹性回弹位移（px，内容被向上拽时为负）。大最小宽度下列表几乎滚不动，拖动产生的位移
    // 不计入 firstVisibleItemScrollOffset，只读滚动偏移会导致头部被内容压住时不渐隐。
    var overscrollPx by remember { mutableFloatStateOf(0f) }

    // 滚动进度：0f = 停留在顶部，1f = 头部区域完全收起。
    // 分母取占位项（见下方 logoSpacer）的实际高度，与 InstallerX 的 MiuixAboutPage 同一口径。
    val scrollProgressState = remember {
        derivedStateOf {
            if (logoHeightPx <= 0) {
                0f
            } else {
                val index = lazyListState.firstVisibleItemIndex
                val offset = if (index > 0) {
                    logoHeightPx
                } else {
                    lazyListState.firstVisibleItemScrollOffset - overscrollPx
                }
                (offset.toFloat() / logoHeightPx).coerceIn(0f, 1f)
            }
        }
    }
    val scrollProgress by scrollProgressState
    // 顶栏整页采样源的开关：只有头部开始收起（顶栏真正会显形）时才录整页，
    // 避免静态首屏白白多付一层离屏渲染。
    val recordBarBackdrop by remember {
        derivedStateOf {
            scrollProgressState.value > 0f || lazyListState.canScrollBackward
        }
    }
    // 三段错峰窗口：版本号 5%→20%、标题 20%→35%、图标 35%→50%，到占位项的一半时收满。
    // 只在 graphicsLayer 的绘制阶段读取（不要提前求值），否则每滚动一像素都会触发重组。
    fun collapseProgress(start: Float): Float =
        ((scrollProgressState.value - start) / 0.15f).coerceIn(0f, 1f)

    val displayCutoutInsets = WindowInsets.displayCutout.asPaddingValues()
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    val logoBlend = remember(isDark) {
        if (isDark) {
            listOf(
                BlendColorEntry(Color(0xE6A1A1A1), BlurBlendMode.ColorDodge),
                BlendColorEntry(Color(0x4DE6E6E6), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xFF1AF500), BlurBlendMode.Lab),
            )
        } else {
            listOf(
                BlendColorEntry(Color(0xCC4A4A4A), BlurBlendMode.ColorBurn),
                BlendColorEntry(Color(0xFF4F4F4F), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xFF1AF200), BlurBlendMode.Lab),
            )
        }
    }

    Scaffold(
        topBar = {
            // 与设置/应用策略等子页共用同一套 BlurredBar + 玻璃按钮实现：
            // 开启渐进式模糊时顶栏自顶部向下渐隐模糊，返回键在页面滚过顶部后才浮起圆形液态玻璃；
            // 高斯模糊档位由 BlurredBar 叠整块毛玻璃；关闭模糊时回退为纯色（未滚动仍保持透明）。
            // 背景带完全交给库自己的滚动遮罩（maskProgress）控制显隐，
            // 不再额外乘一层「滚动进度」，否则头部收起期间会把实底带乘没，只剩一层很淡的高斯雾。
            BlurredBar(barBackdrop, blurActive = barBackdrop != null && scrollProgress >= 1f) {
                MilletSmallTopAppBar(
                    title = stringResource(R.string.shell_about_title),
                    scrollBehavior = topAppBarScrollBehavior,
                    contentScrolledSignal = { lazyListState.canScrollBackward },
                    color = when {
                        scrollProgress < 1f -> colorScheme.surface.copy(alpha = 0f)
                        LocalEnableBlur.current -> Color.Transparent
                        else -> colorScheme.surface
                    },
                    titleColor = colorScheme.onSurface.copy(alpha = scrollProgress),
                    defaultWindowInsetsPadding = false,
                    navigationIcon = {
                        BarIconButton(
                            icon = MiuixIcons.Symbol.Back,
                            contentDescription = stringResource(R.string.shell_back),
                            onClick = onBack,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        val listContentPadding = PaddingValues(
            start = horizontalSafeInsets.calculateStartPadding(layoutDirection) + displayCutoutInsets.calculateLeftPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = horizontalSafeInsets.calculateEndPadding(layoutDirection) + displayCutoutInsets.calculateRightPadding(layoutDirection),
            bottom = innerPadding.calculateBottomPadding() + 32.dp,
        )

        val logoPadding = PaddingValues(
            top = innerPadding.calculateTopPadding() + 24.dp,
            start = horizontalSafeInsets.calculateStartPadding(layoutDirection) + displayCutoutInsets.calculateLeftPadding(layoutDirection),
            end = horizontalSafeInsets.calculateEndPadding(layoutDirection) + displayCutoutInsets.calculateRightPadding(layoutDirection),
        )

        BgEffectBackground(
            dynamicBackground = true,
            isOs3Effect = true,
            // 两层采样源：背景 Spacer 录制 [backdrop]（供 Logo 的 textureBlur 自采样）；
            // 整页这一层录制 [barBackdrop]，只给顶栏的渐进模糊用，能采到 Logo 与列表内容的渐隐。
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (recordBarBackdrop && barBackdrop != null) {
                        Modifier.layerBackdrop(barBackdrop)
                    } else {
                        Modifier
                    },
                ),
            // Logo 恒需采样源，所以这一层始终录制；卡片是否显示毛玻璃由 [backdrop] 决定。
            bgModifier = logoBackdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier,
            effectBackground = true,
            isFullSize = true,
            isDarkTheme = isDark,
            alpha = { (1f - scrollProgress).coerceIn(0f, 1f) },
        ) {
            // 居中 Logo 与标题区域（无背景卡片、无外层光圈、动态流光上色）
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = logoPadding.calculateTopPadding() + 52.dp,
                        start = logoPadding.calculateStartPadding(layoutDirection),
                        end = logoPadding.calculateEndPadding(layoutDirection),
                    )
                    .onSizeChanged { size ->
                        with(density) { logoHeightDp = size.height.toDp() }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(width = 80.dp, height = 90.dp),
                ) {
                    if (logoBackdrop != null) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_xmillet_oobe_logo),
                            modifier = Modifier
                                .size(width = 80.dp, height = 90.dp)
                                .graphicsLayer {
                                    val progress = collapseProgress(0.35f)
                                    alpha = 1f - progress
                                    scaleX = 1f - progress * 0.05f
                                    scaleY = 1f - progress * 0.05f
                                    compositingStrategy = CompositingStrategy.Offscreen
                                }
                                .textureBlur(
                                    backdrop = logoBackdrop,
                                    // 用图形自身的 alpha 当遮罩，不再叠一层圆角矩形窗口
                                    shape = RectangleShape,
                                    blurRadius = BlurDefaults.BlurRadius,
                                    noiseCoefficient = BlurDefaults.NoiseCoefficient,
                                    colors = BlurDefaults.blurColors(blendColors = logoBlend),
                                    contentBlendMode = BlendMode.DstIn,
                                    enabled = true,
                                ),
                            contentDescription = null,
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_xmillet_oobe_logo),
                            modifier = Modifier
                                .size(width = 80.dp, height = 90.dp)
                                .graphicsLayer {
                                    val progress = collapseProgress(0.35f)
                                    alpha = 1f - progress
                                    scaleX = 1f - progress * 0.05f
                                    scaleY = 1f - progress * 0.05f
                                },
                            // 无模糊采样时用 Logo Blend 的固有色，不跟动态取色走
                            colorFilter = ColorFilter.tint(if (isDark) Color(0xFFE6E6E6) else Color(0xFF4A4A4A)),
                            contentDescription = "XMillet",
                        )
                    }
                }

                Text(
                    modifier = Modifier
                        .padding(top = 16.dp, bottom = 4.dp)
                        .graphicsLayer {
                            val progress = collapseProgress(0.20f)
                            alpha = 1f - progress
                            scaleX = 1f - progress * 0.05f
                            scaleY = 1f - progress * 0.05f
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .then(
                            if (logoBackdrop != null) {
                                Modifier.textureBlur(
                                    backdrop = logoBackdrop,
                                    shape = RoundedCornerShape(16.dp),
                                    blurRadius = BlurDefaults.BlurRadius,
                                    noiseCoefficient = BlurDefaults.NoiseCoefficient,
                                    colors = BlurDefaults.blurColors(blendColors = logoBlend),
                                    contentBlendMode = ComposeBlendMode.DstIn,
                                    enabled = true,
                                )
                            } else {
                                Modifier
                            },
                        ),
                    text = "XMillet",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 35.sp,
                    letterSpacing = 0.sp,
                    // 与 miuix example 的 Logo Blend 口径一致：有模糊时压在流光上，无模糊时用固有色，
                    // 都不跟随动态取色，避免标题被染成主题色。
                    color = if (isDark) Color(0xFFE6E6E6) else Color(0xFF4A4A4A),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val progress = collapseProgress(0.05f)
                            alpha = 1f - progress
                            scaleX = 1f - progress * 0.05f
                            scaleY = 1f - progress * 0.05f
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        color = colorScheme.onSurfaceVariantSummary,
                        text = versionLabel,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            val onOverscrollChanged: (Float) -> Unit = remember(topAppBarScrollBehavior) {
                { offset ->
                    overscrollPx = offset
                    topAppBarScrollBehavior.state.overscrollOffset = offset
                }
            }
            // 内容列表区域（卡片透光、纯净无边框、无行间横线）
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .scrollEndHaptic()
                    .overScrollVertical(onOffsetChanged = onOverscrollChanged)
                    .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                contentPadding = listContentPadding,
                overscrollEffect = null,
            ) {
                item(key = "logoSpacer") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(
                                logoHeightDp + 52.dp + logoPadding.calculateTopPadding() - listContentPadding.calculateTopPadding() + 126.dp,
                            )
                            .onSizeChanged { size ->
                                logoHeightPx = size.height
                            },
                    )
                }

                // 系统与环境卡片
                item {
                    SmallTitle(text = stringResource(R.string.shell_about_section_system))
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                    ) {
                        BasicComponent(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.MyDevice),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onSurface,
                                )
                            },
                            title = stringResource(R.string.shell_about_device_model),
                            summary = deviceModel,
                        )
                        BasicComponent(
                            startAction = {
                                Icon(
                                    imageVector = XMilletIcons.AndroidHead,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onSurface,
                                )
                            },
                            title = stringResource(R.string.shell_about_android_version),
                            summary = androidVersion,
                        )
                        BasicComponent(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.SuperXiaoai),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onSurface,
                                )
                            },
                            title = stringResource(R.string.shell_about_os_version),
                            summary = osVersion,
                        )
                    }
                }

                // 核心功能子页入口
                item {
                    SmallTitle(text = stringResource(R.string.shell_about_section_content))
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                    ) {
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Document),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onSurface,
                                )
                            },
                            title = stringResource(R.string.shell_about_knowledge_title),
                            summary = stringResource(R.string.shell_about_knowledge_summary),
                            onClick = onOpenKnowledge,
                        )
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.HtmlViewer),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onSurface,
                                )
                            },
                            title = stringResource(R.string.shell_about_repo_title),
                            summary = "https://github.com/univers629/XMillet",
                            onClick = onOpenRepo,
                        )
                        ArrowPreference(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.SecurityStatus),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(24.dp),
                                    tint = colorScheme.onSurface,
                                )
                            },
                            title = stringResource(R.string.shell_about_licenses_title),
                            summary = stringResource(R.string.shell_about_licenses_summary),
                            onClick = onOpenLicenses,
                        )
                    }
                }

                // 页脚版权
                item {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Copyright © 2026 XMillet Project. All rights reserved.",
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                    )
                }
            }
        }
    }
}

/**
 * 子页一：墓碑与冻结机制解析
 * - 无背景光效；
 * - 按核心概念 -> 跨代演进 -> 消息保活 -> 唤醒治理 -> 内存留存 -> 内置保护 -> Doze -> 双开顺序排列；
 * - 标准 Miuix 卡片（无边框、无渐变背景、无行间横线）。
 */
@Composable
fun AboutKnowledgeScreenMiuix(
    onBack: () -> Unit,
) {
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val lazyListState = rememberLazyListState()
    val backdrop = rememberBlurBackdrop(LocalEnableBlur.current)
    val knowledgeList = ABOUT_KNOWLEDGE_ARTICLES

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive = backdrop != null) {
                MilletSmallTopAppBar(
                    title = stringResource(R.string.shell_about_knowledge_title),
                    scrollBehavior = topAppBarScrollBehavior,
                    contentScrolledSignal = { lazyListState.canScrollBackward },
                    navigationIcon = {
                        BarIconButton(
                            icon = MiuixIcons.Symbol.Back,
                            contentDescription = stringResource(R.string.shell_back),
                            onClick = onBack,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        val onKnowledgeOverscroll: (Float) -> Unit = remember(topAppBarScrollBehavior) {
            { topAppBarScrollBehavior.state.overscrollOffset = it }
        }
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                // 采样源挂在列表上（与设置 / 应用策略子页一致）：滚动时行内容才会进到顶栏的
                // 渐进模糊里，否则 backdrop 录不到任何东西，顶栏永远是空的。
                .then(backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
                .scrollEndHaptic()
                .overScrollVertical(onOffsetChanged = onKnowledgeOverscroll)
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 32.dp,
            ),
            overscrollEffect = null,
        ) {
            items(knowledgeList.size) { index ->
                val item = knowledgeList[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(item.title),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            StatusTagMiuix(
                                label = stringResource(item.tag),
                                backgroundColor = colorScheme.surfaceVariant,
                                contentColor = colorScheme.onSurfaceVariantSummary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(item.content),
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
            }
        }
    }
}

/**
 * 子页二：开源地址
 * - 无背景光效；
 * - 整张卡片触发跳转浏览器与网址，无额外按钮；
 * - 标准 Miuix 卡片，无行间分割线与外边框。
 */
@Composable
fun AboutRepoScreenMiuix(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val repoListState = rememberLazyListState()
    val backdrop = rememberBlurBackdrop(LocalEnableBlur.current)
    val repoUrl = "https://github.com/univers629/XMillet"
    val donateQrResIds = remember {
        listOf(R.drawable.qr_donate_alipay, R.drawable.qr_donate_wechat)
    }
    var previewDonateResId by remember { mutableStateOf<Int?>(null) }
    val donateQrBitmaps by produceState<Map<Int, ImageBitmap>>(initialValue = emptyMap(), context) {
        val loaded = withContext(Dispatchers.IO) {
            donateQrResIds.mapNotNull { resId ->
                runCatching {
                    BitmapFactory.decodeResource(context.resources, resId)?.let { bmp ->
                        bmp.prepareToDraw()
                        resId to bmp.asImageBitmap()
                    }
                }.getOrNull()
            }.toMap()
        }
        value = loaded
    }

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive = backdrop != null) {
                MilletSmallTopAppBar(
                    title = stringResource(R.string.shell_about_repo_title),
                    scrollBehavior = topAppBarScrollBehavior,
                    contentScrolledSignal = { repoListState.canScrollBackward },
                    navigationIcon = {
                        BarIconButton(
                            icon = MiuixIcons.Symbol.Back,
                            contentDescription = stringResource(R.string.shell_back),
                            onClick = onBack,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        val onRepoOverscroll: (Float) -> Unit = remember(topAppBarScrollBehavior) {
            { topAppBarScrollBehavior.state.overscrollOffset = it }
        }
        LazyColumn(
            state = repoListState,
            modifier = Modifier
                .fillMaxSize()
                // 同上：采样源必须挂在列表上，顶栏才采得到滚动内容。
                .then(backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
                .scrollEndHaptic()
                .overScrollVertical(onOffsetChanged = onRepoOverscroll)
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 32.dp,
            ),
            overscrollEffect = null,
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                    onClick = {
                        openUrlInBrowser(context, repoUrl)
                    },
                    pressFeedbackType = PressFeedbackType.Sink,
                ) {
                    ArrowPreference(
                        title = stringResource(R.string.shell_about_repo_card_title),
                        summary = repoUrl,
                        startAction = {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.HtmlViewer),
                                contentDescription = null,
                                modifier = Modifier.padding(end = 8.dp),
                                tint = colorScheme.onSurface
                            )
                        },
                        onClick = {
                            openUrlInBrowser(context, repoUrl)
                        }
                    )
                }
            }

            item {
                SmallTitle(text = stringResource(R.string.shell_about_overview))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp)
                ) {
                    BasicComponent(
                        title = stringResource(R.string.shell_about_license),
                        summary = "GNU General Public License v3.0 (GPL-3.0)"
                    )
                    BasicComponent(
                        title = stringResource(R.string.shell_about_tech_stack),
                        summary = "Kotlin · Jetpack Compose · Miuix · LibXposed / LSPosed · Linux cgroup"
                    )
                    BasicComponent(
                        title = stringResource(R.string.shell_about_philosophy),
                        summary = stringResource(R.string.shell_about_philosophy_summary)
                    )
                }
            }

            item {
                SmallTitle(text = stringResource(R.string.shell_about_support))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                    insideMargin = PaddingValues(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shell_about_support_text),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = colorScheme.onSurfaceVariantSummary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (resId in donateQrResIds) {
                            val qrBitmap = donateQrBitmaps[resId]
                            val qrModifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(CardDefaults.CornerRadius))
                                .clickable { previewDonateResId = resId }
                            if (qrBitmap != null) {
                                Image(
                                    bitmap = qrBitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = qrModifier,
                                )
                            } else {
                                Box(
                                    modifier = qrModifier.background(colorScheme.secondaryContainerVariant.copy(alpha = 0.4f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val activeResId = previewDonateResId
    OverlayDialog(
        show = activeResId != null,
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top)),
        onDismissRequest = { previewDonateResId = null },
        content = {
            DialogBackHandler { previewDonateResId = null }
            val dismissState = LocalDismissState.current
            if (activeResId != null) ProgressiveDialogLayout(
                title = stringResource(R.string.shell_about_thanks),
                footerPadding = PaddingValues(top = 18.dp),
                footer = {
                    TextButton(
                        text = stringResource(R.string.shell_close),
                        onClick = {
                            previewDonateResId = null
                            dismissState?.invoke()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.textButtonColorsPrimary()
                    )
                },
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val previewBitmap = donateQrBitmaps[activeResId]
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(260.dp)
                        )
                    } else {
                        Image(
                            painter = painterResource(activeResId),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(260.dp)
                        )
                    }
                }
            }
        }
    )
}

/**
 * 子页三：开源代码许可
 * - 无背景光效；
 * - 按「界面与基础库 / Xposed 接口与运行时 / 源码适配与设计参考」三组划分，与工程实际依赖和源码来源一致；
 * - 整张卡片作为点击跳转项，直接打开浏览器访问项目主页，无额外按钮；
 * - 标准 Miuix 卡片，无行间分割线与外边框。
 */
@Composable
fun AboutLicensesScreenMiuix(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val licensesListState = rememberLazyListState()
    val backdrop = rememberBlurBackdrop(LocalEnableBlur.current)

    val licenseSections = ABOUT_OPEN_SOURCE_SECTIONS

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive = backdrop != null) {
                MilletSmallTopAppBar(
                    title = stringResource(R.string.shell_about_licenses_title),
                    scrollBehavior = topAppBarScrollBehavior,
                    contentScrolledSignal = { licensesListState.canScrollBackward },
                    navigationIcon = {
                        BarIconButton(
                            icon = MiuixIcons.Symbol.Back,
                            contentDescription = stringResource(R.string.shell_back),
                            onClick = onBack,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        val onLicensesOverscroll: (Float) -> Unit = remember(topAppBarScrollBehavior) {
            { topAppBarScrollBehavior.state.overscrollOffset = it }
        }
        LazyColumn(
            state = licensesListState,
            modifier = Modifier
                .fillMaxSize()
                // 同上：采样源必须挂在列表上，顶栏才采得到滚动内容。
                .then(backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
                .scrollEndHaptic()
                .overScrollVertical(onOffsetChanged = onLicensesOverscroll)
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 32.dp,
            ),
            overscrollEffect = null,
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp)
                ) {
                    BasicComponent(
                        startAction = {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.SecurityStatus),
                                contentDescription = null,
                                modifier = Modifier.padding(end = 8.dp),
                                tint = colorScheme.onSurface,
                            )
                        },
                        title = stringResource(R.string.shell_about_tribute_title),
                        summary = stringResource(R.string.shell_about_tribute_summary)
                    )
                }
            }

            licenseSections.forEach { section ->
                item(key = "section_${section.id}") {
                    SmallTitle(text = stringResource(section.title))
                }
                items(
                    count = section.projects.size,
                    key = { index -> "${section.id}_${section.projects[index].name}" }
                ) { index ->
                    val project = section.projects[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp),
                        onClick = {
                            openUrlInBrowser(context, project.url)
                        },
                        pressFeedbackType = PressFeedbackType.Sink,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = project.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.5.sp,
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusTagMiuix(
                                    label = project.license,
                                    backgroundColor = colorScheme.surfaceVariant,
                                    contentColor = colorScheme.onSurfaceVariantSummary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.shell_about_maintainer, project.author),
                                fontSize = 12.5.sp,
                                color = colorScheme.onSurfaceVariantSummary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(project.description),
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = colorScheme.onSurfaceVariantSummary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = project.url,
                                fontSize = 12.sp,
                                color = colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun openUrlInBrowser(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, context.getString(R.string.shell_open_browser_failed_detail, it.message.orEmpty()), Toast.LENGTH_SHORT).show()
    }
}

private data class KnowledgeArticle(
    @StringRes val title: Int,
    @StringRes val tag: Int,
    @StringRes val content: Int,
)

private data class OpenSourceSection(
    val id: String,
    @StringRes val title: Int,
    val projects: List<OpenSourceProject>,
)

private data class OpenSourceProject(
    val name: String,
    val license: String,
    val author: String,
    @StringRes val description: Int,
    val url: String,
)

private val ABOUT_KNOWLEDGE_ARTICLES = listOf(
    KnowledgeArticle(
        title = R.string.shell_about_kb1_title,
        tag = R.string.shell_about_kb1_tag,
        content = R.string.shell_about_kb1_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb2_title,
        tag = R.string.shell_about_kb2_tag,
        content = R.string.shell_about_kb2_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb3_title,
        tag = R.string.shell_about_kb3_tag,
        content = R.string.shell_about_kb3_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb4_title,
        tag = R.string.shell_about_kb4_tag,
        content = R.string.shell_about_kb4_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb5_title,
        tag = R.string.shell_about_kb5_tag,
        content = R.string.shell_about_kb5_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb6_title,
        tag = R.string.shell_about_kb6_tag,
        content = R.string.shell_about_kb6_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb7_title,
        tag = R.string.shell_about_kb7_tag,
        content = R.string.shell_about_kb7_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb8_title,
        tag = R.string.shell_about_kb8_tag,
        content = R.string.shell_about_kb8_content
    ),
    KnowledgeArticle(
        title = R.string.shell_about_kb9_title,
        tag = R.string.shell_about_kb9_tag,
        content = R.string.shell_about_kb9_content
    ),
)

private val ABOUT_OPEN_SOURCE_SECTIONS = listOf(
    OpenSourceSection(
        id = "ui",
        title = R.string.shell_about_oss_section_ui,
        projects = listOf(
            OpenSourceProject(
                name = "Miuix",
                license = "Apache-2.0",
                author = "yukonga (compose-miuix-ui)",
                description = R.string.shell_about_oss_desc_miuix,
                url = "https://github.com/compose-miuix-ui/miuix"
            ),
            OpenSourceProject(
                name = "AndroidX & Jetpack Compose",
                license = "Apache-2.0",
                author = "Google LLC",
                description = R.string.shell_about_oss_desc_androidx,
                url = "https://github.com/androidx/androidx"
            ),
            OpenSourceProject(
                name = "Kotlin",
                license = "Apache-2.0",
                author = "JetBrains",
                description = R.string.shell_about_oss_desc_kotlin,
                url = "https://github.com/JetBrains/kotlin"
            )
        )
    ),
    OpenSourceSection(
        id = "xposed",
        title = R.string.shell_about_oss_section_xposed,
        projects = listOf(
            OpenSourceProject(
                name = "LibXposed (API & Service)",
                license = "Apache-2.0",
                author = "libxposed",
                description = R.string.shell_about_oss_desc_libxposed,
                url = "https://github.com/libxposed"
            ),
            OpenSourceProject(
                name = "LSPosed",
                license = "GPL-3.0",
                author = "LSPosed Team",
                description = R.string.shell_about_oss_desc_lsposed,
                url = "https://github.com/LSPosed/LSPosed"
            )
        )
    ),
    OpenSourceSection(
        id = "reference",
        title = R.string.shell_about_oss_section_reference,
        projects = listOf(
            OpenSourceProject(
                name = "AndroidLiquidGlass",
                license = "Apache-2.0",
                author = "Kyant0",
                description = R.string.shell_about_oss_desc_liquidglass,
                url = "https://github.com/Kyant0/AndroidLiquidGlass"
            ),
            OpenSourceProject(
                name = "HyperCeiler",
                license = "AGPL-3.0",
                author = "ReChronoRain & Contributors",
                description = R.string.shell_about_oss_desc_hyperceiler,
                url = "https://github.com/ReChronoRain/HyperCeiler"
            ),
            OpenSourceProject(
                name = "InstallerX-Revived",
                license = "GPL-3.0",
                author = "wxxsfxyzm",
                description = R.string.shell_about_oss_desc_installerx,
                url = "https://github.com/wxxsfxyzm/InstallerX-Revived"
            ),
            OpenSourceProject(
                name = "KernelSU",
                license = "GPL-3.0",
                author = "tiann (weishu)",
                description = R.string.shell_about_oss_desc_kernelsu,
                url = "https://github.com/tiann/KernelSU"
            ),
            OpenSourceProject(
                name = "DexSQL",
                license = "DexSQL Binary License",
                author = "LSPosed",
                description = R.string.shell_about_oss_desc_dexsql,
                url = "https://github.com/LSPosed/dexsql-release"
            )
        )
    )
)
