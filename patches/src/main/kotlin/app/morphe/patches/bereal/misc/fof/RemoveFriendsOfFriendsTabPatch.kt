/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.fof

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}fof/FriendsOfFriendsTab;"

@Suppress("unused")
val removeFriendsOfFriendsTabPatch: Patch = patch(
    name = "Remove Friends of Friends tab",
    description = "Removes the Friends of Friends tab from the home screen.",
    default = false,
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removeFriendsOfFriendsTabPatch)

        val homeTabType = HomeTabToStringFingerprint.match().classDef.type
        val match = homeTabListFingerprint(homeTabType).match()
        val (_, _, addTab) = match.instructionMatches
        val addIndex = addTab.index
        val add = match.method.getInstruction<FiveRegisterInstruction>(addIndex)
        match.method.replaceInstruction(
            addIndex,
            "invoke-static { v${add.registerC}, v${add.registerD} }, " +
                "$EXTENSION_CLASS->addTab(Ljava/util/List;Ljava/lang/Object;)Z",
        )
    }
}
