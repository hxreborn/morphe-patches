/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.logging

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.manifest.disableApplicationComponents

private val loggingComponents = setOf(
    "com.alipay.tianyan.mobilesdk.TianyanLoggingService",
    "com.alipay.mobile.common.logging.process.LogServiceInToolsProcess",
    "com.alipay.mobile.common.logging.process.LogServiceInPushProcess",
)

@Suppress("unused")
val disableBackgroundLoggingPatch: Patch = patch(
    name = "Disable background logging",
    description = "Stops the logging service and the extra background process the app starts at launch.",
    default = false,
) {
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.BOTIM)

    execute {
        markPatchApplied("disableBackgroundLogging", disableBackgroundLoggingPatch)

        document("AndroidManifest.xml").use { it.disableApplicationComponents(loggingComponents) }
    }
}
