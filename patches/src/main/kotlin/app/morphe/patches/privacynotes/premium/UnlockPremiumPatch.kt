/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.privacynotes.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch
import app.morphe.patches.shared.misc.extension.privacynotesUnlockPremiumExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/privacynotes/premium/ProUnlock;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro features, unlimited devices and larger file uploads. " +
        "The server still blocks note history and caps storage at 50 MB.",
) {
    dependsOn(morpheLibraryCoreExtensionPatch, privacynotesUnlockPremiumExtensionPatch)
    compatibleWith(AppCompatibilities.PRIVACY_NOTES)
    execute {
        PageStartedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->unlock(Landroid/webkit/WebView;)V",
        )
    }
}
