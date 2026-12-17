/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.ai

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.teraboxDownloadAiFilesExtensionPatch
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/terabox/files/AiGeneratedDownload;"

@Suppress("unused")
val downloadAiFilesPatch: Patch = patch(
    name = "Download generated files",
    description = "Downloads files generated in TeraBox chat to the Downloads folder.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(teraboxDownloadAiFilesExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("downloadAiFiles", downloadAiFilesPatch)
        WebViewSetupFingerprint.match().method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/dubox/drive/business/widget/webview/BaseWebViewFragment;->mWebView:Lcom/dubox/drive/business/widget/webview/DuboxWebView;
                invoke-static { v0 }, $EXTENSION_CLASS->attach(Landroid/webkit/WebView;)V
            """,
        )
        WebPageFinishedFingerprint.match().method.addInstructions(
            0,
            "invoke-static { p1, p2 }, $EXTENSION_CLASS->onPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )
    }
}
