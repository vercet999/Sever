package com.thevercet.sever.data.local

enum class DirectiveClass {
    KINETIC, COGNITIVE, PROTOCOL, RESTRICTION, ACQUISITION, WELLNESS
}

enum class ThreatLevel {
    LOW, ELEVATED, SEVERE, CRITICAL
}

enum class DirectiveStatus {
    ACTIVE, PENDING, COMPLETED, FAILED
}
