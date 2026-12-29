/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.localapi

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekLocalApiExtensionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.util.adoptChild
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val LOCAL_API_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/localapi/settings/LocalApiRow;"

private const val SERVICE_PACKAGE = "app.hxreborn.extension.deepseek.localapi.service"

private const val NOTIFICATION_ICON = "@drawable/hx_deepseek_ic_local_api"

private const val SPECIAL_USE_PROPERTY = "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"

private const val SPECIAL_USE_REASON = "Runs a local API server that the user turns on for other apps on this phone"

private val requiredPermissions = listOf(
    "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
    "android.permission.RECEIVE_BOOT_COMPLETED",
)

private fun Document.declareMissingPermissions() {
    val declared = getElementsByTagName("uses-permission").asSequence().filterIsInstance<Element>()
        .map { it.getAttribute("android:name") }.toSet()
    (requiredPermissions - declared).forEach { permission ->
        documentElement.adoptChild("uses-permission") { setAttribute("android:name", permission) }
    }
}

private fun Document.declareLocalApiComponents() {
    val application = getElementsByTagName("application").item(0) as Element
    application.adoptChild("service") {
        setAttribute("android:name", "$SERVICE_PACKAGE.LocalApiService")
        setAttribute("android:exported", "false")
        setAttribute("android:foregroundServiceType", "dataSync|specialUse")
        setAttribute("android:icon", NOTIFICATION_ICON)
        adoptChild("property") {
            setAttribute("android:name", SPECIAL_USE_PROPERTY)
            setAttribute("android:value", SPECIAL_USE_REASON)
        }
    }
    application.adoptChild("receiver") {
        setAttribute("android:name", "$SERVICE_PACKAGE.BootReceiver")
        setAttribute("android:enabled", "false")
        setAttribute("android:exported", "false")
        adoptChild("intent-filter") {
            adoptChild("action") { setAttribute("android:name", "android.intent.action.BOOT_COMPLETED") }
        }
    }
}

@Suppress("unused")
val localApiPatch: Patch = patch(
    name = "Local API",
    description = "Lets other apps on this phone use your DeepSeek account, at an address and with a key that work " +
        "like the OpenAI API. Turn it on in the patches menu. Only apps on this phone can reach it, and requests " +
        "count toward your account's limits.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    availability(requireStandardInstall)
    dependsOn(deepseekLocalApiExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("localApi", localApiPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addLocalApiRow", LOCAL_API_ROW_CLASS)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "openLocalApiPage", LOCAL_API_ROW_CLASS, "openPage")
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "applyLocalApiSettings", LOCAL_API_ROW_CLASS, "applySettings")
        connectLocalApiToApp()

        document("AndroidManifest.xml").use { manifest ->
            manifest.declareMissingPermissions()
            manifest.declareLocalApiComponents()
        }
    }
}
