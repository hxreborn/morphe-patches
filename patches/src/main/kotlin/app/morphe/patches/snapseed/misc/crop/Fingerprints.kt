/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.crop

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val HOST_RATIO_COUNT = 14

internal object CropRatioListFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        literal(HOST_RATIO_COUNT),
        resourceLiteral(ResourceType.STRING, "photo_editor_crop_9_16"),
        opcode(Opcode.INVOKE_DIRECT),
        opcode(Opcode.SPUT_OBJECT),
    ),
)

internal object CropRatioButtonsFingerprint : Fingerprint(
    classFingerprint = CropRatioListFingerprint,
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(literal(HOST_RATIO_COUNT)),
)

internal object CropRatioNamesFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        newInstance("Lcom/google/android/libraries/snapseed/filterparameters/ArrayFilterParameterFormatter;"),
        literal(HOST_RATIO_COUNT),
        resourceLiteral(ResourceType.STRING, "photo_editor_aspect_ratio_accessibility"),
    ),
)
