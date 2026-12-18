package io.github.univers629.millet.core

/**
 * 延迟本地化的文本引用（与语言无关）。
 *
 * 没有 Android [android.content.Context] 的代码（运行在 system_server / PowerKeeper 中的 Hook、
 * 纯 Kotlin 策略对象、由 JVM 单元测试覆盖的 ViewModel）无法调用 `getString`。
 * 这类代码改为返回一个「编码字符串」，其中记录字符串资源名与参数；UI 侧再通过
 * `TxResolver`（`ui/util/TxResolver.kt`）按用户当前语言解析。
 *
 * 编码格式（使用 Unicode 私用区字符作为标记：不属于空白字符，因此可安全经过 trim()/strip()、
 * Binder、按 `|` 清洗的编解码器以及 JSON）：
 *   `\uE001<资源名>[\uE003<参数>]*`             → getString(资源名, 参数…)
 *   `\uE002<资源名>\uE003<数量>[\uE003<参数>]*` → getQuantityString(资源名, 数量, 参数…)
 *
 * 参数本身也可以是 Tx 编码字符串（支持多层嵌套），解析时递归处理。
 * 资源一律**按名称**查找而非 R id：Hook 侧在重启 / 热重载前可能仍运行旧版 dex，
 * 而 R id 在不同构建之间并不稳定。
 * 不带标记的普通字符串解析结果即其本身，因此原始值（包名、数字、旧版数据）可共用同一字段。
 */
object Tx {
    const val MARK: Char = '\uE001'
    const val MARK_PLURAL: Char = '\uE002'
    const val SEP: Char = '\uE003'

    /** 引用字符串资源 [name]，并以 [args] 格式化。 */
    fun of(name: String, vararg args: Any?): String = buildString {
        append(MARK).append(name)
        for (a in args) append(SEP).append(sanitizeArg(a))
    }

    /** 引用复数资源 [name]；[count] 用于选择数量形式，同时作为参数 `%1$d`。 */
    fun plural(name: String, count: Int, vararg args: Any?): String = buildString {
        append(MARK_PLURAL).append(name).append(SEP).append(count)
        for (a in args) append(SEP).append(sanitizeArg(a))
    }

    fun isEncoded(s: String?): Boolean =
        s != null && s.isNotEmpty() && (s[0] == MARK || s[0] == MARK_PLURAL)

    /** 解析后的结构，供解析器与测试使用。 */
    data class Ref(val name: String, val plural: Boolean, val count: Int, val args: List<String>)

    fun parse(s: String): Ref? {
        if (!isEncoded(s)) return null
        val plural = s[0] == MARK_PLURAL
        val body = s.substring(1)
        // 嵌套参数中的 SEP 已由 sanitizeArg 转义，因此这里只会按顶层拆分。
        val parts = body.split(SEP)
        val name = parts[0]
        return if (plural) {
            val count = parts.getOrNull(1)?.toIntOrNull() ?: 0
            Ref(name, true, count, parts.drop(2).map(::unescapeArg))
        } else {
            Ref(name, false, 0, parts.drop(1).map(::unescapeArg))
        }
    }

    // 嵌套参数中的 ESC 与 SEP 依次转义，保证任意嵌套深度下外层只按顶层 SEP 拆分。
    private const val ESC: Char = '\uE004'
    private const val ESC_SEP: Char = '\uE005'

    private fun sanitizeArg(a: Any?): String = buildString {
        for (ch in a.toString()) {
            when (ch) {
                ESC -> append(ESC).append(ESC)
                SEP -> append(ESC).append(ESC_SEP)
                else -> append(ch)
            }
        }
    }

    private fun unescapeArg(a: String): String = buildString(a.length) {
        var i = 0
        while (i < a.length) {
            val ch = a[i]
            if (ch == ESC && i + 1 < a.length) {
                when (a[i + 1]) {
                    ESC -> {
                        append(ESC)
                        i += 2
                        continue
                    }
                    ESC_SEP -> {
                        append(SEP)
                        i += 2
                        continue
                    }
                }
            }
            append(ch)
            i++
        }
    }
}
