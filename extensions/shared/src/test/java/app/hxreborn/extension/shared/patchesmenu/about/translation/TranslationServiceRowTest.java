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
package app.hxreborn.extension.shared.patchesmenu.about.translation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.LinearLayout;
import android.widget.ListView;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.about.AboutContent;
import app.hxreborn.extension.shared.patchesmenu.about.AboutFixtures;
import app.hxreborn.extension.shared.patchesmenu.translation.TranslationService;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class TranslationServiceRowTest {

    private static final String AUTOMATIC = "Automatic (Google, Yandex)";

    private final Activity activity = AboutFixtures.activity();

    private final AboutContent content = AboutFixtures.content(AboutFixtures.host(this.activity, AboutFixtures.BUNDLE),
            "SUPPORTED", "8.22.05", true);

    private int changes;

    private final LinearLayout row = TranslationServiceRow.create(this.content, () -> this.changes++);

    @After
    public void chooseAutomaticAgain() {
        MenuLanguage.setTranslationService(this.activity, TranslationService.AUTOMATIC);
    }

    private void pick(int position) {
        this.row.performClick();
        ListView list = ((AlertDialog) ShadowAlertDialog.getLatestAlertDialog()).getListView();
        list.performItemClick(list.getAdapter().getView(position, null, list), position, position);
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void rowStartsOnAutomatic() {
        Assertions.assertThat(AboutFixtures.visibleTexts(this.row))
            .containsExactly(TranslationServiceRow.TITLE, AUTOMATIC);
    }

    @Test
    public void pickedServiceIsSavedShownAndTranslatesAgain() {
        SharedPreferences saved = this.activity.getSharedPreferences("hx_patches_about", Context.MODE_PRIVATE);
        saved.edit().putString("translations", "{}").commit();

        pick(TranslationService.YANDEX.ordinal());

        Assertions.assertThat(MenuLanguage.translationService(this.activity)).isEqualTo(TranslationService.YANDEX);
        Assertions.assertThat(AboutFixtures.visibleTexts(this.row)).contains(TranslationServiceRow.YANDEX);
        Assertions.assertThat(saved.contains("translations")).isFalse();
        Assertions.assertThat(this.changes).isEqualTo(1);
    }

    @Test
    public void pickingTheSameServiceAgainChangesNothing() {
        pick(TranslationService.AUTOMATIC.ordinal());

        Assertions.assertThat(this.changes).isZero();
    }

}
