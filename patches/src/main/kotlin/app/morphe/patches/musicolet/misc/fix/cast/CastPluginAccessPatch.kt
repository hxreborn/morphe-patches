/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musicolet.misc.fix.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val CAST_PLUGIN_PERMISSION = "in.krosbits.musicolet.ALLOW_CAST_AUDIO"
private const val OUTDATED_PLUGIN_VERSION = 1

val castPluginAccessPatch = patch {
    compatibleWith(AppCompatibilities.MUSICOLET)

    execute {
        CastPluginVersionFingerprint.match().apply {
            val (applicationRead, _, _, versionRead) = instructionMatches
            val applicationField = applicationRead.fieldReference
            val versionRegister = versionRead.getInstruction<TwoRegisterInstruction>().registerA
            val insertIndex = versionRead.index + 1

            method.addInstructions(
                insertIndex,
                """
                    sget-object t0, $applicationField
                    const-string t1, "$CAST_PLUGIN_PERMISSION"
                    invoke-virtual { t0, t1 }, Landroid/content/Context;->checkSelfPermission(Ljava/lang/String;)I
                    move-result t0
                    if-eqz t0, :granted
                    const/4 v$versionRegister, $OUTDATED_PLUGIN_VERSION
                """,
                ExternalLabel("granted", method.getInstruction(insertIndex)),
            )
        }
    }
}
