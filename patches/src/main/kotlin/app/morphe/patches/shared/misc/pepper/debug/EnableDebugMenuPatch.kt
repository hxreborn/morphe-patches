/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.debug

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

@Suppress("unused")
val enableDebugMenuPatch: Patch = patch(
    name = "Enable debug menu",
    description = "Shows the hidden developer menu in the main screen.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        val (menuCreation, _) = MainActivityMenuFingerprint.method.addFreeRegisters(2)
        menuCreation.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Lcom/pepper/apps/android/presentation/MainActivity;->getMenuInflater()Landroid/view/MenuInflater;
                move-result-object v0
                const v1, ${resourceId(ResourceType.MENU, "activity_main_debug")}
                invoke-virtual { v0, v1, p1 }, Landroid/view/MenuInflater;->inflate(ILandroid/view/Menu;)V
                const/4 v1, 0x1
                return v1
            """,
        )
        markPatchApplied("enableDebugMenu", enableDebugMenuPatch)
    }
}
