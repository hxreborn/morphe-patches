/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.bereal.misc.streak

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.filterRegisterAfter
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.ClassDef

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}streak/StreakPrompts;"

@Suppress("unused")
val removeStreakPromptsPatch: Patch = patch(
    name = "Remove streak prompts",
    description = "Removes the offers to recover your streak and the Save your streak sheet. Your streak count doesn't change.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removeStreakPromptsPatch)

        val recoveryEligible = StreakRecoveryOfferEligibleToStringFingerprint.matchOrNull()
        if (recoveryEligible != null) {
            returnNotEligible(recoveryEligible.classDef)
        } else {
            replaceComebackOffer()
        }
        returnNotEligible(StreakSaveOfferEligibleToStringFingerprint.match().classDef)
    }
}

private fun returnNotEligible(eligible: ClassDef) {
    val check = eligibilityCheckFingerprint(eligible.type).method
    val notEligible = notEligibleSingletonFingerprint(eligible.interfaces).match()
        .instructionMatches.single().fieldReference
    notEligibleReadFingerprint(notEligible).matchOrNull(check)
        ?: throw PatchException("${check.definingClass}->${check.name} does not read $notEligible")

    val result = check.getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
    check.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $EXTENSION_CLASS->removed()Z
            move-result v$result
            if-eqz v$result, :continue
            sget-object v$result, ${notEligible.definingClass}->${notEligible.name}:${notEligible.type}
            return-object v$result
        """,
        ExternalLabel("continue", check.getInstruction(0)),
    )
}

private fun replaceComebackOffer() {
    val comeback = ComebackRecoveryToStringFingerprint.match().classDef
    val none = notEligibleSingletonFingerprint(comeback.interfaces).match()
        .instructionMatches.single().fieldReference
    val creation = comebackRecoveryCreationFingerprint(comeback.type, none).match()
    creation.method.filterRegisterAfter(creation.instructionMatches.last().index) { offer, flag ->
        """
            invoke-static { }, $EXTENSION_CLASS->removed()Z
            move-result v$flag
            if-eqz v$flag, :keep
            sget-object v$offer, ${none.definingClass}->${none.name}:${none.type}
        """
    }
}
