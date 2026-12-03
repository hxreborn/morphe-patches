/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.duolingo.settings;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@SuppressWarnings("unused")
@Implements(AppliedPatches.class)
public final class EveryPatchApplied {

    @Implementation
    public static boolean unlockPremium() {
        return true;
    }

    @Implementation
    public static boolean disableDynamicAppIcon() {
        return true;
    }

    @Implementation
    public static boolean enableDebugMode() {
        return true;
    }

    @Implementation
    public static boolean unlimitedRampUpTime() {
        return true;
    }

    @Implementation
    public static boolean amoledDarkTheme() {
        return true;
    }

    @Implementation
    public static String unlockPremiumDescription() {
        return "Unlocks Super or Max and keeps energy full. Max Video Call does not work.";
    }

    @Implementation
    public static String unlockPremiumName() {
        return "Unlock premium";
    }

    @Implementation
    public static String disableDynamicAppIconName() {
        return "Disable dynamic app icon";
    }

    @Implementation
    public static String disableDynamicAppIconDescription() {
        return "Keeps the default launcher icon.";
    }

    @Implementation
    public static String enableDebugModeName() {
        return "Enable debug mode";
    }

    @Implementation
    public static String enableDebugModeDescription() {
        return "Injected enableDebugMode description.";
    }

    @Implementation
    public static String unlimitedRampUpTimeName() {
        return "Unlimited RampUp time";
    }

    @Implementation
    public static String unlimitedRampUpTimeDescription() {
        return "Holds the RampUp timer at one hour.";
    }

    @Implementation
    public static String amoledDarkThemeName() {
        return "AMOLED dark theme";
    }

    @Implementation
    public static String amoledDarkThemeDescription() {
        return "Replaces the dark theme background with pure black.";
    }

}
