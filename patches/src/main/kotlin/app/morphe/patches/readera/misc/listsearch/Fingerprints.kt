/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.listsearch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

internal fun bookListPageFingerprint(emptyText: Long) = Fingerprint(
    isStatic = false,
    returnType = "Landroid/view/View;",
    filters = listOf(
        literal(emptyText),
        methodCall(definingClass = "Landroid/widget/AdapterView;", name = "setEmptyView"),
        methodCall(definingClass = "Landroid/widget/ListView;", name = "setAdapter"),
    ),
)

internal fun bookListRowsFingerprint(adapter: String, method: String, listMethod: String) = Fingerprint(
    definingClass = adapter,
    name = method,
    isStatic = false,
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = listMethod),
    ),
)

internal fun bookListRowViewFingerprint(adapter: String) = Fingerprint(
    definingClass = adapter,
    name = "getView",
    filters = listOf(
        methodCall(definingClass = adapter, name = "getItem"),
    ),
)

internal fun bookListScrollFingerprint(tab: String) = Fingerprint(
    definingClass = tab,
    isStatic = false,
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = "indexOf"),
        methodCall(definingClass = "Landroid/widget/AbsListView;", name = "smoothScrollToPositionFromTop"),
    ),
)
