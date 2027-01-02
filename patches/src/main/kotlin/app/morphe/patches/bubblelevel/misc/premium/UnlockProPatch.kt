/*
 * Copyright © 2027 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bubblelevel.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.bubblelevel.misc.shield.keepSensorValuesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks the AR cross laser and grid, hands-free mode, remote display, target slope and presets, " +
        "the camper and RV leveler, unlimited comparative measurements and reports without watermark.",
) {
    compatibleWith(AppCompatibilities.BUBBLE_LEVEL)

    dependsOn(keepSensorValuesPatch)

    execute {
        InitialProStateFingerprint.match().let { match ->
            val initialValue = match.instructionMatches.first()
            val register = initialValue.getInstruction<OneRegisterInstruction>().registerA
            match.method.replaceInstruction(initialValue.index, "sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
        }
        SetProStateFingerprint.match().let { match ->
            val purchased = match.instructionMatches[1]
            val register = purchased.getInstruction<TwoRegisterInstruction>().registerA
            match.method.addInstruction(purchased.index + 1, "const/4 v$register, 0x1")
        }
    }
}
