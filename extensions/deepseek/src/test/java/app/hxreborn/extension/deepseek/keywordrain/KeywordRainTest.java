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
package app.hxreborn.extension.deepseek.keywordrain;

import static org.robolectric.Shadows.shadowOf;

import java.lang.reflect.Field;

import android.app.Activity;
import android.app.Application;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class KeywordRainTest {

    private static final String CHICKEN = "🍗";

    private Activity activity;

    @Before
    public void startActivity() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        KeywordRain.install((Application) RuntimeEnvironment.getApplication());
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
    }

    @After
    public void resetPreferences() throws ReflectiveOperationException {
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
        PatchSettings.resetToDefaults();
    }

    private int rainViews() {
        ViewGroup decor = (ViewGroup) this.activity.getWindow().getDecorView();
        int count = 0;
        for (int index = 0; index < decor.getChildCount(); index++) {
            if (decor.getChildAt(index) instanceof RainView) {
                count++;
            }
        }
        return count;
    }

    @Test
    public void rainOnANewMessageWithAChosenWord() {
        KeywordRain.save("kfc=" + CHICKEN);

        KeywordRain.onSend("Any KFC nearby", null);
        shadowOf(Looper.getMainLooper()).runOneTask();

        Assert.assertEquals(1, rainViews());
    }

    @Test
    public void skipTheRainWhilePatchesArePaused() {
        KeywordRain.save("kfc=" + CHICKEN);
        PatchSettings.pause();

        KeywordRain.onSend("kfc", null);
        shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(0, rainViews());
    }

    @Test
    public void skipTheRainWhenAnimationsAreOff() {
        Settings.Global.putFloat(this.activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
        KeywordRain.save("kfc=" + CHICKEN);

        KeywordRain.onSend("kfc", null);
        shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(0, rainViews());
    }

    @Test
    public void ignoreARetry() {
        KeywordRain.save("kfc=" + CHICKEN);

        KeywordRain.onSend("kfc", "retry");
        shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(0, rainViews());
    }

    @Test
    public void ignoreAMessageWithoutAChosenWord() {
        KeywordRain.save("kfc=" + CHICKEN);

        KeywordRain.onSend("hello", null);
        shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(0, rainViews());
    }

    @Test
    public void doNothingWithoutSavedRules() {
        KeywordRain.onSend("kfc", null);
        shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(0, rainViews());
    }

    @Test
    public void ignoreANullPrompt() {
        KeywordRain.save("kfc=" + CHICKEN);

        KeywordRain.onSend(null, null);
        shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(0, rainViews());
    }

    @Test
    public void keepOneRainViewWhenTwoMessagesMatch() {
        KeywordRain.save("kfc=" + CHICKEN);

        KeywordRain.onSend("kfc", null);
        KeywordRain.onSend("kfc again", null);
        shadowOf(Looper.getMainLooper()).runOneTask();
        shadowOf(Looper.getMainLooper()).runOneTask();

        Assert.assertEquals(1, rainViews());
    }

    @Test
    public void rainViewNeverTakesTouches() {
        KeywordRain.save("kfc=" + CHICKEN);
        KeywordRain.onSend("kfc", null);
        shadowOf(Looper.getMainLooper()).runOneTask();
        ViewGroup decor = (ViewGroup) this.activity.getWindow().getDecorView();
        View rain = decor.getChildAt(decor.getChildCount() - 1);

        Assert.assertTrue(rain instanceof RainView);
        Assert.assertFalse(rain.isClickable());
        Assert.assertFalse(rain.isFocusable());
    }

    @Test
    public void saveOnlyWellFormedRules() {
        KeywordRain.save("kfc = " + CHICKEN + "\nbroken\n");

        Assert.assertEquals("kfc=" + CHICKEN, KeywordRain.saved());
    }

    @Test
    public void clearRulesAfterReset() {
        KeywordRain.save("kfc=" + CHICKEN);
        PatchSettings.resetToDefaults();

        Assert.assertEquals("", KeywordRain.saved());
    }

}
