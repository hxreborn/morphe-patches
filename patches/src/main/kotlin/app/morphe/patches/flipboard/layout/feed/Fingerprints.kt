/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipboard.layout.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.flipboard.ads.FEED_ITEM
import app.morphe.patches.flipboard.ads.ITEM_LIST
import app.morphe.patches.flipboard.ads.SERVER_ITEM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object StoreSectionStoriesFingerprint : Fingerprint(
    isStatic = false,
    parameters = listOf(ITEM_LIST),
    returnType = "V",
    filters = listOf(
        fieldAccess(type = ITEM_LIST, opcode = Opcode.IPUT_OBJECT),
        methodCall(definingClass = FEED_ITEM, name = "isSectionCover"),
        methodCall(definingClass = SERVER_ITEM, name = "getPinned"),
    ),
)

internal object CheckMutedStoryFingerprint : Fingerprint(
    isStatic = false,
    parameters = listOf(FEED_ITEM, "Z"),
    returnType = "Z",
    filters = listOf(
        methodCall(definingClass = FEED_ITEM, name = "getPrimaryItem"),
        methodCall(definingClass = FEED_ITEM, name = "findOriginal"),
        methodCall(name = "getRefersTo", returnType = FEED_ITEM),
        methodCall(definingClass = FEED_ITEM, name = "isGroup"),
    ),
)

internal fun checkMutedInSectionFingerprint(section: String, checkMuted: MethodReference) = Fingerprint(
    definingClass = section,
    isStatic = false,
    parameters = listOf(FEED_ITEM),
    returnType = "Z",
    filters = listOf(
        methodCall(
            definingClass = checkMuted.definingClass,
            name = checkMuted.name,
            parameters = listOf(FEED_ITEM, "Z"),
            returnType = "Z",
        ),
    ),
)

internal fun publishStoryFingerprint(section: String) = Fingerprint(
    isStatic = true,
    returnType = "V",
    strings = listOf("] processing magazine contributor invite", "] SECTION_METADATA_PROCESSED"),
    filters = listOf(
        fieldAccess(definingClass = section, opcode = Opcode.IGET_OBJECT),
        opcode(Opcode.NEW_INSTANCE, MatchAfterImmediately()),
        methodCall(name = "<init>", parameters = listOf(FEED_ITEM, "Z"), opcode = Opcode.INVOKE_DIRECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(
            name = "onNext",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal fun loadMoreStoriesFingerprint(section: String) = Fingerprint(
    isStatic = true,
    parameters = listOf(section, "Z"),
    returnType = "V",
    strings = listOf("] >> LOAD-MORE BEGIN"),
)

internal fun finishListPageFingerprint(section: String) = Fingerprint(
    isStatic = false,
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;",
            name = "setRefreshing",
            parameters = listOf("Z"),
        ),
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(
            definingClass = section,
            type = ITEM_LIST,
            opcode = Opcode.IGET_OBJECT,
            location = MatchAfterImmediately(),
        ),
        methodCall(definingClass = SERVER_ITEM, name = "getPreselected"),
    ),
)
