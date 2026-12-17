/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.launchericon

import app.morphe.patcher.patch.PatchException
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val NAME = "android:name"
private const val MAIN_ACTION = "android.intent.action.MAIN"
private const val LAUNCHER_CATEGORY = "android.intent.category.LAUNCHER"
private const val SHORTCUTS_META_DATA = "android.app.shortcuts"
private const val HOST_ICON = "@mipmap/ic_launcher"
private const val HOST_ROUND_ICON = "@mipmap/ic_launcher_round"
private const val HOST_LABEL = "@string/app_name"

internal class LauncherIconAlias(val name: String, val icon: String, val roundIcon: String, val enabled: Boolean)

internal val launcherIconAliases = listOf(
    LauncherIconAlias("com.deepseek.chat.HxIconDefault", HOST_ICON, HOST_ROUND_ICON, enabled = true),
    LauncherIconAlias(
        "com.deepseek.chat.HxIconBlue",
        "@mipmap/hx_deepseek_ic_launcher_blue",
        "@mipmap/hx_deepseek_ic_launcher_blue",
        enabled = false,
    ),
    LauncherIconAlias(
        "com.deepseek.chat.HxIconDark",
        "@mipmap/hx_deepseek_ic_launcher_dark",
        "@mipmap/hx_deepseek_ic_launcher_dark",
        enabled = false,
    ),
    LauncherIconAlias(
        "com.deepseek.chat.HxIconBlack",
        "@mipmap/hx_deepseek_ic_launcher_black",
        "@mipmap/hx_deepseek_ic_launcher_black",
        enabled = false,
    ),
)

private fun Element.children(tag: String) =
    childNodes.asSequence().filterIsInstance<Element>().filter { it.tagName == tag }

private fun Element.declares(tag: String, name: String) = children(tag).any { it.getAttribute(NAME) == name }

private fun Element.isLauncherFilter() = declares("action", MAIN_ACTION) && declares("category", LAUNCHER_CATEGORY)

internal fun moveLauncherEntryToAliases(manifest: Document) {
    val owners = listOf("activity", "activity-alias")
        .flatMap { tag -> manifest.getElementsByTagName(tag).asSequence().filterIsInstance<Element>().toList() }
        .flatMap { component -> component.children("intent-filter").filter { it.isLauncherFilter() }.map { component to it } }
    if (owners.size != 1) {
        throw PatchException("Found ${owners.size} launcher intent filters, expected 1")
    }
    val (target, filter) = owners.single()
    if (target.tagName != "activity") {
        throw PatchException("The launcher intent filter belongs to <${target.tagName}>, expected <activity>")
    }
    val targetName = target.getAttribute(NAME)
    if (targetName.isEmpty()) throw PatchException("The launcher activity has no android:name")

    val shortcuts = target.children("meta-data").filter { it.getAttribute(NAME) == SHORTCUTS_META_DATA }.toList()
    target.removeChild(filter)

    val anchor = target.nextSibling
    launcherIconAliases.forEach { alias ->
        target.parentNode.insertBefore(alias.toElement(manifest, targetName, filter, shortcuts), anchor)
    }
}

private fun LauncherIconAlias.toElement(
    manifest: Document,
    targetName: String,
    launcherFilter: Element,
    shortcuts: List<Element>,
) = manifest.createElement("activity-alias").also { element ->
    mapOf(
        "name" to name,
        "targetActivity" to targetName,
        "enabled" to enabled.toString(),
        "exported" to "true",
        "label" to HOST_LABEL,
        "icon" to icon,
        "roundIcon" to roundIcon,
    ).forEach { (attribute, value) -> element.setAttributeNS(ANDROID_NAMESPACE, "android:$attribute", value) }
    element.appendChild(launcherFilter.cloneNode(true))
    shortcuts.forEach { element.appendChild(it.cloneNode(true)) }
}
