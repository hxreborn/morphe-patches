/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"

private const val STRING = "Ljava/lang/String;"

private const val REGISTER_COUNT = 2

internal fun redirectKeyValueRead(match: Match, extensionClass: String, containsName: String, readName: String) {
    val (keyLiteral, containsCall, readCall) = match.instructionMatches
    val method = match.method
    val contains = method.getInstruction<FiveRegisterInstruction>(containsCall.index)
    val read = method.getInstruction<FiveRegisterInstruction>(readCall.index)
    val name = descriptor(method)
    if (contains.opcode != Opcode.INVOKE_VIRTUAL || read.opcode != Opcode.INVOKE_VIRTUAL) {
        throw PatchException(
            "$name reads its key-value store with ${contains.opcode} and ${read.opcode}, expected invoke-virtual",
        )
    }
    val containsReference = contains.getReference<MethodReference>()!!
    val readReference = read.getReference<MethodReference>()!!
    val containsParameters = containsReference.parameterTypes.map(CharSequence::toString)
    val readParameters = readReference.parameterTypes.map(CharSequence::toString)
    if (containsReference.returnType != "Z" || containsParameters != listOf(STRING) ||
        readReference.definingClass != containsReference.definingClass || readParameters != listOf(STRING)
    ) {
        throw PatchException("$name has no contains and typed read pair on ${containsReference.definingClass}")
    }
    val keyRegister = (keyLiteral.instruction as OneRegisterInstruction).registerA
    val sameStore = contains.registerC == read.registerC
    val sameKey = contains.registerD == read.registerD && contains.registerD == keyRegister
    if (contains.registerCount != REGISTER_COUNT || read.registerCount != REGISTER_COUNT ||
        !sameStore || !sameKey
    ) {
        throw PatchException("$name passes different registers to contains and the typed read")
    }
    for (index in keyLiteral.index + 1 until readCall.index) {
        if (index == containsCall.index) continue
        val between = method.getInstruction(index)
        if (!between.opcode.setsRegister() || between !is OneRegisterInstruction) continue
        val written = if (between.opcode.setsWideRegister()) {
            setOf(between.registerA, between.registerA + 1)
        } else {
            setOf(between.registerA)
        }
        if (written.any { it == contains.registerC || it == contains.registerD }) {
            throw PatchException("$name overwrites the store or key register before the typed read")
        }
    }
    val arguments = "{ v${contains.registerC}, v${contains.registerD} }"
    val readDescriptor = "($SHARED_PREFERENCES$STRING)${readReference.returnType}"
    method.replaceInstruction(
        containsCall.index,
        "invoke-static $arguments, $extensionClass->$containsName($SHARED_PREFERENCES$STRING)Z",
    )
    method.replaceInstruction(readCall.index, "invoke-static $arguments, $extensionClass->$readName$readDescriptor")
}
