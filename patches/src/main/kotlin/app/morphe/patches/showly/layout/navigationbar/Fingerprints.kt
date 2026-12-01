/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.showly.layout.navigationbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

internal const val BOTTOM_MENU_LAYOUT = "view_bottom_menu"

internal object BottomMenuViewConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/michaldrabik/showly2/ui/views/BottomMenuView;",
    name = "<init>",
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, BOTTOM_MENU_LAYOUT),
        methodCall(
            definingClass = "Landroid/view/LayoutInflater;",
            name = "inflate",
        ),
    ),
)
