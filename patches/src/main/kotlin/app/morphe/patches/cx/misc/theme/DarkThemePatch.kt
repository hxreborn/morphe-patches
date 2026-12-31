/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cx.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.cx.misc.premium.unlockPremiumPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.cxDarkThemeExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/cx/theme/DarkTheme;"
private const val CONTEXT_CLASS = "Landroid/content/Context;"

private class DroppedResult(val callIndex: Int, val consumerIndex: Int)

private val CONSTANT_OPCODES = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

internal fun Iterable<Instruction>.hasExtensionNightModeCall(): Boolean = any { instruction ->
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
    reference.definingClass == EXTENSION_CLASS &&
        reference.name == "nightMode" &&
        reference.returnType == "I" &&
        reference.parameterTypes.singleOrNull()?.toString() == CONTEXT_CLASS
}

private fun List<Instruction>.findDroppedResult(reference: MethodReference): DroppedResult? {
    forEachIndexed { index, instruction ->
        if (instruction.opcode != Opcode.INVOKE_STATIC) return@forEachIndexed
        if ((instruction as ReferenceInstruction).reference != reference) return@forEachIndexed

        val consumerIndex = (index + 1 until size).firstOrNull { this[it].opcode !in CONSTANT_OPCODES }
            ?: return@forEachIndexed
        val consumer = this[consumerIndex]
        if (consumer.opcode != Opcode.INVOKE_STATIC) return@forEachIndexed

        val consumed = (consumer as ReferenceInstruction).reference
        if (consumed is MethodReference &&
            consumed.returnType == "V" &&
            consumed.parameterTypes.singleOrNull()?.toString() == "I"
        ) {
            return DroppedResult(index, consumerIndex)
        }
    }

    return null
}

@Suppress("unused")
val darkThemePatch = patch(
    name = "Dark theme",
    description = "Renders the app's dark theme and adds it to the settings.",
) {
    dependsOn(cxDarkThemeExtensionPatch)
    compatibleWith(AppCompatibilities.CX_FILE_EXPLORER)

    dependsOn(unlockPremiumPatch, darkThemeResourcesPatch)

    execute {
        val (themePreference) = ThemePreferenceFingerprint.match().instructionMatches
        val themeMethod = themePreference.getMethodCalled()

        // The same patch bundle can be installed more than once. Skip re-applying when the night
        // mode call has already been injected, otherwise the second run cannot find the startup
        // call the first run already restored and fails with a misleading PatchException.
        if (themeMethod.implementation?.instructions?.hasExtensionNightModeCall() == true) {
            return@execute
        }

        val nightMode = themePreference
            .getInstruction<ReferenceInstruction>()
            .reference as MethodReference

        themeMethod.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->nightMode($CONTEXT_CLASS)I
                move-result p0
                return p0
            """,
        )

        var restoredResults = 0

        classDefForEach { classDef ->
            val mutableClassDef by lazy { mutableClassDefBy(classDef) }

            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val dropped = instructions.findDroppedResult(nightMode) ?: return@forEach

                mutableClassDef.findMutableMethodOf(method).apply {
                    val register = getInstruction<FiveRegisterInstruction>(dropped.consumerIndex).registerC

                    for (index in dropped.consumerIndex - 1 downTo dropped.callIndex + 1) {
                        if (getInstruction<OneRegisterInstruction>(index).registerA == register) {
                            removeInstruction(index)
                        }
                    }

                    addInstructions(dropped.callIndex + 1, "move-result v$register")
                }

                restoredResults++
            }
        }

        if (restoredResults == 0) {
            throw PatchException("Could not find the startup night mode call to restore")
        }
    }
}
