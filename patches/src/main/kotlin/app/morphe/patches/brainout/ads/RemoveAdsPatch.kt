/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.brainout.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.licenseFilesPatch
import app.morphe.patches.shared.misc.smali.assembleDex
import app.morphe.patches.shared.misc.smali.descriptor
import java.io.ByteArrayInputStream
import java.util.function.Supplier

private const val COMPLETION_CLASS = "Lapp/hxreborn/brainout/AdCompletion;"

private val COMPLETION_SMALI = """
    .class public final $COMPLETION_CLASS
    .super Ljava/lang/Object;
    .implements Ljava/lang/Runnable;

    .field private final type:$AD_TYPE_CLASS
    .field private final callback:$FUNCTION_CLASS
    .field private final listener:$AD_LISTENER_CLASS

    .method public constructor <init>($AD_TYPE_CLASS$FUNCTION_CLASS$AD_LISTENER_CLASS)V
        .registers 4
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $COMPLETION_CLASS->type:$AD_TYPE_CLASS
        iput-object p2, p0, $COMPLETION_CLASS->callback:$FUNCTION_CLASS
        iput-object p3, p0, $COMPLETION_CLASS->listener:$AD_LISTENER_CLASS
        return-void
    .end method

    .method public run()V
        .registers 7
        new-instance v0, $AD_CLASS
        iget-object v1, p0, $COMPLETION_CLASS->type:$AD_TYPE_CLASS
        const-string v2, ""
        move-object v3, v2
        const/4 v4, 0x0
        const/4 v5, 0x0
        invoke-direct/range {v0 .. v5}, $AD_CLASS-><init>(${AD_TYPE_CLASS}Ljava/lang/String;Ljava/lang/String;${AD_REVENUE_CLASS}Ljava/lang/Object;)V
        iget-object v1, p0, $COMPLETION_CLASS->listener:$AD_LISTENER_CLASS
        iget-object v2, p0, $COMPLETION_CLASS->type:$AD_TYPE_CLASS
        sget-object v3, $AD_TYPE_CLASS->VIDEO:$AD_TYPE_CLASS
        if-ne v2, v3, :complete
        if-eqz v1, :reward
        invoke-virtual {v1, v0}, $AD_LISTENER_CLASS->onAdRewarded($AD_CLASS)V
        :reward
        sget-object v3, $AD_RESULT_CLASS->REWARD:$AD_RESULT_CLASS
        goto :callback
        :complete
        sget-object v3, $AD_RESULT_CLASS->COMPLETE:$AD_RESULT_CLASS
        :callback
        iget-object v2, p0, $COMPLETION_CLASS->callback:$FUNCTION_CLASS
        if-eqz v2, :closed
        invoke-interface {v2, v3}, $FUNCTION_CLASS->invoke(Ljava/lang/Object;)Ljava/lang/Object;
        :closed
        if-eqz v1, :return
        invoke-virtual {v1, v0}, $AD_LISTENER_CLASS->onAdClosed($AD_CLASS)V
        :return
        return-void
    .end method
""".trimIndent()

private val COMPLETION_DEX by lazy { assembleDex(listOf(COMPLETION_SMALI)) }

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, native, interstitial, splash and rewarded ads. " +
        "Actions that waited on an ad run immediately.",
) {
    dependsOn(licenseFilesPatch)
    extendWith(Supplier { ByteArrayInputStream(COMPLETION_DEX) })

    compatibleWith(AppCompatibilities.BRAIN_OUT)

    execute {
        val showAd = ShowAdFingerprint.match()
        AdConstructorFingerprint.match()
        RewardListenerFingerprint.match()
        CloseListenerFingerprint.match()
        val ads = mutableClassDefBy(showAd.classDef.type)
        val holder = ads.fields.single { it.type == AD_LISTENER_CLASS }

        showAd.method.addInstructions(
            0,
            """
                new-instance t0, $COMPLETION_CLASS
                sget-object t1, ${descriptor(holder)}
                invoke-direct { t0, p1, p2, t1 }, $COMPLETION_CLASS-><init>($AD_TYPE_CLASS$FUNCTION_CLASS$AD_LISTENER_CLASS)V
                invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
                move-result-object t1
                new-instance t2, Landroid/os/Handler;
                invoke-direct { t2, t1 }, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
                invoke-virtual { t2, t0 }, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
                return-void
            """,
        )

        ads.methods.single {
            it.name == "hasAd" && it.parameterTypes == listOf(AD_TYPE_CLASS) && it.returnType == "Z"
        }.returnEarly(true)
        ads.methods.single {
            it.name == "getBannerHeight" && it.parameterTypes.isEmpty() && it.returnType == "I"
        }.returnEarly(0)
        ads.methods.single {
            it.name == "showBanner" && it.parameterTypes == listOf("I") && it.returnType == "V"
        }.returnEarly()
        ads.methods.single {
            it.name == "showNative" && it.parameterTypes.size == 1 && it.returnType == "V"
        }.returnEarly()
    }
}
