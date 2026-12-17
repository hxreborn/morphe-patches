/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bittorrent.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object RestoreProStatusFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("PRO_PAID", "PRO_UNPAID"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getString"),
        fieldAccess(definingClass = "this", opcode = Opcode.SPUT_OBJECT),
    ),
)

internal fun proStatusReadFingerprint(status: FieldReference) = Fingerprint(
    filters = listOf(fieldAccess(reference = status, opcode = Opcode.SGET_OBJECT)),
)
