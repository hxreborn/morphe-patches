/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.smartvoicerecorder.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AdFreeEntitlementFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("AdSupported"),
        string("AdFree"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterWithin(3)),
    ),
)
