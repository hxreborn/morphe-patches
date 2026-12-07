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
package app.hxreborn.extension.overpeak.cutscenes;

import java.io.IOException;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.hxreborn.extension.overpeak.PatchSettings;

@SuppressWarnings("unused")
public final class CutsceneSkipButton implements View.OnAttachStateChangeListener {

    private static final String LABEL = "Skip";

    private static final long POLL_INTERVAL_MS = 250;

    private static final int MARGIN_DP = 24;

    private static final int HORIZONTAL_PADDING_DP = 20;

    private static final int VERTICAL_PADDING_DP = 10;

    private static final int CORNER_RADIUS_DP = 24;

    private static final float TEXT_SIZE_SP = 16;

    private static final int BACKGROUND_COLOR = 0xB3000000;

    private final TextView button;

    private final float density;

    private final Runnable poll = this::poll;

    private SkipSignal signal;

    private CutsceneSkipButton(Activity activity) {
        this.density = activity.getResources().getDisplayMetrics().density;
        this.button = new TextView(activity);
        this.button.setText(LABEL);
        this.button.setTextColor(Color.WHITE);
        this.button.setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SIZE_SP);
        this.button.setPadding(dp(HORIZONTAL_PADDING_DP), dp(VERTICAL_PADDING_DP), dp(HORIZONTAL_PADDING_DP),
                dp(VERTICAL_PADDING_DP));
        GradientDrawable background = new GradientDrawable();
        background.setColor(BACKGROUND_COLOR);
        background.setCornerRadius(dp(CORNER_RADIUS_DP));
        this.button.setBackground(background);
        this.button.setVisibility(View.GONE);
        this.button.setOnClickListener((view) -> requestSkip());
        this.button.addOnAttachStateChangeListener(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        params.setMargins(dp(MARGIN_DP), dp(MARGIN_DP), dp(MARGIN_DP), dp(MARGIN_DP));
        ((ViewGroup) activity.getWindow().getDecorView()).addView(this.button, params);
    }

    public static void attach(Activity activity) {
        new CutsceneSkipButton(activity);
    }

    private static long sharedSlotAddress() {
        return 0;
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        this.button.post(this.poll);
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        this.button.removeCallbacks(this.poll);
    }

    private void poll() {
        try {
            if (this.signal == null) {
                this.signal = SkipSignal.open(sharedSlotAddress());
            }
            if (this.signal != null) {
                showWhileWindowOpen();
            }
            this.button.postDelayed(this.poll, POLL_INTERVAL_MS);
        } catch (IOException | ReflectiveOperationException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot read the cutscene skip signal", ex);
            this.button.setVisibility(View.GONE);
        }
    }

    private void showWhileWindowOpen() throws ReflectiveOperationException {
        if (this.signal.takeWindowOpen()) {
            this.button.setVisibility(View.VISIBLE);
            return;
        }
        this.signal.cancelSkip();
        this.button.setVisibility(View.GONE);
    }

    private void requestSkip() {
        this.button.setVisibility(View.GONE);
        if (this.signal == null) {
            return;
        }
        try {
            this.signal.requestSkip();
        } catch (ReflectiveOperationException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot request a cutscene skip", ex);
        }
    }

    private int dp(int value) {
        return Math.round(value * this.density);
    }

}
