/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.showly.misc.backup

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.showlyBackupExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val TRAKT_CLIENT_CLASS = "Lapp/hxreborn/extension/showly/backup/TraktClient;"
private const val DIALOGS_CLASS = "Lapp/hxreborn/extension/showly/backup/BackupDialogs;"
private const val IMPORT_ROW = "app.hxreborn.extension.showly.backup.ImportRow"
private const val EXPORT_ROW = "app.hxreborn.extension.showly.backup.ExportRow"
private const val SETTINGS_LAYOUT = "res/layout/fragment_settings_misc.xml"
private const val NEXT_CATEGORY_ID = "@id/settingsCategoryMisc"

@Suppress("unused")
val backupAndRestorePatch = patch(
    name = "Backup and restore",
    description = "Adds Export backup and Import backup to Settings. The file holds shows, movies, watched episodes, " +
        "lists, ratings and settings, without the Trakt sign-in. Showly from Google Play and IzzyOnDroid can read " +
        "it, and you can import their backups here.",
) {
    compatibleWith(AppCompatibilities.SHOWLY_OSS)
    dependsOn(showlyBackupExtensionPatch)

    execute {
        val clientId = TraktHeadersFingerprint.instructionMatches.single { it.filter === traktClientId }
            .instruction.getReference<StringReference>()!!.string
        mutableClassDefBy(TRAKT_CLIENT_CLASS).methods.single { it.name == "clientId" }
            .returnEarly(clientId)
        mutableClassDefBy(DIALOGS_CLASS).apply {
            replaceResourceIdStubs(ResourceType.STYLE, mapOf("dialogStyle" to "AlertDialog"))
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("dialogBackground" to "bg_dialog"))
            replaceResourceIdStubs(
                ResourceType.COLOR,
                mapOf("accentColor" to "colorAccent", "cancelColor" to "colorGrayLight"),
            )
        }

        document(SETTINGS_LAYOUT).use { layout ->
            val nextCategory = layout.getElementsByTagName("TextView")
                .findElementByAttributeValueOrThrow("android:id", NEXT_CATEGORY_ID)
            listOf(
                layout.textView("Category", "Backup & Restore"),
                layout.row(
                    IMPORT_ROW,
                    "Import backup",
                    "Add or restore titles and progress from a file exported by any Showly version.",
                ),
                layout.row(
                    EXPORT_ROW,
                    "Export backup",
                    "Save your shows, movies, progress, lists, ratings and settings to a file.",
                ),
            ).forEach { nextCategory.parentNode.insertBefore(it, nextCategory) }
        }
    }
}

private fun Document.row(viewClass: String, title: String, summary: String): Element {
    val row = createElement(viewClass)
    row.setAttribute("android:layout_width", "match_parent")
    row.setAttribute("style", "@style/Settings.ItemLayout")
    row.appendChild(textView("Title", title))
    row.appendChild(textView("Summary", summary))
    return row
}

private fun Document.textView(style: String, text: String): Element {
    val view = createElement("TextView")
    view.setAttribute("style", "@style/Settings.$style")
    view.setAttribute("android:text", text)
    return view
}
