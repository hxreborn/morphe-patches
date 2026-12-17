/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.sygic.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val playServicesFallbackPatch = patch {
    execute {
        CredentialManagerAvailabilityFingerprint.method.returnEarly(false)

        GooglePlayServicesAvailabilityFingerprint.method.returnEarly(false)

        PlayServicesGetCredentialFingerprint.match().let { match ->
            val resultIndex = match.instructionMatches.last().index
            val register = match.method.getInstruction<OneRegisterInstruction>(resultIndex).registerA
            match.method.replaceInstruction(resultIndex, "const/4 v$register, 0x0")
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(AppCompatibilities.SYGIC, playServicesFallbackPatch)
