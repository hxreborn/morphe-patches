/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.theme.webview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.extension.protonWebSettingsThemeExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/protonmail/theme/webview/WebSettingsTheme;"

internal val webSettingsThemePatch = patch {
    dependsOn(protonWebSettingsThemeExtensionPatch)
    dependsOn(patchesSettingsPatch)

    execute {
        WebSettingsCreatedFingerprint.method.apply {
            val webViewParameter = parameterTypes.lastIndex
            addInstructions(
                0,
                "invoke-static { p$webViewParameter }, $EXTENSION_CLASS->hideBeforeStyling(Landroid/webkit/WebView;)V",
            )
        }

        WebSettingsPageFinishedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->injectEnabledStyles(Landroid/webkit/WebView;)V",
        )
    }
}
