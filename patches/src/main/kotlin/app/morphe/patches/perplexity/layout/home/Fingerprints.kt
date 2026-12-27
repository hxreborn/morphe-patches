/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.layout.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val ASSISTANT_BANNER_KEY = "assistant-banner"
internal const val SAMSUNG_ASSISTANT_CARD_KEY = "samsung-assistant-setup-card"

internal object HomeBannerCardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf(ASSISTANT_BANNER_KEY, SAMSUNG_ASSISTANT_CARD_KEY),
)

private val wideLayoutCheck = opcode(Opcode.IF_NEZ)

private val discoverButtonTag = string("discover-tab-button", location = MatchAfterWithin(12))

internal object DiscoverButtonFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(wideLayoutCheck, discoverButtonTag),
)

private val lowestPagePosition = methodCall(smali = "Ljava/lang/Math;->min(FF)F")

private val homeSwipeLimit = methodCall(
    opcode = Opcode.INVOKE_STATIC,
    parameters = listOf("F", "F", "F"),
    returnType = "F",
)

internal object HomePagerDragFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("F", "F", "F", "F", "L"),
    filters = listOf(lowestPagePosition, homeSwipeLimit),
)

private object SidebarEntriesFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("library-tab-automations", "library-tab-artifacts"),
)

internal object SidebarNavigationFingerprint : Fingerprint(
    classFingerprint = SidebarEntriesFingerprint,
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Z", "L", "L", "L", "I", "I"),
)
