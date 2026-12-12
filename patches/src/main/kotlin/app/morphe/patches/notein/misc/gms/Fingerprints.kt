/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.notein.misc.gms

import app.morphe.patcher.Fingerprint

internal object MakeGooglePlayServicesAvailableFingerprint : Fingerprint(
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = listOf("L"),
    strings = listOf("makeGooglePlayServicesAvailable must be called from the main thread"),
)
