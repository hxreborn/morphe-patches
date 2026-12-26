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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class LanguageRow {

    private static final String TITLE = "Language";

    private static final String SYSTEM_DEFAULT = "System default";

    private static final Map<String, String> CHINESE_NAMES = Map.of("zh-CN", "简体中文", "zh-TW", "繁體中文");

    private static final String FEEDBACK = "Something sounds off? %1$s";

    private static final String FEEDBACK_LINK = "Improve it on GitHub";

    private static final List<Locale> BUILT_IN = List.of(Locale.ROOT, Locale.ENGLISH);

    private static final int LINK_MIN_HEIGHT_DP = 48;

    private static final int DIALOG_PADDING_DP = 24;

    private static final int LINK_RIPPLE_RADIUS_DP = 8;

    private static final String TRANSLATIONS_DIR = "morphe/strings";

    private static final String TRANSLATIONS_EXTENSION = ".json";

    private final AboutContent content;

    private final SettingsStyle style;

    private final RestartSetting setting;

    private TextView detail;

    private LanguageRow(AboutContent content) {
        MenuStrings.initialize(content.host.activity());
        this.content = content;
        this.style = content.host.style();
        this.setting = content.host.menu().setting(MenuLanguage.KEY, RestartPolicy.REQUIRED, MenuLanguage::selected);
    }

    static LinearLayout create(AboutContent content) {
        return new LanguageRow(content).row();
    }

    private LinearLayout row() {
        LinearLayout row = IconRow.create(this.content.host, AboutIcons.language(this.style.primaryText),
                this.content.text("hx_menu_language", TITLE), label(MenuLanguage.selected()));
        this.detail = IconRow.detail(row);
        row.setOnClickListener((view) -> choose());
        return row;
    }

    private void choose() {
        List<Locale> languages = languages(this.content);
        String[] labels = new String[languages.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = label(languages.get(index));
        }
        int checked = Math.max(0, languages.indexOf(MenuLanguage.selected()));
        AlertDialog dialog = new AlertDialog.Builder(this.content.host.activity(), this.style.dialogTheme())
            .setTitle(this.content.text("hx_menu_language", TITLE))
            .setSingleChoiceItems(labels, checked, (shown, which) -> {
                shown.dismiss();
                select(languages.get(which));
            })
            .setNegativeButton(this.content.text("hx_menu_cancel", "Cancel"), null)
            .create();
        if (languages.size() > BUILT_IN.size()) {
            dialog.getListView().addFooterView(translationFeedback(dialog.getContext()), null, false);
        }
        dialog.show();
        this.style.styleDialog(dialog);
    }

    private View translationFeedback(Context dialogContext) {
        String link = this.content.text("hx_menu_translation_fix", FEEDBACK_LINK);
        String sentence = this.content.text("hx_menu_translation_feedback", FEEDBACK, link);
        SpannableString styled = new SpannableString(sentence);
        int start = sentence.indexOf(link);
        if (start >= 0) {
            int end = start + link.length();
            styled.setSpan(new ForegroundColorSpan(this.style.accentText), start, end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            styled.setSpan(new UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        TextView line = this.style.text(sentence, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        line.setText(styled);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setMinimumHeight(this.style.dp(LINK_MIN_HEIGHT_DP));
        int padding = dialogPadding(dialogContext);
        line.setPaddingRelative(padding, 0, padding, 0);
        line.setBackground(this.style.ripple(LINK_RIPPLE_RADIUS_DP));
        line.setOnClickListener(
                (view) -> AboutLinks.openUrl(this.content.host.activity(), AboutLinks.TRANSLATIONS_URL));
        FrameLayout footer = new FrameLayout(dialogContext);
        footer.addView(line);
        return footer;
    }

    private int dialogPadding(Context dialogContext) {
        TypedArray values = dialogContext.obtainStyledAttributes(new int[] { android.R.attr.dialogPreferredPadding });
        try {
            return values.getDimensionPixelSize(0, this.style.dp(DIALOG_PADDING_DP));
        } finally {
            values.recycle();
        }
    }

    private void select(Locale language) {
        if (language.equals(MenuLanguage.selected())) {
            return;
        }
        MenuLanguage.select(language);
        MenuLanguage.apply(this.content.host.activity());
        this.detail.setText(label(language));
        this.setting.changed();
    }

    private String label(Locale language) {
        if (Locale.ROOT.equals(language)) {
            return this.content.text("hx_menu_language_system", SYSTEM_DEFAULT);
        }
        String chineseName = CHINESE_NAMES.get(language.toLanguageTag());
        if (chineseName != null) {
            return chineseName;
        }
        String name = language.getDisplayName(language);
        return name.isEmpty() ? name : name.substring(0, 1).toUpperCase(language) + name.substring(1);
    }

    private static List<Locale> languages(AboutContent content) {
        List<Locale> languages = new ArrayList<>(BUILT_IN);
        String[] files;
        try {
            files = content.host.activity().getAssets().list(TRANSLATIONS_DIR);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Translations listing failed", ex);
            return languages;
        }
        if (files == null) {
            return languages;
        }
        for (String file : files) {
            if (!file.endsWith(TRANSLATIONS_EXTENSION)) {
                continue;
            }
            String folder = file.substring(0, file.length() - TRANSLATIONS_EXTENSION.length());
            Locale language = Locale.forLanguageTag(folder.replace("-r", "-"));
            if (!languages.contains(language)) {
                languages.add(language);
            }
        }
        return languages;
    }

}
