/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.offercount

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.keepa.misc.settings.markPatchApplied
import app.morphe.patches.keepa.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

private const val RESTRICTED_FLAG = "isRestricted:!0"
private const val OFFER_COUNTS_SWITCH = "globalThis.hxKeepaSwitches.offerCounts"
private const val SWITCHED_FLAG = "isRestricted:!$OFFER_COUNTS_SWITCH"
private const val OVERVIEW_ROW_BUILDER = "getListItemCsvTypeWithStats"

private val offerCountCsvTypes = mapOf("COUNT_NEW" to 11, "COUNT_USED" to 12)

private val overviewWarehouseRow = Regex(
    """[\w$]+\?[\w$]+:this\.getListItemCsvTypeWithStats\([\w$]+,9\),(?=ListItemUtil\.getAsin)""",
)

private val overviewRatingRow = Regex(
    """([\w$]+\?[\w$]+:ListItemUtil\.getCsvType\([\w$]+,)16(,[^()]*\),)""",
)

@Suppress("unused")
val showOfferCountsPatch: Patch = patch(
    name = "Show offer counts",
    description = "Shows the new and used offer counts in the product overview.",
) {
    compatibleWith(AppCompatibilities.KEEPA)
    dependsOn(removePairipProtectionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("offerCounts", showOfferCountsPatch)
        val bundle = resourceFile("assets/app/bundle.mjs")
        bundle.writeText(applyOfferCountFlags(bundle.readText()))

        decode("assets/app/*.mjs")
        val chunks = resourceFile("assets/app").listFiles { file -> file.extension == "mjs" }
            ?: throw PatchException("Could not read the application bundle directory.")

        val overviewChunks = chunks.mapNotNull { chunk ->
            val source = chunk.readText()
            if (source.contains(OVERVIEW_ROW_BUILDER)) chunk to source else null
        }
        if (overviewChunks.isEmpty()) {
            throw PatchException("Could not find the product overview.")
        }

        overviewChunks.forEach { (chunk, source) ->
            chunk.writeText(applyOverviewRows(source, chunk.name))
        }
    }
}

internal fun applyOfferCountFlags(bundle: String): String {
    var source = bundle
    for ((name, csvType) in offerCountCsvTypes) {
        val declaration = Regex("""$name:\{index:$csvType,[^}]*\}""").findAll(source).singleOrNull()?.value
            ?: throw PatchException("Could not uniquely find the $name declaration.")
        if (!declaration.contains(RESTRICTED_FLAG)) {
            throw PatchException("Could not find the restricted flag in the $name declaration.")
        }
        source = source.replace(declaration, declaration.replace(RESTRICTED_FLAG, SWITCHED_FLAG))
    }
    return source
}

internal fun applyOverviewRows(source: String, chunkName: String): String {
    if (overviewWarehouseRow.findAll(source).count() != 1) {
        throw PatchException("Could not uniquely find the overview rows in $chunkName.")
    }
    val ratingRow = overviewRatingRow.findAll(source).singleOrNull()
        ?: throw PatchException("Could not uniquely find the row template in $chunkName.")

    val (rowPrefix, rowSuffix) = ratingRow.destructured
    val offerCountRows = offerCountCsvTypes.values.joinToString("") { csvType ->
        "$rowPrefix$csvType$rowSuffix"
    }
    return source.replace(overviewWarehouseRow) { "${it.value}...($OFFER_COUNTS_SWITCH?[$offerCountRows]:[])," }
}
