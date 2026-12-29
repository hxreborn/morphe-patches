/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.imo.shared.enumConstantField
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val GALLERY_SCREEN =
    "Lcom/imo/android/imoim/im/component/list/plugins/imkit/delegate/gallery/IMGalleryDetailActivity;"

@Suppress("unused")
val removeChatProtectionPatch = patch(
    name = "Remove chat protection",
    description = "Allows copying, sharing, forwarding and downloading messages in chats with chat privacy or Time Machine turned on.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        val protectedMessage = ProtectedMessageFingerprint.match()
        val protectionFlag = protectedMessage.instructionMatches.last().fieldReference

        fieldAccess(protectionFlag, Opcode.SPUT_BOOLEAN).matchAllMethodIndicesForEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            addInstructionsAtControlFlowLabel(index, "const/4 v$register, 0x0")
        }
        protectedMessage.method.returnEarly(false)

        val copyAvailability = copyAvailabilityFingerprint(enumConstantField("COPY_DISABLE_BY_PRIVACY")).match().apply {
            val (_, copyCheckResult) = instructionMatches
            val register = copyCheckResult.getInstruction<OneRegisterInstruction>().registerA
            method.addInstruction(copyCheckResult.index + 1, "const/4 v$register, 0x0")
        }

        privacyChatSettingReadFingerprint(copyAvailability.method.definingClass).ignorePrivacyChatSetting()
        privacyChatSettingReadFingerprint(GALLERY_SCREEN).ignorePrivacyChatSetting(requireMatches = false)

        val privacyMessageCheck = FilePrivacyCheckFingerprint.instructionMatches.last().methodReference
        val saveRestrictions = privacyMessageCheckFingerprint(privacyMessageCheck).matchAll() +
            VideoPrivacyCheckFingerprint.matchAll() +
            MediaViewerConfigFingerprint.match()

        saveRestrictions.forEach { restriction ->
            restriction.method.ignorePrivacyChatSetting(restriction.instructionMatches.first().index)
        }
    }
}

private fun Fingerprint.ignorePrivacyChatSetting(requireMatches: Boolean = true) =
    matchAllMethodIndicesForEach(requireMatches) { index -> ignorePrivacyChatSetting(index) }

private fun MutableMethod.ignorePrivacyChatSetting(settingReadIndex: Int) {
    val resultIndex = settingReadIndex + 1
    val register = getInstruction<OneRegisterInstruction>(resultIndex).registerA
    replaceInstruction(resultIndex, "const/4 v$register, 0x0")
}
