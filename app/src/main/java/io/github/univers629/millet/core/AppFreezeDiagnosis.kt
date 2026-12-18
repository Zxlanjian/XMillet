package io.github.univers629.millet.core

/**
 * 单应用「为什么未冻结」诊断条目严重度。
 */
enum class DiagnosisSeverity {
    /** 明确阻止官方冻结的硬原因（白名单、无限制、云白名单、系统角色保护等）。 */
    BLOCKER,

    /** 当前运行态活跃占用（前台可见、音频、定位、前台服务等，结束后可恢复冻结）。 */
    ACTIVE,

    /** 辅助说明或上下文信息。 */
    INFO,
}

/**
 * 单条应用未冻结诊断项。
 */
data class AppFreezeDiagnosisItem(
    val code: String,
    val severity: DiagnosisSeverity,
    val title: String,
    val detail: String,
    val suggestion: String? = null,
)

/**
 * system_server 按需返回的单应用未冻结实时诊断报告。
 */
data class AppFreezeDiagnosisReport(
    val uid: Int,
    val packageName: String,
    val greezeReady: Boolean,
    val uidInGreezeFrozen: Boolean,
    val lastOfficialReasonRaw: String = "",
    val lastOfficialReasonSource: String = "",
    val lastOfficialReasonAgeMs: Long = -1L,
    val items: List<AppFreezeDiagnosisItem> = emptyList(),
)

/**
 * 官方 HyperOS `GreezeReason` 与 `AurogonFilterManager.mContinueReason` 翻译表及轻量编解码器。
 */
object AppFreezeDiagnosisCodec {

    private const val WIRE_VERSION = "v1"

    /**
     * 将 `AurogonFilterManager.mContinueReason` 整数位掩码映射为官方标准原因名。
     */
    fun filterMaskToReasonName(mask: Int): String = when (mask) {
        2 -> "AUDIO_APP"
        4 -> "DOWNLOAD_APP"
        8 -> "GPS_APP"
        16 -> "BLUETOOTH_APP"
        32 -> "VISIBLE_APP"
        64 -> "NO_RESTRICT_APP"
        128 -> "ROMOTE_VIEW_APP"
        256 -> "NO_ICON_APP"
        512 -> "TOP_APP"
        1024 -> "BACKUP_APP"
        2048 -> "IME_APP"
        4096 -> "VIBRATOR_APP"
        8192 -> "WIDGET_APP"
        16384 -> "VPN_APP"
        32768 -> "MUTIWINDOW_APP"
        65536 -> "FG_CONNECTION_APP"
        131072 -> "VALID_APP"
        262144 -> "CONTROLLER_APP"
        524288 -> "FOREGROUND_SERVICE_APP"
        1048576 -> "VIRTUAL_DISPLAY_APP"
        2097152 -> "ZYGOTE_APP"
        4194304 -> "INSTRUMENTATION_APP"
        8388608 -> "BROADCAST_LAUNCH_APP"
        16777216 -> "CAMERA_APP"
        33554432 -> "DYNAMIC_ISLAND"
        67108864 -> "WINDOW_OVERLAY"
        134217728 -> "TTS_APP"
        268435456 -> "APP_FUNCTION"
        536870912 -> "CARWITH_CAST"
        1073741824 -> "BIND_SYSTEMUI_APP"
        else -> if (mask > 0) "FILTER_MASK_$mask" else ""
    }

    /**
     * 将官方拒冻原因字符串转为人类可读的「标题 + 解释 + 严重度」。
     *
     * 标题与解释均为 [Tx] 编码串（`diag_official_<id>_title` / `_detail`），由 UI 侧按当前语言解析；
     * 本函数运行在 system_server，禁止直接引用资源 ID。
     */
    fun translateOfficialReason(raw: String): Triple<String, String, DiagnosisSeverity> {
        val normalized = raw.trim()
        val b = DiagnosisSeverity.BLOCKER
        val a = DiagnosisSeverity.ACTIVE
        // id, severity, 标题是否带原始原因码参数
        val (id, severity, titleArg) = when (normalized.lowercase()) {
            "no_restrict_app" -> Triple("no_restrict", b, false)
            "cloudwhite" -> Triple("cloudwhite", b, false)
            "whiteapp" -> Triple("whiteapp", b, false)
            "brightwhite", "brightwhite_app" -> Triple("brightwhite", a, false)
            "active audio", "audio_app" -> Triple("audio", a, false)
            "active gps", "gps_app" -> Triple("gps", a, false)
            "download_app", "dlpkg" -> Triple("download", a, false)
            "dynamic_island" -> Triple("dynamic_island", a, false)
            "window_overlay" -> Triple("window_overlay", a, false)
            "visible_app", "top_app" -> Triple("visible", a, true)
            "mutiwindow_app" -> Triple("multiwindow", a, false)
            "fgservice", "foreground_service_app", "fgservice_sys", "sys_fgservice" -> Triple("fgservice", a, true)
            "fg_connection_app", "fg_perceptible" -> Triple("fg_connection", a, true)
            "vpn_app" -> Triple("vpn", b, false)
            "bluetooth_app", "bluetooth" -> Triple("bluetooth", a, false)
            "camera_app" -> Triple("camera", a, false)
            "ime_app", "sys_ime_screenon" -> Triple("ime", b, true)
            "widget_app", "romote_view_app" -> Triple("widget", a, true)
            "wallpaper" -> Triple("wallpaper", b, false)
            "accessibility" -> Triple("accessibility", b, false)
            "deviceowner" -> Triple("deviceowner", b, false)
            "importantapp", "holdon" -> Triple("important", b, true)
            "systemapp" -> Triple("systemapp", b, false)
            "systemblack", "sysblack_plugged" -> Triple("systemblack", a, true)
            "googleapp" -> Triple("googleapp", b, false)
            "virtual_display_app", "carwith_cast" -> Triple("virtual_display", a, true)
            "backup_app" -> Triple("backup", a, false)
            "tts_app" -> Triple("tts", a, false)
            "no_icon_app" -> Triple("no_icon", b, false)
            "bind_systemui_app" -> Triple("bind_systemui", a, false)
            "broadcast_launch_app" -> Triple("broadcast_launch", a, false)
            "vibrator_app" -> Triple("vibrator", a, false)
            "valid_app" -> Triple("valid", a, false)
            "controller_app" -> Triple("controller", a, false)
            "zygote_app" -> Triple("zygote", b, false)
            "instrumentation_app" -> Triple("instrumentation", b, false)
            "app_function" -> Triple("app_function", a, false)
            "freeze_able" -> Triple("freeze_able", DiagnosisSeverity.INFO, false)
            else -> {
                return Triple(
                    Tx.of("diag_official_unknown_title", normalized),
                    Tx.of("diag_official_unknown_detail", normalized),
                    DiagnosisSeverity.ACTIVE,
                )
            }
        }
        val title = if (titleArg) {
            Tx.of("diag_official_${id}_title", normalized)
        } else {
            Tx.of("diag_official_${id}_title")
        }
        return Triple(title, Tx.of("diag_official_${id}_detail"), severity)
    }

