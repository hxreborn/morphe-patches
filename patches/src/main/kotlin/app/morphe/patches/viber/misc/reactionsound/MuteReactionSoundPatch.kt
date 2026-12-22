/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.reactionsound

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.markPatchApplied

@Suppress("unused")
val muteReactionSoundPatch: Patch = patch(
    name = "Mute reaction sound",
    description = "Turns off the sound when you react to a message. Other sounds keep playing.",
    default = false,
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("muteReactionSound", muteReactionSoundPatch)
        val (_, _, reactionSoundStore) = ReactionSoundFingerprint.match().instructionMatches
        val reactionSound = reactionSoundStore.fieldReference
        playSoundFingerprint(reactionSound.type).method.addInstructions(
            0,
            """
                sget-object t0, $reactionSound
                if-ne p1, t0, :play
                invoke-static {}, $VIBER_SETTINGS_CLASS->muteReactionSound()Z
                move-result t0
                if-eqz t0, :play
                return-void
            """,
            ExternalLabel("play", 0),
        )
    }
}
