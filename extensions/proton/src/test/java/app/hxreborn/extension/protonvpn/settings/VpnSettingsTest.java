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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.RecordingSettingsScreen;

@RunWith(RobolectricTestRunner.class)
public final class VpnSettingsTest {

    private final RecordingSettingsScreen screen = new RecordingSettingsScreen();

    @Test
    public void unpatchedBuildListsNoPatch() {
        assertTrue(new VpnSettings().appliedPatchIcons().isEmpty());
    }

    @Test
    @Config(shadows = { PatchedBuild.Vpn.class })
    public void patchedBuildListsTheVpnPatchesInDisplayOrder() {
        assertEquals(Arrays.asList("Remove server change delay", "Unlock split tunneling", "Split tunneling rules",
                "Unlock LAN connections", "Unlock custom DNS", "Unlock NetShield", "Unlock connection preferences",
                "Unlock profiles", "Show free server locations", "Disable telemetry", "Enable guest mode", "Pause VPN",
                "Hide update and feedback prompts", "Hide real IP address", "Hide country", "Warn when VPN disconnects",
                "Connect on Wi-Fi", "Reconnect when stuck", "Sort servers by latency"),
                new ArrayList<>(new VpnSettings().appliedPatchIcons().keySet()));
    }

    @Test
    public void addsNoSettingsRow() {
        final VpnSettings settings = new VpnSettings();

        assertTrue(this.screen.rowsFrom(settings, "account").isEmpty());
        assertTrue(this.screen.rowsFrom(settings, "general").isEmpty());
        assertTrue(this.screen.rowsFrom(settings, "layout").isEmpty());
    }

}
