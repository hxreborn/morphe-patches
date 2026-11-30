/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonmail.misc.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object PostNotificationFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("I", "Landroid/app/Notification;"),
    filters = listOf(
        string("android.support.useSideChannel"),
        methodCall(
            definingClass = "Landroid/app/NotificationManager;",
            name = "notify",
            parameters = listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;"),
        ),
    ),
)
