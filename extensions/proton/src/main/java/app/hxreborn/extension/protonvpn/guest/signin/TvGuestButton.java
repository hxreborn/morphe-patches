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
package app.hxreborn.extension.protonvpn.guest.signin;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.hxreborn.extension.proton.theme.PatchesTheme;

@SuppressWarnings("unused")
public final class TvGuestButton {

    private static final int BUTTON_ID = 0x47500001;

    private static final int BOTTOM_MARGIN_DP = 72;

    private static final int PADDING_HORIZONTAL_DP = 16;

    private static final int PADDING_VERTICAL_DP = 10;

    private static final int CORNER_RADIUS_DP = 50;

    private static final int TEXT_SIZE_SP = 16;

    private static final int FOCUSED_FILL = Color.WHITE;

    private static final int FOCUSED_TEXT = 0xFF1C1B24;

    private TvGuestButton() {
    }

    public static void attach(Activity activity) {
        attach(activity, TvGuestSignIn.guestIntent(activity), labelId());
    }

    static void attach(Activity activity, Intent guestIntent, int labelId) {
        TextView button = new TextView(activity);
        button.setId(BUTTON_ID);
        button.setText(activity.getString(labelId));
        button.setTextSize(TEXT_SIZE_SP);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        button.setFocusable(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            button.setDefaultFocusHighlightEnabled(false);
        }
        int horizontalPadding = PatchesTheme.dpToPx(activity, PADDING_HORIZONTAL_DP);
        int verticalPadding = PatchesTheme.dpToPx(activity, PADDING_VERTICAL_DP);
        button.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);
        button.setBackground(focusBackground(activity));
        button.setTextColor(new ColorStateList(new int[][] { { android.R.attr.state_focused }, {} },
                new int[] { FOCUSED_TEXT, Color.WHITE }));
        button.setOnClickListener((view) -> TvGuestSignIn.open(activity, guestIntent));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = PatchesTheme.dpToPx(activity, BOTTOM_MARGIN_DP);
        activity.addContentView(button, params);
    }

    public static boolean dispatchKeyEvent(Activity activity, KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN) {
            return false;
        }
        View button = activity.findViewById(BUTTON_ID);
        if (button == null) {
            return false;
        }
        if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP && !button.hasFocus()) {
            return button.requestFocus();
        }
        if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN && button.hasFocus()) {
            return focusHostScreen(activity, button);
        }
        return false;
    }

    private static boolean focusHostScreen(Activity activity, View button) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        View hostScreen = content.getChildAt(0);
        if (hostScreen == null || hostScreen == button) {
            return false;
        }
        Rect buttonBounds = new Rect();
        button.getDrawingRect(buttonBounds);
        content.offsetDescendantRectToMyCoords(button, buttonBounds);
        return hostScreen.requestFocus(View.FOCUS_DOWN, buttonBounds);
    }

    private static StateListDrawable focusBackground(Context context) {
        StateListDrawable background = new StateListDrawable();
        background.addState(new int[] { android.R.attr.state_focused },
                PatchesTheme.createRoundedRectangle(context, FOCUSED_FILL, CORNER_RADIUS_DP));
        return background;
    }

    static int labelId() {
        return 0;
    }

}
