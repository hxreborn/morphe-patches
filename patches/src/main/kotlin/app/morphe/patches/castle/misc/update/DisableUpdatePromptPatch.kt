/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.misc.update

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.baiduprotect.isBaiduProtectBuild
import app.morphe.patches.shared.misc.baiduprotect.unpackBaiduProtectPatch
import app.morphe.patches.shared.misc.secshell.editSecShellPayload
import app.morphe.patches.shared.misc.secshell.secShellPayloadPatch
import app.morphe.patches.shared.misc.smali.replaceMethod

private const val VERSION_CLASS = "Lcom/gxgx/daqiandy/bean/VersionBean;"

private const val ZERO_VERSION_CODE = """
    const/4 v0, 0x0
    invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v0
    return-object v0
"""

@Suppress("unused")
val disableUpdatePromptPatch = patch(
    name = "Disable update prompt",
    description = "Disables the new version dialog and the required update.",
) {
    compatibleWith(AppCompatibilities.CASTLE)

    dependsOn(secShellPayloadPatch, unpackBaiduProtectPatch)

    execute {
        if (isBaiduProtectBuild) {
            UpdateTypeFingerprint.method.returnEarly(0)
            VersionCodeFingerprint.classDef.replaceMethod(VersionCodeFingerprint.method, registers = 2, smali = ZERO_VERSION_CODE)
            return@execute
        }

        editSecShellPayload {
            method(VERSION_CLASS, "getUpdateType").returnEarly(0)
            replaceBody(VERSION_CLASS, "getVersionCode", registers = 2, smali = ZERO_VERSION_CODE)
        }
    }
}
