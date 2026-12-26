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
const fs = require("node:fs");

const runtime = fs.readFileSync(process.argv[2], "utf8");
const bridgeCalls = [];
const sent = [];
const errors = [];
let answerRequest = () => Promise.resolve({ status: 200 });
let receiver = null;

console.error = (text) => errors.push(text);
globalThis.java = { lang: { String: { class: "String" }, Class: { forName: (name) => ({ getMethod: (method) => ({
  invoke: (_, values) => {
    bridgeCalls.push([name, method, values]);
    if (method === "connect") receiver = values[0];
  },
}) }) } } };
globalThis.android = {
  content: { Context: { class: "Context" } },
  webkit: { ValueCallback: Object.assign(function (implementation) { return implementation; }, { class: "ValueCallback" }) },
};
globalThis.com = { tns: { NativeScriptApplication: { getInstance: () => "application" } } };
new Function(runtime)();
const wishlist = globalThis.hxKeepaWishlist;

const thenable = (promise) => ({ then: (resolve, reject) => promise.then(resolve, reject) });
class WebSocketMessage { constructor(path, type) { Object.assign(this, { path, type }); } }
const settings = { accountType: 2, domain: 4, trackingTtl: 99 };
const updates = [];
const navigations = [];
let resumes = 0;
let suspends = 0;
const events = [];
const network = {
  isAppInForeground: true,
  handleAppResume() { resumes++; events.push("resume"); this.isAppInForeground = true; },
  handleAppSuspend() { suspends++; this.isAppInForeground = false; },
  request(message) { sent.push(message); events.push("send"); return thenable(answerRequest(message)); },
  storageService: { getSettings: () => ({ ...settings }), updateSetting: (key, value) => updates.push([key, value]) },
  navigationService: { goToHomeTab: (...args) => { navigations.push(args); return true; } },
};
const modules = { "./src/app/services/network/web-socket-message.ts": { t: WebSocketMessage } };
const flush = () => new Promise((resolve) => setImmediate(resolve));

let lastId = 0;
async function perform(operation, fields) {
  const id = String(++lastId);
  receiver.onReceiveValue(JSON.stringify({ ...fields, id, operation }));
  await flush();
  const answers = bridgeCalls.filter(([, method, values]) => method === "answer" && values[0] === id);
  assert.equal(answers.length, 1, operation + " is answered once");
  return JSON.parse(answers[0][2][1]);
}
const replyWith = (reply) => { answerRequest = () => Promise.resolve(reply); };
const rejectWith = (data) => { answerRequest = () => Promise.reject({ data }); };
const trackings = (...entries) => entries.map(([asin, createDate]) => ({ asin, createDate }));

const autoSyncs = () => bridgeCalls.filter(([, method]) => method === "autoSync");

async function connection() {
  wishlist.attach({ hxSecondary: true }, (path) => modules[path]);
  await flush();
  assert.equal(receiver, null, "a secondary account socket never connects the sync");
  assert.equal(autoSyncs().length, 0, "nor does it start a sync");
  wishlist.attach(network, (path) => modules[path]);
  await flush();
  assert.ok(receiver);
  assert.equal(bridgeCalls[0][0], "app.hxreborn.extension.keepa.wishlist.WishlistBridge");
  assert.deepEqual(autoSyncs().map(([, , values]) => values), [["application"]], "a signed-in start asks for the weekly sync");
}

async function automatic() {
  bridgeCalls.length = 0;
  wishlist.resumed({ storageService: network.storageService });
  assert.equal(autoSyncs().length, 0, "a resume of a secondary socket is ignored");
  wishlist.resumed(network);
  assert.equal(autoSyncs().length, 1, "a return to the front asks again");
  settings.accountType = 0;
  wishlist.resumed(network);
  assert.equal(autoSyncs().length, 1, "nothing is asked while signed out");
  settings.accountType = 2;

  errors.length = 0;
  const { getInstance } = com.tns.NativeScriptApplication;
  com.tns.NativeScriptApplication.getInstance = () => { throw new Error("no application"); };
  assert.doesNotThrow(() => wishlist.resumed(network), "Keepa's resume handler is never broken");
  com.tns.NativeScriptApplication.getInstance = getInstance;
  assert.equal(errors.length, 1);
}

