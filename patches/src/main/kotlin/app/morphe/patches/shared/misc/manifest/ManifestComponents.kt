/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.manifest

import app.morphe.util.asSequence
import app.morphe.util.childElementsSequence
import app.morphe.util.removeFromParent
import org.w3c.dom.Document
import org.w3c.dom.Element

private val permissionTags = setOf("uses-permission", "uses-permission-sdk-23")
private val componentTags = setOf("activity", "activity-alias", "service", "receiver", "provider")

internal fun Document.addPrivateActivity(name: String, theme: String? = null, excludeFromRecents: Boolean = false) {
    val activity = createElement("activity")
    activity.setAttribute("android:name", name)
    activity.setAttribute("android:exported", "false")
    if (excludeFromRecents) activity.setAttribute("android:excludeFromRecents", "true")
    theme?.let { activity.setAttribute("android:theme", it) }
    getElementsByTagName("application").item(0).appendChild(activity)
}

internal fun Document.disableApplicationComponents(names: Set<String>) {
    val application = getElementsByTagName("application").item(0) as Element
    application.childElementsSequence()
        .filter { it.tagName in componentTags && it.getAttribute("android:name") in names }
        .forEach { it.setAttribute("android:enabled", "false") }
}

internal fun Document.removeMetaData(names: Set<String>) {
    getElementsByTagName("meta-data").asSequence().filterIsInstance<Element>()
        .filter { it.getAttribute("android:name") in names }
        .toList()
        .forEach { it.removeFromParent() }
}

internal fun Document.removeUsesPermissions(names: Set<String>) {
    documentElement.childElementsSequence()
        .filter { it.tagName in permissionTags && it.getAttribute("android:name") in names }
        .toList()
        .forEach { it.removeFromParent() }
}
