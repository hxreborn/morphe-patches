/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.nextdoor.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val RECENT_SORT_ORDER = "RECENT_POSTS"

@Suppress("unused")
val openFeedOnRecentPatch = patch(
    name = "Open feed on Recent",
    description = "Opens the main feed on Recent. You can still pick another feed under Filter by.",
    default = false,
) {
    compatibleWith(AppCompatibilities.NEXTDOOR)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        val variables = FeedQueryVariablesFingerprint.instructionMatches
        val sortOrder = variables.single { it.filter === sortOrderRead }.fieldReference
        val presentType = variables.single { it.filter === presentCheck }.instruction.getReference<TypeReference>()!!.type
        val sortOrderByName = FeedSortOrderByNameFingerprint.originalMethod

        val constructor = feedQueryConstructorFingerprint(sortOrder).match()
        val sortOrderWrite = constructor.instructionMatches.single()
        val sortOrderRegister = sortOrderWrite.getInstruction<TwoRegisterInstruction>().registerA
        constructor.method.addInstructions(
            sortOrderWrite.index,
            """
                instance-of t0, v$sortOrderRegister, $presentType
                if-nez t0, :picked_feed
                const-string t0, "$RECENT_SORT_ORDER"
                invoke-static { t0 }, $sortOrderByName
                move-result-object t0
                new-instance v$sortOrderRegister, $presentType
                invoke-direct { v$sortOrderRegister, t0 }, $presentType-><init>(Ljava/lang/Object;)V
                :picked_feed
            """,
        )

        val storePickedSortOrder = SelectSortOrderFingerprint.instructionMatches.single().getMethodCalled()
        val (defaultSortOrderRead, sortOrderCast) =
            StorePickedSortOrderFingerprint.match(storePickedSortOrder).instructionMatches
        val storedSortOrderType = sortOrderCast.instruction.getReference<TypeReference>()!!.type

        sortOrderStoreConstructorFingerprint(defaultSortOrderRead.fieldReference).match().apply {
            val defaultSortOrderFlow = instructionMatches.first()
            val initialValue = defaultSortOrderFlow.getInstruction<FiveRegisterInstruction>().registerC
            method.addInstructions(
                defaultSortOrderFlow.index,
                """
                    new-instance v$initialValue, $storedSortOrderType
                    const-string t0, "$RECENT_SORT_ORDER"
                    invoke-direct { v$initialValue, t0 }, $storedSortOrderType-><init>(Ljava/lang/String;)V
                """,
            )
        }
    }
}
