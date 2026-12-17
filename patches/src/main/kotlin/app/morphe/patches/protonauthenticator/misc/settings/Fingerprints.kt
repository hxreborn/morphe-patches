/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.protonauthenticator.shared.resourceIdRead
import com.android.tools.smali.dexlib2.Opcode

private const val HORIZONTAL_DIVIDER_GROUP_KEY = 0x47a9d25

internal object ViewLogsRowFingerprint : Fingerprint(
    filters = listOf(
        resourceIdRead(ResourceType.STRING, "settings_application_title_view_logs"),
        methodCall(
            returnType = "V",
            parameters = listOf("L", "L", "L", "L", "Z", "L", "I", "I"),
            opcode = Opcode.INVOKE_STATIC_RANGE,
        ),
    ),
)

internal object HorizontalDividerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "F", "J", "L", "I", "I"),
    filters = listOf(literal(HORIZONTAL_DIVIDER_GROUP_KEY)),
)

internal fun dynamicTextFingerprint(textType: String) = Fingerprint(
    name = "<init>",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    custom = { _, classDef -> classDef.superclass == textType || textType in classDef.interfaces },
)
