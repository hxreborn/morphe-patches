/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notesnook.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.notesnookMaterialYouThemeExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/notesnook/theme/MaterialYouTheme;"

@Suppress("unused")
val materialYouThemePatch = patch(
    name = "Material You theme",
    description = "Applies the system accent colours to the default light and dark themes. " +
        "Colours refresh when the app restarts, and start from the second launch. " +
        "Requires Android 12 or later.",
) {
    dependsOn(notesnookMaterialYouThemeExtensionPatch)
    compatibleWith(AppCompatibilities.NOTESNOOK)
    execute {
        MmkvInstallFingerprint.match().apply {
            val (nativeInstall) = instructionMatches
            method.addInstructions(
                nativeInstall.index,
                "invoke-virtual { p0 }, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->" +
                    "getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;\n" +
                    "move-result-object t0\n" +
                    "invoke-static { t0 }, $EXTENSION_CLASS->recolorDefaultThemes(Landroid/content/Context;)V",
            )
        }
    }
}
