/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings.misc.gms

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.hiddensettings.misc.settings.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.hiddenSettingsSettingsExtensionPatch
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch

private val gmsCoreSupportMarkerPatch = patch {
    dependsOn(playServicesCredentialProviderPatch, hiddenSettingsSettingsExtensionPatch)

    execute {
        markPatchApplied("gmsCoreSupport", gmsCoreSupportPatch)
    }
}

@Suppress("unused")
val gmsCoreSupportPatch: Patch = gmsCoreSupportPatchFor(
    AppCompatibilities.HIDDEN_SETTINGS,
    gmsCoreSupportMarkerPatch,
    default = true,
)
