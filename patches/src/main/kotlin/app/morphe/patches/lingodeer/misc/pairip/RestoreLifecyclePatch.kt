/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.lingodeer.misc.pairip

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.RestoredMethod
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.pairip.replaceVirtualizedMethod
import app.morphe.patches.shared.misc.pairip.restoreVirtualizedMethods
import com.android.tools.smali.dexlib2.AccessFlags

private const val APPLICATION_CLASS = "Lcom/lingo/app/LingoSkillApplication;"
private const val MAIN_ACTIVITY_CLASS = "Lcom/lingo/main/ui/MainComposeActivity;"
private const val REMINDER_DISMISS_RECEIVER_CLASS = "Lcom/lingo/notification/CoursePracticeReminderDismissReceiver;"
private const val HIDDEN_ACTIVITY_CLASS = "Landroidx/credentials/playservices/controllers/identityauth/HiddenActivity;"
private const val ANNUAL_REVIEW_RECEIVER_CLASS = "Lcom/lingodeer/annualreview/AnnualReviewShareReceiver;"
private const val PLAY_CORE_DIALOG_CLASS = "Lcom/google/android/play/core/common/PlayCoreDialogWrapperActivity;"
private const val APPLICATION_428_REGISTER_COUNT = 13
private const val APPLICATION_434_REGISTER_COUNT = 16
private const val MAIN_ACTIVITY_REGISTER_COUNT = 8
private const val ANNUAL_REVIEW_RECEIVER_REGISTER_COUNT = 13
private const val HIDDEN_ACTIVITY_REGISTER_COUNT = 13
private const val REMINDER_DISMISS_RECEIVER_REGISTER_COUNT = 8
private const val FINISHING_ACTIVITY_REGISTER_COUNT = 2
private const val RESULT_RECEIVER = "Landroid/os/ResultReceiver;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val PROCESS_INFO = "Landroid/app/ActivityManager${'$'}RunningAppProcessInfo;"
private const val BUILD_VERSION = "Landroid/os/Build${'$'}VERSION;"
private const val PENDING_RESULT = "Landroid/content/BroadcastReceiver${'$'}PendingResult;"
private const val PROCESS_LIFECYCLE_OWNER = "Landroidx/lifecycle/ProcessLifecycleOwner;"
private const val PROCESS_LIFECYCLE_OWNER_COMPANION = "Landroidx/lifecycle/ProcessLifecycleOwner${'$'}Companion;"
private const val EXCEPTION_HANDLER = "Ljava/lang/Thread${'$'}UncaughtExceptionHandler;"

private val finishingActivityTypes = listOf(
    "Lcom/facebook/CustomTabMainActivity;",
    "Lcom/facebook/FacebookActivity;",
    "Lcom/android/billingclient/api/ProxyBillingActivity;",
    "Lcom/android/billingclient/api/ProxyBillingActivityV2;",
    "Lcom/google/android/gms/auth/api/signin/internal/SignInHubActivity;",
    "Lcom/google/android/gms/common/api/GoogleApiActivity;",
)

private val referencedTypes428 = listOf(
    "Lnq9;", "Lpc3;", "Lhh9;", "Ltc3;", "Lq2g;", "Litf;", "Lr4f;", "Loxe;", "Ljt3;", "Lkc5;", "Lne6;", "Lab9;",
    "Ly29;", "Lgi0;", "Lo05;", "Ljn6;", "Lpai;", "Lp05;", "Lb37;", "Loh0;", "Lvu8;", "Lk6i;", "Lpdf;", "Lc83;",
    "Lhnc;", "Lcwe;", "Lot3;", "Lcw3;", "Ltv3;", "Lgw3;", "Ljs7;", "Lwog;", "Lt1;", "Labg;", "Lkl0;", "Lcw8;",
    "Lrh0;",
)

private val referencedTypes434 = listOf(
    "Lwh9;", "Lru8;", "Lyp9;", "Lei3;", "Lxfg;", "Ls6g;", "Lqhf;", "Lnd3;", "Lrxc;", "Lt8f;", "Lvz;", "Lmz;",
    "Laz3;", "Ld55;", "Lqx9;", "Lgb8;", "Ljia;", "Lu14;", "Ll14;", "Ly14;", "Ld08;", "Lg2h;", "Lfz3;", "Lll6;",
    "Lkg;", "Lqg;", "Lscf;", "Lsni;", "Llp0;", "Lt1;", "Lu;", "Lo75;", "Ljv9;", "Lzn;", "Lbv6;", "Laoi;",
    "Ltk0;", "Lvp5;", "Lk1b;", "Lgza;", "Lwh6;", "Llb;", "Lso0;", "Lh49;", "Ls91;", "Lgd0;", "Lfd0;", "Ll46;",
    "Lgv5;", "Le1b;", "Lof8;", "Lhk0;",
)

