/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.arcplayer.video.brightness

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.arcPlayerFixBrightnessGestureExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SYSTEM_BRIGHTNESS_CLASS = "Lapp/hxreborn/extension/arcplayer/brightness/SystemBrightness;"

@Suppress("unused")
val fixBrightnessGesturePatch = patch(
    name = "Fix brightness gesture",
    description = "Starts the brightness gesture at the current brightness " +
        "on phones that store levels above 255. On some of these phones, dim levels still start too bright.",
) {
    dependsOn(arcPlayerFixBrightnessGestureExtensionPatch)
    compatibleWith(AppCompatibilities.ARC_PLAYER_READING_SYSTEM_BRIGHTNESS)

    execute {
        val (getContentResolver, _, _, brightnessResult) = ReadSystemBrightnessFingerprint.instructionMatches
        val context = getContentResolver.instruction.argumentRegister(0)
        val brightness = brightnessResult.getInstruction<OneRegisterInstruction>().registerA

        ReadSystemBrightnessFingerprint.method.addInstructions(
            brightnessResult.index + 1,
            """
                invoke-static { v$context, v$brightness }, $SYSTEM_BRIGHTNESS_CLASS->toHostScale(Landroid/content/Context;I)I
                move-result v$brightness
            """,
        )
    }
}
