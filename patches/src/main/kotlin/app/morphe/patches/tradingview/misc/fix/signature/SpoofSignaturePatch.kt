/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.fix.signature

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofSignature
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

private const val APPLICATION_CLASS = "Lcom/tradingview/tradingviewapp/TradingViewApp;"

@Suppress("unused")
val spoofSignaturePatch: Patch = patch(
    name = "Spoof signature",
    description = "Enables push notifications for alerts.",
) {
    dependsOn(sharedSignatureExtensionPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    execute {
        markPatchApplied("spoofSignature", spoofSignaturePatch)
        spoofSignature(APPLICATION_CLASS)
    }
}
