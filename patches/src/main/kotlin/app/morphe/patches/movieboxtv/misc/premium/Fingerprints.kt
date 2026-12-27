/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SERVICE_LOCATOR = "Lcom/transsion/tvdata/TvServiceLocator;"
private const val MAIN_SCREEN = "Lcom/transsion/subroom/activity/MainActivity;"
private const val HOME_SCREEN = "Lcom/transsion/tvui/fragment/HomeFragment;"
internal const val LIST = "Ljava/util/List;"
internal const val BEAN_PACKAGE = "Lcom/transsion/tvdata/bean/"
internal const val BOOLEAN = "Ljava/lang/Boolean;"

internal object ServiceLocatorIsVipFingerprint : Fingerprint(
    definingClass = SERVICE_LOCATOR,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(methodCall(returnType = "Z", parameters = listOf())),
)

internal object VipHeadersFingerprint : Fingerprint(
    definingClass = SERVICE_LOCATOR,
    returnType = "V",
    parameters = listOf(BOOLEAN, "Ljava/lang/String;"),
    filters = listOf(string("x-vip"), string("x-vip-level")),
)

internal object VipGetterFingerprint : Fingerprint(
    name = "isVip",
    parameters = listOf(),
    custom = { _, classDef -> classDef.type.startsWith(BEAN_PACKAGE) },
)

internal object RegionBlockFingerprint : Fingerprint(
    definingClass = "${BEAN_PACKAGE}BffVisitorLoginData;",
    name = "getRegionBlock",
    returnType = BOOLEAN,
    parameters = listOf(),
)

internal fun vipStateInitialValueFingerprint(state: String) = Fingerprint(
    definingClass = state,
    name = "<clinit>",
    filters = listOf(fieldAccess(definingClass = BOOLEAN, name = "FALSE", type = BOOLEAN)),
)

internal fun vipStateWriterFingerprint(state: String) = Fingerprint(
    definingClass = state,
    returnType = "V",
    parameters = listOf("Z"),
)

internal object PremiumButtonStyleFingerprint : Fingerprint(
    definingClass = MAIN_SCREEN,
    name = "applyPremiumVisual",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(methodCall(name = "setScaleY")),
)

internal object TopBannerFingerprint : Fingerprint(
    definingClass = MAIN_SCREEN,
    name = "renderHomeTopBanner",
    returnType = "V",
)

internal object HeaderFocusTargetFingerprint : Fingerprint(
    definingClass = MAIN_SCREEN,
    name = "topHeaderUpTarget",
    returnType = "Landroid/view/View;",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = MAIN_SCREEN, returnType = LIST, parameters = listOf())),
)

internal object PremiumShortcutFingerprint : Fingerprint(
    definingClass = HOME_SCREEN,
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        string("shortcutPremium", location = MatchAfterImmediately()),
        methodCall(definingClass = HOME_SCREEN, returnType = "V"),
    ),
)

internal fun shortcutFocusOrderFingerprint(premiumShortcut: FieldReference) = Fingerprint(
    definingClass = HOME_SCREEN,
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = premiumShortcut.definingClass, name = premiumShortcut.name),
        methodCall(definingClass = premiumShortcut.type, parameters = listOf()),
        methodCall(definingClass = LIST, name = "add"),
    ),
)
