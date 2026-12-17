/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.usavpn.misc.pairip

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.RestoredMethod
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.pairip.restoreVirtualizedMethods
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.extension.sharedUnlockPremiumExtensionPatch

internal const val APP = "Lcom/vpn/lib/App;"
internal const val SPLASH = "Lcom/vpn/lib/feature/splash/SplashActivity;"
internal const val PREPARING_STEPS = "Lcom/vpn/lib/feature/splash/SplashActivity\$PreparingSteps;"
internal const val NAVIGATION = "Lcom/vpn/lib/feature/naviagation/NavigationActivity;"
internal const val STATUS_SERVICE = "Lcom/vpn/lib/status/VpnStatusService;"
internal const val LAUNCH_VPN = "Lde/blinkt/openvpn/LaunchVPN;"
internal const val SETTINGS = "Lcom/vpn/lib/SettingPreferences;"
internal const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"
internal const val FIND_VIEW = "Landroidx/appcompat/app/AppCompatActivity;->findViewById(I)Landroid/view/View;"

private const val INDIA_APP = "Lindia/vpn_tap2free/MyApp;"

private const val INMOBI_AD_ACTIVITY = "Lcom/inmobi/ads/rendering/InMobiAdActivity;"

private const val ON_CREATE = "onCreate"
private const val ON_RESUME = "onResume"
private const val ON_RECEIVE = "onReceive"
private const val ON_START_COMMAND = "onStartCommand"

private const val FINISH_ON_CREATE = """
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
    return-void
"""

private const val FINISH_ON_RESUME = """
    invoke-super {p0}, Landroidx/fragment/app/FragmentActivity;->onResume()V
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
    return-void
"""

private const val IGNORE_BROADCAST = "return-void"

private fun callActivitySuper(name: String) = """
    invoke-super {p0}, Landroid/app/Activity;->$name()V
    return-void
"""

internal fun resourceIdHex(type: ResourceType, name: String) = "0x" + resourceId(type, name).toString(16)

internal fun stringId(name: String) = resourceIdHex(ResourceType.STRING, name)

internal fun viewId(name: String) = resourceIdHex(ResourceType.ID, name)

private fun restoredMethods(landscapeInsetsCall: String) = listOf(
    RestoredMethod(APP, ON_CREATE, 6, appOnCreate()),
    RestoredMethod(SPLASH, ON_CREATE, 12, splashOnCreate()),
    RestoredMethod(NAVIGATION, ON_CREATE, 9, navigationOnCreate(landscapeInsetsCall)),
    RestoredMethod(
        "Lcom/vpn/lib/feature/paywall/PaywallActivity;", ON_CREATE, 2,
        """
            invoke-static {p0}, Ldagger/android/AndroidInjection;->a(Landroid/app/Activity;)V
            invoke-super {p0, p1}, Landroidx/fragment/app/FragmentActivity;->onCreate(Landroid/os/Bundle;)V
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
        """,
    ),
    RestoredMethod(STATUS_SERVICE, ON_START_COMMAND, 11, statusServiceOnStartCommand()),
    RestoredMethod(LAUNCH_VPN, ON_CREATE, 8, launchVpnOnCreate()),
    RestoredMethod("Lcom/android/billingclient/api/ProxyBillingActivity;", ON_CREATE, 2, FINISH_ON_CREATE),
    RestoredMethod(
        "Lcom/android/billingclient/api/ProxyBillingActivityV2;", ON_CREATE, 2,
        """
            invoke-super {p0, p1}, Landroidx/activity/ComponentActivity;->onCreate(Landroid/os/Bundle;)V
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
        """,
    ),
    RestoredMethod("Lcom/android/billingclient/api/zzy;", ON_RECEIVE, 3, IGNORE_BROADCAST),
    RestoredMethod("Lcom/google/firebase/auth/internal/GenericIdpActivity;", ON_RESUME, 1, FINISH_ON_RESUME),
    RestoredMethod("Lcom/google/firebase/auth/internal/RecaptchaActivity;", ON_RESUME, 1, FINISH_ON_RESUME),
    RestoredMethod(INMOBI_AD_ACTIVITY, ON_CREATE, 2, FINISH_ON_CREATE),
    RestoredMethod(INMOBI_AD_ACTIVITY, "onStart", 1, callActivitySuper("onStart")),
    RestoredMethod(INMOBI_AD_ACTIVITY, ON_RESUME, 1, callActivitySuper("onResume")),
    RestoredMethod(INMOBI_AD_ACTIVITY, "onDestroy", 1, callActivitySuper("onDestroy")),
    RestoredMethod("Lcom/vungle/ads/internal/ui/l;", ON_CREATE, 2, FINISH_ON_CREATE),
    RestoredMethod("Landroidx/media3/common/util/NetworkTypeObserver\$Receiver;", ON_RECEIVE, 3, IGNORE_BROADCAST),
    RestoredMethod("Landroidx/profileinstaller/ProfileInstallReceiver;", ON_RECEIVE, 3, IGNORE_BROADCAST),
    RestoredMethod(
        "Landroidx/media3/exoplayer/offline/DownloadService;", ON_START_COMMAND, 4,
        """
            invoke-virtual {p0}, Landroid/app/Service;->stopSelf()V
            const/4 v0, 0x2
            return v0
        """,
    ),
)

