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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.ClipboardManager;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewParent;
import android.widget.ScrollView;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class PatchStatusPageTest {

    private static final int PAGE_WIDTH_PX = 400;

    private static final int VIEWPORT_HEIGHT_PX = 40;

    private final Activity activity = AboutFixtures.activity();

    private FakeAboutHost host(String... applied) {
        return AboutFixtures.host(this.activity, AboutFixtures.BUNDLE, applied);
    }

    private View page(FakeAboutHost host) {
        return PatchStatusPage.create(AboutFixtures.content(host, "SUPPORTED", "8.22.05", true));
    }

    @Test
    public void listsAppliedThenNotAppliedWithCounts() {
        List<String> texts = AboutFixtures
            .visibleTexts(page(host("AMOLED dark theme", "Show event icons", "Disable analytics")));

        Assertions.assertThat(texts)
            .containsSubsequence("Patch status", "Applied (3)", "AMOLED dark theme", "Disable analytics",
                    "Show event icons", "Not applied (1)", "Material You accent");
    }

    @Test
    public void hidesAnEmptySection() {
        List<String> texts = AboutFixtures.visibleTexts(page(host()));

        Assertions.assertThat(texts).contains("Not applied (4)").noneMatch((text) -> text.startsWith("Applied"));
    }

    @Test
    public void showsOnAndOffOnlyForSwitchablePatches() {
        FakeAboutHost host = host("AMOLED dark theme", "Material You accent", "Disable analytics");
        host.states.put("AMOLED dark theme", SwitchState.ON);
        host.states.put("Material You accent", SwitchState.OFF);

        List<String> texts = AboutFixtures.visibleTexts(page(host));

        Assertions.assertThat(texts)
            .filteredOn((text) -> text.equals("On") || text.equals("Off"))
            .containsExactly("On", "Off");
    }

    @Test
    public void tappingARowExpandsAndCollapsesItsDescription() {
        View page = page(host("AMOLED dark theme"));
        View row = AboutFixtures.clickableWithText(page, "AMOLED dark theme");
        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .doesNotContain("Replaces the dark background with pure black.");

        row.performClick();

        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .contains("Replaces the dark background with pure black.");

        row.performClick();

        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .doesNotContain("Replaces the dark background with pure black.");
    }

    @Test
    public void rowsWithoutDescriptionDoNotExpand() {
        View page = page(host("Disable analytics"));

        View row = AboutFixtures.clickableWithText(page, "Disable analytics");

        Assertions.assertThat(row).isNull();
    }

    @Test
    public void expandAllOpensBothGroupsAndCollapseAllClosesThem() {
        View page = page(host("AMOLED dark theme"));

        AboutFixtures.withDescription(page, PatchStatusPage.EXPAND_ALL).performClick();

        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .contains("Replaces the dark background with pure black.", "Shows an icon on every event.");
        Assertions.assertThat(AboutFixtures.clickableWithText(page, "AMOLED dark theme").getContentDescription())
            .asString()
            .contains("Expanded.");
        AboutFixtures.withDescription(page, PatchStatusPage.COLLAPSE_ALL).performClick();
        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .doesNotContain("Replaces the dark background with pure black.", "Shows an icon on every event.");
        Assertions.assertThat(AboutFixtures.withDescription(page, PatchStatusPage.EXPAND_ALL)).isNotNull();
    }

    @Test
    public void toggleAllFollowsRowsOpenedOneByOne() {
        View page = page(host("AMOLED dark theme"));
        List<View> rows = expandableRows(page);

        for (View row : rows) {
            Assertions.assertThat(AboutFixtures.withDescription(page, PatchStatusPage.EXPAND_ALL)).isNotNull();
            row.performClick();
        }

        Assertions.assertThat(AboutFixtures.withDescription(page, PatchStatusPage.COLLAPSE_ALL)).isNotNull();
        rows.get(0).performClick();
        AboutFixtures.withDescription(page, PatchStatusPage.EXPAND_ALL).performClick();
        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .contains("Replaces the dark background with pure black.", "Shows an icon on every event.");
    }

    @Test
    public void rowWithoutDescriptionKeepsItsPlaceWhenAllRowsAboveOpen() {
        View page = page(host("AMOLED dark theme", "Material You accent", "Show event icons"));
        View row = (View) AboutFixtures.findText(page, "Disable analytics").getParent().getParent();
        ScrollView scroll = enclosingScroll(row);
        layOut(scroll);
        scroll.scrollTo(0, topIn(scroll, row));
        int before = topIn(scroll, row);
        Assertions.assertThat(scroll.getScrollY()).isEqualTo(before);

        AboutFixtures.withDescription(page, PatchStatusPage.EXPAND_ALL).performClick();
        layOut(scroll);
        scroll.getViewTreeObserver().dispatchOnPreDraw();

        Assertions.assertThat(topIn(scroll, row)).isGreaterThan(before);
        Assertions.assertThat(scroll.getScrollY()).isEqualTo(topIn(scroll, row));
    }

    private static ScrollView enclosingScroll(View row) {
        ViewParent parent = row.getParent();
        while (!(parent instanceof ScrollView)) {
            parent = parent.getParent();
        }
        return (ScrollView) parent;
    }

    private static void layOut(ScrollView scroll) {
        scroll.measure(View.MeasureSpec.makeMeasureSpec(PAGE_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(VIEWPORT_HEIGHT_PX, View.MeasureSpec.EXACTLY));
        scroll.layout(0, 0, PAGE_WIDTH_PX, VIEWPORT_HEIGHT_PX);
    }

    private static int topIn(ScrollView scroll, View row) {
        Rect bounds = new Rect();
        scroll.offsetDescendantRectToMyCoords(row, bounds);
        return bounds.top;
    }

    private static List<View> expandableRows(View page) {
        List<View> rows = new ArrayList<>();
        for (String name : AboutFixtures.visibleTexts(page)) {
            View row = AboutFixtures.clickableWithText(page, name);
            if (row != null) {
                rows.add(row);
            }
        }
        return rows;
    }

    @Test
    public void backArrowClosesThePage() {
        FakeAboutHost host = host();

        AboutFixtures.withDescription(page(host), "Back").performClick();

        Assertions.assertThat(host.menu.closes).isEqualTo(1);
    }

    @Test
    public void copyKeepsTheOffStateOfAnAppliedPatch() {
        FakeAboutHost host = host("Material You accent");
        host.states.put("Material You accent", SwitchState.OFF);
        View page = page(host);

        AboutFixtures.withDescription(page, "Copy patch status").performClick();

        ClipboardManager clipboard = this.activity.getSystemService(ClipboardManager.class);
        Assertions.assertThat(clipboard.getPrimaryClip().getItemAt(0).getText().toString())
            .contains("\n- Material You accent: Off\n");
    }

    @Test
    public void copyPutsPlainTextOnTheClipboard() {
        View page = page(host("AMOLED dark theme"));

        AboutFixtures.withDescription(page, "Copy patch status").performClick();

        ClipboardManager clipboard = this.activity.getSystemService(ClipboardManager.class);
        Assertions.assertThat(clipboard.getPrimaryClip().getItemAt(0).getText().toString())
            .isEqualTo("Pepper 8.22.05\nhxreborn patches 1.94.0-dev.9\nApplied (1)\n- AMOLED dark theme\n"
                    + "Not applied (3)\n- Disable analytics\n- Material You accent\n- Show event icons");
    }

}
