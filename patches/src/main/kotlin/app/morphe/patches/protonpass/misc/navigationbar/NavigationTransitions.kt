/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.navigationbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patches.shared.misc.proton.FLOATING_BAR_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal fun removeNavigationTransitions() {
    NavHostTransitionFingerprint.matchAll().forEach { match ->
        val invoke = match.method
        invoke.instructions.toList().withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.CONST_16 &&
                    (instruction as NarrowLiteralInstruction).narrowLiteral == DEFAULT_NAVIGATION_FADE_MS
            }
            .reversed()
            .forEach { (index, instruction) ->
                val register = (instruction as OneRegisterInstruction).registerA
                invoke.addInstructions(
                    index + 1,
                    """
                        invoke-static { v$register }, $FLOATING_BAR_CLASS->navigationTransitionMs(I)I
                        move-result v$register
                    """,
                )
            }
    }
}
