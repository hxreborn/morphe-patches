/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.vendors

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.analytics.disableAnalyticsPatch
import app.morphe.patches.shared.misc.pepper.blankRequestArgument
import app.morphe.patches.shared.misc.pepper.constructorStoring
import app.morphe.patches.shared.misc.pepper.field
import app.morphe.patches.shared.misc.pepper.isStringConstant
import app.morphe.patches.shared.misc.pepper.parameterIndexAnnotatedWith
import app.morphe.patches.shared.misc.pepper.replaceStringConstants
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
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
private const val DENIAL_SCRATCH_REGISTERS = 3
private const val LIST = "Ljava/util/List;"
private const val BLOCKED_IDENTITY_ENDPOINT = "http://127.0.0.1:1/identity-v2/"
private const val BLOCKED_CONSENT_LOGGING_ENDPOINT = "http://127.0.0.1:1/usercentrics-consent"

private val deniedVendorNames = listOf("Pepper Ocular", "Usercentrics Consent Management Platform")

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
val disableTrackingVendorsPatch: Patch = patch(
    name = "Disable tracking vendors",
    description = "Blocks optional tracking vendors and SDKs, keeps their privacy switches off and " +
        "withholds the advertising ID.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, disableAnalyticsPatch)

    execute {
        val serviceInitializer = ConsentServiceInitializerFingerprint.method
        val initializerInstructions = serviceInitializer.implementation!!.instructions.toList()
        blankOptionalServiceIdentifiers(serviceInitializer, initializerInstructions)
        val advertisingService = advertisingServiceField(initializerInstructions)
        skipAdvertisingServiceAddition(advertisingService)
        rejectAdvertisingVendorConsent(advertisingService)

        denyVendorConsent()
        ConsentLoggingEndpointFingerprint.method.replaceStringConstants(
            listOf(CONSENT_LOGGING_ENDPOINT, CONSENT_LOGGING_ENDPOINT_EU),
            BLOCKED_CONSENT_LOGGING_ENDPOINT,
        )

        IdentityEndpointFingerprint.matchAll().forEach { match ->
            match.method.replaceStringConstants(IDENTITY_ENDPOINT, BLOCKED_IDENTITY_ENDPOINT)
        }
        advertisingInitializers.forEach { (definingClass, name) ->
            advertisingInitializerFingerprint(definingClass, name).matchAll().forEach { it.method.returnEarly() }
        }
        AdvertisingIdRequestFingerprint.matchAll(EXPECTED_DEVICE_REQUEST_COUNT..EXPECTED_DEVICE_REQUEST_COUNT)
            .forEach { match ->
                val request = match.method
                blankRequestArgument(request, request.parameterIndexAnnotatedWith(ADVERTISING_ID_PARAMETER))
            }
        markPatchApplied("disableTrackingVendors", disableTrackingVendorsPatch)
    }
}

private fun denyVendorConsent() {
    val serviceModel = UsercentricsServiceModelFingerprint.match()
    val (_, _, nameRead, _, essentialRead) = serviceModel.instructionMatches
    val nameField = nameRead.instruction.field
    val essentialField = essentialRead.instruction.field
    val classDef = serviceModel.classDef

    val consentField = classDef.fields.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.FINAL.isSet(it.accessFlags)
    } ?: throw PatchException("Expected one mutable consent field in ${classDef.type}")
    val consentClass = mutableClassDefBy(consentField.type)
    val consentHistoryField = consentClass.fields.singleOrNull { it.type == LIST }
        ?: throw PatchException("Expected one history list field in ${consentClass.type}")
    val historyConstructorParameters = listOf(LIST, "Z")
    if (consentClass.methods.none {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == historyConstructorParameters
        }
    ) {
        throw PatchException("${consentClass.type} has no (List, boolean) constructor")
    }

    val constructor = classDef.constructorStoring(essentialField, Opcode.IPUT_BOOLEAN).constructor
    val returnIndex = constructor.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    check(returnIndex >= 0 && constructor.parameterTypes.size > DENIAL_SCRATCH_REGISTERS) {
        "${classDef.type} constructor has no free registers before its return"
    }

    val nameChecks = deniedVendorNames.joinToString("\n") { name ->
        """
            const-string p2, "$name"
            invoke-virtual { p2, p1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result p2
            if-nez p2, :deny
        """
    }
    constructor.addInstructions(
        returnIndex,
        """
            iget-boolean p1, p0, ${descriptor(essentialField)}
            if-eqz p1, :deny
            iget-object p1, p0, ${descriptor(nameField)}
            $nameChecks
            goto :done
            :deny
            const/4 p1, 0x0
            iput-boolean p1, p0, ${descriptor(essentialField)}
            iget-object p2, p0, ${descriptor(consentField)}
            iget-object p2, p2, ${descriptor(consentHistoryField)}
            new-instance p3, ${consentClass.type}
            invoke-direct { p3, p2, p1 }, ${consentClass.type}-><init>(Ljava/util/List;Z)V
            iput-object p3, p0, ${descriptor(consentField)}
        """,
        ExternalLabel("done", constructor.getInstruction(returnIndex)),
    )
}

private fun blankOptionalServiceIdentifiers(serviceInitializer: MutableMethod, instructions: List<Instruction>) {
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

private fun advertisingServiceField(instructions: List<Instruction>): FieldReference {
    val nameIndex = instructions.indexOfFirst {
        it.isStringConstant() && (it as ReferenceInstruction).stringValue() == ADVERTISING_SERVICE_NAME
    }
    check(nameIndex >= 0) { "Advertising service name $ADVERTISING_SERVICE_NAME not found" }
    return instructions.subList(nameIndex, instructions.size).first { it.opcode == Opcode.SPUT_OBJECT }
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

private fun ReferenceInstruction.stringValue() = (reference as StringReference).string
