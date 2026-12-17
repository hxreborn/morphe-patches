/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private fun enumConstantFingerprint(constantName: String) = Fingerprint(
    filters = listOf(
        string(constantName),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)

internal fun enumConstantField(constantName: String): FieldReference {
    val (_, enumFieldStore) = enumConstantFingerprint(constantName).match().instructionMatches
    return enumFieldStore.fieldReference
}
