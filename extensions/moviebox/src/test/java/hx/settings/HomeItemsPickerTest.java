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
package hx.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.widget.ListView;
import hx.platform.PatchSwitches;
import hx.tabs.HiddenHomeItems;
import hx.testing.ViewTexts;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, shadows = HomeItemsPickerTest.HomeItemsPatchApplied.class)
public final class HomeItemsPickerTest {

    private static final String CATALOG = "hx_moviebox_home";

    private static final String TRENDING = category("Trending", 1, "TrenTab");

    private static final String HINDI = category("Hindi", 15, "SubjTab");

    private static final String INDIAN_ROW = "501\t1\tSUBJECTS_MOVIE\tBollywood Hits";

    private static final String HINDI_ROW = "601\t15\tSUBJECTS_MOVIE\tHindi Dubbed";

    private static final String BRAZILIAN_ROW = "701\t1\tSUBJECTS_MOVIE\tNovelas";

    private final Context context = RuntimeEnvironment.getApplication();

    private Dialog menu;

    @After
    public void clearPreferences() {
        for (String name : Arrays.asList(CATALOG, PatchSwitches.PREFERENCES_NAME)) {
            preferences(name).edit().clear().commit();
        }
    }

    @Test
    public void listsARowHiddenInAnotherRegionTicked() {
        // given
        hide(INDIAN_ROW);
        loadHome(TRENDING);
        loadRows(1, BRAZILIAN_ROW);

        // when
        openMenu();
        List<String> categories = openCategories();
        choose("Trending");

        // then
        Assertions.assertThat(menuTexts()).contains("1 hidden");
        Assertions.assertThat(categories).containsExactly("Trending   1 hidden");
        Assertions.assertThat(tickedRows()).containsExactly("Bollywood Hits");
    }

    @Test
    public void untickingTheLastRowOfAnotherRegionLeavesNoneHidden() {
        // given
        hide(INDIAN_ROW);
        loadHome(TRENDING);
        loadRows(1, BRAZILIAN_ROW);
        openMenu();
        openCategories();
        choose("Trending");

        // when
        toggle("Bollywood Hits");
        save();

        // then
        Assertions.assertThat(HiddenHomeItems.savedRows(this.context)).isEmpty();
        Assertions.assertThat(menuTexts()).doesNotContain("1 hidden");
    }

    @Test
    public void keepsTheRowOfAnotherRegionWhenOneMoreIsTicked() {
        // given
        hide(INDIAN_ROW);
        loadHome(TRENDING);
        loadRows(1, BRAZILIAN_ROW);
        openMenu();
        openCategories();
        choose("Trending");

        // when
        toggle("Novelas");
        save();

        // then
        Assertions.assertThat(HiddenHomeItems.savedRows(this.context))
            .containsExactlyInAnyOrder(INDIAN_ROW, BRAZILIAN_ROW);
        Assertions.assertThat(menuTexts()).contains("2 hidden");
    }

    @Test
    public void offersTheRowsOfACategoryTheRegionLacks() {
        // given
        hide(HINDI_ROW);
        loadHome(TRENDING);
        loadRows(1, BRAZILIAN_ROW);
        openMenu();

        // when
        List<String> categories = openCategories();
        choose("From another region");
        List<String> ticked = tickedRows();
        toggle("Hindi Dubbed");
        save();

        // then
        Assertions.assertThat(categories).containsExactly("Trending", "From another region   1 hidden");
        Assertions.assertThat(ticked).containsExactly("Hindi Dubbed");
        Assertions.assertThat(HiddenHomeItems.savedRows(this.context)).isEmpty();
    }

    @Test
    public void listsTheRowInItsCategoryBackInItsRegion() {
        // given
        hide(HINDI_ROW);
        loadHome(TRENDING, HINDI);
        loadRows(1, INDIAN_ROW);
        loadRows(15, HINDI_ROW);
        openMenu();

        // when
        List<String> categories = openCategories();
        choose("Hindi");

        // then
        Assertions.assertThat(categories).containsExactly("Trending", "Hindi   1 hidden");
        Assertions.assertThat(tickedRows()).containsExactly("Hindi Dubbed");
    }

