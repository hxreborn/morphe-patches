/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.internetspeedmeter.statusbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val SILENT_CHANNEL_SUFFIX = "_lockscreen_v2"

internal object SpeedChannelCreationFingerprint : Fingerprint(
    filters = listOf(
        string(SILENT_CHANNEL_SUFFIX, StringComparisonType.ENDS_WITH),
        methodCall(definingClass = "Landroid/app/NotificationManager;", name = "createNotificationChannel"),
    ),
)

internal object SpeedNotificationBuilderFingerprint : Fingerprint(
    filters = listOf(
        string("show$SILENT_CHANNEL_SUFFIX"),
        methodCall(definingClass = "Landroid/app/Notification\$Builder;", name = "<init>"),
    ),
)
