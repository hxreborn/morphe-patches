/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object ThemeModeReadFingerprint : Fingerprint(
    parameters = emptyList(),
    custom = { method, _ -> method.returnType == "Z" || method.returnType == "I" },
    filters = listOf(
        string("THEME_MODE"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getInt"),
    ),
)

internal object SetDefaultNightModeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("setDefaultNightMode() called with an unknown mode"),
)
