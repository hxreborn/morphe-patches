/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.writeit.misc.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatEntitlements
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.writeit.misc.bundle.IDENTIFIER
import app.morphe.patches.writeit.misc.bundle.JAVASCRIPT_DIRECTORY
import app.morphe.patches.writeit.misc.bundle.disableLiveUpdatesPatch
import app.morphe.patches.writeit.misc.bundle.uniqueMatch

private const val ENTITLEMENT = "pro"
private const val PRODUCT = "writeit.pro"

private val noteMutation = Regex(
    """saveNote:\(($IDENTIFIER),($IDENTIFIER)\)=>($IDENTIFIER)\.saveUserEntryNote\.mutate\(\{entryId:\1,note:\2\}\)""",
)

private val statusMutation = Regex(
    """saveStatus:\(($IDENTIFIER),($IDENTIFIER)\)=>($IDENTIFIER)\.saveUserEntry\.mutate\(\{entryId:\1,status:\2\}\)""",
)

private val userEntryStoreReference = Regex(
    """userEntryFor:($IDENTIFIER)=>($IDENTIFIER)\.byEntryId\[\1\]""",
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks every deck and language, custom reviews, entry notes and word status controls, and removes ads.",
) {
    compatibleWith(AppCompatibilities.WRITE_IT)
    dependsOn(
        sharedRevenuecatExtensionPatch,
        removePairipProtectionPatch,
        disableLiveUpdatesPatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        decode("$JAVASCRIPT_DIRECTORY/*.js")
        val javascriptFiles = resourceFile(JAVASCRIPT_DIRECTORY).listFiles { file -> file.extension == "js" }
            ?: throw PatchException("Could not read the JavaScript bundle directory")
        val entryChunks = javascriptFiles.map { file -> file to file.readText() }.filter { (_, javascript) ->
            noteMutation.containsMatchIn(javascript) || statusMutation.containsMatchIn(javascript)
        }
        val (entryChunk, javascript) = entryChunks.singleOrNull()
            ?: throw PatchException("Expected one entry update chunk, found ${entryChunks.size}")
        entryChunk.writeText(enableLocalEntryUpdates(javascript, entryChunk.name))
        grantRevenueCatEntitlements(ENTITLEMENT to PRODUCT)
    }
}

internal fun enableLocalEntryUpdates(javascript: String, fileName: String): String {
    val storeMatch = userEntryStoreReference.uniqueMatch(javascript, fileName, "user entry store")
    val (_, storeIdentifier) = storeMatch.destructured
    val noteMatch = noteMutation.uniqueMatch(javascript, fileName, "note mutation")
    val (noteEntryIdentifier, noteIdentifier) = noteMatch.destructured
    val withNotes = javascript.replaceRange(
        noteMatch.range,
        localEntryUpdate("saveNote", "note", storeIdentifier, noteEntryIdentifier, noteIdentifier),
    )
    val statusMatch = statusMutation.uniqueMatch(withNotes, fileName, "status mutation")
    val (statusEntryIdentifier, statusIdentifier) = statusMatch.destructured
    return withNotes.replaceRange(
        statusMatch.range,
        localEntryUpdate("saveStatus", "status", storeIdentifier, statusEntryIdentifier, statusIdentifier),
    )
}

private fun localEntryUpdate(
    handler: String,
    field: String,
    store: String,
    entryIdentifier: String,
    valueIdentifier: String,
): String {
    if (store == entryIdentifier || store == valueIdentifier) {
        throw PatchException("User entry store $store is shadowed by a parameter of $handler")
    }
    val entry = "$store.byEntryId[$entryIdentifier]"
    return "$handler:($entryIdentifier,$valueIdentifier)=>Promise.resolve(" +
        "$store.loaded[$entry.id]={...$entry,$field:$valueIdentifier})"
}
