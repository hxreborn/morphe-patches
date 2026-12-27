/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.util.asSequence
import org.w3c.dom.Element

private const val PATCH_STRING_PREFIX = "hx_"

internal fun stringNamesByEnglishText(): Map<String, List<String>> =
    document("res/values/strings.xml").use { document ->
        document.getElementsByTagName("string").asSequence().map { it as Element }
            .filterNot { it.getAttribute("name").startsWith(PATCH_STRING_PREFIX) }
            .groupBy({ it.textContent }, { it.getAttribute("name") })
    }

internal fun stringNameByEnglishText(text: String): String =
    stringNamesByEnglishText()[text]?.singleOrNull()
        ?: throw PatchException("Expected one \"$text\" string in res/values/strings.xml")

internal fun stringResourceId(text: String): Long =
    resourceId(ResourceType.STRING, stringNameByEnglishText(text))
