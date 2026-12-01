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
package app.hxreborn.extension.proton.settings;

import android.content.Context;

import app.hxreborn.extension.proton.ValueChangeListener;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;

public final class ValueSlider implements SliderSetting {

    private final String iconName;

    private final String title;

    private final int min;

    private final int max;

    private final int defaultValue;

    private final int value;

    private final boolean enabled;

    private final ValueChangeListener onChange;

    public ValueSlider(String iconName, String title, int min, int max, int defaultValue, int value, boolean enabled,
            ValueChangeListener onChange) {
        this.iconName = iconName;
        this.title = title;
        this.min = min;
        this.max = max;
        this.defaultValue = Math.max(defaultValue, min);
        this.value = value;
        this.enabled = enabled;
        this.onChange = onChange;
    }

    @Override
    public String key() {
        return this.title;
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public String description() {
        return null;
    }

    @Override
    public int max() {
        return this.max - this.min;
    }

    @Override
    public int defaultValue() {
        return this.defaultValue - this.min;
    }

    @Override
    public int read(Context context) {
        return this.value - this.min;
    }

    @Override
    public void write(Context context, int progress) {
        this.onChange.onValueChanged(this.min + progress);
    }

    @Override
    public String label(int progress) {
        final int amount = this.min + progress;
        return (amount == 0) ? "Off" : amount + " / " + this.max;
    }

    @Override
    public boolean isSupported() {
        return this.enabled;
    }

}
