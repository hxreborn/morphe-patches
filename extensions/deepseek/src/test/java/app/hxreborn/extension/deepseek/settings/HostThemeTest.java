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
package app.hxreborn.extension.deepseek.settings;

import org.junit.Assert;
import org.junit.Test;

public final class HostThemeTest {

    private static final int UNKNOWN_CHOICE = 99;

    @Test
    public void forceDarkWhenSavedChoiceIsDark() {
        Assert.assertTrue(HostTheme.isDark(HostTheme.DARK, false));
    }

    @Test
    public void forceLightWhenSavedChoiceIsLight() {
        Assert.assertFalse(HostTheme.isDark(HostTheme.LIGHT, true));
    }

    @Test
    public void followSystemDarkWhenSavedChoiceFollowsSystem() {
        Assert.assertTrue(HostTheme.isDark(HostTheme.FOLLOW_SYSTEM, true));
    }

    @Test
    public void followSystemLightWhenSavedChoiceFollowsSystem() {
        Assert.assertFalse(HostTheme.isDark(HostTheme.FOLLOW_SYSTEM, false));
    }

    @Test
    public void followSystemWhenSavedChoiceIsUnknown() {
        Assert.assertTrue(HostTheme.isDark(UNKNOWN_CHOICE, true));
        Assert.assertFalse(HostTheme.isDark(UNKNOWN_CHOICE, false));
    }

}
