/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.driveimport

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.extension.teraboxFixGoogleLoginExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/terabox/login/DriveImportSignIn;"

internal val driveImportSignInPatch = patch {
    dependsOn(teraboxFixGoogleLoginExtensionPatch)

    execute {
        RequestImportSignInFingerprint.match().apply {
            val serverPageBranch = method.getInstruction<BuilderOffsetInstruction>(
                instructionMatches[SERVER_PAGE_BRANCH_FILTER].index,
            )
            routeGoogleDriveTo(serverPageBranch.target.location.index)
        }
        StartImportSignInFingerprint.match().apply {
            routeGoogleDriveTo(instructionMatches[OPEN_SERVER_PAGE_FILTER].index)
        }

        val redirectActivity = ImportRedirectFingerprint.match().classDef.type
        OpenSignInPageFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const-class t0, $redirectActivity
                    invoke-static { p1, p2, p3, t0 }, $EXTENSION_CLASS->open(Landroid/app/Activity;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/Class;)Z
                    move-result t0
                    if-eqz t0, :original
                    return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}

private fun Match.routeGoogleDriveTo(index: Int) {
    val providerSwitch = instructionMatches[PROVIDER_SWITCH_FILTER]
    val provider = providerSwitch.instruction.argumentRegister(0)

    method.addInstructions(
        providerSwitch.index,
        """
            const-string t0, "googleDrive"
            invoke-virtual { v$provider, t0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result t0
            if-nez t0, :server_page
        """,
        ExternalLabel("server_page", method.getInstruction(index)),
    )
}
