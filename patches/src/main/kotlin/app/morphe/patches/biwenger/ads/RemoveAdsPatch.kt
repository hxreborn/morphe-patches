/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.biwenger.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.biwenger.shared.PageStartedFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.biwengerFetchRewriteExtensionPatch
import app.morphe.patches.shared.misc.extension.biwengerRemoveAdsExtensionPatch

private const val AD_CONFIG_INSTALL = "Lapp/hxreborn/extension/biwenger/ads/AdConfig;->install(Landroid/webkit/WebView;)V"

private const val AD_REQUEST_MATCHES = "Lapp/hxreborn/extension/biwenger/ads/AdRequest;->matches(Ljava/lang/String;)Z"

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, interstitial, rewarded, native and app open ads.",
) {
    dependsOn(biwengerFetchRewriteExtensionPatch, biwengerRemoveAdsExtensionPatch)
    compatibleWith(AppCompatibilities.BIWENGER)

    execute {
        PageStartedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $AD_CONFIG_INSTALL",
        )

        BridgePostMessageFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $AD_REQUEST_MATCHES
                move-result t0
                if-eqz t0, :forward
                return-void
                :forward
                nop
            """,
        )
    }
}