private class KoinTypes(
    val koinApplication: String,
    val koin: String,
    val scopeRegistry: String,
    val rootScope: String,
    val classLookup: String,
    val kotlinClass: String,
    val qualifier: String,
    val parameters: String,
)

private val koinTypes428 = KoinTypes("Lhh9;", "Ltc3;", "Lq2g;", "Litf;", "Lr4f;", "Lc83;", "Lhnc;", "Lcwe;")

private val koinTypes434 = KoinTypes("Lyp9;", "Lei3;", "Lxfg;", "Ls6g;", "Lqhf;", "Lnd3;", "Lrxc;", "Lt8f;")

private fun koinInstance(types: KoinTypes, type: String, register: String) = """
    iget-object v0, v4, ${types.koinApplication}->a:${types.koin}
    iget-object v0, v0, ${types.koin}->d:Ljava/lang/Object;
    check-cast v0, ${types.scopeRegistry}
    iget-object v0, v0, ${types.scopeRegistry}->e:Ljava/lang/Object;
    check-cast v0, ${types.rootScope}
    const-class v1, L$type;
    invoke-static {v1}, ${types.classLookup}->a(Ljava/lang/Class;)${types.kotlinClass}
    move-result-object v1
    invoke-virtual {v0, v1, v2, v2}, ${types.rootScope}->e(${types.kotlinClass}${types.qualifier}${types.parameters})Ljava/lang/Object;
    move-result-object $register
    check-cast $register, L$type;
"""

private val mainProcessCheck = """
    invoke-super {p0}, Landroid/app/Application;->onCreate()V
    const/4 v2, 0x0
    sget v0, $BUILD_VERSION->SDK_INT:I
    const/16 v1, 0x1c
    if-lt v0, v1, :legacy_name
    invoke-static {}, Landroid/app/Application;->getProcessName()Ljava/lang/String;
    move-result-object v0
    goto :have_name
    :legacy_name
    const-string v0, "activity"
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    instance-of v1, v0, Landroid/app/ActivityManager;
    if-eqz v1, :no_name
    check-cast v0, Landroid/app/ActivityManager;
    invoke-virtual {v0}, Landroid/app/ActivityManager;->getRunningAppProcesses()Ljava/util/List;
    move-result-object v0
    if-eqz v0, :no_name
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v0
    :next_process
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
    move-result v1
    if-eqz v1, :no_name
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, $PROCESS_INFO
    iget v3, v1, $PROCESS_INFO->pid:I
    invoke-static {}, Landroid/os/Process;->myPid()I
    move-result v4
    if-ne v3, v4, :next_process
    iget-object v0, v1, $PROCESS_INFO->processName:Ljava/lang/String;
    goto :have_name
    :no_name
    move-object v0, v2
    :have_name
    move-object v11, v0
    if-eqz v0, :main_process
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :done
    :main_process
    if-nez v11, :name_ready
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v11
    :name_ready
"""

private fun koinStart(types: KoinTypes, module: String, moduleKind: Int, globalContext: String) = """
    new-instance v0, $module
    const/16 v1, $moduleKind
    invoke-direct {v0, p0, v1}, $module-><init>(Ljava/lang/Object;B)V
    sget-object v3, $globalContext->d:$globalContext
    monitor-enter v3
    :try_start
    new-instance v4, ${types.koinApplication}
    invoke-direct {v4}, ${types.koinApplication}-><init>()V
    sget-object v5, $globalContext->e:${types.koin}
    if-nez v5, :already_started
    iget-object v5, v4, ${types.koinApplication}->a:${types.koin}
    sput-object v5, $globalContext->e:${types.koin}
    invoke-virtual {v0, v4}, $module->invoke(Ljava/lang/Object;)Ljava/lang/Object;
    iget-object v0, v4, ${types.koinApplication}->a:${types.koin}
    invoke-virtual {v0}, ${types.koin}->v()V
    :try_end
    .catchall {:try_start .. :try_end} :unlock
    monitor-exit v3
    goto :koin_started
    :already_started
    :throw_start
    new-instance v0, Lorg/koin/core/error/KoinApplicationAlreadyStartedException;
    const-string v1, "A Koin Application has already been started"
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V
    throw v0
    :throw_end
    .catchall {:throw_start .. :throw_end} :unlock
    :unlock
    move-exception v0
    monitor-exit v3
    throw v0
    :koin_started
"""

