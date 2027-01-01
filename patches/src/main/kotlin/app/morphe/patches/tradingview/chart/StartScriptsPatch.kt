/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.chart

import app.morphe.patcher.Match
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val CHART_REFRESH_CLASS = "Lapp/hxreborn/extension/tradingview/chart/ChartRefresh;"
private const val WEBVIEW_COMPAT = "Landroidx/webkit/WebViewCompat;"
private const val WEBVIEW_COMPAT_ADD_SCRIPT = "$WEBVIEW_COMPAT->addDocumentStartJavaScript(" +
    "Landroid/webkit/WebView;Ljava/lang/String;Ljava/util/Set;)Landroidx/webkit/ScriptHandler;"

internal val startScriptsPatch = patch {
    dependsOn(patchesSettingsPatch)

    execute {
        val (isFeatureSupported) = StartScriptSupportFingerprint.match().matchedReferences()
        mutableClassDefBy(CHART_REFRESH_CLASS).apply {
            replaceStub(
                "supportsStartScripts",
                1,
                """
                    const-string v0, "DOCUMENT_START_SCRIPT"
                    invoke-static { v0 }, $isFeatureSupported
                    move-result v0
                    return v0
                """,
            )
            replaceStub("addStartScript", 5, addStartScriptSmali())
        }
    }
}

private fun addStartScriptSmali(): String {
    if (classDefByOrNull(WEBVIEW_COMPAT) != null) {
        return """
            invoke-static { p0, p1, p2 }, $WEBVIEW_COMPAT_ADD_SCRIPT
            return-void
        """
    }
    val (getProvider, boundaryField, addScript) = InlinedStartScriptFingerprint.match().matchedReferences()
    return """
        invoke-static { p0 }, $getProvider
        move-result-object v0
        iget-object v0, v0, $boundaryField
        const/4 v1, 0x0
        new-array v1, v1, [Ljava/lang/String;
        invoke-interface { p2, v1 }, Ljava/util/Set;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;
        move-result-object v1
        check-cast v1, [Ljava/lang/String;
        invoke-interface { v0, p1, v1 }, $addScript
        return-void
    """
}

private fun Match.matchedReferences() =
    instructionMatches.map { (it.instruction as ReferenceInstruction).reference }
