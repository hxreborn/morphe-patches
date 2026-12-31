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
const fs = require('fs');
const assert = require('assert');
const { test, mock } = require('node:test');
const script = ['built-chart', 'plan-limits'].map(name => fs.readFileSync(__dirname + `/../../main/js/tradingview-${name}-webview.js`, 'utf8')).join('');

const LIVE = 'widgetdata.tradingview.com';
const REPLAY = 'history-data.tradingview.com';
const PAGE = 'data.tradingview.com';
const LIVE_SYMBOL = '={"currency-id":"USD","symbol":"NZDUSD"}';
const REPLAY_SYMBOL = '={"replay":"rs_1","symbol":{"currency-id":"USD","symbol":"NZDUSD"}}';
const POINT = 1766440799;

const encode = (m, p) => {
  const body = JSON.stringify({ m, p });
  return `~m~${body.length}~m~${body}`;
};
const decode = data => data.split(/~m~\d+~m~/).filter(Boolean).map(body => JSON.parse(body));

const nativeParse = JSON.parse;

function loadScript() {
  class NativeWebSocket extends EventTarget {
    constructor(url) {
      super();
      this.url = url;
      this.sent = [];
      window.onSocket?.(this);
    }
    close() {
      this.closed = true;
      setTimeout(() => this.dispatchEvent(new Event('close')), 0);
    }
    get onmessage() { return this.handler; }
    set onmessage(handler) { this.handler = handler; }
    send(data) { this.sent.push(...decode(data)); }
  }
  global.window = { WebSocket: NativeWebSocket, user: {} };
  JSON.parse = nativeParse;
  (0, eval)(script);
  return window;
}

function openChart(host = REPLAY) {
  const socket = new (loadScript().WebSocket)('wss://' + host + '/socket.io/websocket');
  const received = [];
  socket.onmessage = event => received.push(...decode(event.data));
  return {
    socket,
    received,
    send: (m, ...p) => socket.send(encode(m, p)),
    receive: (m, ...p) => socket.handler({ data: encode(m, p) }),
    sent: (...methods) => socket.sent.filter(message => methods.includes(message.m)),
  };
}

function openReplayBeforeStartPoint() {
  const chart = openChart();
  chart.send('chart_create_session', 'cs_1', '');
  chart.send('replay_create_session', 'rs_1');
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('replay_add_series', 'rs_1', 'add', LIVE_SYMBOL, '60');
  chart.send('create_series', 'cs_1', 's1', 't1', 'sym_1', '60', 300, '');
  assert.deepStrictEqual(chart.sent('create_series'), [], 'series waits for the start point');
  return chart;
}

const REALTIME_UPDATES = { m: 'set_data_quality', p: ['high'] };

withTimers('live chart hosts send updates in real time after every connect', () => {
  const page = loadScript();
  page.WEBSOCKET_HOST = PAGE;
  for (const host of [LIVE, LIVE, PAGE]) {
    const socket = new page.WebSocket('wss://' + host + '/socket.io/websocket');
    assert.deepStrictEqual(socket.sent, [], host + ': nothing is sent before the socket opens');
    socket.dispatchEvent(new Event('open'));
    assert.deepStrictEqual(socket.sent, [REALTIME_UPDATES], host);
  }
});

test('other hosts keep their own update pace', () => {
  const page = loadScript();
  for (const host of [REPLAY, 'prodata.tradingview.com']) {
    const socket = new page.WebSocket('wss://' + host + '/socket.io/websocket');
    socket.dispatchEvent(new Event('open'));
    assert.deepStrictEqual(socket.sent, [], host);
  }
});

function openLiveChart(refreshMs) {
  const chart = openChart(LIVE);
  window.hxChartRefreshMs = refreshMs;
  chart.receive('series_completed', 'cs_1', 's1', 'streaming', 't1');
  mock.timers.tick(1000);
  chart.received.length = 0;
  chart.tick = close => chart.receive('du', 'cs_1', { s1: { s: [{ i: 9, v: [60, 1, 1, 1, close, close * 10] }], t: 't1' } });
  chart.closes = () => chart.received.filter(message => message.m === 'du').map(message => message.p[1].s1.s[0].v[4]);
  return chart;
}

withTimers('without a chosen speed every update passes at once', () => {
  const chart = openLiveChart(0);
  chart.tick(1);
  chart.tick(2);
  assert.deepStrictEqual(chart.closes(), [1, 2]);
});

withTimers('a slower speed releases all updates together, the last one last', () => {
  const chart = openLiveChart(5000);
  let deliveries = 0;
  const deliver = chart.socket.onmessage;
  chart.socket.onmessage = event => { deliveries++; deliver(event); };
  for (let elapsed = 500; elapsed <= 9500; elapsed += 100) {
    mock.timers.tick(100);
    if (elapsed % 1000 === 0) chart.tick(elapsed / 1000);
  }
  assert.deepStrictEqual(chart.closes(), [1, 2, 3, 4, 5, 6, 7, 8, 9]);
  assert.strictEqual(deliveries, 2);
});

withTimers('held updates arrive without another message', () => {
  const chart = openLiveChart(5000);
  chart.tick(1);
  mock.timers.tick(3999);
  assert.deepStrictEqual(chart.closes(), []);
  mock.timers.tick(1);
  assert.deepStrictEqual(chart.closes(), [1]);
});

withTimers('a new bar closes the last one on time', () => {
  const chart = openLiveChart(10000);
  chart.tick(1);
  chart.receive('timescale_update', 'cs_1', { s1: { s: [{ i: 10, v: [120, 2, 2, 2, 2, 5] }] } }, { index: 10, changes: [120] });
  assert.deepStrictEqual(chart.received.map(message => message.m), ['du', 'timescale_update']);
});

withTimers('indicator values that follow a new bar do not wait', () => {
  const chart = openLiveChart(10000);
  chart.receive('timescale_update', 'cs_1', { s1: { s: [{ i: 10, v: [120, 2, 2, 2, 2, 5] }] } }, { index: 10, changes: [120] });
  mock.timers.tick(100);
  chart.receive('du', 'cs_1', { st1: { st: [{ i: 10, v: [120, 2] }], t: 'st1' } });
  assert.deepStrictEqual(chart.received.map(message => message.m), ['timescale_update', 'du']);
  mock.timers.tick(1000);
  chart.tick(3);
  assert.deepStrictEqual(chart.received.length, 2, 'the next price update waits again');
});

