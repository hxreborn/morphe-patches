/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.arcplayer.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object PremiumStateInitFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("isPremiumUser"),
        opcode(Opcode.MOVE_RESULT),
        opcode(Opcode.SPUT_BOOLEAN, location = MatchAfterImmediately()),
    ),
)
