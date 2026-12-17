/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.misc.prompts

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.patreon.misc.featureflags.featureFlagsPatch
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val APP_PROMPTS_CLASS = "${PATREON_EXTENSION_PACKAGE}promotions/AppPrompts;"

@Suppress("unused")
val removeAppPromptsPatch: Patch = patch(
    name = "Remove app prompts",
    description = "Removes the rating prompt and the in-app update prompt.",
) {
    compatibleWith(AppCompatibilities.PATREON)

    dependsOn(patchesSettingsPatch, featureFlagsPatch)

    execute {
        markFeaturePatched(APP_PROMPTS_CLASS, removeAppPromptsPatch)
    }
}
