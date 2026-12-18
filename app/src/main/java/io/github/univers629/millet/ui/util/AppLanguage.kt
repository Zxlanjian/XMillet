package io.github.univers629.millet.ui.util

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList

/**
 * 应用内语言选择：基于平台 per-app locale API（Android 13+，minSdk 33）。
 * 设置后系统会自动重建 Activity；与系统设置里的「应用语言」页面共用同一份状态。
 */
object AppLanguage {

    /** 选项对应的语言标签；空串表示跟随系统。顺序与 [nativeNames] 下标一致。 */
    val tags: List<String> = listOf("", "en", "fr", "de", "zh-CN")

    /**
     * 各语言以其自身语言书写的名称（不翻译）。下标 0（跟随系统）由调用方填入本地化文本。
     */
    val nativeNames: List<String> = listOf("", "English", "Français", "Deutsch", "简体中文")

    private fun manager(context: Context): LocaleManager? =
        context.getSystemService(LocaleManager::class.java)

    /** 当前应用语言标签；未单独设置（跟随系统）时返回空串。 */
    fun currentTag(context: Context): String {
        val locales = manager(context)?.applicationLocales ?: return ""
        if (locales.isEmpty) return ""
        return locales[0]?.toLanguageTag().orEmpty()
    }

    /** 当前设置对应 [tags] 中的下标；无法匹配时视为跟随系统（0）。 */
    fun currentIndex(context: Context): Int {
        val tag = currentTag(context)
        if (tag.isEmpty()) return 0
        return when (tag.substringBefore('-').lowercase()) {
            "en" -> 1
            "fr" -> 2
            "de" -> 3
            "zh" -> 4
            else -> 0
        }
    }

    /** 应用 [tags] 中下标为 [index] 的语言；平台随后会重建 Activity。 */
    fun apply(context: Context, index: Int) {
        val tag = tags.getOrElse(index) { "" }
        val lm = manager(context) ?: return
        lm.applicationLocales = if (tag.isEmpty()) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(tag)
        }
    }
}