private class CredentialFlowFailure(val type: String, val errorName: String, val sendFailure: String, val pendingFailure: String)

private val credentialFlowFailures = listOf(
    CredentialFlowFailure(
        "BEGIN_SIGN_IN",
        "GET_UNKNOWN",
        "During begin sign in, one tap ui intent sender failure: ",
        "internal error during the begin sign in operation",
    ),
    CredentialFlowFailure(
        "CREATE_PASSWORD",
        "CREATE_UNKNOWN",
        "During save password, found UI intent sender failure: ",
        "internal error during password creation",
    ),
    CredentialFlowFailure(
        "CREATE_PUBLIC_KEY_CREDENTIAL",
        "CREATE_UNKNOWN",
        "During public key credential, found IntentSender failure on public key creation: ",
        "internal error during public key credential creation",
    ),
    CredentialFlowFailure(
        "SIGN_IN_INTENT",
        "GET_UNKNOWN",
        "During get sign-in intent, one tap ui intent sender failure: ",
        "internal error during the sign-in intent operation",
    ),
)

private fun <T> List<T>.requireSingle(description: String): T {
    check(size == 1) { "Expected one $description in $HIDDEN_ACTIVITY_CLASS, found $size" }
    return single()
}

private fun hiddenActivityOnCreate(activity: MutableClass): String {
    val receiver = activity.fields.filter { it.type == RESULT_RECEIVER }.requireSingle("ResultReceiver field")
    val waiting = activity.fields.filter { it.type == "Z" }.requireSingle("boolean field")
    val setupFailure = activity.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(RESULT_RECEIVER, STRING_TYPE, STRING_TYPE)
    }.requireSingle("instance method taking (ResultReceiver, String, String)")
    val receiverField = "$HIDDEN_ACTIVITY_CLASS->${receiver.name}:$RESULT_RECEIVER"
    val waitingField = "$HIDDEN_ACTIVITY_CLASS->${waiting.name}:Z"
    val failureCall = "$HIDDEN_ACTIVITY_CLASS->${setupFailure.name}($RESULT_RECEIVER$STRING_TYPE$STRING_TYPE)V"

    fun failureBranches(label: String, failureMessage: (CredentialFlowFailure) -> String) =
        credentialFlowFailures.joinToString("\n") { failure ->
            """
                const-string v3, "${failure.type}"
                invoke-virtual {v3, v2}, $STRING_TYPE->equals(Ljava/lang/Object;)Z
                move-result v3
                if-eqz v3, :${label}_not_${failure.type}
                ${failureMessage(failure)}
                const-string v5, "${failure.errorName}"
                iget-object v3, p0, $receiverField
                invoke-virtual {p0, v3, v5, v4}, $failureCall
                :${label}_not_${failure.type}
            """
        }
    val sendFailures = failureBranches("send") { failure ->
        """
            new-instance v4, Ljava/lang/StringBuilder;
            invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V
            const-string v5, "${failure.sendFailure}"
            invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append($STRING_TYPE)Ljava/lang/StringBuilder;
            invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append($STRING_TYPE)Ljava/lang/StringBuilder;
            invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()$STRING_TYPE
            move-result-object v4
        """
    }
    val pendingFailures = failureBranches("pending") { failure ->
        "const-string v4, \"${failure.pendingFailure}\""
    }

    return """
        invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
        const/4 v0, 0x0
        invoke-virtual {p0, v0, v0}, Landroid/app/Activity;->overridePendingTransition(II)V
        invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
        move-result-object v1
        const-string v2, "TYPE"
        invoke-virtual {v1, v2}, Landroid/content/Intent;->getStringExtra($STRING_TYPE)$STRING_TYPE
        move-result-object v2
        const-string v3, "RESULT_RECEIVER"
        invoke-virtual {v1, v3}, Landroid/content/Intent;->getParcelableExtra($STRING_TYPE)Landroid/os/Parcelable;
        move-result-object v3
        check-cast v3, $RESULT_RECEIVER
        iput-object v3, p0, $receiverField
        if-nez v3, :has_receiver
        invoke-virtual {p0}, Landroid/app/Activity;->finish()V
        :has_receiver
        if-eqz p1, :not_restored
        const-string v3, "androidx.credentials.playservices.AWAITING_RESULT"
        invoke-virtual {p1, v3, v0}, Landroid/os/Bundle;->getBoolean(${STRING_TYPE}Z)Z
        move-result v3
        iput-boolean v3, p0, $waitingField
        :not_restored
        iget-boolean v3, p0, $waitingField
        if-eqz v3, :start_flow
        return-void
        :start_flow
        if-nez v2, :has_type
        const-string v3, "HiddenActivity"
        const-string v4, "Activity handed an unsupported type"
        invoke-static {v3, v4}, Landroid/util/Log;->w($STRING_TYPE$STRING_TYPE)I
        invoke-virtual {p0}, Landroid/app/Activity;->finish()V
        return-void
        :has_type
        const-string v4, "EXTRA_FLOW_PENDING_INTENT"
        invoke-virtual {v1, v4}, Landroid/content/Intent;->getParcelableExtra($STRING_TYPE)Landroid/os/Parcelable;
        move-result-object v4
        check-cast v4, Landroid/app/PendingIntent;
        const-string v5, "ACTIVITY_REQUEST_CODE"
        const/4 v6, 0x1
        invoke-virtual {v1, v5, v6}, Landroid/content/Intent;->getIntExtra(${STRING_TYPE}I)I
        move-result v5
        if-eqz v4, :pending_missing
        :send_start
        const/4 v0, 0x1
        iput-boolean v0, p0, $waitingField
        invoke-virtual {v4}, Landroid/app/PendingIntent;->getIntentSender()Landroid/content/IntentSender;
        move-result-object v4
        move-object v3, p0
        const/4 v6, 0x0
        const/4 v7, 0x0
        const/4 v8, 0x0
        const/4 v9, 0x0
        const/4 v10, 0x0
        invoke-virtual/range {v3 .. v10}, Landroid/app/Activity;->startIntentSenderForResult(Landroid/content/IntentSender;ILandroid/content/Intent;IIILandroid/os/Bundle;)V
        :send_end
        .catch Landroid/content/IntentSender${'$'}SendIntentException; {:send_start .. :send_end} :send_failed
        return-void
        :send_failed
        move-exception v0
        invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()$STRING_TYPE
        move-result-object v0
        $sendFailures
        return-void
        :pending_missing
        $pendingFailures
        return-void
    """
}

