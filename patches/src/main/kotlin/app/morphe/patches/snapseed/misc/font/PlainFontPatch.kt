/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.font

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val plainFontPatch = patch(
    name = "Plain font",
    description = "Replaces the typewriter font in menus and tools with the app's plain font.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)

    execute {
        listOf(MenuFontFingerprint, SliderFontFingerprint).forEach {
            val font = it.instructionMatches.single()
            val register = font.getInstruction<OneRegisterInstruction>().registerA
            it.method.replaceInstruction(font.index, "const v$register, ${resourceId(ResourceType.FONT, "geist")}")
        }
    }
}
