/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.launchericon

import app.morphe.patcher.patch.PatchException
import app.morphe.util.asSequence
import app.morphe.util.childElementsSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val NAME = "android:name"
private const val HOST_ENTRY = "ch.protonmail.android.RoutingActivity"
private const val LAUNCHER_CATEGORY = "android.intent.category.LAUNCHER"
private const val PACKAGE_REPLACED_ACTION = "android.intent.action.MY_PACKAGE_REPLACED"
private const val RECEIVER_CLASS = "app.hxreborn.extension.protonmail.launchericon.LauncherIconReceiver"

internal const val DEFAULT_ALIAS = "ch.protonmail.android.HxIconDefault"

internal val recoloredIconAliases = mapOf(
    "ch.protonmail.android.HxIconDark" to "@mipmap/hx_protonmail_ic_launcher_dark",
    "ch.protonmail.android.HxIconPurple" to "@mipmap/hx_protonmail_ic_launcher_purple",
    "ch.protonmail.android.HxIconBlack" to "@mipmap/hx_protonmail_ic_launcher_black",
)

private fun Element.intentFilters() =
    childElementsSequence().filter { it.tagName == "intent-filter" }.toList()

private fun Element.isLauncherFilter() =
    getElementsByTagName("category").asSequence().filterIsInstance<Element>()
        .any { it.getAttribute(NAME) == LAUNCHER_CATEGORY }

internal fun moveLauncherFilterToIconAliases(manifest: Document) {
    val hostEntry = manifest.getElementsByTagName("activity-alias").asSequence().filterIsInstance<Element>()
        .singleOrNull { it.getAttribute(NAME) == HOST_ENTRY }
        ?: throw PatchException("The manifest has no single $HOST_ENTRY alias")
    val launcherFilters = hostEntry.intentFilters().filter { it.isLauncherFilter() }
    if (launcherFilters.size != 1) {
        throw PatchException("$HOST_ENTRY has ${launcherFilters.size} launcher intent filters, expected 1")
    }

    val template = hostEntry.cloneNode(true) as Element
    template.intentFilters().filterNot { it.isLauncherFilter() }.forEach { template.removeChild(it) }
    hostEntry.removeChild(launcherFilters.single())

    fun addAlias(name: String, enabled: Boolean, icon: String?) {
        val alias = template.cloneNode(true) as Element
        alias.setAttribute(NAME, name)
        alias.setAttribute("android:enabled", enabled.toString())
        icon?.let { alias.setAttribute("android:icon", it) }
        hostEntry.parentNode.appendChild(alias)
    }

    addAlias(DEFAULT_ALIAS, enabled = true, icon = null)
    recoloredIconAliases.forEach { (name, icon) -> addAlias(name, enabled = false, icon = icon) }
}

internal fun addPackageReplacedReceiver(manifest: Document) {
    val action = manifest.createElement("action").apply { setAttribute(NAME, PACKAGE_REPLACED_ACTION) }
    val filter = manifest.createElement("intent-filter").apply { appendChild(action) }
    val receiver = manifest.createElement("receiver").apply {
        setAttribute(NAME, RECEIVER_CLASS)
        setAttribute("android:exported", "false")
        appendChild(filter)
    }
    manifest.getElementsByTagName("application").item(0).appendChild(receiver)
}
