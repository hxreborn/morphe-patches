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
package app.hxreborn.extension.shared.patchesmenu;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class SettingsStyleTest {

    private static final int LIGHT_CARD = 0xFFF2F2F2;

    private static final int DARK_SCREEN = 0xFF000000;

    private static final int DARK_CARD = 0xFF2E2E2E;

    private static final int TRADINGVIEW_LIGHT_TEXT = 0xFF4C525E;

    private static final int TRADINGVIEW_DARK_TEXT = 0xFFC9C9C9;

    private static final int MAIL_PURPLE = 0xFF6D4AFF;

    private static final int PATREON_LIGHT_CARD = 0xFFF3F3F3;

    private static final int PATREON_LIGHT_TEXT = 0xFF121212;

    private static final int PATREON_GREY_CARD = 0xFFBDBDBD;

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private SettingsStyle style(boolean dark, int screen, int card, int accent) {
        return new SettingsStyle(this.activity, dark, screen, card, Color.GRAY, Color.BLACK, Color.GRAY, accent,
                Color.GRAY, Typeface.DEFAULT) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
    }

    @Test
    public void neutralLightAccentKeepsThePrimaryContainerLight() {
        SettingsStyle style = style(false, Color.WHITE, LIGHT_CARD, TRADINGVIEW_LIGHT_TEXT);

        Assertions.assertThat(style.primaryContainer).isEqualTo(style.secondaryContainer);
        Assertions.assertThat(SettingsStyle.contrastRatio(style.primaryContainer, Color.WHITE)).isLessThan(1.25);
    }

    @Test
    public void blackLightAccentKeepsThePrimaryContainerLight() {
        SettingsStyle style = style(false, Color.WHITE, PATREON_LIGHT_CARD, PATREON_LIGHT_TEXT);

        Assertions.assertThat(style.primaryContainer)
            .isEqualTo(style.secondaryContainer)
            .isNotEqualTo(PATREON_GREY_CARD);
        Assertions.assertThat(SettingsStyle.contrastRatio(style.primaryContainer, Color.WHITE))
            .isLessThan(SettingsStyle.contrastRatio(PATREON_GREY_CARD, Color.WHITE));
    }

    @Test
    public void colouredLightAccentTintsThePrimaryContainer() {
        SettingsStyle style = style(false, Color.WHITE, LIGHT_CARD, MAIL_PURPLE);

        Assertions.assertThat(style.primaryContainer).isEqualTo(SettingsStyle.blend(LIGHT_CARD, MAIL_PURPLE, 0.24f));
    }

    @Test
    public void neutralDarkAccentKeepsTheTonedPrimaryContainer() {
        SettingsStyle style = style(true, DARK_SCREEN, DARK_CARD, TRADINGVIEW_DARK_TEXT);

        Assertions.assertThat(style.primaryContainer)
            .isEqualTo(SettingsStyle.blend(DARK_CARD, TRADINGVIEW_DARK_TEXT, 0.24f));
    }

}