private val INDIA_APP_RESTORED_METHODS = listOf(
    RestoredMethod(
        INDIA_APP, ON_CREATE, 2,
        """
            invoke-super {p0}, $APP->onCreate()V
            sput-object p0, $APP->G:$APP
            invoke-virtual {p0}, $INDIA_APP->m()V
            invoke-static {}, Lcom/vpn/lib/injection/DaggerAppComponent;->a()Lcom/vpn/lib/injection/AppComponent${'$'}Builder;
            move-result-object v0
            invoke-interface {v0, p0}, Lcom/vpn/lib/injection/AppComponent${'$'}Builder;->a($APP)Lcom/vpn/lib/injection/AppComponent${'$'}Builder;
            invoke-interface {v0}, Lcom/vpn/lib/injection/AppComponent${'$'}Builder;->build()Lcom/vpn/lib/injection/DaggerAppComponent;
            move-result-object v0
            invoke-virtual {v0, p0}, Lcom/vpn/lib/injection/DaggerAppComponent;->c($APP)V
            return-void
        """,
    ),
)

private val USA_VPN_RESTORED_METHODS = listOf(
    RestoredMethod("Lde/blinkt/openvpn/NetworkChangeReceiver;", ON_RECEIVE, 3, IGNORE_BROADCAST),
    RestoredMethod(
        "Lcom/vpn/lib/notification/VpnRefreshTimerDismissReceiver;", ON_RECEIVE, 3,
        """
            invoke-static {p1}, Lcom/vpn/lib/notification/VpnRefreshTimerNotification;->a(Landroid/content/Context;)V
            return-void
        """,
    ),
    RestoredMethod(
        "Lde/blinkt/openvpn/api/AppRestrictions${'$'}1;", ON_RECEIVE, 3,
        """
            iget-object p2, p0, Lde/blinkt/openvpn/api/AppRestrictions${'$'}1;->this${'$'}0:Lde/blinkt/openvpn/api/AppRestrictions;
            invoke-static {p2, p1}, Lde/blinkt/openvpn/api/AppRestrictions;->a(Lde/blinkt/openvpn/api/AppRestrictions;Landroid/content/Context;)V
            return-void
        """,
    ),
    RestoredMethod(
        "Lcom/github/shadowsocks/utils/UtilsKt${'$'}broadcastReceiver${'$'}1;", ON_RECEIVE, 4,
        """
            iget-object v0, p0, Lcom/github/shadowsocks/utils/UtilsKt${'$'}broadcastReceiver${'$'}1;->a:Lkotlin/jvm/functions/Function2;
            invoke-interface {v0, p1, p2}, Lkotlin/jvm/functions/Function2;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            return-void
        """,
    ),
    RestoredMethod(
        "Lcom/github/shadowsocks/utils/DirectBoot;", ON_RECEIVE, 4,
        """
            invoke-virtual {p0}, Lcom/github/shadowsocks/utils/DirectBoot;->b()V
            invoke-static {}, Lcom/github/shadowsocks/Core;->a()Landroid/app/Application;
            move-result-object p1
            invoke-virtual {p1, p0}, Landroid/content/Context;->unregisterReceiver(Landroid/content/BroadcastReceiver;)V
            const/4 p1, 0x0
            sput-boolean p1, Lcom/github/shadowsocks/utils/DirectBoot;->c:Z
            return-void
        """,
    ),
)

val restoreVirtualizedMethodsPatch = patch {
    dependsOn(sharedUnlockPremiumExtensionPatch)
    compatibleWith(AppCompatibilities.USA_VPN, AppCompatibilities.VPN_INDIA)

    dependsOn(removePairipVirtualizationPatch)

    execute {
        if (packageMetadata.packageName == AppCompatibilities.USA_VPN.packageName) {
            restoreVirtualizedMethods(USA_VPN_RESTORED_METHODS)
            return@execute
        }

        checkMergedLambdaBindings()
        val landscapeInsets = LandscapeInsetsFingerprint.originalMethod
        val landscapeInsetsCall = when (landscapeInsets.parameterTypes.map { it.toString() }) {
            emptyList<String>() -> "invoke-virtual {p0}, ${descriptor(landscapeInsets)}"
            listOf("Ljava/lang/Boolean;") -> """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-virtual {p0, v0}, ${descriptor(landscapeInsets)}
            """
            else -> throw PatchException("Unexpected landscape insets parameters: ${landscapeInsets.parameterTypes}")
        }
        restoreVirtualizedMethods(restoredMethods(landscapeInsetsCall) + INDIA_APP_RESTORED_METHODS)
    }
}
