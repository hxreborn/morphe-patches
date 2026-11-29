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
package app.hxreborn.extension.netanalyzer;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@TargetApi(29)
final class PatchesMenuStyle extends SettingsStyle {

    private static final int TOOLBAR_INSET_DP = 4;

    final HostPalette palette;

    PatchesMenuStyle(Context context, HostPalette palette) {
        super(context, palette.dark, palette.bar, palette.background, palette.divider, palette.keyText,
                palette.onSurfaceVariant, palette.accent, HostScreenActivity.withAlpha(palette.keyText, 0.12f),
                Typeface.DEFAULT);
        this.palette = palette;
    }

    @Override
    public Drawable backIcon(int tint) {
        return new VectorIcon(MaterialIcons.BACK, tint);
    }

    @Override
    protected int backIconResource() {
        return android.R.drawable.ic_media_previous;
    }

    TextView hostText(Context context, String label, HostScreenActivity.TextStyle textStyle, int color) {
        TextView view = new TextView(context);
        view.setText(label);
        view.setTextColor(color);
        textStyle.applyTo(view);
        return view;
    }

    LinearLayout toolbar(Activity activity) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(this.palette.bar);
        bar.setPaddingRelative(0, 0, dp(TOOLBAR_INSET_DP), 0);
        ImageButton back = new ImageButton(activity);
        back.setImageDrawable(new InsetDrawable(new VectorIcon(MaterialIcons.BACK, this.palette.title),
                (dp(BACK_TOUCH_TARGET_DP) - dp(ICON_DP)) / 2));
        back.setScaleType(ImageView.ScaleType.FIT_XY);
        back.setPadding(0, 0, 0, 0);
        back.setBackground(new RippleDrawable(
                ColorStateList.valueOf(HostScreenActivity.withAlpha(this.palette.keyText, 0.12f)), null, null));
        back.setContentDescription("Back");
        back.setOnClickListener((view) -> activity.finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(BACK_TOUCH_TARGET_DP),
                dp(BACK_TOUCH_TARGET_DP));
        backParams.setMarginStart(dp(TOOLBAR_INSET_DP));
        bar.addView(back, backParams);
        TextView title = hostText(activity, "hxreborn patches", HostScreenActivity.TITLE_LARGE, this.palette.title);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        titleParams.setMarginStart(dp(TOOLBAR_INSET_DP));
        bar.addView(title, titleParams);
        return bar;
    }

}
