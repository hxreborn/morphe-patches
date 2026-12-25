/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.manifest

import app.morphe.util.adoptChild
import app.morphe.util.asSequence
import app.morphe.util.insertFirst
import org.w3c.dom.Document
import org.w3c.dom.Element

internal fun Document.queryPackage(packageName: String) {
    val isQueried = getElementsByTagName("queries").asSequence()
        .flatMap { (it as Element).getElementsByTagName("package").asSequence() }
        .any { (it as Element).getAttribute("android:name") == packageName }
    if (isQueried) return
    documentElement.insertFirst(
        createElement("queries").apply {
            adoptChild("package") { setAttribute("android:name", packageName) }
        },
    )
}
