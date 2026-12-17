/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.photoeditorpro.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.photoeditorpro.shared.EXTENSION_PACKAGE
import app.morphe.patches.photoeditorpro.shared.PATCH_APPLICATION_CLASS
import app.morphe.patches.photoeditorpro.shared.markPatchInstalled
import app.morphe.patches.photoeditorpro.shared.markPatchMetadata
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.extension.photoeditorproDisablePushNotificationsExtensionPatch

private const val PUSH_NOTIFICATIONS_CLASS = "$EXTENSION_PACKAGE/notifications/PushNotifications;"

private val disableNotificationDelegationPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_messaging_notification_delegation_enabled", "false")
        }
    }
}

@Suppress("unused")
val disablePushNotificationsPatch: Patch = patch(
    name = "Disable push notifications",
    description = "Blocks push notifications and the prompt asking to allow them.",
) {
    dependsOn(photoeditorproDisablePushNotificationsExtensionPatch)
    compatibleWith(AppCompatibilities.PHOTO_EDITOR_PRO)
    dependsOn(spoofSignaturePatch, disableNotificationDelegationPatch)

    execute {
        markPatchMetadata("disablePushNotifications", disablePushNotificationsPatch, withDescription = false)

        FirebaseMessagingHandleIntentFingerprint.method.returnEarly()

        NotificationPermissionPromptFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )

        mutableClassDefBy(PATCH_APPLICATION_CLASS)
            .methods.single { it.name == "onCreate" }
            .addInstruction(
                0,
                "invoke-static { p0 }, $PUSH_NOTIFICATIONS_CLASS->clearPlayServicesDelegate(Landroid/content/Context;)V",
            )

        markPatchInstalled("pep_disable_push")
    }
}
