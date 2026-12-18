package io.github.univers629.millet.core

import android.content.Context
import android.content.pm.PackageManager

/**
 * 冲突环境严重等级。
 */
enum class ConflictSeverity {
    /** 明确关闭官方 Greeze / Millet 或启用互斥冻结守护进程，会直接导致 XMillet 失效。 */
    CRITICAL,

    /** 已确认并发运行的墓碑或重叠 Hook 模块，同时启用容易争抢冻结权或产生策略冲突。 */
    WARNING,

    /** 已安装但当前未获 Root 授权无法核验 LSPosed 启用状态的模块提示，不阻断必要检测。 */
    INFO,
}

/**
 * 冲突来源分类。
 */
enum class ConflictCategory(val label: String) {
    PROPERTY(Tx.of("hookcheck_conflict_cat_property")),
    ROOT_MODULE(Tx.of("hookcheck_conflict_cat_root_module")),
    APP_PACKAGE(Tx.of("hookcheck_conflict_cat_app_package")),
}

/**
 * 检测页内部使用的「富文本」内联 [Tx] 片段。
 *
 * [Tx] 编码只能表示整串文案（且只支持一层嵌套），而检测明细行需要把多个可翻译片段与技术字段
 * 拼接成一行再按 ` | `、`=`、`:` 结构解析。这里把一个 Tx 编码串包在 [OPEN]/[CLOSE] 控制字符之间，
 * 可以出现在普通字符串任意位置；界面侧（`HookCheckSheetMiuix.resolveRichText`）逐个替换为当前语言文案。
 * 内联片段的参数不得包含 ` | `、[OPEN] 或 [CLOSE]。
 */
internal object TxInline {
    const val OPEN: Char = '\u0003'
    const val CLOSE: Char = '\u0004'
    val TOKEN_REGEX: Regex = Regex("\u0003([^\u0004]*)\u0004")

    /** 把整串 [Tx] 编码包成内联片段；普通字符串或已含内联片段的字符串原样返回。 */
    fun wrap(s: String): String = if (Tx.isEncoded(s)) "$OPEN$s$CLOSE" else s

    fun of(name: String, vararg args: Any?): String = wrap(Tx.of(name, *args))

    fun plural(name: String, count: Int, vararg args: Any?): String = wrap(Tx.plural(name, count, *args))
}

/**
 * 单条冲突检测命中记录。
 */
data class ConflictItem(
    val id: String,
    val category: ConflictCategory,
    val severity: ConflictSeverity,
    val title: String,
    val detail: String,
    val suggestion: String,
)

/**
 * 冲突环境扫描报告（纯只读结果，支持在诊断面板与主页状态卡复用）。
 */
data class ConflictReport(
    val items: List<ConflictItem> = emptyList(),
    val scannedRootModules: Boolean = false,
    val lsposedStateVerified: Boolean = false,
) {
    val hasCritical: Boolean get() = items.any { it.severity == ConflictSeverity.CRITICAL }
    val hasWarning: Boolean get() = items.any { it.severity == ConflictSeverity.WARNING }
    val hasInfo: Boolean get() = items.any { it.severity == ConflictSeverity.INFO }
    val isClean: Boolean get() = items.isEmpty()

    companion object {
        val EMPTY = ConflictReport()
    }
}

/**
 * 从 `/data/adb/modules` 扫描到的已启用 Root 模块摘要（用于纯 JVM 单元测试注入）。
 */
data class ScannedRootModule(
    val id: String,
    val name: String,
    val disabledPropsInScripts: List<String> = emptyList(),
)

