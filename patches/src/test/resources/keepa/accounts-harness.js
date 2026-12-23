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
const assert = require("node:assert/strict");
const logged = [];
console.error = (...args) => logged.push(args.map(String).join(" "));
const fs = require("node:fs");

const runtime = fs.readFileSync(process.argv[2], "utf8");
const token = c => c.repeat(64);
const store = {
  accounts: { primaryId: "a", allocation: "auto", accounts: [
    { id: "a", username: "alice", token: token("a"), state: "ok", limit: 200, tracked: 1 },
    { id: "b", username: "bob", token: token("b"), state: "ok", limit: 200, tracked: 1 },
    { id: "c", username: "carol", token: token("c"), state: "invalid", limit: 200, tracked: 0 },
  ] },
  owners: { X1: ["b"], X2: ["a"] },
  pending: "",
};
const bridgeCalls = [];
const allocations = [];
let bridgeFailure = null;
let countsTrackings = false;
let noSpaceRefusal = "full";
let snapshot = () => ({ ...store, pending: store.pending ? JSON.parse(store.pending) : null, summary: "3 accounts", limitTotal: 600 });
const bridge = (method, json) => {
  const args = json ? JSON.parse(json) : null;
  bridgeCalls.push([method, args]);
  if (bridgeFailure) return JSON.stringify({ error: bridgeFailure });
  if (method === "allocate") return JSON.stringify({ value: allocations.shift() || "" });
  if (method === "allocateImport") {
    const account = store.accounts.accounts.find(a => a.state === "ok" && a.tracked < a.limit);
    return JSON.stringify({ value: { accountId: account ? account.id : "", refused: account ? "" : noSpaceRefusal, asins: account ? args.asins.slice(0, account.limit - account.tracked) : [] } });
  }
  if (method === "applyImport")
    store.accounts.accounts.find(a => a.id === args.accountId).tracked += args.asins.length;
  if (method === "applyAddResult" && countsTrackings) {
    const account = store.accounts.accounts.find(a => a.id === args.accountId);
    account.tracked = args.ok ? account.tracked + 1 : account.limit;
  }
  if (method === "mergeOverviews") return JSON.stringify({ value: { merged: args.responses, commit: args.commit } });
  if (method === "applyReject") store.accounts.accounts.find(a => a.id === args.accountId).state = args.status === 401 ? "invalid" : "throttled";
  if (method === "setPrimary") store.accounts.primaryId = args.id;
  if (method === "remove") {
    store.accounts.accounts = store.accounts.accounts.filter(a => a.id !== args.id);
    if (store.accounts.primaryId === args.id) store.accounts.primaryId = store.accounts.accounts.length ? store.accounts.accounts[0].id : "";
  }
  if (method === "onServerData") {
    const existing = store.accounts.accounts.find(a => a.username === args.username);
    const account = existing || { id: args.username[0], username: args.username, limit: 200, tracked: 0 };
    if (!existing) store.accounts.accounts.push(account);
    Object.assign(account, { token: args.token, state: "ok" });
    store.accounts.primaryId = account.id;
  }
  if (method === "setPending") store.pending = json;
  if (method === "clearPending") store.pending = "";
  return JSON.stringify({ value: snapshot() });
};

class WebSocketMessage { constructor(path, type) { Object.assign(this, { path, type, id: 1 }); } }
class WebSocketRejectReason { constructor(data) { this.data = data; } }
class SettingsService { load() { return Promise.resolve(); } }
class PushService { proactivelyCheckAndRegisterIfEnabled() { return Promise.resolve(); } }
class EnvironmentInjector {}
const services = new Map([[SettingsService, new SettingsService()], [PushService, new PushService()]]);
const injector = { get: t => services.get(t), runInContext: f => f() };
const modules = {
  "./src/app/services/network/web-socket-message.ts": { t: WebSocketMessage },
  "./src/app/services/network/web-socket-reject-reason.ts": { V: WebSocketRejectReason },
  "./src/app/services/settings/settings.service.ts": { h: SettingsService },
  "./src/app/services/push/push.service.ts": { U: PushService },
  "./node_modules/@nativescript/core/utils/native-helper.android.js": { yA: { getApplicationContext: () => "context" } },
};
const hxRequire = path => modules[path];
const java = { lang: { String: {}, Class: { forName: () => ({ getMethod: () => ({ invoke: (_, [, method, json]) => bridge(method, json) }) }) } } };
const android = { content: { Context: {} } };
const core = { WQX: t => (t === EnvironmentInjector ? injector : null), uvJ: EnvironmentInjector };
const replies = new Map();
const navigation = { url: "/manage", events: [] };
const sockets = [];

