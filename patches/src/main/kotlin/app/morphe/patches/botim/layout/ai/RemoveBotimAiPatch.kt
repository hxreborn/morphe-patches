/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.layout.ai

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val removeBotimAiPatch: Patch = patch(
    name = "Remove botim AI",
    description = "Removes Chat with botim AI from New chat and New call.",
    default = false,
) {
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.BOTIM)

    execute {
        markPatchApplied("removeBotimAi", removeBotimAiPatch)

        BotimAiNavigationItemFingerprint.method.returnEarly(null)
    }
}
