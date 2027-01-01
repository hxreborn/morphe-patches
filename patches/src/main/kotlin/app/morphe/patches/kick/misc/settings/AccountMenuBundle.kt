/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.misc.settings

import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.hermes.HermesStringTable
import app.morphe.patches.shared.writeInt
import app.morphe.util.byteArrayOf

internal const val PATCHES_ROW_TITLE = "hxreborn patches"
internal const val PATCHES_ROW_LINK = "hx://menu"
internal const val STAFF_ROW_TEST_ID = "Account-Menu-Dev-Settings"
internal const val STAFF_ROW_LINK = "/dev-settings"

private val supportRowsAndStaffRow = MaskedPattern(
    "Account support rows and staff row",
    """
        5A 09 11 0B 44 14 0B 0D ?? 45 12 13 16 ?? ?? 02 11 ?? ?? 00 00 ?? ?? ?? 00 90 17 ?? ?? 6E 17 0E 00 17
        52 11 17 02 45 17 15 1C ?? ?? 52 11 17 04 6F 11 14 00 12 11
        5A 09 11 0C 44 14 0B 0D ?? 45 12 13 16 ?? ?? 02 11 ?? ?? 00 00 ?? ?? ?? 00 90 17 ?? ?? 6E 17 0E 00 17
        52 11 17 02 45 17 15 1F ?? ?? 52 11 17 04 6F 11 14 00 12 11
        5A 09 11 0D B3 53 0C 44 12 0B 0D ?? 44 11 10 20 17 02 10 ?? ?? 00 00 ?? ?? ?? 00
        44 17 0B 0D ?? 45 14 13 16 ?? ?? 02 13 ?? ?? 00 00 ?? ?? ?? 00 90 19 ?? ?? 6E 19 0E 00 19
        52 13 19 02 45 19 15 1C ?? ?? 52 13 19 04 6F 13 17 00 14 13 52 10 13 00 6F 0C 12 00 11 10
        5A 09 0C 0E
    """,
)
private const val SUPPORT_TITLE_POSITION_OFFSET = 3
private const val FEEDBACK_ROW_POSITION_OFFSET = 57
private const val LEGAL_ROW_POSITION_OFFSET = 111
private const val STAFF_ROW_POSITION_OFFSET = 198
private const val SUPPORT_SECTION_POSITION: Byte = 11
private const val STAFF_CHECK_OFFSET = 112
private const val STAFF_ROW_LABEL_OFFSET = 156

private val showForEveryone = byteArrayOf("10 0C 0C")
private val loadLongStringIntoLabel = byteArrayOf("91 19")
private val setLabelAndSkipAnalytics = byteArrayOf("52 13 19 02 10 19 19 10 19 19 10 19 19 52 13 19 02")

internal fun addPatchesRow(bundle: ByteArray) {
    val rows = supportRowsAndStaffRow.singleIn(bundle)
    val strings = HermesStringTable(bundle)
    val title = strings.idOf(STAFF_ROW_TEST_ID)
    val link = strings.idOf(STAFF_ROW_LINK)
    val titleOffset = strings.storageOffsetOf(title)
    require(PATCHES_ROW_TITLE.length + PATCHES_ROW_LINK.length <= STAFF_ROW_TEST_ID.length) {
        "Row title and link exceed the ${STAFF_ROW_TEST_ID.length} bytes of $STAFF_ROW_TEST_ID"
    }

    strings.store(title, titleOffset, PATCHES_ROW_TITLE)
    strings.store(link, titleOffset + PATCHES_ROW_TITLE.length, PATCHES_ROW_LINK)

    showForEveryone.copyInto(bundle, rows + STAFF_CHECK_OFFSET)
    val titleId = ByteArray(Int.SIZE_BYTES).apply { writeInt(0, title) }
    (loadLongStringIntoLabel + titleId + setLabelAndSkipAnalytics).copyInto(bundle, rows + STAFF_ROW_LABEL_OFFSET)

    listOf(
        STAFF_ROW_POSITION_OFFSET,
        SUPPORT_TITLE_POSITION_OFFSET,
        FEEDBACK_ROW_POSITION_OFFSET,
        LEGAL_ROW_POSITION_OFFSET,
    ).forEachIndexed { index, offset -> bundle[rows + offset] = (SUPPORT_SECTION_POSITION + index).toByte() }
}
