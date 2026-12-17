/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.signin

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofSignature
import app.morphe.patches.shared.misc.extension.aliexpressSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch

@Suppress("unused")
val spoofSignaturePatch: Patch = patch(
    name = "Spoof signature",
    description = "Restores product loading on patched installs.",
) {
    dependsOn(aliexpressSettingsExtensionPatch, sharedSignatureExtensionPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)

    dependsOn(signingDataPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("spoofSignature", spoofSignaturePatch)
        spoofSignature("Lcom/aliexpress/app/AliExpressApp;")
        SecurityContextInitializerFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, Lapp/hxreborn/extension/aliexpress/signin/SecurityContext;->wrap(Landroid/content/Context;)Landroid/content/Context;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
