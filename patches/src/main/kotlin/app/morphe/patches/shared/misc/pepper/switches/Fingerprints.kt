/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.switches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val WIDGET_FRAME_ID = 0x01020018L

internal object PreferenceWidgetInflateFingerprint : Fingerprint(
    name = "onCreateViewHolder",
    returnType = "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;",
    parameters = listOf(VIEW_GROUP, "I"),
    filters = listOf(
        literal(WIDGET_FRAME_ID),
        methodCall(
            definingClass = "Landroid/view/LayoutInflater;",
            name = "inflate",
            parameters = listOf("I", VIEW_GROUP),
        ),
    ),
)
