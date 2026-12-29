/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.voice

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val muteCharacterVoicesPatch: Patch = patch(
    name = "Mute character voices",
    description = "Mutes the characters in Math and Chess. " +
        "Keeps the Math tutor, sound effects and language lesson voices. Turn it on in the patches menu.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("muteCharacterVoices", muteCharacterVoicesPatch)

        listOf(
            MathPromptVoiceFingerprint,
            MathSpeechVoiceFingerprint,
            MathStepVoiceFingerprint,
            MathHintVoiceFingerprint,
            ChessVoiceFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstruction(
                fingerprint.instructionMatches.last().index,
                "invoke-static { }, $PATCH_SETTINGS_CLASS->onCharacterVoice()V",
            )
        }

        listOf(PlayVoiceUrlFingerprint, PlayVoiceDataFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstruction(0, "invoke-static { }, $PATCH_SETTINGS_CLASS->onVoiceStart()V")
        }

        val (_, playerCast) = SetVoiceSpeedFingerprint.instructionMatches
        val playerRegister = playerCast.getInstruction<OneRegisterInstruction>().registerA
        val afterCast = playerCast.index + 1
        val setVolume = descriptor(SetPlayerVolumeFingerprint.originalMethod)
        SetVoiceSpeedFingerprint.method.apply {
            addInstructions(
                afterCast,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->isVoiceVolumeChanged()Z
                    move-result t0
                    if-eqz t0, :stock
                    invoke-static { }, $PATCH_SETTINGS_CLASS->voiceVolume()F
                    move-result t0
                    invoke-virtual { v$playerRegister, t0 }, $setVolume
                """,
                ExternalLabel("stock", getInstruction(afterCast)),
            )
        }
    }
}
