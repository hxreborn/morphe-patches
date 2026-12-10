/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.localsend.network;

import java.util.List;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.hxreborn.extension.localsend.PatchSettings;
import app.hxreborn.extension.localsend.settings.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;

@SuppressWarnings("unused")
public final class NetworkAddressesActivity extends Activity {

    private static final String FLUTTER_PREFERENCES = "FlutterSharedPreferences";

    private static final String PORT_KEY = "flutter.ls_port";

    private static final int DEFAULT_PORT = 53317;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int GAP_DP = 16;

    private static final int CARD_PADDING_DP = 16;

    private static final int ROW_GAP_DP = 12;

    private static final int COPY_TARGET_DP = 48;

    private static final int COPY_ICON_DP = 24;

    private static final float VALUE_SP = 17;

    private static final float LABEL_SP = 13;

    private SettingsStyle style;

    private NetworkStrings strings;

    private LinearLayout addresses;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        this.style = new SettingsStyle(this);
        this.strings = new NetworkStrings(this);
        setTitle(this.strings.title());
        setContentView(createPage());
    }

    @Override
    protected void onStart() {
        super.onStart();
        showAddresses();
    }

    private View createPage() {
        LinearLayout column = MenuLayout.createColumn(this);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(this.style.text(this.strings.intro(), SettingsStyle.BODY_SP, this.style.secondaryText, null),
                wrap());
        this.addresses = new LinearLayout(this);
        this.addresses.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listParams = wrap();
        listParams.topMargin = this.style.dp(GAP_DP);
        column.addView(this.addresses, listParams);

        LargeTopAppBar appBar = this.style.largeTopAppBar(this.strings.title(), this::finish, null);
        ScrollView scroll = new ScrollView(this);
        this.style.fadeScrollEdges(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(column),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        appBar.collapseOnScroll(scroll);
        LinearLayout page = MenuLayout.createColumn(this);
        page.setBackgroundColor(this.style.screenBackground);
        page.setOnApplyWindowInsetsListener(NetworkAddressesActivity::applySystemBarInsets);
        page.addView(appBar.pinnedRow());
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    private void showAddresses() {
        this.addresses.removeAllViews();
        List<InterfaceAddress> current = InterfaceAddress.current();
        if (current.isEmpty()) {
            this.addresses.addView(
                    this.style.text(this.strings.empty(), SettingsStyle.BODY_SP, this.style.secondaryText, null),
                    wrap());
            return;
        }
        int port = port();
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(this.style.rounded(this.style.cardSurface, SettingsStyle.CARD_RADIUS_DP));
        int padding = this.style.dp(CARD_PADDING_DP);
        card.setPadding(padding, padding, padding, padding);
        for (int index = 0; index < current.size(); index++) {
            InterfaceAddress entry = current.get(index);
            LinearLayout.LayoutParams params = wrap();
            params.topMargin = (index == 0) ? 0 : this.style.dp(ROW_GAP_DP);
            card.addView(row(entry.interfaceName, InterfaceAddress.withPort(entry.address, port)), params);
        }
        this.addresses.addView(card, wrap());
    }

    private int port() {
        SharedPreferences preferences = getSharedPreferences(FLUTTER_PREFERENCES, Context.MODE_PRIVATE);
        try {
            return (int) preferences.getLong(PORT_KEY, DEFAULT_PORT);
        } catch (ClassCastException ex) {
            Log.w(PatchSettings.LOG_TAG, "The saved port has an unexpected type", ex);
            return DEFAULT_PORT;
        }
    }

    private View row(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(this.style.text(label, LABEL_SP, this.style.secondaryText, null), wrap());
        texts.addView(this.style.text(value, VALUE_SP, this.style.primaryText, this.style.medium), wrap());
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView copy = new ImageView(this);
        copy.setImageDrawable(this.style.hostIcon("hx_localsend_ic_clipboard", this.style.accent));
        copy.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int iconPadding = this.style.dp((COPY_TARGET_DP - COPY_ICON_DP) / 2);
        copy.setPadding(iconPadding, iconPadding, iconPadding, iconPadding);
        copy.setBackground(this.style.ripple(COPY_TARGET_DP / 2));
        copy.setContentDescription(this.strings.copy());
        copy.setOnClickListener((view) -> copyToClipboard(label, value));
        row.addView(copy, new LinearLayout.LayoutParams(this.style.dp(COPY_TARGET_DP), this.style.dp(COPY_TARGET_DP)));
        return row;
    }

    private void copyToClipboard(String label, String value) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, this.strings.copied(), Toast.LENGTH_SHORT).show();
        }
    }

    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

}
