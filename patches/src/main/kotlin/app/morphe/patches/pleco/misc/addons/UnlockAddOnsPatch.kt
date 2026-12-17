/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.pleco.misc.addons

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities

private val unlockedPurchaseIds = listOf(
    0x8002F001.toInt(),
    0x80002001.toInt(),
    0x80003001.toInt(),
    0x80033001.toInt(),
)

private val unlockNativeAddOnFlagsPatch = patch {
    execute {
        val library = resourceFile(AddOnFlags.LIBRARY, true)
        if (!library.exists()) throw PatchException("${AddOnFlags.LIBRARY} not found in the APK")
        val bytes = library.readBytes()
        AddOnFlags.forceOwnedFlags(bytes)
        library.writeBytes(bytes)
    }
}

@Suppress("unused")
val unlockAddOnsPatch = patch(
    name = "Unlock add-ons",
    description = "Unlocks the Flashcard System, Document Reader, Optical Character Recognizer and " +
        "Enhanced Handwriting Recognizer. Excludes paid dictionaries, audio and voices.",
) {
    compatibleWith(AppCompatibilities.PLECO)

    dependsOn(unlockNativeAddOnFlagsPatch)

    execute {
        val method = PurchaseOwnedFingerprint.method
        val checks = unlockedPurchaseIds.joinToString("\n") { id ->
            """
                const t0, $id
                if-eq p1, t0, :owned
            """
        }
        method.addInstructions(
            0,
            """
                $checks
                goto :original
                :owned
                const/4 t0, 0x1
                return t0
            """,
            ExternalLabel("original", method.getInstruction(0)),
        )
    }
}
