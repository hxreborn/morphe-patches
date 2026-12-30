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
package app.hxreborn.extension.deepseek.instructions;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class InstructionsDialogTest {

    private static final String DRAFT = "Answer in three bullet points.";

    private int saves;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    private AlertDialog show() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new InstructionsDialog(activity, style(activity)).show("Instructions", () -> this.saves++);
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    private static SettingsStyle style(Activity activity) {
        return new SettingsStyle(activity, false, Color.WHITE, Color.WHITE, Color.GRAY, Color.BLACK, Color.DKGRAY,
                Color.BLUE) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
    }

    private static EditText findEditor(View root) {
        if (root instanceof EditText) {
            return (EditText) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                EditText found = findEditor(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    public void closeAndRefreshAfterSaving() {
        AlertDialog dialog = show();
        findEditor(dialog.findViewById(android.R.id.custom)).setText(DRAFT);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();

        Assert.assertFalse(dialog.isShowing());
        Assert.assertEquals(1, this.saves);
        Assert.assertEquals(DRAFT, CustomInstructions.saved());
    }

    @Test
    public void saveALongPasteWithoutCuttingIt() {
        AlertDialog dialog = show();
        String pasted = "a".repeat(100_000);
        findEditor(dialog.findViewById(android.R.id.custom)).append(pasted);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();

        Assert.assertEquals(pasted, CustomInstructions.saved());
    }

    @Test
    public void blockSavingWhileTheTextIsTooLong() {
        AlertDialog dialog = show();
        ViewGroup content = dialog.findViewById(android.R.id.custom);
        EditText editor = findEditor(content);
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

        editor.setText("a".repeat(200_000));
        ArrayList<View> found = new ArrayList<>();
        content.findViewsWithText(found, "158% of the maximum. Shorten the text to save it", View.FIND_VIEWS_WITH_TEXT);

        Assert.assertEquals(200_000, editor.length());
        Assert.assertFalse(save.isEnabled());
        Assert.assertEquals(1, found.size());
        Assert.assertEquals(View.VISIBLE, found.get(0).getVisibility());

        editor.setText(DRAFT);

        Assert.assertTrue(save.isEnabled());
        Assert.assertEquals(View.GONE, found.get(0).getVisibility());
    }

    @Test
    public void closeAndClearAfterReset() {
        CustomInstructions.save(DRAFT);
        AlertDialog dialog = show();

        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();

        Assert.assertFalse(dialog.isShowing());
        Assert.assertEquals(1, this.saves);
        Assert.assertEquals("", CustomInstructions.saved());
    }

    @Test
    public void keepTheDraftOpenWhenSavingFails() throws ReflectiveOperationException {
        AlertDialog dialog = show();
        EditText editor = findEditor(dialog.findViewById(android.R.id.custom));
        editor.setText(DRAFT);
        failCommits();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();

        Assert.assertTrue(dialog.isShowing());
        Assert.assertEquals(0, this.saves);
        Assert.assertEquals(DRAFT, editor.getText().toString());
    }

    private static void failCommits() throws ReflectiveOperationException {
        InvocationHandler editor = (proxy, method, args) -> {
            if (method.getName().equals("commit")) {
                return false;
            }
            return method.getReturnType().isInstance(proxy) ? proxy : null;
        };
        SharedPreferences.Editor failingEditor = (SharedPreferences.Editor) Proxy.newProxyInstance(
                InstructionsDialogTest.class.getClassLoader(), new Class<?>[] { SharedPreferences.Editor.class },
                editor);
        SharedPreferences failing = (SharedPreferences) Proxy.newProxyInstance(
                InstructionsDialogTest.class.getClassLoader(), new Class<?>[] { SharedPreferences.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("edit")) {
                        return failingEditor;
                    }
                    Class<?> type = method.getReturnType();
                    return (type == boolean.class || type == String.class) ? args[1] : null;
                });
        Field preferences = PatchSettings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        preferences.set(null, failing);
    }

}
