/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.neetprep.misc.tracking

import app.morphe.patcher.Fingerprint

internal object ConfigureCrashReportingFingerprint : Fingerprint(
    definingClass = "Lcom/lernr/app/CommonApplication;",
    name = "configureCrashReporting",
    returnType = "V",
    parameters = emptyList(),
)

internal object ClarityInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/clarity/Clarity;",
    name = "initialize",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Landroid/content/Context;", "Lcom/microsoft/clarity/ClarityConfig;"),
)

internal object CleverTapShouldDropEventFingerprint : Fingerprint(
    definingClass = "Lcom/clevertap/android/sdk/events/EventMediator;",
    name = "shouldDropEvent",
    returnType = "Z",
    parameters = listOf("Lorg/json/JSONObject;", "I"),
)

internal object CrashlyticsEnqueueReportFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/send/DataTransportCrashlyticsReportSender;",
    name = "enqueueReport",
    returnType = "Lcom/google/android/gms/tasks/Task;",
)

internal object CrashlyticsLoadSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/settings/SettingsController;",
    name = "loadSettingsData",
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = listOf("Ljava/util/concurrent/Executor;"),
)