withTimers('quotes, heartbeats and drawings do not wait', () => {
  const chart = openLiveChart(10000);
  const passed = [];
  chart.socket.onmessage = event => passed.push(event.data);
  chart.tick(1);
  chart.receive('qsd', 'qs_1', { n: 'NZDUSD', s: 'ok', v: { lp: 1 } });
  chart.socket.handler({ data: '~m~4~m~~h~7' });
  assert.deepStrictEqual(passed, [encode('qsd', ['qs_1', { n: 'NZDUSD', s: 'ok', v: { lp: 1 } }]), '~m~4~m~~h~7']);
  chart.receive('du', 'cs_1', { pointset_1: DRAWING });
  assert.deepStrictEqual(decode(passed[2]).map(message => Object.keys(message.p[1])), [['s1'], ['pointset_1']]);
});

withTimers('returning to the fastest speed releases held updates', () => {
  const chart = openLiveChart(10000);
  chart.tick(1);
  window.hxChartRefreshMs = 0;
  chart.tick(2);
  assert.deepStrictEqual(chart.closes(), [1, 2]);
});

withTimers('a closed connection drops its held updates', () => {
  const chart = openLiveChart(5000);
  chart.tick(1);
  chart.socket.dispatchEvent(new Event('close'));
  mock.timers.tick(5000);
  assert.deepStrictEqual(chart.closes(), []);
});

withTimers('replay keeps its own pace', () => {
  const chart = openReplayBeforeStartPoint();
  window.hxChartRefreshMs = 10000;
  chart.receive('du', 'cs_2', { s1: { s: [{ i: 9, v: [60, 1, 1, 1, 7, 1] }] } });
  assert.deepStrictEqual(chart.received.filter(message => message.m === 'du').length, 1);
});

const localRange = (point, seconds) => `r,${point - seconds * 1500}:${point}`;

function withTimers(name, body) {
  test(name, async () => {
    mock.timers.enable({ apis: ['setTimeout', 'setInterval', 'Date'] });
    try {
      await body();
    } finally {
      mock.timers.reset();
    }
  });
}

withTimers('start point set by the page releases the series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('create_series').map(message => message.p),
    [['cs_1', 's1', 't1', 'hx_sym_1', '60', 300, localRange(POINT, 3600)]]);
});

withTimers('start point sent by the server releases the series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.receive('replay_point', 'rs_1', POINT);
  assert.deepStrictEqual(chart.sent('create_series').map(message => message.p),
    [['cs_1', 's1', 't1', 'hx_sym_1', '60', 300, localRange(POINT, 3600)]]);
  assert.deepStrictEqual(chart.received.filter(message => message.m === 'replay_point').length, 1, 'page still gets the point');
});

const hoursFromPoint = hours => hours.map(hour => POINT + 1 + hour * 3600);

function receiveCandles(chart, times) {
  chart.receive('timescale_update', 'cs_1', { s1: { s: times.map((time, i) => ({ i, v: [time, 1, 1, 1, 1] })), t: 't1' } },
    { index: 0, zoffset: 0, changes: times, marks: [], index_diff: [] });
}

function openReplayWithDrawing() {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  mock.timers.tick(10);
  receiveCandles(chart, hoursFromPoint([-3, -2, -1, 0]));
  chart.receive('du', 'cs_1', { pointset_1: DRAWING });
  return chart;
}

const DRAWING = { plots: [{ index: 0, value: [0, 1] }, { index: 1, value: [5, 2] }], t: 'turnaround' };

function finishSeries(chart) {
  chart.receive('series_completed', 'cs_1', 's1', 'streaming', 't1');
  mock.timers.tick(10);
  const cleared = chart.received.findIndex(message => message.m === 'timescale_update' && !message.p[2].changes.length);
  assert.notStrictEqual(cleared, -1, 'chart is cleared before the cut candles');
  return chart.received.slice(cleared + 1);
}

const drawingsIn = messages => messages.filter(message => message.m === 'du').map(message => message.p[1]);

withTimers('drawings keep their points after a jump, also past the last candle', () => {
  const afterClear = finishSeries(openReplayWithDrawing());
  assert.deepStrictEqual(drawingsIn(afterClear), [{ pointset_1: DRAWING }]);
  assert.deepStrictEqual(afterClear.map(message => message.m), ['timescale_update', 'du', 'series_completed']);
});

withTimers('drawings keep their points when the same start point is chosen again', () => {
  const chart = openReplayWithDrawing();
  finishSeries(chart);
  chart.received.length = 0;
  chart.send('replay_reset', 'rs_1', 'again', POINT);
  mock.timers.tick(10);
  assert.deepStrictEqual(drawingsIn(chart.received), [{ pointset_1: DRAWING }]);
});

withTimers('a jump skips deleted drawings', () => {
  const chart = openReplayWithDrawing();
  chart.send('remove_pointset', 'cs_1', 'pointset_1');
  assert.deepStrictEqual(drawingsIn(finishSeries(chart)), [{}]);
});

withTimers('resolution switch before the start point still creates the series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '15', '');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series'),
    [{ m: 'create_series', p: ['cs_1', 's1', 't2', 'hx_sym_1', '15', 300, localRange(POINT, 900)] }]);
});

withTimers('switch to a daily chart before the start point creates the series on the server', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '1D', '');
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series'),
    [{ m: 'create_series', p: ['cs_1', 's1', 't2', 'sym_1', '1D', 300, ''] }]);
});

withTimers('leaving Replay before the start point creates the live series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('resolve_symbol', 'cs_1', 'sym_2', LIVE_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_2', '60', '');
  chart.send('replay_delete_session', 'rs_1');
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series'),
    [{ m: 'create_series', p: ['cs_1', 's1', 't2', 'sym_2', '60', 300, ''] }]);
  mock.timers.tick(60000);
  assert.strictEqual(chart.sent('create_series', 'modify_series').length, 1, 'no second request later');
});

withTimers('series modified before the start point is sent as modify_series', () => {
  const chart = openChart();
  chart.send('create_series', 'cs_1', 's1', 't1', 'sym_0', '60', 300, '');
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '60', '');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('modify_series').map(message => message.p),
    [['cs_1', 's1', 't2', 'hx_sym_1', '60', localRange(POINT, 3600)]]);
});

withTimers('missing start point loads the live series and a late one starts replay', () => {
  const chart = openReplayBeforeStartPoint();
  mock.timers.tick(10000);
  assert.deepStrictEqual(chart.sent('resolve_symbol').map(message => message.p[1]), ['sym_1', 'hx_sym_1']);
  assert.deepStrictEqual(chart.sent('create_series').map(message => message.p), [['cs_1', 's1', 't1', 'hx_sym_1', '60', 300, '']]);
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('modify_series').map(message => message.p),
    [['cs_1', 's1', 't1', 'hx_sym_1', '60', localRange(POINT, 3600)]]);
});

