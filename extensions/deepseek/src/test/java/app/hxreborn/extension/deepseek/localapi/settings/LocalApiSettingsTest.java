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
package app.hxreborn.extension.deepseek.localapi.settings;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class LocalApiSettingsTest {

    private static final int CHANGED_PORT = 9000;

    private final LocalApiSettings settings = new LocalApiSettings();

    private final SavedCaptchaHold captchaHold = new SavedCaptchaHold();

    @Before
    public void initializeSettings() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearPreferences() {
        preferences().edit().clear().commit();
    }

    @Test
    public void startsSwitchedOff() {
        Assert.assertFalse(this.settings.isSwitchedOn());
    }

    @Test
    public void usesTheDefaultPortUntilOneIsSaved() {
        Assert.assertEquals(LocalApiSettings.DEFAULT_PORT, this.settings.port());
    }

    @Test
    public void createsAKeyWhenSwitchedOn() {
        Assert.assertTrue(this.settings.saveSwitch(true));

        Assert.assertFalse(this.settings.currentKey().isEmpty());
    }

    @Test
    public void keepsTheKeyWhenSwitchedOnAgain() {
        this.settings.saveSwitch(true);
        String key = this.settings.currentKey();

        this.settings.saveSwitch(false);
        this.settings.saveSwitch(true);

        Assert.assertEquals(key, this.settings.currentKey());
    }

    @Test
    public void keepsTheKeyAfterResettingToDefaults() {
        this.settings.saveSwitch(true);
        String key = this.settings.currentKey();

        PatchSettings.resetToDefaults();

        Assert.assertEquals(key, this.settings.currentKey());
    }

    @Test
    public void turnsOffAfterResettingToDefaults() {
        this.settings.saveSwitch(true);

        PatchSettings.resetToDefaults();

        Assert.assertFalse(this.settings.isSwitchedOn());
    }

    @Test
    public void endsTheCaptchaPauseWhenSwitchedOn() {
        this.captchaHold.setPending(true);

        Assert.assertTrue(this.settings.saveSwitch(true));

        Assert.assertFalse(this.captchaHold.isPending());
    }

    @Test
    public void keepsTheCaptchaPauseWhenSwitchedOff() {
        this.captchaHold.setPending(true);

        Assert.assertTrue(this.settings.saveSwitch(false));

        Assert.assertTrue(this.captchaHold.isPending());
    }

    @Test
    public void keepsTheCaptchaPauseWhenTheSwitchIsNotSaved() throws ReflectiveOperationException {
        // given
        this.settings.createKeyIfMissing();
        this.captchaHold.setPending(true);
        refuseToSave(PatchSettings.LOCAL_API);

        // when
        boolean saved = this.settings.saveSwitch(true);

        // then
        Assert.assertFalse(saved);
        Assert.assertTrue(this.captchaHold.isPending());
    }

    @Test
    public void keepsTheCaptchaPauseAfterResettingToDefaults() {
        this.captchaHold.setPending(true);

        Assert.assertTrue(PatchSettings.resetToDefaults());

        Assert.assertTrue(this.captchaHold.isPending());
    }

    @Test
    public void startsNoCaptchaPauseByResettingToDefaults() {
        Assert.assertTrue(PatchSettings.resetToDefaults());

        Assert.assertFalse(this.captchaHold.isPending());
    }

    private static void refuseToSave(String refusedKey) throws ReflectiveOperationException {
        SharedPreferences saved = preferences();
        ClassLoader loader = LocalApiSettingsTest.class.getClassLoader();
        Object refusingEditor = Proxy.newProxyInstance(loader, new Class<?>[] { SharedPreferences.Editor.class },
                (proxy, method, args) -> method.getName().equals("commit") ? (Object) false : proxy);
        Object editor = Proxy.newProxyInstance(loader, new Class<?>[] { SharedPreferences.Editor.class },
                (proxy, method, args) -> (args != null && refusedKey.equals(args[0])) ? refusingEditor
                        : method.invoke(saved.edit(), args));
        Object refusing = Proxy.newProxyInstance(loader, new Class<?>[] { SharedPreferences.class },
                (proxy, method, args) -> method.getName().equals("edit") ? editor : method.invoke(saved, args));
        Field field = PatchSettings.class.getDeclaredField("preferences");
        field.setAccessible(true);
        field.set(null, refusing);
    }

    private static SharedPreferences preferences() {
        return RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Test
    public void returnsToTheDefaultPortAfterResettingToDefaults() {
        this.settings.savePort(CHANGED_PORT);

        PatchSettings.resetToDefaults();

        Assert.assertEquals(LocalApiSettings.DEFAULT_PORT, this.settings.port());
    }

}
