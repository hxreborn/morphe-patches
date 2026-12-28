/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressRemovePromotionalNotificationsExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/aliexpress/notifications/PromotionalNotifications;"
private const val PUSH_MESSAGE_INTERFACE = "Lapp/hxreborn/extension/aliexpress/notifications/PushMessage;"
private const val PUSH_MESSAGE = "Lcom/aliexpress/framework/api/pojo/PushMessage;"

@Suppress("unused")
val removePromotionalNotificationsPatch: Patch = patch(
    name = "Remove promotional notifications",
    description = "Stops notifications that AliExpress marks as promotions. Order, delivery and seller messages still arrive.",
) {
    dependsOn(aliexpressRemovePromotionalNotificationsExtensionPatch, spoofSignaturePatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)

    execute {
        markPatchApplied("removePromotionalNotifications", removePromotionalNotificationsPatch)
        mutableClassDefBy(PUSH_MESSAGE).apply {
            listOf(
                "isPromotion",
                "isTrendAlert",
                "isOrderMsg",
                "isOrderStatusMsg",
                "getSeid",
                "getArgs",
            ).forEach { name ->
                addPatchInterface(PUSH_MESSAGE_INTERFACE, "patch_$name", methods.single { it.name == name })
            }
        }
        ReceivePushMessageFingerprint.match().apply {
            val messageIdWrite = instructionMatches.single()
            val message = messageIdWrite.getInstruction<TwoRegisterInstruction>().registerB
            method.addInstructions(
                messageIdWrite.index + 1,
                """
                    invoke-static { v$message }, $EXTENSION_CLASS_DESCRIPTOR->shouldRemove($PUSH_MESSAGE_INTERFACE)Z
                    move-result t0
                    if-eqz t0, :show
                    return-void
                    :show
                """,
            )
        }
    }
}
