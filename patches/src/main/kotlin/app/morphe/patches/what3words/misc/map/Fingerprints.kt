/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.what3words.misc.map

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object AppPrefsManagerFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("PREF_MAP_TYPE"),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, location = MatchAfterWithin(10)),
    ),
)

internal fun getMapTypeFingerprint(preference: FieldReference) = Fingerprint(
    definingClass = preference.definingClass,
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(fieldAccess(opcode = Opcode.IGET_OBJECT, reference = preference)),
)
