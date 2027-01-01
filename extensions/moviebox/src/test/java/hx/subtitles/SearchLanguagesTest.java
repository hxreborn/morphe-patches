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

import java.util.Collections;

import android.database.sqlite.SQLiteDatabase;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class SearchLanguagesTest {

    private static final SubtitleLanguage ENGLISH = new SubtitleLanguage("en", "eng", "English");

    private static final SubtitleLanguage HINDI = new SubtitleLanguage("hi", "hin", "हिन्दी");

    private static final String CREATE_TABLE = "CREATE TABLE subtitle_language_map_table (lan TEXT NOT NULL, "
            + "lanIOS3 TEXT, lanName TEXT NOT NULL, inSearch INTEGER NOT NULL, PRIMARY KEY(lan))";

    private LanguageTable table;

    @Before
    public void createTable() {
        SQLiteDatabase database = SQLiteDatabase.create(null);
        database.execSQL(CREATE_TABLE);
        this.table = new LanguageTable(database);
        this.table.add(ENGLISH);
        this.table.add(HINDI);
    }

    @After
    public void closeTable() {
        this.table.close();
    }

    @Test
    public void addsPersian() {
        // when
        SearchLanguages.apply(this.table, Collections.emptySet(), Collections.emptySet());

        // then
        Assertions.assertThat(this.table.codes()).containsExactlyInAnyOrder("en", "hi", "fa");
    }

    @Test
    public void hiddenLanguagesLeaveTheTable() {
        // when
        SearchLanguages.apply(this.table, Collections.singleton("hi"), Collections.emptySet());

        // then
        Assertions.assertThat(this.table.codes()).containsExactlyInAnyOrder("en", "fa");
    }

    @Test
    public void hidingPersianRestoresTheAppList() {
        // given
        SearchLanguages.apply(this.table, Collections.emptySet(), Collections.emptySet());

        // when
        SearchLanguages.apply(this.table, Collections.singleton("fa"), Collections.emptySet());

        // then
        Assertions.assertThat(this.table.codes()).containsExactlyInAnyOrder("en", "hi");
    }

    @Test
    public void shownAgainLanguageReturns() {
        // given
        SearchLanguages.apply(this.table, Collections.singleton("hi"), Collections.emptySet());

        // when
        SearchLanguages.apply(this.table, Collections.emptySet(), Collections.singleton("hi"));

        // then
        Assertions.assertThat(this.table.codes()).containsExactlyInAnyOrder("en", "hi", "fa");
    }

}