private val applicationOnCreate428 = """
    $mainProcessCheck
    ${koinStart(koinTypes428, "Lnq9;", 6, "Lpc3;")}
    iget-object v6, p0, $APPLICATION_CLASS->a:Ljt3;
    const/4 v9, 0x3
    iget-object v0, v4, Lhh9;->a:Ltc3;
    new-instance v7, Lkc5;
    const/16 v8, 0x11
    invoke-direct {v7, v0, v2, v8}, Lkc5;-><init>(Ljava/lang/Object;Lot3;B)V
    invoke-static {v6, v2, v2, v7, v9}, Loxe;->m0(Lcw3;Ltv3;Lgw3;Ljs7;I)Lwog;
    new-instance v7, Lab9;
    const/16 v8, 0x9
    invoke-direct {v7, p0, v2, v8}, Lab9;-><init>(Ljava/lang/Object;Lot3;B)V
    invoke-static {v6, v2, v2, v7, v9}, Loxe;->m0(Lcw3;Ltv3;Lgw3;Ljs7;I)Lwog;
    ${koinInstance(koinTypes428, "ne6", "v10")}
    sget v0, $BUILD_VERSION->SDK_INT:I
    const/16 v1, 0x1f
    if-lt v0, v1, :no_night_mode
    const-class v0, Landroid/app/UiModeManager;
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/app/UiModeManager;
    if-eqz v0, :no_night_mode
    new-instance v7, Ly29;
    const/16 v8, 0x9
    invoke-direct {v7, v10, v0, v2, v8}, Ly29;-><init>(Ljava/lang/Object;Ljava/lang/Object;Lot3;B)V
    invoke-static {v6, v2, v2, v7, v9}, Loxe;->m0(Lcw3;Ltv3;Lgw3;Ljs7;I)Lwog;
    :no_night_mode
    ${koinInstance(koinTypes428, "ne6", "v10")}
    new-instance v0, Lgi0;
    const/16 v8, 0xd
    invoke-direct {v0, p0, v10, v8}, Lgi0;-><init>(Ljava/lang/Object;Ljava/lang/Object;B)V
    invoke-static {}, Ljava/lang/Thread;->getDefaultUncaughtExceptionHandler()$EXCEPTION_HANDLER
    move-result-object v1
    if-eqz v1, :keep_handler
    new-instance v7, Lo05;
    const/4 v8, 0x1
    invoke-direct {v7, v1, v8}, Lo05;-><init>(${EXCEPTION_HANDLER}B)V
    invoke-static {v7}, Ljava/lang/Thread;->setDefaultUncaughtExceptionHandler($EXCEPTION_HANDLER)V
    :keep_handler
    new-instance v1, Lt1;
    const/16 v7, 0xb
    invoke-direct {v1, v0, v7}, Lt1;-><init>(Ljava/lang/Object;B)V
    new-instance v0, Labg;
    invoke-direct {v0, v1}, Labg;-><init>(Lt1;)V
    invoke-virtual {v0}, Ljava/lang/Thread;->start()V
    invoke-static {}, Ljn6;->l()V
    invoke-static {}, Ljn6;->m()V
    invoke-static {}, Ljn6;->n()V
    invoke-static {}, Lpai;->i()V
    sget-object v0, Lp05;->a:Ljava/util/Set;
    invoke-interface {v0, v11}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :done
    sget-object v0, Lpai;->j:Lb37;
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    iput-object v1, v0, Lb37;->d:Ljava/lang/Object;
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
    move-result-wide v3
    iput-wide v3, v0, Lb37;->b:J
    sget-object v1, Lpai;->b:Ljava/util/concurrent/atomic/AtomicBoolean;
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z
    move-result v1
    if-eqz v1, :done
    sget-object v1, Lpai;->a:Lpai;
    invoke-virtual {v1, v0}, Lpai;->k(Lb37;)V
    sget-object v1, Loh0;->c:Ljava/util/concurrent/ScheduledThreadPoolExecutor;
    invoke-static {p0, v2}, Lvu8;->k(Landroid/app/Application;Ljava/lang/String;)V
    sget-object v0, Lk6i;->a:Lk6i;
    invoke-static {v0}, Lpdf;->a(Ljava/lang/Object;)Ljava/lang/Throwable;
    :done
    return-void
"""

