/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.lumo.misc.taphighlight

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.lumo.misc.PageFinishedFingerprint
import app.morphe.patches.lumo.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch
import app.morphe.patches.shared.misc.extension.webTapHighlightHighlightExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/shared/taphighlight/WebTapHighlight;"

@Suppress("unused")
val removeWebTapHighlightPatch = patch(
    name = "Remove tap highlight",
    description = "Removes the highlight flash on tapped buttons and links.",
) {
    dependsOn(morpheLibraryCoreExtensionPatch, webTapHighlightHighlightExtensionPatch)
    compatibleWith(AppCompatibilities.LUMO)
    dependsOn(
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        restoreVirtualizedMethodsPatch,
    )
    availability(requireArm64)

    execute {
        PageFinishedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->remove(Landroid/webkit/WebView;)V",
        )
    }
}
