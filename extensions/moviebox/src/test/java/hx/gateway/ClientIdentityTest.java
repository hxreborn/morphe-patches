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
package hx.gateway;

import android.content.Context;
import android.content.SharedPreferences;
import hx.testing.PrivateLogs;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class ClientIdentityTest {

    private static final int LOGGED_PREFIX_LENGTH = 8;

    private static final long NOW_MS = 1_800_000_000_000L;

    private static final long PAUSE_MS = 1000L;

    private static final String FALLBACK = "{\"package_name\":\"com.community.oneroom\",\"version_code\":50020133,"
            + "\"device_id\":\"random\",\"gaid\":\"hook-gaid\",\"os_version\":\"16\"}";

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("client_identity_test", Context.MODE_PRIVATE);

    private final ClientIdentity identity = new ClientIdentity(FALLBACK, this.preferences);

    @Test
    public void sendsTheAppDeviceIdUntilAnUpgradeNotice() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{\"device_id\":\"app-device\",\"gaid\":\"g\"}"));

        // then
        Assertions.assertThat(info.getString("device_id")).isEqualTo("app-device");
    }

    @Test
    public void sendsA32HexDeviceIdAfterAnUpgradeNotice() throws JSONException {
        // given
        this.identity.replaceDeviceId(null);

        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{\"device_id\":\"flagged\",\"gaid\":\"g\"}"));

        // then
        Assertions.assertThat(info.getString("device_id")).matches("[0-9a-f]{32}").isEqualTo(this.identity.deviceId());
    }

    @Test
    public void keepsTheReplacementDeviceIdForTheInstall() {
        // given
        this.identity.replaceDeviceId(null);

        // when
        ClientIdentity relaunched = new ClientIdentity(FALLBACK, this.preferences);

        // then
        Assertions.assertThat(relaunched.deviceId()).isEqualTo(this.identity.deviceId());
    }

    @Test
    public void keepsTheReplacementForTheProcessWithoutPreferences() {
        // given
        ClientIdentity unstored = new ClientIdentity(FALLBACK, null);

        // when
        unstored.replaceDeviceId(null);

        // then
        Assertions.assertThat(unstored.deviceId()).matches("[0-9a-f]{32}");
    }

    @Test
    public void replacesTheReplacementWhenItIsRejectedToo() {
        // given
        this.identity.replaceDeviceId(null);
        String rejected = this.identity.deviceId();

        // when
        this.identity.replaceDeviceId(rejected);

        // then
        Assertions.assertThat(this.identity.deviceId()).isNotEqualTo(rejected).matches("[0-9a-f]{32}");
        PrivateLogs.assertLogOmits(rejected.substring(0, LOGGED_PREFIX_LENGTH));
        PrivateLogs.assertLogOmits(this.identity.deviceId().substring(0, LOGGED_PREFIX_LENGTH));
    }

    @Test
    public void keepsTheReplacementWhenTheAppDeviceIdIsRejectedLater() {
        // given
        this.identity.replaceDeviceId(null);
        String current = this.identity.deviceId();

        // when
        this.identity.replaceDeviceId(null);

        // then
        Assertions.assertThat(this.identity.deviceId()).isEqualTo(current);
    }

    @Test
    public void recordsOneGuestLoginPerPause() {
        // when
        boolean first = this.identity.tryRecordGuestLogin(NOW_MS, PAUSE_MS);
        boolean second = this.identity.tryRecordGuestLogin(NOW_MS + PAUSE_MS - 1, PAUSE_MS);
        boolean third = this.identity.tryRecordGuestLogin(NOW_MS + PAUSE_MS, PAUSE_MS);

        // then
        Assertions.assertThat(first).isTrue();
        Assertions.assertThat(second).isFalse();
        Assertions.assertThat(third).isTrue();
    }

    @Test
    public void keepsThePauseAcrossRestarts() {
        // given
        this.identity.tryRecordGuestLogin(NOW_MS, PAUSE_MS);

        // when
        ClientIdentity relaunched = new ClientIdentity(FALLBACK, this.preferences);

        // then
        Assertions.assertThat(relaunched.tryRecordGuestLogin(NOW_MS + 1, PAUSE_MS)).isFalse();
    }

    @Test
    public void refusesAGuestLoginThatCannotBeRecorded() {
        // given
        ClientIdentity unstored = new ClientIdentity(FALLBACK, null);

        // when
        boolean recorded = unstored.tryRecordGuestLogin(NOW_MS, PAUSE_MS);

        // then
        Assertions.assertThat(recorded).isFalse();
    }

    @Test
    public void addsADeviceIdTheAppLeftOut() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{}"));

        // then
        Assertions.assertThat(info.getString("device_id")).isEqualTo("random");
    }

    @Test
    public void addsAGaidTheAppLeftOut() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{\"device_id\":\"flagged\"}"));

        // then
        Assertions.assertThat(info.getString("gaid")).isEqualTo("hook-gaid");
    }

    @Test
    public void replacesANullGaid() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{\"device_id\":\"flagged\",\"gaid\":null}"));

        // then
        Assertions.assertThat(info.getString("gaid")).isEqualTo("hook-gaid");
    }

    @Test
    public void replacesANullDeviceId() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{\"device_id\":null}"));

        // then
        Assertions.assertThat(info.getString("device_id")).isEqualTo("random");
    }

    @Test
    public void addsThePackageIdentityTheAppLeftOut() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{}"));

        // then
        Assertions.assertThat(info.getString("package_name")).isEqualTo("com.community.oneroom");
        Assertions.assertThat(info.getLong("version_code")).isEqualTo(50020133L);
    }

    @Test
    public void keepsTheOtherValuesTheAppSent() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity
            .rewrite("{\"package_name\":\"p\",\"version_code\":7,\"device_id\":\"flagged\",\"gaid\":\"app-gaid\"}"));

        // then
        Assertions.assertThat(info.getString("gaid")).isEqualTo("app-gaid");
        Assertions.assertThat(info.getLong("version_code")).isEqualTo(7L);
    }

    @Test
    public void leavesOtherFieldsOut() throws JSONException {
        // when
        JSONObject info = new JSONObject(this.identity.rewrite("{}"));

        // then
        Assertions.assertThat(info.has("os_version")).isFalse();
    }

    @Test
    public void returnsACompleteClientInfoUnchanged() {
        // given
        String complete = "{\"package_name\":\"p\",\"version_code\":7,\"device_id\":\"d\",\"gaid\":\"g\"}";

        // when
        String info = this.identity.rewrite(complete);

        // then
        Assertions.assertThat(info).isSameAs(complete);
    }

    @Test
    public void returnsUnreadableClientInfoUnchangedAndOutOfTheLog() {
        // when
        String info = this.identity.rewrite(PrivateLogs.UNTERMINATED_JSON);

        // then
        Assertions.assertThat(info).isEqualTo(PrivateLogs.UNTERMINATED_JSON);
        PrivateLogs.assertWarnedWithoutContents("client info not rewritten");
    }

}
