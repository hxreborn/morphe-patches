/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.inappmessages

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.PASS_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied

@Suppress("unused")
val hidePromotionalMessagesPatch: Patch = patch(
    name = "Hide promotional messages",
    description = "Hides promotional banners, offers and pop-up messages.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(PASS_SETTINGS_CLASS, "hidePromotionalMessages", hidePromotionalMessagesPatch)

        StoreInAppMessagesFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object t0
            """,
        )
    }
}