    @Test
    public void hidesTheBottomTabThatIsTicked() {
        // given
        loadTabs("{\"btTabCode\":\"HOME\",\"subTabs\":[" + TRENDING + "]}",
                "{\"btTabCode\":\"NOVEL\",\"btTabType\":\"BT_NOVEL\",\"name\":\"NovelHub\"}",
                "{\"btTabCode\":\"ME\",\"btTabType\":\"BT_ME\",\"name\":\"Me\"}");
        openMenu();

        // when
        List<String> offered = openRow("Hide navigation buttons");
        toggle("NovelHub");
        save();

        // then
        Assertions.assertThat(offered).containsExactly("NovelHub");
        Assertions.assertThat(HiddenHomeItems.bottomTabs(this.context)).containsExactly("NOVEL");
    }

    @Test
    public void leavesTheNavigationRowOutWhenTheRegionHasNoSuchTab() {
        // given
        loadHome(TRENDING);

        // when
        openMenu();

        // then
        Assertions.assertThat(menuTexts()).contains("Hide Home categories").doesNotContain("Hide navigation buttons");
    }

    private void openMenu() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new PatchesSettingsDialog(activity, Color.BLACK).show();
        this.menu = ShadowDialog.getLatestDialog();
    }

    private List<String> menuTexts() {
        return ViewTexts.texts(this.menu.getWindow().getDecorView());
    }

    private List<String> openCategories() {
        return openRow("Hide Home rows");
    }

    private List<String> openRow(String title) {
        View row = ViewTexts.find(this.menu.getWindow().getDecorView(), title);
        while (!row.hasOnClickListeners()) {
            row = (View) row.getParent();
        }
        row.performClick();
        return labels(false);
    }

    private static void choose(String label) {
        ListView list = latestList();
        for (int i = 0; i < list.getCount(); i++) {
            if (list.getItemAtPosition(i).toString().startsWith(label)) {
                Shadows.shadowOf(list).performItemClick(i);
                ShadowLooper.idleMainLooper();
                return;
            }
        }
        throw new AssertionError(label + " is not listed");
    }

    private static void toggle(String row) {
        choose(row);
    }

    private static void save() {
        ((AlertDialog) ShadowDialog.getLatestDialog()).getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();
    }

    private static List<String> tickedRows() {
        return labels(true);
    }

    private static List<String> labels(boolean tickedOnly) {
        ListView list = latestList();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < list.getCount(); i++) {
            if (!tickedOnly || list.isItemChecked(i)) {
                labels.add(list.getItemAtPosition(i).toString());
            }
        }
        return labels;
    }

    private static ListView latestList() {
        return ((AlertDialog) ShadowDialog.getLatestDialog()).getListView();
    }

    private void hide(String... rows) {
        preferences(PatchSwitches.PREFERENCES_NAME).edit()
            .putStringSet(HiddenHomeItems.ROWS_KEY, new HashSet<>(Arrays.asList(rows)))
            .commit();
    }

    private void loadHome(String... categories) {
        loadTabs("{\"btTabCode\":\"HOME\",\"subTabs\":[" + String.join(",", categories) + "]}");
    }

    private void loadTabs(String... bottomTabs) {
        preferences(CATALOG).edit()
            .putString("tabs", "{\"bottomTabs\":[" + String.join(",", bottomTabs) + "]}")
            .commit();
    }

    private void loadRows(int tabId, String... rows) {
        preferences(CATALOG).edit().putString("rows_" + tabId + "_1", String.join("\n", rows)).commit();
    }

    private SharedPreferences preferences(String name) {
        return this.context.getSharedPreferences(name, Context.MODE_PRIVATE);
    }

    private static String category(String name, int tabId, String type) {
        return "{\"tabCode\":\"" + name + "\",\"tabId\":" + tabId + ",\"name\":\"" + name + "\",\"type\":\"" + type
                + "\"}";
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static class HomeItemsPatchApplied {

        @Implementation
        protected static Set<String> names() {
            return Collections.singleton("Hide Home categories and rows");
        }

    }

}
