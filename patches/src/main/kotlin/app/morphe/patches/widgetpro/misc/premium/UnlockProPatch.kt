/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.widgetpro.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BOOLEAN_TRUE = "Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro widget designs and elements, the shared background for all widgets, photo sliders, " +
        "the prayer-time background and weather alerts.",
) {
    compatibleWith(AppCompatibilities.WIDGET_PRO)

    execute {
        val planMatch = ProPlanFromProductsFingerprint.match()
        val lifetimePlan = planMatch.instructionMatches[2].fieldReference

        proStateInitFingerprint(planMatch.classDef.type, lifetimePlan.type).match().apply {
            val stateFactory = instructionMatches[1].methodReference
            method.publishFixedState(instructionMatches[5].index, lifetimePlan.toString(), stateFactory)
            method.publishFixedState(instructionMatches[2].index, BOOLEAN_TRUE, stateFactory)
        }

        val cachedProKey = CachedProKeyFingerprint.match().instructionMatches.last().fieldReference
        cachedProReadFingerprint(cachedProKey).matchAll(2..2).forEach { match ->
            val cachedPro = match.instructionMatches.last()
            val register = cachedPro.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(cachedPro.index + 1, "sget-object v$register, $BOOLEAN_TRUE")
        }
    }
}

private fun MutableMethod.publishFixedState(wrapperIndex: Int, valueField: String, stateFactory: MethodReference) {
    val state = getInstruction<FiveRegisterInstruction>(wrapperIndex).registerD
    addInstructions(
        wrapperIndex,
        """
            sget-object v$state, $valueField
            invoke-static { v$state }, $stateFactory
            move-result-object v$state
        """,
    )
}
