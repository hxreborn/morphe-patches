/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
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
