/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.backup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.berealHostedComponents
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hostedcomponents.workManagerReceiverHost
import app.morphe.util.asSequence
import org.w3c.dom.Element
import app.morphe.patches.shared.misc.extension.berealSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}backup/MemoriesBackup;"
private const val API_CLASS = "${BEREAL_EXTENSION_PACKAGE}backup/BeRealApi;"

private const val SERVICE_CLASS = "app.hxreborn.extension.bereal.backup.BackupService"
private const val CANCEL_RECEIVER_CLASS = "app.hxreborn.extension.bereal.backup.BackupCancelReceiver"

private val backupPermissions = listOf(
    "android.permission.FOREGROUND_SERVICE",
    "android.permission.FOREGROUND_SERVICE_DATA_SYNC",
    "android.permission.POST_NOTIFICATIONS",
)

private val addBackupServicePatch = patch {
    dependsOn(berealSettingsExtensionPatch, morpheLibraryCoreExtensionPatch)
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val declared = manifest.childNodes.asSequence().filterIsInstance<Element>()
                .filter { it.tagName == "uses-permission" }
                .map { it.getAttribute("android:name") }
                .toSet()
            backupPermissions.filter { it !in declared }.forEach { permission ->
                manifest.appendChild(
                    document.createElement("uses-permission").apply {
                        setAttribute("android:name", permission)
                    },
                )
            }

            (document.getElementsByTagName("application").item(0) as Element).appendChild(
                document.createElement("service").apply {
                    setAttribute("android:name", SERVICE_CLASS)
                    setAttribute("android:exported", "false")
                    setAttribute("android:foregroundServiceType", "dataSync")
                },
            )
        }
    }
}

@Suppress("unused")
val backupMemoriesPatch: Patch = patch(
    name = "Back up memories",
    description = "Adds Back up memories to hxreborn patches. Saves every memory as separate back and front " +
        "photos with the time, place and caption, plus the BTS video. Writes JSON sidecars with location, friends' " +
        "usernames and comments to Download/BeReal unless a folder is picked. " +
        "On a mount install, keep BeReal open until it finishes.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch, addBackupServicePatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, backupMemoriesPatch)
        berealHostedComponents.host(CANCEL_RECEIVER_CLASS, workManagerReceiverHost)

        RetrofitCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $API_CLASS->onCreate(Ljava/lang/Object;Ljava/lang/Class;)V",
        )
    }
}
