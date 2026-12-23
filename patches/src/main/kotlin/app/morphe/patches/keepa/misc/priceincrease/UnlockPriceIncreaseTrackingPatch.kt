/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.priceincrease

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.keepa.misc.settings.markPatchApplied
import app.morphe.patches.keepa.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val DROP_OPTIONS_PROPERTY = "showDropOptions"
private const val GATED_TRACKING_TYPE = "!this.hasData&&this.isDropSelected||(this.showDropOptions=!0);"
private const val SWITCHED_TRACKING_TYPE = "!globalThis.hxKeepaSwitches.priceIncrease&&$GATED_TRACKING_TYPE"

@Suppress("unused")
val unlockPriceIncreaseTrackingPatch: Patch = patch(
    name = "Unlock price increase tracking",
    description = "Adds the rise option when creating or editing a price watch.",
) {
    compatibleWith(AppCompatibilities.KEEPA)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("priceIncrease", unlockPriceIncreaseTrackingPatch)
        decode("assets/app/*.mjs")
        val chunks = resourceFile("assets/app").listFiles { file -> file.extension == "mjs" }
            ?: throw PatchException("Could not read the application bundle directory.")

        val editorChunks = chunks.mapNotNull { chunk ->
            val source = chunk.readText()
            if (source.contains(DROP_OPTIONS_PROPERTY)) chunk to source else null
        }
        if (editorChunks.isEmpty()) {
            throw PatchException("Could not find the threshold editor.")
        }

        editorChunks.forEach { (chunk, source) ->
            chunk.writeText(applyDropOptionsGate(source, chunk.name))
        }
    }
}

internal fun applyDropOptionsGate(source: String, chunkName: String): String {
    if (source.split(GATED_TRACKING_TYPE).size != 2) {
        throw PatchException("Could not uniquely find the tracking type gate in $chunkName.")
    }
    return source.replace(GATED_TRACKING_TYPE, SWITCHED_TRACKING_TYPE)
}
