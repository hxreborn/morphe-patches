/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val COMPOSE_COLOR_FACTORY = "Landroidx/compose/ui/graphics/ColorKt;->Color(J)J"

private val COMPOSE_SURFACE_COLORS = mapOf(
    "getBackgrounds_cards_card_normal_bg-0d7_KjU" to "0xff000000L",
    "getBackgrounds_page_consecutive_bg_primary-0d7_KjU" to "0xff000000L",
    "getBackgrounds_page_consecutive_bg_secondary-0d7_KjU" to "0xff000000L",
    "getBackgrounds_page_consecutive_bg_tertiary-0d7_KjU" to "0xff000000L",
    "getBackgrounds_page_consecutive_bg_primary_translucent-0d7_KjU" to "0xe5000000L",
    "getBackgrounds_page_consecutive_bg_secondary_translucent-0d7_KjU" to "0xe5000000L",
    "getBackgrounds_page_consecutive_bg_tertiary_translucent-0d7_KjU" to "0xe5000000L",
)

private val NIGHT_SURFACE_COLORS = mapOf(
    "actionBackgroundColor" to "#ff000000",
    "actionBackgroundColorLessTransparent" to "#99000000",
    "almostWhite" to "#ff000000",
    "avatarBorderColor" to "#ff000000",
    "background" to "#ff000000",
    "backgroundDisabled" to "#88000000",
    "backgroundPopUp" to "#ff000000",
    "biasBackgroundColor" to "#ff000000",
    "cardBackgroundColor" to "#ff000000",
    "carouselBackgroundColor" to "#ff000000",
    "compactDividerColor" to "#ff000000",
    "extendedMenuBackground" to "#ff000000",
    "lineDividerColor" to "#ff000000",
    "mapPillColor" to "#ff000000",
    "moduleBackgroundColor" to "#ff000000",
    "sortButtonColor" to "#ff000000",
    "topSearchBackground" to "#ff000000",
    "unselectedFeedButtonColor" to "#ff000000",
)

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.GROUND_NEWS)

    execute {
        document(NIGHT_COLORS).use { document ->
            val colors = document.getElementsByTagName("color")

            NIGHT_SURFACE_COLORS.forEach { (name, value) ->
                colors.findElementByAttributeValueOrThrow("name", name).textContent = value
            }
        }

        COMPOSE_SURFACE_COLORS.forEach { (getter, argb) ->
            val getterMatch = darkColorGetterFingerprint(getter).match()
            val color = getterMatch.method.getInstruction<ReferenceInstruction>(getterMatch.instructionMatches.first().index)
                .reference as FieldReference

            val initializer = darkColorInitializerFingerprint(color).match()
            val store = initializer.instructionMatches.first().index
            val register = initializer.method.getInstruction<OneRegisterInstruction>(store).registerA

            initializer.method.addInstructions(
                store,
                """
                    const-wide v$register, $argb
                    invoke-static/range { v$register .. v${register + 1} }, $COMPOSE_COLOR_FACTORY
                    move-result-wide v$register
                """,
            )
        }
    }
}
