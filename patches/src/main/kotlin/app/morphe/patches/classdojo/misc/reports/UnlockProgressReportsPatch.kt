/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.classdojo.misc.reports

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patches.all.misc.hermes.HERMES_BUNDLE_PATH
import app.morphe.patches.all.misc.hermes.hermesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patches.shared.misc.extension.classdojoUnlockProgressReportsExtensionPatch
import java.io.RandomAccessFile

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/classdojo/reports/ReportBundle;"

private const val REPORT_CONTENT_BY_SUBSCRIPTION_HBC_98 =
    "B0 1C 0E 5E 0B 02 09 6E 0B 03 00 0B 45 11 0B 17 3E 78 04 0B 6F 0B 13 00 11 0B AE 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 3F 78 04 11 6F 0B 13 00 12 11"
private const val DETAILED_REPORT_CONTENT_HBC_98 =
    "B0 1C 0E 5E 0B 02 08 6E 0B 03 00 0B 45 11 0B 17 3F 78 04 0B 6F 0B 13 00 11 0B AE 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 3F 78 04 11 6F 0B 13 00 12 11"
private const val REPORT_CONTENT_BY_SUBSCRIPTION_HBC_99 =
    "B1 1C 0E 5E 0B 02 09 6E 0B 03 00 0B 45 11 0B 17 7F 74 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 80 74 05 11 6F 0B 13 00 12 11"
private const val DETAILED_REPORT_CONTENT_HBC_99 =
    "B1 1C 0E 5E 0B 02 08 6E 0B 03 00 0B 45 11 0B 17 80 74 05 0B 6F 0B 13 00 11 0B AF 19 5E 11 02 08 6E 11 03 00 11 45 12 11 18 80 74 05 11 6F 0B 13 00 12 11"
private const val REPORT_CONTENT_PATTERNS =
    "$REPORT_CONTENT_BY_SUBSCRIPTION_HBC_98|$REPORT_CONTENT_BY_SUBSCRIPTION_HBC_99"
private const val DETAILED_REPORT_PATTERNS =
    "$DETAILED_REPORT_CONTENT_HBC_98|$DETAILED_REPORT_CONTENT_HBC_99"

private const val HERMES_VERSION_OFFSET = 8

private val bundledReportPatterns = mapOf(
    98 to (REPORT_CONTENT_BY_SUBSCRIPTION_HBC_98 to DETAILED_REPORT_CONTENT_HBC_98),
    99 to (REPORT_CONTENT_BY_SUBSCRIPTION_HBC_99 to DETAILED_REPORT_CONTENT_HBC_99),
)

private fun bundledHermesVersion(): Int {
    RandomAccessFile(resourceFile(HERMES_BUNDLE_PATH, true), "r").use {
        it.seek(HERMES_VERSION_OFFSET.toLong())
        return Integer.reverseBytes(it.readInt())
    }
}

@Suppress("unused")
val unlockProgressReportsPatch = patch(
    name = "Unlock progress reports",
    description = "Unlocks detailed progress statistics. Date and points filters keep their existing limits. " +
        "Report limits can return after in-app updates.",
) {
    dependsOn(classdojoUnlockProgressReportsExtensionPatch)
    compatibleWith(AppCompatibilities.CLASSDOJO)
    dependsOn(
        hermesPatch {
            val version = bundledHermesVersion()
            setOf(
                bundledReportPatterns[version]
                    ?: throw PatchException("Unsupported Hermes bytecode version $version"),
            )
        },
    )

    execute {
        DownloadedBundleFingerprint.match().apply {
            val (_, _, logBundle) = instructionMatches
            val pathRegister = logBundle.getInstruction<FiveRegisterInstruction>().registerC
            val registers = method.getFreeRegisterProvider(logBundle.index, 3, pathRegister)
            val contextRegister = registers.getFreeRegister4Bit()
            val originalRegister = registers.getFreeRegister4Bit()
            val replacementRegister = registers.getFreeRegister4Bit()
            method.addInstructions(
                logBundle.index,
                """
                    invoke-virtual { p0 }, ${method.definingClass}->getContext()Landroid/content/Context;
                    move-result-object v$contextRegister
                    const-string v$originalRegister, "$REPORT_CONTENT_PATTERNS"
                    const-string v$replacementRegister, "$DETAILED_REPORT_PATTERNS"
                    invoke-static { v$contextRegister, v$pathRegister, v$originalRegister, v$replacementRegister }, $EXTENSION_CLASS->prepare(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$pathRegister
                """,
            )
        }
    }
}