private const val LAUNCH_COROUTINE_434 = "Ljia;->W(Lu14;Ll14;Ly14;Ld08;I)Lg2h;"

private val applicationOnCreate434 = """
    $mainProcessCheck
    ${koinStart(koinTypes434, "Lwh9;", 15, "Lru8;")}
    sget-object v0, $PROCESS_LIFECYCLE_OWNER->Companion:$PROCESS_LIFECYCLE_OWNER_COMPANION
    invoke-virtual {v0}, $PROCESS_LIFECYCLE_OWNER_COMPANION->get()Landroidx/lifecycle/LifecycleOwner;
    move-result-object v0
    invoke-interface {v0}, Landroidx/lifecycle/LifecycleOwner;->getLifecycle()Landroidx/lifecycle/Lifecycle;
    move-result-object v5
    ${koinInstance(koinTypes434, "vz", "v10")}
    new-instance v0, Lmz;
    invoke-direct {v0, v10}, Lmz;-><init>(Lvz;)V
    invoke-virtual {v5, v0}, Landroidx/lifecycle/Lifecycle;->addObserver(Landroidx/lifecycle/LifecycleObserver;)V
    iget-object v6, p0, $APPLICATION_CLASS->a:Laz3;
    const/4 v9, 0x3
    iget-object v0, v4, Lyp9;->a:Lei3;
    new-instance v7, Ld55;
    const/16 v8, 0x14
    invoke-direct {v7, v0, v2, v8}, Ld55;-><init>(Ljava/lang/Object;Lfz3;B)V
    invoke-static {v6, v2, v2, v7, v9}, $LAUNCH_COROUTINE_434
    new-instance v7, Lqx9;
    const/4 v8, 0x5
    invoke-direct {v7, p0, v2, v8}, Lqx9;-><init>(Ljava/lang/Object;Lfz3;B)V
    invoke-static {v6, v2, v2, v7, v9}, $LAUNCH_COROUTINE_434
    ${koinInstance(koinTypes434, "ll6", "v10")}
    sget v0, $BUILD_VERSION->SDK_INT:I
    const/16 v1, 0x1f
    if-lt v0, v1, :no_night_mode
    const-class v0, Landroid/app/UiModeManager;
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/app/UiModeManager;
    if-eqz v0, :no_night_mode
    new-instance v7, Lgb8;
    const/16 v8, 0xd
    invoke-direct {v7, v10, v0, v2, v8}, Lgb8;-><init>(Ljava/lang/Object;Ljava/lang/Object;Lfz3;B)V
    invoke-static {v6, v2, v2, v7, v9}, $LAUNCH_COROUTINE_434
    :no_night_mode
    ${koinInstance(koinTypes434, "ll6", "v7")}
    ${koinInstance(koinTypes434, "kg", "v8")}
    ${koinInstance(koinTypes434, "sni", "v9")}
    ${koinInstance(koinTypes434, "vz", "v10")}
    new-instance v5, Llp0;
    move-object v6, p0
    invoke-direct/range {v5 .. v10}, Llp0;-><init>(${APPLICATION_CLASS}Lll6;Lkg;Lsni;Lvz;)V
    move-object v11, v10
    move-object v12, v5
    check-cast v8, Lqg;
    iget-object v13, v8, Lqg;->f:Lscf;
    new-instance v14, Lt1;
    const/16 v0, 0xd
    invoke-direct {v14, v13, v0}, Lt1;-><init>(Ljava/lang/Object;B)V
    move-object v5, v9
    new-instance v3, Lu;
    const/4 v4, 0x1
    const-class v6, Lsni;
    const-string v7, "setAccountIdentity"
    const-string v8, "setAccountIdentity(Ljava/lang/String;)V"
    const/4 v9, 0x0
    const/16 v10, 0x19
    invoke-direct/range {v3 .. v10}, Lu;-><init>(ILjava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;IB)V
    iget-object v0, v11, Lvz;->b:Ljava/lang/Object;
    monitor-enter v0
    :identity_start
    iget-object v1, v11, Lvz;->a:Ljava/lang/Object;
    monitor-enter v1
    :identity_end
    .catchall {:identity_start .. :identity_end} :release_identity
    :source_start
    iput-object v14, v11, Lvz;->f:Lt1;
    monitor-exit v1
    :source_end
    .catchall {:source_start .. :source_end} :release_source
    :sink_start
    iput-object v3, v11, Lvz;->g:Lu;
    iput-boolean v9, v11, Lvz;->h:Z
    monitor-exit v0
    :sink_end
    .catchall {:sink_start .. :sink_end} :release_identity
    goto :identity_ready
    :release_source
    move-exception v4
    monitor-exit v1
    :release_source_end
    .catchall {:release_source .. :release_source_end} :release_identity
    monitor-exit v0
    throw v4
    :release_identity
    move-exception v4
    monitor-exit v0
    throw v4
    :identity_ready
    invoke-static {}, Ljava/lang/Thread;->getDefaultUncaughtExceptionHandler()$EXCEPTION_HANDLER
    move-result-object v1
    if-eqz v1, :keep_handler
    new-instance v7, Lo75;
    const/4 v8, 0x1
    invoke-direct {v7, v1, v8}, Lo75;-><init>(${EXCEPTION_HANDLER}B)V
    invoke-static {v7}, Ljava/lang/Thread;->setDefaultUncaughtExceptionHandler($EXCEPTION_HANDLER)V
    :keep_handler
    iget-object v6, v12, Llp0;->d:Ljv9;
    invoke-interface {v6}, Ljv9;->getValue()Ljava/lang/Object;
    move-result-object v6
    check-cast v6, Lu14;
    new-instance v7, Lzn;
    const/4 v9, 0x3
    invoke-direct {v7, v12, v13, v2, v9}, Lzn;-><init>(Ljava/lang/Object;Ljava/lang/Object;Lfz3;B)V
    invoke-static {v6, v2, v2, v7, v9}, $LAUNCH_COROUTINE_434
    invoke-static {}, Lbv6;->l()V
    invoke-static {}, Lbv6;->m()V
    invoke-static {}, Lbv6;->n()V
    invoke-static {}, Laoi;->i()V
    invoke-static {}, Laoi;->j()V
    sget-object v0, Ltk0;->c:Ljava/util/concurrent/ScheduledThreadPoolExecutor;
    invoke-static {p0, v2}, Lvp5;->k(Landroid/app/Application;Ljava/lang/String;)V
    :done
    return-void
"""

