/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private object HomeFloorParserFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/", "["),
    filters = listOf(
        string("default"),
        opcode(Opcode.MONITOR_ENTER),
    ),
)

internal object HomeFloorListFingerprint : Fingerprint(
    classFingerprint = HomeFloorParserFingerprint,
    filters = listOf(
        methodCall(
            smali = "Lcom/taobao/android/ultron/datamodel/imp/ParseModule;->" +
                "getComponentPosition(Lcom/taobao/android/ultron/common/model/IDMComponent;)Ljava/lang/String;",
        ),
        string("header", location = MatchAfterWithin(2)),
    ),
)

private const val LINEAR_LAYOUT_NODE = "Lcom/ahe/android/hybridengine/widget/AHELinearLayoutWidgetNode;"

internal object LinearLayoutMeasureFingerprint : Fingerprint(
    definingClass = LINEAR_LAYOUT_NODE,
    name = "onMeasure",
    isStatic = false,
    returnType = "V",
    parameters = listOf("I", "I"),
    filters = listOf(
        fieldAccess(definingClass = LINEAR_LAYOUT_NODE, name = "mOrientation", type = "I", opcode = Opcode.IGET),
    ),
)

internal object TemplateDataFingerprint : Fingerprint(
    definingClass = "Lcom/ahe/android/hybridengine/AHERuntimeContext;",
    returnType = "Lcom/alibaba/fastjson/JSONObject;",
    parameters = listOf(),
)
