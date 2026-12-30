/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.quota

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val INTEGER = "Ljava/lang/Integer;"

internal const val LINKED_HASH_MAP = "Ljava/util/LinkedHashMap;"

internal const val LIST = "Ljava/util/List;"

internal const val STRING = "Ljava/lang/String;"

private const val OBJECT = "Ljava/lang/Object;"

internal object MessageVersionCountFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = LINKED_HASH_MAP),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = LINKED_HASH_MAP, name = "get"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/util/ArrayList;", name = "isEmpty"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/util/ArrayList;", name = "iterator"),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, definingClass = "Ljava/util/Iterator;", name = "hasNext"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/lang/Number;", name = "intValue"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = LINKED_HASH_MAP, name = "get"),
    ),
)

internal fun messageVersionCountCallFingerprint(count: MethodReference) = Fingerprint(
    filters = listOf(methodCall(reference = count)),
)

internal object VersionQuotasFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    parameters = emptyList(),
    filters = listOf(
        string(", editQuota="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = INTEGER),
        string(", regenerateQuota="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = INTEGER),
    ),
)

internal object NormalSendFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = OBJECT,
    parameters = listOf("L", "L", STRING, INTEGER, LIST, "Z", "Z", STRING, "L", INTEGER, "L", "I"),
    filters = listOf(string("COMPLETION")),
)

internal object RegenerateRequestFingerprint : Fingerprint(
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(
        string("REGENERATE"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL_RANGE,
            parameters = listOf("L", "L", "I", "Z", "Z", "L", "L", "L", "L", "L"),
            returnType = OBJECT,
        ),
    ),
)

internal object EditRequestFingerprint : Fingerprint(
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(
        methodCall(reference = { NormalSendFingerprint.originalMethod }),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL_RANGE,
            parameters = listOf("L", INTEGER, "L", STRING, LIST, "Z", "Z", "L", "L"),
            returnType = OBJECT,
        ),
    ),
)
