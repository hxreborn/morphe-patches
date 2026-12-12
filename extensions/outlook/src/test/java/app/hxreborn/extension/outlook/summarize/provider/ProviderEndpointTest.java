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
package app.hxreborn.extension.outlook.summarize.provider;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class ProviderEndpointTest {

    private static final List<String> PRIVATE_ADDRESSES = Arrays.asList("127.0.0.1", "127.255.0.9", "10.1.2.3",
            "172.16.0.1", "172.31.255.255", "192.168.1.1", "169.254.10.20", "100.64.0.1", "100.127.255.255", "::1",
            "fc00::1", "fd12:3456::1", "fe80::1", "febf::1", "::ffff:192.168.0.1");

    private static final List<String> PUBLIC_ADDRESSES = Arrays.asList("8.8.8.8", "93.184.216.34", "172.15.255.255",
            "172.32.0.1", "192.169.0.1", "169.255.0.1", "100.63.255.255", "100.128.0.1", "0.0.0.0", "::",
            "2001:4860:4860::8888", "fec0::1", "fe00::1", "::2", "::ffff:8.8.8.8");

    @Test
    public void plainHttpIsRefusedOnlyForPublicAddressLiterals() {
        for (String local : Arrays.asList("http://localhost:11434/v1", "http://127.0.0.1:1234/v1",
                "http://192.168.1.20/v1", "http://10.0.0.5/v1", "http://[fd12:3456::1]/v1", "http://nas/v1",
                "http://nas.example.com/v1", "http://gpu.tailnet-name.ts.net/v1")) {
            assertTrue(local, ProviderEndpoint.allowsCleartext(local));
        }
        for (String remote : Arrays.asList("http://8.8.8.8/v1", "http://[2001:4860:4860::8888]/v1", "ftp://nas/v1")) {
            assertFalse(remote, ProviderEndpoint.allowsCleartext(remote));
        }
        assertTrue(ProviderEndpoint.allowsCleartext("https://api.example.com/v1"));
    }

    @Test
    public void bareHostGetsTheCompletionsPath() {
        assertEquals("https://api.example.com/chat/completions",
                ProviderEndpoint.requestUrl("https://api.example.com"));
    }

    @Test
    public void versionPathGetsTheCompletionsPath() {
        assertEquals("https://api.example.com/v1/chat/completions",
                ProviderEndpoint.requestUrl("https://api.example.com/v1"));
    }

    @Test
    public void trailingSlashesAreIgnored() {
        assertEquals("https://api.example.com/v1/chat/completions",
                ProviderEndpoint.requestUrl("https://api.example.com/v1//"));
    }

    @Test
    public void fullCompletionsUrlIsKept() {
        assertEquals("https://api.example.com/v1/chat/completions",
                ProviderEndpoint.requestUrl("https://api.example.com/v1/chat/completions"));
    }

    @Test
    public void queryStringIsPreservedAfterThePath() {
        assertEquals("https://api.example.com/v1/chat/completions?api-version=2&tenant=a",
                ProviderEndpoint.requestUrl("https://api.example.com/v1?api-version=2&tenant=a"));
        assertEquals("https://api.example.com/v1/chat/completions?tenant=a",
                ProviderEndpoint.requestUrl("https://api.example.com/v1/chat/completions?tenant=a"));
    }

    @Test
    public void modelsUrlAppendsTheModelsPath() {
        assertEquals("https://api.example.com/models", ProviderEndpoint.modelsUrl("https://api.example.com"));
        assertEquals("https://api.example.com/v1/models", ProviderEndpoint.modelsUrl("https://api.example.com/v1/"));
    }

    @Test
    public void modelsUrlKeepsTheQueryString() {
        assertEquals("https://api.example.com/v1/models?api-version=2",
                ProviderEndpoint.modelsUrl("https://api.example.com/v1?api-version=2"));
    }

    @Test
    public void modelsUrlReplacesACompletionsSuffix() {
        assertEquals("https://api.example.com/v1/models?tenant=a",
                ProviderEndpoint.modelsUrl("https://api.example.com/v1/Chat/Completions?tenant=a"));
    }

    @Test
    public void modelsUrlRejectsAnInvalidAddress() {
        assertNull(ProviderEndpoint.modelsUrl("ftp://api.example.com/v1"));
        assertNull(ProviderEndpoint.modelsUrl(""));
    }

    @Test
    public void fragmentIsRejected() {
        assertNull(ProviderEndpoint.requestUrl("https://api.example.com/v1#part"));
        assertNull(ProviderEndpoint.requestUrl("https://api.example.com/v1#"));
    }

    @Test
    public void userInfoIsRejected() {
        assertNull(ProviderEndpoint.requestUrl("https://user:secret@api.example.com/v1"));
        assertNull(ProviderEndpoint.requestUrl("https://user@api.example.com/v1"));
    }

    @Test
    public void bracketedIpv6IsSupported() {
        assertEquals("http://[::1]:11434/v1/chat/completions", ProviderEndpoint.requestUrl("http://[::1]:11434/v1"));
    }

    @Test
    public void uppercaseSchemeIsAcceptedAndLowered() {
        assertEquals("https://API.example.com/v1/chat/completions",
                ProviderEndpoint.requestUrl("HTTPS://API.example.com/v1"));
    }

    @Test
    public void nonWebAndHostlessAddressesAreRejected() {
        assertNull(ProviderEndpoint.requestUrl("ftp://example.com/v1"));
        assertNull(ProviderEndpoint.requestUrl("http:///v1"));
        assertNull(ProviderEndpoint.requestUrl("not a url"));
        assertNull(ProviderEndpoint.requestUrl("api.example.com/v1"));
        assertNull(ProviderEndpoint.requestUrl(""));
        assertNull(ProviderEndpoint.requestUrl(null));
        assertNull(ProviderEndpoint.requestUrl("http://example.com:70000/v1"));
    }

    @Test
    public void normalizeTrimsSlashesAndAddsHttps() {
        assertEquals("https://api.example.com/v1", ProviderEndpoint.normalize("  api.example.com/v1/ "));
        assertEquals("https://localhost:11434/v1", ProviderEndpoint.normalize("localhost:11434/v1"));
        assertEquals("http://localhost:1234/v1", ProviderEndpoint.normalize("http://localhost:1234/v1//"));
        assertEquals("HTTPS://api.example.com", ProviderEndpoint.normalize("HTTPS://api.example.com"));
        assertEquals("", ProviderEndpoint.normalize("  "));
        assertEquals("", ProviderEndpoint.normalize(null));
    }

    @Test
    public void opencodeIsRecognizedWithItsSubdomainsOnly() {
        assertTrue(ProviderEndpoint.isOpencode("https://opencode.ai/zen/go/v1"));
        assertTrue(ProviderEndpoint.isOpencode("https://API.opencode.ai/v1"));
        assertFalse(ProviderEndpoint.isOpencode("https://openrouter.ai/api/v1"));
        assertFalse(ProviderEndpoint.isOpencode("https://notopencode.ai/v1"));
        assertFalse(ProviderEndpoint.isOpencode(""));
    }

    @Test
    public void normalizeKeepsATrailingSlashInTheQuery() {
        assertEquals("https://api.example.com/v1?route=team/",
                ProviderEndpoint.normalize("https://api.example.com/v1/?route=team/"));
    }

    @Test
    public void originIgnoresPathCaseAndDefaultPort() {
        assertEquals(ProviderEndpoint.origin("https://api.example.com/v1"),
                ProviderEndpoint.origin("HTTPS://API.Example.com:443/v2?x=1"));
    }

    @Test
    public void originDiffersBySchemeHostAndPort() {
        String origin = ProviderEndpoint.origin("https://api.example.com/v1");
        assertNotEquals(origin, ProviderEndpoint.origin("http://api.example.com/v1"));
        assertNotEquals(origin, ProviderEndpoint.origin("https://other.example.com/v1"));
        assertNotEquals(origin, ProviderEndpoint.origin("https://api.example.com:8443/v1"));
    }

    @Test
    public void privateRangesAreAllowedForCleartext() throws UnknownHostException {
        for (String literal : PRIVATE_ADDRESSES) {
            assertTrue(literal, ProviderEndpoint.isPrivateAddress(InetAddress.getByName(literal)));
        }
    }

    @Test
    public void publicAndUnspecifiedAddressesAreNotPrivate() throws UnknownHostException {
        for (String literal : PUBLIC_ADDRESSES) {
            assertFalse(literal, ProviderEndpoint.isPrivateAddress(InetAddress.getByName(literal)));
        }
    }

}
