/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.apkextractor.misc.premium

import app.morphe.patcher.Fingerprint

internal object ApplicationOnCreateFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(
        "autoStartAppPreferences123",
        "engagementNotificationsEnabled",
        "com.sugarapps.apkextractor.action.INSTALL_RESULT",
    ),
)
