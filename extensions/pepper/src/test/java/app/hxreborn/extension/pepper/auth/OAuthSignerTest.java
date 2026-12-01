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
package app.hxreborn.extension.pepper.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.TreeMap;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class OAuthSignerTest {

    private static final String BASE_URL = "https://api.twitter.com/1.1/statuses/update.json";

    private static final String CONSUMER_SECRET = "kAcSOqF21Fu85e7zjz7ZN2U4ZRhfV3WpwPAoE3Z7kBw";

    private static final String TOKEN_SECRET = "LswwdoUaIvS8ltyTt5jkRh4J50vUPVVHtR2YPi5kE";

    @Test
    public void signatureMatchesPublishedOAuthExample() {
        TreeMap<String, String> parameters = new TreeMap<>();
        parameters.put("include_entities", "true");
        parameters.put("status", "Hello Ladies + Gentlemen, a signed OAuth request!");
        TreeMap<String, String> oauth = new TreeMap<>();
        oauth.put("oauth_consumer_key", "xvz1evFS4wEEPTGEFPHBog");
        oauth.put("oauth_nonce", "kYjzVBB8Y0ZFabxSWbWovY3uYSQ2pTgmZeNu2VS4cg");
        oauth.put("oauth_signature_method", "HMAC-SHA1");
        oauth.put("oauth_timestamp", "1318622958");
        oauth.put("oauth_token", "370773112-GmHxMAgYyLbNEtIKZeRNFsMKPR9EyMZeS9weJAEb");
        oauth.put("oauth_version", "1.0");

        String signature = OAuthSigner.signature("POST", BASE_URL, parameters, oauth, CONSUMER_SECRET, TOKEN_SECRET);

        assertEquals("hCtSmYh+iHYCEqBWrE7C7hYmtUk=", signature);
    }

    @Test
    public void guestHeaderOmitsTokenAndEncodesSignature() {
        TreeMap<String, String> parameters = new TreeMap<>();
        parameters.put("criteria", "{\"query\":\"ps5\"}");

        String header = OAuthSigner.authorizationHeader("GET", "https://www.example.com/rest_api/v2/thread", parameters,
                "key", "secret", null, null, "nonce", "1700000000");

        assertTrue(header.startsWith("OAuth oauth_consumer_key=\"key\", oauth_nonce=\"nonce\""));
        assertTrue(header.contains("oauth_signature_method=\"HMAC-SHA1\""));
        assertTrue(header.contains("oauth_signature=\""));
        assertTrue(!header.contains("oauth_token"));
        assertTrue(!header.contains("criteria"));
    }

    @Test
    public void percentEncodingFollowsRfc3986() {
        assertEquals("a%20b%2Ac~", OAuthSigner.percentEncode("a b*c~"));
    }

}
