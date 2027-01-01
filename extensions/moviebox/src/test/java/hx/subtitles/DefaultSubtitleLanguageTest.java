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
package hx.subtitles;

import android.content.Context;
import android.content.SharedPreferences;
import com.tencent.mmkv.MMKV;
import hx.laboratory.Laboratory;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class DefaultSubtitleLanguageTest {

    @Test
    public void appLanguageRemovesTheChosenLanguageAndKeepsAPick() {
        // given
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences download = MMKV.mmkvWithID(DefaultSubtitleLanguage.DOWNLOAD_STORE);
        SharedPreferences selection = MMKV.mmkvWithID(Laboratory.MMKV_APP_ID);

        // when
        DefaultSubtitleLanguage.save(context, "fa");
        DefaultSubtitleLanguage.save(context, DefaultSubtitleLanguage.MOVIEBOX_CHOICE);

        // then
        Assertions.assertThat(download.contains(DefaultSubtitleLanguage.DOWNLOADED_CODE)).isFalse();
        Assertions.assertThat(selection.contains(DefaultSubtitleLanguage.SELECTED_NAME)).isFalse();

        // when
        DefaultSubtitleLanguage.save(context, "fa");
        selection.edit().putString(DefaultSubtitleLanguage.SELECTED_NAME, "English").commit();
        DefaultSubtitleLanguage.save(context, DefaultSubtitleLanguage.MOVIEBOX_CHOICE);

        // then
        Assertions.assertThat(selection.getString(DefaultSubtitleLanguage.SELECTED_NAME, null)).isEqualTo("English");
    }

    @Test
    public void offIsStoredAsTheAppsOwnValueAndRemovedWithIt() {
        // given
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences download = MMKV.mmkvWithID(DefaultSubtitleLanguage.DOWNLOAD_STORE);
        SharedPreferences selection = MMKV.mmkvWithID(Laboratory.MMKV_APP_ID);

        // when
        DefaultSubtitleLanguage.save(context, DefaultSubtitleLanguage.OFF);

        // then
        Assertions.assertThat(download.getString(DefaultSubtitleLanguage.DOWNLOADED_CODE, null)).isEqualTo("off");
        Assertions.assertThat(selection.getString(DefaultSubtitleLanguage.SELECTED_NAME, null)).isEqualTo("off");

        // when
        DefaultSubtitleLanguage.save(context, DefaultSubtitleLanguage.MOVIEBOX_CHOICE);

        // then
        Assertions.assertThat(download.contains(DefaultSubtitleLanguage.DOWNLOADED_CODE)).isFalse();
        Assertions.assertThat(selection.contains(DefaultSubtitleLanguage.SELECTED_NAME)).isFalse();
    }

}
