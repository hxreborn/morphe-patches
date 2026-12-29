/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.faststlviewer.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private val PRODUCT_READER_RANGE = 2..2
private val PRO_READER_RANGE = 5..10

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks slice view, colors, lighting, normals, measurements, " +
        "printability analysis and transform, and removes ads.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.FAST_STL_VIEWER)

    execute {
        forceBooleanFieldReadsTrue(ProductButtonTextFingerprint, PRODUCT_READER_RANGE)
        forceBooleanFieldReadsTrue(PurchasesUpdatedFingerprint, PRO_READER_RANGE)
        RequestAdConsentFingerprint.method.returnEarly()
    }
}

private fun forceBooleanFieldReadsTrue(
    fieldAccessFingerprint: Fingerprint,
    readerRange: IntRange,
) {
    val anchor = fieldAccessFingerprint.match()
    val (fieldRead) = anchor.instructionMatches
    val field = fieldRead.fieldReference
    booleanFieldReadFingerprint(field).matchAll(anchor.originalClassDef, readerRange).forEach { reader ->
        val method = reader.method
        method.findInstructionIndicesReversed(fieldAccess(field, Opcode.IGET_BOOLEAN)).forEach { index ->
            val valueRegister = method.getInstruction<TwoRegisterInstruction>(index).registerA
            method.addInstruction(index + 1, "const/4 v$valueRegister, 0x1")
        }
    }
}
