/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.arcplayer.video.brightness

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.arcPlayerFixBrightnessGestureExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SYSTEM_BRIGHTNESS_CLASS = "Lapp/hxreborn/extension/arcplayer/brightness/SystemBrightness;"

@Suppress("unused")
val fixBrightnessGesturePatch = patch(
    name = "Fix brightness gesture",
    description = "Starts the brightness gesture at the current brightness. " +
        "On some phones that store levels above 255, dim levels still start too bright.",
) {
    dependsOn(arcPlayerFixBrightnessGestureExtensionPatch)
    compatibleWith(AppCompatibilities.ARC_PLAYER)

    execute {
        val systemBrightnessRead = ReadSystemBrightnessFingerprint.matchOrNull()
        if (systemBrightnessRead != null) {
            systemBrightnessRead.scaleSystemBrightness()
        } else {
            DefaultBrightnessFingerprint.match().replaceDefaultBrightness()
        }
    }
}

private fun Match.scaleSystemBrightness() {
    val (getContentResolver, _, _, brightnessResult) = instructionMatches
    val context = getContentResolver.instruction.argumentRegister(0)
    val brightness = brightnessResult.getInstruction<OneRegisterInstruction>().registerA

    method.addInstructions(
        brightnessResult.index + 1,
        """
            invoke-static { v$context, v$brightness }, $SYSTEM_BRIGHTNESS_CLASS->toHostScale(Landroid/content/Context;I)I
            move-result v$brightness
        """,
    )
}

private fun Match.replaceDefaultBrightness() {
    val (activityRead, _, _, defaultBrightness) = instructionMatches
    val activityOwner = activityRead.getInstruction<TwoRegisterInstruction>().registerB
    val brightness = defaultBrightness.getInstruction<OneRegisterInstruction>().registerA

    method.replaceInstruction(
        defaultBrightness.index,
        "iget-object v$brightness, v$activityOwner, ${descriptor(activityRead.fieldReference)}",
    )
    method.addInstructions(
        defaultBrightness.index + 1,
        """
            invoke-static { v$brightness }, $SYSTEM_BRIGHTNESS_CLASS->toWindowBrightness(Landroid/content/Context;)F
            move-result v$brightness
        """,
    )
}
