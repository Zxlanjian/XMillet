package io.github.univers629.millet.ui.model

import io.github.univers629.millet.core.Tx

/** 墓碑统计页里可以单独开关的板块。 */
enum class TombSection(val id: String, val label: String) {
    RANK("rank", Tx.of("stats_section_rank")),
    NATIVE_RECORDS("native_records", Tx.of("stats_section_native_records")),
    WAKE_REASONS("wake_reasons", Tx.of("stats_section_wake_reasons")),
    TIME_DISTRIBUTION("time_distribution", Tx.of("stats_section_time_distribution")),
    DOZE("doze", Tx.of("stats_section_doze")),
    INTERVENTION("intervention", Tx.of("stats_section_intervention")),
    RECENT("recent", Tx.of("stats_section_recent")),
    ;

    companion object {
        val allIds: Set<String> = entries.map { it.id }.toSet()

        /** 未保存过时默认全部显示；只保留已知 id，避免旧数据里的废弃项。 */
        fun parse(raw: Set<String>?): Set<String> {
            if (raw == null) return allIds
            val known = entries.map { it.id }.toSet()
            return raw.filterTo(mutableSetOf()) { it in known }
        }
    }
}
