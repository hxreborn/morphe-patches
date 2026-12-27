/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.fix.version

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.compareVersions
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val REPORTED_VERSION = "3.105.1"
private const val FRIENDS_FEED_MINIMUM_VERSION = "3.103.1"

internal fun isBelowFriendsFeedMinimum(versionName: String) =
    compareVersions(versionName, FRIENDS_FEED_MINIMUM_VERSION) < 0

internal val spoofVersionPatch = patch {
    compatibleWith(AppCompatibilities.BEREAL)

    execute {
        if (!isBelowFriendsFeedMinimum(packageMetadata.versionName)) return@execute

        val versionNameField = ProjectVersionToStringFingerprint.match().instructionMatches.last().fieldReference

        requestHeadersFingerprint(versionNameField).match().apply {
            val versionMatch = instructionMatches[1]
            val versionRegister = versionMatch.getInstruction<OneRegisterInstruction>().registerA
            method.addInstruction(
                versionMatch.index + 1,
                "const-string v$versionRegister, \"$REPORTED_VERSION\"",
            )
        }
    }
}
