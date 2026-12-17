/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.taphighlight

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.theme.webview.WebSettingsPageFinishedFingerprint
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch
import app.morphe.patches.shared.misc.extension.webTapHighlightHighlightExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/shared/taphighlight/WebTapHighlight;"

internal val removeWebTapHighlightPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, webTapHighlightHighlightExtensionPatch)
    execute {
        WebSettingsPageFinishedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->remove(Landroid/webkit/WebView;)V",
        )
    }
}
