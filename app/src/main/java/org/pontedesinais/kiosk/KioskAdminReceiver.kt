package org.pontedesinais.kiosk

import android.app.admin.DeviceAdminReceiver

/**
 * Lets a facility tablet make this app its device owner, which is what allows true kiosk
 * (lock task) mode — the tablet runs only Ponte de Sinais (NFR-5, constitution rule 9:
 * the standard Android way, no extra library).
 *
 * Provision once per tablet, with the tablet freshly reset and no Google account:
 *   adb shell dpm set-device-owner org.pontedesinais/.kiosk.KioskAdminReceiver
 *
 * After that the app locks itself to the screen automatically (see KioskController).
 */
class KioskAdminReceiver : DeviceAdminReceiver()
