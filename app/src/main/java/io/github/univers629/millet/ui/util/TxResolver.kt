package io.github.univers629.millet.ui.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import io.github.univers629.millet.core.Tx

/**
 * 按当前语言将 [Tx] 编码字符串解析为应用资源中的文本。
 * 普通字符串原样返回；找不到的资源名回退为资源名本身，便于发现缺失而不会崩溃。
 */
object TxResolver {

    fun resolve(context: Context, s: String?): String = resolve(context.resources, context.packageName, s)

    @SuppressLint("DiscouragedApi")
    fun resolve(res: Resources, pkg: String, s: String?): String {
        if (s == null) return ""
        val ref = Tx.parse(s) ?: return s
        val args: Array<Any> = ref.args.map { arg ->
            if (Tx.isEncoded(arg)) resolve(res, pkg, arg) else arg
        }.toTypedArray()
        return runCatching {
            if (ref.plural) {
                val id = res.getIdentifier(ref.name, "plurals", pkg)
                if (id == 0) return ref.name
                res.getQuantityString(id, ref.count, ref.count, *args)
            } else {
                val id = res.getIdentifier(ref.name, "string", pkg)
                if (id == 0) return ref.name
                if (args.isEmpty()) res.getString(id) else res.getString(id, *args)
            }
        }.getOrDefault(ref.name)
    }
}

/** Compose 辅助函数：按当前语言解析可能经过 [Tx] 编码的字符串。 */
@Composable
@ReadOnlyComposable
fun txt(s: String?): String {
    LocalConfiguration.current // 语言变化时触发重组
    return TxResolver.resolve(LocalContext.current, s)
}

/** 非 Compose 场景的辅助函数。 */
fun Context.txt(s: String?): String = TxResolver.resolve(this, s)
