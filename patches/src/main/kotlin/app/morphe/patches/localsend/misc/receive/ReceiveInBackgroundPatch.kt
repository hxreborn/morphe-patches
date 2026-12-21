/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.receive

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.NO_TASK_AFFINITY
import app.morphe.patches.localsend.misc.SHORTCUTS_RESOURCE
import app.morphe.patches.localsend.misc.application
import app.morphe.patches.localsend.misc.children
import app.morphe.patches.localsend.misc.launcherActivity
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.localsendReceiveExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.util.adoptChild
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Document

private const val RECEIVE_PACKAGE = "app.hxreborn.extension.localsend.receive"
private const val BACKGROUND_HOLD = "Lapp/hxreborn/extension/localsend/receive/BackgroundHold;"
private const val HOLD_IN_BACKGROUND = "$BACKGROUND_HOLD->holdInBackground(Landroid/app/Activity;)Z"
private const val QUICK_SETTINGS_ACTION = "android.service.quicksettings.action.QS_TILE"
private const val BIND_TILE_PERMISSION = "android.permission.BIND_QUICK_SETTINGS_TILE"
private const val DATA_SYNC_PERMISSION = "android.permission.FOREGROUND_SERVICE_DATA_SYNC"
private const val FOREGROUND_SERVICE_PERMISSION = "android.permission.FOREGROUND_SERVICE"
private const val NOTIFICATIONS_PERMISSION = "android.permission.POST_NOTIFICATIONS"
private const val USE_EXACT_ALARM_PERMISSION = "android.permission.USE_EXACT_ALARM"
private const val SCHEDULE_EXACT_ALARM_PERMISSION = "android.permission.SCHEDULE_EXACT_ALARM"
private const val LAST_SCHEDULE_EXACT_ALARM_SDK = "32"
private const val TILE_ICON = "@drawable/hx_localsend_ic_tile"
private const val TILE_LABEL = "@string/hx_localsend_receive_tile"

private fun Document.declareReceiveShortcut(packageName: String) {
    documentElement.adoptChild("shortcut") {
        setAttribute("android:shortcutId", "receive_with_screen_off")
        setAttribute("android:enabled", "true")
        setAttribute("android:shortcutShortLabel", "@string/hx_localsend_receive_shortcut")
        adoptChild("intent") {
            setAttribute("android:action", "android.intent.action.VIEW")
            setAttribute("android:targetPackage", packageName)
            setAttribute("android:targetClass", "$RECEIVE_PACKAGE.ReceiveLauncherActivity")
        }
    }
}

private fun Document.declareReceiveComponents() {
    val application = application()
    val packageName = documentElement.getAttribute("package")
    val declared = documentElement.children("uses-permission").map { it.getAttribute("android:name") }.toSet()
    listOf(FOREGROUND_SERVICE_PERMISSION, DATA_SYNC_PERMISSION, NOTIFICATIONS_PERMISSION)
        .filter { it !in declared }
        .forEach { permission -> documentElement.adoptChild("uses-permission") { setAttribute("android:name", permission) } }
    documentElement.adoptChild("uses-permission") { setAttribute("android:name", USE_EXACT_ALARM_PERMISSION) }
    documentElement.adoptChild("uses-permission") {
        setAttribute("android:name", SCHEDULE_EXACT_ALARM_PERMISSION)
        setAttribute("android:maxSdkVersion", LAST_SCHEDULE_EXACT_ALARM_SDK)
    }
    application.adoptChild("service") {
        setAttribute("android:name", "$RECEIVE_PACKAGE.ReceiveService")
        setAttribute("android:exported", "false")
        setAttribute("android:foregroundServiceType", "dataSync")
        setAttribute("android:icon", TILE_ICON)
    }
    application.adoptChild("service") {
        setAttribute("android:name", "$RECEIVE_PACKAGE.ReceiveTileService")
        setAttribute("android:exported", "true")
        setAttribute("android:permission", BIND_TILE_PERMISSION)
        setAttribute("android:label", TILE_LABEL)
        setAttribute("android:icon", TILE_ICON)
        adoptChild("intent-filter") { adoptChild("action") { setAttribute("android:name", QUICK_SETTINGS_ACTION) } }
    }
    application.adoptChild("provider") {
        setAttribute("android:name", "$RECEIVE_PACKAGE.HostPresence")
        setAttribute("android:authorities", "$packageName.hx.localsend.presence")
        setAttribute("android:exported", "false")
    }
    application.adoptChild("activity") {
        setAttribute("android:name", "$RECEIVE_PACKAGE.ReceiveLauncherActivity")
        setAttribute("android:exported", "false")
        setAttribute("android:taskAffinity", NO_TASK_AFFINITY)
        setAttribute("android:theme", TRANSLUCENT_THEME)
        setAttribute("android:excludeFromRecents", "true")
        setAttribute("android:noHistory", "true")
    }
}

private fun holdTaskInBackgroundOnFinish(hostActivityName: String) {
    val host = mutableClassDefBy("L${hostActivityName.replace('.', '/')};")
    if (host.methods.any { it.name == "finish" && it.parameterTypes.isEmpty() }) {
        throw PatchException("${host.type} already overrides finish()")
    }
    host.addMethod(
        "finish",
        emptyList(),
        "V",
        AccessFlags.PUBLIC.value,
        2,
        """
            invoke-static { p0 }, $HOLD_IN_BACKGROUND
            move-result v0
            if-nez v0, :held
            invoke-super { p0 }, ${host.superclass}->finish()V
            :held
            return-void
        """,
    )
}

@Suppress("unused")
val receiveInBackgroundPatch: Patch = patch(
    name = "Receive with screen off",
    description = "Adds a quick settings tile and an app icon shortcut that keep LocalSend receiving files with " +
        "the screen off for a set time. A running session shows a notification with its stop time and IP " +
        "address plus Stop now and Add 10 min.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    availability(requireStandardInstall)
    dependsOn(localsendReceiveExtensionPatch, addResourcesPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("receiveInBackground", receiveInBackgroundPatch)
        addAppResources("localsend")
        document("res/xml/$SHORTCUTS_RESOURCE.xml").use {
            it.declareReceiveShortcut(checkNotNull(AppCompatibilities.LOCALSEND.packageName))
        }
        val hostActivityName = document("AndroidManifest.xml").use { manifest ->
            manifest.declareReceiveComponents()
            manifest.launcherActivity().getAttribute("android:name")
        }
        holdTaskInBackgroundOnFinish(hostActivityName)
    }
}