async function overview() {
  replyWith({ status: 200, trackingCount: 2, maxTrackingAllowed: 500, trackings: trackings(["A", 1], ["B", 2]) });
  assert.deepEqual(await perform("overview"), { count: 2, limit: 500, tracked: { A: 1, B: 2 } });
  assert.equal(sent.at(-1).path, "user/trackingoverview");
  assert.equal(sent.at(-1).perPage, 5000);
  assert.equal(sent.at(-1).startIndex, -1);

  replyWith({ status: 200, version: 3, lastUpdate: 0 });
  assert.deepEqual(await perform("overview"), { count: 0, limit: 5000, tracked: {} }, "an account with nothing tracked");

  replyWith({ status: 200, trackingCount: 2, maxTrackingAllowed: 500, trackings: trackings(["A", 1]), hxRefused: "", hxShared: ["A"] });
  assert.deepEqual(await perform("overview"), { count: 2, limit: 500, tracked: { A: 0 } }, "a shared product has no create date");

  for (const refused of ["busy", "signedOut", "failed"]) {
    replyWith({ status: 200, trackingCount: 1, maxTrackingAllowed: 500, trackings: trackings(["A", 1]), hxRefused: refused });
    assert.deepEqual(await perform("overview"), { refused }, "the refusal of Multiple accounts is passed on");
  }

  const incomplete = [
    { status: 500 },
    { version: 3 },
    { status: 200, trackingCount: 1, maxTrackingAllowed: 500 },
    { status: 200, trackingCount: 2, maxTrackingAllowed: 500, trackings: trackings(["A", 1]) },
    { status: 200, trackingCount: 0, trackings: [] },
    { status: 200, maxTrackingAllowed: 500, trackings: [] },
  ];
  for (const reply of incomplete) {
    replyWith(reply);
    assert.deepEqual(await perform("overview"), { refused: "failed" }, JSON.stringify(reply));
  }

  for (const [status, refused] of [[429, "busy"], [401, "signedOut"], [500, "failed"]]) {
    rejectWith({ status });
    assert.deepEqual(await perform("overview"), { refused });
  }
}

async function session() {
  settings.accountType = 0;
  const before = sent.length;
  for (const operation of ["overview", "importProducts", "removeProducts"])
    assert.deepEqual(await perform(operation, { asins: ["A"] }), { refused: "signedOut" });
  assert.equal(sent.length, before, "nothing is sent while signed out");
  assert.deepEqual(await perform("openBrowse", { domain: 3, path: "" }), {});
  settings.accountType = 2;

}

async function foreground() {
  replyWith({ status: 200, version: 3 });
  for (const operation of ["overview", "importProducts", "removeProducts"]) {
    network.isAppInForeground = false;
    resumes = 0;
    events.length = 0;
    await perform(operation, { asins: ["A"] });
    await perform(operation, { asins: ["A"] });
    assert.deepEqual(events, ["resume", "send", "send"], operation + " resumes a background socket once, before sending");
  }

  network.isAppInForeground = false;
  resumes = 0;
  await perform("openBrowse", { domain: 3, path: "" });
  assert.deepEqual(await perform("suspend"), {});
  assert.equal(resumes, 0, "browsing and suspending leave the socket suspended");

  settings.accountType = 0;
  suspends = 0;
  assert.deepEqual(await perform("suspend"), {}, "suspend also works signed out");
  assert.equal(suspends, 1);
  settings.accountType = 2;
  network.isAppInForeground = true;
}

async function droppedSocket() {
  rejectWith(null);
  for (const operation of ["overview", "importProducts", "removeProducts"])
    assert.deepEqual(await perform(operation, { asins: ["A"] }), { refused: "failed" }, operation + " without reply data");

  const { goToHomeTab } = network.navigationService;
  const { handleAppSuspend } = network;
  network.navigationService.goToHomeTab = () => Promise.reject({ data: null });
  network.handleAppSuspend = () => { throw { data: null }; };
  assert.deepEqual(await perform("openBrowse", { domain: 3, path: "" }), { refused: "failed" });
  assert.deepEqual(await perform("suspend"), { refused: "failed" });
  network.navigationService.goToHomeTab = goToHomeTab;
  network.handleAppSuspend = handleAppSuspend;
}

