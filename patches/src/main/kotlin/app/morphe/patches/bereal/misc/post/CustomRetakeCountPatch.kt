/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.post

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val customRetakeCountPatch: Patch = patch(
    name = "Custom retake count",
    description = "Asks before each BeReal how many retakes your friends see on it.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("${BEREAL_EXTENSION_PACKAGE}camera/RetakeCount;", customRetakeCountPatch)
        mutableClassDefBy("${BEREAL_EXTENSION_PACKAGE}settings/PatchesSettingsActivity;").replaceResourceIdStubs(
            ResourceType.DRAWABLE,
            mapOf("retakeIconId" to "ic_repeat"),
        )
        CreatePostRetakeCounterSetterFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, ${BEREAL_EXTENSION_PACKAGE}camera/RetakeCount;->retakeCount(I)I
                move-result p1
            """,
        )

        val sendPost = SendPostDelegateFingerprint.match()
        val (continuationCheck) = sendPost.instructionMatches
        val continuationType = continuationCheck
            .getInstruction<ReferenceInstruction>().getReference<TypeReference>()!!.type
        val construction = sendPostContinuationConstructionFingerprint(continuationType)
            .matchOrNull(sendPost.method)
            ?: throw PatchException("No $continuationType construction in ${sendPost.classDef.type}")
        sendPost.method.addInstruction(
            construction.instructionMatches.single().index + 1,
            "invoke-static/range { p4 .. p4 }, ${BEREAL_EXTENSION_PACKAGE}camera/RetakeCount;->sendStarted(I)V",
        )
    }
}
