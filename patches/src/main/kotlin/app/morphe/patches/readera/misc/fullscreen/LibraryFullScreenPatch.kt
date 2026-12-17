/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.fullscreen

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val libraryFullScreenPatch = patch(
    name = "Library full screen",
    description = "Hides the status bar and navigation bar in the library, as full-screen mode does in the reader. " +
        "Turned on in the patches menu.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch("Library full screen", "Always hides the status bar and navigation bar in the library")
        val (readingModePreference, libraryModePreference) = SaveFullScreenModeFingerprint.instructionMatches
            .slice(1..2)
            .map { it.instruction.getReference<FieldReference>()!! }

        fullScreenFlagsInitFingerprint(
            SaveFullScreenModeFingerprint.classDef.type,
            readingModePreference,
        ).let { flags ->
            val (_, sharedPreferencesMatch, readMatch, _, defaultValueMatch) = flags.instructionMatches
            val sharedPreferences = sharedPreferencesMatch.instruction.getReference<FieldReference>()!!
            val readPreference = readMatch.instruction.getReference<MethodReference>()!!
            val defaultValueIndex = defaultValueMatch.index
            flags.method.apply {
                val flagRegister = getInstruction<OneRegisterInstruction>(defaultValueIndex).registerA
                addInstruction(defaultValueIndex + 2, "const/4 v$flagRegister, 0x0")
                replaceInstruction(defaultValueIndex, "sget-object v$flagRegister, $libraryModePreference")
                addInstructions(
                    defaultValueIndex + 1,
                    """
                        sget-object t0, $sharedPreferences
                        invoke-virtual { v$flagRegister, t0 }, $readPreference
                        move-result-object v$flagRegister
                        invoke-virtual { v$flagRegister }, Ljava/lang/Boolean;->booleanValue()Z
                        move-result v$flagRegister
                    """,
                )
            }
        }

        FullScreenPreferencesFingerprint.let {
            val (readingVisibilityIndex, _, libraryVisibilityIndex) = it.instructionMatches.map { match -> match.index }
            it.method.apply {
                listOf(readingVisibilityIndex to 0, libraryVisibilityIndex to 1).forEach { (index, visible) ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    replaceInstruction(index, "const/4 v$register, $visible")
                }
            }
        }

        RootPreferencesFingerprint.let {
            val (_, rootScreenCall) = it.instructionMatches
            it.method.addInstruction(
                rootScreenCall.index + 1,
                "invoke-direct { p0 }, ${FullScreenPreferencesFingerprint.method}",
            )
        }
    }
}
