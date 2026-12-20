package com.thevercet.sever.data.local

enum class DirectiveClass(
    val displayLabel: String,
    val suggestedThreat: ThreatLevel
) {
    PHYSICAL("Physical", ThreatLevel.ELEVATED),
    MENTAL("Mental", ThreatLevel.ELEVATED),
    PROFESSIONAL("Professional", ThreatLevel.SEVERE),
    FINANCIAL("Financial", ThreatLevel.SEVERE),
    SOCIAL("Social", ThreatLevel.LOW),
    RESTRICTION("Restriction", ThreatLevel.SEVERE);

    companion object {
        fun fromInput(value: String): DirectiveClass =
            entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayLabel.equals(value, ignoreCase = true)
            } ?: PROFESSIONAL
    }
}

enum class ThreatLevel(val displayLabel: String) {
    LOW("ROUTINE"),
    ELEVATED("IMPORTANT"),
    SEVERE("SERIOUS"),
    CRITICAL("CRITICAL");

    companion object {
        fun fromInput(value: String): ThreatLevel =
            entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayLabel.equals(value, ignoreCase = true)
            } ?: LOW
    }
}

enum class DirectiveStatus {
    ACTIVE, PENDING, COMPLETED, FAILED
}

enum class DailyReportOutcome {
    SUCCESS, FAILURE, MISSED
}
