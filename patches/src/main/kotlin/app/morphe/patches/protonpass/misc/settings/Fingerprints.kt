/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal object ApplicationSectionFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "settings_option_view_logs"),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, returnType = "V"),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "V"),
    ),
)
