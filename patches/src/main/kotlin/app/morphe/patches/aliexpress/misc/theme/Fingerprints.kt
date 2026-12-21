/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val BASE_ACTIVITY = "Lcom/aliexpress/framework/AlgBaseActivity;"
internal const val TEMPLATE_NODE = "Lcom/ahe/android/hybridengine/widget/AHEWidgetNode;"
internal const val SET_DEFAULT_NIGHT_MODE = "Landroidx/appcompat/app/AppCompatDelegate;->setDefaultNightMode(I)V"
private const val SET_SYSTEM_UI_VISIBILITY = "Landroid/view/View;->setSystemUiVisibility(I)V"
private const val DARK_STATUS_BAR_ICONS_FLAGS = 0x2400
private const val LIGHT_STATUS_BAR_ICONS_FLAGS = 0x400
private const val LIGHT_STATUS_BAR_FLAG = 0x2000
private const val REMOTE_IMAGE_VIEW = "Lcom/alibaba/aliexpress/painter/widget/RemoteImageView;"
private const val WINDOW_INSETS_CONTROLLER = "Landroid/view/WindowInsetsController;"

internal object ActivityConfigurationFingerprint : Fingerprint(
    definingClass = BASE_ACTIVITY,
    returnType = "V",
    parameters = listOf("Landroid/content/res/Configuration;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Landroid/content/res/Configuration;",
            name = "uiMode",
            type = "I",
            opcode = Opcode.IPUT,
        ),
    ),
)

internal object DefaultNightModeFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(smali = SET_DEFAULT_NIGHT_MODE),
    ),
)

internal object DarkModeEnabledFingerprint : Fingerprint(
    classFingerprint = DefaultNightModeFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "this",
            returnType = "Z",
            parameters = emptyList(),
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        methodCall(
            definingClass = "this",
            returnType = "Z",
            parameters = emptyList(),
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

internal object NativeDarkSwitchFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("is_local_dark_mode_open", "is_local_dark_mode_changed"),
)

internal object NavigationBarFillerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;"),
    filters = listOf(
        newInstance("Landroid/view/View;"),
        methodCall(smali = "Landroid/view/View;->setBackgroundColor(I)V"),
    ),
)

internal object TemplateColorFingerprint : Fingerprint(
    definingClass = TEMPLATE_NODE,
    name = "tryFetchDarkModeColor",
    returnType = "I",
    parameters = listOf("Ljava/lang/String;", "I", "I"),
)

internal object TemplateParentFingerprint : Fingerprint(
    definingClass = TEMPLATE_NODE,
    name = "getParentWidget",
    returnType = TEMPLATE_NODE,
    parameters = emptyList(),
)

internal object TemplateChildrenFingerprint : Fingerprint(
    definingClass = TEMPLATE_NODE,
    name = "getChildren",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object TemplateBackgroundColorFingerprint : Fingerprint(
    definingClass = TEMPLATE_NODE,
    name = "getBackGroundColor",
    returnType = "I",
    parameters = emptyList(),
)

internal object TemplateRuntimeContextFingerprint : Fingerprint(
    definingClass = TEMPLATE_NODE,
    name = "getAHERuntimeContext",
    returnType = "Lcom/ahe/android/hybridengine/AHERuntimeContext;",
    parameters = emptyList(),
)

internal object TemplateAndroidContextFingerprint : Fingerprint(
    definingClass = "Lcom/ahe/android/hybridengine/AHERuntimeContext;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/content/Context;",
    parameters = emptyList(),
)

internal object ProfileActivityFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/module/myae/MyAEProfileActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(methodCall(smali = "Landroid/view/View;->setOnClickListener(Landroid/view/View\$OnClickListener;)V")),
)

internal object WebPageAttachFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/adc/adapter/webview/AdcUCWebview;",
    name = "onAttachedToWindow",
    returnType = "V",
    parameters = emptyList(),
)

internal object WebPageMessageFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/adc/adapter/webview/AdcUCWebview;",
    name = "handleMessage",
    returnType = "Z",
    parameters = listOf("Landroid/os/Message;"),
)

internal object BackdropImageFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/android/aehome/ahe/ahenode/HomeAHEAEImageViewWidgetNode;",
    name = "onRenderView",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/view/View;"),
)

internal object SearchBackdropImageFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/android/aesearch/common/ahe/widget/imageview/SearchImageWidgetNode;",
    name = "onRenderView",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/view/View;"),
)

internal object AccountBackdropFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/module/myae/anc/ANCMyAEMixFragment;",
    filters = listOf(
        string("mRootView.findViewById(R.id.top_bg)"),
        checkCast(REMOTE_IMAGE_VIEW),
    ),
)

internal object QuantityControlFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/component/ahe/view/widgets/ShopCounterView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal object DarkModeServerFlagFingerprint : Fingerprint(
    classFingerprint = DefaultNightModeFingerprint,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("global_enable_dark_mode_v2"),
)

internal object DarkStatusBarIconsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        literal(DARK_STATUS_BAR_ICONS_FLAGS),
        methodCall(smali = SET_SYSTEM_UI_VISIBILITY),
    ),
)

internal object LightStatusBarAppearanceFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        literal(LIGHT_STATUS_BAR_FLAG),
        methodCall(smali = SET_SYSTEM_UI_VISIBILITY),
        fieldAccess(type = WINDOW_INSETS_CONTROLLER),
    ),
)

internal object LightStatusBarIconsFingerprint : Fingerprint(
    classFingerprint = DarkStatusBarIconsFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        literal(LIGHT_STATUS_BAR_ICONS_FLAGS),
        methodCall(smali = SET_SYSTEM_UI_VISIBILITY),
    ),
)
