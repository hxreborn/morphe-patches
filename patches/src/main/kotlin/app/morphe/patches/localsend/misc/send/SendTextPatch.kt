/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.send

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.DEFAULT_CATEGORY
import app.morphe.patches.localsend.misc.NO_TASK_AFFINITY
import app.morphe.patches.localsend.misc.SHORTCUTS_RESOURCE
import app.morphe.patches.localsend.misc.application
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.localsendSendTextExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.adoptChild
import org.w3c.dom.Document

private const val SEND_PACKAGE = "app.hxreborn.extension.localsend.send"
private const val PROCESS_TEXT_ACTION = "android.intent.action.PROCESS_TEXT"
private const val TEXT_MIME_TYPE = "text/plain"
private const val NO_DISPLAY_THEME = "@android:style/Theme.NoDisplay"

private fun Document.declareClipboardShortcut(packageName: String) {
    documentElement.adoptChild("shortcut") {
        setAttribute("android:shortcutId", "send_clipboard")
        setAttribute("android:enabled", "true")
        setAttribute("android:shortcutShortLabel", "@string/hx_localsend_send_clipboard")
        adoptChild("intent") {
            setAttribute("android:action", "android.intent.action.VIEW")
            setAttribute("android:targetPackage", packageName)
            setAttribute("android:targetClass", "$SEND_PACKAGE.SendClipboardActivity")
        }
    }
}

private fun Document.declareSendComponents() {
    val application = application()
    application.adoptChild("activity") {
        setAttribute("android:name", "$SEND_PACKAGE.SendTextActivity")
        setAttribute("android:exported", "true")
        setAttribute("android:label", "@string/hx_localsend_send_text")
        setAttribute("android:theme", NO_DISPLAY_THEME)
        setAttribute("android:excludeFromRecents", "true")
        setAttribute("android:noHistory", "true")
        adoptChild("intent-filter") {
            adoptChild("action") { setAttribute("android:name", PROCESS_TEXT_ACTION) }
            adoptChild("category") { setAttribute("android:name", DEFAULT_CATEGORY) }
            adoptChild("data") { setAttribute("android:mimeType", TEXT_MIME_TYPE) }
        }
    }
    application.adoptChild("activity") {
        setAttribute("android:name", "$SEND_PACKAGE.SendClipboardActivity")
        setAttribute("android:exported", "false")
        setAttribute("android:taskAffinity", NO_TASK_AFFINITY)
        setAttribute("android:theme", TRANSLUCENT_THEME)
        setAttribute("android:excludeFromRecents", "true")
        setAttribute("android:noHistory", "true")
    }
}

@Suppress("unused")
val sendTextPatch: Patch = patch(
    name = "Share text and clipboard",
    description = "Adds Send with LocalSend to the text selection menu and Send clipboard to the app icon menu. " +
        "Both open LocalSend with the text ready to send.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    availability(requireStandardInstall)
    dependsOn(localsendSendTextExtensionPatch, addResourcesPatch, patchesSettingsPatch)

    execute {
        addAppResources("localsend")
        markPatchApplied("sendTextAndClipboard", sendTextPatch)
        document("res/xml/$SHORTCUTS_RESOURCE.xml").use {
            it.declareClipboardShortcut(checkNotNull(AppCompatibilities.LOCALSEND.packageName))
        }
        document("AndroidManifest.xml").use { it.declareSendComponents() }
    }
}
