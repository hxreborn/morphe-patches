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
package app.hxreborn.extension.bereal.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Locale;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.bereal.download.DownloadFolder;
import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.morphe.extension.shared.Utils;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@SuppressWarnings("resource")
public final class PatchesSettingsActivityTest {

    private static final Uri PICKED_FOLDER = Uri
        .parse("content://com.android.externalstorage.documents/tree/primary%3APictures%2FBeReal");

    @Before
    public void enableGallery() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        PatchSettings.GALLERY_PHOTOS.save(true);
    }

    @After
    public void restoreDefaults() {
        PatchSettings.GALLERY_PHOTOS.save(false);
        PatchSettings.DOWNLOAD_FOLDER.resetToDefault();
        MenuLanguage.select(Locale.ROOT);
    }

    @Test
    public void releasesThePickedFolderWhenAPresetIsChosen() {
        // given
        final PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        DownloadFolder.choose(resolver(), PICKED_FOLDER);

        // when
        activity.useDownloadPreset(DownloadFolder.PICTURES_FOLDER, activity.setting(PatchSettings.DOWNLOAD_FOLDER.key,
                RestartPolicy.LIVE, PatchSettings.DOWNLOAD_FOLDER::get));

        // then
        assertEquals(0, resolver().getPersistedUriPermissions().size());
    }

    @Test
    public void undoKeepsAccessToTheFolderFromBeforeTheReset() {
        // given
        final PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        DownloadFolder.choose(resolver(), PICKED_FOLDER);
        activity.resetToDefaults();
        DownloadFolder.choose(resolver(), PICKED_FOLDER);
        activity.useDownloadPreset(DownloadFolder.DCIM_FOLDER, activity.setting(PatchSettings.DOWNLOAD_FOLDER.key,
                RestartPolicy.LIVE, PatchSettings.DOWNLOAD_FOLDER::get));

        // when
        undo(activity).performClick();

        // then
        assertEquals(1, resolver().getPersistedUriPermissions().size());
    }

    @Test
    public void undoRestoresTheSettingsFromBeforeTheFirstReset() {
        // given
        final ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)
            .setup();
        controller.get().resetToDefaults();
        controller.get().resetToDefaults();

        // when
        undo(controller.get()).performClick();

        // then
        assertTrue(PatchSettings.GALLERY_PHOTOS.get());
    }

    @Test
    public void undoRestoresTheMenuLanguageAfterTheActivityIsRecreated() {
        // given
        final Locale language = Locale.forLanguageTag("zh-CN");
        MenuLanguage.select(language);
        final ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)
            .setup();
        click(controller.get().getWindow().getDecorView(), "Reset to defaults");
        click(ShadowDialog.getLatestDialog().getWindow().getDecorView(), "Reset");
        assertEquals(Locale.ROOT, MenuLanguage.selected());
        controller.recreate();

        // when
        undo(controller.get()).performClick();

        // then
        assertEquals(language, MenuLanguage.selected());
    }

    @Test
    public void undoRestoresTheSettingsAfterTheActivityIsRecreated() {
        // given
        final ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)
            .setup();
        controller.get().resetToDefaults();
        controller.recreate();

        // when
        undo(controller.get()).performClick();

        // then
        assertTrue(PatchSettings.GALLERY_PHOTOS.get());
    }

    @Test
    public void dropsTheUndoWhenTheActivityIsRestoredAfterTheWindow() {
        // given
        final ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)
            .setup();
        controller.get().resetToDefaults();
        final Bundle state = new Bundle();
        controller.saveInstanceState(state);
        ShadowSystemClock.advanceBy(Duration.ofSeconds(6));

        // when
        final PatchesSettingsActivity restored = Robolectric.buildActivity(PatchesSettingsActivity.class)
            .setup(state)
            .get();

        // then
        assertFalse(hasVisibleUndo(restored));
    }

    @Test
    public void releasesTheFolderFromBeforeTheResetWhenTheActivityIsRestoredAfterTheWindow() {
        // given
        final ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)
            .setup();
        DownloadFolder.choose(resolver(), PICKED_FOLDER);
        controller.get().resetToDefaults();
        final Bundle state = new Bundle();
        controller.saveInstanceState(state);
        controller.pause().stop().destroy();
        ShadowSystemClock.advanceBy(Duration.ofSeconds(6));

        // when
        Robolectric.buildActivity(PatchesSettingsActivity.class).setup(state);

        // then
        assertEquals(0, resolver().getPersistedUriPermissions().size());
    }

    private static ContentResolver resolver() {
        return RuntimeEnvironment.getApplication().getContentResolver();
    }

    private static boolean hasVisibleUndo(PatchesSettingsActivity activity) {
        try {
            undo(activity);
            return true;
        } catch (AssertionError ex) {
            return false;
        }
    }

    private static void click(View root, String label) {
        View view = ViewTexts.find(root, label);
        while (!view.hasOnClickListeners()) {
            view = (View) view.getParent();
        }
        view.performClick();
        ShadowLooper.idleMainLooper();
    }

    private static View undo(PatchesSettingsActivity activity) {
        final ArrayList<View> found = new ArrayList<>();
        activity.getWindow().getDecorView().findViewsWithText(found, "Undo", View.FIND_VIEWS_WITH_TEXT);
        for (View view : found) {
            if (view instanceof TextView && "Undo".contentEquals(((TextView) view).getText()) && view.isShown()) {
                return view;
            }
        }
        throw new AssertionError("No visible Undo action");
    }

}
