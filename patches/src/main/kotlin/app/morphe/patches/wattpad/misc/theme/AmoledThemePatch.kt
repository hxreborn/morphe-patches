/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wattpad.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.Document
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val BLACK = "#ff000000"
private const val BLACK_ARGB = "0xff000000L"
private const val DAY_COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val STYLES = "res/values/styles.xml"
private const val APP_THEME = "Theme.Wattpad.Base"
private val PAGE_COLORS = listOf("neutral_00", "neutral_00_solid", "currency_card_background_new")
private const val WINDOW_BACKGROUND_COLOR = "hx_amoled_window_background"
private const val DAY_WINDOW_BACKGROUND = "@android:color/background_material_light"
private const val COMPOSE_COLOR_FACTORY = "Landroidx/compose/ui/graphics/ColorKt;->Color(J)J"
private const val WIDE_REGISTER_COUNT = 2

private fun colorElement(document: Document, name: String, value: String) =
    document.createElement("color").also {
        it.setAttribute("name", name)
        it.textContent = value
    }

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.WATTPAD)

    execute {
        document(NIGHT_COLORS).use { document ->
            val colors = document.getElementsByTagName("color")

            PAGE_COLORS.forEach { name ->
                colors.findElementByAttributeValueOrThrow("name", name).textContent = BLACK
            }

            document.documentElement.appendChild(colorElement(document, WINDOW_BACKGROUND_COLOR, BLACK))
        }

        document(DAY_COLORS).use { document ->
            document.documentElement.appendChild(colorElement(document, WINDOW_BACKGROUND_COLOR, DAY_WINDOW_BACKGROUND))
        }

        document(STYLES).use { document ->
            document.getElementsByTagName("style")
                .findElementByAttributeValueOrThrow("name", APP_THEME)
                .appendChild(
                    document.createElement("item").also {
                        it.setAttribute("name", "android:windowBackground")
                        it.textContent = "@color/$WINDOW_BACKGROUND_COLOR"
                    },
                )
        }

        val initializer = ColorSchemeInitializerFingerprint.match()
        val blackRegister = initializer.method.implementation!!.registerCount
        val (method, addedInstructions) = initializer.method.addFreeRegisters(WIDE_REGISTER_COUNT)

        initializer.instructionMatches.map { it.index + addedInstructions }.sortedDescending().forEach { index ->
            val field = method.getInstruction<ReferenceInstruction>(index).reference as FieldReference

            method.addInstructions(
                index,
                """
                    const-wide v$blackRegister, $BLACK_ARGB
                    invoke-static/range { v$blackRegister .. v${blackRegister + 1} }, $COMPOSE_COLOR_FACTORY
                    move-result-wide v$blackRegister
                """,
            )
            method.replaceInstruction(index + 3, "sput-wide v$blackRegister, ${field.definingClass}->${field.name}:${field.type}")
        }
    }
}
