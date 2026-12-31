/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.proton;

import android.content.Context;
import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.loading.LoadingIndicator;
import app.hxreborn.extension.proton.materialswitch.MaterialSwitches;
import app.hxreborn.extension.proton.settings.AppSettings;
import app.hxreborn.extension.proton.settings.AppSettingsBinding;
import app.hxreborn.extension.proton.settings.AppliedPatches;
import app.hxreborn.extension.proton.theme.AmoledTheme;
import app.hxreborn.extension.proton.upselling.UpsellingVisibility;
import app.hxreborn.extension.protonmail.settings.MailSettings;
import app.hxreborn.extension.protonauthenticator.settings.AuthenticatorSettings;
import app.hxreborn.extension.protonpass.settings.PassSettings;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.morphe.extension.shared.Utils;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

public final class PatchedBuild {

    private PatchedBuild() {

    }

    public static Context useApplicationContext() {
        final Context context = RuntimeEnvironment.getApplication();
        Utils.setContext(context);
        return context;
    }

    public static void setAccentPreset(String preset) {
        AccentColor.setPreset(preset);
    }

    public static void setAmoledEnabled(boolean enabled) {
        AmoledTheme.setEnabled(enabled);
    }

    public static void setDimRaisedSurfacesEnabled(boolean enabled) {
        AmoledTheme.setDimRaisedSurfacesEnabled(enabled);
    }

    public static void setUpgradePromotionsHidden(boolean hidden) {
        UpsellingVisibility.setHidden(hidden);
    }

    public static void setMaterialSwitchesEnabled(boolean enabled) {
        MaterialSwitches.setEnabled(enabled);
    }

    public static void setLoadingIndicatorEnabled(boolean enabled) {
        LoadingIndicator.setEnabled(enabled);
    }

    @Implements(AppSettingsBinding.class)
    @SuppressWarnings("unused")
    public static final class MailBinding {

        @Implementation
        public static AppSettings current() {
            return new MailSettings();
        }

    }

    @Implements(AppSettingsBinding.class)
    @SuppressWarnings("unused")
    public static final class PassBinding {

        @Implementation
        public static AppSettings current() {
            return new PassSettings();
        }

    }

    @Implements(AppSettingsBinding.class)
    @SuppressWarnings("unused")
    public static final class VpnBinding {

        @Implementation
        public static AppSettings current() {
            return new VpnSettings();
        }

    }

    @Implements(AppSettingsBinding.class)
    @SuppressWarnings("unused")
    public static final class AuthenticatorBinding {

        @Implementation
        public static AppSettings current() {
            return new AuthenticatorSettings();
        }

    }

    @Implements(AmoledTheme.class)
    public static final class Amoled {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @Implements(AccentColor.class)
    public static final class Accent {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @Implements(UpsellingVisibility.class)
    public static final class Upselling {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @Implements(MaterialSwitches.class)
    public static final class Switches {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @Implements(LoadingIndicator.class)
    public static final class Indicator {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class Applied {

        @Implementation
        public static boolean hideUpgradePromotions() {
            return true;
        }

        @Implementation
        public static boolean loadingIndicator() {
            return true;
        }

        @Implementation
        public static boolean floatingNavigationBar() {
            return true;
        }

        @Implementation
        public static String metadata(String key, boolean description) {
            if (description) {
                return "Injected " + key + " description.";
            }
            return switch (key) {
                case AppliedPatches.ACCENT_COLOR -> "Custom accent color";
                case AppliedPatches.AMOLED_DARK_THEME -> "AMOLED dark theme";
                case AppliedPatches.HIDE_UPGRADE_PROMOTIONS -> "Hide upgrade promotions";
                case AppliedPatches.MATERIAL_SWITCHES -> "Material 3 switches";
                case AppliedPatches.LOADING_INDICATOR -> "M3E loading indicator";
                case AppliedPatches.HIDE_LAYOUT_COMPONENTS -> "Hide layout components";
                case AppliedPatches.FLOATING_NAVIGATION_BAR -> "Floating navigation bar";
                default -> null;
            };
        }

    }

    @Implements(MailSettings.class)
    @SuppressWarnings("unused")
    public static final class Mail {

        @Implementation
        public static boolean removeSentFromSignature() {
            return true;
        }

        @Implementation
        public static String removeSentFromSignatureName() {
            return "Remove 'Sent from' signature";
        }

        @Implementation
        public static boolean removeFreeAccountsLimit() {
            return true;
        }

        @Implementation
        public static String removeFreeAccountsLimitName() {
            return "Remove free accounts limit";
        }

        @Implementation
        public static boolean scheduledDeletion() {
            return true;
        }

        @Implementation
        public static String scheduledDeletionName() {
            return "Scheduled Trash and Spam deletion";
        }

        @Implementation
        public static boolean unlockCustomTimePicker() {
            return true;
        }

        @Implementation
        public static String unlockCustomTimePickerName() {
            return "Unlock custom time picker";
        }

        @Implementation
        public static boolean swipeToSwitchAccounts() {
            return true;
        }

        @Implementation
        public static String swipeToSwitchAccountsName() {
            return "Swipe to switch accounts";
        }

        @Implementation
        public static boolean accountNotifications() {
            return true;
        }

        @Implementation
        public static String accountNotificationsName() {
            return "Per-account notifications";
        }

