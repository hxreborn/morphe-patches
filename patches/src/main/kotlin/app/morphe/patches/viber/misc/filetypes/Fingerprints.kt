/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.filetypes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object BlockedFileExtensionsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        string("workflow"),
        string("gadget"),
        string("u3p"),
        string("vbscript"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, type = "[Ljava/lang/String;"),
    ),
)

internal fun blockedFileExtensionsReadFingerprint(field: FieldReference) = Fingerprint(
    filters = listOf(fieldAccess(reference = field, opcode = Opcode.SGET_OBJECT)),
)
