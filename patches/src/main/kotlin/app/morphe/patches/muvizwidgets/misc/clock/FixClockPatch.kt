/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.muvizwidgets.misc.clock

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.muvizwidgetsFixClockExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/muvizwidgets/clock/ClockAlarm;"

@Suppress("unused")
val fixClockPatch = patch(
    name = "Fix clock",
    description = "Keeps clock widgets on time after the phone restarts or Android stops the app.",
) {
    compatibleWith(AppCompatibilities.MUVIZ_WIDGETS)

    dependsOn(removePairipProtectionPatch, muvizwidgetsFixClockExtensionPatch)

    execute {
        val serviceFields = RefreshWidgetsFingerprint.classDef.fields
        val contextField = serviceFields.single { it.type == "Landroid/content/Context;" }
        val widgetIdsByRefreshTypeField = serviceFields.single { it.type == "Ljava/util/HashMap;" }

        val (constructorCall, fieldWrite) = WidgetServiceCreateFingerprint.instructionMatches
        val storeConstructor = constructorCall.instruction.getReference<MethodReference>()!!
        val storeField = fieldWrite.instruction.getReference<FieldReference>()!!
        val takesVariant = storeConstructor.parameterTypes.size == 2
        val storeVariant = if (takesVariant) {
            WidgetServiceCreateFingerprint.method
                .getInstruction<WideLiteralInstruction>(constructorCall.index - 1).wideLiteral
        } else {
            0
        }

        mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR).replaceStub(
            "drawWidgets",
            5,
            """
                new-instance v0, $WIDGET_SERVICE
                invoke-direct { v0 }, $WIDGET_SERVICE-><init>()V
                iput-object p0, v0, ${descriptor(contextField)}
                new-instance v1, ${storeConstructor.definingClass}
                const/16 v2, $storeVariant
                invoke-direct { ${if (takesVariant) "v1, p0, v2" else "v1, p0"} }, ${descriptor(storeConstructor)}
                iput-object v1, v0, ${descriptor(storeField)}
                const/4 v2, 0x0
                invoke-virtual { v0, p1, v2 }, ${descriptor(DrawWidgetsFingerprint.method)}
                return-void
            """,
        )

        RefreshWidgetsFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, ${descriptor(contextField)}
                iget-object v1, p0, ${descriptor(widgetIdsByRefreshTypeField)}
                const-class v2, $BOOT_RECEIVER
                invoke-static { v0, v1, v2 }, $EXTENSION_CLASS_DESCRIPTOR->update(Landroid/content/Context;Ljava/util/Map;Ljava/lang/Class;)V
            """,
        )

        BootReceiverFingerprint.method.addInstructions(
            0,
            """
                const-class v0, $WIDGET_SERVICE
                invoke-static { p0, p1, p2, v0 }, $EXTENSION_CLASS_DESCRIPTOR->onReceive(Landroid/content/BroadcastReceiver;Landroid/content/Context;Landroid/content/Intent;Ljava/lang/Class;)V
            """,
        )
    }
}
