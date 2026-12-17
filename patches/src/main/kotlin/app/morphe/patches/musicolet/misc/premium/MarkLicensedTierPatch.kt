/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musicolet.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

private const val STATIC_INITIALIZER = "<clinit>"

internal val markLicensedTierPatch = patch {
    execute {
        val usageQuotaCheck = UsageQuotaCheckFingerprint.match()
        val (_, licensedTierLoad, _, _, tierMarkerRead) = usageQuotaCheck.instructionMatches
        val licensedTier = (licensedTierLoad.instruction as NarrowLiteralInstruction).narrowLiteral
        val tierMarker = tierMarkerRead.fieldReference

        val staticInitializer = mutableClassDefBy(tierMarker.definingClass).methods
            .singleOrNull { it.name == STATIC_INITIALIZER }
            ?: throw PatchException("${tierMarker.definingClass} has no static initializer")

        staticInitializer.addInstructions(
            0,
            """
                const/16 t0, $licensedTier
                invoke-static {t0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object t0
                sput-object t0, $tierMarker
            """,
        )
    }
}
