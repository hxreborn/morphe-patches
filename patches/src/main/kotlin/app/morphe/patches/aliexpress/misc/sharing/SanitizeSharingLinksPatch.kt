/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.sharing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressSanitizeSharingLinksExtensionPatch
import app.morphe.patches.shared.misc.smali.parameterRegister

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/aliexpress/sharing/ShareLinks;"
private const val SHARE_CONTENT_INTERFACE = "Lapp/hxreborn/extension/aliexpress/sharing/ShareContent;"

@Suppress("unused")
val sanitizeSharingLinksPatch: Patch = patch(
    name = "Sanitize sharing links",
    description = "Shares and copies only the plain product link, without tracking or added text.",
) {
    dependsOn(aliexpressSanitizeSharingLinksExtensionPatch, spoofSignaturePatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)

    execute {
        markPatchApplied("sanitizeSharingLinks", sanitizeSharingLinksPatch)
        mutableClassDefBy(SHARE_MESSAGE).apply {
            listOf("getContentUrl", "setTitle").forEach { name ->
                addPatchInterface(SHARE_CONTENT_INTERFACE, "patch_$name", methods.single { it.name == name })
            }
        }
        ApplySharedLinkFingerprint.method.apply {
            val link = parameterRegister(parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" })
            val message = parameterRegister(parameterTypes.indexOfFirst { it.toString() == SHARE_MESSAGE })
            addInstructions(
                0,
                """
                    invoke-static { $link, $message }, $EXTENSION_CLASS_DESCRIPTOR->sanitizeIfEnabled(Ljava/lang/String;${SHARE_CONTENT_INTERFACE})Ljava/lang/String;
                    move-result-object $link
                """,
            )
        }
        ComposeShareTextFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->messageTextIfEnabled($SHARE_CONTENT_INTERFACE)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :compose
                    return-object v0
                """,
                ExternalLabel("compose", getInstruction(0)),
            )
        }
    }
}
