package io.github.univers629.millet.ui.screen

import io.github.univers629.millet.core.HookInstallRegistry
import io.github.univers629.millet.core.RootHelper
import io.github.univers629.millet.core.Tx
import io.github.univers629.millet.core.XposedPrefsBridge
import io.github.univers629.millet.ipc.HookCoverage
import io.github.univers629.millet.ipc.PowerKeeperBinderClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 校验主页顶部状态卡绿/黄/红三态与诊断引擎的一致性。
 */
class HomeStatusPresentationTest {

    private fun healthyCoverage(
        sysInstalled: Int = 39,
        pkInstalled: Int = 22,
        sysFailed: List<String> = emptyList(),
        pkFailed: List<String> = emptyList(),
        greezeRegistered: Boolean = true,
        controllerRegistered: Boolean = true,
    ): HookCoverage = HookCoverage(
        sys = HookInstallRegistry.Wire(
            installed = sysInstalled,
            total = sysInstalled + sysFailed.size,
            unsupported = emptyList(),
            gated = emptyList(),
            failed = sysFailed,
        ),
        pk = HookInstallRegistry.Wire(
            installed = pkInstalled,
            total = pkInstalled + pkFailed.size,
            unsupported = emptyList(),
            gated = emptyList(),
            failed = pkFailed,
        ),
        capabilities = mapOf(
            "greeze_registered" to greezeRegistered,
            "controller_registered" to controllerRegistered,
            HookCoverage.CAP_CONTROLLER to true,
        ),
    )

    private fun healthyRuntime(
        coverage: HookCoverage = healthyCoverage(),
        aurogonReady: Boolean = true,
        dozeReady: Boolean = true,
    ): PowerKeeperBinderClient.RuntimeStatusSnapshot = PowerKeeperBinderClient.RuntimeStatusSnapshot(
        binderAlive = true,
        greezeReady = true,
        aurogonReady = aurogonReady,
        dozeReady = dozeReady,
        powerKeeperConnected = true,
        hookCoverage = coverage,
    )

    private fun healthyKernelReport(): PowerKeeperBinderClient.KernelFreezerReport =
        PowerKeeperBinderClient.KernelFreezerReport(
            mode = RootHelper.KernelFreezer.CGROUP_V2,
            evidence = "CGROUP_V2_FROZEN",
            backend = "READY",
        )

    @Test
    fun allChecksPassed_showsGreenWorkingStatus() {
        val status = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(),
            kernelReport = healthyKernelReport(),
            romRecognized = true,
        )

