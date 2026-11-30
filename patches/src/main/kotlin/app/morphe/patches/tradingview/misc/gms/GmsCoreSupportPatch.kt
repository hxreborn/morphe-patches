/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.misc.gms

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch
import app.morphe.patches.tradingview.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

private val gmsCoreSupportMarkerPatch = patch {
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("gmsCoreSupport", gmsCoreSupportPatch)
    }
}

@Suppress("unused")
val gmsCoreSupportPatch: Patch = gmsCoreSupportPatchFor(
    AppCompatibilities.TRADINGVIEW,
    playServicesCredentialProviderPatch,
    spoofSignaturePatch,
    gmsCoreSupportMarkerPatch,
)
