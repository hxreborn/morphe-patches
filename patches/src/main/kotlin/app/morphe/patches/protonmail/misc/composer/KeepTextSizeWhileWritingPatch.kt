/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.composer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.patches.shared.misc.smali.argumentRegister

private const val COMPOSER_TEXT_SIZE_CLASS = "Lapp/hxreborn/extension/protonmail/composer/ComposerTextSize;"

@Suppress("unused")
val keepTextSizeWhileWritingPatch: Patch = patch(
    name = "Keep text size while writing",
    description = "Keeps one text size when you join two lines in an email you are writing.",
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(MAIL_SETTINGS_CLASS, "composerTextSize", keepTextSizeWhileWritingPatch)

        val editorScript = EditorScriptFingerprint.match()
        val replaceEditorId = editorScript.instructionMatches[1]
        val scriptRegister = replaceEditorId.instruction.argumentRegister(0)
        editorScript.method.addInstructions(
            replaceEditorId.index,
            """
                invoke-static { v$scriptRegister }, $COMPOSER_TEXT_SIZE_CLASS->extendEditorScript(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$scriptRegister
            """,
        )
    }
}
