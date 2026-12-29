/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.typingbanner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DISMISSED_READ_WINDOW = 3
private const val BOOLEAN_READ_WINDOW = 3

internal fun typingPrivacyBannerFingerprint(typingAvailable: MethodReference) = Fingerprint(
    name = "onTextChanged",
    filters = listOf(
        methodCall(typingAvailable),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = typingAvailable.definingClass,
            location = MatchAfterWithin(DISMISSED_READ_WINDOW),
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            location = MatchAfterWithin(BOOLEAN_READ_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
