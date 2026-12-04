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
package app.hxreborn.extension.outlook.loading;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ProgressBar;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class ProgressAccessibilityTest {

    private static final float PULL_PROGRESS = 0.4f;

    private static final float PULL_PAST_THRESHOLD = 1.5f;

    private static final float FULL_PROGRESS = 1f;

    private static final float TOLERANCE = 0.0001f;

    private static final int ACCENT = 0xFF0F6CBD;

    @Test
    public void indeterminateIndicatorAnnouncesAsProgressBar() {
        AccessibilityNodeInfo info = nodeOf(ProgressAccessibility.of(true, PULL_PROGRESS));

        assertEquals(ProgressBar.class.getName(), info.getClassName());
        assertNull(info.getRangeInfo());
    }

    @Test
    public void pullingIndicatorReportsItsProgress() {
        AccessibilityNodeInfo info = nodeOf(ProgressAccessibility.of(false, PULL_PROGRESS));

        assertEquals(ProgressBar.class.getName(), info.getClassName());
        assertEquals(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, info.getRangeInfo().getType());
        assertEquals(PULL_PROGRESS, info.getRangeInfo().getCurrent(), TOLERANCE);
    }

    @Test
    public void pullPastTheThresholdReportsFullProgress() {
        AccessibilityNodeInfo info = nodeOf(ProgressAccessibility.of(false, PULL_PAST_THRESHOLD));

        assertEquals(FULL_PROGRESS, info.getRangeInfo().getCurrent(), TOLERANCE);
    }

    @Test
    public void updatedFactoryViewIsAnImportantProgressBar() {
        // given
        View view = (View) new IndicatorFactory().handle(null, new Object[] { context() });

        // when
        IndicatorUpdate.tinted(ACCENT).handle(null, new Object[] { view });

        // then
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_YES, view.getImportantForAccessibility());
        assertEquals(ProgressBar.class.getName(), view.createAccessibilityNodeInfo().getClassName());
    }

    private static AccessibilityNodeInfo nodeOf(ProgressAccessibility accessibility) {
        View view = new View(context());
        view.setAccessibilityDelegate(accessibility);
        return view.createAccessibilityNodeInfo();
    }

    private static Context context() {
        return RuntimeEnvironment.getApplication();
    }

}
