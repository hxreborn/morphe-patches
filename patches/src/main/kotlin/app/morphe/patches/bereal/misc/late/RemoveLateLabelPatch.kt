/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.late

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}latelabel/LateLabel;"
private const val IS_LATE = "$EXTENSION_CLASS->isLate(Z)Z"

private class LateFlag(val definingClass: String, val name: String)

private fun lateFlags() = listOf(MomentPostToStringFingerprint, ChatPostToStringFingerprint).map {
    val match = it.match()
    LateFlag(match.classDef.type, match.instructionMatch(Opcode.IGET_BOOLEAN).fieldReference.name)
}

private fun filterLateFlagReads(methods: List<MutableMethod>): Int {
    val flags = lateFlags()
    val reads = methods.flatMap { method ->
        flags.mapNotNull { flag ->
            lateFlagReadFingerprint(flag.definingClass, flag.name).matchOrNull(method)
                ?.let { method to it.instructionMatches.single() }
        }
    }
    reads.sortedByDescending { (_, read) -> read.index }.forEach { (method, read) ->
        val register = read.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructions(
            read.index + 1,
            """
                invoke-static/range { v$register .. v$register }, $IS_LATE
                move-result v$register
            """,
        )
    }
    return reads.size
}

private fun filterLateDurationBranches(formatter: Match) =
    lateDurationBranchFingerprint(formatter.method).matchAll(1..2).forEach { match ->
        val branch = match.instructionMatch(Opcode.IF_EQZ)
        val register = branch.getInstruction<OneRegisterInstruction>().registerA
        val notLate = match.method.getInstruction<BuilderOffsetInstruction>(branch.index).target.location.instruction!!
        match.method.replaceInstruction(branch.index, "invoke-static/range { v$register .. v$register }, $IS_LATE")
        match.method.addInstructions(
            branch.index + 1,
            """
                move-result v$register
                if-eqz v$register, :not_late
            """,
            ExternalLabel("not_late", notLate),
        )
    }

@Suppress("unused")
val removeLateLabelPatch: Patch = patch(
    name = "Remove late label",
    description = "Replaces the late label on friends' BeReals with how long ago they posted.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removeLateLabelPatch)

        val formatter = LateDurationFormatterFingerprint.match()
        val labelMethods = mutableClassDefBy(formatter.classDef.type).methods.toList() +
            LateDurationLiteralFingerprint.matchAll(1..5).map { it.method } +
            LateTagLiteralFingerprint.matchAll(1..10).map { it.method } +
            PostedLateLiteralFingerprint.matchAll(1..3).map { it.method }
        val patched = filterLateFlagReads(
            labelMethods.distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes}${it.returnType}" },
        )
        if (patched == 0) throw PatchException("No isLate read found in the late label methods")
        filterLateDurationBranches(formatter)

        val placeholder = PostPlaceholderToStringFingerprint.match().classDef
        placeholderLateSecondsGetterFingerprint(placeholder.type).matchOrNull()?.let { getter ->
            val read = getter.instructionMatches.single()
            val register = read.getInstruction<OneRegisterInstruction>().registerA
            getter.method.addInstructions(
                read.index + 1,
                """
                    invoke-static { v$register }, $EXTENSION_CLASS->lateSeconds(Ljava/lang/Integer;)Ljava/lang/Integer;
                    move-result-object v$register
                """,
            )
        }
    }
}