private val mainActivityOnCreate434 = """
    if-eqz p1, :no_intents
    const-string v1, "state_pending_intents"
    sget v0, $BUILD_VERSION->SDK_INT:I
    const/16 v2, 0x22
    if-lt v0, v2, :untyped_intents
    const-class v2, Landroid/content/Intent;
    invoke-static {p1, v1, v2}, Llb;->k(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/util/ArrayList;
    move-result-object v1
    goto :have_intents
    :untyped_intents
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getParcelableArrayList(Ljava/lang/String;)Ljava/util/ArrayList;
    move-result-object v1
    :have_intents
    if-nez v1, :intents_ready
    :no_intents
    sget-object v1, Lwh6;->a:Lwh6;
    :intents_ready
    const/4 v2, 0x0
    const/4 v3, 0x0
    if-eqz p1, :launch_ready
    const-string v4, "state_launch_owner"
    invoke-virtual {p1, v4}, Landroid/os/BaseBundle;->getString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2
    const-string v4, "state_direct_link"
    invoke-virtual {p1, v4}, Landroid/os/BaseBundle;->getBoolean(Ljava/lang/String;)Z
    move-result v3
    :launch_ready
    new-instance v4, Lgza;
    const/4 v5, 0x1
    invoke-direct {v4, v5}, Lgza;-><init>(B)V
    new-instance v0, Lk1b;
    invoke-direct {v0, v1, v2, v3, v4}, Lk1b;-><init>(Ljava/util/List;Ljava/lang/String;ZLgza;)V
    iput-object v0, p0, $MAIN_ACTIVITY_CLASS->P:Lk1b;
    if-eqz p1, :new_launch
    const-string v0, "state_course_practice_session"
    invoke-virtual {p1, v0}, Landroid/os/BaseBundle;->getString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    goto :have_session
    :new_launch
    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    invoke-virtual {p0, v0}, $MAIN_ACTIVITY_CLASS->O(Landroid/content/Intent;)V
    const/4 v1, 0x0
    :have_session
    iput-object v1, p0, $MAIN_ACTIVITY_CLASS->Z:Ljava/lang/String;
    iget-object v0, p0, $MAIN_ACTIVITY_CLASS->W:Ljv9;
    invoke-interface {v0}, Ljv9;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lso0;
    if-eqz v1, :session_ready
    iget-object v2, v0, Lso0;->e:Lei3;
    invoke-virtual {v0}, Lso0;->c()Ljava/lang/String;
    move-result-object v0
    iget-object v3, v2, Lei3;->b:Ljava/lang/Object;
    if-nez v3, :session_ready
    invoke-static {v0, v1}, Lh49;->q(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :session_ready
    iput-object v1, v2, Lei3;->f:Ljava/lang/Object;
    :session_ready
    invoke-super {p0, p1}, Ls91;->onCreate(Landroid/os/Bundle;)V
    return-void
"""

