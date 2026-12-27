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
package app.hxreborn.extension.outlook.settings;

import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.outlook.summarize.ProviderRows;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesSettingsDialogTest {

    private SharedPreferences provider;

    @Before
    public void openPreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        this.provider = RuntimeEnvironment.getApplication()
            .getSharedPreferences("hx_outlook_ai_provider", Context.MODE_PRIVATE);
    }

    @After
    public void clearPreferences() {
        PatchSettings.resetToDefaults();
        this.provider.edit().clear().commit();
    }

    @Test
    @Config(shadows = ProviderReset.class)
    public void resetKeepsOnlyTheApiKeysAndWhatTheUserWrote() {
        // given
        PatchSettings.setEnabled(PatchSettings.HIDE_COPILOT, false);
        this.provider.edit()
            .putString("base_url", "https://api.example.com/v1")
            .putString("model", "model-a")
            .putString("model_origin_1", "model-b")
            .putString("system_prompt", "Answer briefly")
            .putString("custom_instructions", "Use Spanish")
            .putString("quick_prompts", "[{\"label\":\"Tone\",\"text\":\"What is the tone?\"}]")
            .putString("api_key_origin_1", "encrypted")
            .putString("api_key_tail_origin_1", "6789")
            .commit();

        // when
        openReset().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertTrue(PatchSettings.isEnabled(PatchSettings.HIDE_COPILOT));
        assertEquals(Set.of("system_prompt", "custom_instructions", "quick_prompts", "api_key_origin_1",
                "api_key_tail_origin_1"), this.provider.getAll().keySet());
    }

    private static AlertDialog openReset() {
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(
                Robolectric.buildActivity(Activity.class).setup().get());
        dialog.show();
        View row = ViewTexts.find(ShadowDialog.getLatestDialog().getWindow().getDecorView(), "Reset to defaults");
        while (!row.hasOnClickListeners()) {
            row = (View) row.getParent();
        }
        row.performClick();
        return (AlertDialog) ShadowDialog.getLatestDialog();
    }

    @Implements(value = PatchesSettingsDialog.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class ProviderReset {

        @Implementation
        protected static void resetProviderSettings(Context context) {
            ProviderRows.resetToDefaults(context);
        }

    }

}
