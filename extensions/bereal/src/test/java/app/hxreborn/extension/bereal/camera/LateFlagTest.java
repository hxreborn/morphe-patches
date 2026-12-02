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
package app.hxreborn.extension.bereal.camera;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.time.Instant;

import app.hxreborn.extension.bereal.PatchSettings;
import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = LateFlagTest.HostTimestamps.class)
public final class LateFlagTest {

    private static final Instant START = Instant.parse("2026-10-23T12:00:00Z");

    private static final Instant END = START.plusSeconds(120);

    @Before
    public void enableSetting() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        PatchSettings.REMOVE_LATE_FLAG.save(true);
    }

    @After
    public void restoreDefaults() {
        LateFlag.resetWindows();
        OnTimeToggle.photoCaptured();
        PatchSettings.REMOVE_LATE_FLAG.save(false);
    }

    @Test
    public void keepsTheCaptureTimeWhenThisPostIsSetToLate() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        OnTimeToggle.choose(false);
        final Timestamp late = new Timestamp(END.plusSeconds(3600));

        // when
        final Object sent = LateFlag.takenAt(late, true);

        // then
        assertSame(late, sent);
    }

    @Test
    public void keepsTheCaptureTimeWithTheSettingOffEvenIfOnTimeWasChosen() {
        // given
        PatchSettings.REMOVE_LATE_FLAG.save(false);
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        OnTimeToggle.choose(true);
        final Timestamp late = new Timestamp(END.plusSeconds(3600));

        // when
        final Object sent = LateFlag.takenAt(late, true);

        // then
        assertSame(late, sent);
    }

    @Test
    public void startsEachPhotoAsOnTime() {
        // given
        OnTimeToggle.choose(false);

        // when
        OnTimeToggle.photoCaptured();

        // then
        assertTrue(OnTimeToggle.sendsOnTime());
    }

    @Test
    public void offersTheChoiceOnlyAfterTheWindow() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));

        // then
        assertFalse(LateFlag.isLate(START.plusSeconds(30)));
        assertTrue(LateFlag.isLate(END.plusSeconds(3600)));
    }

    @Test
    public void offersTheChoiceFromTheTimerBeforeSend() {
        // given
        LateFlag.onTimer(START.toEpochMilli(), END.toEpochMilli());

        // then
        assertFalse(LateFlag.isLate(START.plusSeconds(30)));
        assertTrue(LateFlag.isLate(END.plusSeconds(3600)));
    }

    @Test
    public void followsTheTimerWhenItShowsANewerMoment() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        LateFlag.takenAt(new Timestamp(END.plusSeconds(3600)), true);
        final Instant nextStart = START.plusSeconds(86400);

        // when
        LateFlag.onTimer(nextStart.toEpochMilli(), nextStart.plusSeconds(120).toEpochMilli());

        // then
        assertTrue(LateFlag.isLate(nextStart.plusSeconds(3600)));
    }

    @Test
    public void ignoresATimerWithoutAWindow() {
        // when
        LateFlag.onTimer(END.toEpochMilli(), START.toEpochMilli());

        // then
        assertFalse(LateFlag.isLate(END.plusSeconds(3600)));
    }

    @Test
    public void offersTheChoiceAgainForTheNextMoment() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        LateFlag.takenAt(new Timestamp(END.plusSeconds(3600)), true);
        final Instant nextStart = START.plusSeconds(86400);

        // when
        LateFlag.onMoment(new Moment(new Timestamp(nextStart), new Timestamp(nextStart.plusSeconds(120))));

        // then
        assertTrue(LateFlag.isLate(nextStart.plusSeconds(3600)));
    }

    @Test
    public void movesALateCaptureIntoTheMomentWindow() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));

        // when
        final Timestamp sent = (Timestamp) LateFlag.takenAt(new Timestamp(END.plusSeconds(3600)), true);

        // then
        assertFalse(sent.value.isBefore(START));
        assertFalse(sent.value.isAfter(END));
    }

    @Test
    public void movesALateCaptureIntoTheTimerWindowBeforeTheLateCheck() {
        // given
        LateFlag.onTimer(START.toEpochMilli(), END.toEpochMilli());
        OnTimeToggle.choose(true);

        // when
        final Timestamp sent = (Timestamp) LateFlag.takenAt(new Timestamp(END.plusSeconds(3600)), true);

        // then
        assertFalse(sent.value.isBefore(START));
        assertFalse(sent.value.isAfter(END));
    }

    @Test
    public void movesALateCaptureIntoTheMomentWindowWhenItIsNewerThanTheTimer() {
        // given
        LateFlag.onTimer(START.toEpochMilli(), END.toEpochMilli());
        final Instant nextStart = START.plusSeconds(86400);
        final Instant nextEnd = nextStart.plusSeconds(120);
        LateFlag.onMoment(new Moment(new Timestamp(nextStart), new Timestamp(nextEnd)));

        // when
        final Timestamp sent = (Timestamp) LateFlag.takenAt(new Timestamp(nextEnd.plusSeconds(3600)), true);

        // then
        assertFalse(sent.value.isBefore(nextStart));
        assertFalse(sent.value.isAfter(nextEnd));
    }

    @Test
    public void keepsTheCaptureTimeAfterAMissingMoment() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        LateFlag.onMoment(null);
        final Timestamp late = new Timestamp(END.plusSeconds(86400));

        // when
        final Object sent = LateFlag.takenAt(late, true);

        // then
        assertSame(late, sent);
    }

    @Test
    public void keepsAnOnTimeCapture() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        final Timestamp onTime = new Timestamp(START.plusSeconds(30));

        // when
        final Object sent = LateFlag.takenAt(onTime, true);

        // then
        assertSame(onTime, sent);
    }

    @Test
    public void keepsTheCaptureTimeOfABonusPost() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        final Timestamp late = new Timestamp(END.plusSeconds(39600));

        // when
        final Object sent = LateFlag.takenAt(late, false);

        // then
        assertSame(late, sent);
    }

    @Test
    public void keepsTheCaptureTimeWhenTheSettingIsOff() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        PatchSettings.REMOVE_LATE_FLAG.save(false);
        final Timestamp late = new Timestamp(END.plusSeconds(3600));

        // when
        final Object sent = LateFlag.takenAt(late, true);

        // then
        assertSame(late, sent);
    }

    @Test
    @Config(sdk = 25)
    public void keepsTheCaptureTimeBelowAndroid8() {
        // given
        LateFlag.onMoment(new Moment(new Timestamp(START), new Timestamp(END)));
        final Timestamp late = new Timestamp(END.plusSeconds(3600));

        // when
        final Object sent = LateFlag.takenAt(late, true);

        // then
        assertSame(late, sent);
    }

    @Implements(value = LateFlag.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class HostTimestamps {

        @Implementation
        public static Object creationDate(Object moment) {
            return ((Moment) moment).creationDate;
        }

        @Implementation
        public static Object expirationDate(Object moment) {
            return ((Moment) moment).expirationDate;
        }

        @Implementation
        public static Instant instantValue(Object timestamp) {
            return ((Timestamp) timestamp).value;
        }

        @Implementation
        public static Object timestampOf(Instant value) {
            return new Timestamp(value);
        }

    }

    private static final class Moment {

        private final Timestamp creationDate;

        private final Timestamp expirationDate;

        Moment(Timestamp creationDate, Timestamp expirationDate) {
            this.creationDate = creationDate;
            this.expirationDate = expirationDate;
        }

    }

    private static final class Timestamp {

        private final Instant value;

        Timestamp(Instant value) {
            this.value = value;
        }

    }

}
