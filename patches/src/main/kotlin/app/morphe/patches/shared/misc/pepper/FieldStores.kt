/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal val Instruction.field get() = getReference<FieldReference>()!!

internal class FieldStore(val constructor: MutableMethod, val index: Int, val sourceRegister: Int)

internal fun MutableClass.constructorStoring(field: FieldReference, opcode: Opcode): FieldStore {
    val fieldDescriptor = descriptor(field)
    val stores = methods.filter { it.name == "<init>" }.mapNotNull { constructor ->
        val index = constructor.implementation?.instructions.orEmpty().indexOfFirst {
            it.opcode == opcode && descriptor(it.field) == fieldDescriptor
        }
        if (index < 0) null else constructor to index
    }
    val (constructor, index) = stores.singleOrNull()
        ?: throw PatchException("Expected one $type constructor with $opcode to $fieldDescriptor, found ${stores.size}")
    return FieldStore(constructor, index, constructor.getInstruction<TwoRegisterInstruction>(index).registerA)
}
