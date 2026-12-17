/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.fix.signature

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofSignature
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch

private const val APPLICATION_CLASS = "Lcom/viber/voip/ManifestViberApplication;"

@Suppress("unused")
val spoofSignaturePatch: Patch = patch(
    name = "Spoof signature",
    description = "Lets the app send and receive messages and get its push token.",
) {
    dependsOn(sharedSignatureExtensionPatch)
    compatibleWith(AppCompatibilities.VIBER)

    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("spoofSignature", spoofSignaturePatch)
        spoofSignature(APPLICATION_CLASS)
    }
}
