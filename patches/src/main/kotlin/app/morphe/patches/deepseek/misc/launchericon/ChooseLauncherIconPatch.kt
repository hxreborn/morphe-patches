/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.launchericon

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekLauncherIconExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private const val LAUNCHER_ICON_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/launchericon/LauncherIconRow;"

private const val LAUNCHER_ICONS_CLASS = "Lapp/hxreborn/extension/deepseek/launchericon/LauncherIcons;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val chooseLauncherIconPatch: Patch = patch(
    name = "Choose launcher icon",
    description = "Adds a Choose launcher icon row to the patches menu with Default, Blue, Dark and Black choices.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekLauncherIconExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("chooseLauncherIcon", chooseLauncherIconPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addLauncherIconRow", LAUNCHER_ICON_ROW_CLASS)
        mutableClassDefBy(PATCHES_SETTINGS_ACTIVITY_CLASS).replaceStub(
            "restoreLauncherIcon",
            2,
            """
                invoke-static { p0 }, $LAUNCHER_ICONS_CLASS->restoreDefault(Landroid/content/Context;)Z
                move-result v0
                return v0
            """,
        )

        deriveWhiteForeground()
        copyResources(
            "deepseek",
            ResourceGroup(
                "mipmap-anydpi-v26",
                "hx_deepseek_ic_launcher_blue.xml",
                "hx_deepseek_ic_launcher_dark.xml",
                "hx_deepseek_ic_launcher_black.xml",
            ),
        )
        document("AndroidManifest.xml").use(::moveLauncherEntryToAliases)
    }
}
