/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.util.StringUtils.escapeString

private const val ABOUT_INFO_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/about/AboutInfo;"
private const val SETTINGS_ACTIVITY_BASE_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/PatchesSettingsActivityBase;"
private const val MENU_ABOUT_HOST_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/about/MenuAboutHost;"
private const val ABOUT_ROWS_STUB = "addAboutRows"
private const val BUNDLE_VERSION_RESOURCE = "/bundle-version.txt"
private const val PATCH_CATALOG_RESOURCE = "/patch-catalog.tsv"
private const val CATALOG_FIELDS = 3
internal const val SHARED_SCOPE = "Shared"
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

private object AboutInfoResources

private val bundleVersion: String by lazy {
    AboutInfoResources::class.java.getResourceAsStream(BUNDLE_VERSION_RESOURCE)?.bufferedReader()?.use {
        it.readText().trim()
    } ?: throw PatchException("Patch bundle version resource $BUNDLE_VERSION_RESOURCE is unavailable")
}

internal fun patchesBundleVersion(): String = bundleVersion

private val patchCatalogLines: List<String> by lazy {
    AboutInfoResources::class.java.getResourceAsStream(PATCH_CATALOG_RESOURCE)?.bufferedReader()?.use {
        it.readLines()
    } ?: throw PatchException("Patch catalog resource $PATCH_CATALOG_RESOURCE is unavailable")
}

internal fun parseCatalog(lines: List<String>, packageName: String): List<Pair<String, String>> =
    lines.mapNotNull { line ->
        val fields = line.split(FIELD_SEPARATOR, limit = CATALOG_FIELDS)
        if (fields.size < 2 || fields[0] != packageName || fields[1].isBlank()) return@mapNotNull null
        fields[1] to fields.getOrElse(2) { "" }
    }.distinctBy { it.first }

internal fun patchCatalog(packageName: String) = parseCatalog(patchCatalogLines, packageName)

internal fun changelogScopes(compatibility: Compatibility) = listOfNotNull(compatibility.name)

internal fun familyScopes(family: String?) = listOfNotNull(SHARED_SCOPE, family)

internal fun fillAboutInfo(
    compatibility: Compatibility,
    family: String? = null,
    updateCheckEnabled: Boolean = true,
) {
    val name = compatibility.name.orEmpty()
    val packageName = compatibility.packageName
        ?: throw PatchException("Compatibility $name has no package name for its patch catalog")
    val entries = patchCatalog(packageName)
    val methods = mutableClassDefBy(ABOUT_INFO_CLASS).methods

    fun fill(method: String, value: String) = methods.single { it.name == method }.returnEarly(escapeString(value))

    fill("appName", name)
    fill("bundleVersion", patchesBundleVersion())
    fill("supportState", supportStateOf(packageMetadata.versionName, compatibility.targets))
    fill("targetVersion", newestSupportedVersion(compatibility.targets))
    fill("catalog", encodeCatalog(entries))
    fill("changelogScopes", encodeScopes(changelogScopes(compatibility)))
    fill("familyScopes", encodeScopes(familyScopes(family)))
    fill("familyPatchNames", encodeScopes(familyPatchNames(entries.map { it.first })))
    methods.single { it.name == "updateCheckEnabled" }.returnEarly(updateCheckEnabled)
}

internal fun addAboutRow(
    compatibility: Compatibility,
    family: String? = null,
    updateCheckEnabled: Boolean = true,
    stubClass: String = SETTINGS_ACTIVITY_BASE_CLASS,
    hostClass: String = MENU_ABOUT_HOST_CLASS,
) {
    forwardStub(stubClass, ABOUT_ROWS_STUB, hostClass)
    fillAboutInfo(compatibility, family, updateCheckEnabled)
}
