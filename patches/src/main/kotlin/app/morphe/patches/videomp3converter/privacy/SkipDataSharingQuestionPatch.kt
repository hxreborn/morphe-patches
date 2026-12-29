/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.videomp3converter.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions
import app.morphe.patches.shared.misc.smali.descriptor

private const val DECLINED = "0x1"
private const val AGREED = "0x2"

private val locationPermissions = setOf(
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_FINE_LOCATION",
)

private val removeLocationPermissionsPatch = patch {
    execute {
        document("AndroidManifest.xml").use { it.removeUsesPermissions(locationPermissions) }
    }
}

@Suppress("unused")
val skipDataSharingQuestionPatch = patch(
    name = "Skip data sharing question",
    description = "Answers the data sharing question with no, removes the location request " +
        "and stops the CellRebel and Umlaut network measurements.",
) {
    compatibleWith(AppCompatibilities.VIDEO_MP3_CONVERTER)
    dependsOn(removeLocationPermissionsPatch)

    execute {
        AskDataSharingFingerprint.match().let { question ->
            val reportAnswer = question.instructionMatches.last().methodReference
            question.method.addInstructions(
                0,
                """
                    if-nez p2, :requested_by_user
                    move-object/from16 v0, p1
                    const/4 v1, 0x0
                    invoke-interface { v0, v1 }, ${descriptor(reportAnswer)}
                    return-void
                """,
                ExternalLabel("requested_by_user", question.method.getInstruction(0)),
            )
        }

        val partnersInstance = DataPartnersInstanceFingerprint.method
        val changeDataSharing = ChangeDataSharingFingerprint.method
        AppCreateFingerprint.method.apply {
            val returnIndex = instructions.lastIndex
            addInstructions(
                returnIndex,
                """
                    invoke-static { p0 }, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v0
                    const-string v1, "$ANSWER_PREFERENCE"
                    const/4 v2, 0x0
                    invoke-interface { v0, v1, v2 }, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
                    move-result v2
                    const/4 v3, $DECLINED
                    if-eq v2, v3, :declined
                    invoke-interface { v0 }, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v0
                    invoke-interface { v0, v1, v3 }, Landroid/content/SharedPreferences${'$'}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v0
                    invoke-interface { v0 }, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                    const/4 v3, $AGREED
                    if-ne v2, v3, :declined
                    invoke-static { p0 }, ${descriptor(partnersInstance)}
                    move-result-object v0
                    const/4 v1, 0x0
                    invoke-virtual { v0, v1 }, ${descriptor(changeDataSharing)}
                """,
                ExternalLabel("declined", getInstruction(returnIndex)),
            )
        }

        ClearAnswerOnUpdateFingerprint.match().let { update ->
            update.method.removeInstruction(update.instructionMatches.last().index)
        }

        listOf(
            UmlautInitFingerprint,
            UmlautInitAsyncFingerprint,
            CellRebelInitFingerprint,
            CellRebelStartFingerprint,
        ).forEach { it.method.returnEarly() }
    }
}
