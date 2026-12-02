/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.notein.misc.gms

import app.morphe.patcher.Fingerprint

internal object MakeGooglePlayServicesAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    name = "makeGooglePlayServicesAvailable",
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = listOf("Landroid/app/Activity;"),
)
