/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.icons

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val MANIFEST_ALIAS_TYPE = "Lcom/pepper/presentation/customappicon/ManifestAliasId;"
internal const val DEFAULT_ICON_KEY = "custom_app_icon_default"
internal const val TIER_ONE_KEY = "custom_app_icon_tier1_default"
internal const val TIER_TWO_KEY = "custom_app_icon_tier2_default"
internal const val TIER_THREE_KEY = "custom_app_icon_tier3_default"

private const val ICON_ALIAS_WINDOW = 4
private const val OBJECT = "Ljava/lang/Object;"

internal object CustomIconModelsFingerprint : Fingerprint(
    name = "emit",
    returnType = OBJECT,
    parameters = listOf(OBJECT, "L"),
    filters = listOf(DEFAULT_ICON_KEY, TIER_ONE_KEY, TIER_TWO_KEY, TIER_THREE_KEY).flatMap { iconKey ->
        listOf(
            string(iconKey),
            fieldAccess(
                definingClass = MANIFEST_ALIAS_TYPE,
                opcode = Opcode.SGET_OBJECT,
                location = MatchAfterWithin(ICON_ALIAS_WINDOW),
            ),
            fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        )
    },
)
