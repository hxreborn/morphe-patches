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
package app.hxreborn.extension.protonvpn.settings;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.view.View;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.AppSettings;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;

@SuppressWarnings("unused")
public final class VpnSettings implements AppSettings {

    public static final String LOG_TAG = "hxProtonVpn";

    public static boolean removeServerChangeDelay() {
        return false;
    }

    public static boolean unlockSplitTunneling() {
        return false;
    }

    public static boolean splitTunnelingRules() {
        return false;
    }

    public static boolean pauseVpn() {
        return false;
    }

    public static boolean unlockLanConnections() {
        return false;
    }

    public static boolean unlockCustomDns() {
        return false;
    }

    public static boolean unlockNetShield() {
        return false;
    }

    public static boolean unlockConnectionPreferences() {
        return false;
    }

    public static boolean unlockProfiles() {
        return false;
    }

    public static boolean showFreeServerLocations() {
        return false;
    }

    public static boolean disableTelemetry() {
        return false;
    }

    public static boolean enableGuestMode() {
        return false;
    }

    public static boolean hideUpdateAndFeedbackPrompts() {
        return false;
    }

    public static boolean hideRealIpAddress() {
        return false;
    }

    public static boolean hideCountry() {
        return false;
    }

    public static boolean warnWhenVpnDisconnects() {
        return false;
    }

    public static boolean connectOnWifi() {
        return false;
    }

    public static boolean reconnectWhenStuck() {
        return false;
    }

    public static boolean sortServers() {
        return false;
    }

    public static String removeServerChangeDelayName() {
        return null;
    }

    public static String unlockSplitTunnelingName() {
        return null;
    }

    public static String splitTunnelingRulesName() {
        return null;
    }

    public static String pauseVpnName() {
        return null;
    }

    public static String unlockLanConnectionsName() {
        return null;
    }

    public static String unlockCustomDnsName() {
        return null;
    }

    public static String unlockNetShieldName() {
        return null;
    }

    public static String unlockConnectionPreferencesName() {
        return null;
    }

    public static String unlockProfilesName() {
        return null;
    }

    public static String showFreeServerLocationsName() {
        return null;
    }

    public static String disableTelemetryName() {
        return null;
    }

    public static String enableGuestModeName() {
        return null;
    }

    public static String hideUpdateAndFeedbackPromptsName() {
        return null;
    }

    public static String hideUpdateAndFeedbackPromptsDescription() {
        return null;
    }

    public static String hideRealIpAddressName() {
        return null;
    }

    public static String hideRealIpAddressDescription() {
        return null;
    }

    public static String hideCountryName() {
        return null;
    }

    public static String warnWhenVpnDisconnectsName() {
        return null;
    }

    public static String warnWhenVpnDisconnectsDescription() {
        return null;
    }

    public static String connectOnWifiName() {
        return null;
    }

    public static String reconnectWhenStuckName() {
        return null;
    }

    public static String reconnectWhenStuckDescription() {
        return null;
    }

    public static String sortServersName() {
        return null;
    }

    public static String sortServersDescription() {
        return null;
    }

    @Override
    public void generalRows(SettingsScreen screen, List<View> rows) {
        addSplitTunnelingRuleRows(screen, rows);
        addPauseVpnRows(screen, rows);
        addConnectOnWifiRows(screen, rows);
        addStuckReconnectRow(screen, rows);
        addDisconnectWarningRow(screen, rows);
        addServerSortingRow(screen, rows);
        addPromptRows(screen, rows);
        addRealIpAddressRow(screen, rows);
        addCountryRows(screen, rows);
    }

    public static void addSplitTunnelingRuleRows(SettingsScreen screen, List<View> rows) {
    }

    public static void addPauseVpnRows(SettingsScreen screen, List<View> rows) {
    }

    public static void addConnectOnWifiRows(SettingsScreen screen, List<View> rows) {
    }

    public static void addStuckReconnectRow(SettingsScreen screen, List<View> rows) {
    }

    public static void addDisconnectWarningRow(SettingsScreen screen, List<View> rows) {
    }

    public static void addServerSortingRow(SettingsScreen screen, List<View> rows) {
    }

    public static void addPromptRows(SettingsScreen screen, List<View> rows) {
    }

    public static void addRealIpAddressRow(SettingsScreen screen, List<View> rows) {
    }

    public static void addCountryRows(SettingsScreen screen, List<View> rows) {
    }

    @Override
    public void layoutRows(SettingsScreen screen, List<View> rows) {
    }

    @Override
    public int darkButtonColor() {
        return AccentColor.STOCK_LIGHT_ACCENT;
    }

    @Override
    public String generalSummary() {
        return "Split tunneling, pause, Wi-Fi, reconnect, disconnect warning, servers, prompts, IP address and country";
    }

    @Override
    public String layoutSummary() {
        return "Floating navigation bar settings";
    }

    @Override
    public boolean hasLayoutComponents() {
        return false;
    }

    @Override
    public Map<String, String> appliedPatchIcons() {
        final Map<String, String> icons = new LinkedHashMap<>();
        if (removeServerChangeDelay()) {
            icons.put(removeServerChangeDelayName(), PatchesIcons.FAST_FORWARD);
        }
        if (unlockSplitTunneling()) {
            icons.put(unlockSplitTunnelingName(), PatchesIcons.CALL_SPLIT);
        }
        if (splitTunnelingRules()) {
            icons.put(splitTunnelingRulesName(), PatchesIcons.ALT_ROUTE);
        }
        if (unlockLanConnections()) {
            icons.put(unlockLanConnectionsName(), PatchesIcons.LAN);
        }
        if (unlockCustomDns()) {
            icons.put(unlockCustomDnsName(), PatchesIcons.DNS);
        }
        if (unlockNetShield()) {
            icons.put(unlockNetShieldName(), PatchesIcons.SHIELD);
        }
        if (unlockConnectionPreferences()) {
            icons.put(unlockConnectionPreferencesName(), PatchesIcons.SETTINGS_ETHERNET);
        }
        if (unlockProfiles()) {
            icons.put(unlockProfilesName(), PatchesIcons.FOLDER_SPECIAL);
        }
        if (showFreeServerLocations()) {
            icons.put(showFreeServerLocationsName(), PatchesIcons.PUBLIC);
        }
        if (disableTelemetry()) {
            icons.put(disableTelemetryName(), PatchesIcons.PRIVACY_TIP);
        }
        if (enableGuestMode()) {
            icons.put(enableGuestModeName(), PatchesIcons.PERSON);
        }
        if (pauseVpn()) {
            icons.put(pauseVpnName(), PatchesIcons.MORE_TIME);
        }
        if (hideUpdateAndFeedbackPrompts()) {
            icons.put(hideUpdateAndFeedbackPromptsName(), PatchesIcons.VISIBILITY_OFF);
        }
        if (hideRealIpAddress()) {
            icons.put(hideRealIpAddressName(), PatchesIcons.LOCATION_OFF);
        }
        if (hideCountry()) {
            icons.put(hideCountryName(), PatchesIcons.BLUR_ON);
        }
        if (warnWhenVpnDisconnects()) {
            icons.put(warnWhenVpnDisconnectsName(), PatchesIcons.NOTIFICATIONS);
        }
        if (connectOnWifi()) {
            icons.put(connectOnWifiName(), PatchesIcons.WIFI);
        }
        if (reconnectWhenStuck()) {
            icons.put(reconnectWhenStuckName(), PatchesIcons.PROGRESS_ACTIVITY);
        }
        if (sortServers()) {
            icons.put(sortServersName(), PatchesIcons.SORT);
        }
        return icons;
    }

}
