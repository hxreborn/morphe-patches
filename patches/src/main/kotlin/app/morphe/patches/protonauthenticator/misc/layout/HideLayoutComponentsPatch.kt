/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonauthenticator.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.returnVoidWhen
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val SETTINGS_SECTIONS_CLASS = "Lapp/hxreborn/extension/protonauthenticator/layout/SettingsSections;"
private const val NEXT_INSTRUCTION = 1

@Suppress("unused")
val hideLayoutComponentsPatch: Patch = patch(
    name = "Hide layout components",
    description = "Adds settings to hide the Spread the word section, the Discover Proton section " +
        "and the Proton Pass banner.",
) {
    compatibleWith(AppCompatibilities.PROTON_AUTHENTICATOR)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("hideLayoutComponents", hideLayoutComponentsPatch)
        markFeaturePatched(SETTINGS_SECTIONS_CLASS)

        PassBannerFingerprint.method
            .returnVoidWhen("$SETTINGS_SECTIONS_CLASS->isPassBannerHidden()Z")

        DiscoverModelConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $SETTINGS_SECTIONS_CLASS->isDiscoverProtonHidden()Z
                move-result t0
                if-eqz t0, :show
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p1
            """,
            ExternalLabel("show", 0),
        )

        val spreadTheWord = SpreadTheWordRowsFingerprint.match()
        val (_, _, rowsResult, sectionCall) = spreadTheWord.instructionMatches
        val section = sectionCall.methodReference
        mutableClassDefBy(section.definingClass).methods.single { MethodUtil.methodSignaturesMatch(it, section) }.addInstructions(
            0,
            """
                invoke-interface { p1 }, Ljava/util/List;->isEmpty()Z
                move-result t0
                if-eqz t0, :show
                return-void
            """,
            ExternalLabel("show", 0),
        )

        val rows = rowsResult.getInstruction<OneRegisterInstruction>().registerA
        spreadTheWord.method.addInstructions(
            rowsResult.index + NEXT_INSTRUCTION,
            """
                invoke-static { v$rows }, $SETTINGS_SECTIONS_CLASS->spreadTheWordRows(Ljava/util/List;)Ljava/util/List;
                move-result-object v$rows
            """,
        )
    }
}