withTimers('replay session deleted before the start point loads the live series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_delete_session', 'rs_1');
  chart.send('resolve_symbol', 'cs_1', 'sym_2', LIVE_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_2', '60', '');
  mock.timers.tick(10000);
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series').map(message => [message.m, message.p[3]]),
    [['create_series', 'hx_sym_1'], ['modify_series', 'sym_2']]);
});

withTimers('series removed before the start point is never requested', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('remove_series', 'cs_1', 's1');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  mock.timers.tick(60000);
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series', 'remove_series'), []);
});

const hoursAround = hoursFromPoint([-3, -2, -1, 0, 1, 2, 3]);

function receiveSeries(chart, times) {
  receiveCandles(chart, times);
  chart.receive('series_completed', 'cs_1', 's1', 'streaming', 't1');
  mock.timers.tick(10);
}

function playHourlyReplay() {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  receiveSeries(chart, hoursAround);
  chart.send('replay_start', 'rs_1', 'play', 1000);
  mock.timers.tick(1000);
  chart.received.length = 0;
  return chart;
}

const replayMessages = messages => messages.filter(message => message.m.startsWith('replay_')).map(({ m, p }) => [m, ...p.slice(1)]);

withTimers('a playing replay continues on the server after a switch to a daily chart', () => {
  const chart = playHourlyReplay();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '1D', '');
  mock.timers.tick(1000);
  assert.deepStrictEqual(replayMessages(chart.received), [], 'replay does not end between the charts');
  chart.send('replay_stop', 'rs_1', 'stop');
  chart.send('replay_add_series', 'rs_1', 'daily', LIVE_SYMBOL, '1D');
  chart.send('replay_start', 'rs_1', 'resume', 1000);
  mock.timers.tick(5000);
  assert.deepStrictEqual(replayMessages(chart.received), [['replay_ok', 'stop'], ['replay_point', POINT + 3600]]);
  assert.deepStrictEqual(replayMessages(chart.sent('replay_stop', 'replay_reset', 'replay_start')),
    [['replay_reset', 'hx_sync', POINT + 3600], ['replay_start', 'resume', 1000]]);
});

withTimers('a playing replay waits for the candles of the new resolution', () => {
  const chart = playHourlyReplay();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '15', '');
  mock.timers.tick(3000);
  assert.deepStrictEqual(replayMessages(chart.received), []);
  receiveSeries(chart, [2, 3, 4, 5, 6].map(quarters => POINT + 1 + quarters * 900));
  mock.timers.tick(1000);
  assert.deepStrictEqual(replayMessages(chart.received), [['replay_point', POINT + 3600 + 900]]);
});

withTimers('a switch to an hourly chart stops the replay that plays on the server', () => {
  const chart = openChart();
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('replay_add_series', 'rs_1', 'daily', LIVE_SYMBOL, '1D');
  chart.send('create_series', 'cs_1', 's1', 't1', 'sym_1', '1D', 300, '');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  chart.send('replay_start', 'rs_1', 'play', 1000);
  chart.send('replay_add_series', 'rs_1', 'hourly', LIVE_SYMBOL, '60');
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '60', '');
  chart.send('replay_stop', 'rs_1', 'stop');
  chart.send('replay_start', 'rs_1', 'resume', 1000);
  assert.deepStrictEqual(replayMessages(chart.sent('replay_stop', 'replay_start')),
    [['replay_start', 'play', 1000], ['replay_stop', 'hx_sync']]);
  chart.received.length = 0;
  chart.receive('replay_point', 'rs_1', POINT + 86400);
  chart.receive('replay_ok', 'rs_1', 'hx_sync');
  chart.receive('replay_error', 'rs_1', 'hx_sync', 'nothing_to_stop', []);
  receiveSeries(chart, hoursAround);
  mock.timers.tick(990);
  assert.deepStrictEqual(replayMessages(chart.received).filter(([method]) => method !== 'replay_ok' && method !== 'replay_resolutions'),
    [['replay_point', POINT], ['replay_point', POINT + 3600]]);
});

function requestDepth() {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_get_depth', 'rs_1', 'depth', LIVE_SYMBOL, '60');
  assert.strictEqual(chart.sent('replay_get_depth').length, 0, 'depth read from the chart history first');
  return chart;
}
const DEPTH_REQUEST = [{ m: 'replay_get_depth', p: ['rs_1', 'depth', LIVE_SYMBOL, '60'] }];

withTimers('first bar of the history answers the depth request once', () => {
  const chart = requestDepth();
  chart.receive('timescale_update', 'hx_depth_depth', {}, { index: 0, changes: [1735794000] });
  mock.timers.tick(60000);
  assert.deepStrictEqual(chart.received.filter(message => message.m === 'replay_depth').map(message => message.p),
    [['rs_1', 'depth', 1735794000 + 3600, 'limit']]);
  assert.deepStrictEqual(chart.sent('replay_get_depth'), []);
});

for (const [name, method, params] of [
  ['refused depth session', 'critical_error', ['hx_depth_depth', 'max sessions', '']],
  ['protocol error', 'protocol_error', ['wrong data']],
  ['silent server', null, []],
]) {
  withTimers(`${name} hands the depth request to the server`, () => {
    const chart = requestDepth();
    if (method) chart.receive(method, ...params);
    mock.timers.tick(10000);
    assert.deepStrictEqual(chart.sent('replay_get_depth'), DEPTH_REQUEST);
    assert.deepStrictEqual(chart.sent('chart_delete_session').map(message => message.p), [['hx_depth_depth']]);
  });
}

