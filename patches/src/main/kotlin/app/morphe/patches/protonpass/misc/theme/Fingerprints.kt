/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val COLOR_ROLE_COUNT = 68
private const val BRUSH_COUNT = 2

internal object PassColorsInitializerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = List(COLOR_ROLE_COUNT) { "J" } + List(BRUSH_COUNT) { "L" },
            returnType = "V",
            opcode = Opcode.INVOKE_DIRECT_RANGE,
        ),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterWithin(4)),
    ),
)

internal const val SWITCH_COLORS_PARAMETER = 4
internal const val SWITCH_COLOR_COUNT = 8

private fun isSwitchColors(type: String) = classDefByOrNull(type)?.let { colors ->
    colors.instanceFields.count() == SWITCH_COLOR_COUNT &&
        colors.methods.any { it.name == "<init>" && it.parameterTypes.all { parameter -> parameter == "J" } && it.parameterTypes.size == SWITCH_COLOR_COUNT }
} == true

internal object MaterialSwitchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z", "L", "L", "Z", "L", "L", "I", "I"),
    custom = { method, _ -> isSwitchColors(method.parameterTypes[SWITCH_COLORS_PARAMETER].toString()) },
)
