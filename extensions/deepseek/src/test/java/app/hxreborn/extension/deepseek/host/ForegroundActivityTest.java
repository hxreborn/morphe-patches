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
package app.hxreborn.extension.deepseek.host;

import android.app.Activity;
import android.app.Application;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;

@RunWith(RobolectricTestRunner.class)
public final class ForegroundActivityTest {

    @Test
    public void followTheResumedActivity() {
        Application application = RuntimeEnvironment.getApplication();
        ForegroundActivity.register(application);

        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();

        Assert.assertSame(activity, ForegroundActivity.current());
    }

    @Test
    public void forgetThePausedActivity() {
        ForegroundActivity.register(RuntimeEnvironment.getApplication());

        Robolectric.buildActivity(Activity.class).create().start().resume().pause();

        Assert.assertNull(ForegroundActivity.current());
    }

    @Test
    public void forgetAFinishingActivity() {
        ForegroundActivity.register(RuntimeEnvironment.getApplication());

        Robolectric.buildActivity(Activity.class).create().start().resume().get().finish();

        Assert.assertNull(ForegroundActivity.current());
    }

    @Test
    public void keepTheNewerActivityWhenTheOlderOnePauses() {
        ForegroundActivity.register(RuntimeEnvironment.getApplication());
        ActivityController<Activity> older =
                Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity newer = Robolectric.buildActivity(Activity.class).create().start().resume().get();

        older.pause();

        Assert.assertSame(newer, ForegroundActivity.current());
    }

    @Test
    public void ignoreAContextThatIsNotAnApplication() {
        ForegroundActivity.register(Robolectric.buildActivity(Activity.class).create().get());
    }

}
