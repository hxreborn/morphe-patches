/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal fun Method.parameterIndexAnnotatedWith(value: String) = parameters.indexOfFirst { parameter ->
    parameter.annotations.any { annotation ->
        annotation.elements.any { (it.value as? StringEncodedValue)?.value == value }
    }
}

private fun Instruction.argumentRegister(position: Int) = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)[position]
    is RegisterRangeInstruction -> startRegister + position
    else -> error("Unexpected call instruction $opcode")
}

private const val BOXED_BOOLEAN = "Ljava/lang/Boolean;"

internal fun blankRequestArgument(request: Method, parameterIndex: Int) {
    val requestDescriptor = descriptor(request)
    val blankValue = { register: Int ->
        if (request.parameterTypes[parameterIndex] == BOXED_BOOLEAN) {
            "sget-object v$register, $BOXED_BOOLEAN->FALSE:$BOXED_BOOLEAN"
        } else {
            "const/16 v$register, 0x0"
        }
    }
    val position = request.parameterPosition(parameterIndex)
    Fingerprint(filters = listOf(methodCall(smali = requestDescriptor))).matchAll().forEach { call ->
        call.method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                ?.let(::descriptor) == requestDescriptor
        }.reversed().forEach { (index, instruction) ->
            call.method.addInstruction(index, blankValue(instruction.argumentRegister(position)))
        }
    }
}
