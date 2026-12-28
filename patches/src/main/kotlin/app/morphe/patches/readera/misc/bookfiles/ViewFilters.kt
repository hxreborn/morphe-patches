/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.bookfiles

import app.morphe.patcher.patch.PatchException
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val READ_ACTIVITY = "org.readera.read.ReadActivity"
private const val BOOKS_ENTRY = "org.readera.read.OpenBooks"
private const val ALL_FILES_ENTRY = "org.readera.read.OpenAllFiles"
private const val VIEW_ACTION = "android.intent.action.VIEW"
private const val ANY_TYPE = "*/*"
private const val MIME_TYPE = "android:mimeType"
private const val PATH_PATTERN = "android:pathPattern"
private const val ZIP_ENDING = ".zip"
private const val ZIPPED_BOOK_ENDING = ".fb2.zip"
private const val RAR_ENDING = ".rar"
private val genericTypes = setOf("application/octet-stream", "application/zip", "application/x-rar-compressed")
private val fileEnding = Regex("""\.\w+$""")

private fun Element.children(tag: String) =
    childNodes.asSequence().filterIsInstance<Element>().filter { it.tagName == tag }

private fun Element.dataValues(attribute: String) =
    children("data").map { it.getAttribute(attribute) }.filter { it.isNotEmpty() }

private fun List<Element>.pathEntries(ending: String) =
    flatMap { it.children("data") }.filter { it.getAttribute(PATH_PATTERN).endsWith(ending) }

private fun Element.addEntry(name: String, enabled: Boolean, filters: List<Element>) {
    val entry = ownerDocument.createElement("activity-alias")
    mapOf(
        "name" to name,
        "targetActivity" to READ_ACTIVITY,
        "enabled" to enabled.toString(),
        "exported" to "true",
    ).forEach { (attribute, value) -> entry.setAttribute("android:$attribute", value) }
    filters.forEach(entry::appendChild)
    parentNode.insertBefore(entry, nextSibling)
}

internal fun Document.addOpenWithEntries() {
    val readActivity = getElementsByTagName("activity").asSequence().filterIsInstance<Element>()
        .singleOrNull { it.getAttribute("android:name") == READ_ACTIVITY }
        ?: throw PatchException("No $READ_ACTIVITY in AndroidManifest.xml")
    val viewFilters = readActivity.children("intent-filter")
        .filter { filter -> filter.children("action").any { it.getAttribute("android:name") == VIEW_ACTION } }
        .filter { it.dataValues(MIME_TYPE).any() }
        .toList()
    val stockFilters = viewFilters.map { it.cloneNode(true) as Element }

    val anyTypeFilters = viewFilters.filter { ANY_TYPE in it.dataValues(MIME_TYPE) }
    val catchAllFilters = anyTypeFilters
        .filter { filter -> filter.dataValues(PATH_PATTERN).none(fileEnding::containsMatchIn) }
    if (catchAllFilters.isEmpty()) throw PatchException("No filter of $READ_ACTIVITY accepts every file")

    val genericTypeEntries = viewFilters.flatMap { it.children("data") }
        .filter { it.getAttribute(MIME_TYPE) in genericTypes }
    if (genericTypeEntries.isEmpty()) throw PatchException("No filter of $READ_ACTIVITY names a generic file type")

    val zipEntries = anyTypeFilters.pathEntries(ZIP_ENDING)
    if (zipEntries.isEmpty()) throw PatchException("No filter of $READ_ACTIVITY names $ZIP_ENDING files")
    zipEntries.forEach {
        it.setAttribute(PATH_PATTERN, it.getAttribute(PATH_PATTERN).removeSuffix(ZIP_ENDING) + ZIPPED_BOOK_ENDING)
    }

    (catchAllFilters + genericTypeEntries + anyTypeFilters.pathEntries(RAR_ENDING))
        .forEach { it.parentNode.removeChild(it) }

    readActivity.addEntry(ALL_FILES_ENTRY, enabled = false, stockFilters)
    readActivity.addEntry(BOOKS_ENTRY, enabled = true, viewFilters - catchAllFilters.toSet())
}
