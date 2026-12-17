/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vpnsuper.misc.gms

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.vpnsuperAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch
import app.morphe.patches.vpnsuper.misc.settings.markPatchApplied

private val gmsCoreSupportMarkerPatch = patch {
    dependsOn(vpnsuperAppliedPatchesExtensionPatch)
    execute {
        markPatchApplied("gmsCoreSupport", gmsCoreSupportPatch)
    }
}

@Suppress("unused")
val gmsCoreSupportPatch: Patch = gmsCoreSupportPatchFor(
    AppCompatibilities.VPN_SUPER,
    playServicesCredentialProviderPatch,
    gmsCoreSupportMarkerPatch,
    default = true,
)
