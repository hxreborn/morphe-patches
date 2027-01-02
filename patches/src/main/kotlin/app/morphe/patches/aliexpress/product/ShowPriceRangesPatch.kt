/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.product

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressShowPriceRangesExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/aliexpress/product/PriceRanges;"

@Suppress("unused")
val showPriceRangesPatch: Patch = patch(
    name = "Show price ranges",
    description = "Shows the highest option price beside the price on product pages when it is at least twice as high.",
) {
    dependsOn(aliexpressShowPriceRangesExtensionPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchApplied("showPriceRanges", showPriceRangesPatch)
        ProductPageReplyFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS_DESCRIPTOR->showIfEnabled(Ljava/util/Map;)V",
        )
    }
}
