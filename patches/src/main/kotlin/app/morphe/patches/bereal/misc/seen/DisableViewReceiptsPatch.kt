/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.seen

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}seen/ViewReceipts;"

private fun Match.returnSuccessWhenSkipped() {
    val success = instructionMatch(Opcode.NEW_INSTANCE)
        .getInstruction<ReferenceInstruction>().getReference<TypeReference>()!!.type
    val unit = instructionMatch(Opcode.SGET_OBJECT)
        .fieldReference
    method.addInstructions(
        0,
        """
            invoke-static { }, $EXTENSION_CLASS->skipped()Z
            move-result t0
            if-eqz t0, :continue
            new-instance t0, $success
            sget-object t1, ${unit.definingClass}->${unit.name}:${unit.type}
            invoke-direct { t0, t1 }, $success-><init>(Ljava/lang/Object;)V
            return-object t0
        """,
        ExternalLabel("continue", method.getInstruction(0)),
    )
}

@Suppress("unused")
val disableViewReceiptsPatch: Patch = patch(
    name = "Disable view receipts",
    description = "Stops sending which BeReals you viewed and which chats you opened.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, disableViewReceiptsPatch)

        val requestType = MarkPostsAsSeenRpcFingerprint.method.parameterTypes.first().toString()
        markPostsAsSeenRepositoryFingerprint(requestType).match().returnSuccessWhenSkipped()

        val operationType = EnterChatOperationFingerprint.match().classDef.type
        enterChatRepositoryFingerprint(operationType).match().returnSuccessWhenSkipped()
    }
}