        @Implementation
        public static boolean gmsCoreSupport() {
            return true;
        }

        @Implementation
        public static String gmsCoreSupportName() {
            return "GmsCore support";
        }

        @Implementation
        public static boolean keepListPosition() {
            return true;
        }

        @Implementation
        public static String keepListPositionName() {
            return "Keep list position";
        }

        @Implementation
        public static boolean newestMessageFirst() {
            return true;
        }

        @Implementation
        public static String newestMessageFirstName() {
            return "Show newest message first";
        }

        @Implementation
        public static boolean entireMessage() {
            return true;
        }

        @Implementation
        public static String entireMessageName() {
            return "Always show entire message";
        }

        @Implementation
        public static boolean composerTextSize() {
            return true;
        }

        @Implementation
        public static String composerTextSizeName() {
            return "Keep text size while writing";
        }

        @Implementation
        public static boolean chooseLauncherIcon() {
            return true;
        }

        @Implementation
        public static String chooseLauncherIconName() {
            return "Choose launcher icon";
        }

    }

    @Implements(PassSettings.class)
    @SuppressWarnings("unused")
    public static final class Pass {

        @Implementation
        public static boolean hidePromotionalMessages() {
            return true;
        }

        @Implementation
        public static String hidePromotionalMessagesName() {
            return "Hide promotional messages";
        }

        @Implementation
        public static boolean removeFreeAccountsLimit() {
            return true;
        }

        @Implementation
        public static String removeFreeAccountsLimitName() {
            return "Remove free accounts limit";
        }

        @Implementation
        public static String hideNavigationBarOnScrollName() {
            return "Hide navigation bar on scroll";
        }

    }

    @Implements(VpnSettings.class)
    @SuppressWarnings("unused")
    public static final class Vpn {

        @Implementation
        public static boolean removeServerChangeDelay() {
            return true;
        }

        @Implementation
        public static String removeServerChangeDelayName() {
            return "Remove server change delay";
        }

        @Implementation
        public static boolean unlockSplitTunneling() {
            return true;
        }

        @Implementation
        public static String unlockSplitTunnelingName() {
            return "Unlock split tunneling";
        }

        @Implementation
        public static boolean splitTunnelingRules() {
            return true;
        }

        @Implementation
        public static String splitTunnelingRulesName() {
            return "Split tunneling rules";
        }

        @Implementation
        public static boolean pauseVpn() {
            return true;
        }

        @Implementation
        public static String pauseVpnName() {
            return "Pause VPN";
        }

        @Implementation
        public static boolean hideUpdateAndFeedbackPrompts() {
            return true;
        }

        @Implementation
        public static String hideUpdateAndFeedbackPromptsName() {
            return "Hide update and feedback prompts";
        }

        @Implementation
        public static boolean hideRealIpAddress() {
            return true;
        }

        @Implementation
        public static String hideRealIpAddressName() {
            return "Hide real IP address";
        }

        @Implementation
        public static boolean hideCountry() {
            return true;
        }

        @Implementation
        public static boolean warnWhenVpnDisconnects() {
            return true;
        }

        @Implementation
        public static String hideCountryName() {
            return "Hide country";
        }

        @Implementation
        public static String warnWhenVpnDisconnectsName() {
            return "Warn when VPN disconnects";
        }

        @Implementation
        public static boolean connectOnWifi() {
            return true;
        }

        @Implementation
        public static String connectOnWifiName() {
            return "Connect on Wi-Fi";
        }

        @Implementation
        public static boolean reconnectWhenStuck() {
            return true;
        }

        @Implementation
        public static String reconnectWhenStuckName() {
            return "Reconnect when stuck";
        }

        @Implementation
        public static boolean sortServers() {
            return true;
        }

        @Implementation
        public static String sortServersName() {
            return "Sort servers by latency";
        }

        @Implementation
        public static boolean unlockLanConnections() {
            return true;
        }

        @Implementation
        public static String unlockLanConnectionsName() {
            return "Unlock LAN connections";
        }

        @Implementation
        public static boolean unlockCustomDns() {
            return true;
        }

        @Implementation
        public static String unlockCustomDnsName() {
            return "Unlock custom DNS";
        }

        @Implementation
        public static boolean unlockNetShield() {
            return true;
        }

        @Implementation
        public static String unlockNetShieldName() {
            return "Unlock NetShield";
        }

        @Implementation
        public static boolean unlockConnectionPreferences() {
            return true;
        }

        @Implementation
        public static String unlockConnectionPreferencesName() {
            return "Unlock connection preferences";
        }

        @Implementation
        public static boolean unlockProfiles() {
            return true;
        }

        @Implementation
        public static String unlockProfilesName() {
            return "Unlock profiles";
        }

        @Implementation
        public static boolean showFreeServerLocations() {
            return true;
        }

        @Implementation
        public static String showFreeServerLocationsName() {
            return "Show free server locations";
        }

        @Implementation
        public static boolean disableTelemetry() {
            return true;
        }

        @Implementation
        public static String disableTelemetryName() {
            return "Disable telemetry";
        }

        @Implementation
        public static boolean enableGuestMode() {
            return true;
        }

        @Implementation
        public static String enableGuestModeName() {
            return "Enable guest mode";
        }

    }

}
