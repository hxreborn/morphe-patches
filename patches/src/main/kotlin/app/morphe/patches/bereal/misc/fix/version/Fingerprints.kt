/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.fix.version

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object ProjectVersionToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("ProjectVersion(name="),
        fieldAccess(definingClass = "this", type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT),
    ),
)

internal fun requestHeadersFingerprint(versionNameField: FieldReference) = Fingerprint(
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/os/LocaleList;", name = "get"),
        fieldAccess(reference = versionNameField, opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/util/UUID;", name = "randomUUID"),
    ),
)
