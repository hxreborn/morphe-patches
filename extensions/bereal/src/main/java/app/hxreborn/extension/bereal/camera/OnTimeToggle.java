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
package app.hxreborn.extension.bereal.camera;

import java.lang.ref.WeakReference;
import java.time.Instant;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.bereal.settings.PatchContext;
import app.hxreborn.extension.bereal.settings.SettingsStyle;
import app.hxreborn.extension.shared.dimensions.Dimensions;

@SuppressWarnings("unused")
public final class OnTimeToggle {

    private static final String VIEW_TAG = "hxreborn_on_time_toggle";

    private static final long HOST_STATE_CHECK_MS = 500;

    private static final int HEIGHT_DP = 48;

    private static final int PILL_HEIGHT_DP = 36;

    private static final int TITLE_ROW_CENTER_DP = 32;

    private static final int END_DP = 20;

    private static final int ICON_DP = 16;

    private static final int PADDING_DP = 12;

    private static final int GAP_DP = 6;

    private static final int OFF_FILL = 0x26FFFFFF;

    private static final int RIPPLE = 0x33808080;

    private static WeakReference<OnTimeToggle> active = new WeakReference<>(null);

    private static volatile boolean sendsLate;

    private final Activity activity;

    private final ViewGroup content;

    private final Object lifecycleOwner;

    private final Object cameraViewModel;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable hostStateCheck = this::checkHostState;

    private final LinearLayout pill;

    private final ImageView icon;

    private final TextView label;

    private boolean removed;

    private boolean insetsApplied;

    private OnTimeToggle(Activity activity, ViewGroup content, Object lifecycleOwner, Object cameraViewModel) {
        this.activity = activity;
        this.content = content;
        this.lifecycleOwner = lifecycleOwner;
        this.cameraViewModel = cameraViewModel;

        this.pill = new LinearLayout(activity);
        this.pill.setTag(VIEW_TAG);
        this.pill.setOrientation(LinearLayout.HORIZONTAL);
        this.pill.setGravity(Gravity.CENTER_VERTICAL);
        this.pill.setClickable(true);
        this.pill.setVisibility(View.GONE);
        this.pill.setOnClickListener((view) -> flip());
        this.pill.setOnApplyWindowInsetsListener((view, insets) -> {
            if (!this.insetsApplied && insets.getSystemWindowInsetTop() > 0) {
                this.insetsApplied = true;
                topMargin(insets.getSystemWindowInsetTop());
            }
            return insets;
        });

        this.icon = new ImageView(activity);
        this.icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        final Drawable clock = SettingsStyle.hostIcon(activity, clockIconId());
        if (clock != null) {
            this.icon.setImageDrawable(clock.mutate());
            final LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(ICON_DP), dp(ICON_DP));
            iconParams.setMarginEnd(dp(GAP_DP));
            this.pill.addView(this.icon, iconParams);
        }

        this.label = new TextView(activity);
        this.label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        this.label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        this.label.setSingleLine(true);
        this.label.setIncludeFontPadding(false);
        this.label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.pill.addView(this.label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        render();
    }

    static int clockIconId() {
        return 0;
    }

    public static void cameraOpened(Object cameraViewModel, Object hostContext, Object lifecycleOwner) {
        if (!PatchSettings.REMOVE_LATE_FLAG.get() || lifecycleOwner == null) {
            return;
        }
        final Activity activity = PatchContext.activityFor(hostContext);
        if (activity == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            final ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null || activity.isFinishing()) {
                return;
            }
            final OnTimeToggle current = active.get();
            if (current != null && current.content == content && current.cameraViewModel == cameraViewModel
                    && current.lifecycleOwner == lifecycleOwner && content.findViewWithTag(VIEW_TAG) != null) {
                return;
            }
            if (current != null) {
                current.remove();
            }
            final OnTimeToggle toggle = new OnTimeToggle(activity, content, lifecycleOwner, cameraViewModel);
            active = new WeakReference<>(toggle);
            toggle.attach();
        });
    }

    public static void photoCaptured() {
        sendsLate = false;
    }

    static boolean sendsOnTime() {
        return PatchSettings.REMOVE_LATE_FLAG.get() && !sendsLate;
    }

    static void choose(boolean onTime) {
        sendsLate = !onTime;
    }

    private void attach() {
        final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(HEIGHT_DP), Gravity.TOP | Gravity.END);
        params.setMarginEnd(dp(END_DP));
        params.topMargin = titleRowTop(0);
        this.content.addView(this.pill, params);
        this.pill.requestApplyInsets();
        this.handler.postDelayed(this.hostStateCheck, HOST_STATE_CHECK_MS);
    }

    private void remove() {
        if (this.removed) {
            return;
        }
        this.removed = true;
        this.handler.removeCallbacks(this.hostStateCheck);
        this.content.removeView(this.pill);
        if (active.get() == this) {
            active.clear();
        }
    }

    private void checkHostState() {
        if (this.removed) {
            return;
        }
        if (this.activity.isFinishing() || this.activity.isDestroyed()
                || CameraScreenState.lifecycleDestroyed(this.lifecycleOwner)) {
            remove();
            return;
        }
        final boolean show = offersChoice();
        if (show && this.pill.getVisibility() != View.VISIBLE) {
            render();
        }
        this.pill.setVisibility(show ? View.VISIBLE : View.GONE);
        this.handler.postDelayed(this.hostStateCheck, HOST_STATE_CHECK_MS);
    }

    private boolean offersChoice() {
        return PatchSettings.REMOVE_LATE_FLAG.get() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && this.activity.hasWindowFocus() && CameraScreenState.reviewing(this.cameraViewModel)
                && CameraScreenState.displaysLateBy(this.cameraViewModel) && LateFlag.isLate(Instant.now())
                && CameraScreenState.lifecycleResumed(this.lifecycleOwner);
    }

    private void flip() {
        choose(!sendsOnTime());
        render();
        this.pill.announceForAccessibility(sendsOnTime() ? "Sends as on time" : "Sends as late");
    }

    private void render() {
        final boolean onTime = sendsOnTime();
        final int text = onTime ? Color.BLACK : Color.WHITE;
        this.label.setText(onTime ? "On time" : "Late");
        this.label.setTextColor(text);
        this.icon.setColorFilter(text, PorterDuff.Mode.SRC_IN);
        this.pill.setBackground(background(onTime ? Color.WHITE : OFF_FILL));
        this.pill.setPadding(dp(PADDING_DP), 0, dp(PADDING_DP), 0);
        this.pill.setContentDescription(onTime ? "Sends this BeReal as on time. Tap to send it as late."
                : "Sends this BeReal as late. Tap to send it as on time.");
    }

    private Drawable background(int fill) {
        final float radius = Dimensions.dpExact(this.activity, PILL_HEIGHT_DP / 2f);
        final GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(radius);
        final GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radius);
        final int inset = dp(HEIGHT_DP - PILL_HEIGHT_DP) / 2;
        return new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(RIPPLE), shape, mask), 0, inset, 0, inset);
    }

    private void topMargin(int statusBarInset) {
        final ViewGroup.LayoutParams params = this.pill.getLayoutParams();
        if (params instanceof FrameLayout.LayoutParams) {
            ((FrameLayout.LayoutParams) params).topMargin = titleRowTop(statusBarInset);
            this.pill.setLayoutParams(params);
        }
    }

    private int titleRowTop(int statusBarInset) {
        return statusBarInset + dp(TITLE_ROW_CENTER_DP) - dp(HEIGHT_DP) / 2;
    }

    private int dp(float value) {
        return Dimensions.dp(this.activity, value);
    }

}