function openPage(reachable = {}) {
  const page = loadScript();
  const network = { live: true, replay: true, page: true, connectMs: 300, ...reachable };
  const hosts = { [LIVE]: 'live', [REPLAY]: 'replay', [PAGE]: 'page' };
  page.onSocket = socket => {
    const { host } = new URL(socket.url);
    const reachable = network[hosts[host]];
    const connectMs = (host === LIVE && network.liveConnectMs) || network.connectMs;
    if (reachable === 'silent') return;
    setTimeout(() => {
      if (!socket.closed) socket.dispatchEvent(new Event(reachable ? 'open' : 'close'));
    }, connectMs);
  };
  page.WEBSOCKET_HOST = PAGE;
  const reached = [];
  const connection = {
    _suggestedHost: LIVE,
    connected: network.live === true,
    socket: null,
    listeners: [],
    getHost() { return this._suggestedHost; },
    isConnected() { return this.connected; },
    on(event, listener) { if (event === 'disconnect') this.listeners.push(listener); },
    drop() {
      const { socket } = this;
      this.socket = null;
      if (this.connected) {
        this.connected = false;
        this.listeners.splice(0).forEach(listener => listener());
      }
      socket?.close();
    },
    disconnect() {
      clearTimeout(this.retry);
      this.drop();
    },
    connect() {
      const socket = new page.WebSocket(`wss://${this._suggestedHost}/socket.io/websocket`);
      this.socket = socket;
      socket.addEventListener('open', () => {
        if (this.socket !== socket) return;
        this.connected = true;
        if (this.replaying) restoreReplay();
      });
      socket.addEventListener('close', () => {
        if (this.socket === socket) this.retry = setTimeout(() => this.connect(), 5000);
      });
    },
    send(message) {
      if (this.connected) reached.push([this._suggestedHost, JSON.parse(message).m]);
      return this.connected;
    },
  };
  page.WSBackendConnection = connection;
  const send = (m, ...p) => connection.send(JSON.stringify({ m, p }));
  function restoreReplay() {
    send('replay_create_session', 'rs_1');
    if (connection.started) setTimeout(() => {
      assert.ok(connection.connected, 'replay restored on an open connection');
      send('replay_reset', 'rs_1', 'reset', POINT);
    }, 0);
  }
  if (!connection.connected) connection.connect();
  return {
    network,
    connection,
    send,
    restoreReplay,
    reached: method => reached.filter(([, name]) => name === method).map(([host]) => host),
    cut(...hosts) {
      hosts.forEach(host => { network[host] = false; });
      connection.drop();
      connection.connect();
    },
    wait(milliseconds) {
      for (let passed = 0; passed < milliseconds; passed += 100) mock.timers.tick(100);
    },
  };
}

function startReplay() {
  const page = openPage();
  page.connection.replaying = true;
  page.restoreReplay();
  page.wait(1000);
  page.connection.started = true;
  page.restoreReplay();
  page.wait(1000);
  assert.deepStrictEqual(page.reached('replay_reset'), [REPLAY]);
  return page;
}

for (const seconds of [4, 12, 17, 20, 28, 60]) {
  withTimers(`Replay comes back after ${seconds} s without network`, () => {
    const page = startReplay();
    page.cut('live', 'replay', 'page');
    page.wait(seconds * 1000);
    page.network.live = page.network.replay = page.network.page = true;
    page.wait(30000);
    assert.strictEqual(page.connection._suggestedHost, REPLAY);
    assert.deepStrictEqual(page.reached('replay_reset'), [REPLAY, REPLAY]);
  });
}

