/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allvideoplayer.rate

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object RatingPromptGateFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("rateShow"),
        string("folderRate"),
        literal(3),
        opcode(Opcode.IF_EQ, location = MatchAfterImmediately()),
    ),
)

internal object HomeRatingPromptGateFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("FolderScreen: ......langCodeLocal......"),
    filters = listOf(
        literal(2),
        opcode(Opcode.IF_NE, location = MatchAfterImmediately()),
        string("rateShow"),
    ),
)
