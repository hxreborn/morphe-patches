/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.vendors

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.analytics.disableAnalyticsPatch
import app.morphe.patches.shared.misc.pepper.blankRequestArgument
import app.morphe.patches.shared.misc.pepper.parameterIndexAnnotatedWith
import app.morphe.patches.shared.misc.pepper.replaceStringConstants
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MINIMUM_OPTIONAL_SERVICE_COUNT = 12
private const val ADVERTISING_SERVICE_NAME = "GOOGLE_ADS"
private const val EXPECTED_DEVICE_REQUEST_COUNT = 2
private const val BLOCKED_IDENTITY_ENDPOINT = "http://127.0.0.1:1/identity-v2/"

private val advertisingInitializers = listOf(
    "Lcom/google/android/gms/ads/MobileAds;" to "initialize",
    "Lcom/intentsoftware/addapptr/AATKit;" to "init",
    "Lcom/pubmatic/sdk/common/OpenWrapSDK;" to "initialize",
    "Lcom/facebook/ads/AudienceNetworkAds;" to "initialize",
)

private val optionalServiceNames = setOf(
    "ADJUST",
    "AURA_FROM_UNITY",
    "FACEBOOK_ADVERTISING",
    "FIREBASE_ANALYTICS",
    "FIREBASE_CRASHLYTICS",
    "FIREBASE_REMOTE_CONFIG",
    "GOOGLE_ADS_SERVICE",
    "ITERABLE",
    "REDDIT_ADVERTISING",
    "ROCKET_LAB",
    "TIKTOK_ADVERTISING",
    "TWITTER_ADVERTISING",
    "PEPPER_OCULAR",
    "RECOMBEE",
)

@Suppress("unused")
val disableTrackingVendorsPatch = patch(
    name = "Disable tracking vendors",
    description = "Keeps every optional vendor and SDK off, whatever the privacy screen says, and withholds the advertising ID.",
) {
    compatibleWith(AppCompatibilities.CHOLLOMETRO, AppCompatibilities.PEPPER)

    dependsOn(disableAnalyticsPatch)

    execute {
        val serviceInitializer = ConsentServiceInitializerFingerprint.method
        blankOptionalServiceIdentifiers(serviceInitializer)
        val advertisingService = advertisingServiceField(serviceInitializer)
        skipAdvertisingServiceAddition(advertisingService)
        rejectAdvertisingVendorConsent(advertisingService)

        IdentityEndpointFingerprint.matchAll().forEach { match ->
            match.method.replaceStringConstants(IDENTITY_ENDPOINT, BLOCKED_IDENTITY_ENDPOINT)
        }
        advertisingInitializers.forEach { (definingClass, name) ->
            advertisingInitializerFingerprint(definingClass, name).matchAll().forEach { it.method.returnEarly() }
        }
        AdvertisingIdRequestFingerprint.matchAll(EXPECTED_DEVICE_REQUEST_COUNT..EXPECTED_DEVICE_REQUEST_COUNT)
            .map { it.method }
            .forEach { request ->
                blankRequestArgument(request, request.parameterIndexAnnotatedWith(ADVERTISING_ID_PARAMETER))
            }
    }
}

private fun blankOptionalServiceIdentifiers(serviceInitializer: MutableMethod) {
    val instructions = serviceInitializer.implementation!!.instructions.toList()
    val optionalServiceIndexes = instructions.withIndex().filter { (_, instruction) ->
        instruction.isStringConstant() && (instruction as ReferenceInstruction).stringValue() in optionalServiceNames
    }.map { it.index }
    check(optionalServiceIndexes.size >= MINIMUM_OPTIONAL_SERVICE_COUNT) {
        "Expected at least $MINIMUM_OPTIONAL_SERVICE_COUNT optional consent services, " +
            "got ${optionalServiceIndexes.size}"
    }
    optionalServiceIndexes.forEach { nameIndex ->
        val identifierIndex = instructions.identifierIndex(nameIndex)
        val register = (instructions[identifierIndex] as OneRegisterInstruction).registerA
        serviceInitializer.replaceInstruction(identifierIndex, "const-string v$register, \"\"")
    }
}

private fun advertisingServiceField(serviceInitializer: MutableMethod): FieldReference {
    val instructions = serviceInitializer.implementation!!.instructions.toList()
    val nameIndex = instructions.indexOfFirst {
        it.isStringConstant() && (it as ReferenceInstruction).stringValue() == ADVERTISING_SERVICE_NAME
    }
    check(nameIndex >= 0) { "Advertising service name $ADVERTISING_SERVICE_NAME not found" }
    return instructions.drop(nameIndex).first { it.opcode == Opcode.SPUT_OBJECT }
        .let { (it as ReferenceInstruction).reference as FieldReference }
}

private fun skipAdvertisingServiceAddition(advertisingService: FieldReference) {
    advertisingServiceAdditionFingerprint { advertisingService }.matchAll(1..1).forEach { addition ->
        val (load, call, result) = addition.instructionMatches
        val additionCall = (call.instruction as ReferenceInstruction).reference as MethodReference
        check(additionCall.parameterTypes == listOf("Ljava/util/Collection;", "Ljava/lang/Object;")) {
            "Advertising service addition is not a collection plus element call: ${descriptor(additionCall)}"
        }
        val loadRegister = (load.instruction as OneRegisterInstruction).registerA
        val servicesRegister = (call.instruction as FiveRegisterInstruction).registerC
        val resultRegister = (result.instruction as OneRegisterInstruction).registerA
        addition.method.replaceInstruction(load.index, "new-instance v$loadRegister, Ljava/util/ArrayList;")
        addition.method.replaceInstruction(
            call.index,
            "invoke-direct { v$loadRegister, v$servicesRegister }, " +
                "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V",
        )
        addition.method.replaceInstruction(result.index, "move-object/from16 v$resultRegister, v$loadRegister")
    }
}

private fun rejectAdvertisingVendorConsent(advertisingService: FieldReference) {
    val consentedServices = consentedServicesFingerprint { advertisingService }.match()
    val vendorConsent = consentedServices.instructionMatches[2]
    val register = (vendorConsent.instruction as OneRegisterInstruction).registerA
    consentedServices.method.addInstruction(vendorConsent.index + 1, "const/16 v$register, 0x0")
}

private fun List<Instruction>.identifierIndex(nameIndex: Int): Int {
    val constructorCall = subList(nameIndex, size)
        .first { it.opcode == Opcode.INVOKE_DIRECT } as FiveRegisterInstruction
    val identifierRegister = constructorCall.registerF
    val identifierIndex = subList(0, nameIndex + 1).indexOfLast {
        it is OneRegisterInstruction && it.registerA == identifierRegister
    }
    check(this[identifierIndex].isStringConstant()) { "Consent service identifier is not a string constant" }
    return identifierIndex
}

private fun Instruction.isStringConstant() = opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO

private fun ReferenceInstruction.stringValue() = (reference as StringReference).string
