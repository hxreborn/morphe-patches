/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.fix.integrity

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal val disablePlayIntegrityTokensPatch = patch {
    execute {
        StandardIntegrityTokenRequestFingerprint.method.apply {
            val providerIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.IGET_OBJECT &&
                    getReference<FieldReference>()?.type == STANDARD_INTEGRITY_TOKEN_PROVIDER
            }
            val providerRegister = getInstruction<OneRegisterInstruction>(providerIndex).registerA

            addInstruction(providerIndex + 1, "const/4 v$providerRegister, 0x0")
        }

        ClassicIntegrityTokenRequestFingerprint.method.returnEarly()
    }
}
