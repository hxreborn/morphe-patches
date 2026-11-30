/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonmail.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonmail.misc.accountswipe.WatchAccountsFingerprint
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.protonmail.shared.uniffiCallsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonAccountNotificationsExtensionPatch
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.forwardStub
import app.morphe.patches.shared.misc.proton.markPatchApplied

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/protonmail/notifications/AccountNotifications;"

@Suppress("unused")
val accountNotificationsPatch: Patch = patch(
    name = "Per-account notifications",
    description = "Turns off new mail notifications for chosen signed-in accounts, with a switch for each " +
        "account in the patches menu.",
) {
    dependsOn(protonAccountNotificationsExtensionPatch)
    dependsOn(patchesSettingsPatch, uniffiCallsPatch)
    compatibleWith(AppCompatibilities.PROTON_MAIL)

    execute {
        markPatchApplied(MAIL_SETTINGS_CLASS, "accountNotifications", accountNotificationsPatch)
        forwardStub(
            MAIL_SETTINGS_CLASS,
            "addAccountNotificationsRows",
            "Lapp/hxreborn/extension/protonmail/notifications/AccountNotificationRows;",
        )

        PostNotificationFingerprint.method.apply {
            val shouldPost = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->shouldPost(Landroid/app/Notification;)Z
                    move-result v$shouldPost
                    if-nez v$shouldPost, :post
                    return-void
                """,
                ExternalLabel("post", getInstruction(0)),
            )
        }

        WatchAccountsFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->captureMailSession(Ljava/lang/Object;)V",
        )
    }
}
