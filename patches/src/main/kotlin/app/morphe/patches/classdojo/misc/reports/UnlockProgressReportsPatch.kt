/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.classdojo.misc.reports

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hermes.hermesVariantsPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patches.shared.misc.extension.classdojoUnlockProgressReportsExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/classdojo/reports/ReportBundle;"

private const val REPORT_CONTENT_BY_SUBSCRIPTION_9_12 =
    "B0 1C 0E 5E 0B 02 09 6E 0B 03 00 0B 45 11 0B 17 3E 78 04 0B 6F 0B 13 00 11 0B AE 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 3F 78 04 11 6F 0B 13 00 12 11"
private const val DETAILED_REPORT_CONTENT_9_12 =
    "B0 1C 0E 5E 0B 02 08 6E 0B 03 00 0B 45 11 0B 17 3F 78 04 0B 6F 0B 13 00 11 0B AE 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 3F 78 04 11 6F 0B 13 00 12 11"
private const val REPORT_CONTENT_BY_SUBSCRIPTION_9_16 =
    "B1 1C 0E 5E 0B 02 09 6E 0B 03 00 0B 45 11 0B 17 7F 74 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 80 74 05 11 6F 0B 13 00 12 11"
private const val DETAILED_REPORT_CONTENT_9_16 =
    "B1 1C 0E 5E 0B 02 08 6E 0B 03 00 0B 45 11 0B 17 80 74 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 80 74 05 11 6F 0B 13 00 12 11"
private const val REPORT_CONTENT_BY_SUBSCRIPTION_9_18 =
    "B1 1C 0E 5E 0B 02 09 6E 0B 03 00 0B 45 11 0B 17 6D 73 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 6E 73 05 11 6F 0B 13 00 12 11"
private const val DETAILED_REPORT_CONTENT_9_18 =
    "B1 1C 0E 5E 0B 02 08 6E 0B 03 00 0B 45 11 0B 17 6E 73 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 6E 73 05 11 6F 0B 13 00 12 11"
private const val REPORT_CONTENT_BY_SUBSCRIPTION_9_20 =
    "B1 1C 0E 5E 0B 02 09 6E 0B 03 00 0B 45 11 0B 17 08 70 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 09 70 05 11 6F 0B 13 00 12 11"
private const val DETAILED_REPORT_CONTENT_9_20 =
    "B1 1C 0E 5E 0B 02 08 6E 0B 03 00 0B 45 11 0B 17 09 70 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 09 70 05 11 6F 0B 13 00 12 11"
private const val REPORT_CONTENT_PATTERNS =
    "$REPORT_CONTENT_BY_SUBSCRIPTION_9_12|$REPORT_CONTENT_BY_SUBSCRIPTION_9_16"
private const val DETAILED_REPORT_PATTERNS =
    "$DETAILED_REPORT_CONTENT_9_12|$DETAILED_REPORT_CONTENT_9_16"

@Suppress("unused")
val unlockProgressReportsPatch = patch(
    name = "Unlock progress reports",
    description = "Unlocks detailed progress statistics. Date and points filters keep their existing limits. " +
        "Report limits can return after in-app updates.",
) {
    dependsOn(classdojoUnlockProgressReportsExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.CLASSDOJO)
    dependsOn(
        hermesVariantsPatch(
            setOf(REPORT_CONTENT_BY_SUBSCRIPTION_9_16 to DETAILED_REPORT_CONTENT_9_16),
            setOf(REPORT_CONTENT_BY_SUBSCRIPTION_9_18 to DETAILED_REPORT_CONTENT_9_18),
            setOf(REPORT_CONTENT_BY_SUBSCRIPTION_9_20 to DETAILED_REPORT_CONTENT_9_20),
        ),
    )

    execute {
        DownloadedBundleFingerprint.match().apply {
            val (_, _, logBundle) = instructionMatches
            val pathRegister = logBundle.getInstruction<FiveRegisterInstruction>().registerC
            method.addInstructions(
                logBundle.index,
                """
                    invoke-virtual { p0 }, ${method.definingClass}->getContext()Landroid/content/Context;
                    move-result-object t0
                    const-string t1, "$REPORT_CONTENT_PATTERNS"
                    const-string t2, "$DETAILED_REPORT_PATTERNS"
                    invoke-static { t0, v$pathRegister, t1, t2 }, $EXTENSION_CLASS->prepare(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$pathRegister
                """,
            )
        }
    }
}