const { hx, NetworkService } = new Function("hxRequire", "e", "java", "android", "replies", "navigation", "sockets", `${runtime}
class NetworkService {
  constructor() {
    this.deferredStorage = new Map();
    this.awaitingTurnstile = false;
    this.destroyed = false;
    this.storageService = { settings: { token: "${token("a")}", accountType: 2, username: "alice", pushToken: "fcm" },
      getSettings() { return { ...this.settings }; }, setSettings(s) { this.settings = s; return true; }, getDefaultSettings: () => ({}) };
    this.navigationService = { getCurrentUrl: () => navigation.url, goToLogin() { navigation.url = "/login"; },
      _router: { events: { subscribe: h => navigation.events.push(h) } }, goToHomeTab() { navigation.url = "/home"; } };
    sockets.push(this);
    hxAccountsRuntime.attach(this, e.WQX, e);
    this.reconnect(true);
  }
  handleAppResume() { this.resumed = (this.resumed || 0) + 1; this.isAppInForeground = true; }
  handleAppSuspend() { this.isAppInForeground = false; }
  reconnect() { this.connectedAs = this.storageService.getSettings().token[0]; }
  ngOnDestroy() { this.destroyed = true; }
  flushAllRequests() { this.flushed = true; }
  handleTurnstileTokenObtained() {}
  handleTurnstileVerificationFailed() {}
  request(m) {
    const r = hxAccountsRuntime.route(this, m);
    if (r) return r;
    const reply = replies.get(this.connectedAs + ":" + m.path + ":" + m.type);
    const answer = reply ? reply(m) : Promise.reject(new (hxRequire("./src/app/services/network/web-socket-reject-reason.ts").V)({ status: 400 }));
    return { then: (resolve, reject) => answer.then(resolve, reject) };
  }
}
return { hx: hxAccountsRuntime, NetworkService };`)(hxRequire, core, java, android, replies, navigation, sockets);

const primary = new NetworkService();
const message = (path, type, fields) => Object.assign(new WebSocketMessage(path, type), fields);
const calls = method => bridgeCalls.filter(([m]) => m === method).map(([, json]) => json);
const flush = () => new Promise(resolve => setImmediate(resolve));

