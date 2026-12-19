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
package app.hxreborn.extension.deepseek.launchericon;

import android.content.Context;
import android.content.pm.PackageManager;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class LauncherIconsTest {

    private static final int ENABLED = PackageManager.COMPONENT_ENABLED_STATE_ENABLED;

    private static final int DISABLED = PackageManager.COMPONENT_ENABLED_STATE_DISABLED;

    private static final int DEFAULT_STATE = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;

    private static final int DISABLED_USER = PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER;

    private static final int DISABLED_UNTIL_USED = PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED;

    @Test
    public void selectDefaultWhenEveryAliasKeepsItsManifestState() {
        int[] states = { DEFAULT_STATE, DEFAULT_STATE, DEFAULT_STATE, DEFAULT_STATE };

        Assert.assertEquals(LauncherIcon.DEFAULT, LauncherIcons.selectedFrom(states));
    }

    @Test
    public void selectTheEnabledAlias() {
        int[] states = { DISABLED, DEFAULT_STATE, ENABLED, DEFAULT_STATE };

        Assert.assertEquals(LauncherIcon.DARK, LauncherIcons.selectedFrom(states));
    }

    @Test
    public void skipEveryDisabledState() {
        int[] states = { DISABLED, DISABLED_USER, DISABLED_UNTIL_USED, ENABLED };

        Assert.assertEquals(LauncherIcon.BLACK, LauncherIcons.selectedFrom(states));
    }

    @Test
    public void fallBackToDefaultWhenNothingIsEnabled() {
        int[] states = { DISABLED, DISABLED, DISABLED, DISABLED };

        Assert.assertEquals(LauncherIcon.DEFAULT, LauncherIcons.selectedFrom(states));
    }

    @Test
    public void fallBackToDefaultForAnEmptyStateList() {
        Assert.assertEquals(LauncherIcon.DEFAULT, LauncherIcons.selectedFrom(new int[0]));
    }

    @Test
    public void countManifestDefaultStateOnlyForTheDefaultAlias() {
        Assert.assertTrue(LauncherIcons.isEnabled(LauncherIcon.DEFAULT, DEFAULT_STATE));
        Assert.assertFalse(LauncherIcons.isEnabled(LauncherIcon.BLUE, DEFAULT_STATE));
    }

    @Test
    public void enableTheTargetBeforeDisablingTheOthers() {
        LauncherIcon[] order = LauncherIcons.applyOrder(LauncherIcon.DARK);

        Assert.assertArrayEquals(
                new LauncherIcon[] { LauncherIcon.DARK, LauncherIcon.DEFAULT, LauncherIcon.BLUE, LauncherIcon.BLACK },
                order);
    }

    @Test
    public void visitEveryAliasExactlyOnce() {
        for (LauncherIcon target : LauncherIcon.values()) {
            Assert.assertEquals(LauncherIcon.values().length, LauncherIcons.applyOrder(target).length);
            Assert.assertEquals(target, LauncherIcons.applyOrder(target)[0]);
        }
    }

    @Test
    public void keepEveryAliasNameUnderTheHostPackage() {
        for (LauncherIcon icon : LauncherIcon.values()) {
            Assert.assertTrue(icon.component.startsWith("com.deepseek.chat.Hx"));
        }
    }

    @Test
    public void persistTheChosenAliasInPackageManager() {
        Context context = RuntimeEnvironment.getApplication();

        Assert.assertTrue(LauncherIcons.select(context, LauncherIcon.BLUE));

        Assert.assertEquals(LauncherIcon.BLUE, LauncherIcons.current(context));
    }

    @Test
    public void restoreTheDefaultAliasExplicitly() {
        Context context = RuntimeEnvironment.getApplication();
        LauncherIcons.select(context, LauncherIcon.BLACK);

        Assert.assertTrue(LauncherIcons.restoreDefault(context));

        Assert.assertEquals(LauncherIcon.DEFAULT, LauncherIcons.current(context));
    }

    @Test
    public void returnNoPreviewWhenTheAliasIsNotInstalled() {
        Context context = RuntimeEnvironment.getApplication();

        for (LauncherIcon icon : LauncherIcon.values()) {
            Assert.assertNull(LauncherIcons.preview(context, icon));
        }
    }

}
