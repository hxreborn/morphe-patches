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

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import hx.gateway.CountryAddresses;
import hx.laboratory.LaboratoryCountry;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class CountryPicker implements TextWatcher {

    private static final String DIALOG_CHOICE_LAYOUT = "select_dialog_singlechoice_material";

    private static final String AUTOMATIC_SYMBOL = "\uD83C\uDF10";

    private static final String FLAG_GAP = "  ";

    private static final int REGIONAL_INDICATOR_A = 0x1F1E6;

    private static final float SCREEN_HEIGHT_SHARE = 0.75f;

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_PADDING_DP = 14;

    private static final int FIELD_CORNER_DP = 12;

    private static final int FIELD_TOP_DP = 12;

    private static final int LIST_TOP_DP = 8;

    private static final float FIELD_SP = 16f;

    private final Activity activity;

    private final SettingsStyle style;

    private final String savedCode;

    private final List<String> codes;

    private final Map<String, String> namesByCode = new HashMap<>();

    private final List<String> shownCodes = new ArrayList<>();

    private ArrayAdapter<String> adapter;

    private ListView list;

    CountryPicker(Activity activity, SettingsStyle style, String savedCode) {
        this.activity = activity;
        this.style = style;
        this.savedCode = savedCode;
        this.codes = new ArrayList<>(CountryAddresses.countriesWithCatalog());
        for (String code : this.codes) {
            this.namesByCode.put(code, name(activity, code));
        }
        Collator order = Collator.getInstance();
        Collections.sort(this.codes,
                (first, second) -> order.compare(this.namesByCode.get(first), this.namesByCode.get(second)));
        this.codes.add(0, LaboratoryCountry.NO_COUNTRY);
        this.namesByCode.put(LaboratoryCountry.NO_COUNTRY, name(activity, LaboratoryCountry.NO_COUNTRY));
    }

    static String title(Activity activity) {
        return MenuStrings.text(activity, "hx_moviebox_region", "Region");
    }

    static String nameWithFlag(Activity activity, String isoCode) {
        return flag(isoCode) + FLAG_GAP + name(activity, isoCode);
    }

    private static String name(Activity activity, String isoCode) {
        return isoCode.isEmpty() ? MenuStrings.text(activity, "hx_moviebox_region_automatic", "Automatic")
                : new Locale("", isoCode).getDisplayCountry();
    }

    private static String flag(String isoCode) {
        if (isoCode.isEmpty()) {
            return AUTOMATIC_SYMBOL;
        }
        StringBuilder indicators = new StringBuilder();
        for (char letter : isoCode.toCharArray()) {
            indicators.appendCodePoint(REGIONAL_INDICATOR_A + letter - 'A');
        }
        return indicators.toString();
    }

    void show(CountryListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.activity, this.style.dialogTheme())
            .setTitle(title(this.activity))
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null);
        this.adapter = new ArrayAdapter<>(builder.getContext(), choiceLayout());
        this.list = new ListView(builder.getContext());
        this.list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        this.list.setDivider(null);
        this.list.setAdapter(this.adapter);
        AlertDialog dialog = builder.setView(content()).create();
        this.list.setOnItemClickListener((parent, row, position, id) -> {
            dialog.dismiss();
            listener.onCountryChosen(this.shownCodes.get(position));
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
        this.style.styleDialog(dialog);
        limitHeight(dialog.getWindow());
        MaterialDialogStyle.tintChoices(this.list, this.style);
        showMatches("");
    }

    private void limitHeight(Window window) {
        int screenHeight = this.activity.getResources().getDisplayMetrics().heightPixels;
        window.setLayout(window.getAttributes().width, Math.round(screenHeight * SCREEN_HEIGHT_SHARE));
    }

    @SuppressLint("DiscouragedApi")
    private static int choiceLayout() {
        int dialogChoice = Resources.getSystem().getIdentifier(DIALOG_CHOICE_LAYOUT, "layout", "android");
        return (dialogChoice != 0) ? dialogChoice : android.R.layout.simple_list_item_single_choice;
    }

    private LinearLayout content() {
        EditText search = new EditText(this.activity);
        String hint = MenuStrings.text(this.activity, "hx_moviebox_region_search", "Search countries");
        search.setHint(hint);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setTextSize(FIELD_SP);
        search.setTextColor(this.style.primaryText);
        search.setHintTextColor(this.style.secondaryText);
        search.setBackground(this.style.rounded(SettingsStyle.FIELD_SURFACE, FIELD_CORNER_DP));
        search.setBackgroundTintList((ColorStateList) null);
        int padding = this.style.dp(FIELD_PADDING_DP);
        search.setPadding(padding, padding, padding, padding);
        search.addTextChangedListener(this);

        LinearLayout content = new LinearLayout(this.activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setFocusableInTouchMode(true);
        LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        int inset = this.style.dp(FIELD_INSET_DP);
        field.setMargins(inset, this.style.dp(FIELD_TOP_DP), inset, this.style.dp(LIST_TOP_DP));
        content.addView(search, field);
        LinearLayout.LayoutParams rows = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        content.addView(this.list, rows);
        return content;
    }

    private void showMatches(String typed) {
        String wanted = typed.trim().toLowerCase(Locale.getDefault());
        this.shownCodes.clear();
        this.adapter.setNotifyOnChange(false);
        this.adapter.clear();
        for (String code : this.codes) {
            String name = this.namesByCode.get(code);
            if (name.toLowerCase(Locale.getDefault()).contains(wanted)) {
                this.shownCodes.add(code);
                this.adapter.add(nameWithFlag(this.activity, code));
            }
        }
        this.adapter.notifyDataSetChanged();
        this.list.clearChoices();
        int selected = this.shownCodes.indexOf(this.savedCode);
        if (selected >= 0) {
            this.list.setItemChecked(selected, true);
        }
    }

    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable text) {
        showMatches(text.toString());
    }

}
