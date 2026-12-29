/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val FEED_ITEMS_CLASS = "Lcom/duolingo/data/feed/FeedItems;"

private fun constructorStoring(toStringPrefix: String, storedField: InstructionFilter) = Fingerprint(
    classFingerprint = Fingerprint(
        name = "toString",
        returnType = "Ljava/lang/String;",
        filters = listOf(string(toStringPrefix)),
    ),
    name = "<init>",
    filters = listOf(storedField),
)

private val feedItemsWrite = fieldAccess(type = FEED_ITEMS_CLASS, opcode = Opcode.IPUT_OBJECT)

internal val feedScreenDataFingerprint = constructorStoring("KudosData(feedItems=", feedItemsWrite)

internal val feedBadgeDataFingerprint = constructorStoring("FeedIndicatorInputs(currentFeedItems=", feedItemsWrite)

internal val friendSuggestionsDataFingerprint = constructorStoring(
    "UserSocialData(loggedInUser=",
    fieldAccess(type = "Z", opcode = Opcode.IPUT_BOOLEAN),
)
