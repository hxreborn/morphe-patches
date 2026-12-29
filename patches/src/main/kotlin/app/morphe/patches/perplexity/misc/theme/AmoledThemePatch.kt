/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val ALPHA_MASK = 0xFF000000L
private const val RGB_MASK = 0x00FFFFFFL
private const val OPAQUE = 0xFFL
private const val CHANNEL_MASK = 0xFFL
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val CHANNEL_COUNT = 3
private const val BLACK = "#000000"
private const val SPLASH_COLOR_NAME = "background"

private fun Long.channelMean() =
    ((this ushr RED_SHIFT and CHANNEL_MASK) + (this ushr GREEN_SHIFT and CHANNEL_MASK) + (this and CHANNEL_MASK)) /
        CHANNEL_COUNT

private fun Long.tintOverBlack(): Long {
    val stockAlpha = this ushr ALPHA_SHIFT
    val backgroundChannel = BACKGROUND.channelMean()
    val tintChannel = TINT.channelMean()
    val blended = backgroundChannel + (tintChannel - backgroundChannel) * stockAlpha / OPAQUE
    val alphaOverBlack = (blended * OPAQUE + tintChannel / 2) / tintChannel

    return (alphaOverBlack shl ALPHA_SHIFT) or (this and RGB_MASK)
}

private val blackThemeColors = backgroundColors.associateWith { it and ALPHA_MASK } +
    tintColors.associateWith { it.tintOverBlack() }

private val replacementColors = blackThemeColors +
    blackThemeColors.map { (stock, black) -> stock.toComposeColor() to black.toComposeColor() }

private fun MutableMethod.replaceDarkColors(): Set<Long> {
    val replacedColors = mutableSetOf<Long>()
    implementation?.instructions?.toList()?.forEachIndexed { index, instruction ->
        val stock = (instruction as? WideLiteralInstruction)?.wideLiteral ?: return@forEachIndexed
        val black = replacementColors[stock] ?: return@forEachIndexed
        val register = (instruction as OneRegisterInstruction).registerA
        val constant = if (instruction.opcode.setsWideRegister()) {
            "const-wide v$register, ${black}L"
        } else {
            "const v$register, $black"
        }

        replaceInstruction(index, constant)
        replacedColors += stock
    }
    return replacedColors
}

private val splashBackgroundPatch = patch {
    execute {
        document("res/values/colors.xml").use { document ->
            document.getElementsByTagName("color")
                .findElementByAttributeValueOrThrow("name", SPLASH_COLOR_NAME)
                .textContent = BLACK
        }
    }
}

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)
    dependsOn(splashBackgroundPatch)

    execute {
        val replacedColors = DarkColorSchemeFingerprint.classDef.methods.flatMap { it.replaceDarkColors() }.toSet()
        val missing = backgroundColors.filter { it !in replacedColors && it.toComposeColor() !in replacedColors }
        if (missing.isNotEmpty()) {
            throw PatchException("Dark backgrounds not found: ${missing.map { it.toString(16) }}")
        }
    }
}
