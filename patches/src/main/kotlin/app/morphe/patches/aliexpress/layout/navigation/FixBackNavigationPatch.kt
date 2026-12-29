/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressFixBackNavigationExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.misc.smali.toJavaClassName
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BACK_NAVIGATION_CLASS = "Lapp/hxreborn/extension/aliexpress/navigation/BackNavigation;"

@Suppress("unused")
val fixBackNavigationPatch: Patch = patch(
    name = "Fix back navigation",
    description = "Returns to the search results, product or store you came from instead of Home. Keeps more pages open.",
) {
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(aliexpressFixBackNavigationExtensionPatch, spoofSignaturePatch)

    execute {
        markPatchApplied("fixBackNavigation", fixBackNavigationPatch)

        listOf(ProductBackFingerprint, OnlyPageFingerprint).forEach { fingerprint ->
            fingerprint.match().apply {
                val pageCount = instructionMatches.last()
                val register = pageCount.getInstruction<OneRegisterInstruction>().registerA
                method.addInstructions(
                    pageCount.index + 1,
                    """
                        invoke-static { v$register, p0 }, $BACK_NAVIGATION_CLASS->reachablePages(ILandroid/app/Activity;)I
                        move-result v$register
                    """,
                )
            }
        }

        val pageLimits = listOf(SearchPageLimitFingerprint, ProductPageLimitFingerprint, StorePageLimitFingerprint)
        pageLimits.forEach { fingerprint ->
            fingerprint.method.apply {
                findInstructionIndicesReversedOrThrow(Opcode.RETURN).forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    addInstructionsAtControlFlowLabel(
                        index,
                        """
                            invoke-static { v$register }, $BACK_NAVIGATION_CLASS->pagesPerType(I)I
                            move-result v$register
                        """,
                    )
                }
            }
        }

        mutableClassDefBy(BACK_NAVIGATION_CLASS).replaceStub(
            "hasRaisedLimit",
            2,
            pageLimits.joinToString("\n", postfix = "\n:found\nreturn v0") { fingerprint ->
                val activityName = fingerprint.classDef.type.toJavaClassName()
                """
                    const-string v0, "$activityName"
                    invoke-virtual { v0, p0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :found
                """
            },
        )
        ServerPageLimitFingerprint.method.addInstructions(
            ServerPageLimitFingerprint.instructionMatches.single().index + 1,
            """
                iget-object p0, p0, $SERVER_PAGE_LIMIT->name:Ljava/lang/String;
                invoke-static { v0, p0 }, $BACK_NAVIGATION_CLASS->serverPagesPerType(ILjava/lang/String;)I
                move-result v0
            """,
        )

        TotalPageLimitFingerprint.match().apply {
            val limit = instructionMatches.last()
            val register = limit.getInstruction<OneRegisterInstruction>().registerA
            method.addInstructions(
                limit.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $BACK_NAVIGATION_CLASS->pagesInTotal(I)I
                    move-result v$register
                """,
            )
        }
    }
}
