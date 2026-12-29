/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches

import java.io.File

internal val ADDRESOURCES = File("src/main/resources/addresources")

private val NAME_SEPARATORS = Regex("[^a-z0-9]+")

internal fun parseStrings(xml: String) =
    parseManifest(xml).elements("string").associate { it.getAttribute("name") to it.textContent }

internal fun patchStringName(prefix: String, patchName: String) =
    prefix + NAME_SEPARATORS.replace(patchName.lowercase(), "_").trim('_')
