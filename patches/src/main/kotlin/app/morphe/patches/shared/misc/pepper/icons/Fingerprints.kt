/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.icons

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val MANIFEST_ALIAS_TYPE = "Lcom/pepper/presentation/customappicon/ManifestAliasId;"
internal const val MAIN_ACTIVITY_TYPE = "Lcom/pepper/apps/android/presentation/MainActivity;"
internal const val SUMMER_EVENT_KEY = "custom_app_icon_event_theming_summer_sales"
internal const val DEFAULT_ICON_KEY = "custom_app_icon_default"
internal const val TIER_ONE_KEY = "custom_app_icon_tier1_default"
internal const val TIER_TWO_KEY = "custom_app_icon_tier2_default"
internal const val TIER_THREE_KEY = "custom_app_icon_tier3_default"

private const val ICON_ALIAS_WINDOW = 4
private const val ICON_CONSTRUCTOR_WINDOW = 4
private const val OBJECT = "Ljava/lang/Object;"

private val iconConstructorParameters = listOf("I", "I", MANIFEST_ALIAS_TYPE, "L", "Ljava/lang/String;", "Z")

internal object EventIconVisibilityFingerprint : Fingerprint(
    name = "emit",
    returnType = OBJECT,
    parameters = listOf(OBJECT, "L"),
    filters = listOf(
        string(SUMMER_EVENT_KEY),
        literal(1, location = MatchAfterImmediately()),
        fieldAccess(
            definingClass = MANIFEST_ALIAS_TYPE,
            opcode = Opcode.SGET_OBJECT,
            location = MatchAfterWithin(ICON_ALIAS_WINDOW),
        ),
        methodCall(
            name = "<init>",
            parameters = iconConstructorParameters,
            returnType = "V",
            opcode = Opcode.INVOKE_DIRECT_RANGE,
            location = MatchAfterWithin(ICON_CONSTRUCTOR_WINDOW),
        ),
    ),
)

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

internal object EventIconResetFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = OBJECT,
    parameters = listOf(OBJECT),
    filters = listOf(fieldAccess(definingClass = MANIFEST_ALIAS_TYPE, opcode = Opcode.SGET_OBJECT)),
    custom = { _, classDef -> classDef.fields.any { it.type == MAIN_ACTIVITY_TYPE } },
)
