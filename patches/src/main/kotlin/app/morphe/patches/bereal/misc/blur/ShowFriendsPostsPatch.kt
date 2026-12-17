/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.blur

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}blur/FriendsPosts;"

@Suppress("unused")
val showFriendsPostsPatch: Patch = patch(
    name = "Show friends' posts before posting",
    description = "Shows friends' BeReals in My Friends and Friends of Friends before you post your own.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, showFriendsPostsPatch)

        val placementType = FeedPlacementEnumFingerprint.match().classDef.type
        val flowType = postVisibilityFlowConstructorFingerprint(placementType).match().classDef.type
        val flow = postVisibilityFlowFingerprint(flowType).match()

        val (_, booleanResult) = flow.instructionMatches
        val resultIndex = booleanResult.index
        val register = flow.method.getInstruction<OneRegisterInstruction>(resultIndex).registerA
        flow.method.addInstructions(
            resultIndex + 1,
            """
                invoke-static { v$register }, $EXTENSION_CLASS->blurred(Z)Z
                move-result v$register
            """,
        )
    }
}
