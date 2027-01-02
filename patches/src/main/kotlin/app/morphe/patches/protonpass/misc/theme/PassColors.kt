/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.proton.indexOfLastWriteOrNull
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val THIS_REGISTER_COUNT = 1
private const val LONG_REGISTER_COUNT = 2
private const val COLORS_ASSIGNMENT_DISTANCE = 4

private fun MutableMethod.passColorsConstructorCalls(): List<Int> {
    val instructions = instructions.toList()
    return instructions.indices.filter { index ->
        val instruction = instructions[index]
        instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
            instruction.getReference<MethodReference>()?.name == "<init>" &&
            instructions.drop(index + 1).take(COLORS_ASSIGNMENT_DISTANCE).any { it.opcode == Opcode.SPUT_OBJECT }
    }
}

private tailrec fun MutableMethod.paletteFieldWrittenTo(register: Int, before: Int): FieldReference? {
    val index = indexOfLastWriteOrNull(register, before) ?: return null
    val instruction = getInstruction(index)
    return when (instruction.opcode) {
        Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16 ->
            paletteFieldWrittenTo((instruction as TwoRegisterInstruction).registerB, index)
        Opcode.SGET_WIDE -> instruction.getReference<FieldReference>()
        else -> null
    }
}

private fun paletteColor(field: FieldReference): Long? {
    val initializer = mutableClassDefBy(field.definingClass).methods.singleOrNull { it.name == "<clinit>" } ?: return null
    val assignment = initializer.indexOfFirstInstruction {
        opcode == Opcode.SPUT_WIDE && getReference<FieldReference>() == field
    }
    if (assignment < 0) return null
    val packedColor = initializer.indexOfLastWriteOrNull(
        (initializer.getInstruction(assignment) as OneRegisterInstruction).registerA,
        assignment,
    ) ?: return null
    if (initializer.getInstruction(packedColor).opcode != Opcode.MOVE_RESULT_WIDE) return null
    val conversion = packedColor - 1
    if (initializer.getInstruction(conversion).opcode != Opcode.INVOKE_STATIC) return null
    val literal = initializer.indexOfLastWriteOrNull(
        (initializer.getInstruction(conversion) as FiveRegisterInstruction).registerC,
        conversion,
    ) ?: return null
    return (initializer.getInstruction(literal) as? WideLiteralInstruction)?.wideLiteral
}

internal fun MutableMethod.transformPassColors(
    roles: Map<Int, Long>,
    transform: String,
) {
    fun registerOf(callIndex: Int, role: Int) =
        getInstruction<RegisterRangeInstruction>(callIndex).startRegister + THIS_REGISTER_COUNT + role * LONG_REGISTER_COUNT

    val callIndex = passColorsConstructorCalls().filter { call ->
        roles.all { (role, color) ->
            paletteFieldWrittenTo(registerOf(call, role), call)?.let { paletteColor(it) } == color
        }
    }.singleOrNull() ?: throw PatchException("Expected one PassColors constructor call reading the palette colors of roles ${roles.keys}")

    addInstructions(
        callIndex,
        roles.keys.map { registerOf(callIndex, it) }.joinToString("\n") {
            """
                invoke-static/range { v$it .. v${it + 1} }, $transform
                move-result-wide v$it
            """
        },
    )
}
