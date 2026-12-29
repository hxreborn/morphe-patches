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
package hx.okhttp;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import hx.gateway.ClientAddressInterceptor;
import hx.source.EpisodeLengths;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class ClientInterceptorsTest {

    private static final String BUILD_HEADER = "X-Client-Build";

    private static final String REWRITTEN = "rewritten-tag";

    private static final String FORWARDED_FOR_HEADER = "x-forwarded-for";

    private static final String RESOURCE_LIST = "https://api.example.com/wefeed-mobile-bff/subject-api/resource/v2";

    private final ClassLoader loader = getClass().getClassLoader();

    private final List<String> seenByTerminal = new ArrayList<>();

    private final List<String> addressesSeenByTerminal = new ArrayList<>();

    @Test
    public void tagsTheBuildHeaderAfterTheAppAddedItAndBeforeTheTerminalInterceptor()
            throws IOException, ReflectiveOperationException {
        // given
        OkHttpClient client = givenClientWithTagInterceptor();

        // when
        client.newCall(new Request.Builder().url("https://example.com/a").build()).execute().close();

        // then
        Assertions.assertThat(this.seenByTerminal.size()).isEqualTo(1);
        Assertions.assertThat(this.seenByTerminal.get(0)).isEqualTo(REWRITTEN);
    }

    @Test
    public void addsTheInterceptorToAClientWithoutInterceptors() throws ReflectiveOperationException {
        // given
        Object proxy = ClientInterceptors.proxy(this.loader, new RewritingInterceptor());

        // when
        OkHttpClient client = (OkHttpClient) ClientInterceptors.addBeforeTerminal(new OkHttpClient(), proxy);

        // then
        Assertions.assertThat(client.interceptors().size()).isEqualTo(1);
    }

    @Test
    public void keepsOnlyTheTerminalInterceptorBehindTheNewOne() throws IOException, ReflectiveOperationException {
        // given
        OkHttpClient app = givenClientWithTagInterceptor();
        Object proxy = ClientInterceptors.proxy(this.loader, new RewritingInterceptor());

        // when
        OkHttpClient client = (OkHttpClient) ClientInterceptors.onlyBeforeTerminal(app, proxy);
        client.newCall(new Request.Builder().url("https://example.com/a").build()).execute().close();

        // then
        Assertions.assertThat(client.interceptors()).hasSize(2).startsWith((Interceptor) proxy);
        Assertions.assertThat(this.seenByTerminal).containsExactly((String) null);
    }

    @Test
    public void withholdsTheClientAddressAfterTheAppSetItWhenWiredLikeThePatch()
            throws IOException, ReflectiveOperationException {
        // given
        OkHttpClient app = new OkHttpClient.Builder().addInterceptor(this::addAppClientAddress)
            .addInterceptor(this::answerWithoutNetwork)
            .build();
        Object withAddress = ClientInterceptors.addBeforeTerminal(app, ClientInterceptors.proxy(this.loader,
                new ClientAddressInterceptor(true, () -> "", new EpisodeLengths())));
        OkHttpClient client = (OkHttpClient) ClientInterceptors.addFirst(withAddress,
                ClientInterceptors.proxy(this.loader, new RewritingInterceptor()));

        // when
        client.newCall(new Request.Builder().url(RESOURCE_LIST).build()).execute().close();

        // then
        Assertions.assertThat(this.addressesSeenByTerminal).containsExactly("unknown");
    }

    private Response addAppClientAddress(Interceptor.Chain chain) throws IOException {
        return chain.proceed(chain.request().newBuilder().header(FORWARDED_FOR_HEADER, "103.145.50.154").build());
    }

    private OkHttpClient givenClientWithTagInterceptor() throws ReflectiveOperationException {
        OkHttpClient app = new OkHttpClient.Builder().addInterceptor(this::addStockBuildHeader)
            .addInterceptor(this::answerWithoutNetwork)
            .build();
        Object proxy = ClientInterceptors.proxy(this.loader, new RewritingInterceptor());
        return (OkHttpClient) ClientInterceptors.addBeforeTerminal(app, proxy);
    }

    private Response addStockBuildHeader(Interceptor.Chain chain) throws IOException {
        return chain.proceed(chain.request().newBuilder().header(BUILD_HEADER, "stock-tag").build());
    }

    private Response answerWithoutNetwork(Interceptor.Chain chain) {
        this.seenByTerminal.add(chain.request().header(BUILD_HEADER));
        this.addressesSeenByTerminal.add(chain.request().header(FORWARDED_FOR_HEADER));
        return new Response.Builder().request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .build();
    }

    private static final class RewritingInterceptor extends ChainInterceptor {

        RewritingInterceptor() {
            super("RewritingInterceptor", "rewriting failed");
        }

        @Override
        protected Object intercept(Object chain) throws ReflectiveOperationException {
            Request request = (Request) request(chain);
            if (request.header(BUILD_HEADER) == null) {
                return proceed(chain, request);
            }
            return proceed(chain, request.newBuilder().header(BUILD_HEADER, REWRITTEN).build());
        }

    }

}
