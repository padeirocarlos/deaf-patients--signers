package org.pontedesinais.kiosk

import android.app.Activity
import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context

/**
 * Turns Android lock task (kiosk) mode on and off (NFR-5).
 *
 * On a facility tablet that has been provisioned as device owner (see KioskAdminReceiver),
 * [enable] locks the tablet to this app with no prompt, and the patient cannot leave. On an
 * ordinary device (a developer's phone) nothing is locked, so the app still runs normally
 * for testing — kiosk is a facility-tablet feature, not a patient-facing one.
 *
 * All calls go through the Android framework, so this is checked on a real tablet, not in a
 * unit test.
 */
class KioskController(private val activity: Activity) {

    private val dpm =
        activity.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val admin = ComponentName(activity, KioskAdminReceiver::class.java)

    val isDeviceOwner: Boolean get() = dpm.isDeviceOwnerApp(activity.packageName)

    /** Lock the tablet to this app. Safe to call repeatedly (a no-op once locked). */
    fun enable() {
        if (!isDeviceOwner) return
        // Allow only this app under lock task, then start it.
        dpm.setLockTaskPackages(admin, arrayOf(activity.packageName))
        if (!isLocked()) {
            runCatching { activity.startLockTask() }
        }
    }

    /** Leave kiosk mode (staff only — see the exit on the home screen). */
    fun disable() {
        if (isLocked()) {
            runCatching { activity.stopLockTask() }
        }
    }

    fun isLocked(): Boolean {
        val am = activity.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
    }
}
