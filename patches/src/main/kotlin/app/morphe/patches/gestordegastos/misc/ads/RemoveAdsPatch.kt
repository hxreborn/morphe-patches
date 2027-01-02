/*
 * Copyright © 2027 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gestordegastos.misc.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val STRING_TYPE = "Ljava/lang/String;"
private const val OBJECT_TYPE = "Ljava/lang/Object;"
internal const val SHOW_CONSENT_FORM = "ConsentForm#show"
internal const val LOAD_AND_SHOW_CONSENT_FORM = "UserMessagingPlatform#loadAndShowConsentFormIfRequired"
private const val LOAD_AD_METHODS = "load\\\\w*Ad"
private const val SHOW_CONSENT_FORM_METHODS = "$SHOW_CONSENT_FORM|$LOAD_AND_SHOW_CONSENT_FORM"
private const val YANDEX_LOAD_ERROR = "Lcom/yandex/mobile/ads/common/AdRequestError;"
private const val YANDEX_INTERSTITIAL_LISTENER = "Lcom/yandex/mobile/ads/interstitial/InterstitialAdLoadListener;"

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes app open, interstitial, banner and native ads, and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.GESTOR_DE_GASTOS)

    execute {
        val mobileAdsHandler = MobileAdsMethodCallFingerprint.method
        val (callType, resultType) = mobileAdsHandler.parameterTypes.map { it.toString() }
        val adFailedToLoad = AdInstanceManagerAdFailedToLoadFingerprint.method
        val managerType = adFailedToLoad.definingClass
        val loadErrorType = adFailedToLoad.parameterTypes[1].toString()

        val instanceManagerField = mobileAdsHandler.instructions.filter { it.opcode == Opcode.IGET_OBJECT }
            .map { it.getReference<FieldReference>()!! }
            .first { it.type == managerType }

        val callClass = classDefBy(callType)
        val methodNameField = callClass.fields.single { field ->
            field.type == STRING_TYPE && !AccessFlags.STATIC.isSet(field.accessFlags)
        }
        val argumentGetter = callClass.methods.single { method ->
            method.returnType == OBJECT_TYPE && method.parameterTypes == listOf(STRING_TYPE)
        }
        fun successMethod(type: String) = classDefBy(type).methods.single { method ->
            method.returnType == "V" && method.parameterTypes == listOf(OBJECT_TYPE)
        }
        val loadErrorExtraType = classDefBy(loadErrorType).methods.single { method ->
            method.name == "<init>" && method.parameterTypes.size == 4 &&
                method.parameterTypes.take(3) == listOf("I", STRING_TYPE, STRING_TYPE)
        }.parameterTypes[3]

        mobileAdsHandler.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v8, p0
                move-object/from16 v9, p1
                move-object/from16 v10, p2
                iget-object v0, v9, $callType->${methodNameField.name}:$STRING_TYPE
                const-string v1, "$LOAD_AD_METHODS"
                invoke-virtual { v0, v1 }, $STRING_TYPE->matches($STRING_TYPE)Z
                move-result v1
                if-eqz v1, :pass
                iget-object v1, v8, ${instanceManagerField.definingClass}->${instanceManagerField.name}:$managerType
                if-eqz v1, :pass
                const-string v2, "adId"
                invoke-virtual { v9, v2 }, $callType->${argumentGetter.name}($STRING_TYPE)$OBJECT_TYPE
                move-result-object v2
                instance-of v3, v2, Ljava/lang/Integer;
                if-eqz v3, :pass
                check-cast v2, Ljava/lang/Integer;
                invoke-virtual { v2 }, Ljava/lang/Integer;->intValue()I
                move-result v2
                new-instance v3, $loadErrorType
                const/4 v4, 0x3
                const-string v5, "com.google.android.gms.ads"
                const-string v6, "No fill"
                const/4 v7, 0x0
                invoke-direct { v3, v4, v5, v6, v7 }, $loadErrorType-><init>(I$STRING_TYPE$STRING_TYPE$loadErrorExtraType)V
                invoke-virtual { v1, v2, v3 }, $managerType->${adFailedToLoad.name}(I$loadErrorType)V
                const/4 v0, 0x0
                invoke-virtual { v10, v0 }, $resultType->${successMethod(resultType).name}($OBJECT_TYPE)V
                return-void
            """,
            ExternalLabel("pass", mobileAdsHandler.getInstruction(0)),
        )

        YandexInterstitialAdLoadFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, $YANDEX_LOAD_ERROR
                const/4 v1, 0x4
                const-string p1, "No fill"
                invoke-direct { v0, v1, p1, p1 }, $YANDEX_LOAD_ERROR-><init>(I$STRING_TYPE$STRING_TYPE)V
                invoke-interface { p2, v0 }, $YANDEX_INTERSTITIAL_LISTENER->onAdFailedToLoad($YANDEX_LOAD_ERROR)V
                return-void
            """,
        )

        val consentHandler = ConsentMethodCallFingerprint.method
        val consentResultType = consentHandler.parameterTypes[1].toString()
        consentHandler.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p1, $callType->${methodNameField.name}:$STRING_TYPE
                const-string v1, "$SHOW_CONSENT_FORM_METHODS"
                invoke-virtual { v0, v1 }, $STRING_TYPE->matches($STRING_TYPE)Z
                move-result v1
                if-eqz v1, :pass
                const/4 v0, 0x0
                invoke-interface { p2, v0 }, $consentResultType->${successMethod(consentResultType).name}($OBJECT_TYPE)V
                return-void
            """,
            ExternalLabel("pass", consentHandler.getInstruction(0)),
        )
    }
}
