/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.siro.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val FLAG_APPEND_HELPER_WINDOW = 3

internal object SettingsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string(", proCached="),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf(
                "Ljava/lang/StringBuilder;",
                "Z",
                "Ljava/lang/String;",
                "Z",
                "Ljava/lang/String;",
            ),
            returnType = "V",
            location = MatchAfterWithin(FLAG_APPEND_HELPER_WINDOW),
        ),
    ),
)

internal fun proStateRefreshFingerprint(settingsType: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = settingsType,
    parameters = listOf(settingsType, "Z", "J"),
)
