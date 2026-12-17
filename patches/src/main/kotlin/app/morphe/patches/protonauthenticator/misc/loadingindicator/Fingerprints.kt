/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.loadingindicator

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val REFRESHING_GROUP_KEY = -0x1dca1a97
private const val PULLING_GROUP_KEY = -0x1dc66309
private const val INDICATOR_BOX_GROUP_KEY = -0x4ff03da9
private const val MODIFIER_COMPANION_DISTANCE = 8

internal object PullToRefreshContentFingerprint : Fingerprint(
    filters = listOf(
        literal(REFRESHING_GROUP_KEY),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(MODIFIER_COMPANION_DISTANCE)),
        methodCall(returnType = "V", opcode = Opcode.INVOKE_STATIC_RANGE),
        literal(PULLING_GROUP_KEY),
        methodCall(returnType = "V", parameters = listOf("L", "J", "L", "I"), opcode = Opcode.INVOKE_STATIC),
    ),
)

internal object PullToRefreshIndicatorSizeFingerprint : Fingerprint(
    filters = listOf(
        literal(INDICATOR_BOX_GROUP_KEY),
        methodCall(parameters = listOf("L", "F"), returnType = "L", opcode = Opcode.INVOKE_STATIC),
    ),
)

internal fun pullToRefreshIndicatorColorsFingerprint(themeColors: String) = Fingerprint(
    filters = listOf(
        methodCall(definingClass = themeColors, parameters = emptyList(), returnType = "J"),
        methodCall(returnType = "V", parameters = listOf("L", "Z", "L", "J", "J", "F", "L", "I", "I")),
    ),
)
