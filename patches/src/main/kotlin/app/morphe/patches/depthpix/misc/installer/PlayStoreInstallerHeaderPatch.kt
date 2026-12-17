/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.depthpix.misc.installer

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.depthpix.misc.integrity.skipClientIntegrityAttestationPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val PLAY_STORE_PACKAGE = "com.android.vending"
private const val HEADER_SITES = 2

internal val playStoreInstallerHeaderPatch = patch {
    dependsOn(skipClientIntegrityAttestationPatch)

    execute {
        InstallerHeaderFingerprint.matchAll(HEADER_SITES..HEADER_SITES).forEach { match ->
            val (_, headerCall) = match.instructionMatches
            val valueRegister = headerCall.getInstruction<FiveRegisterInstruction>().registerE
            match.method.addInstruction(headerCall.index, "const-string v$valueRegister, \"$PLAY_STORE_PACKAGE\"")
        }
    }
}
