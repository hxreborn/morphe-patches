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
package app.hxreborn.extension.protonmail.launchericon;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 29)
public final class LauncherIconsTest {

    private static final int ENABLED = PackageManager.COMPONENT_ENABLED_STATE_ENABLED;

    private static final int DISABLED = PackageManager.COMPONENT_ENABLED_STATE_DISABLED;

    private static final String WEATHER = "ch.protonmail.android.RoutingWeather";

    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void freshInstallShowsTheDefaultIcon() {
        assertEquals(LauncherIcon.DEFAULT, LauncherIcons.current(this.context));
        assertFalse(LauncherIcons.isDiscreetIconOn(this.context));
    }

    @Test
    public void selectShowsOnlyTheChosenIcon() {
        assertTrue(LauncherIcons.select(this.context, LauncherIcon.DARK));
        assertTrue(LauncherIcons.select(this.context, LauncherIcon.BLACK));

        assertEquals(LauncherIcon.BLACK, LauncherIcons.current(this.context));
        assertEquals(DISABLED, state(LauncherIcon.DARK.component));
        assertEquals(DISABLED, state(LauncherIcon.DEFAULT.component));
    }

    @Test
    public void turningTheDiscreetIconOnHidesTheChosenIcon() {
        LauncherIcons.select(this.context, LauncherIcon.DARK);

        turnDiscreetIconOn();

        assertTrue(LauncherIcons.isDiscreetIconOn(this.context));
        assertNull(LauncherIcons.current(this.context));
        assertEquals(ENABLED, state(WEATHER));
    }

    @Test
    public void selectLeavesTheDiscreetIconAlone() {
        turnDiscreetIconOn();

        assertFalse(LauncherIcons.select(this.context, LauncherIcon.PURPLE));

        assertNull(LauncherIcons.current(this.context));
        assertEquals(ENABLED, state(WEATHER));
    }

    @Test
    public void turningTheDiscreetIconOffShowsTheDefaultIcon() {
        LauncherIcons.select(this.context, LauncherIcon.DARK);
        turnDiscreetIconOn();

        setHostIcon(WEATHER, DISABLED);
        setHostIcon(LauncherIcons.HOST_ENTRY, ENABLED);

        assertEquals(LauncherIcon.DEFAULT, LauncherIcons.current(this.context));
    }

    @Test
    public void discreetIconFromAnEarlierBuildHidesTheDefaultIcon() {
        this.context.getPackageManager()
            .setComponentEnabledSetting(component(LauncherIcons.HOST_ENTRY), DISABLED, PackageManager.DONT_KILL_APP);

        LauncherIcons.followHostEntry(this.context);

        assertNull(LauncherIcons.current(this.context));
    }

    @Test
    public void followingTheHostEntryKeepsTheChosenIcon() {
        LauncherIcons.select(this.context, LauncherIcon.PURPLE);

        LauncherIcons.followHostEntry(this.context);

        assertEquals(LauncherIcon.PURPLE, LauncherIcons.current(this.context));
    }

    @Test
    public void resetRestoresTheDefaultIconButKeepsTheDiscreetOne() {
        LauncherIcons.select(this.context, LauncherIcon.DARK);
        assertTrue(LauncherIcons.restoreDefault(this.context));
        assertEquals(LauncherIcon.DEFAULT, LauncherIcons.current(this.context));

        turnDiscreetIconOn();
        assertTrue(LauncherIcons.restoreDefault(this.context));
        assertNull(LauncherIcons.current(this.context));
    }

    @Test
    public void missingAliasHasNoPreview() {
        assertNull(LauncherIcons.preview(this.context, LauncherIcon.DARK));
    }

    private void turnDiscreetIconOn() {
        setHostIcon(LauncherIcons.HOST_ENTRY, DISABLED);
        setHostIcon(WEATHER, ENABLED);
    }

    private void setHostIcon(String className, int state) {
        LauncherIcons.setHostIcon(this.context.getPackageManager(), component(className), state,
                PackageManager.DONT_KILL_APP);
    }

    private int state(String className) {
        return this.context.getPackageManager().getComponentEnabledSetting(component(className));
    }

    private ComponentName component(String className) {
        return new ComponentName(this.context.getPackageName(), className);
    }

}
