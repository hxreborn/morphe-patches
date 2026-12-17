/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quranify.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object SettingsSectionsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("SUBSCRIPTION"),
        string("free_membership", location = MatchAfterAnywhere()),
        string("HELP", location = MatchAfterAnywhere()),
        string("SUPPORT", location = MatchAfterAnywhere()),
        opcode(Opcode.FILLED_NEW_ARRAY_RANGE, location = MatchAfterAnywhere()),
    ),
)
