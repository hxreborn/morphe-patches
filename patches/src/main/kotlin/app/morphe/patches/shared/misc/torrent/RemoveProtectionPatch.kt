/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.torrent

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal val removeProtectionPatch = patch {
    compatibleWith(AppCompatibilities.BITTORRENT, AppCompatibilities.UTORRENT)
    dependsOn(removePairipProtectionPatch, removePairipVirtualizationPatch)

    execute {
        val match = CertificateComparisonFingerprint.match()
        val (_, comparisonResult) = match.instructionMatches
        val resultRegister = (comparisonResult.instruction as OneRegisterInstruction).registerA
        match.method.replaceInstruction(comparisonResult.index, "const/16 v$resultRegister, 0x1")
    }
}
