/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.wallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val PAGE_COLOR_TYPE = "J"

private const val DRAWER_DIM_ALPHA = 0.2f

internal const val SHADOW_COLOR = -0x100000000000000L

private val backgroundModifierCall = methodCall(
    opcode = Opcode.INVOKE_STATIC,
    parameters = listOf("L", "J", "L"),
    returnType = "L",
)

internal object ChatPageBackgroundFingerprint : Fingerprint(
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.ChatPage.<anonymous>.<anonymous> (ChatPage.kt:",
            StringComparisonType.STARTS_WITH,
        ),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = PAGE_COLOR_TYPE),
        backgroundModifierCall,
    ),
)

internal object AppEntryBackgroundFingerprint : Fingerprint(
    filters = listOf(
        string("com.deepseek.chat.ui.pages.AppEntry.<anonymous> (AppEntry.kt:", StringComparisonType.STARTS_WITH),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = PAGE_COLOR_TYPE),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = PAGE_COLOR_TYPE),
        backgroundModifierCall,
    ),
)

internal object ChatScaffoldContainerFingerprint : Fingerprint(
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.views.ChatScaffold (ChatScaffold.kt:",
            StringComparisonType.STARTS_WITH,
        ),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = PAGE_COLOR_TYPE),
    ),
)

internal object ChatPageTopBarFingerprint : Fingerprint(
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.views.topbar.ChatPageTopBar (ChatPageTopBar.kt:",
            StringComparisonType.STARTS_WITH,
        ),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = PAGE_COLOR_TYPE),
    ),
)

internal object LandscapeDrawerBackgroundFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.components.drawer.LandscapeNavigationDrawer (LandscapeNavigationDrawer.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object BottomImeSpacerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.session.input.BottomImeInsetsSpacerWithDisclaimerLabel (ChatSessionBottomBar.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object BottomInsetsSpacerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.session.input.BottomInsetsSpacerWithoutIme (ChatSessionBottomBar.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object DrawerContentDimFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("F", "F"), returnType = "F"),
        literal(DRAWER_DIM_ALPHA),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "J", "J", "J", "F", "L", "L", "I"),
            returnType = "V",
        ),
    ),
)

internal object ChatInputBackgroundFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.session.input.ChatInput (ChatSessionBottomBar.kt:",
            StringComparisonType.STARTS_WITH,
        ),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("J", "L"), returnType = "L"),
    ),
)

internal object ContentShadowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.components.drawer.ContentScrim (ModalNavigationDrawer.kt:",
            StringComparisonType.STARTS_WITH,
        ),
        literal(SHADOW_COLOR, listOf(Opcode.CONST_WIDE_HIGH16)),
    ),
)

internal object ChatDrawerContentFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.views.ChatNavigationDrawerContent (ChatNavigationDrawerContent.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object MainActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)
