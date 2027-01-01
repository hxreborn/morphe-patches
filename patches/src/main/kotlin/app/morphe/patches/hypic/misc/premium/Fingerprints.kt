/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hypic.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val VIP_STATE_CLASS = "Lcom/lemon/lv/clipmonetize/data/VipState;"

internal object AccountVipCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/lemon/lv/clipmonetize/data/UserDetailInfo;",
            name = "isVipWithRewardAd",
        ),
    ),
)

internal object SubscriptionsEnabledFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("subscribeEnable, getFunctionConfig:"),
)

internal object ProFeatureCheckFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = emptyList(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        string("can not see subscribe entrance, success", location = MatchAfterImmediately()),
    ),
)

internal object VipStateUpdateFingerprint : Fingerprint(
    strings = listOf("onVipStateChange pre:"),
    filters = listOf(
        fieldAccess(type = VIP_STATE_CLASS, opcode = Opcode.IPUT_OBJECT),
    ),
)
