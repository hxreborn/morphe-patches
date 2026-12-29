/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.PatchDefinition
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private val LICENSE_FILES = mapOf(
    "hxreborn/license/LICENSE" to "HXREBORN_LICENSE.TXT",
    "hxreborn/license/NOTICE" to "HXREBORN_NOTICE.TXT",
    "hxreborn/license/Apache-2.0.txt" to "HXREBORN_APACHE-2.0.TXT",
)

internal val licenseFilesPatch = patch {
    execute {
        LICENSE_FILES.forEach { (bundled, target) ->
            openBundledResource(bundled).use { input -> resourceFile(target, false).outputStream().use(input::copyTo) }
        }
    }
}

internal fun moveLicenseFilesToMetaInf() {
    LICENSE_FILES.values.map { resourceFile(it, false) }.filter { it.exists() }.forEach { file ->
        file.copyTo(resourceFile("META-INF/${file.name}", false), overwrite = true)
        file.delete()
    }
}

internal fun PatchDefinition.extendWithLicensed(extension: String) {
    dependsOn(licenseFilesPatch)
    extendWith(extension)
}
