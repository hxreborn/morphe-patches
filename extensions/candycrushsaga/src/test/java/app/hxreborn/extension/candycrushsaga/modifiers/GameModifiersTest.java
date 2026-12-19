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
package app.hxreborn.extension.candycrushsaga.modifiers;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import android.app.Activity;
import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLog;

import app.hxreborn.extension.candycrushsaga.boosters.Boosters;

@RunWith(RobolectricTestRunner.class)
public class GameModifiersTest {

    private static final long NATIVE_HANDLE = 1;

    private GameModifiers modifiers;

    private Activity activity;

    @Before
    public void setUp() throws Exception {
        Constructor<GameModifiers> constructor = GameModifiers.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        this.modifiers = constructor.newInstance();
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        Field activationFailed = GameModifiers.class.getDeclaredField("activationFailed");
        activationFailed.setAccessible(true);
        activationFailed.setBoolean(null, false);
        ShadowLog.clear();
    }

    @After
    public void tearDown() {
        GameModifiers.onNativeHandle(this.activity, 0);
        GameModifiers.onEventsSwitch(false);
        this.activity.getSharedPreferences(GameModifiers.EVENTS_PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void savesEventsSwitchForNextLaunch() {
        GameModifiers.onNativeHandle(this.activity, NATIVE_HANDLE);
        GameModifiers.onEventsSwitch(true);
        Assert.assertTrue(GameModifiers.eventsShown());
        Assert.assertTrue(this.activity.getSharedPreferences(GameModifiers.EVENTS_PREFERENCES, Context.MODE_PRIVATE)
            .getBoolean(GameModifiers.EVENTS_SHOWN_KEY, false));
    }

    @Test
    public void hidesEventsAfterFailedActivation() throws Exception {
        GameModifiers.onEventsSwitch(true);
        record(-1);
        Assert.assertFalse(GameModifiers.eventsShown());
        record(1);
        Assert.assertTrue(GameModifiers.eventsShown());
    }

    @Test
    public void keepsEventsSwitchForSessionWithoutActivity() {
        GameModifiers.onEventsSwitch(true);
        Assert.assertTrue(GameModifiers.eventsShown());
        Assert.assertFalse(this.activity.getSharedPreferences(GameModifiers.EVENTS_PREFERENCES, Context.MODE_PRIVATE)
            .contains(GameModifiers.EVENTS_SHOWN_KEY));
        Assert.assertTrue(ShadowLog.getLogsForTag(Boosters.LOG_TAG).get(0).msg.contains("not saved"));
    }

    @Test
    public void retainsPendingRecoveryUntilNativeRollbackCompletes() throws Exception {
        record(-2);
        Assert.assertFalse(flag("finished"));
        Assert.assertTrue(flag("recovering"));
        Assert.assertEquals(1, ShadowLog.getLogsForTag(Boosters.LOG_TAG).size());
        Assert.assertTrue(ShadowLog.getLogsForTag(Boosters.LOG_TAG).get(0).msg.contains("recovery pending"));
        record(-2);
        Assert.assertFalse(flag("finished"));
        Assert.assertEquals(1, ShadowLog.getLogsForTag(Boosters.LOG_TAG).size());
        record(-3);
        Assert.assertTrue(flag("finished"));
        Assert.assertFalse(flag("recovering"));
        Assert.assertEquals(2, ShadowLog.getLogsForTag(Boosters.LOG_TAG).size());
        Assert.assertTrue(
                ShadowLog.getLogsForTag(Boosters.LOG_TAG).get(1).msg.contains("pointers and permissions restored"));
    }

    @Test
    public void distinguishesValidationRejectionFromCompletedActivation() throws Exception {
        record(0);
        Assert.assertFalse(flag("finished"));
        Assert.assertFalse(flag("recovering"));
        Assert.assertTrue(ShadowLog.getLogsForTag(Boosters.LOG_TAG).isEmpty());
        record(1);
        Assert.assertTrue(flag("finished"));
        Assert.assertTrue(ShadowLog.getLogsForTag(Boosters.LOG_TAG).isEmpty());
        record(-1);
        Assert.assertTrue(flag("finished"));
        Assert.assertTrue(ShadowLog.getLogsForTag(Boosters.LOG_TAG).get(0).msg.contains("validation failed"));
    }

    private void record(int result) throws Exception {
        Method method = GameModifiers.class.getDeclaredMethod("recordActivation", int.class);
        method.setAccessible(true);
        method.invoke(this.modifiers, result);
    }

    private boolean flag(String name) throws Exception {
        Field field = GameModifiers.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(this.modifiers);
    }

}
