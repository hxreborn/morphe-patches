/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.dokuenreader.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.argumentRegisters

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks OCR plugins, dictionary extensions, Anki customization and the gold theme and icon. " +
        "Built-in Cloud Scan needs a subscription.",
) {
    dependsOn(removePairipProtectionPatch)
    compatibleWith(AppCompatibilities.DOKUEN_JAPANESE_READER)
    availability(requireArm64)

    execute {
        ProEntitlementFingerprint.method.returnEarly(true)
        SupporterEntitlementFingerprint.method.returnEarly(true)

        val library = resourceFile(EntitlementSignatureCheck.LIBRARY, true)
        if (!library.exists()) throw PatchException("${EntitlementSignatureCheck.LIBRARY} not found in the APK")
        val bytes = library.readBytes()
        EntitlementSignatureCheck.acceptAnySignature(bytes)
        library.writeBytes(bytes)

        SharePluginImageFingerprint.passProWithBlankSignature()
        RunExtensionScriptFingerprint.passProWithBlankSignature()
    }
}

private fun Fingerprint.passProWithBlankSignature() {
    val callIndex = instructionMatches.first().index
    val (entitlements, signature) = method.getInstruction(callIndex).argumentRegisters().takeLast(2)
    method.addInstructions(
        callIndex,
        """
            const-string v$entitlements, "pro"
            const-string v$signature, ""
        """,
    )
}
