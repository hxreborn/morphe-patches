/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MAIN_ACTION = "android.intent.action.MAIN"
private const val LAUNCHER_CATEGORY = "android.intent.category.LAUNCHER"

internal const val NO_TASK_AFFINITY = ""
internal const val MENU_STYLE = "hx_localsend_menu"
internal const val SHORTCUTS_RESOURCE = "hx_localsend_shortcuts"
internal const val DEFAULT_CATEGORY = "android.intent.category.DEFAULT"

internal fun Element.children(tag: String) =
    childNodes.asSequence().filterIsInstance<Element>().filter { it.tagName == tag }

internal fun Element.declares(tag: String, name: String) =
    children(tag).any { it.getAttribute("android:name") == name }

internal fun Document.application() = getElementsByTagName("application").item(0) as Element

internal fun Document.launcherActivity(): Element {
    val activities = getElementsByTagName("activity").asSequence().filterIsInstance<Element>()
    return activities.firstOrNull { activity ->
        activity.children("intent-filter").any {
            it.declares("action", MAIN_ACTION) && it.declares("category", LAUNCHER_CATEGORY)
        }
    } ?: throw PatchException("No launcher activity in AndroidManifest.xml")
}
