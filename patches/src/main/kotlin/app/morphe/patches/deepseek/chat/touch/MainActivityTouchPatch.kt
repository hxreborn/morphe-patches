/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.touch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.extension.deepseekSwipeExtensionPatch
import app.morphe.patches.shared.misc.extension.deepseekThemeExtensionPatch
import app.morphe.patches.shared.misc.smali.addOverride
import com.android.tools.smali.dexlib2.AccessFlags

private const val DISPATCH_TOUCH_EVENT = "dispatchTouchEvent"

private const val DISPATCH_REGISTERS = 3

private object MainActivityFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/MainActivity;",
    name = "dispatchKeyEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;"),
)

internal fun observeMainActivityTouches(observerClass: String) =
    MainActivityFingerprint.classDef.methods.single { it.name == DISPATCH_TOUCH_EVENT }.addInstructions(
        0,
        "invoke-static { p0, p1 }, $observerClass->observe(Landroid/app/Activity;Landroid/view/MotionEvent;)V",
    )

internal val mainActivityTouchPatch = patch {
    dependsOn(deepseekSwipeExtensionPatch, deepseekThemeExtensionPatch)

    execute {
        val mainActivity = MainActivityFingerprint.classDef
        mainActivity.addOverride(
            DISPATCH_TOUCH_EVENT,
            listOf("Landroid/view/MotionEvent;"),
            "Z",
            AccessFlags.PUBLIC,
            DISPATCH_REGISTERS,
            """
                invoke-super { p0, p1 }, ${mainActivity.superclass}->$DISPATCH_TOUCH_EVENT(Landroid/view/MotionEvent;)Z
                move-result p0
                return p0
            """,
        )
    }
}
