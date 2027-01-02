/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal fun Method.parameterIndexAnnotatedWith(value: String) = parameters.indexOfFirst { parameter ->
    parameter.annotations.any { annotation ->
        annotation.elements.any { (it.value as? StringEncodedValue)?.value == value }
    }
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
    methodCall(smali = requestDescriptor).matchAllMethodIndicesForEach { index ->
        addInstruction(index, blankValue(getInstruction(index).argumentRegister(position)))
    }
}
