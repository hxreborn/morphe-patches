/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal open class SerialDescriptorFingerprint(private val serialName: String) : Fingerprint(
    name = "<clinit>",
    filters = listOf(string(serialName)),
) {
    fun elementIndex(element: String): Int {
        val names = originalMethod.implementation!!.instructions.mapNotNull { it.getReference<StringReference>()?.string }
        val index = names.drop(names.indexOf(serialName) + 1).indexOf(element)
        if (index < 0) throw PatchException("$serialName has no serialized element $element")
        return index
    }
}

internal open class SerializerFingerprint(descriptor: SerialDescriptorFingerprint) : Fingerprint(
    classFingerprint = descriptor,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/Object;"),
    filters = listOf(opcode(Opcode.CHECK_CAST)),
) {
    fun serializedTypeConstructor(): MutableMethod {
        val (serializedValue) = instructionMatches
        return mutableClassDefBy(serializedValue.instruction.getReference<TypeReference>()!!.type).methods.single {
            it.name == "<init>" && !AccessFlags.SYNTHETIC.isSet(it.accessFlags)
        }
    }
}