(async () => {
  await flush();
  const settingsRenders = [];
  hx.watchSettings({ changeDetectorRef: { detectChanges: () => settingsRenders.push(hx.summary()) } });

  replies.set("a:user/trackingoverview:get", () => Promise.resolve({ status: 200, trackings: ["A"] }));
  replies.set("b:user/trackingoverview:get", () => Promise.resolve({ status: 200, trackings: ["B"] }));
  const overview = await primary.request(message("user/trackingoverview", "get"));
  assert.deepEqual(overview.merged, { a: { status: 200, trackings: ["A"] }, b: { status: 200, trackings: ["B"] } });
  assert.equal(overview.commit, true);
  assert.equal(sockets.length, 2, "one secondary socket for the valid non-primary account");
  assert.equal(sockets[1].connectedAs, "b", "secondary socket opened with its own token");

  let overviewResolve;
  replies.set("a:user/trackingoverview:get", () => new Promise(resolve => { overviewResolve = resolve; }));
  const pendingOverview = primary.request(message("user/trackingoverview", "get"));
  hx.onServerData({ accountType: 2, token: token("a"), username: "alice", email: "" });
  overviewResolve({ status: 200, trackings: ["A"] });
  assert.equal((await pendingOverview).commit, true, "a settings refresh during an overview must not discard the merge");

  replies.delete("a:user/trackingoverview:get");
  replies.delete("b:user/trackingoverview:get");
  await assert.rejects(primary.request(message("user/trackingoverview", "get")), e => e.data.status === 400);

  allocations.push("a", "b");
  replies.set("a:track:addTracking", () => Promise.reject(new WebSocketRejectReason({ status: 200, error: { type: "maxTrackingReached" } })));
  replies.set("b:track:addTracking", () => Promise.resolve({ status: 200, added: "b" }));
  bridgeCalls.length = 0;
  assert.deepEqual(await primary.request(message("track", "addTracking", { trackingRequest: { asin: "X9" } })), { status: 200, added: "b" });
  assert.deepEqual(calls("applyAddResult").map(j => [j.accountId, j.ok]), [["a", false], ["b", true]]);

  allocations.push("a", "a");
  await assert.rejects(primary.request(message("track", "addTracking", { trackingRequest: { asin: "X8" } })),
    e => e.data.error.type === "maxTrackingReached" && e.data.maxTrackingAllowed === 600);

  replies.set("a:track:deleteTracking", m => Promise.resolve({ status: 200, deleted: m.asinBatch }));
  replies.set("b:track:deleteTracking", m => Promise.resolve({ status: 200, deleted: m.asinBatch }));
  bridgeCalls.length = 0;
  await primary.request(message("track", "deleteTracking", { asinBatch: ["X1", "X2", "X3"] }));
  assert.deepEqual(calls("applyDelete").map(j => j.accountId + ":" + j.asins.join(",")).sort(), ["a:X2,X3", "b:X1"]);

  store.owners.X4 = ["a", "b"];
  hx.applyPending();
  bridgeCalls.length = 0;
  await primary.request(message("track", "deleteTracking", { asinBatch: ["X4"] }));
  assert.deepEqual(calls("applyDelete").map(j => j.accountId + ":" + j.asins.join(",")).sort(), ["a:X4", "b:X4"], "a product tracked by two accounts is deleted from both");
  delete store.owners.X4;

  replies.set("b:track:addTracking", () => Promise.reject(new WebSocketRejectReason({ status: 401 })));
  await assert.rejects(primary.request(message("track", "addTracking", { trackingRequest: { asin: "X1" } })),
    e => e.data.status === 200 && /bob is signed out/.test(e.data.errorMsg), "editing an existing tracking reports the owner's failure instead of reallocating");
  store.accounts.accounts.find(a => a.id === "b").state = "ok";
  replies.set("b:track:addTracking", () => Promise.resolve({ status: 200, added: "b" }));

  replies.set("b:track:deleteTracking", () => Promise.reject(new WebSocketRejectReason({ status: 401 })));
  await assert.rejects(primary.request(message("track", "deleteTracking", { asinBatch: ["X1"] })),
    e => e.data.status === 200 && /bob is signed out/.test(e.data.errorMsg));
  assert.equal(store.accounts.accounts.find(a => a.id === "b").state, "invalid");

  bridgeFailure = "allocate: boom";
  await assert.rejects(primary.request(message("track", "addTracking", { trackingRequest: { asin: "X7" } })),
    e => e.data.status === 200 && /boom/.test(e.data.errorMsg));
  bridgeFailure = null;

  assert.equal(hx.route(primary, message("user/settings", "get")), null);
  navigation.url = "/login?type=forceLogout";
  assert.equal(hx.route(primary, message("user/settings", "removeFirebaseEndpoint", { key: "fcm" })), null, "logout keeps other accounts registered");
  navigation.url = "/manage";

  store.accounts.accounts.find(a => a.id === "b").state = "ok";
  store.pending = JSON.stringify({ op: "switch", id: "b" });
  const secondary = sockets[1];
  hx.applyPending();
  await flush();
  assert.equal(store.accounts.primaryId, "b");
  assert.equal(secondary.destroyed, true, "stale socket of the new primary account is closed");
  assert.equal(primary.connectedAs, "b", "primary socket reconnected as the new primary account");

  let logoutResolve;
  replies.set("a:user/session:logout", () => new Promise(resolve => { logoutResolve = resolve; }));
  replies.set("a:user/settings:removeFirebaseEndpoint", () => Promise.resolve({ status: 200 }));
  store.pending = JSON.stringify({ op: "remove", id: "a" });
  hx.applyPending();
  await flush();
  assert.ok(store.accounts.accounts.find(a => a.id === "a"), "account kept until its logout settles");
  logoutResolve({ status: 200 });
  await flush();
  assert.ok(!store.accounts.accounts.find(a => a.id === "a"), "account removed after logout settled");

  store.accounts.accounts.push({ id: "a", username: "alice", token: token("a"), state: "ok", limit: 200, tracked: 1 });
  store.pending = JSON.stringify({ op: "addInProgress", previousPrimaryId: "b" });
  primary.storageService.settings = { token: "", accountType: 0 };
  navigation.events.forEach(h => h({ constructor: { name: "NavigationEnd" }, urlAfterRedirects: "/home" }));
  await flush();
  assert.equal(store.pending, "", "abandoned add is cleared");
  store.accounts.accounts[0].tracked = 9;
  const before = settingsRenders.length;
  hx.applyPending();
  await flush();
  assert.equal(settingsRenders.length, before, "an unchanged summary does not re-render settings");
  const originalSnapshot = snapshot;
  snapshot = () => ({ ...originalSnapshot(), summary: "changed" });
  hx.applyPending();
  await flush();
  snapshot = originalSnapshot;
  assert.deepEqual(settingsRenders.slice(before), ["changed"], "a changed summary re-renders the settings page");
  assert.equal(primary.storageService.settings.token, token("b"), "previous account restored into Hawk");

  primary.storageService.settings = { token: token("b"), accountType: 2, username: "bob", pushToken: "fcm" };
  hx.applyPending();
  replies.set("a:user/trackingoverview:get", () => Promise.resolve({ status: 200, trackings: ["A"] }));
  replies.set("b:user/trackingoverview:get", () => Promise.resolve({ status: 200, trackings: ["B"] }));
  await primary.request(message("user/trackingoverview", "get"));
  const staleAlice = sockets.find(s => s.hxAccountId === "a" && !s.destroyed);
  assert.ok(staleAlice, "alice has a secondary socket before she signs in again");
  primary.storageService.settings = { token: "", accountType: 0 };
  assert.equal(hx.route(primary, message("user/trackingoverview", "get")), null, "no routing while the app session is anonymous");
  hx.onServerData({ accountType: 2, token: token("x"), username: "alice", email: "" });
  assert.equal(staleAlice.destroyed, true, "signing alice in again closes her stale socket");
  primary.storageService.settings = { token: token("x"), accountType: 2, username: "alice", pushToken: "fcm" };
  hx.applyPending();

  store.accounts.accounts = store.accounts.accounts.filter(a => a.id !== "c");
  assert.deepEqual(hx.productTag("X1"), { below: "bob" });
  store.accounts.tagPlacement = "flag";
  hx.applyPending();
  assert.deepEqual(hx.productTag("X1"), { flag: "bob" });
  store.accounts.tagPlacement = "off";
  hx.applyPending();
  assert.deepEqual(hx.productTag("X1"), {});

  store.accounts.accounts = store.accounts.accounts.filter(a => a.id === "a");
  store.accounts.primaryId = "a";
  hx.applyPending();
  assert.equal(hx.onReset(), false, "a single-account logout keeps stock behaviour");
  assert.deepEqual(store.accounts.accounts, [], "the logged-out only account is removed from the store");
  countsTrackings = true;
  const twoAccounts = (limitA, limitB) => {
    store.accounts = { primaryId: "a", allocation: "auto", accounts: [
      { id: "a", username: "alice", token: token("a"), state: "ok", limit: limitA, tracked: 0 },
      { id: "b", username: "bob", token: token("b"), state: "ok", limit: limitB, tracked: 0 },
    ] };
    store.owners = {};
    primary.storageService.settings = { token: token("a"), accountType: 2, username: "alice", pushToken: "fcm" };
    primary.connectedAs = "a";
    hx.applyPending();
    bridgeCalls.length = 0;
  };
  const batches = [];
  const accepts = id => m => {
    batches.push([id, m.trackingRequest.asinList.join(), m.trackingRequest.ttl]);
    return Promise.resolve({ status: 200, trackings: m.trackingRequest.asinList.map(asin => ({ asin })) });
  };
  const fails = data => () => Promise.reject(new WebSocketRejectReason(data));
  const limitReached = { status: 200, error: { type: "maxTrackingReached" } };
  const importing = (a, b) => {
    batches.length = 0;
    replies.set("a:track:listImport", a);
    replies.set("b:track:listImport", b);
    return primary.request(message("track", "listImport", { trackingRequest: { asinList: ["P1", "P2", "P3", "P4", "P5"], ttl: 7 } }));
  };
  const asinsOf = reply => reply.trackings.map(tracking => tracking.asin).join();

  twoAccounts(2, 200);
  let imported = await importing(accepts("a"), accepts("b"));
  assert.deepEqual(batches, [["a", "P1,P2", 7], ["b", "P3,P4,P5", 7]], "an import is split by the free space of each account");
  assert.equal(asinsOf(imported), "P1,P2,P3,P4,P5");
  assert.equal(imported.hxRefused, "");
  assert.deepEqual(calls("applyImport"), [{ accountId: "a", asins: ["P1", "P2"] }, { accountId: "b", asins: ["P3", "P4", "P5"] }], "each batch is recorded in one call");

  twoAccounts(200, 200);
  imported = await importing(fails(limitReached), accepts("b"));
  assert.deepEqual(batches, [["b", "P1,P2,P3,P4,P5", 7]], "a full account hands the import to the next one");
  assert.equal(imported.hxRefused, "");

  const rejectsWith = (id, error, fitting) => m => {
    batches.push([id, m.trackingRequest.asinList.join(), m.trackingRequest.ttl]);
    return Promise.reject(new WebSocketRejectReason({ status: 200, error, trackings: fitting.map(asin => ({ asin })) }));
  };
  const ownership = () => calls("applyImport").flatMap(j => j.asins.map(asin => j.accountId + ":" + asin));

  twoAccounts(200, 200);
  imported = await importing(rejectsWith("a", limitReached.error, ["P1", "P2"]), accepts("b"));
  assert.deepEqual(batches, [["a", "P1,P2,P3,P4,P5", 7], ["b", "P3,P4,P5", 7]], "products already added are not sent again");
  assert.deepEqual(ownership(), ["a:P1", "a:P2", "b:P3", "b:P4", "b:P5"], "a partly filled account keeps what fitted");
  assert.equal(asinsOf(imported), "P1,P2,P3,P4,P5");
  assert.equal(imported.hxRefused, "");

  twoAccounts(3, 200);
  let rejected = false;
  const unknownOnce = m => {
    if (rejected) return accepts("a")(m);
    rejected = true;
    return rejectsWith("a", { type: "productNotKnown", details: "P2" }, ["P1", "P3"])(m);
  };
  imported = await importing(unknownOnce, accepts("b"));
  assert.deepEqual(batches, [["a", "P1,P2,P3", 7], ["a", "P4", 7], ["b", "P5", 7]], "an unknown product does not stop the import");
  assert.deepEqual(ownership(), ["a:P1", "a:P3", "a:P4", "b:P5"]);
  assert.equal(imported.hxRefused, "");

  twoAccounts(200, 200);
  imported = await importing(fails(limitReached), fails(limitReached));
  assert.equal(imported.hxRefused, "full");
  assert.equal(asinsOf(imported), "");

  twoAccounts(2, 200);
  imported = await importing(accepts("a"), fails({ status: 429 }));
  assert.equal(imported.hxRefused, "busy");
  assert.equal(asinsOf(imported), "P1,P2", "a busy account keeps what was added before it");

  twoAccounts(2, 200);
  imported = await importing(accepts("a"), fails({ status: 429, trackings: [{ asin: "P3" }] }));
  assert.equal(imported.hxRefused, "busy");
  assert.equal(asinsOf(imported), "P1,P2,P3", "products confirmed by an account that turns busy are kept");
  assert.deepEqual(ownership(), ["a:P1", "a:P2", "b:P3"]);

  twoAccounts(2, 0);
  noSpaceRefusal = "busy";
  imported = await importing(accepts("a"), accepts("b"));
  noSpaceRefusal = "full";
  assert.equal(imported.hxRefused, "busy", "the reason comes from the account store");

  twoAccounts(2, 200);
  imported = await importing(accepts("a"), fails({ status: 500, trackings: [{ asin: "B0SECRET01" }] }));
  assert.equal(imported.hxRefused, "failed");
  assert.equal(asinsOf(imported), "P1,P2,B0SECRET01");

  twoAccounts(2, 200);
  imported = await importing(accepts("a"), rejectsWith("b", { type: "other" }, ["P3"]));
  assert.equal(imported.hxRefused, "failed");
  assert.equal(asinsOf(imported), "P1,P2,P3", "products confirmed next to an error are kept");

  twoAccounts(2, 200);
  imported = await importing(accepts("a"), fails({ status: 401 }));
  assert.equal(imported.hxRefused, "signedOut");
  assert.equal(asinsOf(imported), "P1,P2");

  twoAccounts(200, 200);
  await assert.rejects(importing(fails({ status: 500 }), accepts("b")), e => e.data.status === 500);
  assert.deepEqual(batches, []);

  const overviewOf = (count, ...asins) => () => Promise.resolve({ status: 200, trackingCount: count, trackings: asins.map(asin => ({ asin })) });
  const overviewWith = async (a, b) => {
    replies.set("a:user/trackingoverview:get", a);
    replies.set("b:user/trackingoverview:get", b);
    return primary.request(message("user/trackingoverview", "get"));
  };
  twoAccounts(200, 200);
  store.owners = { S1: ["a", "b"], S2: ["a"] };
  hx.applyPending();
  const complete = await overviewWith(overviewOf(1, "A"), overviewOf(0));
  assert.equal(complete.hxRefused, "");
  assert.deepEqual(complete.hxShared, ["S1"]);
  const deleted = [];
  replies.set("a:track:deleteTracking", m => { deleted.push([m.asinBatch, "hxOverviewRevision" in m]); return Promise.resolve({ status: 200 }); });
  const removing = hxOverviewRevision => primary.request(message("track", "deleteTracking", { asinBatch: ["S2"], hxOverviewRevision }));
  await removing(complete.hxOverviewRevision);
  assert.deepEqual(deleted, [[["S2"], false]], "the revision is not sent to Keepa");
  await assert.rejects(removing(complete.hxOverviewRevision));
  assert.equal(deleted.length, 1, "a removal checked against older owners is refused");
  const checked = await overviewWith(overviewOf(1, "A"), overviewOf(0));
  await overviewWith(overviewOf(1, "A"), overviewOf(1, "S2"));
  await assert.rejects(removing(checked.hxOverviewRevision));
  assert.equal(deleted.length, 1, "a removal checked before a newer overview is refused");
  assert.equal((await overviewWith(overviewOf(1, "A"), overviewOf(2, "B"))).hxRefused, "failed", "one account with a partial overview");
  assert.equal((await overviewWith(overviewOf(1, "A"), fails({ status: 500 }))).hxRefused, "failed", "one account without an overview");
  assert.equal((await overviewWith(overviewOf(1, "A"), fails({ status: 429 }))).hxRefused, "busy");
  twoAccounts(200, 200);
  assert.equal((await overviewWith(overviewOf(1, "A"), fails({ status: 401 }))).hxRefused, "signedOut");
  assert.doesNotMatch(logged.join("\n"), /B0SECRET|P[1-5]\b/, "no product code is logged");
  twoAccounts(200, 200);
  const overviews = () => overviewWith(overviewOf(0), overviewOf(0));
  await overviews();
  const follower = sockets.filter(socket => socket.hxAccountId === "b" && !socket.destroyed).at(-1);
  const resumedAfter = async (primaryForeground, secondaryForeground) => {
    primary.isAppInForeground = primaryForeground;
    follower.isAppInForeground = secondaryForeground;
    follower.resumed = 0;
    await overviews();
    return follower.resumed;
  };
  assert.equal(await resumedAfter(true, false), 1, "a secondary socket follows the foreground primary");
  assert.equal(await resumedAfter(true, true), 0);
  assert.equal(await resumedAfter(false, false), 0, "a background primary resumes no other socket");
  await resumedAfter(true, true);
  primary.handleAppSuspend();
  assert.equal(primary.isAppInForeground, false);
  assert.equal(follower.isAppInForeground, false, "suspending the primary suspends the other sockets");
  console.log("accounts.js harness passed");
})().catch(error => { process.stdout.write(String(error.stack || error) + "\n"); process.exit(1); });
