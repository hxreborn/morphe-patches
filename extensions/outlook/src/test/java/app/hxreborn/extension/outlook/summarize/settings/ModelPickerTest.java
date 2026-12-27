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
package app.hxreborn.extension.outlook.summarize.settings;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.ChatFixtures;
import app.hxreborn.extension.outlook.summarize.chat.LocalChatServer;
import app.hxreborn.extension.outlook.summarize.chat.QueuedBackgroundExecutor;
import app.hxreborn.extension.outlook.summarize.provider.ProviderFixtures;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ModelPickerTest {

    private LocalChatServer server;

    private SharedPreferences preferences;

    private ProviderSettings settings;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalChatServer();
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences(ProviderFixtures.PREFERENCES_NAME, Context.MODE_PRIVATE);
        this.settings = ProviderFixtures.readableSettings(this.preferences);
        this.settings.setBaseUrl(this.server.baseUrl());
    }

    @After
    public void stopServer() {
        this.server.close();
        this.preferences.edit().clear().commit();
        ChatFixtures.requestLog().clear();
    }

    @Test
    public void failureAfterTheActivityIsDestroyedOpensNothing() {
        // given
        this.server.respondWith(500, "{}");
        QueuedBackgroundExecutor backgroundExecutor = new QueuedBackgroundExecutor();
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();
        SettingsStyle style = new SettingsStyle(activity, false, Color.WHITE, Color.WHITE, Color.GRAY, Color.BLACK,
                Color.DKGRAY, Color.BLUE, Color.LTGRAY, Typeface.DEFAULT) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
        List<String> typed = new ArrayList<>();
        new ModelPicker(activity, style, new SummaryStrings(activity),
                ChatFixtures.backend(this.settings, backgroundExecutor))
            .show("", new HashMap<>(), typed::add, typed::add);

        // when
        controller.pause().stop().destroy();
        backgroundExecutor.runAll();
        ShadowLooper.idleMainLooper();

        // then
        assertTrue(typed.isEmpty());
    }

}
