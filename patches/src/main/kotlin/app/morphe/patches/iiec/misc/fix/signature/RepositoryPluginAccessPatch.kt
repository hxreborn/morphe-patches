/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iiec.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.iiecRepositoryPluginAccessExtensionPatch
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.util.adoptChild
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/iiec/signature/RepositoryPluginAccess;"
private const val ACTIVITY_PARAMETER_INDEX = 1

internal val repositoryPluginAccessPatch = patch {
    dependsOn(iiecRepositoryPluginAccessExtensionPatch)

    execute {
        if (packageMetadata.packageName != AppCompatibilities.PYDROID.packageName) return@execute

        document("AndroidManifest.xml").use { document ->
            document.documentElement.adoptChild("uses-permission") {
                setAttribute("android:name", "android.permission.REQUEST_INSTALL_PACKAGES")
            }
        }

        val match = RepositoryPluginLaunchFingerprint.match()
        val method = match.method
        val intentIndex = match.instructionMatches.first().index
        val freeRegister = method.getInstruction<OneRegisterInstruction>(intentIndex).registerA

        method.addInstructionsWithLabels(
            intentIndex,
            """
                invoke-static { ${method.parameterRegister(ACTIVITY_PARAMETER_INDEX)} }, $EXTENSION_CLASS->requestAccess(Landroid/app/Activity;)Z
                move-result v$freeRegister
                if-eqz v$freeRegister, :launch_plugin
                const/4 v$freeRegister, 0x0
                return v$freeRegister
            """,
            ExternalLabel("launch_plugin", method.getInstruction(intentIndex)),
        )
    }
}
