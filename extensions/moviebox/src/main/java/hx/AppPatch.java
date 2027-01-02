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
package hx;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import hx.background.StoppedWorkers;
import hx.debuginfo.DebugInfo;
import hx.downloads.SaveDownloads;
import hx.downloads.VideosAtOnceKeeper;
import hx.gateway.BlockedGuestInterceptor;
import hx.gateway.BuildTag;
import hx.gateway.BuildTagInterceptor;
import hx.gateway.ClientAddressInterceptor;
import hx.gateway.ClientIdentity;
import hx.gateway.CloudFrontPlayInfoClient;
import hx.gateway.SharedHeaders;
import hx.gateway.TvApiClient;
import hx.laboratory.Laboratory;
import hx.laboratory.LaboratoryCountry;
import hx.loopback.DashServer;
import hx.menu.SettingsEntry;
import hx.okhttp.ApiClient;
import hx.okhttp.AppNetwork;
import hx.okhttp.ClientInterceptors;
import hx.platform.AppGuestAccount;
import hx.platform.AssetMarker;
import hx.platform.HostConfig;
import hx.platform.HotPatches;
import hx.platform.InstalledApp;
import hx.platform.Notices;
import hx.platform.ProcessName;
import hx.quality.PortraitQuality;
import hx.rewrite.DashInterceptor;
import hx.source.EpisodeLengths;
import hx.source.MovieBoxSource;
import hx.subtitles.SearchLanguages;
import hx.subtitles.SubtitleFiles;
import hx.subtitles.SubtitleSync;
import hx.subtitles.SubtitlesOff;
import hx.tabs.HomeInterceptor;
import hx.tabs.HomeTabs;
import hx.util.Logs;
import hx.util.RetrySchedule;

@SuppressWarnings("unused")
public final class AppPatch {

    private static final String INSTALL_FAILED = "Playback patch failed to load";

    private static final String CERTIFICATE_UNREADABLE = "Playback patch cannot read its certificate";

    private static final String SHARED_HEADERS_MISSING = "Playback patch cannot tag every request";

    private static final RetrySchedule INSTALL_RETRIES = new RetrySchedule(200, 50L, 300, 1000L);

    private AppPatch() {
    }

    public static void install(ClassLoader preferred) {
        new Installer(preferred).start();
    }

