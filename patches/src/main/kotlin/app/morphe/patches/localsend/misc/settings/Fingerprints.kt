/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.localsend.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object LaunchUrlFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.android.browser.headers"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "startActivity"),
    ),
)
