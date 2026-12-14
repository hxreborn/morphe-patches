/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.hiddensettings.ads

import app.morphe.patcher.Fingerprint

internal object ConsentRequestFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Use new ConsentDebugSettings.Builder().addTestDeviceHashedId(\""),
)