        assertEquals(HomeStatusLevel.WORKING, status.level)
        assertEquals(Tx.of("main_home_status_working"), status.title)
        assertEquals("Greeze • PowerKeeper", status.modeLabel)
        assertEquals("61 Hooks", status.badgeLabel)
        assertTrue(status.showVersionSubtitle)
    }

    @Test
    fun hookInstallFailure_downgradesToYellowPartialStatus() {
        val status = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(
                coverage = healthyCoverage(sysFailed = listOf("S45_AUROGON_FILTER"))
            ),
            kernelReport = healthyKernelReport(),
            romRecognized = true,
        )

        assertEquals(HomeStatusLevel.PARTIAL, status.level)
        assertEquals(Tx.of("main_home_status_partial"), status.title)
        assertEquals(Tx.plural("main_home_mode_hooks_failed", 1), status.modeLabel)
        assertEquals(Tx.plural("main_home_badge_warnings", 1), status.badgeLabel)
        assertTrue(status.showVersionSubtitle)
    }

    @Test
    fun unconfirmedOfficialRegistrationOrMissingSubService_downgradesToYellow() {
        val unconfirmedChain = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(
                coverage = healthyCoverage(controllerRegistered = false)
            ),
            kernelReport = healthyKernelReport(),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.PARTIAL, unconfirmedChain.level)
        assertEquals(Tx.of("main_home_mode_chain_unconfirmed"), unconfirmedChain.modeLabel)

        val missingDoze = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(dozeReady = false),
            kernelReport = healthyKernelReport(),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.PARTIAL, missingDoze.level)
        assertEquals(Tx.of("main_home_mode_services_pending"), missingDoze.modeLabel)
    }

    @Test
    fun milletBackendDisabledOrMonitorsUnready_showsRedErrorStatus() {
        val disabled = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(),
            kernelReport = PowerKeeperBinderClient.KernelFreezerReport(
                mode = RootHelper.KernelFreezer.CGROUP_V2,
                evidence = "CGROUP_V2_FROZEN",
                backend = "DISABLED",
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.INACTIVE, disabled.level)
        assertEquals(Tx.of("main_home_status_error"), disabled.title)
        assertEquals(Tx.of("main_home_mode_backend_disabled"), disabled.modeLabel)
        assertEquals(Tx.plural("main_home_badge_failed", 1), disabled.badgeLabel)
        assertTrue(disabled.showVersionSubtitle)

        val monitorsUnready = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(),
            kernelReport = PowerKeeperBinderClient.KernelFreezerReport(
                mode = RootHelper.KernelFreezer.CGROUP_V2,
                evidence = "CGROUP_V2_FROZEN",
                backend = "MONITORS_UNREADY",
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.INACTIVE, monitorsUnready.level)
        assertEquals(Tx.of("main_home_status_error"), monitorsUnready.title)
        assertEquals(Tx.of("main_home_mode_monitors_unregistered"), monitorsUnready.modeLabel)
    }

    @Test
    fun frameworkMissingRemotePrefsIsRed_andMissingScopeOrStaleTargetIsYellow() {
        val noRemote = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(),
            kernelReport = healthyKernelReport(),
            frameworkState = XposedPrefsBridge.XposedFrameworkState(
                isServiceConnected = true,
                apiVersion = 102,
                supportsSystemHook = true,
                supportsRemotePrefs = false,
                scope = listOf("system", "com.miui.powerkeeper"),
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.INACTIVE, noRemote.level)
        assertEquals(Tx.of("main_home_status_error"), noRemote.title)
        assertEquals(Tx.of("main_home_mode_no_remote_prefs"), noRemote.modeLabel)

        val missingScope = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(),
            kernelReport = healthyKernelReport(),
            frameworkState = XposedPrefsBridge.XposedFrameworkState(
                isServiceConnected = true,
                apiVersion = 102,
                supportsSystemHook = true,
                supportsRemotePrefs = true,
                scope = listOf("system"),
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.PARTIAL, missingScope.level)
        assertEquals(Tx.plural("main_home_mode_scope_missing", 1), missingScope.modeLabel)
    }

    @Test
    fun kernelEvidenceUnconfirmed_showsYellowAfterProbe_butDoesNotFlickerBeforeProbe() {
        val beforeProbe = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(),
            kernelReport = null,
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.WORKING, beforeProbe.level)

        val afterProbeUnconfirmed = resolveHomeStatusPresentation(
            runtimeStatus = healthyRuntime(),
            kernelReport = PowerKeeperBinderClient.KernelFreezerReport(
                mode = RootHelper.KernelFreezer.UNKNOWN,
                evidence = "UNCONFIRMED",
                backend = "READY",
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.PARTIAL, afterProbeUnconfirmed.level)
        assertEquals(Tx.of("main_home_mode_kernel_unconfirmed"), afterProbeUnconfirmed.modeLabel)
    }

    @Test
    fun singleSideDegraded_showsYellowPartialStatus() {
        val greezeOnly = resolveHomeStatusPresentation(
            runtimeStatus = PowerKeeperBinderClient.RuntimeStatusSnapshot(
                binderAlive = true,
                greezeReady = true,
                aurogonReady = true,
                dozeReady = true,
                powerKeeperConnected = false,
                hookCoverage = healthyCoverage(sysInstalled = 39, pkInstalled = 0, controllerRegistered = false),
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.PARTIAL, greezeOnly.level)
        assertEquals(Tx.of("main_home_status_partial"), greezeOnly.title)
        assertEquals(Tx.of("main_home_mode_greeze_only"), greezeOnly.modeLabel)
        assertTrue(greezeOnly.showVersionSubtitle)

        val pkOnly = resolveHomeStatusPresentation(
            runtimeStatus = PowerKeeperBinderClient.RuntimeStatusSnapshot(
                binderAlive = true,
                greezeReady = false,
                powerKeeperConnected = true,
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.PARTIAL, pkOnly.level)
        assertEquals(Tx.of("main_home_status_partial"), pkOnly.title)
        assertEquals(Tx.of("main_home_mode_pk_only"), pkOnly.modeLabel)
        assertTrue(pkOnly.showVersionSubtitle)
    }

    @Test
    fun beforeInitialRuntimeCheck_defaultsToGreenWorkingWithoutRedFlash() {
        val preCheck = resolveHomeStatusPresentation(
            runtimeStatus = PowerKeeperBinderClient.RuntimeStatusSnapshot(),
            kernelReport = null,
            romRecognized = true,
            runtimeChecked = false,
        )

        assertEquals(HomeStatusLevel.WORKING, preCheck.level)
        assertEquals(Tx.of("main_home_status_working"), preCheck.title)
        assertEquals("Greeze • PowerKeeper", preCheck.modeLabel)
        assertEquals(Tx.of("main_ready"), preCheck.badgeLabel)
        assertTrue(preCheck.showVersionSubtitle)
    }

    @Test
    fun powerKeeperSettling_keepsGreenDuringGraceWindow_andExposesRealFailuresOrPostSettlePartial() {
        val transientMissingPk = PowerKeeperBinderClient.RuntimeStatusSnapshot(
            binderAlive = true,
            greezeReady = true,
            aurogonReady = true,
            dozeReady = true,
            powerKeeperConnected = false,
            hookCoverage = healthyCoverage(sysInstalled = 40, pkInstalled = 0, controllerRegistered = false),
        )

        val settling = resolveHomeStatusPresentation(
            runtimeStatus = transientMissingPk,
            kernelReport = null,
            romRecognized = true,
            runtimeChecked = true,
            powerKeeperSettling = true,
        )
        assertEquals(HomeStatusLevel.WORKING, settling.level)
        assertEquals(Tx.of("main_home_status_working"), settling.title)
        assertEquals("Greeze • PowerKeeper", settling.modeLabel)

        val settledStillDisconnected = resolveHomeStatusPresentation(
            runtimeStatus = transientMissingPk,
            kernelReport = null,
            romRecognized = true,
            runtimeChecked = true,
            powerKeeperSettling = false,
        )
        assertEquals(HomeStatusLevel.PARTIAL, settledStillDisconnected.level)
        assertEquals(Tx.of("main_home_mode_greeze_only"), settledStillDisconnected.modeLabel)

        val settlingWithSysHookFailure = resolveHomeStatusPresentation(
            runtimeStatus = transientMissingPk.copy(
                hookCoverage = healthyCoverage(
                    sysInstalled = 39,
                    pkInstalled = 0,
                    sysFailed = listOf("S46_DOZE_WHITELIST_APPIDS"),
                    controllerRegistered = false,
                )
            ),
            kernelReport = null,
            romRecognized = true,
            runtimeChecked = true,
            powerKeeperSettling = true,
        )
        assertEquals(HomeStatusLevel.PARTIAL, settlingWithSysHookFailure.level)
    }

    @Test
    fun binderOfflineOrNeitherSideReady_showsRedInactiveStatus() {
        val offline = resolveHomeStatusPresentation(
            PowerKeeperBinderClient.RuntimeStatusSnapshot(
                binderAlive = false,
                greezeReady = true,
                powerKeeperConnected = true,
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.INACTIVE, offline.level)
        assertEquals(Tx.of("main_home_status_inactive"), offline.title)
        assertEquals(Tx.of("main_home_status_service_disconnected"), offline.modeLabel)
        assertEquals(Tx.of("main_not_ready"), offline.badgeLabel)
        assertFalse(offline.showVersionSubtitle)

        val neither = resolveHomeStatusPresentation(
            PowerKeeperBinderClient.RuntimeStatusSnapshot(
                binderAlive = true,
                greezeReady = false,
                powerKeeperConnected = false,
            ),
            romRecognized = true,
        )
        assertEquals(HomeStatusLevel.INACTIVE, neither.level)
        assertEquals(Tx.of("main_home_status_inactive"), neither.title)
        assertFalse(neither.showVersionSubtitle)
    }
}
