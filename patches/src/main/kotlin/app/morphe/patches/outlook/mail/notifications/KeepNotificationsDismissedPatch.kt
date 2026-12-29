/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.notifications

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.extension.outlookSwipedNotificationsExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SWIPED_NOTIFICATIONS_CLASS =
    "Lapp/hxreborn/extension/outlook/notifications/SwipedNotifications;"

@Suppress("unused")
val keepNotificationsDismissedPatch: Patch = patch(
    name = "Keep notifications dismissed",
    description = "Stops new mail notifications from coming back after you swipe them away.",
) {
    dependsOn(outlookAppliedPatchesExtensionPatch)
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(fixSignInPatch, patchesSettingsPatch, outlookSwipedNotificationsExtensionPatch)

    execute {
        markPatchApplied("keepNotificationsDismissed", keepNotificationsDismissedPatch)
        copyResources("outlook", ResourceGroup("drawable", "hx_outlook_ic_notifications.xml"))

        val swipedNotification = SwipedMessageNotificationFingerprint.match()
        val (_, serializeAccountId) = swipedNotification.instructionMatches
        val missingMessageIdCheck = swipedNotification.instructionMatches.last()
        val accountIdRegister = serializeAccountId.instruction.argumentRegister(1)
        val messageIdRegister = missingMessageIdCheck.getInstruction<OneRegisterInstruction>().registerA
        swipedNotification.method.addInstruction(
            missingMessageIdCheck.index + 1,
            "invoke-static {v$accountIdRegister, v$messageIdRegister}, " +
                "$SWIPED_NOTIFICATIONS_CLASS->remember(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        val accountIdGetter = NotificationAccountIdFingerprint.originalMethod
        val messageIdGetter = NotificationMessageIdFingerprint.originalMethod
        ShouldShowNotificationFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-virtual {p1}, $accountIdGetter
                    move-result-object t0
                    invoke-virtual {p1}, $messageIdGetter
                    move-result-object t1
                    invoke-static {t0, t1}, $SWIPED_NOTIFICATIONS_CLASS->isSwiped(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result t0
                    if-eqz t0, :not_swiped
                    const/4 t0, 0x0
                    return t0
                """,
                ExternalLabel("not_swiped", getInstruction(0)),
            )
        }
    }
}
