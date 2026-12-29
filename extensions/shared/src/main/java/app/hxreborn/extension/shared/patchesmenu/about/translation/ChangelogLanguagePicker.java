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

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ListView;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.QueryListener;
import app.hxreborn.extension.shared.patchesmenu.SearchField;
import app.hxreborn.extension.shared.patchesmenu.SearchText;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.about.AboutContent;
import app.hxreborn.extension.shared.patchesmenu.about.LanguageRow;

final class ChangelogLanguagePicker {

    static final String TITLE = "Translate changelog into";

    static final String AUTOMATIC = "Automatic";

    static final String SEARCH_HINT = "Search languages";

    private static final float TITLE_SP = 24f;

    private static final int HEADER_PADDING_DP = 24;

    private static final int HEADER_BOTTOM_PADDING_DP = 8;

    private static final int SEARCH_TOP_MARGIN_DP = 16;

    private static final int SEARCH_RADIUS_DP = 24;

    private static final List<String> LANGUAGES = List.of("af", "am", "ar", "as", "az", "be", "bg", "bn", "bs", "ca",
            "ckb", "cs", "da", "de", "el", "es", "et", "eu", "fa", "fi", "fil", "fr", "ga", "gl", "gu", "he", "hi",
            "hr", "hu", "hy", "id", "is", "it", "ja", "ka", "kk", "km", "kn", "ko", "ku", "ky", "lo", "lt", "lv", "mk",
            "mn", "mr", "ms", "my", "nb", "ne", "nl", "or", "pa", "pl", "pt-BR", "pt-PT", "ro", "ru", "si", "sk", "sl",
            "sr", "sv", "sw", "ta", "te", "th", "tr", "uk", "ur", "uz", "vi", "zh-CN", "zh-TW", "zu");

    private final AboutContent content;

    ChangelogLanguagePicker(AboutContent content) {
        this.content = content;
    }

    void choose(Runnable chosen) {
        show(languages(), chosen);
    }

    void chooseOrFollowThePhone(Runnable chosen) {
        List<Locale> languages = languages();
        languages.add(0, Locale.ROOT);
        show(languages, chosen);
    }

    private void show(List<Locale> languages, Runnable chosen) {
        Activity activity = this.content.host.activity();
        SettingsStyle style = this.content.host.style();
        String[] labels = new String[languages.size()];
        List<SearchText> names = new ArrayList<>();
        for (int index = 0; index < labels.length; index++) {
            Locale language = languages.get(index);
            labels[index] = Locale.ROOT.equals(language) ? this.content.text("hx_menu_automatic", AUTOMATIC)
                    : LanguageRow.ownName(language);
            names.add(new SearchText(
                    labels[index] + " " + language.getDisplayName(Locale.ENGLISH) + " " + language.getDisplayName()));
        }
        int current = languages.indexOf(MenuLanguage.changelogLanguage(activity));
        LanguageSearchAdapter[] shownLanguages = new LanguageSearchAdapter[1];
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme())
            .setSingleChoiceItems(labels, current, (shown, which) -> {
                shown.dismiss();
                MenuLanguage.setChangelogLanguage(activity, languages.get(shownLanguages[0].languageAt(which)));
                chosen.run();
            })
            .setNegativeButton(this.content.text("hx_menu_cancel", "Cancel"), null)
            .create();
        dialog.setCustomTitle(titleWithSearch((query) -> {
            ListView list = dialog.getListView();
            shownLanguages[0].search(query);
            check(list, shownLanguages[0].positionOf(current));
            list.setSelection(0);
        }));
        dialog.show();
        ListView list = dialog.getListView();
        shownLanguages[0] = new LanguageSearchAdapter(list.getAdapter(), names);
        list.setAdapter(shownLanguages[0]);
        check(list, current);
        list.setSelection(Math.max(0, current));
        style.styleDialog(dialog);
        keepHeightAndAllowTyping(dialog.getWindow());
    }

    private static void check(ListView list, int position) {
        list.clearChoices();
        if (position >= 0) {
            list.setItemChecked(position, true);
        }
    }

    private static void keepHeightAndAllowTyping(Window window) {
        window.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        View decor = window.getDecorView();
        decor.post(() -> window.setLayout(window.getAttributes().width, decor.getHeight()));
    }

    private View titleWithSearch(QueryListener search) {
        Activity activity = this.content.host.activity();
        SettingsStyle style = this.content.host.style();
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        int padding = style.dp(HEADER_PADDING_DP);
        header.setPadding(padding, padding, padding, style.dp(HEADER_BOTTOM_PADDING_DP));
        header.addView(
                style.text(this.content.text("hx_menu_changelog_language", TITLE), TITLE_SP, style.primaryText, null));
        SearchField field = new SearchField(activity, style, this.content.text("hx_menu_search_languages", SEARCH_HINT),
                "", search);
        field.setBackground(style.rounded(style.screenBackground, SEARCH_RADIUS_DP));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = style.dp(SEARCH_TOP_MARGIN_DP);
        header.addView(field, params);
        return header;
    }

    private static List<Locale> languages() {
        List<Locale> languages = new ArrayList<>();
        for (String tag : LANGUAGES) {
            Locale language = Locale.forLanguageTag(tag);
            if (!language.getDisplayLanguage(language).equals(language.getLanguage())) {
                languages.add(language);
            }
        }
        Collator alphabet = Collator.getInstance();
        Collections.sort(languages,
                (first, second) -> alphabet.compare(LanguageRow.ownName(first), LanguageRow.ownName(second)));
        return languages;
    }

}
