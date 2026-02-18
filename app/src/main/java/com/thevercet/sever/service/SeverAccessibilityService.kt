package com.thevercet.sever.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class SeverAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // TODO: Implement app blocking logic
    }

    override fun onInterrupt() {
        // TODO: Handle service interruption
    }
}