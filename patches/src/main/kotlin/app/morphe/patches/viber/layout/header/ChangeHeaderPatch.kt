/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.header

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.replaceIntStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val HEADER_PACKAGE = "Lapp/hxreborn/extension/viber/header/"
private const val HEADER_TITLE_CLASS = "${HEADER_PACKAGE}HeaderTitle;"
private const val HEADER_IMAGE_CLASS = "${HEADER_PACKAGE}HeaderImage;"
private const val REPLACE_TITLE =
    "$HEADER_TITLE_CLASS->replace(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;"
private const val FULL_WORDMARK = "figma_ic_rakuten_viber_logo"
private const val VIBER_WORDMARK = "hx_viber_header_wordmark"
private const val TOOLBAR_LOGO_HEIGHT_DP = 18

@Suppress("unused")
val changeHeaderPatch: Patch = patch(
    name = "Change header",
    description = "Replaces the Rakuten Viber logo in the top bar with the word Viber. The patches menu also " +
        "offers the Viber icon with or without the word, and the original logo.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        val wordmark = "res/drawable/$VIBER_WORDMARK.xml"
        resourceFile("res/drawable/$FULL_WORDMARK.xml").copyTo(resourceFile(wordmark))
        document(wordmark).use { it.documentElement.cropToLastWord(TOOLBAR_LOGO_HEIGHT_DP) }
        val wordmarkId = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            publicIds.createPublicId("drawable", VIBER_WORDMARK)
            publicIds.getDefinedIds().getValue("drawable" to VIBER_WORDMARK)
        }
        with(mutableClassDefBy(HEADER_IMAGE_CLASS)) {
            replaceIntStub("wordmarkId", wordmarkId)
            replaceResourceIdStubs(
                ResourceType.DRAWABLE,
                mapOf(
                    "originalLogoId" to "ic_rakuten_viber_logo_toolbar",
                    "iconId" to "figma_ic_viber_logo_line_white",
                ),
            )
        }
        mutableClassDefBy(HEADER_TITLE_CLASS)
            .replaceResourceIdStubs(ResourceType.ATTR, mapOf("titleColorAttribute" to "toolbarTitleColor"))

        SelectedTabTitleFingerprint.match().apply {
            val (_, _, setLogoTitle) = instructionMatches
            val call = setLogoTitle.getInstruction<FiveRegisterInstruction>()
            method.addInstructions(
                setLogoTitle.index,
                """
                    invoke-virtual { v${call.registerC} }, Landroid/view/View;->getContext()Landroid/content/Context;
                    move-result-object t0
                    invoke-static { t0, v${call.registerD} }, $REPLACE_TITLE
                    move-result-object v${call.registerD}
                """,
            )
        }
        LoadedLogoTitleFingerprint.match().apply {
            val (_, _, getActionBar, setTitle) = instructionMatches
            val activity = getActionBar.getInstruction<FiveRegisterInstruction>().registerC
            val title = setTitle.getInstruction<FiveRegisterInstruction>().registerD
            method.addInstructions(
                getActionBar.index,
                """
                    invoke-static { v$activity, v$title }, $REPLACE_TITLE
                    move-result-object v$title
                """,
            )
        }
        markPatchApplied("changeHeader", changeHeaderPatch)
    }
}