async function importing() {
  replyWith({ status: 200, trackings: trackings(["A", 11]) });
  updates.length = 0;
  const trackedList = {};
  wishlist.watchTrackedList(trackedList);
  assert.deepEqual(await perform("importProducts", { asins: ["A", "B"], domain: 3, percent: 15 }), { refused: "", tracked: { A: 11 } });
  const message = sent.at(-1);
  assert.equal(message.path, "track");
  assert.equal(message.type, "listImport");
  const request = message.trackingRequest;
  assert.deepEqual(request.asinList, ["A", "B"]);
  assert.deepEqual(request.desiredPrices, [{ domain: 3, csvType: 1, isDrop: true, thresholdValue: null, minDeltaPercentage: -15 }]);
  assert.equal(request.mainDomainId, 3);
  assert.equal(request.overwriteExistingTrackings, false, "an existing price watch is never overwritten");
  assert.equal(request.ttl, 99);
  assert.deepEqual(JSON.parse(request.metaData), { memo: "", tags: ["amazon-wishlist"] });
  assert.deepEqual(updates, [["hasTrackings", true]]);
  assert.equal(trackedList._reloadWhenShown, true);

  replyWith({ status: 200, error: { type: "maxTrackingReached" }, trackings: trackings(["A", 11]), trackingCount: 500, maxTrackingAllowed: 500 });
  assert.deepEqual(await perform("importProducts", { asins: ["A", "B"] }), { refused: "full", tracked: { A: 11 } });

  replyWith({ status: 200, hxRefused: "busy", trackings: trackings(["A", 11]), trackingCount: 3, maxTrackingAllowed: 500 });
  assert.deepEqual(await perform("importProducts", { asins: ["A", "B"] }), { refused: "busy", tracked: { A: 11 } });

  rejectWith({ status: 429 });
  assert.deepEqual(await perform("importProducts", { asins: ["A"] }), { refused: "busy" });
  rejectWith({ status: 429, trackings: trackings(["A", 11]) });
  assert.deepEqual(await perform("importProducts", { asins: ["A", "B"] }), { refused: "busy", tracked: { A: 11 } },
    "products confirmed next to a busy reply are kept");
  const asins = Array.from({ length: 20 }, (_, index) => "P" + index);
  const fitting = trackings(...asins.slice(1).map((asin, index) => [asin, index + 1]));
  const dates = Object.fromEntries(fitting.map((tracking) => [tracking.asin, tracking.createDate]));
  rejectWith({ status: 200, error: { type: "productNotKnown", details: "P0" }, trackings: fitting, trackingCount: 30, maxTrackingAllowed: 500 });
  assert.deepEqual(await perform("importProducts", { asins }), { refused: "", tracked: dates },
    "a batch with an unknown product keeps the others");
  rejectWith({ status: 200, error: { type: "maxTrackingReached" }, trackings: trackings(["A", 11]), trackingCount: 500, maxTrackingAllowed: 500 });
  assert.deepEqual(await perform("importProducts", { asins: ["A", "B"] }), { refused: "full", tracked: { A: 11 } },
    "a batch over the limit keeps what fitted");
}

async function logging() {
  errors.length = 0;
  const data = { status: 500, error: { type: "other", details: "B0SECRET01" }, trackings: trackings(["B0SECRET02", 1]) };
  for (const operation of ["overview", "importProducts", "removeProducts"]) {
    rejectWith(operation === "importProducts" ? { status: 500, trackings: data.trackings } : data);
    await perform(operation, { asins: ["B0SECRET03"] });
  }
  assert.equal(errors.length, 3);
  assert.doesNotMatch(errors.join("\n"), /B0SECRET/, "no product code is logged");
  assert.match(errors[0], /500.*other/);
}

async function removing() {
  replyWith({ status: 200 });
  const trackedList = {};
  wishlist.watchTrackedList(trackedList);
  assert.deepEqual(await perform("removeProducts", { asins: ["A", "B"] }), {});
  assert.equal(sent.at(-1).type, "deleteTracking");
  assert.deepEqual(sent.at(-1).asinBatch, ["A", "B"]);

  replyWith({ status: 200, trackings: trackings(["A", 11]), trackingCount: 1, maxTrackingAllowed: 200, hxOverviewRevision: 7 });
  await perform("overview");
  replyWith({ status: 200 });
  await perform("removeProducts", { asins: ["A"] });
  assert.equal(sent.at(-1).hxOverviewRevision, 7, "a removal names the overview it was checked against");
  assert.equal(trackedList._reloadWhenShown, true);

  rejectWith({ status: 500 });
  assert.deepEqual(await perform("removeProducts", { asins: ["A"] }), { refused: "failed" });

  rejectWith({ status: 200, error: { type: "productNotKnown" } });
  assert.deepEqual(await perform("removeProducts", { asins: ["A"] }), { refused: "failed" },
    "a removal Keepa turned down is not a success");
}

