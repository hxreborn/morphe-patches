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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;

@RunWith(RobolectricTestRunner.class)
public class SectionedDialogTest {

    private static final int FEW_ROWS = 8;

    private static final int MANY_ROWS = 9;

    @Test
    public void shortMenuListsEveryRowUnderItsSection() {
        TestSectionedDialog menu = show(FEW_ROWS);

        Assertions.assertThat(shownText(menu, "Search settings")).isNull();
        Assertions.assertThat(shownText(menu, "Chats")).isNotNull();
        Assertions.assertThat(shownText(menu, "Chat option 0")).isNotNull();
        Assertions.assertThat(shownText(menu, "Empty")).isNull();
        Assertions.assertThat(shownText(menu, "Missing patch")).isNull();
    }

    @Test
    public void longMenuOpensASectionAndBackReturns() {
        TestSectionedDialog menu = show(MANY_ROWS);
        Assertions.assertThat(shownText(menu, "Chat option 0")).isNull();

        click(menu, "Chats");
        Assertions.assertThat(shownText(menu, "Chat option 0")).isNotNull();

        back(menu);
        Assertions.assertThat(shownText(menu, "Search settings")).isNotNull();
        Assertions.assertThat(menu.dialog.isShowing()).isTrue();
        back(menu);
        Assertions.assertThat(menu.dialog.isShowing()).isFalse();
    }

    @Test
    public void menuTestsRejectTwoRowsWithOneKey() {
        TestSectionedDialog menu = show(FEW_ROWS);
        menu.chatSwitches.add(menu.chatSwitches.get(0));

        Assertions.assertThatThrownBy(menu::refresh).hasMessageContaining("Chat option 0");
    }

    @Test
    public void updateMarksItsSettingAndSectionUntilTheSettingIsUsed() {
        // given
        TestSectionedDialog menu = show(MANY_ROWS);
        menu.chatSwitches.add(new TestSwitch("Added option", true));
        menu = updated(menu);
        Assertions.assertThat(isMarked(menu, "Chats")).isTrue();
        Assertions.assertThat(isMarked(menu, "Privacy")).isFalse();

        // when
        click(menu, "Chats");

        // then
        Assertions.assertThat(isMarked(menu, "Added option")).isTrue();
        Assertions.assertThat(isMarked(menu, "Chat option 0")).isFalse();
        menu.refresh();
        idle();
        Assertions.assertThat(isMarked(menu, "Added option")).isTrue();
        back(menu);
        Assertions.assertThat(isMarked(menu, "Chats")).isTrue();
        menu = reopened(menu);
        click(menu, "Chats");
        click(menu, "Added option");
        Assertions.assertThat(isMarked(menu, "Added option")).isFalse();
        back(menu);
        Assertions.assertThat(isMarked(menu, "Chats")).isFalse();
        menu = reopened(menu);
        Assertions.assertThat(isMarked(menu, "Chats")).isFalse();
    }

    @Test
    public void singleRowOnTheFirstListIsMarkedUntilItIsUsed() {
        // given
        TestSectionedDialog menu = show(MANY_ROWS);
        menu.singleRowSection = true;

        // when
        TestSectionedDialog updated = reopened(updated(menu));
        boolean marked = isMarked(updated, "Lone option");
        click(updated, "Lone option");

        // then
        Assertions.assertThat(marked).isTrue();
        Assertions.assertThat(isMarked(updated, "Lone option")).isFalse();
        Assertions.assertThat(isMarked(reopened(updated), "Lone option")).isFalse();
    }

    @Test
    public void markIsSpokenWithTheTitleOfASwitch() {
        TestSectionedDialog menu = show(MANY_ROWS);
        menu.chatSwitches.add(new TestSwitch("Added option", true));
        menu = updated(menu);

        click(menu, "Chats");

        View row = (View) RowLabels.of((View) shownText(menu, "Added option").getParent()).getParent();
        Assertions.assertThat(row.getContentDescription().toString())
            .isEqualTo("Added option, New. Added option description");
    }

    @Test
    public void hiddenSettingIsMarkedOnceItsRowCanBeUsed() {
        // given
        TestSectionedDialog menu = show(MANY_ROWS);
        menu.chatSwitches.add(new TestSwitch("Added option", true));
        menu.lastChatRowUsable = false;

        // when
        menu = updated(menu);
        boolean markedWhileHidden = isMarked(menu, "Chats");
        click(menu, "Chats");
        menu.lastChatRowUsable = true;
        menu = reopened(menu);

        // then
        Assertions.assertThat(markedWhileHidden).isFalse();
        Assertions.assertThat(isMarked(menu, "Chats")).isTrue();
        click(menu, "Chats");
        Assertions.assertThat(isMarked(menu, "Added option")).isTrue();
    }

    @Test
    public void markedTitleKeepsTheSideOfItsText() {
        TestSectionedDialog menu = show(MANY_ROWS);
        menu.chatSwitches.add(new TestSwitch("Added option", true));
        menu.chatSwitches.add(new TestSwitch("אפשרות", true));
        menu = updated(menu);

        click(menu, "Chats");

        Assertions.assertThat(titleGravity(menu, "Added option")).isEqualTo(Gravity.LEFT);
        Assertions.assertThat(titleGravity(menu, "אפשרות")).isEqualTo(Gravity.RIGHT);
    }

    @Test
    public void searchMarksOnlyUnusedSettings() {
        // given
        TestSectionedDialog menu = show(MANY_ROWS);
        menu.singleRowSection = true;
        menu.chatSwitches.add(new TestSwitch("Added option", true));
        menu = updated(menu);
        click(menu, "Chats");
        click(menu, "Added option");
        back(menu);

        // when
        click(menu, "Search settings");
        ((EditText) find(root(menu), "")).setText("option");
        idle();

        // then
        Assertions.assertThat(isMarked(menu, "Lone option")).isTrue();
        Assertions.assertThat(shownText(menu, "Added option")).isNotNull();
        Assertions.assertThat(isMarked(menu, "Added option")).isFalse();
    }

