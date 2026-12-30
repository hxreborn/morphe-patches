/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PRESENT_FIELDS_MASK_PARAMETERS = 1

private val PARAMETER_STORES = setOf(Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_WIDE)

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

    fun decodedParameter(element: String): Int = PRESENT_FIELDS_MASK_PARAMETERS + elementIndex(element)
}

internal fun Method.fieldAssignedFrom(parameterIndex: Int): FieldReference {
    val parameter = parameterRegisterNumber(parameterIndex)
    return implementation!!.instructions.firstOrNull {
        it is TwoRegisterInstruction && it.registerA == parameter && it.opcode in PARAMETER_STORES
    }?.getReference<FieldReference>()
        ?: throw PatchException("${descriptor(this)} does not store parameter $parameterIndex")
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
