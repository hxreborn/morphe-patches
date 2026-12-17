/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private val profileToolPrefStrings = listOf(
    "IS_AD_BOOKING_ENABLED",
    "SHOW_VIP_PACKAGE_BANNER",
    "VIP_PACKAGE_PROFILE_BANNER_TEXT",
)

internal object BottomBarCtaImageFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    strings = listOf("CTA Image"),
)

internal object ProfileHeaderToolsFingerprint : Fingerprint(
    strings = profileToolPrefStrings,
)

internal fun profileToolAddedFingerprint(toolType: String, toolField: String) = Fingerprint(
    strings = profileToolPrefStrings,
    filters = listOf(
        fieldAccess(definingClass = toolType, name = toolField, opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = "Lkotlin/collections/builders/ListBuilder;", name = "add"),
    ),
)

internal object BottomNavTabConfigFingerprint : Fingerprint(
    strings = listOf("BottomNavTabConfig(id="),
)

internal object BottomNavTabPugmarkFingerprint : Fingerprint(
    classFingerprint = BottomNavTabConfigFingerprint,
    name = "getPugmark",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)
