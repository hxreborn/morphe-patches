/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.update

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.bereal.misc.base.beRealBasePatch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.berealUpdatePromptsExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}update/UpdatePrompts;"

@Suppress("unused")
val removeUpdatePromptsPatch: Patch = patch(
    name = "Remove update prompts",
    description = "Removes BeReal's required and suggested update dialogs, the Play Store update prompt and the Update BeReal notification.",
) {
    dependsOn(berealUpdatePromptsExtensionPatch)
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(beRealBasePatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removeUpdatePromptsPatch)

        listOf("androidMandatoryVersion", "androidRecommendedVersion").forEach { fieldName ->
            requiredVersionGetterFingerprint(fieldName).method.addInstructions(
                0,
                """
                    const/4 p0, 0x0
                    return-object p0
                """,
            )
        }

        val settingsType = InAppUpdateSettingsFingerprint.match().classDef.type
        val managerType = inAppUpdateManagerFingerprint(settingsType).match().classDef.type
        inAppUpdateEnabledFingerprint(managerType).method.returnEarly(false)

        LinkNotificationFingerprint.let {
            val linkIndex = it.instructionMatches[1].index
            val linkRegister = it.method.getInstruction<OneRegisterInstruction>(linkIndex).registerA
            it.method.addInstructions(
                linkIndex + 1,
                """
                    invoke-static/range { v$linkRegister .. v$linkRegister }, $EXTENSION_CLASS->withoutStoreListing(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$linkRegister
                """,
            )
        }
    }
}