/**
 * 冲突模块与系统属性自动检测器。
 *
 * 仅收录经源码核实、确实与官方 Millet / XMillet 互斥或破坏运行环境的条目，避免对防杀留存、
 * 推送辅助或提权工具产生误报：
 * 1. 官方 Greeze / Millet 系统属性：识别 `lib_tombstone` / `freezeitVS` 等将
 *    `persist.sys.gz.enable` / `powmillet` / `brightmillet` / `freezebinder` 置为关闭的行为；
 * 2. 第三方独立墓碑 App（`CFreezer` / `Cirno` / `NoActive` / `Freezeit`）：只有确认它真的还在
 *    生效才算冲突——读到 LSPosed 模块状态时，已停用或未注入 `system_server` 的模块会降级说明
 *    而不是直接报冲突，避免「已在模块管理器里停用、仍被反复提示」的误报；
 * 3. 有 Root 授权时按需扫描 `/data/adb/modules` 中未禁用的互斥模块（`lib_tombstone`、
 *    `freezeit`、`Frozen`、`universal-gms-doze`），以及脚本/`system.prop` 内显式关闭
 *    官方 Millet 属性的任意模块。
 *
 * 严格按需只读，不启动任何后台线程或持久化写入。
 */
object ConflictEnvironmentDetector {

    /** 会直接关闭官方 Greeze / Millet 冻结链路的系统属性清单。 */
    internal val MILLET_DISABLE_PROPERTIES: List<Pair<String, String>> = listOf(
        "persist.sys.gz.enable" to Tx.of("hookcheck_conflict_prop_gz"),
        "persist.sys.powmillet.enable" to Tx.of("hookcheck_conflict_prop_powmillet"),
        "persist.sys.brightmillet.enable" to Tx.of("hookcheck_conflict_prop_brightmillet"),
        "persist.sys.greeze.freezebinder" to Tx.of("hookcheck_conflict_prop_freezebinder"),
        "persist.sys.millet.enable" to Tx.of("hookcheck_conflict_prop_millet"),
    )

    internal const val PROP_MILLET_HANDSHAKE = "persist.sys.millet.handshake"

    private data class KnownAppRule(
        val packageName: String,
        val displayName: String,
        val severity: ConflictSeverity,
        val isLsposedModule: Boolean,
        val detail: String,
        val suggestion: String,
    )

    private data class KnownRootModuleRule(
        val idLower: String,
        val displayName: String,
        val severity: ConflictSeverity,
        val detail: String,
        val suggestion: String,
    )

    private val KNOWN_CONFLICT_APPS: List<KnownAppRule> = listOf(
        KnownAppRule(
            packageName = "nep.timeline.cfreezer",
            displayName = "CFreezer",
            severity = ConflictSeverity.WARNING,
            isLsposedModule = true,
            detail = Tx.of("hookcheck_conflict_cfreezer_detail"),
            suggestion = Tx.of("hookcheck_conflict_cfreezer_suggestion"),
        ),
        KnownAppRule(
            packageName = "nep.timeline.cirno",
            displayName = "Cirno",
            severity = ConflictSeverity.WARNING,
            isLsposedModule = true,
            detail = Tx.of("hookcheck_conflict_cirno_detail"),
            suggestion = Tx.of("hookcheck_conflict_cirno_suggestion"),
        ),
        KnownAppRule(
            packageName = "cn.myflv.noactive",
            displayName = "NoActive",
            severity = ConflictSeverity.WARNING,
            isLsposedModule = true,
            detail = Tx.of("hookcheck_conflict_noactive_detail"),
            suggestion = Tx.of("hookcheck_conflict_noactive_suggestion"),
        ),
        KnownAppRule(
            packageName = "io.github.jark006.freezeit",
            displayName = Tx.of("hookcheck_conflict_freezeit_name"),
            severity = ConflictSeverity.WARNING,
            isLsposedModule = false,
            detail = Tx.of("hookcheck_conflict_freezeit_detail"),
            suggestion = Tx.of("hookcheck_conflict_freezeit_suggestion"),
        ),
    )

