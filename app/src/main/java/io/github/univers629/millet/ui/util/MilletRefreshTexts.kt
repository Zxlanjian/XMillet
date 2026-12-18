package io.github.univers629.millet.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.univers629.millet.R

/** 下拉刷新的四段提示文案（下拉中 / 达到阈值 / 刷新中 / 完成），按当前语言解析。 */
val MilletRefreshTexts: List<String>
    @Composable get() = listOf(
        stringResource(R.string.shell_refresh_pull),
        stringResource(R.string.shell_refresh_release),
        stringResource(R.string.shell_refresh_refreshing),
        stringResource(R.string.shell_refresh_done),
    )
