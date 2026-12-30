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
package app.hxreborn.extension.shared.patchesmenu.motion.letters;

import java.time.Duration;
import java.util.Collections;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.provider.Settings;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowChoreographer;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 28, 36 })
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public final class TextReplacementTest {

    private static final String ENGLISH = "Keep the scroll position after a restart and open the chosen page";

    private static final String SPANISH = "Conserva la posición de desplazamiento tras reiniciar y abre la página "
            + "elegida en el menú";

    private static final String HEBREW = "שמירת מיקום הגלילה לאחר הפעלה מחדש של Viber בגרסה 29 בתפריט";

    private static final String JAPANESE = "再起動後もスクロール位置を保持し、選択したページを開くようになりました。";

    private static final String RUSSIAN = "Сохранять место прокрутки в Viber после перезапуска";

    private static final String ARABIC = "الحفاظ على موضع التمرير بعد إعادة التشغيل";

    private static final int WIDTH = 220;

    private static final int COLOR_TOLERANCE = 48;

    private static final float ALLOWED_DIFFERENCE = 0.01f;

    private static final float ALLOWED_KERNING_DIFFERENCE = 0.1f;

    private static final long FRAME_MS = 16L;

    private static final long HALFWAY_MS = 225L;

    private static final long SETTLED_MS = 800L;

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private final LinearLayout page = new LinearLayout(this.activity);

    private final LinearLayout block = new LinearLayout(this.activity);

    private final TextView text = new TextView(this.activity);

    @Before
    public void showARow() {
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(FRAME_MS));
        this.block.setOrientation(LinearLayout.VERTICAL);
        this.text.setTextColor(Color.BLACK);
        this.block.addView(this.text, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        this.page.setOrientation(LinearLayout.VERTICAL);
        this.page.addView(this.block, new LinearLayout.LayoutParams(WIDTH, ViewGroup.LayoutParams.WRAP_CONTENT));
        ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(this.page);
        this.activity.setContentView(scroll);
        show(ENGLISH);
    }

    @After
    public void restoreTheAnimations() {
        ShadowChoreographer.setPaused(false);
        Settings.Global.putFloat(this.activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
    }

    private void show(String value) {
        this.text.setText(value);
        idle(FRAME_MS);
    }

    private static void idle(long millis) {
        for (long elapsed = 0L; elapsed < millis; elapsed += FRAME_MS) {
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(FRAME_MS));
        }
    }

    private void replace(String value) {
        TextReplacement.animated(this.block).replace(this.block, Collections.singletonList(value));
    }

    private static Bitmap whitePicture() {
        Bitmap picture = Bitmap.createBitmap(WIDTH, WIDTH, Bitmap.Config.ARGB_8888);
        picture.eraseColor(Color.WHITE);
        return picture;
    }

    private Bitmap textPicture() {
        Bitmap picture = whitePicture();
        this.text.draw(new Canvas(picture));
        return picture;
    }

    private static Bitmap picture(Drawable motion) {
        Bitmap picture = whitePicture();
        motion.draw(new Canvas(picture));
        return picture;
    }

    private static float difference(Bitmap first, Bitmap second) {
        int different = 0;
        int inked = 0;
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < WIDTH; y++) {
                int expected = Color.red(first.getPixel(x, y));
                inked += (expected < 255) ? 1 : 0;
                different += (Math.abs(expected - Color.red(second.getPixel(x, y))) > COLOR_TOLERANCE) ? 1 : 0;
            }
        }
        Assertions.assertThat(inked).isPositive();
        return (float) different / inked;
    }

    private void assertMotionStartsAndEndsLikeTheText(String from, String to, float allowedDifference,
            boolean letters) {
        show(to);
        Bitmap expectedEnd = textPicture();
        show(from);
        Bitmap expectedStart = textPicture();

        TextMotion motion = letters ? new LetterTravel(this.page, this.text, to)
                : new TextFade(this.page, this.text, to);

        Assertions.assertThat(difference(expectedStart, picture(motion)))
            .as("start of " + from)
            .isLessThan(allowedDifference);
        idle(FRAME_MS);
        motion.moveTo(1f);
        Assertions.assertThat(difference(expectedEnd, picture(motion)))
            .as("end of " + to)
            .isLessThan(allowedDifference);
    }

    @Test
    public void lettersStartAndEndWhereTheTextDrawsThem() {
        assertMotionStartsAndEndsLikeTheText(ENGLISH, SPANISH, ALLOWED_DIFFERENCE, true);
        assertMotionStartsAndEndsLikeTheText(SPANISH, ENGLISH, ALLOWED_DIFFERENCE, true);
        assertMotionStartsAndEndsLikeTheText(ENGLISH, JAPANESE, ALLOWED_DIFFERENCE, true);
    }

    @Test
    public void rightToLeftLettersStartAndEndWhereTheTextDrawsThem() {
        assertMotionStartsAndEndsLikeTheText(ENGLISH, HEBREW, ALLOWED_KERNING_DIFFERENCE, true);
        assertMotionStartsAndEndsLikeTheText(HEBREW, ENGLISH, ALLOWED_KERNING_DIFFERENCE, true);
    }

    @Test
    public void joinedScriptFadesInOnePiece() {
        assertMotionStartsAndEndsLikeTheText(ENGLISH, ARABIC, ALLOWED_DIFFERENCE, false);
        assertMotionStartsAndEndsLikeTheText(ARABIC, ENGLISH, ALLOWED_DIFFERENCE, false);
        Assertions.assertThat(TextMotion.replace(this.page, this.text, ARABIC)).isInstanceOf(TextFade.class);
    }

    @Test
    public void textWithFewSharedLettersFadesInOnePiece() {
        Assertions.assertThat(TextMotion.replace(this.page, this.text, RUSSIAN)).isInstanceOf(TextFade.class);
    }

    @Test
    public void textWithManySharedLettersTravels() {
        Assertions.assertThat(TextMotion.replace(this.page, this.text, SPANISH)).isInstanceOf(LetterTravel.class);
    }

    @Test
    public void newTextIsReadableAtOnceAndVisibleWhenTheLettersArrive() {
        replace(SPANISH);

        Assertions.assertThat(this.text.getText().toString()).isEqualTo(SPANISH);
        Assertions.assertThat(this.text.getCurrentTextColor()).isEqualTo(Color.TRANSPARENT);
        idle(SETTLED_MS);
        Assertions.assertThat(this.text.getCurrentTextColor()).isEqualTo(Color.BLACK);
        Assertions.assertThat(this.block.getLayoutParams().height).isEqualTo(ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Test
    public void changeInTheMiddleEndsInTheLastText() {
        replace(SPANISH);
        idle(HALFWAY_MS);

        replace(ENGLISH);
        idle(SETTLED_MS);

        Assertions.assertThat(this.text.getText().toString()).isEqualTo(ENGLISH);
        Assertions.assertThat(this.text.getCurrentTextColor()).isEqualTo(Color.BLACK);
    }

    @Test
    public void previousTextStaysInsideItsRowWhileTheRowShrinks() {
        show(ENGLISH);
        int shrunk = this.block.getHeight();
        show(RUSSIAN + " " + RUSSIAN);
        Assertions.assertThat(this.block.getHeight()).isGreaterThan(shrunk);
        TextMotion motion = TextMotion.replace(this.page, this.text, ENGLISH);

        this.block.getLayoutParams().height = shrunk;
        this.block.requestLayout();
        idle(FRAME_MS);

        Bitmap picture = picture(motion);
        Bitmap below = Bitmap.createBitmap(picture, 0, shrunk, WIDTH, WIDTH - shrunk);
        Bitmap blank = Bitmap.createBitmap(whitePicture(), 0, shrunk, WIDTH, WIDTH - shrunk);
        Assertions.assertThat(below.sameAs(blank)).isTrue();
        Assertions.assertThat(picture.sameAs(whitePicture())).isFalse();
    }

    @Test
    public void removedRowStopsDrawingItsLetters() {
        show(ENGLISH);
        TextMotion motion = TextMotion.replace(this.page, this.text, SPANISH);

        this.page.removeAllViews();

        Bitmap blank = whitePicture();
        Assertions.assertThat(picture(motion).sameAs(blank)).isTrue();
    }

    @Test
    public void textChangesAtOnceWhenAnimationsAreOff() {
        Settings.Global.putFloat(this.activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0f);

        replace(SPANISH);

        Assertions.assertThat(this.text.getText().toString()).isEqualTo(SPANISH);
        Assertions.assertThat(this.text.getCurrentTextColor()).isEqualTo(Color.BLACK);
    }

}