    /** 相对时间（[Tx] 编码，UI 侧解析）；[ageMs] < 0 时返回空串。 */
    fun formatAge(ageMs: Long): String {
        if (ageMs < 0L) return ""
        val sec = ageMs / 1_000L
        return when {
            sec < 5L -> Tx.of("diag_age_just_now")
            sec < 60L -> Tx.plural("diag_age_seconds_ago", sec.toInt())
            sec < 3_600L -> Tx.plural("diag_age_minutes_ago", (sec / 60L).toInt())
            else -> Tx.plural("diag_age_hours_ago", (sec / 3_600L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        }
    }

    fun encode(report: AppFreezeDiagnosisReport): String = buildString {
        append(WIRE_VERSION)
            .append('|').append(report.uid)
            .append('|').append(sanitize(report.packageName))
            .append('|').append(if (report.greezeReady) 1 else 0)
            .append('|').append(if (report.uidInGreezeFrozen) 1 else 0)
            .append('|').append(sanitize(report.lastOfficialReasonRaw))
            .append('|').append(sanitize(report.lastOfficialReasonSource))
            .append('|').append(report.lastOfficialReasonAgeMs)
        for (item in report.items) {
            append('\n')
                .append(sanitize(item.code))
                .append('|').append(item.severity.name)
                .append('|').append(sanitize(item.title))
                .append('|').append(sanitize(item.detail))
                .append('|').append(sanitize(item.suggestion.orEmpty()))
        }
    }

    fun decode(raw: String?): AppFreezeDiagnosisReport? {
        if (raw.isNullOrBlank()) return null
        val lines = raw.split('\n')
        val header = lines.firstOrNull()?.split('|') ?: return null
        if (header.size < 8 || header[0] != WIRE_VERSION) return null
        val uid = header[1].toIntOrNull() ?: return null
        val pkg = header[2]
        val greezeReady = header[3] == "1"
        val uidFrozen = header[4] == "1"
        val lastRaw = header[5]
        val lastSource = header[6]
        val lastAgeMs = header[7].toLongOrNull() ?: -1L
        val items = ArrayList<AppFreezeDiagnosisItem>()
        for (i in 1 until lines.size) {
            val line = lines[i]
            if (line.isBlank()) continue
            val parts = line.split('|')
            if (parts.size < 4) continue
            val severity = runCatching { DiagnosisSeverity.valueOf(parts[1]) }
                .getOrDefault(DiagnosisSeverity.INFO)
            val suggestion = parts.getOrNull(4)?.takeIf { it.isNotBlank() }
            items.add(
                AppFreezeDiagnosisItem(
                    code = parts[0],
                    severity = severity,
                    title = parts[2],
                    detail = parts[3],
                    suggestion = suggestion,
                )
            )
        }
        return AppFreezeDiagnosisReport(
            uid = uid,
            packageName = pkg,
            greezeReady = greezeReady,
            uidInGreezeFrozen = uidFrozen,
            lastOfficialReasonRaw = lastRaw,
            lastOfficialReasonSource = lastSource,
            lastOfficialReasonAgeMs = lastAgeMs,
            items = items,
        )
    }

    // 只裁剪普通空白：Kotlin 默认 trim() 会把 U+001C..U+001F 视为空白，从而吃掉 Tx 编码的参数分隔符。
    private fun sanitize(input: String): String =
        input.replace('|', '/').replace('\n', ' ').replace('\r', ' ').trim { it == ' ' || it == '\t' }
}
