/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipboard.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags.PUBLIC
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableAutomaticHomeFeedsPatch = patch(
    name = "Disable automatic Home feeds",
    description = "Skips automatically added Home tabs.",
) {
    compatibleWith(AppCompatibilities.FLIPBOARD)

    execute {
        val wasRestored = persistExplicitHomeRestores()
        val converter = ConvertHomeFavoritesFingerprint.match()
        val matches = converter.instructionMatches
        val hasNext = matches.single { it.filter === homeIteratorHasNext }
        val feedSection = matches.single { it.filter === castHomeFeedSection }
        val repeat = matches.single { it.filter === repeatHomeConversion }
        val section = (feedSection.instruction as OneRegisterInstruction).registerA
        val dynamicFeed = classDefBy(FEED_SECTION).instanceFields.single {
            it.name == "dynamicFeed" && it.type == "Z" && PUBLIC.isSet(it.accessFlags)
        }
        val loop = converter.method.getInstruction<BuilderOffsetInstruction>(repeat.index).target.location
        check(loop.index == hasNext.index) { "The Home conversion loop target changed" }
        val conversion = feedSection.index + 1
        converter.method.addInstructions(
            conversion,
            """
                iget-boolean t0, v$section, $dynamicFeed
                if-eqz t0, :convert_feed
                invoke-static {v$section}, $wasRestored
                move-result t0
                if-eqz t0, :next_feed
            """,
            ExternalLabel("convert_feed", conversion),
            ExternalLabel("next_feed", loop.index),
        )
    }
}
