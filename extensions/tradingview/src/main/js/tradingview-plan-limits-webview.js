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
(function () {
  if (window.hxPlanLimits) return;
  window.hxPlanLimits = true;
  var CHART_HOST = 'widgetdata.tradingview.com';
  var REPLAY_HOST = 'history-data.tradingview.com';
  var REPLAY_SESSION_TIMEOUT_MS = 15000;
  var REPLAY_PREFIX = '{"m":"replay_';
  var REPLAY_CREATE_PREFIX = '{"m":"replay_create_session"';
  var REPLAY_DELETE_PREFIX = '{"m":"replay_delete_session"';
  var SERVER_LIMITED_FEATURES = [
    'BAR_REPLAY_1S', 'BAR_REPLAY_1T',
    'SERVER_SIDE_ALERTS', 'NEWS_ALERTS', 'ALERTS_AI_CREATION', 'ALERTS_MULTICONDITIONS', 'ALERTS_ON_SECONDS',
    'ALERTS_NO_EXPIRATION', 'ALERTS_WEBHOOK', 'ALERTS_ON_EARNINGS', 'ALERTS_ON_FUNDAMENTAL_METRICS',
    'MULTIPLE_WATCHLISTS', 'IMPORT_WATCHLISTS', 'WATCHLIST_SYMBOLS',
    'MULTICOLOR_FLAGGED_SYMBOLS', 'MULTIFLAGGED_SYMBOLS_LISTS'
  ];
  var serverIntradayReplayPlans = {};
  var NativeWebSocket = window.WebSocket;
  var FRAME = '~m~';
  var LOOKBACK_BARS = 1500;
  var LOCAL_COMMANDS = ['replay_step', 'replay_start', 'replay_stop', 'replay_reset'];
  function localReplaySeconds(resolution) {
    var plan = (window.user && window.user.pro_plan) || 'free';
    if (serverIntradayReplayPlans[plan] || !/^\d+$/.test(resolution)) return 0;
    return Number(resolution) * 60;
  }
  function decodeFrames(data) {
    var bodies = [];
    while (data) {
      var end = data.indexOf(FRAME, FRAME.length);
      var length = Number(data.substring(FRAME.length, end));
      if (data.indexOf(FRAME) !== 0 || end < 0 || !(length >= 0) || end + FRAME.length + length > data.length) return null;
      bodies.push(data.substr(end + FRAME.length, length));
      data = data.substring(end + FRAME.length + length);
    }
    return bodies;
  }
  function encodeFrames(bodies) {
    var data = '';
    for (var i = 0; i < bodies.length; i++) data += FRAME + bodies[i].length + FRAME + bodies[i];
    return data;
  }
  function frame(method, params) {
    return encodeFrames([JSON.stringify({m: method, p: params})]);
  }
  function filterFrames(data, keep) {
    var bodies = decodeFrames(data);
    if (!bodies) return data;
    var kept = [];
    for (var i = 0; i < bodies.length; i++) {
      var message = bodies[i].charAt(0) === '{' ? parseMessage(bodies[i]) : null;
      var body = message ? keep(message, bodies[i]) : bodies[i];
      if (body) kept.push(body);
    }
    return encodeFrames(kept);
  }
  function parseMessage(body) {
    try { return originalParse(body); } catch (e) { return null; }
  }
  function attachLocalReplay(socket) {
    var nativeSend = socket.send;
    var nativeOnMessageSetter = Object.getOwnPropertyDescriptor(NativeWebSocket.prototype, 'onmessage').set;
    var pageOnMessage = null;
    var replayPoints = {};
    var replaySymbols = {};
    var autoplayTimers = {};
    var localCharts = {};
    var closed = false;
    function deliver(method, params) {
      if (!closed && pageOnMessage) pageOnMessage.call(socket, {data: frame(method, params)});
    }
    function deliverLater(method, params) {
      setTimeout(function () { deliver(method, params); }, 0);
    }
    function sendToServer(method, params) {
      nativeSend.call(socket, frame(method, params));
    }
    function hasLocalCharts() {
      for (var id in localCharts) return true;
      return false;
    }
    function sessionCharts(session) {
      var charts = [];
      for (var id in localCharts) if (localCharts[id].session === session) charts.push(localCharts[id]);
      return charts;
    }
    function deleteChartSession(session) {
      delete localCharts[session];
      var prefix = session + '|';
      for (var key in replaySymbols) if (key.indexOf(prefix) === 0) delete replaySymbols[key];
    }
    function deleteReplaySession(session) {
      stopAutoplay(session);
      delete autoplayTimers[session];
      delete replayPoints[session];
      for (var key in replaySymbols) if (replaySymbols[key].session === session) delete replaySymbols[key];
      sessionCharts(session).forEach(function (chart) { delete localCharts[chart.id]; });
    }
    function firstIndex(chart) {
      var first = Infinity;
      for (var index in chart.times) first = Math.min(first, Number(index));
      return first;
    }
    function cutIndex(chart) {
      var point = replayPoints[chart.session];
      var cut = -Infinity;
      for (var index in chart.times) {
        if (chart.times[index] + chart.seconds - 1 <= point) cut = Math.max(cut, Number(index));
      }
      return cut === -Infinity ? Math.min(0, firstIndex(chart)) - 1 : cut;
    }
    function storeAndTrimRows(chart, objects, cut) {
      for (var id in objects) {
        var object = objects[id];
        var key = object.s ? 's' : object.st ? 'st' : null;
        if (!key) continue;
        var stored = chart.objects[id] || (chart.objects[id] = {key: key, rows: {}, meta: {}});
        for (var field in object) if (field !== key && field !== 'lbs') stored.meta[field] = object[field];
        var shown = [];
        for (var r = 0; r < object[key].length; r++) {
          var row = object[key][r];
          stored.rows[row.i] = row;
          if (row.i <= cut) shown.push(row);
        }
        object[key] = shown;
        delete object.lbs;
      }
    }
    function recordTimescale(chart, scale) {
      if (!scale || typeof scale.index !== 'number') return;
      if (scale.changes) for (var k = 0; k < scale.changes.length; k++) chart.times[scale.index + k] = scale.changes[k];
      if (scale.marks) scale.marks.forEach(function (mark) { chart.marks[mark[2]] = mark; });
      chart.zoffset = scale.zoffset || 0;
    }
    function trimTimescale(scale, cut) {
      if (!scale) return;
      if (scale.index > cut + 1) {
        scale.index = cut + 1;
        scale.changes = [];
      } else if (scale.changes) {
        scale.changes = scale.changes.slice(0, cut + 1 - scale.index);
      }
      if (scale.marks) scale.marks = scale.marks.filter(function (mark) { return mark[2] <= cut; });
    }
    function hasPoints(scale) {
      return !!scale && ['changes', 'marks', 'index_diff'].some(function (field) { return scale[field] && scale[field].length; });
    }
    function filterIncoming(message, body) {
      var params = message.p;
      if (message.m === 'replay_point') replayPoints[params[0]] = params[1];
      if (message.m === 'replay_ok' && params[1] === 'hx_sync') return null;
      var chart = params && localCharts[params[0]];
      if (!chart) return body;
      if (message.m === 'symbol_resolved' && String(params[1]).indexOf('hx_') === 0) return null;
      if (message.m === 'series_timeframe' || message.m === 'tickmark_update') return null;
      if (message.m === 'series_completed') {
        if (params[2] === 'streaming') params[2] = 'replay';
        if (chart.cutSeriesPending) setTimeout(function () { deliverCutSeries(chart); }, 0);
      } else if (message.m === 'timescale_update' || message.m === 'du') {
        var scale = message.m === 'timescale_update' ? params[2] : null;
        recordTimescale(chart, scale);
        var cut = cutIndex(chart);
        var hadPoints = hasPoints(scale);
        trimTimescale(scale, cut);
        storeAndTrimRows(chart, params[1], cut);
        if (hadPoints && !hasPoints(scale)) {
          message.m = 'du';
          message.p = params.slice(0, 2);
        }
      } else {
        return body;
      }
      return JSON.stringify(message);
    }
    function deliverRange(chart, from, to, includeGraphics) {
      var start = Math.max(from, firstIndex(chart));
      var objects = {};
      for (var id in chart.objects) {
        var stored = chart.objects[id];
        var rows = [];
        for (var i = start; i <= to; i++) if (stored.rows[i]) rows.push(stored.rows[i]);
        if (!rows.length) continue;
        var object = {};
        for (var field in stored.meta) object[field] = stored.meta[field];
        if (!includeGraphics) object.ns = {d: '', indexes: 'nochange'};
        object[stored.key] = rows;
        objects[id] = object;
      }
      var changes = [];
      var marks = [];
      for (var t = start; t <= to; t++) {
        changes.push(chart.times[t]);
        if (chart.marks[t]) marks.push(chart.marks[t]);
      }
      deliver('timescale_update', [chart.id, objects, {
        index: start,
        zoffset: chart.zoffset || 0,
        changes: changes,
        marks: marks,
        index_diff: [],
        last_session_switches: {}
      }]);
    }
    function deliverCutSeries(chart) {
      if (localCharts[chart.id] !== chart) return;
      chart.cutSeriesPending = firstIndex(chart) === Infinity;
      if (chart.cutSeriesPending) return;
      deliverRange(chart, -Infinity, cutIndex(chart), true);
      deliver('series_completed', [chart.id, chart.seriesParams[1], 'replay', chart.seriesParams[2], {rt_update_period: 1}]);
    }
    function stepSession(session) {
      if (!(session in autoplayTimers)) return;
      var charts = sessionCharts(session);
      var cuts = charts.map(cutIndex);
      var next = Infinity;
      for (var c = 0; c < charts.length; c++) {
        var nextTime = charts[c].times[cuts[c] + 1];
        if (nextTime !== undefined) next = Math.min(next, nextTime + charts[c].seconds - 1);
      }
      if (next === Infinity) {
        stopAutoplay(session);
        deliver('replay_data_end', [session]);
        return;
      }
      replayPoints[session] = next;
      for (var k = 0; k < charts.length; k++) {
        var after = cutIndex(charts[k]);
        if (after > cuts[k]) deliverRange(charts[k], cuts[k] + 1, after, false);
      }
      deliver('replay_point', [session, next]);
    }
    function stopAutoplay(session) {
      if (autoplayTimers[session]) clearInterval(autoplayTimers[session]);
      autoplayTimers[session] = null;
    }
    function requestLocalSeries(params, isCreate) {
      var chartSession = params[0];
      var symbolId = params[3];
      var replay = replaySymbols[chartSession + '|' + symbolId];
      var seconds = localReplaySeconds(params[4]);
      if (!replay || !seconds || replayPoints[replay.session] === undefined) {
        delete localCharts[chartSession];
        return false;
      }
      var plainId = 'hx_' + symbolId;
      if (!replay.plainSymbolResolved) {
        replay.plainSymbolResolved = true;
        sendToServer('resolve_symbol', [chartSession, plainId, '=' + JSON.stringify(replay.symbol)]);
      }
      if (!(replay.session in autoplayTimers)) autoplayTimers[replay.session] = null;
      var point = replayPoints[replay.session];
      var seriesParams = params.slice();
      seriesParams[3] = plainId;
      seriesParams[isCreate ? 6 : 5] = 'r,' + (point - seconds * LOOKBACK_BARS) + ':' + point;
      localCharts[chartSession] = {id: chartSession, session: replay.session, seconds: seconds, seriesParams: seriesParams,
        times: {}, objects: {}, marks: {}, cutSeriesPending: true};
      sendToServer(isCreate ? 'create_series' : 'modify_series', seriesParams);
      return true;
    }
    function filterOutgoing(message, body) {
      var params = message.p || [];
      var method = message.m;
      if (method === 'resolve_symbol') {
        var symbol = parseMessage(String(params[2]).substring(1));
        if (symbol && symbol.replay) replaySymbols[params[0] + '|' + params[1]] = {session: symbol.replay, symbol: symbol.symbol};
        return body;
      }
      if (method === 'create_series' || method === 'modify_series') return requestLocalSeries(params, method === 'create_series') ? null : body;
      if (method === 'chart_delete_session') deleteChartSession(params[0]);
      if (method === 'request_more_tickmarks' && localCharts[params[0]]) return null;
      var session = params[0];
      var isLocalSession = session in autoplayTimers;
      if (method === 'replay_reset') replayPoints[session] = params[2];
      if (method === 'replay_add_series' || method === 'replay_remove_series') {
        if (!localReplaySeconds(params[3])) {
          if (isLocalSession && method === 'replay_add_series') sendToServer('replay_reset', [session, 'hx_sync', replayPoints[session]]);
          return body;
        }
        if (!isLocalSession) autoplayTimers[session] = null;
        deliverLater('replay_ok', [session, params[1]]);
        if (method === 'replay_add_series') {
          deliverLater('replay_resolutions', [session, params[3], params[3]]);
          setTimeout(function () { sessionCharts(session).forEach(deliverCutSeries); }, 0);
        }
        return null;
      }
      if (method === 'replay_delete_session') {
        deleteReplaySession(session);
        return body;
      }
      if (!isLocalSession || !sessionCharts(session).length || LOCAL_COMMANDS.indexOf(method) < 0) return body;
      deliverLater('replay_ok', [session, params[1]]);
      if (method !== 'replay_step') stopAutoplay(session);
      if (method === 'replay_step') {
        setTimeout(function () { for (var n = 0; n < (params[2] || 1); n++) stepSession(session); }, 0);
      } else if (method === 'replay_start') {
        autoplayTimers[session] = setInterval(function () { stepSession(session); }, params[2] || 1000);
      } else {
        deliverLater('replay_point', [session, replayPoints[session]]);
      }
      return null;
    }
    socket.send = function (data) {
      if (typeof data !== 'string') return nativeSend.apply(socket, arguments);
      var kept;
      try {
        kept = filterFrames(data, filterOutgoing);
      } catch (e) {
        kept = data;
      }
      if (kept) nativeSend.call(socket, kept);
    };
    socket.addEventListener('close', function () {
      closed = true;
      for (var session in autoplayTimers) stopAutoplay(session);
      replayPoints = {};
      replaySymbols = {};
      autoplayTimers = {};
      localCharts = {};
    });
    Object.defineProperty(socket, 'onmessage', {
      configurable: true,
      get: function () { return pageOnMessage; },
      set: function (handler) {
        pageOnMessage = handler;
        nativeOnMessageSetter.call(socket, handler && function (event) {
          var data = event.data;
          if (typeof data !== 'string' || data.indexOf(FRAME) !== 0) return handler.call(socket, event);
          if (data.indexOf('"replay_') < 0 && !hasLocalCharts()) return handler.call(socket, event);
          var kept;
          try {
            kept = filterFrames(data, filterIncoming);
          } catch (e) {
            kept = data;
          }
          if (kept) handler.call(socket, {data: kept});
        });
      }
    });
  }
  function ChartWebSocket(url, protocols) {
    var socket = arguments.length > 1 ? new NativeWebSocket(url, protocols) : new NativeWebSocket(url);
    if (String(url).indexOf('/socket.io/websocket') >= 0) {
      try {
        attachLocalReplay(socket);
      } catch (e) {
        return socket;
      }
    }
    return socket;
  }
  ChartWebSocket.prototype = NativeWebSocket.prototype;
  ['CONNECTING', 'OPEN', 'CLOSING', 'CLOSED'].forEach(function (name) { ChartWebSocket[name] = NativeWebSocket[name]; });
  window.WebSocket = ChartWebSocket;
  Object.defineProperty(window, 'WEBSOCKET_HOST', {
    configurable: true,
    get: function () { return CHART_HOST; },
    set: function () {}
  });
  var connection;
  Object.defineProperty(window, 'WSBackendConnection', {
    configurable: true,
    get: function () { return connection; },
    set: function (value) {
      connection = value;
      if (connection && connection.send) routeReplayToReplayHost(connection);
    }
  });
  function routeReplayToReplayHost(backendConnection) {
    var originalSend = backendConnection.send;
    var replaySessionTimer = null;
    var replayRetryAt = 0;
    function reconnectTo(host) {
      if (backendConnection._suggestedHost === host) return;
      backendConnection._suggestedHost = host;
      backendConnection.disconnect();
      backendConnection.connect();
    }
    function connectToReplayHost() {
      reconnectTo(REPLAY_HOST);
      clearTimeout(replaySessionTimer);
      replaySessionTimer = setTimeout(function () {
        if (!backendConnection.isConnected()) replayRetryAt = Date.now() + REPLAY_SESSION_TIMEOUT_MS;
        reconnectTo(CHART_HOST);
      }, REPLAY_SESSION_TIMEOUT_MS);
    }
    backendConnection.send = function (message) {
      if (typeof message === 'string') {
        var deletesReplay = message.indexOf(REPLAY_DELETE_PREFIX) === 0;
        if (deletesReplay) replayRetryAt = 0;
        if (deletesReplay || message.indexOf(REPLAY_CREATE_PREFIX) === 0) clearTimeout(replaySessionTimer);
        if (message.indexOf(REPLAY_PREFIX) === 0 && backendConnection._suggestedHost === CHART_HOST) {
          if (!deletesReplay && Date.now() >= replayRetryAt) setTimeout(connectToReplayHost, 0);
          return true;
        }
        if (deletesReplay && backendConnection._suggestedHost === REPLAY_HOST) {
          var sent = originalSend.apply(this, arguments);
          setTimeout(function () { reconnectTo(CHART_HOST); }, 0);
          return sent;
        }
      }
      return originalSend.apply(this, arguments);
    };
  }
  var originalParse = JSON.parse;
  JSON.parse = function () {
    var plans = originalParse.apply(this, arguments);
    if (!plans || !plans.free || !plans.free.MULTIPLE_CHARTS) return plans;
    var extended = {};
    var planName;
    for (planName in plans) {
      if (plans[planName] && plans[planName].extends) extended[plans[planName].extends] = true;
    }
    var topPlan = null;
    for (planName in plans) {
      if (!extended[planName] && plans[planName] && plans[planName].extends) topPlan = planName;
    }
    if (!topPlan) return plans;
    function resolvedFeatures(name) {
      var chain = [];
      for (var current = name; current && plans[current] && chain.indexOf(current) < 0; current = plans[current].extends) chain.unshift(current);
      var features = {};
      for (var i = 0; i < chain.length; i++) {
        for (var feature in plans[chain[i]]) {
          if (feature !== 'extends') features[feature] = plans[chain[i]][feature];
        }
      }
      return features;
    }
    var topFeatures = resolvedFeatures(topPlan);
    var unlocked = {};
    for (planName in plans) {
      var planFeatures = resolvedFeatures(planName);
      if (planFeatures.BAR_REPLAY_INTRADAY) serverIntradayReplayPlans[planName] = true;
      var copy = {};
      for (var name in topFeatures) copy[name] = topFeatures[name];
      for (var k = 0; k < SERVER_LIMITED_FEATURES.length; k++) {
        var limited = SERVER_LIMITED_FEATURES[k];
        if (limited in planFeatures) copy[limited] = planFeatures[limited];
        else delete copy[limited];
      }
      unlocked[planName] = copy;
    }
    for (planName in unlocked) plans[planName] = unlocked[planName];
    return plans;
  };
})();
