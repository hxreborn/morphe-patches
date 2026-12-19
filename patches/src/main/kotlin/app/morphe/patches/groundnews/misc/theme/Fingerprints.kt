/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val DARK_COLORS_CLASS = "Lcom/ground/multiplatform/ui/design/GroundDefaultDarkColor;"

internal fun darkColorGetterFingerprint(getter: String) = Fingerprint(
    definingClass = DARK_COLORS_CLASS,
    name = getter,
    returnType = "J",
    parameters = listOf(),
    filters = listOf(opcode(Opcode.SGET_WIDE)),
)

internal fun darkColorInitializerFingerprint(color: FieldReference) = Fingerprint(
    definingClass = DARK_COLORS_CLASS,
    name = "<clinit>",
    filters = listOf(
        fieldAccess(definingClass = color.definingClass, name = color.name, type = color.type, opcode = Opcode.SPUT_WIDE),
    ),
)
