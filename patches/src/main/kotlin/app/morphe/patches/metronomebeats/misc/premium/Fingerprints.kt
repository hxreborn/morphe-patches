/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.metronomebeats.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object StoredProStatusFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    filters = listOf(
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "contains"),
        string("x"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getString"),
    ),
)

internal object RevokeProFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    filters = listOf(
        methodCall(
            parameters = listOf("Landroid/content/Context;"),
            returnType = "I",
            opcode = Opcode.INVOKE_STATIC,
        ),
        methodCall(
            parameters = listOf("Landroid/content/Context;", "Z"),
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)
