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

    private static final int MAIL_PURPLE = 0xFF6D4AFF;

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
    public void lightTonalContainerTintsTheScreen() {
        SettingsStyle style = style(false, Color.WHITE, LIGHT_CARD, MAIL_PURPLE);

        Assertions.assertThat(style.tonalContainer).isEqualTo(SettingsStyle.blend(Color.WHITE, MAIL_PURPLE, 0.14f));
    }

    @Test
    public void neutralLightAccentKeepsTheTonalContainerLight() {
        SettingsStyle style = style(false, Color.WHITE, LIGHT_CARD, TRADINGVIEW_LIGHT_TEXT);

        Assertions.assertThat(SettingsStyle.contrastRatio(style.tonalContainer, Color.WHITE)).isLessThan(1.25);
    }

    @Test
    public void darkTonalContainerTintsTheCard() {
        SettingsStyle style = style(true, DARK_SCREEN, DARK_CARD, MAIL_PURPLE);

        Assertions.assertThat(style.tonalContainer).isEqualTo(SettingsStyle.blend(DARK_CARD, MAIL_PURPLE, 0.24f));
    }

    @Test
    public void smallTextReachesReadableContrast() {
        SettingsStyle style = style(false, Color.WHITE, LIGHT_CARD, MAIL_PURPLE);

        Assertions.assertThat(SettingsStyle.contrastRatio(style.secondaryText, LIGHT_CARD)).isGreaterThanOrEqualTo(4.5);
        Assertions.assertThat(SettingsStyle.contrastRatio(style.accentText, LIGHT_CARD)).isGreaterThanOrEqualTo(4.5);
        Assertions.assertThat(SettingsStyle.contrastRatio(style.secondaryOnTonal, style.tonalContainer))
            .isGreaterThanOrEqualTo(4.5);
    }

    @Test
    public void whiteTextWinsWhereItIsReadable() {
        Assertions.assertThat(SettingsStyle.contentColorOn(0xFF7360F2)).isEqualTo(Color.WHITE);
        Assertions.assertThat(SettingsStyle.contentColorOn(0xFFFFC107)).isEqualTo(Color.BLACK);
    }

    @Test
    public void darkBackButtonStandsOutWhenCardsAreDarkerThanTheScreen() {
        Assertions.assertThat(SettingsStyle.actionCircleColor(true, DARK_CARD, DARK_SCREEN, Color.WHITE))
            .isEqualTo(SettingsStyle.blend(DARK_CARD, Color.WHITE, 0.06f));
        Assertions.assertThat(SettingsStyle.actionCircleColor(true, DARK_SCREEN, DARK_CARD, Color.WHITE))
            .isEqualTo(SettingsStyle.blend(DARK_CARD, Color.WHITE, 0.06f));
    }

    @Test
    public void backgroundColorDecidesWhetherTheMenuIsDark() {
        Assertions.assertThat(SettingsStyle.isDarkColor(DARK_SCREEN)).isTrue();
        Assertions.assertThat(SettingsStyle.isDarkColor(DARK_CARD)).isTrue();
        Assertions.assertThat(SettingsStyle.isDarkColor(LIGHT_CARD)).isFalse();
    }

}