    @Test
    public void shortMenuStoresAndMarksNothing() {
        TestSectionedDialog menu = show(FEW_ROWS);

        Assertions.assertThat(menuState(menu).getAll()).isEmpty();
    }

    @Test
    public void refreshKeepsTheOpenSectionWithItsNewRows() {
        TestSectionedDialog menu = show(MANY_ROWS);
        click(menu, "Chats");

        menu.chatSwitches.add(new TestSwitch("Added option", true));
        menu.refresh();
        idle();

        Assertions.assertThat(shownText(menu, "Added option")).isNotNull();
        back(menu);
        Assertions.assertThat(shownText(menu, "Privacy")).isNotNull();
    }

    @Test
    public void refreshReturnsToTheMenuWhenSectionsAreGone() {
        TestSectionedDialog menu = show(MANY_ROWS);
        click(menu, "Chats");

        menu.chatSwitches.remove(0);
        menu.refresh();
        idle();

        Assertions.assertThat(shownText(menu, "Chat option 1")).isNotNull();
        Assertions.assertThat(shownText(menu, "Hide typing")).isNotNull();
    }

    @Test
    public void refreshKeepsTheSearchAndBackEndsIt() {
        TestSectionedDialog menu = show(MANY_ROWS);
        click(menu, "Search settings");
        ((EditText) find(root(menu), "")).setText("typing");
        idle();
        Assertions.assertThat(shownText(menu, "Hide typing")).isNotNull();
        Assertions.assertThat(shownText(menu, "Chats")).isNull();

        menu.refresh();
        idle();

        Assertions.assertThat(shownText(menu, "Hide typing")).isNotNull();
        Assertions.assertThat(shownText(menu, "Chats")).isNull();
        back(menu);
        Assertions.assertThat(shownText(menu, "Chats")).isNotNull();
        Assertions.assertThat(menu.dialog.isShowing()).isTrue();
    }

    @Test
    public void searchKeepsAHiddenPanelHidden() {
        // given
        TestSectionedDialog menu = show(MANY_ROWS);
        click(menu, "Search settings");
        ((EditText) find(root(menu), "")).setText("typing");
        idle();

        // when
        back(menu);
        idle();

        // then
        Assertions.assertThat(menu.hiddenPanel.getVisibility()).isEqualTo(View.GONE);
    }

    @Test
    public void backArrowEndsTheSearchBeforeItClosesTheMenu() {
        // given
        TestSectionedDialog menu = show(MANY_ROWS);
        click(menu, "Search settings");

        // when
        pressBackArrow(menu);

        // then
        Assertions.assertThat(menu.dialog.isShowing()).isTrue();
        Assertions.assertThat(shownText(menu, "Search settings")).isNotNull();
        pressBackArrow(menu);
        Assertions.assertThat(menu.dialog.isShowing()).isFalse();
    }

    private static void pressBackArrow(TestSectionedDialog menu) {
        ArrayList<View> arrows = new ArrayList<>();
        root(menu).findViewsWithText(arrows, "Back", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
        arrows.get(0).performClick();
        idle();
    }

    private static TestSectionedDialog show(int chatRows) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        TestSectionedDialog menu = new TestSectionedDialog(activity, chatRows);
        menu.show();
        idle();
        return menu;
    }

    private static void back(TestSectionedDialog menu) {
        menu.dialog.onBackPressed();
        idle();
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static void click(TestSectionedDialog menu, String text) {
        View view = shownText(menu, text);
        while (!view.hasOnClickListeners()) {
            view = (View) view.getParent();
        }
        view.performClick();
        idle();
    }

    private static View root(TestSectionedDialog menu) {
        return menu.dialog.findViewById(android.R.id.content);
    }

    private static TextView shownText(TestSectionedDialog menu, String text) {
        TextView found = find(root(menu), text);
        return (found != null && !(found instanceof EditText)) ? found : null;
    }

    private static TextView find(View view, String text) {
        if (view.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (view instanceof TextView label && text.contentEquals(label.getText())) {
            return label;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = find(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static TestSectionedDialog updated(TestSectionedDialog menu) {
        menuState(menu).edit().putString(NewSettings.BUNDLE_KEY, "older").commit();
        return reopened(menu);
    }

    private static TestSectionedDialog reopened(TestSectionedDialog menu) {
        TestSectionedDialog next = new TestSectionedDialog(menu.activity(), 0);
        next.chatSwitches.addAll(menu.chatSwitches);
        next.singleRowSection = menu.singleRowSection;
        next.lastChatRowUsable = menu.lastChatRowUsable;
        next.show();
        idle();
        return next;
    }

    private static SharedPreferences menuState(TestSectionedDialog menu) {
        return menu.activity().getSharedPreferences(NewSettings.FILE_NAME, Context.MODE_PRIVATE);
    }

    private static int titleGravity(TestSectionedDialog menu, String title) {
        return ((LinearLayout.LayoutParams) shownText(menu, title).getLayoutParams()).gravity;
    }

    private static boolean isMarked(TestSectionedDialog menu, String title) {
        TextView shown = shownText(menu, title);
        CharSequence spoken = shown.getContentDescription();
        boolean marked = shown.getCompoundDrawablesRelative()[2] != null;
        Assertions.assertThat((spoken != null) ? spoken.toString() : null).isEqualTo(marked ? title + ", New" : null);
        return marked;
    }

}
