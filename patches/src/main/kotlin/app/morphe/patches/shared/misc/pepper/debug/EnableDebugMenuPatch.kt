/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.debug

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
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
        MainActivityMenuFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Lcom/pepper/apps/android/presentation/MainActivity;->getMenuInflater()Landroid/view/MenuInflater;
                move-result-object t0
                const t1, ${resourceId(ResourceType.MENU, "activity_main_debug")}
                invoke-virtual { t0, t1, p1 }, Landroid/view/MenuInflater;->inflate(ILandroid/view/Menu;)V
                const/4 t1, 0x1
                return t1
            """,
        )
        markPatchApplied("enableDebugMenu", enableDebugMenuPatch)
    }
}
