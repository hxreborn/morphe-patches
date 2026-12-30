/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.instructions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.deepseek.shared.SerialDescriptorFingerprint
import app.morphe.patches.deepseek.shared.SerializerFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val INTEGER = "Ljava/lang/Integer;"

private const val MAP = "Ljava/util/Map;"

private const val OBJECT = "Ljava/lang/Object;"

internal const val STRING = "Ljava/lang/String;"

internal object EditBoxTextFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/util/LinkedHashMap;", name = "get"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast(STRING, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = STRING,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object EditRequestDescriptorFingerprint :
    SerialDescriptorFingerprint("com.deepseek.chat.network.chat.model.chat.ChatEditMessageRequest")

internal object EditRequestSerializerFingerprint : SerializerFingerprint(EditRequestDescriptorFingerprint)

internal fun editRequestFingerprint(constructor: MethodReference) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(methodCall(reference = constructor)),
)

internal fun retryRequestFingerprint(editRequestConstructor: MethodReference) = Fingerprint(
    returnType = OBJECT,
    parameters = listOf("L", "L", INTEGER, STRING, "Z", "Z", STRING, STRING, MAP, "L"),
    filters = listOf(
        string("retry"),
        methodCall(reference = editRequestConstructor),
    ),
)
