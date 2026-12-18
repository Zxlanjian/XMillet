package io.github.univers629.millet.ui.util

import androidx.compose.runtime.Immutable
import io.github.univers629.millet.core.Tx
import io.github.univers629.millet.ui.model.AppIconSource

@Immutable
data class StatsPackageMember(
    val packageName: String,
    val label: String,
    val iconSource: AppIconSource? = null,
    val isSystem: Boolean = false,
)

internal fun sortedStatsMemberPackages(packageNames: List<String>?): List<String> =
    packageNames.orEmpty().filter { it.isNotBlank() }.distinct().sorted()

internal fun statsGroupLabel(members: List<StatsPackageMember>): String {
    val names = members.take(2).joinToString(" + ") { it.label.ifBlank { it.packageName } }
    return when {
        members.isEmpty() -> Tx.of("main_shared_app")
        members.size > 2 -> Tx.plural("main_shared_group_more", members.size, names)
        else -> names
    }
}

internal fun canStackStatsMemberIcons(memberCount: Int, availableIcons: List<Boolean>): Boolean =
    memberCount == 2 && availableIcons.size == 2 && availableIcons.all { it }