private val annualReviewOnReceive434 = """
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
    move-result-object v0
    sget-object v1, $ANNUAL_REVIEW_RECEIVER_CLASS->a:Ljava/lang/String;
    invoke-static {v0, v1}, Lh49;->q(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :done
    const-string v0, "revision"
    invoke-virtual {p2, v0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :done
    invoke-static {p2}, Lgd0;->c(Landroid/content/Intent;)Landroid/content/ComponentName;
    move-result-object v6
    if-eqz v6, :done
    const-wide/16 v1, -0x1
    invoke-virtual {p2, v0, v1, v2}, Landroid/content/Intent;->getLongExtra(Ljava/lang/String;J)J
    move-result-wide v2
    invoke-virtual {p0}, Landroid/content/BroadcastReceiver;->goAsync()$PENDING_RESULT
    move-result-object v5
    sget-object v0, Ll46;->a:Lgv5;
    sget-object v0, Le1b;->a:Lof8;
    iget-object v0, v0, Lof8;->d:Lof8;
    invoke-static {v0}, Lhk0;->g(Ll14;)Laz3;
    move-result-object v8
    new-instance v0, Lfd0;
    move-object v1, p0
    move-object v4, p1
    const/4 v7, 0x0
    invoke-direct/range {v0 .. v7}, Lfd0;-><init>(${ANNUAL_REVIEW_RECEIVER_CLASS}JLandroid/content/Context;${PENDING_RESULT}Landroid/content/ComponentName;Lfz3;)V
    const/4 v9, 0x3
    invoke-static {v8, v7, v7, v0, v9}, $LAUNCH_COROUTINE_434
    :done
    return-void
"""

