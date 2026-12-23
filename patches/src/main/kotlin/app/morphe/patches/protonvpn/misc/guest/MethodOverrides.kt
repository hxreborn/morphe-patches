/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.guest

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.smali.addOverride
import com.android.tools.smali.dexlib2.AccessFlags

private const val DISPATCH_KEY_EVENT = "dispatchKeyEvent"

private const val KEY_EVENT_REGISTERS = 3

internal fun MutableClass.addKeyEventHandler(handlerClass: String, receiverType: String) {
    addOverride(
        DISPATCH_KEY_EVENT,
        listOf("Landroid/view/KeyEvent;"),
        "Z",
        AccessFlags.PUBLIC,
        KEY_EVENT_REGISTERS,
        """
            invoke-static { p0, p1 }, $handlerClass->$DISPATCH_KEY_EVENT(${receiverType}Landroid/view/KeyEvent;)Z
            move-result v0
            if-nez v0, :handled
            invoke-super { p0, p1 }, $superclass->$DISPATCH_KEY_EVENT(Landroid/view/KeyEvent;)Z
            move-result v0
            :handled
            return v0
        """,
    )
}
