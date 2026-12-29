/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.nags

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MENU_RESOURCE = "res/menu/main_menu.xml"
private const val SETTINGS_LAYOUT = "res/layout/activity_settings.xml"
private const val NO_PROMPT_CONSTANT = "NONE"

private val NAG_MENU_ITEMS = setOf("rate", "removeads", "contact")
private val NAG_SETTINGS_ROWS = setOf("rel_remove_ads", "rel_feedback", "rel_rate")

private fun noPromptConstant(promptType: String): String {
    if (classDefBy(promptType).fields.none { it.name == NO_PROMPT_CONSTANT && it.type == promptType }) {
        throw PatchException("Could not find $NO_PROMPT_CONSTANT in the rate prompt type $promptType")
    }

    return "$promptType->$NO_PROMPT_CONSTANT:$promptType"
}

@Suppress("unused")
val removeNagsPatch = patch(
    name = "Remove nags",
    description = "Removes the rate prompt and the rating, ad removal and support entries.",
) {
    compatibleWith(AppCompatibilities.TORALABS_APK_EXTRACTOR)

    execute {
        val decision = RatePromptDecisionFingerprint.method

        decision.addInstructions(
            0,
            """
                sget-object v0, ${noPromptConstant(decision.returnType)}
                return-object v0
            """,
        )

        val promptMode = AfterSavePromptModeFingerprint.originalClassDef.type

        afterSavePromptFingerprint(promptMode).let {
            val modeIndex = it.instructionMatches.single().index
            val modeRegister = it.method.getInstruction<OneRegisterInstruction>(modeIndex).registerA

            it.method.addInstruction(
                modeIndex + 1,
                "sget-object v$modeRegister, ${noPromptConstant(promptMode)}",
            )
        }

        document(MENU_RESOURCE).use { document ->
            val items = document.getElementsByTagName("item")

            NAG_MENU_ITEMS.map { items.findElementByAttributeValueOrThrow("android:id", "@id/$it") }
                .forEach { it.parentNode.removeChild(it) }
        }

        document(SETTINGS_LAYOUT).use { document ->
            val rows = document.getElementsByTagName("RelativeLayout")

            NAG_SETTINGS_ROWS.forEach {
                rows.findElementByAttributeValueOrThrow("android:id", "@id/$it")
                    .setAttribute("android:visibility", "gone")
            }
        }
    }
}
