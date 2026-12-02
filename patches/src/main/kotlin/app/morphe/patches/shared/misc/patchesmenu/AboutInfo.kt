/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.util.StringUtils.escapeString

private const val ABOUT_INFO_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/about/AboutInfo;"
private const val SUPPORTED = "SUPPORTED"
private const val EXPERIMENTAL = "EXPERIMENTAL"
private const val NOT_SUPPORTED = "NOT_SUPPORTED"
private const val LINE_SEPARATOR = "\n"
private const val FIELD_SEPARATOR = "\t"
internal const val PATCHES_MENU_SCOPE = "Patches menu"

internal fun supportStateOf(versionName: String, targets: List<AppTarget>): String {
    val target = targets.firstOrNull { it.version == versionName } ?: return NOT_SUPPORTED
    return if (target.isExperimental) EXPERIMENTAL else SUPPORTED
}

internal fun newestSupportedVersion(targets: List<AppTarget>): String =
    targets.filter { !it.isExperimental && it.version != null }.maxOrNull()?.version.orEmpty()

private val SEPARATORS = Regex("[\t\r\n]+")

private fun String.withoutSeparators() = replace(SEPARATORS, " ")

internal fun encodeCatalog(entries: List<Pair<String, String>>): String =
    entries.sortedBy { it.first }.joinToString(LINE_SEPARATOR) { (name, description) ->
        "${name.withoutSeparators()}$FIELD_SEPARATOR${description.withoutSeparators()}"
    }

internal fun familyPatchNames(patchNames: List<String>): List<String> =
    (patchNames + PATCHES_MENU_SCOPE).distinct().sorted()

internal fun encodeScopes(scopes: List<String>): String =
    scopes.map { it.withoutSeparators() }.filter { it.isNotBlank() }.joinToString(LINE_SEPARATOR)

internal fun fillAboutInfo(
    compatibility: Compatibility,
    patches: List<Patch>,
    scopes: List<String>,
    families: List<String>,
    updateCheckEnabled: Boolean = true,
) {
    val name = compatibility.name.orEmpty()
    val entries = patches.mapNotNull { patch -> patch.name?.let { it to (patch.description ?: "") } }
    val methods = mutableClassDefBy(ABOUT_INFO_CLASS).methods

    fun fill(method: String, value: String) = methods.single { it.name == method }.returnEarly(escapeString(value))

    fill("appName", name)
    fill("supportState", supportStateOf(packageMetadata.versionName, compatibility.targets))
    fill("targetVersion", newestSupportedVersion(compatibility.targets))
    fill("catalog", encodeCatalog(entries))
    fill("changelogScopes", encodeScopes(scopes))
    fill("familyScopes", encodeScopes(families))
    fill("familyPatchNames", encodeScopes(familyPatchNames(entries.map { it.first })))
    methods.single { it.name == "updateCheckEnabled" }.returnEarly(updateCheckEnabled)
}