    private val KNOWN_ROOT_MODULES: List<KnownRootModuleRule> = listOf(
        KnownRootModuleRule(
            idLower = "lib_tombstone",
            displayName = Tx.of("hookcheck_conflict_lib_tombstone_name"),
            severity = ConflictSeverity.CRITICAL,
            detail = Tx.of("hookcheck_conflict_lib_tombstone_detail"),
            suggestion = Tx.of("hookcheck_conflict_lib_tombstone_suggestion"),
        ),
        KnownRootModuleRule(
            idLower = "freezeit",
            displayName = Tx.of("hookcheck_conflict_freezeit_root_name"),
            severity = ConflictSeverity.CRITICAL,
            detail = Tx.of("hookcheck_conflict_freezeit_root_detail"),
            suggestion = Tx.of("hookcheck_conflict_freezeit_root_suggestion"),
        ),
        KnownRootModuleRule(
            idLower = "frozen",
            displayName = Tx.of("hookcheck_conflict_frozen_root_name"),
            severity = ConflictSeverity.CRITICAL,
            detail = Tx.of("hookcheck_conflict_frozen_root_detail"),
            suggestion = Tx.of("hookcheck_conflict_frozen_root_suggestion"),
        ),
        KnownRootModuleRule(
            idLower = "universal-gms-doze",
            displayName = "Universal GMS Doze",
            severity = ConflictSeverity.WARNING,
            detail = Tx.of("hookcheck_conflict_gms_doze_detail"),
            suggestion = Tx.of("hookcheck_conflict_gms_doze_suggestion"),
        ),
    )

    private val KNOWN_ROOT_MODULE_BY_ID: Map<String, KnownRootModuleRule> =
        KNOWN_ROOT_MODULES.associateBy { it.idLower }

    private const val MAX_ROOT_MODULES_SCAN = 64