private val reminderDismissOnReceive428 = """
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    const-string p0, "course_practice_reminder_session_id"
    invoke-virtual {p2, p0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object p0
    if-eqz p0, :done
    sget-object p1, Lpc3;->e:Ltc3;
    if-eqz p1, :not_started
    iget-object p1, p1, Ltc3;->d:Ljava/lang/Object;
    check-cast p1, Lq2g;
    iget-object p1, p1, Lq2g;->e:Ljava/lang/Object;
    check-cast p1, Litf;
    const-class p2, Lkl0;
    invoke-static {p2}, Lr4f;->a(Ljava/lang/Class;)Lc83;
    move-result-object p2
    const/4 v0, 0x0
    invoke-virtual {p1, p2, v0, v0}, Litf;->e(Lc83;Lhnc;Lcwe;)Ljava/lang/Object;
    move-result-object p1
    check-cast p1, Lkl0;
    iget-object p2, p1, Lkl0;->e:Ltc3;
    invoke-virtual {p1}, Lkl0;->c()Ljava/lang/String;
    move-result-object v0
    if-eqz v0, :session_shown
    invoke-virtual {v0, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :done
    :session_shown
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    iget-object v0, p2, Ltc3;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/String;
    if-eqz v0, :store_session
    invoke-static {v0, p0}, Lcw8;->q(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :compare_session
    :store_session
    iput-object p0, p2, Ltc3;->f:Ljava/lang/Object;
    :compare_session
    iget-object v0, p2, Ltc3;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/String;
    invoke-static {v0, p0}, Lcw8;->q(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result p0
    if-nez p0, :dismiss
    iget-object p0, p2, Ltc3;->b:Ljava/lang/Object;
    check-cast p0, Ljava/lang/String;
    if-eqz p0, :dismiss
    :done
    return-void
    :dismiss
    invoke-virtual {p1}, Lkl0;->d()V
    return-void
    :not_started
    const-string p0, "KoinApplication has not been started"
    invoke-static {p0}, Lrh0;->h(Ljava/lang/String;)V
    return-void
"""

private class LifecycleBuild(
    val referencedTypes: List<String>,
    val restoredMethods: List<RestoredMethod>,
    val finishingActivityTypes: List<String>,
)

private val lifecycleBuildsByVersionCode = mapOf(
    "692" to LifecycleBuild(
        referencedTypes428,
        listOf(
            RestoredMethod(APPLICATION_CLASS, "onCreate", APPLICATION_428_REGISTER_COUNT, applicationOnCreate428),
            RestoredMethod(
                REMINDER_DISMISS_RECEIVER_CLASS,
                "onReceive",
                REMINDER_DISMISS_RECEIVER_REGISTER_COUNT,
                reminderDismissOnReceive428,
            ),
        ),
        finishingActivityTypes + PLAY_CORE_DIALOG_CLASS,
    ),
    "698" to LifecycleBuild(
        referencedTypes434,
        listOf(
            RestoredMethod(APPLICATION_CLASS, "onCreate", APPLICATION_434_REGISTER_COUNT, applicationOnCreate434),
            RestoredMethod(MAIN_ACTIVITY_CLASS, "onCreate", MAIN_ACTIVITY_REGISTER_COUNT, mainActivityOnCreate434),
            RestoredMethod(
                ANNUAL_REVIEW_RECEIVER_CLASS,
                "onReceive",
                ANNUAL_REVIEW_RECEIVER_REGISTER_COUNT,
                annualReviewOnReceive434,
            ),
        ),
        finishingActivityTypes,
    ),
)

val restoreLifecyclePatch = patch {
    compatibleWith(AppCompatibilities.LINGODEER)

    dependsOn(removePairipVirtualizationPatch)

    execute {
        val versionCode = packageMetadata.versionCode
        val build = lifecycleBuildsByVersionCode[versionCode]
            ?: throw PatchException("LingoDeer build $versionCode has no restored lifecycle methods")
        build.referencedTypes.forEach { classDefBy(it) }

        restoreVirtualizedMethods(build.restoredMethods)

        val hiddenActivity = mutableClassDefBy(HIDDEN_ACTIVITY_CLASS)
        hiddenActivity.replaceVirtualizedMethod(
            "onCreate",
            HIDDEN_ACTIVITY_REGISTER_COUNT,
            hiddenActivityOnCreate(hiddenActivity),
        )

        build.finishingActivityTypes.forEach { type ->
            val activity = mutableClassDefBy(type)
            activity.replaceVirtualizedMethod(
                "onCreate",
                FINISHING_ACTIVITY_REGISTER_COUNT,
                """
                    invoke-super {p0, p1}, ${activity.superclass}->onCreate(Landroid/os/Bundle;)V
                    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                    return-void
                """,
            )
        }
    }
}
