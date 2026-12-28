/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.printing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.outlook.mail.summarize.passMessageActionsMenuTo
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.extension.outlookEmailPrintingExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceIntStub
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PRINTED_EMAIL = "Lapp/hxreborn/extension/outlook/printing/PrintedEmail;"
private const val PRINT_MENU_ITEM = "Lapp/hxreborn/extension/outlook/printing/PrintMenuItem;"
private const val STRING = "Ljava/lang/String;"
private const val TEXT_COLOR = "#212121"
private const val LINK_COLOR = "#0078D7"
private const val MENTION_BACKGROUND = "#F1F1F1"
private const val OWN_MENTION_BACKGROUND = "#E9F3FB"

@Suppress("unused")
val improveEmailPrintingPatch: Patch = patch(
    name = "Improve email printing",
    description = "Moves Print to the top of an email's three-dot menu and prints across the full page, " +
        "with dark text in dark mode too.",
) {
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(
        outlookAppliedPatchesExtensionPatch,
        outlookEmailPrintingExtensionPatch,
        fixSignInPatch,
        patchesSettingsPatch,
    )

    execute {
        markPatchApplied("improveEmailPrinting", improveEmailPrintingPatch)
        copyResources("outlook", ResourceGroup("drawable", "hx_outlook_ic_print.xml"))

        mutableClassDefBy(PRINT_MENU_ITEM).replaceIntStub("itemId", resourceId(ResourceType.ID, "print").toInt())
        passMessageActionsMenuTo("$PRINT_MENU_ITEM->moveToTop")

        mutableClassDefBy(PRINTED_EMAIL).replaceStub(
            "lightTheme",
            11,
            """
                new-instance v0, $EMAIL_THEME
                const-string v1, "$TEXT_COLOR"
                const-string v2, "$LINK_COLOR"
                const-string v3, "$TEXT_COLOR"
                const-string v4, "$LINK_COLOR"
                const-string v5, "$MENTION_BACKGROUND"
                const-string v6, "$OWN_MENTION_BACKGROUND"
                const-string v7, ""
                const-string v8, ""
                const-string v9, ""
                const/4 v10, 0x0
                invoke-direct/range { v0 .. v10 }, $EMAIL_THEME-><init>(${STRING.repeat(10)})V
                return-object v0
            """,
        )

        val printing = EmailThemeFingerprint.instructionMatches.single().instruction.getReference<FieldReference>()!!
        EmailThemeFingerprint.method.returnWhenPrinting(
            printing,
            """
                invoke-static {}, $PRINTED_EMAIL->lightTheme()Ljava/lang/Object;
                move-result-object t0
                check-cast t0, $EMAIL_THEME
                return-object t0
            """,
        )
        EmailWidthFingerprint.method.returnWhenPrinting(
            printing,
            """
                invoke-static { p1 }, $PRINTED_EMAIL->pageWidth(Landroid/view/View;)I
                move-result t0
                return t0
            """,
        )
        PrintedHeaderFingerprint.method.apply {
            val returnIndex = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val header = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    invoke-static { v$header }, $PRINTED_EMAIL->addFullWidthStyle($STRING)$STRING
                    move-result-object v$header
                """,
            )
        }
    }
}

private fun MutableMethod.returnWhenPrinting(printing: FieldReference, instructions: String) = addInstructions(
    0,
    """
        iget-boolean t0, p0, $printing
        invoke-static { t0 }, $PRINTED_EMAIL->isImproved(Z)Z
        move-result t0
        if-eqz t0, :stock
        $instructions
    """,
    ExternalLabel("stock", getInstruction(0)),
)
