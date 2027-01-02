/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castletv.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.castletv.shared.IsAdFreeMemberFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.castleFullHdPlaylistExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedStreamsExtensionPatch
import app.morphe.patches.shared.misc.extension.castletvUnlockPremiumExtensionPatch

private const val PREMIUM_VIP_INFO_CLASS = "Lapp/hxreborn/extension/castletv/premium/PremiumVipInfo;"
private const val VIP_INFO_CLASS = "Lcom/gxgx/base/bean/VipInfo;"
private const val PREVIEW_PLAYLIST_CLASS = "Lapp/hxreborn/extension/castle/playlist/PreviewPlaylist;"
private const val FULL_HD_PLAYLIST_CLASS = "Lapp/hxreborn/extension/castle/playlist/FullHdPlaylist;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks member-only titles and shows the account as Premium. " +
        "Requires a signed-in account.",
) {
    dependsOn(
        castleFullHdPlaylistExtensionPatch,
        castletvUnlockPremiumExtensionPatch,
        sharedStreamsExtensionPatch,
        spoofCertificateHeaderPatch,
    )
    compatibleWith(AppCompatibilities.CASTLE_FOR_TV)
    execute {
        VideoBodyConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p4 }, $FULL_HD_PLAYLIST_CLASS->resolution(Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object p4
            """,
        )

        UserVipInfosFingerprint.method.addInstructions(
            0,
            """
                const-class v0, $VIP_INFO_CLASS
                invoke-static { v0 }, $PREMIUM_VIP_INFO_CLASS->get(Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $VIP_INFO_CLASS
                return-object v0
            """,
        )

        VideoIsPreviewFingerprint.method.returnBoxedBooleanEarly(false)

        PlaylistParserFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $PREVIEW_PLAYLIST_CLASS->expand(Landroid/net/Uri;Ljava/io/InputStream;)Ljava/io/InputStream;
                move-result-object p2
            """,
        )

        val vipHelperType = IsAdFreeMemberFingerprint.match().classDef.type
        val freeUserCheck = methodCall(
            definingClass = vipHelperType,
            parameters = emptyList(),
            returnType = "Z",
            opcode = Opcode.INVOKE_VIRTUAL,
        )
        DefaultResolutionFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(freeUserCheck).forEach { checkIndex ->
                val register = getInstruction<OneRegisterInstruction>(checkIndex + 1).registerA
                replaceInstruction(checkIndex + 1, "const/4 v$register, 0x1")
            }
        }
    }
}
