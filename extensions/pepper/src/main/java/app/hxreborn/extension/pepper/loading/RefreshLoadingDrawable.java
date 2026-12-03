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
package app.hxreborn.extension.pepper.loading;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.widget.ImageView;

@SuppressWarnings("unused")
public final class RefreshLoadingDrawable extends DrawableWrapper {

    private final ExpressiveLoadingDrawable indicator;

    private RefreshLoadingDrawable(ImageView image, Drawable stock) {
        super(stock);
        this.indicator = ExpressiveLoadingDrawable.fullSize(image.getContext());
    }

    public static void install(ImageView image, Drawable stock) {
        if (!LoadingIndicator.isEnabled() || !(stock instanceof Animatable)) {
            image.setImageDrawable(stock);
            return;
        }
        image.setImageDrawable(new RefreshLoadingDrawable(image, stock));
        Drawable background = image.getBackground();
        if (background != null) {
            background.setTint(Color.TRANSPARENT);
        }
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        this.indicator.setBounds(bounds);
    }

    @Override
    public void draw(Canvas canvas) {
        if (((Animatable) getDrawable()).isRunning()) {
            this.indicator.start();
        } else {
            this.indicator.stop();
        }
        this.indicator.setAlpha(getAlpha());
        this.indicator.draw(canvas);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        this.indicator.setColorFilter(filter);
        invalidateSelf();
    }

}
