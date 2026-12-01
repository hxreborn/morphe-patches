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
package app.hxreborn.extension.liftoff.settings;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.view.Gravity;
import android.view.View;
import android.widget.Switch;
import android.widget.TextView;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    static final float TITLE_SP = 24;
    static final float MESSAGE_SP = 14;

    static final float BUTTON_SP = 14;

    private static final int BUTTON_PADDING_DP = 16;

    private static final int BUTTON_HEIGHT_DP = 48;

    private static final int BUTTON_RADIUS_DP = 8;

    private static final int RIPPLE_ALPHA = 48;

    private static final int SWITCH_TRACK_ALPHA = 128;

    private static final int SWITCH_OFF_THUMB_ALPHA = 153;

    private static final int SWITCH_ICON_DP = 16;

    private final Typeface regular;

    SettingsStyle(Context context, TextView template) {
        this(context, new SettingsColors(template));
    }

    private SettingsStyle(Context context, SettingsColors colors) {
        super(context, colors.dark, colors.screenBackground, colors.cardSurface, colors.divider, colors.primaryText,
                colors.secondaryText, colors.accent, colors.rippleColor, colors.medium);
        this.regular = colors.regular;
    }

    @Override
    protected Typeface regularTypeface() {
        return this.regular;
    }

    @Override
    protected int rippleMaskColor() {
        return this.primaryText;
    }

    @Override
    protected int backIconResource() {
        return iconResource("hx_liftoff_ic_back");
    }

    TextView textButton(String value, View.OnClickListener listener) {
        TextView button = text(value, BUTTON_SP, this.accent, this.medium);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(BUTTON_HEIGHT_DP));
        button.setPadding(dp(BUTTON_PADDING_DP), 0, dp(BUTTON_PADDING_DP), 0);
        button.setBackground(ripple(BUTTON_RADIUS_DP));
        button.setOnClickListener(listener);
        return button;
    }

    void styleSwitch(Switch control) {
        Drawable thumbShape = hostIcon("mtrl_switch_thumb", this.primaryText);
        Drawable trackShape = hostIcon("mtrl_switch_track", this.primaryText);
        Drawable trackOutline = hostIcon("mtrl_switch_track_decoration", this.primaryText);
        Drawable checkIcon = hostIcon("mtrl_ic_check_mark", this.primaryText);
        if (thumbShape == null || trackShape == null || trackOutline == null || checkIcon == null) {
            styleLegacySwitch(control);
            return;
        }
        int offThumb = withAlpha(this.primaryText, SWITCH_OFF_THUMB_ALPHA);
        thumbShape.setTintList(checkedTint(this.screenBackground, offThumb));
        trackShape.setTintList(checkedTint(this.primaryText, this.divider));
        trackOutline.setTintList(checkedTint(Color.TRANSPARENT, offThumb));
        StateListDrawable icon = new StateListDrawable();
        icon.addState(new int[] { android.R.attr.state_checked }, checkIcon);

        int inset = thumbShape.getIntrinsicWidth() - trackShape.getIntrinsicWidth() / 2;
        LayerDrawable thumb = new LayerDrawable(new Drawable[] { thumbShape, icon });
        thumb.setLayerInset(0, -inset, 0, -inset, 0);
        thumb.setLayerInset(1, -inset, 0, -inset, 0);
        thumb.setLayerGravity(1, Gravity.CENTER);
        thumb.setLayerSize(1, dp(SWITCH_ICON_DP), dp(SWITCH_ICON_DP));
        LayerDrawable track = new LayerDrawable(new Drawable[] { trackShape, trackOutline });
        track.setPadding(inset, 0, inset, 0);

        control.setSplitTrack(false);
        control.setThumbDrawable(thumb);
        control.setTrackDrawable(track);
    }

    private void styleLegacySwitch(Switch control) {
        Drawable thumb = hostIcon("abc_switch_thumb_material", this.primaryText);
        Drawable track = hostIcon("abc_switch_track_mtrl_alpha", this.primaryText);
        if (thumb != null && track != null) {
            control.setThumbDrawable(thumb);
            control.setTrackDrawable(track);
        }
        control.setThumbTintList(checkedTint(this.primaryText, this.secondaryText));
        control.setTrackTintList(checkedTint(withAlpha(this.primaryText, SWITCH_TRACK_ALPHA),
                withAlpha(this.primaryText, RIPPLE_ALPHA)));
    }

    static TextPaint hostTextPaint(TextView template) {
        TextPaint paint = new TextPaint(template.getPaint());
        paint.setColor(template.getCurrentTextColor());
        paint.setTypeface(template.getTypeface());
        paint.setTextSize(template.getTextSize());
        CharSequence text = template.getText();
        if (text instanceof Spanned spanned) {
            for (CharacterStyle span : spanned.getSpans(0, text.length(), CharacterStyle.class)) {
                if (spanned.getSpanStart(span) == 0 && spanned.getSpanEnd(span) == text.length()) {
                    span.updateDrawState(paint);
                }
            }
        }
        return paint;
    }

    private static ColorStateList checkedTint(int checked, int unchecked) {
        return new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { checked, unchecked });
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.min(Color.alpha(color), alpha), Color.red(color), Color.green(color), Color.blue(color));
    }

}
