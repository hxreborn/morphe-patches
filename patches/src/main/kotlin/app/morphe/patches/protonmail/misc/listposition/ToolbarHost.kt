/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.listposition

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val TOOLBAR_ACTIONS_PARAMETER = 2
internal const val HEADER_STATE_PARAMETER = 1
private const val HEADER_ACTIONS_PARAMETER = 2
private const val HEADER_COMPOSER_PARAMETER = 3
private const val HOST_TOP_BAR_PARAMETER = 2

internal class ToolbarHost(toolbar: Method, header: Method) {
    val toolbarActionsType = toolbar.parameterTypes[TOOLBAR_ACTIONS_PARAMETER].toString()
    val mailboxStateType = header.parameterTypes[HEADER_STATE_PARAMETER].toString()
    val headerActionsType = header.parameterTypes[HEADER_ACTIONS_PARAMETER].toString()
    val composerType = header.parameterTypes[HEADER_COMPOSER_PARAMETER].toString()

    val actionsFactory = toolbarHostFingerprint(toolbar, toolbarActionsType).match()
    private val constructor = actionsFactory.originalClassDef.methods.single {
        it.name == "<init>" && headerActionsType in it.parameterTypes
    }
    val topBarType = constructor.parameterTypes[HOST_TOP_BAR_PARAMETER].toString()
    val listType = constructor.parameterTypes.last().toString()

    fun capturedField(type: String): String {
        val register = constructor.p0Register + constructor.parameterPosition(constructor.parameterTypes.indexOf(type))
        return descriptor(
            constructor.instructions.first {
                it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == register
            }.getReference<FieldReference>()!!,
        )
    }
}