    /**
     * 纯函数冲突评估入口（供运行期与纯 JVM 单元测试共用）。
     */
    fun evaluate(
        properties: Map<String, String>,
        enabledPackages: Set<String>,
        rootModules: List<ScannedRootModule>,
        scannedRootModules: Boolean = false,
        lsposedModules: Map<String, LsposedModuleState>? = null,
    ): ConflictReport {
        val items = ArrayList<ConflictItem>()

        // 1. 系统属性检测：识别被 resetprop / 附加模块关闭的官方 Greeze/Millet 开关
        val disabledProps = ArrayList<Pair<String, String>>()
        for ((key, desc) in MILLET_DISABLE_PROPERTIES) {
            val raw = properties[key]?.trim().orEmpty()
            if (isExplicitFalse(raw)) {
                disabledProps.add(key to TxInline.of("hookcheck_conflict_prop_entry", "$key=$raw", desc))
            }
        }
        val handshakeForced = isExplicitTrue(properties[PROP_MILLET_HANDSHAKE]?.trim().orEmpty())
        if (disabledProps.isNotEmpty()) {
            val detail = buildString {
                append(disabledProps.joinToString(TxInline.of("hookcheck_sep_semicolon")) { it.second })
                if (handshakeForced) {
                    append(TxInline.of("hookcheck_conflict_handshake_suffix", "$PROP_MILLET_HANDSHAKE=true"))
                }
            }
            val deleteCmd = disabledProps.joinToString(" && ") { "resetprop --delete ${it.first}" }
            items.add(
                ConflictItem(
                    id = "prop_millet_disabled",
                    category = ConflictCategory.PROPERTY,
                    severity = ConflictSeverity.CRITICAL,
                    title = Tx.plural("hookcheck_conflict_props_title", disabledProps.size),
                    detail = detail,
                    suggestion = Tx.of("hookcheck_conflict_props_suggestion", deleteCmd),
                )
            )
        }

        // 2. 已启用的 Root 模块检测（已知清单 + 动态脚本属性检测）
        val reportedModuleIds = HashSet<String>()
        for (mod in rootModules) {
            val idLower = mod.id.trim().lowercase()
            if (idLower.isEmpty() || !reportedModuleIds.add(idLower)) continue
            val known = KNOWN_ROOT_MODULE_BY_ID[idLower]
            if (known != null) {
                val detail = if (mod.disabledPropsInScripts.isNotEmpty()) {
                    Tx.of(
                        "hookcheck_conflict_detail_with_script_hits",
                        known.detail,
                        mod.disabledPropsInScripts.joinToString(", "),
                    )
                } else {
                    known.detail
                }
                items.add(
                    ConflictItem(
                        id = "root_mod_$idLower",
                        category = ConflictCategory.ROOT_MODULE,
                        severity = if (mod.disabledPropsInScripts.isNotEmpty()) ConflictSeverity.CRITICAL else known.severity,
                        title = Tx.of("hookcheck_conflict_title_with_id", known.displayName, mod.id),
                        detail = detail,
                        suggestion = known.suggestion,
                    )
                )
            } else if (mod.disabledPropsInScripts.isNotEmpty()) {
                val displayName = mod.name.ifBlank { mod.id }
                items.add(
                    ConflictItem(
                        id = "root_mod_script_$idLower",
                        category = ConflictCategory.ROOT_MODULE,
                        severity = ConflictSeverity.CRITICAL,
                        title = Tx.of("hookcheck_conflict_script_module_title", displayName, mod.id),
                        detail = Tx.of(
                            "hookcheck_conflict_script_module_detail",
                            mod.disabledPropsInScripts.joinToString(", "),
                        ),
                        suggestion = Tx.of("hookcheck_conflict_script_module_suggestion", displayName),
                    )
                )
            }
        }

        // 3. 已安装且未禁用的第三方冲突模块 App 检测。
        // - LSPosed 墓碑模块：成功读取 LSPosed 配置库后，仅在确认已启用且勾选 system/android 作用域时报错
        //   （停用、未勾选系统作用域或库中无记录均放行）；未获 Root 无法核验时降级为不阻断必要检测的信息提示。
        // - 非 LSPosed 独立守护进程控制端（如 Freezeit）：保持原有告警判定。
        for (rule in KNOWN_CONFLICT_APPS) {
            if (rule.packageName !in enabledPackages) continue
            if (rule.isLsposedModule) {
                if (lsposedModules != null) {
                    val lsposed = lsposedModules[rule.packageName]
                    if (lsposed == null || !lsposed.hooksFrozenPipeline) continue
                    items.add(
                        ConflictItem(
                            id = "app_${rule.packageName}",
                            category = ConflictCategory.APP_PACKAGE,
                            severity = rule.severity,
                            title = Tx.of("hookcheck_conflict_title_with_pkg", rule.displayName, rule.packageName),
                            detail = rule.detail,
                            suggestion = rule.suggestion,
                        )
                    )
                } else {
                    items.add(
                        ConflictItem(
                            id = "app_${rule.packageName}",
                            category = ConflictCategory.APP_PACKAGE,
                            severity = ConflictSeverity.INFO,
                            title = Tx.of("hookcheck_conflict_title_with_pkg", rule.displayName, rule.packageName),
                            detail = Tx.of("hookcheck_conflict_unverified_lsposed_detail"),
                            suggestion = Tx.of("hookcheck_conflict_unverified_lsposed_suggestion"),
                        )
                    )
                }
            } else {
                items.add(
                    ConflictItem(
                        id = "app_${rule.packageName}",
                        category = ConflictCategory.APP_PACKAGE,
                        severity = rule.severity,
                        title = Tx.of("hookcheck_conflict_title_with_pkg", rule.displayName, rule.packageName),
                        detail = rule.detail,
                        suggestion = rule.suggestion,
                    )
                )
            }
        }

        val sorted = items.sortedWith(
            compareBy<ConflictItem> { it.severity.ordinal }
                .thenBy { it.category.ordinal }
                .thenBy { it.id }
        )
        return ConflictReport(
            items = sorted,
            scannedRootModules = scannedRootModules,
            lsposedStateVerified = lsposedModules != null,
        )
    }

    /**
     * 在 IO 线程按需扫描本机冲突属性、已安装冲突模块与（若已授 Root）已启用 Root 模块。
     *
     * [allowRootPrompt] 只由用户主动触发的刷新传入：冷启动自动扫描不得弹超级用户授权；
     * 用户手动刷新时补一次授权，才能读到 LSPosed 模块状态与 Root 模块清单。
     */
    fun scan(context: Context, allowRootPrompt: Boolean = false): ConflictReport {
        if (allowRootPrompt && !RootHelper.isRootGranted) {
            try {
                RootHelper.requestRoot(5_000L)
            } catch (_: Throwable) {
            }
        }
        val properties = LinkedHashMap<String, String>()
        for ((key, _) in MILLET_DISABLE_PROPERTIES) {
            properties[key] = VersionGate.getSystemProperty(key)
        }
        properties[PROP_MILLET_HANDSHAKE] = VersionGate.getSystemProperty(PROP_MILLET_HANDSHAKE)

        val enabledPackages = scanEnabledConflictPackages(context)
        val (rootModules, scannedRoot) = scanEnabledRootModules()
        val lsposedModules = LsposedModuleReader.read(context)

        return evaluate(
            properties = properties,
            enabledPackages = enabledPackages,
            rootModules = rootModules,
            scannedRootModules = scannedRoot,
            lsposedModules = lsposedModules,
        )
    }

