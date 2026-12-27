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
package app.hxreborn.extension.deepseek.localapi.access;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;

public class AccessGateTest {

    private static final int HEADER_PAIR_LENGTH = 2;

    private static final String LOCAL_HOST = "127.0.0.1:8787";

    private static final String KEY = "sk-hx-0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private static final String OTHER_KEY = "sk-hx-1123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Test
    public void allowsIpv4HostWithoutPort() {
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("127.0.0.1"));
    }

    @Test
    public void allowsIpv4HostWithPort() {
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("127.0.0.1:8787"));
    }

    @Test
    public void allowsLocalhostWithoutPort() {
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("localhost"));
    }

    @Test
    public void allowsLocalhostWithPort() {
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("localhost:8787"));
    }

    @Test
    public void allowsUppercaseLocalhost() {
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("LOCALHOST:8787"));
    }

    @Test
    public void allowsLocalHostsWithAnyPort() {
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("127.0.0.1:1"));
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("127.0.0.1:40123"));
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("127.0.0.1:65535"));
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("localhost:80"));
        Assert.assertEquals(AccessDecision.ALLOWED, checkHost("LocalHost:40123"));
    }

    @Test
    public void rejectsIpv6Loopback() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("[::1]"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("[::1]:8787"));
    }

    @Test
    public void rejectsEmptyHost() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost(""));
    }

    @Test
    public void rejectsForeignName() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("evil.example"));
    }

    @Test
    public void rejectsForeignNameWithPort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("evil.example:8787"));
    }

    @Test
    public void rejectsLocalAddressAsSubdomain() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1.evil.example"));
    }

    @Test
    public void rejectsLocalhostAsSubdomain() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost.evil.example"));
    }

    @Test
    public void rejectsLocalNameAsUserInfo() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost@evil.example"));
    }

    @Test
    public void rejectsLocalNameWithPortAsUserInfo() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:8787@evil.example"));
    }

    @Test
    public void rejectsUserInfoBeforeLocalhost() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("user@localhost"));
    }

    @Test
    public void rejectsEmptyPort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:"));
    }

    @Test
    public void rejectsEmptyPortAfterIpv4() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1:"));
    }

    @Test
    public void rejectsPortOutOfRange() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1:0"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1:65536"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:99999"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:4294967297"));
    }

    @Test
    public void rejectsPortThatIsNoNumber() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1:http"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:-1"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:0x50"));
    }

    @Test
    public void rejectsForeignSubdomainWithPort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1.evil.example:8787"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost.evil.example:8787"));
    }

    @Test
    public void rejectsUserInfoBeforeIpv4() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("x@127.0.0.1"));
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("x@127.0.0.1:8787"));
    }

    @Test
    public void rejectsPortWithLeadingZero() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:08787"));
    }

    @Test
    public void rejectsPortWithSign() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:+8787"));
    }

    @Test
    public void rejectsSecondPort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:8787:8787"));
    }

    @Test
    public void rejectsTrailingTextAfterPort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:8787x"));
    }

    @Test
    public void rejectsTrailingDot() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost."));
    }

    @Test
    public void rejectsTrailingDotBeforePort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost.:8787"));
    }

    @Test
    public void rejectsTrailingDotAfterIpv4() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1."));
    }

    @Test
    public void rejectsLeadingSpace() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost(" localhost"));
    }

    @Test
    public void rejectsTrailingSpace() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost "));
    }

    @Test
    public void rejectsTrailingTab() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost\t"));
    }

    @Test
    public void rejectsSpaceBeforePort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost: 8787"));
    }

    @Test
    public void rejectsRepeatedLocalHosts() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost, localhost"));
    }

    @Test
    public void rejectsLocalHostJoinedWithForeignHost() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.1:8787,evil.example"));
    }

    @Test
    public void rejectsAbsoluteUrl() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("http://localhost:8787"));
    }

    @Test
    public void rejectsHostWithPath() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:8787/"));
    }

    @Test
    public void rejectsSchemeRelativeUrl() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("//localhost"));
    }

    @Test
    public void rejectsUnbracketedIpv6Host() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("::1"));
    }

    @Test
    public void rejectsUnclosedIpv6Host() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("[::1"));
    }

    @Test
    public void rejectsExpandedIpv6Host() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("[0:0:0:0:0:0:0:1]"));
    }

    @Test
    public void rejectsIpv6HostWithZone() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("[::1%25lo]"));
    }

    @Test
    public void rejectsMappedIpv6Host() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("[::ffff:127.0.0.1]"));
    }

    @Test
    public void rejectsOtherLoopbackAddress() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.0.0.2"));
    }

    @Test
    public void rejectsShortenedIpv4Host() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("127.1"));
    }

    @Test
    public void rejectsDecimalIpv4Host() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("2130706433"));
    }

    @Test
    public void rejectsUnspecifiedAddress() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("0.0.0.0"));
    }

    @Test
    public void rejectsUnicodeLookalikeHost() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localho\u017ft"));
    }

    @Test
    public void rejectsFullWidthDigitsInPort() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, checkHost("localhost:\uff18\uff17\uff18\uff17"));
    }

    @Test
    public void rejectsMissingHost() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, check("GET", "Authorization", "Bearer " + KEY));
    }

    @Test
    public void rejectsOriginHeader() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY, "Origin", "https://evil.example"));
    }

    @Test
    public void rejectsLocalOrigin() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY, "Origin", "http://localhost:8787"));
    }

    @Test
    public void rejectsNullOrigin() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY, "Origin", "null"));
    }

    @Test
    public void rejectsEmptyOrigin() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY, "Origin", ""));
    }

    @Test
    public void rejectsOptionsRequest() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN,
                check("OPTIONS", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY));
    }

    @Test
    public void rejectsLowercaseOptionsRequest() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN,
                check("options", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY));
    }

    @Test
    public void allowsRightBearerKey() {
        Assert.assertEquals(AccessDecision.ALLOWED, check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY));
    }

    @Test
    public void allowsLowercaseBearerScheme() {
        Assert.assertEquals(AccessDecision.ALLOWED, check("GET", "Host", LOCAL_HOST, "Authorization", "bearer " + KEY));
    }

    @Test
    public void allowsSeveralSpacesAfterBearerScheme() {
        Assert.assertEquals(AccessDecision.ALLOWED,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer   " + KEY));
    }

    @Test
    public void allowsRightApiKeyHeader() {
        Assert.assertEquals(AccessDecision.ALLOWED, check("GET", "Host", LOCAL_HOST, "x-api-key", KEY));
    }

    @Test
    public void allowsUppercaseApiKeyHeaderName() {
        Assert.assertEquals(AccessDecision.ALLOWED, check("GET", "Host", LOCAL_HOST, "X-API-KEY", KEY));
    }

    @Test
    public void allowsTwoRightKeys() {
        Assert.assertEquals(AccessDecision.ALLOWED,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY, "x-api-key", KEY));
    }

    @Test
    public void reportsMissingKeyWithoutKeyHeaders() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, check("GET", "Host", LOCAL_HOST));
    }

    @Test
    public void reportsMissingKeyForEmptyAuthorization() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, check("GET", "Host", LOCAL_HOST, "Authorization", ""));
    }

    @Test
    public void reportsMissingKeyForBareBearerScheme() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer"));
    }

    @Test
    public void reportsMissingKeyForBearerSchemeWithSpacesOnly() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer   "));
    }

    @Test
    public void reportsMissingKeyForBasicScheme() {
        Assert.assertEquals(AccessDecision.MISSING_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Basic " + KEY));
    }

    @Test
    public void reportsMissingKeyForKeyWithoutScheme() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, check("GET", "Host", LOCAL_HOST, "Authorization", KEY));
    }

    @Test
    public void reportsMissingKeyForSchemeJoinedToKey() {
        Assert.assertEquals(AccessDecision.MISSING_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer" + KEY));
    }

    @Test
    public void reportsMissingKeyForTabAfterScheme() {
        Assert.assertEquals(AccessDecision.MISSING_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer\t" + KEY));
    }

    @Test
    public void reportsMissingKeyForSpaceBeforeScheme() {
        Assert.assertEquals(AccessDecision.MISSING_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", " Bearer " + KEY));
    }

    @Test
    public void reportsMissingKeyForEmptyApiKeyHeader() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, check("GET", "Host", LOCAL_HOST, "x-api-key", ""));
    }

    @Test
    public void rejectsWrongBearerKey() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + OTHER_KEY));
    }

    @Test
    public void rejectsBearerKeyWithTrailingSpace() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY + " "));
    }

    @Test
    public void rejectsBearerKeyWithTextAfterIt() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY + " extra"));
    }

    @Test
    public void rejectsRepeatedAuthorizationHeader() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY + ", Bearer " + KEY));
    }

    @Test
    public void rejectsTruncatedBearerKey() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY.substring(1)));
    }

    @Test
    public void rejectsQuotedBearerKey() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer \"" + KEY + "\""));
    }

    @Test
    public void rejectsUppercaseBearerKey() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY.toUpperCase(Locale.ROOT)));
    }

    @Test
    public void rejectsWrongApiKeyHeader() {
        Assert.assertEquals(AccessDecision.WRONG_KEY, check("GET", "Host", LOCAL_HOST, "x-api-key", OTHER_KEY));
    }

    @Test
    public void rejectsApiKeyHeaderWithTrailingSpace() {
        Assert.assertEquals(AccessDecision.WRONG_KEY, check("GET", "Host", LOCAL_HOST, "x-api-key", KEY + " "));
    }

    @Test
    public void rejectsApiKeyHeaderWithLeadingSpace() {
        Assert.assertEquals(AccessDecision.WRONG_KEY, check("GET", "Host", LOCAL_HOST, "x-api-key", " " + KEY));
    }

    @Test
    public void rejectsApiKeyHeaderWithBearerScheme() {
        Assert.assertEquals(AccessDecision.WRONG_KEY, check("GET", "Host", LOCAL_HOST, "x-api-key", "Bearer " + KEY));
    }

    @Test
    public void rejectsRepeatedApiKeyHeader() {
        Assert.assertEquals(AccessDecision.WRONG_KEY, check("GET", "Host", LOCAL_HOST, "x-api-key", KEY + ", " + KEY));
    }

    @Test
    public void rejectsWrongBearerKeyBesideRightApiKeyHeader() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + OTHER_KEY, "x-api-key", KEY));
    }

    @Test
    public void rejectsWrongApiKeyHeaderBesideRightBearerKey() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY, "x-api-key", OTHER_KEY));
    }

    @Test
    public void rejectsBasicSchemeBesideRightApiKeyHeader() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Basic " + OTHER_KEY, "x-api-key", KEY));
    }

    @Test
    public void rejectsEmptyApiKeyHeaderBesideRightBearerKey() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY, "x-api-key", ""));
    }

    @Test
    public void rejectsEmptyAuthorizationBesideRightApiKeyHeader() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "", "x-api-key", KEY));
    }

    @Test
    public void rejectsTwoWrongKeys() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + OTHER_KEY, "x-api-key", OTHER_KEY));
    }

    @Test
    public void rejectsBearerKeyWithoutLastCharacter() {
        Assert.assertEquals(AccessDecision.WRONG_KEY,
                check("GET", "Host", LOCAL_HOST, "Authorization", "Bearer " + KEY.substring(0, KEY.length() - 1)));
    }

    @Test
    public void rejectsEveryKeyWhenStoredKeyIsEmpty() {
        Assert.assertEquals(AccessDecision.WRONG_KEY, checkWithStoredKey("", "Authorization", "Bearer " + KEY));
    }

    @Test
    public void rejectsEveryKeyWhenStoredKeyIsNull() {
        Assert.assertEquals(AccessDecision.WRONG_KEY, checkWithStoredKey(null, "x-api-key", KEY));
    }

    @Test
    public void reportsMissingKeyWhenStoredKeyIsEmpty() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, checkWithStoredKey(""));
    }

    @Test
    public void reportsMissingKeyWhenStoredKeyIsNull() {
        Assert.assertEquals(AccessDecision.MISSING_KEY, checkWithStoredKey(null));
    }

    @Test
    public void reportsMissingKeyForEmptyKeysWhenStoredKeyIsEmpty() {
        Assert.assertEquals(AccessDecision.MISSING_KEY,
                checkWithStoredKey("", "Authorization", "Bearer ", "x-api-key", ""));
    }

    @Test
    public void reportsForeignHostBeforeOrigin() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, check("GET", "Host", "evil.example", "Origin",
                "https://evil.example", "Authorization", "Bearer " + KEY));
    }

    @Test
    public void reportsForeignHostBeforeOptions() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, check("OPTIONS", "Host", "evil.example"));
    }

    @Test
    public void reportsForeignHostBeforeMissingKey() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST, check("GET", "Host", "evil.example"));
    }

    @Test
    public void reportsForeignHostBeforeWrongKey() {
        Assert.assertEquals(AccessDecision.FOREIGN_HOST,
                check("GET", "Host", "evil.example", "Authorization", "Bearer " + OTHER_KEY));
    }

    @Test
    public void reportsCrossOriginBeforeMissingKey() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN, check("GET", "Host", LOCAL_HOST, "Origin", "null"));
    }

    @Test
    public void reportsCrossOriginBeforeWrongKey() {
        Assert.assertEquals(AccessDecision.CROSS_ORIGIN,
                check("GET", "Host", LOCAL_HOST, "Origin", "null", "Authorization", "Bearer " + OTHER_KEY));
    }

    @Test
    public void rejectsOldKeyOnceStoredKeyIsReplaced() {
        // given
        AtomicReference<String> storedKey = new AtomicReference<>(KEY);
        AccessGate gate = new AccessGate(storedKey::get);
        HttpRequest request = request("GET", "Host", LOCAL_HOST, "x-api-key", KEY);
        Assert.assertEquals(AccessDecision.ALLOWED, gate.check(request));

        // when
        storedKey.set(OTHER_KEY);

        // then
        Assert.assertEquals(AccessDecision.WRONG_KEY, gate.check(request));
    }

    @Test
    public void allowsNewKeyOnceStoredKeyIsReplaced() {
        // given
        AtomicReference<String> storedKey = new AtomicReference<>(KEY);
        AccessGate gate = new AccessGate(storedKey::get);
        HttpRequest request = request("GET", "Host", LOCAL_HOST, "x-api-key", OTHER_KEY);
        Assert.assertEquals(AccessDecision.WRONG_KEY, gate.check(request));

        // when
        storedKey.set(OTHER_KEY);

        // then
        Assert.assertEquals(AccessDecision.ALLOWED, gate.check(request));
    }

    private static AccessDecision checkHost(String host) {
        return check("GET", "Host", host, "x-api-key", KEY);
    }

    private static AccessDecision checkWithStoredKey(String storedKey, String... keyHeaders) {
        Map<String, String> headers = headers(keyHeaders);
        headers.put("Host", LOCAL_HOST);
        return new AccessGate(() -> storedKey).check(request("GET", headers));
    }

    private static AccessDecision check(String method, String... headers) {
        return new AccessGate(() -> KEY).check(request(method, headers));
    }

    private static HttpRequest request(String method, String... headers) {
        return request(method, headers(headers));
    }

    private static HttpRequest request(String method, Map<String, String> headers) {
        return new HttpRequest(method, "/v1/models", headers, new byte[0]);
    }

    private static Map<String, String> headers(String... namesAndValues) {
        Map<String, String> headers = new HashMap<>();
        for (int i = 0; i < namesAndValues.length; i += HEADER_PAIR_LENGTH) {
            headers.put(namesAndValues[i], namesAndValues[i + 1]);
        }
        return headers;
    }

}
