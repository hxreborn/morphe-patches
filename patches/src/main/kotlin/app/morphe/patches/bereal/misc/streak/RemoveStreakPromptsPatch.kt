/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.streak

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.filterRegisterAfter
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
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

        replaceComebackOffer()
        if (ComebackHomeBannerToStringFingerprint.matchOrNull() != null) hideStoredComebackOffer()
        returnNotEligible(StreakSaveOfferEligibleToStringFingerprint.match().classDef)
    }
}

private fun returnNotEligible(eligible: ClassDef) {
    val check = eligibilityCheckFingerprint(eligible.type).method
    val notEligible = notEligibleSingletonFingerprint(eligible.interfaces).match()
        .instructionMatches.single().fieldReference
    notEligibleReadFingerprint(notEligible).matchOrNull(check)
        ?: throw PatchException("${check.definingClass}->${check.name} does not read $notEligible")

    check.addInstructions(
        0,
        """
            invoke-static { }, $EXTENSION_CLASS->removed()Z
            move-result t0
            if-eqz t0, :continue
            sget-object t0, ${notEligible.definingClass}->${notEligible.name}:${notEligible.type}
            return-object t0
        """,
        ExternalLabel("continue", check.getInstruction(0)),
    )
}

private fun replaceComebackOffer() {
    val comeback = ComebackRecoveryToStringFingerprint.match().classDef
    val none = notEligibleSingletonFingerprint(comeback.interfaces).match()
        .instructionMatches.single().fieldReference
    val creation = comebackRecoveryCreationFingerprint(comeback.type, none).match()
    creation.method.filterRegisterAfter(creation.instructionMatches.last().index) { offer ->
        """
            invoke-static { }, $EXTENSION_CLASS->removed()Z
            move-result t0
            if-eqz t0, :keep
            sget-object v$offer, ${none.definingClass}->${none.name}:${none.type}
        """
    }
}

private fun hideStoredComebackOffer() {
    val serialized = SerializedComebackOfferToStringFingerprint.match().classDef.type
    val stored = StoredComebackOfferToStringFingerprint.match().classDef.type
    val conversion = storedComebackOfferConversionFingerprint(serialized, stored).method
    val reads = listOf(
        storedComebackOfferFlowFingerprint(conversion).match(),
        storedComebackOfferReadFingerprint(conversion).match(),
    )
    for (read in reads) {
        read.method.filterRegisterAfter(read.instructionMatch(Opcode.MOVE_RESULT_OBJECT).index) { offer ->
            """
                invoke-static { }, $EXTENSION_CLASS->removed()Z
                move-result t0
                if-eqz t0, :keep
                const/16 v$offer, 0x0
            """
        }
    }
}
