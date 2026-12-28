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
package app.hxreborn.extension.netanalyzer.host;

import android.app.Activity;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class HostActivityTest {

    @Test
    public void keepsTheRunningScreenWhenASecondLaunchClosesItself() {
        final Activity running = Robolectric.buildActivity(Activity.class).setup().get();
        final Activity secondLaunch = Robolectric.buildActivity(Activity.class).create().get();
        HostActivity.attach(running);
        secondLaunch.finish();

        HostActivity.attach(secondLaunch);

        Assert.assertSame(running, HostActivity.current());
    }

    @Test
    public void followsANewScreenThatStaysOpen() {
        final Activity first = Robolectric.buildActivity(Activity.class).setup().get();
        final Activity recreated = Robolectric.buildActivity(Activity.class).setup().get();
        HostActivity.attach(first);

        HostActivity.attach(recreated);

        Assert.assertSame(recreated, HostActivity.current());
    }

}
