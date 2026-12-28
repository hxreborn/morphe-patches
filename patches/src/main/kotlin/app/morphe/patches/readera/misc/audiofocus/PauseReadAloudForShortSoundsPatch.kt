/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.audiofocus

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.readSwitch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val pauseReadAloudForShortSoundsPatch = patch(
    name = "Pause Read aloud for short sounds",
    description = "Pauses Read aloud while another app plays a short sound, such as a notification, " +
        "and resumes it afterwards.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch("Pause Read aloud for short sounds", "Pauses Read aloud during short sounds from other apps")
        val focusChange = AudioFocusChangeFingerprint.matchAll(1..1).single()
        val (_, pause, _, lowerVolume) = focusChange.instructionMatches
        val listener = lowerVolume.getInstruction<FiveRegisterInstruction>().registerC
        focusChange.method.apply {
            val enabled = findFreeRegister(lowerVolume.index, listener)
            addInstructionsWithLabels(
                lowerVolume.index,
                """
                    ${readSwitch(enabled, "pause_for_short_sounds")}
                    if-eqz v$enabled, :lower_volume
                    invoke-virtual { v$listener }, ${descriptor(pause.methodReference)}
                    return-void
                """,
                ExternalLabel("lower_volume", getInstruction(lowerVolume.index)),
            )
        }
    }
}
