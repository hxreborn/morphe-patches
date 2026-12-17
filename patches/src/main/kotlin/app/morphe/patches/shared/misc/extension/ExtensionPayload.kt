/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import java.io.InputStream

internal fun extensionPayload(group: String, vararg dependencies: Patch): Patch = patch {
    dependsOn(*dependencies)
    extendWith("extensions/hxreborn/$group.mpe")
}

private object BundledResources

internal fun openBundledResource(resource: String): InputStream =
    BundledResources::class.java.classLoader.getResourceAsStream(resource)
        ?: throw PatchException("$resource is missing from the patch bundle")
