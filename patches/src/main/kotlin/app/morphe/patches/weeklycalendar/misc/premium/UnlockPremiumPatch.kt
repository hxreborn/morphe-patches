/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weeklycalendar.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.removeFromParent
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all color categories, statuses and progress levels, event times, longer recurrences, " +
        "search, sorting, app themes, 24-hour format, and note export and import. " +
        "Removes the rating dialog and the Rate menu item.",
) {
    compatibleWith(AppCompatibilities.WEEKLY_CALENDAR)

    execute {
        PremiumStateReadFingerprint.match().apply {
            val premiumWrite = instructionMatches.last()
            val premiumFlag = premiumWrite.fieldReference

            method.removeInstruction(premiumWrite.index)
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    sput-boolean v0, $premiumFlag
                """,
            )
        }

        RatingAnsweredReadFingerprint.match().apply {
            val answered = instructionMatches.last()
            val answeredRegister = answered.getInstruction<OneRegisterInstruction>().registerA

            method.replaceInstruction(answered.index, "const/4 v$answeredRegister, 0x1")
        }

        document("res/menu/menu_calendar_toolbar.xml").use { document ->
            document.getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("android:id", "@id/menu_main_rate")
                .removeFromParent()
        }
    }
}
