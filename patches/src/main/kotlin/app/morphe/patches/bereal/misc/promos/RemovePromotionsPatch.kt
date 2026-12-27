/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.promos

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.returnEarlyWhen
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}promos/Promotions;"

private fun MutableMethod.filterBoolean(index: Int, register: String, filter: String) = addInstructions(
    index,
    """
        invoke-static { $register }, $EXTENSION_CLASS->$filter(Z)Z
        move-result $register
    """,
)

@Suppress("unused")
val removePromotionsPatch: Patch = patch(
    name = "Remove promotions",
    description = "Removes Recap cards, the \"How's BeReal?\" review prompt, the " +
        "profile completion card, the notifications banner and the music tooltip.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removePromotionsPatch)

        YearRecapWidgetContentTypeFingerprint.matchAll().forEach { yearRecap ->
            yearRecapWidgetConstructorFingerprint(yearRecap.classDef.type).method.filterBoolean(0, "p1", "shown")
        }

        val monthlyRecapType = MonthlyRecapWidgetToStringFingerprint.match().classDef.type
        val monthlyRecap = monthlyRecapDismissedFingerprint(monthlyRecapType).match()
        val dismissedIndex = monthlyRecap.instructionMatch(Opcode.MOVE_RESULT).index
        val dismissed = monthlyRecap.method.getInstruction<OneRegisterInstruction>(dismissedIndex).registerA
        monthlyRecap.method.filterBoolean(dismissedIndex + 1, "v$dismissed", "dismissed")

        val reviewSheetType = ReviewSheetToStringFingerprint.match().classDef.type
        val reviewPrompt = reviewPromptEnabledFingerprint(reviewSheetType).match()
        val enabledIndex = reviewPrompt.instructionMatch(Opcode.MOVE_RESULT).index
        val enabled = reviewPrompt.method.getInstruction<OneRegisterInstruction>(enabledIndex).registerA
        reviewPrompt.method.filterBoolean(enabledIndex + 1, "v$enabled", "shown")

        ProfileCompletionBannerFingerprint.method.returnEarlyWhen("$EXTENSION_CLASS->removed()Z")
        NotificationPermissionBannerFingerprint.method.returnEarlyWhen("$EXTENSION_CLASS->removed()Z")

        MusicButtonFingerprint.method.filterBoolean(0, "p1", "shown")
    }
}
