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
package app.hxreborn.extension.deepseek.settings;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class LoginEntry {

    static final String PILL_TAG = "hx_patches_login_entry";

    private static final String ROUTE_PREFIX = " route=";

    private static final String ENTRY_ROUTE = "com.deepseek.chat.ui.pages.AuthNestedGraph.MainEntryRoute";

    private static final String LABEL_NAME = "hx_deepseek_login_entry_label";

    private static final String LABEL_ENGLISH = "Patches";

    private static final String ACCOUNTS_LABEL_NAME = "hx_deepseek_accounts_sign_in_label";

    private static final String ACCOUNTS_LABEL_ENGLISH = "Saved accounts";

    private static final int CORNER_RADIUS_DP = 16;

    private static final int STROKE_DP = 1;

    private static final int HORIZONTAL_PADDING_DP = 14;

    private static final int VERTICAL_PADDING_DP = 7;

    private static final int START_MARGIN_DP = 16;

    private static final int TOP_MARGIN_DP = 10;

    private static final int MIN_TOUCH_TARGET_DP = 48;

    private static final float LABEL_SP = 14f;

    private final WeakReference<Activity> activity;

    private boolean opensAccounts;

    private WeakReference<TextView> pill = new WeakReference<>(null);

    private boolean onEntryRoute;

    LoginEntry(WeakReference<Activity> activity) {
        this.activity = activity;
    }

    static boolean isEntryRoute(String destination) {
        if (destination == null) {
            return false;
        }
        String marker = ROUTE_PREFIX + ENTRY_ROUTE;
        int start = destination.length() - marker.length();
        return start >= 0 && destination.endsWith(marker) && destination.indexOf(ROUTE_PREFIX) == start;
    }

    static boolean shouldShow(boolean onEntryRoute, boolean switchEnabled) {
        return onEntryRoute && switchEnabled;
    }

    void update(String destination) {
        this.onEntryRoute = isEntryRoute(destination);
        Activity host = this.activity.get();
        View existing = this.pill.get();
        if (host == null || (!this.onEntryRoute && existing == null)) {
            return;
        }
        if (existing == null && !attachPill(host)) {
            return;
        }
        refresh();
    }

    private void refresh() {
        TextView view = this.pill.get();
        if (view == null) {
            return;
        }
        this.opensAccounts = this.onEntryRoute && canReturnToSavedAccount();
        boolean show = shouldShow(this.onEntryRoute, this.opensAccounts || PatchSettings.loginScreenButton());
        view.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            view.setText(this.opensAccounts
                    ? MenuStrings.text(view.getContext(), ACCOUNTS_LABEL_NAME, ACCOUNTS_LABEL_ENGLISH)
                    : MenuStrings.text(view.getContext(), LABEL_NAME, LABEL_ENGLISH));
            view.bringToFront();
        }
    }

    private void openMenu() {
        if (this.opensAccounts) {
            PatchesRowClick.openAccounts();
        } else {
            PatchesRowClick.open();
        }
    }

    private static boolean canReturnToSavedAccount() {
        return false;
    }

    private boolean attachPill(Activity host) {
        View content = host.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) {
            Log.w(PatchSettings.LOG_TAG, "Sign-in content is not a FrameLayout, no Patches button added");
            return false;
        }
        FrameLayout frame = (FrameLayout) content;
        TextView existing = frame.findViewWithTag(PILL_TAG);
        if (existing != null) {
            this.pill = new WeakReference<>(existing);
            return true;
        }
        LoginEntryPill view = createPill(host);
        frame.addView(view);
        view.requestApplyInsets();
        this.pill = new WeakReference<>(view);
        return true;
    }

    private LoginEntryPill createPill(Activity host) {
        MenuPalette palette = MenuPalette.read(host);
        LoginEntryPill view = new LoginEntryPill(host, this::refresh);
        view.setTag(PILL_TAG);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        view.setTextColor(palette.primaryText);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(Dimensions.dp(host, MIN_TOUCH_TARGET_DP));
        view.setPadding(Dimensions.dp(host, HORIZONTAL_PADDING_DP), Dimensions.dp(host, VERTICAL_PADDING_DP),
                Dimensions.dp(host, HORIZONTAL_PADDING_DP), Dimensions.dp(host, VERTICAL_PADDING_DP));
        GradientDrawable background = new GradientDrawable();
        background.setColor(palette.cardSurface);
        background.setCornerRadius(Dimensions.dp(host, CORNER_RADIUS_DP));
        background.setStroke(Dimensions.dp(host, STROKE_DP), palette.divider);
        view.setBackground(background);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        params.setMarginStart(Dimensions.dp(host, START_MARGIN_DP));
        params.topMargin = Dimensions.dp(host, TOP_MARGIN_DP);
        view.setLayoutParams(params);
        view.setOnClickListener((clicked) -> openMenu());
        view.setOnApplyWindowInsetsListener((target, insets) -> {
            FrameLayout.LayoutParams current = (FrameLayout.LayoutParams) target.getLayoutParams();
            current.topMargin = insets.getSystemWindowInsetTop() + Dimensions.dp(host, TOP_MARGIN_DP);
            target.setLayoutParams(current);
            return insets;
        });
        return view;
    }

}