    @SuppressWarnings("SameParameterValue")
    private static Class<?> resolve(String name, ClassLoader preferred) {
        ClassLoader[] loaders = { preferred, AppPatch.class.getClassLoader(),
                Thread.currentThread().getContextClassLoader() };
        for (ClassLoader loader : loaders) {
            Class<?> found = (loader != null) ? loadOrNull(name, loader) : null;
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static Class<?> loadOrNull(String name, ClassLoader loader) {
        try {
            return Class.forName(name, false, loader);
        } catch (ClassNotFoundException ex) {
            return null;
        }
    }

    private static void installInterceptors(Class<?> manager, BuildTag buildTag, BuildTagInterceptor tagger,
            ClientIdentity identity, HostConfig hostConfig, boolean premiumUnlocked)
            throws ReflectiveOperationException {
        AppNetwork network = AppNetwork.locate(manager);
        Object taggedClient = withBuildTagInterceptor(network.loader, network.client, tagger);
        EpisodeLengths lengths = new EpisodeLengths();
        ClientAddressInterceptor addressInterceptor = new ClientAddressInterceptor(premiumUnlocked,
                new LaboratoryCountry(network.loader), lengths);
        Object addressProxy = ClientInterceptors.proxy(network.loader, addressInterceptor);
        if (isMainProcess()) {
            Object recoveryClient = ClientInterceptors.onlyBeforeTerminal(network.client, addressProxy);
            taggedClient = ClientInterceptors.addBeforeTerminal(taggedClient,
                    ClientInterceptors.proxy(network.loader, new BlockedGuestInterceptor(recoveryClient, identity,
                            new AppGuestAccount(network.loader, hostConfig))));
        }
        Object gatewayClient = ClientInterceptors.addBeforeTerminal(taggedClient, addressProxy);
        MovieBoxSource source = new MovieBoxSource(new ApiClient(network.loader, gatewayClient, network.apiBase),
                new CloudFrontPlayInfoClient(buildTag), new TvApiClient(buildTag), lengths);
        DashServer server = bindServer(source);
        boolean routeDownloads = !isMainProcess() || (server != null && server.isOnDefaultPort());
        if (isMainProcess() && server == null) {
            source.stopServingMp4Files();
        }
        try {
            if (server != null) {
                server.start();
            }
            DashInterceptor dash = new DashInterceptor(network.loader, source, routeDownloads, HomeTabs.readHidden(),
                    premiumUnlocked);
            Object dashProxy = ClientInterceptors.proxy(network.loader, dash);
            network
                .useClient(withHomeInterceptor(network.loader, ClientInterceptors.addFirst(gatewayClient, dashProxy)));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            if (server != null) {
                server.close();
            }
            throw ex;
        }
        Log.i(Logs.TAG, "DASH interceptor installed");
    }

    private static Object withHomeInterceptor(ClassLoader loader, Object client) throws ReflectiveOperationException {
        if (!AssetMarker.exists(AssetMarker.HIDDEN_HOME_ITEMS)) {
            return client;
        }
        HomeInterceptor home = new HomeInterceptor(loader, InstalledApp.context());
        return ClientInterceptors.addFirst(client, ClientInterceptors.proxy(loader, home));
    }

    private static Object withBuildTagInterceptor(ClassLoader loader, Object client, BuildTagInterceptor tagger)
            throws ReflectiveOperationException {
        Object tagged = ClientInterceptors.addBeforeTerminal(client, ClientInterceptors.proxy(loader, tagger));
        Log.i(Logs.TAG, "build tag interceptor installed");
        return tagged;
    }

    private static Map<String, String> sharedHeaders(ClassLoader loader, String store) {
        try {
            Map<String, String> headers = SharedHeaders.of(Class.forName(store, false, loader));
            Log.i(Logs.TAG, "shared request headers found");
            return headers;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            Log.e(Logs.TAG, "shared request headers not found", ex);
            Notices.showOnce(SHARED_HEADERS_MISSING);
            return new ConcurrentHashMap<>();
        }
    }

    private static DashServer bindServer(MovieBoxSource source) {
        if (!isMainProcess()) {
            return null;
        }
        try {
            return DashServer.bind(source);
        } catch (IOException ex) {
            Log.e(Logs.TAG, "loopback server unavailable, resource lists keep their own links", ex);
            return null;
        }
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private static boolean isMainProcess() {
        return ProcessName.isMain(ProcessName.current());
    }

    private static final class Installer implements Runnable {

        private final Handler main = new Handler(Looper.getMainLooper());

        private final ClassLoader preferred;

        private int attempts;

        private boolean laboratoryChecked;

        private boolean premiumUnlocked;

        private boolean hotPatchesChecked;

        private boolean featuresInstalled;

        private HostConfig hostConfig;

        private BuildTag buildTag;

        private BuildTagInterceptor tagger;

        private ClientIdentity identity;

        private Throwable failure;

        Installer(ClassLoader preferred) {
            this.preferred = preferred;
        }

        void start() {
            this.main.post(this);
        }

        @Override
        public void run() {
            if (tryInstall()) {
                return;
            }
            this.attempts++;
            if (INSTALL_RETRIES.reportsAfter(this.attempts)) {
                reportFailure();
            }
            long delay = INSTALL_RETRIES.delayAfter(this.attempts);
            if (delay == RetrySchedule.STOP) {
                Log.e(Logs.TAG, "playback patch not installed after " + this.attempts + " attempts", this.failure);
                return;
            }
            this.main.postDelayed(this, delay);
        }

        private boolean tryInstall() {
            if (!this.hotPatchesChecked) {
                this.hotPatchesChecked = removeHotPatches();
            }
            if (!this.featuresInstalled) {
                this.featuresInstalled = installFeatures();
            }
            if (this.hostConfig == null && !readHostConfig()) {
                return false;
            }
            Class<?> manager = resolve(this.hostConfig.networkManager(), this.preferred);
            if (manager == null) {
                return false;
            }
            if (!this.laboratoryChecked) {
                this.premiumUnlocked = AssetMarker.exists(AssetMarker.PREMIUM);
                if (this.premiumUnlocked) {
                    Laboratory.unlock(manager.getClassLoader());
                }
                if (isMainProcess()) {
                    SubtitlesOff.installIfEnabled(manager.getClassLoader());
                }
                this.laboratoryChecked = true;
            }
            if (this.tagger == null && !createTagger(manager.getClassLoader())) {
                return false;
            }
            this.tagger.tagSharedHeaders();
            try {
                installInterceptors(manager, this.buildTag, this.tagger, this.identity, this.hostConfig,
                        this.premiumUnlocked);
                return true;
            } catch (Throwable ex) {
                this.failure = ex;
                return false;
            }
        }

        private boolean readHostConfig() {
            try {
                Context context = InstalledApp.context();
                if (context == null) {
                    return false;
                }
                this.hostConfig = HostConfig.read(context);
                return true;
            } catch (IOException | ReflectiveOperationException ex) {
                this.failure = ex;
                return false;
            }
        }

        private boolean removeHotPatches() {
            try {
                Context context = InstalledApp.context();
                if (context == null) {
                    return false;
                }
                if (HotPatches.removeApplied(context)) {
                    Log.i(Logs.TAG, "applied hot patches removed");
                }
                return true;
            } catch (ReflectiveOperationException | RuntimeException ex) {
                Log.w(Logs.TAG, "hot patches not checked: " + ex);
                return false;
            }
        }

        private boolean installFeatures() {
            if (!isMainProcess()) {
                return true;
            }
            try {
                Context context = InstalledApp.context();
                if (context == null) {
                    return false;
                }
                SaveDownloads.installIfEnabled(context);
                VideosAtOnceKeeper.installIfEnabled(context);
                DebugInfo.installIfEnabled(context);
                PortraitQuality.installIfEnabled(context);
                SubtitleSync.installIfEnabled(context);
                SubtitleFiles.installIfEnabled(context);
                SearchLanguages.installIfEnabled(context);
                SettingsEntry.installIfEnabled(context);
                StoppedWorkers.cancelIfEnabled(context);
                return true;
            } catch (ReflectiveOperationException ex) {
                Log.w(Logs.TAG, "patch features not installed: " + ex);
                return false;
            }
        }

        private boolean createTagger(ClassLoader loader) {
            BuildTag tag = BuildTag.fromInstalledApp(this.hostConfig.buildTagFormat());
            if (tag == null) {
                return false;
            }
            this.buildTag = tag;
            this.identity = ClientIdentity.forInstalledApp();
            this.tagger = new BuildTagInterceptor(tag, sharedHeaders(loader, this.hostConfig.sharedHeaders()),
                    this.identity, AssetMarker.exists(AssetMarker.SPOOFED_IDLE_DATA));
            return true;
        }

        private void reportFailure() {
            if (this.laboratoryChecked && this.tagger == null) {
                Log.e(Logs.TAG, "certificate unreadable, requests go out untagged");
                Notices.show(CERTIFICATE_UNREADABLE);
                return;
            }
            if (this.failure == null) {
                Log.e(Logs.TAG, "network manager class not found");
            } else {
                Log.e(Logs.TAG, "cannot install DASH interceptor", this.failure);
            }
            Notices.show(INSTALL_FAILED);
        }

    }

}
