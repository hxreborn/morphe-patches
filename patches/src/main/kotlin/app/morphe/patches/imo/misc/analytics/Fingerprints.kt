/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.imo.shared.RemoteSettingFingerprint

private const val APPSFLYER_CLASS = "Lcom/appsflyer/AppsFlyerLib;"

internal object AppsFlyerStartFingerprint : Fingerprint(
    definingClass = "Lcom/imo/android/",
    filters = listOf(methodCall(definingClass = APPSFLYER_CLASS, name = "start")),
)

internal object AppsFlyerEventFingerprint : Fingerprint(
    definingClass = "Lcom/imo/android/",
    filters = listOf(methodCall(definingClass = APPSFLYER_CLASS, name = "logEvent")),
)

internal object FirebaseCollectionSettingFingerprint : RemoteSettingFingerprint("getAnalyticsCollectionenabled")

internal object MonitorEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/HashMap;", "L"),
    strings = listOf("monitor", "log_event"),
)

internal object StatEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("send_media_im", "bundle_stat", "msg_type"),
)

internal object AdvertisingIdCallbackFingerprint : Fingerprint(
    parameters = listOf("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;"),
)

internal object AdvertisingIdUploadFingerprint : Fingerprint(
    classFingerprint = AdvertisingIdCallbackFingerprint,
    returnType = "V",
    filters = listOf(methodCall(definingClass = "Landroid/os/AsyncTask;", name = "executeOnExecutor")),
)

internal object StatWorkerFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("stat_handler_"),
)

internal object StatTaskFingerprint : Fingerprint(
    classFingerprint = StatWorkerFingerprint,
    returnType = "Ljava/util/concurrent/Future;",
    parameters = listOf("Ljava/lang/Runnable;"),
)

internal object CrashStatFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    strings = listOf("reportGeneralEventAsync failed"),
)

internal object NetworkReportRateFingerprint : RemoteSettingFingerprint("getOverwallReport")
