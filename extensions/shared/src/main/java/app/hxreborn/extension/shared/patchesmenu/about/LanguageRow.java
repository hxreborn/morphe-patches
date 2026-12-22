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
import app.morphe.extension.shared.settings.AppLanguage;
import app.morphe.extension.shared.settings.BaseSettings;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class LanguageRow {

    private static final String TITLE = "Language";

    private static final String SYSTEM_DEFAULT = "System default";

    private static final String FEEDBACK = "Something sounds off? %1$s";

    private static final String FEEDBACK_LINK = "Improve it on GitHub";

    private static final List<AppLanguage> BUILT_IN = List.of(AppLanguage.DEFAULT, AppLanguage.EN);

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
        this.setting = content.host.menu()
            .setting(BaseSettings.MORPHE_LANGUAGE.key, RestartPolicy.REQUIRED, BaseSettings.MORPHE_LANGUAGE::get);
    }

    static LinearLayout create(AboutContent content) {
        return new LanguageRow(content).row();
    }

    private LinearLayout row() {
        LinearLayout row = IconRow.create(this.content.host, AboutIcons.language(this.style.secondaryText),
                this.content.text("hx_menu_language", TITLE), label(BaseSettings.MORPHE_LANGUAGE.get()));
        this.detail = IconRow.detail(row);
        row.setOnClickListener((view) -> choose());
        return row;
    }

    private void choose() {
        List<AppLanguage> languages = languages(this.content);
        String[] labels = new String[languages.size()];
        AppLanguage current = BaseSettings.MORPHE_LANGUAGE.get();
        int checked = 0;
        for (int index = 0; index < labels.length; index++) {
            AppLanguage language = languages.get(index);
            labels[index] = label(language);
            if (language == current) {
                checked = index;
            }
        }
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
            styled.setSpan(new ForegroundColorSpan(this.style.accent), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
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

    private void select(AppLanguage language) {
        if (language == BaseSettings.MORPHE_LANGUAGE.get()) {
            return;
        }
        BaseSettings.MORPHE_LANGUAGE.save(language);
        MenuStrings.applyLanguage(this.content.host.activity());
        this.detail.setText(label(language));
        this.setting.changed();
    }

    private String label(AppLanguage language) {
        if (language == AppLanguage.DEFAULT) {
            return this.content.text("hx_menu_language_system", SYSTEM_DEFAULT);
        }
        Locale locale = language.getLocale();
        String name = locale.getDisplayLanguage(locale);
        return name.isEmpty() ? name : name.substring(0, 1).toUpperCase(locale) + name.substring(1);
    }

    private static List<AppLanguage> languages(AboutContent content) {
        List<AppLanguage> languages = new ArrayList<>(BUILT_IN);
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
            String code = file.substring(0, file.length() - TRANSLATIONS_EXTENSION.length());
            try {
                AppLanguage language = AppLanguage.valueOf(code.toUpperCase(Locale.ROOT));
                if (!languages.contains(language)) {
                    languages.add(language);
                }
            } catch (IllegalArgumentException ex) {
                Log.w(SettingsRows.LOG_TAG, "No app language for translations " + file, ex);
            }
        }
        return languages;
    }

}
