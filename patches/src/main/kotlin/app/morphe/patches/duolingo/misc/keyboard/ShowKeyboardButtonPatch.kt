/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.keyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.removeFlags
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.fieldByName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val CAN_REQUIRE_TYPING_PRESENT = 1
private const val SHOW_TOGGLE_PRESENT = 2
private const val BOTH_SETTINGS_PRESENT = CAN_REQUIRE_TYPING_PRESENT or SHOW_TOGGLE_PRESENT

@Suppress("unused")
val showKeyboardButtonPatch: Patch = patch(
    name = "Show keyboard button",
    description = "Adds the keyboard button to word bank translations. " +
        "They open with the keyboard or the word bank, whichever you picked last.",
    default = false,
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("showKeyboardButton", showKeyboardButtonPatch)

        val (_, _, gradingDataRead) = WordBankTranslationToStringFingerprint.instructionMatches
        val (displaySettingsRead) = WordBankTranslationDisplaySettingsFingerprint.instructionMatches
        val (_, canRequireTypingRead) = ChallengeDisplaySettingsToStringFingerprint.instructionMatches
        val displaySettingsConstructor = ChallengeDisplaySettingsConstructorFingerprint.originalMethod

        WordBankTranslationDisplaySettingsFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->isKeyboardButtonShown()Z
                    move-result t0
                    if-eqz t0, :stock
                    iget-object t0, p0, ${gradingDataRead.fieldReference}
                    if-eqz t0, :stock
                    const/4 t1, 0x0
                    iget-object t0, p0, ${displaySettingsRead.fieldReference}
                    if-eqz t0, :build
                    iget-boolean t1, t0, ${canRequireTypingRead.fieldReference}
                    :build
                    const/4 t2, $BOTH_SETTINGS_PRESENT
                    const/4 t3, 0x1
                    new-instance t0, $CHALLENGE_DISPLAY_SETTINGS_CLASS
                    invoke-direct { t0, t2, t1, t3 }, ${descriptor(displaySettingsConstructor)}
                    return-object t0
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }

        val displaySettingsField = displaySettingsRead.fieldReference
        val wordBankTranslation = WordBankTranslationDisplaySettingsFingerprint.classDef
        wordBankTranslation.fieldByName(displaySettingsField.name).removeFlags(AccessFlags.FINAL)

        val (_, _, ungradedCopyCall, ungradedCopyResult) = ExerciseFragmentCreationFingerprint.instructionMatches
        val exerciseRegister = ungradedCopyCall.getInstruction<RegisterRangeInstruction>().startRegister
        val copyRegister = ungradedCopyResult.getInstruction<OneRegisterInstruction>().registerA
        val afterCopyIndex = ungradedCopyResult.index + 1

        ExerciseFragmentCreationFingerprint.method.apply {
            addInstructions(
                afterCopyIndex,
                """
                    instance-of t0, v$copyRegister, ${wordBankTranslation.type}
                    if-eqz t0, :keep
                    move-object/from16 t0, v$exerciseRegister
                    check-cast t0, ${wordBankTranslation.type}
                    invoke-virtual { t0 }, ${descriptor(WordBankTranslationDisplaySettingsFingerprint.originalMethod)}
                    move-result-object t0
                    move-object t1, v$copyRegister
                    check-cast t1, ${wordBankTranslation.type}
                    iput-object t0, t1, $displaySettingsField
                """,
                ExternalLabel("keep", getInstruction(afterCopyIndex)),
            )
        }
    }
}