withTimers('unreachable replay server ends on the live server and refuses the start point', () => {
  const page = startReplay();
  page.cut('replay');
  page.wait(40000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  assert.deepStrictEqual(page.reached('replay_reset').slice(-1), [LIVE], 'request reaches the socket that refuses it');
});

withTimers('Replay opened without a reachable server leaves the live chart alone after one try', () => {
  const page = openPage();
  page.network.replay = false;
  page.send('replay_create_session', 'rs_1');
  page.wait(17000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  page.send('replay_create_session', 'rs_2');
  page.wait(10000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  assert.ok(page.connection.connected);
});

withTimers('Replay closed right after opening keeps the live server', () => {
  const page = openPage();
  page.send('replay_create_session', 'rs_1');
  page.send('replay_delete_session', 'rs_1');
  page.wait(1000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  assert.ok(page.connection.connected);
});

for (const [name, live, milliseconds] of [['refused', false, 1000], ['silent', 'silent', 2500]]) {
  withTimers(`${name} live server hands the chart to the page server`, () => {
    const page = openPage({ live });
    page.wait(milliseconds);
    assert.strictEqual(page.connection.getHost(), PAGE);
    assert.ok(page.connection.connected);
    page.wait(60000);
    assert.strictEqual(page.connection.getHost(), PAGE, 'the live server is still unreachable');
    page.network.live = true;
    page.wait(31000);
    assert.strictEqual(page.connection.getHost(), LIVE);
    assert.ok(page.connection.connected);
  });
}

withTimers('live server lost while the chart is open hands it to the page server', () => {
  const page = openPage();
  page.cut('live');
  page.wait(1000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  assert.ok(page.connection.connected);
});

withTimers('short interruption keeps the live server', () => {
  const page = openPage({ connectMs: 4000 });
  page.cut();
  page.wait(10000);
  assert.strictEqual(page.connection.getHost(), LIVE);
  assert.ok(page.connection.connected);
});

withTimers('live server that answers late gets the chart back once', () => {
  const page = openPage({ liveConnectMs: 5000 });
  page.cut();
  page.wait(2500);
  assert.strictEqual(page.connection.getHost(), PAGE);
  let interruptions = 0;
  const { disconnect } = page.connection;
  page.connection.disconnect = function () {
    if (this.connected) interruptions++;
    disconnect.call(this);
  };
  page.wait(600000);
  assert.strictEqual(page.connection.getHost(), LIVE);
  assert.ok(page.connection.connected);
  assert.strictEqual(interruptions, 1);
});

withTimers('silent live server still hands over on a slow network', () => {
  const page = openPage({ live: 'silent', connectMs: 8000 });
  page.wait(18000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  assert.ok(page.connection.connected);
});

withTimers('slow connection still opens', () => {
  const page = openPage({ live: 'silent', page: 'silent' });
  page.wait(5000);
  page.network.live = page.network.page = true;
  page.network.connectMs = 15000;
  page.wait(60000);
  assert.ok(page.connection.connected);
});

withTimers('chart comes back after both servers were unreachable', () => {
  const page = openPage({ live: false, page: false });
  page.wait(20000);
  page.network.live = page.network.page = true;
  page.wait(40000);
  assert.strictEqual(page.connection.getHost(), LIVE);
  assert.ok(page.connection.connected);
});

withTimers('Replay on the page server keeps its server and returns there', () => {
  const page = openPage({ live: false });
  page.wait(10000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  page.connection.replaying = true;
  page.send('replay_create_session', 'rs_1');
  page.wait(1000);
  page.network.live = true;
  page.wait(60000);
  assert.strictEqual(page.connection.getHost(), REPLAY);
  page.network.live = page.connection.replaying = false;
  page.send('replay_delete_session', 'rs_1');
  page.wait(1000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  assert.ok(page.connection.connected);
  page.network.live = true;
  page.wait(31000);
  assert.strictEqual(page.connection.getHost(), LIVE);
});

for (const [name, replaySymbol, plainSymbol] of [
  ['a Renko chart', '={"inputs":{"style":"ATR"},"symbol":{"replay":"rs_1","symbol":{"symbol":"FX:EURUSD"}},"type":"Renko!"}', '={"inputs":{"style":"ATR"},"symbol":{"symbol":"FX:EURUSD"},"type":"Renko!"}'],
  ['a symbol without options', '={"replay":"rs_1","symbol":{"symbol":"FX:EURUSD"}}', 'FX:EURUSD'],
]) {
  withTimers(`live server socket refuses the start point for ${name}`, () => {
    const { received, send } = openChart(LIVE);
    send('resolve_symbol', 'cs_1', 'sym_1', replaySymbol);
    send('replay_reset', 'rs_1', 'reset', POINT);
    mock.timers.tick(10);
    assert.deepStrictEqual(received.map(message => Object.keys(JSON.parse(message.p[3]).bad_resolutions)), [[plainSymbol]]);
  });
}

withTimers('live server socket refuses each start point of a session once', () => {
  const { received, send } = openChart(LIVE);
  send('replay_reset', 'rs_1', 'reset_1', POINT);
  mock.timers.tick(10);
  send('replay_reset', 'rs_1', 'reset_2', POINT);
  send('replay_reset', 'rs_1', 'reset_3', POINT + 60);
  send('replay_reset', 'rs_2', 'reset_4', POINT);
  mock.timers.tick(10);
  assert.deepStrictEqual(received.map(message => message.p[1]), ['reset_1', 'reset_3', 'reset_4']);
});

withTimers('live server socket sends every series request at once', () => {
  const chart = openChart(LIVE);
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '60', '');
  chart.send('modify_series', 'cs_1', 's1', 't3', 'sym_2', '60', '');
  assert.deepStrictEqual(chart.sent('modify_series').map(message => message.p[3]), ['sym_1', 'sym_2']);
});

withTimers('live server socket refuses the start point for every replay symbol', () => {
  const { socket, received, send } = openChart(LIVE);
  send('replay_create_session', 'rs_1');
  send('replay_get_depth', 'rs_1', 'depth', LIVE_SYMBOL, '1D');
  send('replay_reset', 'rs_1', 'reset', POINT);
  send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  mock.timers.tick(10);
  assert.deepStrictEqual(socket.sent.map(message => message.m), ['resolve_symbol']);
  assert.deepStrictEqual(received, [
    { m: 'replay_depth', p: ['rs_1', 'depth', 0, 'limit'] },
    { m: 'replay_error', p: ['rs_1', 'reset', 'point_too_deep', JSON.stringify({ point: POINT, bad_resolutions: { [LIVE_SYMBOL]: '12M' } })] },
  ]);
});

const BITCOIN = '={"symbol":"BINANCE:BTCUSDT"}';
const DAY = 1766448000;
const MINUTE = 60;

function dailyBarBuilder(resolution) {
  const length = resolution * 60000;
  const dayLength = 86400000;
  let day = 0;
  return {
    moveTo: time => { day = time - time % dayLength; },
    moveNext: () => { day += dayLength; },
    indexOfBar: time => Math.floor((time - day) / length),
    indexOfLastBarInSession: () => Math.ceil(dayLength / length) - 1,
    startOfBar: index => day + index * length,
    endOfBar: index => Math.min(day + (index + 1) * length, day + dayLength),
  };
}

function definePageModules(page) {
  const modules = {
    7: function (module, exports, require) { require.d(exports, {newBarBuilder:()=>1}); },
    8: function (module, exports, require) { require.d(exports, {SessionInfo:()=>1}); },
  };
  const load = id => ({ 7: { newBarBuilder: dailyBarBuilder }, 8: { SessionInfo: class {} } })[id];
  load.m = modules;
  page.webpackChunktradingview = { push: ([, , run]) => run(load) };
}

function showIndicator(page, id, inputs) {
  const source = { metaInfo: () => ({ inputs }) };
  const chart = { hasModel: () => true, model: () => ({ model: () => ({ dataSourceForId: wanted => (wanted === id ? source : null) }) }) };
  page.TradingViewApi = { _chartWidgetCollection: { getAll: () => [chart] } };
}

function indicatorRows(id, rows) {
  return { [id]: { st: rows.map((v, i) => ({ i, v })), ns: { d: '', indexes: [] }, t: 't1_st1' } };
}
function openBuiltChart(resolution, { symbol = BITCOIN, session = '24x7', start = DAY, count = 300 } = {}) {
  const chart = openChart(LIVE);
  definePageModules(window);
  const deliver = event => chart.socket.handler(event);
  chart.socket.addEventListener('message', deliver);
  chart.receive = (m, ...p) => chart.socket.dispatchEvent(new MessageEvent('message', { data: encode(m, p) }));
  chart.take = () => chart.received.splice(0);
  chart.finer = (times, firstIndex, prices = time => [1, 2, 0.5, 1.5, 10]) => ({ sds_1: { s: times.map((time, offset) => ({ i: firstIndex + offset, v: [time, ...prices(time, offset)] })), ns: { d: '', indexes: [] }, t: 't1' } });
  chart.scale = (times, index) => ({ index, zoffset: Math.max(0, -index), changes: times, marks: times.map((time, offset) => [offset % 5 ? 20 : 30, time, index + offset]), index_diff: [] });
  chart.load = (times, index, prices) => chart.receive('timescale_update', 'cs_1', chart.finer(times, index, prices), chart.scale(times, index));
  chart.send('chart_create_session', 'cs_1', '');
  chart.send('resolve_symbol', 'cs_1', 'sym_1', symbol);
  chart.send('create_series', 'cs_1', 'sds_1', 't1', 'sym_1', resolution, count, '');
  chart.receive('symbol_resolved', 'cs_1', 'sym_1', { session, timezone: 'Etc/UTC' });
  chart.receive('series_loading', 'cs_1', 'sds_1', 't1');
  chart.take();
  return chart;
}

const minutes = (start, count, step = 1) => Array.from({ length: count }, (_, offset) => start + offset * step * MINUTE);
const seriesRows = messages => messages.flatMap(message => (message.p[1].sds_1 ? message.p[1].sds_1.s : []));

withTimers('an interval the plan refuses is asked for as the largest free one that fits', () => {
  for (const [resolution, finer, count] of [['2', '1', 600], ['4', '1', 1200], ['6', '3', 600], ['10', '5', 600], ['360', '180', 600], ['420', '60', 2100], ['480', '240', 600], ['540', '180', 900]]) {
    const [request] = openBuiltChart(resolution).sent('create_series');
    assert.deepStrictEqual(request.p.slice(4, 6), [finer, count], resolution);
  }
});

withTimers('free, daily, second and tick intervals are asked for unchanged', () => {
  for (const resolution of ['1', '5', '240', '1D', '1S', '30S', '1T']) {
    assert.deepStrictEqual(openBuiltChart(resolution).sent('create_series')[0].p.slice(4, 6), [resolution, 300], resolution);
  }
});

withTimers('a plan with its own custom intervals asks the server for them', () => {
  const chart = openChart(LIVE);
  definePageModules(window);
  JSON.parse(JSON.stringify({ free: { MULTIPLE_CHARTS: 1 }, pro: { extends: 'free', CUSTOM_INTERVALS: true } }));
  window.user.pro_plan = 'pro';
  chart.send('resolve_symbol', 'cs_1', 'sym_1', BITCOIN);
  chart.send('create_series', 'cs_1', 'sds_1', 't1', 'sym_1', '7', 300, '');
  assert.strictEqual(chart.sent('create_series')[0].p[4], '7');
});

withTimers('spreads, special candles and an unknown page keep the refusal', () => {
  for (const symbol of ['BINANCE:BTCUSDT/BINANCE:ETHUSDT', '={"symbol":{"symbol":"BINANCE:BTCUSDT"},"type":"BarSetHeikenAshi@tv-basicstudies-60"}']) {
    assert.strictEqual(openBuiltChart('7', { symbol }).sent('create_series')[0].p[4], '7', symbol);
  }
  const chart = openChart(LIVE);
  chart.send('resolve_symbol', 'cs_1', 'sym_1', BITCOIN);
  chart.send('create_series', 'cs_1', 'sds_1', 't1', 'sym_1', '7', 300, '');
  assert.strictEqual(chart.sent('create_series')[0].p[4], '7');
});

withTimers('candles are grouped, and a first bar without its start is left out', () => {
  const chart = openBuiltChart('4');
  const prices = [[9, 9, 9, 9, 9], [10, 14, 9, 11, 1], [11, 12, 8, 12, 2], [12, 13, 11, 13, 3], [13, 20, 10, 15, 4], [15, 16, 14, 16, 5]];
  chart.load(minutes(DAY + 3 * MINUTE, 6), 0, (time, offset) => prices[offset]);
  const [message] = chart.take();
  assert.deepStrictEqual(message.p[1].sds_1.s, [
    { i: 0, v: [DAY + 240, 10, 20, 8, 15, 10] },
    { i: 1, v: [DAY + 480, 15, 16, 14, 16, 5] },
  ]);
  assert.deepStrictEqual(message.p[1].sds_1.lbs, { bar_close_time: DAY + 720 });
  assert.deepStrictEqual(message.p[2].changes, [DAY + 240, DAY + 480]);
  assert.deepStrictEqual(message.p[2].marks.map(mark => mark.slice(1)), [[DAY + 240, 0], [DAY + 480, 1]]);
});

withTimers('a day that ends inside a bar starts the next one at midnight', () => {
  const chart = openBuiltChart('420');
  chart.load(minutes(DAY, 26, 60), 0);
  assert.deepStrictEqual(seriesRows(chart.take()).map(row => [(row.v[0] - DAY) / 3600, row.v[5]]), [[0, 70], [7, 70], [14, 70], [21, 30], [24, 20]]);
});

withTimers('live candles change the last bar and then open the next', () => {
  const chart = openBuiltChart('2');
  chart.load(minutes(DAY, 3), 0);
  chart.take();
  chart.receive('du', 'cs_1', chart.finer([DAY + 120], 2, () => [1, 5, 1, 4, 20]));
  chart.receive('du', 'cs_1', chart.finer([DAY + 180], 3, () => [4, 4, 0.1, 3, 5]));
  chart.receive('du', 'cs_1', chart.finer([DAY + 240], 4, () => [3, 3, 3, 3, 1]));
  const messages = chart.take();
  assert.deepStrictEqual(messages.map(message => message.m), ['du', 'du', 'timescale_update']);
  assert.deepStrictEqual(seriesRows(messages), [
    { i: 1, v: [DAY + 120, 1, 5, 1, 4, 20] },
    { i: 1, v: [DAY + 120, 1, 5, 0.1, 3, 25] },
    { i: 2, v: [DAY + 240, 3, 3, 3, 3, 1] },
  ]);
  assert.deepStrictEqual([messages[2].p[2].index, messages[2].p[2].changes], [2, [DAY + 240]]);
});

withTimers('older candles are added before the first bar', () => {
  const chart = openBuiltChart('2');
  chart.load(minutes(DAY + 600, 4), 0);
  chart.take();
  chart.send('request_more_data', 'cs_1', 'sds_1', 50);
  assert.strictEqual(chart.sent('request_more_data').at(-1).p[2], 102);
  chart.load(minutes(DAY + 360, 4), -4);
  const [message] = chart.take();
  assert.deepStrictEqual([message.p[2].index, message.p[2].zoffset, message.p[2].changes], [-2, 2, [DAY + 360, DAY + 480]]);
  assert.deepStrictEqual(message.p[1].sds_1.s.map(row => row.i), [-2, -1]);
});

withTimers('drawings keep their time', () => {
  const chart = openBuiltChart('2');
  chart.load(minutes(DAY, 10), 0);
  chart.take();
  chart.send('create_pointset', 'cs_1', 'ps_1', 'turnaround', 'sym_1', '2', [[DAY + 120, 3, '2']]);
  assert.deepStrictEqual(chart.sent('create_pointset')[0].p.slice(4), ['1', [[DAY + 120, 3, '2']]]);
  chart.receive('du', 'cs_1', { ps_1: { plots: [{ index: 0, value: [7] }, { index: 1, value: [15] }], t: 'x' } });
  assert.deepStrictEqual(chart.take()[0].p[1].ps_1.plots.map(plot => plot.value), [[3], [7]]);
});

const REFUSAL = "This indicator only works on TradingView's free intervals, such as 1, 3 or 5 minutes";
const TIMEFRAME_INPUTS = [{ id: 'in_0' }, { id: 'in_1', isMTFResolution: true }, { id: 'in_2', isMTFGaps: true }];
const indicatorInputs = (timeframe, gaps) => ({ text: 'x', in_0: { v: 14 }, in_1: { v: timeframe }, in_2: { v: gaps } });

withTimers('an indicator that follows the chart is calculated on the shown interval', () => {
  const chart = openBuiltChart('2');
  showIndicator(window, 'st_rsi', TIMEFRAME_INPUTS);
  chart.send('create_study', 'cs_1', 'st_rsi', 'st1', 'sds_1', 'Script@tv-scripting-101!', indicatorInputs('', true));
  assert.deepStrictEqual(chart.sent('create_study')[0].p[5], indicatorInputs('2', false));
  chart.load(minutes(DAY, 5), 0);
  chart.receive('study_loading', 'cs_1', 'st_rsi', 't1_st1');
  chart.take();
  const values = [5, 10, 10, 20, 30];
  chart.receive('du', 'cs_1', indicatorRows('st_rsi', values.map((value, index) => [DAY + index * MINUTE, value])));
  assert.deepStrictEqual(chart.take()[0].p[1].st_rsi.st.map(row => row.v), [[DAY, 10], [DAY + 120, 20], [DAY + 240, 30]]);
  chart.send('modify_series', 'cs_1', 'sds_1', 't2', 'sym_1', '5', '');
  assert.deepStrictEqual(chart.sent('modify_study')[0].p[3], indicatorInputs('', true));
});

withTimers('a closed bar gets the final value of its indicator without a loading state', () => {
  const chart = openBuiltChart('2');
  showIndicator(window, 'st_rsi', TIMEFRAME_INPUTS);
  chart.send('create_study', 'cs_1', 'st_rsi', 'st1', 'sds_1', 'Script@tv-scripting-101!', indicatorInputs('', true));
  const calculate = values => {
    chart.receive('study_loading', 'cs_1', 'st_rsi', 't1_st1');
    chart.receive('du', 'cs_1', indicatorRows('st_rsi', values.map((value, index) => [DAY + index * MINUTE, value])));
    chart.receive('study_completed', 'cs_1', 'st_rsi', 't1_st1');
  };
  chart.load(minutes(DAY, 2), 0);
  calculate([1, 6]);
  chart.receive('du', 'cs_1', chart.finer([DAY + 120], 2));
  chart.take();
  assert.deepStrictEqual(chart.sent('modify_study'), []);
  mock.timers.tick(2000);
  assert.deepStrictEqual(chart.sent('modify_study').map(message => message.p), [['cs_1', 'st_rsi', 'st1', indicatorInputs('2', false)]]);
  calculate([1, 7, 8]);
  const messages = chart.take();
  assert.deepStrictEqual(messages.map(message => message.m), ['du']);
  assert.deepStrictEqual(messages[0].p[1].st_rsi.st.map(row => row.v), [[DAY, 7], [DAY + 120, 8]]);
});

withTimers('an indicator the shown interval cannot give correctly says so', () => {
  const chart = openBuiltChart('2');
  showIndicator(window, 'st_zigzag', [{ id: 'in_0' }]);
  chart.send('create_study', 'cs_1', 'st_zigzag', 'st1', 'sds_1', 'Script@tv-scripting-101!', { text: 'x', in_0: { v: 5 } });
  chart.load(minutes(DAY, 4), 0);
  chart.take();
  chart.receive('du', 'cs_1', { st_zigzag: { st: [{ i: 0, v: [DAY, 1] }], t: 't1_st1' } });
  chart.receive('study_completed', 'cs_1', 'st_zigzag', 't1_st1');
  assert.deepStrictEqual(chart.take(), [{ m: 'study_error', p: ['cs_1', 'st_zigzag', 't1_st1', REFUSAL, ''] }]);
});

const ICHIMOKU = 'STD;Ichimoku%1Cloud';
const PIVOTS = 'STD;Pivot%1Points%1Standard';
const settle = () => new Promise(resolve => setImmediate(resolve));

function answerPineService(answers) {
  const requests = [];
  global.fetch = async (url, { body } = {}) => {
    requests.push([url.replace('https://pine-facade.tradingview.com/pine-facade/', ''), body && body.get('source')]);
    const answer = answers.shift();
    return { ok: !!answer, status: answer ? 200 : 500, json: async () => answer };
  };
  return requests;
}

const PINE_SOURCE = { source: '//@version=6\nindicator("Ichimoku", overlay=true)\nplot(close)' };
const COMPILED = { success: true, result: { metaInfo: {
  inputs: [{ id: 'pineFeatures', defval: '{}' }, { id: 'in_0' }, ...TIMEFRAME_INPUTS.slice(1)],
  defaults: { inputs: { text: 'with timeframe' } },
} } };
const ichimokuInputs = { text: 'original', pineId: ICHIMOKU, pineVersion: '36.0', in_0: { v: 9 } };
const ichimokuOn = timeframe => ({
  ...ichimokuInputs, text: 'with timeframe', pineFeatures: { v: '{}', f: true, t: 'text' },
  in_1: { v: timeframe, f: true, t: 'resolution' }, in_2: { v: false, f: true, t: 'bool' },
});

function openWithIchimoku() {
  const chart = openBuiltChart('2');
  chart.send('create_study', 'cs_1', 'st_ichimoku', 'st1', 'sds_1', 'Script@tv-scripting-101!', ichimokuInputs);
  chart.load(minutes(DAY, 4), 0);
  chart.take();
  chart.calculate = (turnaround, values) => {
    const { st_ichimoku: rows } = indicatorRows('st_ichimoku', values.map((value, i) => [DAY + i * MINUTE, value]));
    chart.receive('du', 'cs_1', { st_ichimoku: { ...rows, t: turnaround } });
    chart.receive('study_completed', 'cs_1', 'st_ichimoku', turnaround);
  };
  return chart;
}

withTimers('a built-in indicator without a timeframe gets one and never shows the values of the finer candles', async () => {
  const requests = answerPineService([PINE_SOURCE, COMPILED]);
  const chart = openWithIchimoku();
  assert.deepStrictEqual(chart.sent('create_study')[0].p[5], ichimokuInputs);
  chart.calculate('t1_st1', [1, 2, 3, 4]);
  assert.deepStrictEqual(chart.take(), []);
  await settle();
  assert.deepStrictEqual(requests, [
    ['get/STD%3BIchimoku%251Cloud/36.0', undefined],
    ['translate_source/2', '//@version=6\nindicator("Ichimoku", overlay=true, timeframe="", timeframe_gaps=false)\nplot(close)'],
  ]);
  assert.deepStrictEqual(chart.sent('modify_study').map(message => message.p), [['cs_1', 'st_ichimoku', 'st1_hx_timeframe', ichimokuOn('2')]]);
  chart.calculate('t1_st1_hx_timeframe', [0, 20, 20, 40]);
  const [update, completed] = chart.take();
  assert.deepStrictEqual([update.p[1].st_ichimoku.st.map(row => row.v), update.p[1].st_ichimoku.t], [[[DAY, 20], [DAY + 120, 40]], 't1_st1']);
  assert.deepStrictEqual(completed.p, ['cs_1', 'st_ichimoku', 't1_st1']);
});

withTimers('another built interval reuses the compiled indicator and a free one gets the original back', async () => {
  const requests = answerPineService([PINE_SOURCE, COMPILED]);
  const chart = openWithIchimoku();
  await settle();
  chart.send('modify_series', 'cs_1', 'sds_1', 't2', 'sym_1', '4', '');
  chart.send('modify_series', 'cs_1', 'sds_1', 't3', 'sym_1', '5', '');
  assert.deepStrictEqual(chart.sent('modify_study').slice(1).map(message => message.p.slice(2)), [['st1_hx_timeframe', ichimokuOn('4')], ['st1', ichimokuInputs]]);
  assert.strictEqual(requests.length, 2);
});

withTimers('an indicator the Pine service cannot compile keeps the refusal', async () => {
  answerPineService([]);
  const chart = openWithIchimoku();
  await settle();
  assert.deepStrictEqual(chart.sent('modify_study').map(message => message.p.slice(2)), [['st1', ichimokuInputs]]);
  chart.calculate('t1_st1', [1, 2, 3, 4]);
  assert.deepStrictEqual(chart.take(), [{ m: 'study_error', p: ['cs_1', 'st_ichimoku', 't1_st1', REFUSAL, ''] }]);
});

withTimers('an indicator removed while it is compiled is not asked for again', async () => {
  answerPineService([PINE_SOURCE, COMPILED]);
  const chart = openWithIchimoku();
  chart.send('remove_study', 'cs_1', 'st_ichimoku');
  await settle();
  assert.deepStrictEqual(chart.sent('modify_study'), []);
});

function openWithPivots(resolution, usesDailyData = true) {
  const chart = openBuiltChart(resolution);
  showIndicator(window, 'st_pivots', [{ id: 'in_3', name: 'Use daily-based values' }]);
  chart.send('create_study', 'cs_1', 'st_pivots', 'st1', 'sds_1', 'Script@tv-scripting-101!', { text: 'x', pineId: PIVOTS, in_3: { v: usesDailyData } });
  chart.draw = indexes => chart.receive('du', 'cs_1', { st_pivots: { st: [], ns: { d: 'lines', indexes }, t: 't1_st1' } });
  return chart;
}

const pivotDrawings = messages => messages.filter(message => message.p[1].st_pivots).map(message => message.p[1].st_pivots.ns);

withTimers('pivot lines keep their bars when older candles load', () => {
  const chart = openWithPivots('2');
  chart.load(minutes(DAY + 600, 4), 0);
  chart.take();
  chart.draw([-4, 1, 3, 9]);
  assert.deepStrictEqual(pivotDrawings(chart.take()), [{ d: 'lines', indexes: [-2, 0, 1, 4] }]);
  chart.receive('du', 'cs_1', chart.finer([DAY + 840], 4));
  assert.deepStrictEqual(pivotDrawings(chart.take()), []);
  chart.load([DAY + 240, DAY + 360, DAY + 480, DAY + 540], -4);
  assert.deepStrictEqual(pivotDrawings(chart.take()), [{ d: '{"indexes_replace":true}', indexes: [-3, 0, 1, 4] }]);
});

withTimers('a pivot line ends on the right future bar when the day has a short last bar', () => {
  const chart = openWithPivots('420');
  chart.load(minutes(DAY, 6, 60), 0);
  chart.take();
  chart.draw([5, 6, 23, 24, 48, 55]);
  assert.deepStrictEqual(pivotDrawings(chart.take())[0].indexes, [0, 0, 3, 4, 8, 9]);
});

withTimers('pivots that would differ on the finer candles are refused', () => {
  for (const [resolution, usesDailyData, isRefused] of [['2', true, false], ['420', true, false], ['20', true, true], ['2', false, true]]) {
    const chart = openWithPivots(resolution, usesDailyData);
    chart.load(minutes(DAY, 4), 0);
    chart.take();
    chart.receive('study_completed', 'cs_1', 'st_pivots', 't1_st1');
    assert.deepStrictEqual(chart.take()[0].m, isRefused ? 'study_error' : 'study_completed', resolution + ' ' + usesDailyData);
  }
});

withTimers('volume is added up and averaged over the shown bars', () => {
  const chart = openBuiltChart('2');
  chart.send('create_study', 'cs_1', 'st_vol', 'st1', 'sds_1', 'Volume@tv-basicstudies-60', { length: 2, col_prev_close: false });
  const times = minutes(DAY, 6);
  chart.load(times, 0, (time, offset) => [10, 12, 8, offset < 2 ? 11 : 9, offset + 1]);
  chart.take();
  chart.receive('du', 'cs_1', indicatorRows('st_vol', times.map((time, index) => [time, index + 1, 0, 0])));
  assert.deepStrictEqual(chart.take()[0].p[1].st_vol.st.map(row => row.v), [[DAY, 3, 0, 1e100], [DAY + 120, 7, 1, 5], [DAY + 240, 11, 1, 9]]);
});

withTimers('an interval built from the candles already shown loads them again', () => {
  const chart = openBuiltChart('1');
  chart.send('modify_series', 'cs_1', 'sds_1', 't2', 'sym_1', '7', '');
  assert.deepStrictEqual(chart.sent('modify_series').map(message => [message.p[2], message.p[4]]), [['hx_reload', '3'], ['t2', '1']]);
});

withTimers('markets with a midday break use hourly candles for longer bars', () => {
  const chart = openBuiltChart('360', { session: '0930-1200,1300-1608' });
  for (const step of [180, 120]) {
    chart.load(minutes(DAY, 3, step), 0);
    assert.deepStrictEqual(chart.take(), []);
    chart.receive('series_loading', 'cs_1', 'sds_1', 't1');
    chart.take();
  }
  assert.deepStrictEqual(chart.sent('modify_series').map(message => message.p[4]), ['120', '60']);
  chart.load(minutes(DAY, 6, 60), 0);
  assert.deepStrictEqual(seriesRows(chart.take()).map(row => row.v[5]), [60]);
});

withTimers('bar replay looks for its first date with the finer candles', () => {
  const chart = openChart();
  chart.send('chart_create_session', 'cs_1', '');
  chart.send('replay_create_session', 'rs_1');
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('replay_add_series', 'rs_1', 'add', LIVE_SYMBOL, '420');
  chart.send('create_series', 'cs_1', 's1', 't1', 'sym_1', '420', 300, '');
  chart.send('replay_get_depth', 'rs_1', 'depth', LIVE_SYMBOL, '420');
  assert.deepStrictEqual(chart.sent('create_series').map(message => [message.p[0], message.p[4]]), [['hx_depth_depth', '60']]);
});

test('minute and hour intervals can be added, others keep the plan limit', () => {
  const page = loadScript();
  const added = [];
  const service = {
    add(count, unit, onPlanLimit) {
      if (onPlanLimit) return onPlanLimit(), null;
      added.push(count + unit);
      return count + unit;
    },
  };
  page.TradingViewApi = { intervalsService: () => service };
  let refusals = 0;
  for (const unit of ['', 'h', 's', 'd']) page.TradingViewApi.intervalsService().add(7, unit, () => { refusals++; });
  assert.deepStrictEqual([added, refusals], [['7', '7h'], 2]);
});