    private fun scanEnabledConflictPackages(context: Context): Set<String> {
        val pm = context.packageManager
        val matched = LinkedHashSet<String>()
        for (rule in KNOWN_CONFLICT_APPS) {
            val info = runCatching { pm.getApplicationInfo(rule.packageName, 0) }.getOrNull() ?: continue
            if (!info.enabled) continue
            val state = runCatching { pm.getApplicationEnabledSetting(rule.packageName) }
                .getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            val disabled = state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED
            if (!disabled) {
                matched.add(rule.packageName)
            }
        }
        return matched
    }

    /**
     * 仅在已获得 Root 授权时执行一次轻量只读脚本扫描 `/data/adb/modules`，
     * 跳过带 `disable` / `remove` 标记的停用模块，限制最多 64 个模块。
     */
    private fun scanEnabledRootModules(): Pair<List<ScannedRootModule>, Boolean> {
        if (!RootHelper.isRootGranted) return emptyList<ScannedRootModule>() to false
        val script = """
            n=0
            for d in /data/adb/modules/*; do
              [ -d "${'$'}d" ] || continue
              [ -f "${'$'}d/disable" ] && continue
              [ -f "${'$'}d/remove" ] && continue
              n=${'$'}((n+1))
              [ "${'$'}n" -gt $MAX_ROOT_MODULES_SCAN ] && break
              id=${'$'}{d##*/}
              name=""
              if [ -f "${'$'}d/module.prop" ]; then
                name=${'$'}(grep -m1 '^name=' "${'$'}d/module.prop" 2>/dev/null | cut -d= -f2- | tr '|\r\n' '   ')
              fi
              hits=""
              for f in "${'$'}d/post-fs-data.sh" "${'$'}d/service.sh" "${'$'}d/system.prop"; do
                [ -f "${'$'}f" ] || continue
                for k in persist.sys.gz.enable persist.sys.powmillet.enable persist.sys.brightmillet.enable persist.sys.greeze.freezebinder persist.sys.millet.enable; do
                  if grep -Eq "${'$'}k[[:space:]=]+(false|0)([[:space:]]|${'$'})" "${'$'}f" 2>/dev/null; then
                    hits="${'$'}hits,${'$'}k"
                  fi
                done
              done
              printf '%s|%s|%s\n' "${'$'}id" "${'$'}name" "${'$'}{hits#,}"
            done
        """.trimIndent()
        val lines = runCatching { RootHelper.execSu(script) }.getOrNull() ?: return emptyList<ScannedRootModule>() to false
        return parseRootModuleScanOutput(lines) to true
    }

    internal fun parseRootModuleScanOutput(lines: List<String>): List<ScannedRootModule> {
        val result = ArrayList<ScannedRootModule>()
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val parts = trimmed.split('|', limit = 3)
            val id = parts.getOrNull(0)?.trim().orEmpty()
            if (id.isEmpty()) continue
            val name = parts.getOrNull(1)?.trim().orEmpty()
            val hits = parts.getOrNull(2)
                ?.split(',')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.distinct()
                .orEmpty()
            result.add(ScannedRootModule(id = id, name = name, disabledPropsInScripts = hits))
        }
        return result
    }

    private fun isExplicitFalse(value: String): Boolean =
        value.equals("false", ignoreCase = true) || value == "0"

    private fun isExplicitTrue(value: String): Boolean =
        value.equals("true", ignoreCase = true) || value == "1"
}
