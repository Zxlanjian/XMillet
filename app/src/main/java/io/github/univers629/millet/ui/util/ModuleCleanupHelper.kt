package io.github.univers629.millet.ui.util

import android.content.Context
import android.provider.Settings
import io.github.univers629.millet.R
import io.github.univers629.millet.core.BatteryPolicyJournal
import io.github.univers629.millet.core.Logger
import io.github.univers629.millet.core.NoRestrictSync
import io.github.univers629.millet.core.RootHelper
import io.github.univers629.millet.core.SystemBatteryOptimizationHelper
import io.github.univers629.millet.ipc.PowerKeeperBinderClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * App 侧「清理系统残留（卸载前）」执行器。
 *
 * 优先走 `system_server` Binder 通道（免 Root）；若模块已禁用或未连接，仅在用户主动点击时
 * 尝试 Root 兜底清理 `/data/system/XMillet/`、旧版系统记账键、强制 Doze 与省电策略账本。
 */
object ModuleCleanupHelper {

    data class CleanupUiResult(
        val success: Boolean,
        val summary: String,
    )

    suspend fun runCleanup(
        context: Context,
        revertBatteryPolicies: Boolean,
        pausePersistence: Boolean = false,
    ): CleanupUiResult = withContext(Dispatchers.IO) {
        val res = context.resources
        val separator = context.getString(R.string.settings_cleanup_list_separator)
        val journal = if (revertBatteryPolicies) BatteryPolicyJournal.readAll(context) else emptyMap()

        val viaModule = PowerKeeperBinderClient.cleanupResidue(
            batteryReverts = journal,
            deleteDataDir = true,
            pausePersistence = pausePersistence,
        )
        if (viaModule != null && viaModule.ok) {
            if (revertBatteryPolicies && journal.isNotEmpty()) {
                BatteryPolicyJournal.clear(context)
            }
            val details = buildList {
                add(res.getQuantityString(R.plurals.settings_cleanup_files, viaModule.deletedFilesCount, viaModule.deletedFilesCount))
                if (viaModule.removedNoRestrictCount > 0) {
                    add(res.getQuantityString(R.plurals.settings_cleanup_legacy_keys, viaModule.removedNoRestrictCount, viaModule.removedNoRestrictCount))
                }
                if (viaModule.revertedBatteryCount > 0) {
                    add(res.getQuantityString(R.plurals.settings_cleanup_reverted, viaModule.revertedBatteryCount, viaModule.revertedBatteryCount))
                }
            }
            return@withContext CleanupUiResult(
                success = true,
                summary = context.getString(R.string.settings_cleanup_done, details.joinToString(separator)),
            )
        }

        // 模块未连接时退回 Root 兜底（兜底「先禁用 → 重启 → 再卸载」场景）
        if (!RootHelper.isRootGranted) {
            RootHelper.requestRoot()
        }
        if (!RootHelper.isRootGranted) {
            return@withContext CleanupUiResult(
                success = false,
                summary = context.getString(R.string.settings_cleanup_no_root),
            )
        }

        var revertedCount = 0
        if (revertBatteryPolicies && journal.isNotEmpty()) {
            val revertedPkgs = ArrayList<String>()
            for ((pkg, origNoRestrict) in journal) {
                val ok = if (origNoRestrict) {
                    SystemBatteryOptimizationHelper.setAppIgnoringBatteryOptimization(
                        context = context,
                        packageName = pkg,
                        recordJournal = false,
                    )
                } else {
                    SystemBatteryOptimizationHelper.restoreAppBatteryOptimizationToDefault(
                        context = context,
                        packageName = pkg,
                        recordJournal = false,
                    )
                }
                if (ok) {
                    revertedCount++
                    revertedPkgs.add(pkg)
                }
            }
            BatteryPolicyJournal.remove(context, revertedPkgs)
        }

        val removedLegacy = reclaimLegacyViaRoot(context)
        val script = buildString {
            appendLine("cmd deviceidle unforce 2>/dev/null || true")
            appendLine("rm -rf ${Logger.LOCAL_LOG_DIR}")
            appendLine("settings delete system ${NoRestrictSync.TRACKING_KEY} 2>/dev/null || true")
        }
        val execOk = runCatching {
            RootHelper.execSu(script)
            true
        }.getOrDefault(false)

        if (!execOk) {
            return@withContext CleanupUiResult(
                success = false,
                summary = context.getString(R.string.settings_cleanup_root_failed),
            )
        }
        val parts = buildList {
            add(context.getString(R.string.settings_cleanup_root_done))
            if (removedLegacy > 0) add(res.getQuantityString(R.plurals.settings_cleanup_legacy_keys, removedLegacy, removedLegacy))
            if (revertedCount > 0) add(res.getQuantityString(R.plurals.settings_cleanup_reverted, revertedCount, revertedCount))
        }
        CleanupUiResult(success = true, summary = parts.joinToString(separator))
    }

    internal fun shellSingleQuote(raw: String): String =
        "'${raw.replace("'", "'\\''")}'"

    internal fun parsePowerKeeperNoRestrictPackages(output: String): Set<String> {
        if (output.isBlank()) return emptySet()
        val result = LinkedHashSet<String>()
        val pkgRegex = Regex("""(?:^|[,\s])pkgName=([^,\s]+)""")
        for (line in output.lineSequence()) {
            if (!line.contains("bgControl=noRestrict")) continue
            val match = pkgRegex.find(line) ?: continue
            val pkg = match.groupValues[1].trim()
            if (pkg.isNotEmpty()) result.add(pkg)
        }
        return result
    }

    private fun reclaimLegacyViaRoot(context: Context): Int {
        return runCatching {
            val cr = context.contentResolver
            val rawTracked = Settings.System.getString(cr, NoRestrictSync.TRACKING_KEY) ?: return@runCatching 0
            val written = NoRestrictSync.split(rawTracked)
            if (written.isEmpty()) return@runCatching 0
            val current = NoRestrictSync.split(Settings.System.getString(cr, NoRestrictSync.SYSTEM_KEY))
            val keepExplicit = runCatching {
                val queryOut = RootHelper.execSu(
                    "content query --uri content://com.miui.powerkeeper.configure/userTable " +
                        "--projection pkgName:bgControl --where \"bgControl='noRestrict'\""
                )
                parsePowerKeeperNoRestrictPackages(queryOut.joinToString("\n"))
            }.getOrNull() ?: emptySet()
            val next = NoRestrictSync.resolveReclaim(current, written, keepExplicit)
            val removed = current.size - next.size
            if (next != current) {
                val quoted = shellSingleQuote(next.joinToString(", "))
                RootHelper.execSu("settings put system ${NoRestrictSync.SYSTEM_KEY} $quoted")
            }
            removed
        }.getOrDefault(0)
    }
}