async function browsing() {
  navigations.length = 0;
  wishlist.takeBrowsePath();
  await perform("openBrowse", { domain: 3, path: "/hz/wishlist/ls" });
  assert.deepEqual(navigations.at(-1), ["browse", "browse", { queryParams: { uid: "3-" } }]);
  assert.equal(wishlist.takeBrowsePath(), "/hz/wishlist/ls");
  assert.equal(wishlist.takeBrowsePath(), "", "the path is used once");
  await perform("openBrowse", { domain: 0, path: "/hz/wishlist/ls" });
  assert.deepEqual(navigations.at(-1)[2], { queryParams: { uid: "4-" } }, "no list yet opens the app's own Amazon site");
}

function listPages() {
  for (const address of [
    "https://www.amazon.com/hz/wishlist/ls",
    "https://www.amazon.co.uk/hz/wishlist/ls/ABCDEFGH12?ref_=x",
    "https://www.amazon.de/-/en/hz/wishlist/ls/ABCDEFGH12",
    "https://www.amazon.com/gp/registry/wishlist/ABCDEFGH12/",
    "https://www.amazon.com.au/hz/wishlist/ls",
    "https://www.amazon.co.jp/hz/wishlist/ls",
    "https://www.amazon.com.br/hz/wishlist/ls",
    "https://www.amazon.com.mx/hz/wishlist/ls",
    "https://www.amazon.de/hz/wishlist/ls",
  ]) assert.equal(wishlist.isListPage(address), true, address);
  for (const address of [
    undefined,
    "",
    "https://www.amazon.com/",
    "https://www.amazon.com/dp/B000000001",
    "https://www.amazon.com/hz/wishlist/lsx",
    "https://www.amazon.com/ap/signin?openid.return_to=https://www.amazon.com/hz/wishlist/ls",
    "http://www.amazon.com/hz/wishlist/ls",
    "https://www.ebay.com/hz/wishlist/ls",
    "https://www.amazon.com.evil.example/hz/wishlist/ls",
    "https://evil.example/https://www.amazon.com/hz/wishlist/ls",
    "https://www.amazon.com@evil.example/hz/wishlist/ls",
  ]) assert.equal(wishlist.isListPage(address), false, String(address));
}

async function selecting() {
  const select = async (address, elements) => {
    bridgeCalls.length = 0;
    const document = { querySelector: (selector) => (selector === "input#listId" ? elements.input : elements.title) || null };
    wishlist.selectList({
      webViewCurrentUrl: address,
      browseWebView: () => ({ nativeElement: { executeJavaScript: (script) =>
        Promise.resolve(new Function("document", "return " + script)(document)) } }),
    });
    await flush();
    const [, method, values] = bridgeCalls[0];
    assert.equal(method, "select");
    assert.equal(values[0], "application");
    return JSON.parse(values[1]);
  };
  const page = "https://www.amazon.de/hz/wishlist/ls/FROMADDRESS1";
  assert.deepEqual(await select(page, { title: { id: "listTitle_FROMTITLE1", textContent: " Gifts " } }),
    { address: page, name: "Gifts", id: "FROMTITLE1" });
  assert.deepEqual(await select(page, { title: { id: "profile-list-name", textContent: "Gifts" }, input: { value: "FROMINPUT1" } }),
    { address: page, name: "Gifts", id: "FROMINPUT1" });
  assert.equal((await select(page, { title: { id: "profile-list-name", textContent: "Gifts" } })).id, "");
  assert.deepEqual(await select("https://www.amazon.de/hz/wishlist/ls", {}), { address: "https://www.amazon.de/hz/wishlist/ls" });
}

(async () => {
  await connection();
  await automatic();
  await overview();
  await session();
  await foreground();
  await droppedSocket();
  await importing();
  await removing();
  await logging();
  await browsing();
  listPages();
  await selecting();
  process.stdout.write("wishlist.js harness passed\n");
})().catch((error) => { process.stdout.write(String(error.stack || error) + "\n"); process.exit(1); });
