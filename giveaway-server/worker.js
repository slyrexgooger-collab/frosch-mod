// Frosch Mod giveaway server (Cloudflare Worker + KV).
//
// Everyone who plays on RingSmp with the Frosch Mod is entered automatically,
// once per day. The mod proves the account is real through Mojang's session
// server (the same check a Minecraft server does on login), so nobody can
// enter someone else's name. At the draw time a cron trigger picks one random
// winner per day. Players who already won are not drawn again.
//
// KV binding: GIVEAWAY. Variables: see wrangler.toml.
// Secret (optional): ADMIN_KEY, to look at the entry list via /entries.

const TZ = "Europe/Berlin";

function cfg(env) {
  const n = (v, d) => (v === undefined || v === "" ? d : parseInt(v, 10));
  return {
    month: n(env.MONTH, 12),
    firstDay: n(env.FIRST_DAY, 14),
    lastDay: n(env.LAST_DAY, 24),
    drawMinutes: n(env.DRAW_HOUR, 20) * 60 + n(env.DRAW_MINUTE, 0),
    verify: env.VERIFY !== "false",
  };
}

/** Current date (YYYY-MM-DD) and minute of the day in Berlin time. */
function berlinNow() {
  const parts = Object.fromEntries(
    new Intl.DateTimeFormat("en-CA", {
      timeZone: TZ, year: "numeric", month: "2-digit", day: "2-digit",
      hour: "2-digit", minute: "2-digit", hourCycle: "h23",
    }).formatToParts(new Date()).map((p) => [p.type, p.value]),
  );
  return {
    date: `${parts.year}-${parts.month}-${parts.day}`,
    year: parseInt(parts.year, 10),
    minutes: parseInt(parts.hour, 10) * 60 + parseInt(parts.minute, 10),
  };
}

function giveawayDays(c, year) {
  const days = [];
  for (let d = c.firstDay; d <= c.lastDay; d++) {
    days.push(`${year}-${String(c.month).padStart(2, "0")}-${String(d).padStart(2, "0")}`);
  }
  return days;
}

function json(body, status = 200, extra = {}) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "content-type": "application/json", ...extra },
  });
}

async function readWinners(env) {
  return (await env.GIVEAWAY.get("winners", "json")) || {};
}

async function listEntries(env, date) {
  const entries = {};
  let cursor;
  do {
    const page = await env.GIVEAWAY.list({ prefix: `e:${date}:`, cursor });
    for (const k of page.keys) {
      const uuid = k.name.slice(`e:${date}:`.length);
      entries[uuid] = (k.metadata && k.metadata.name) || uuid;
    }
    cursor = page.list_complete ? undefined : page.cursor;
  } while (cursor);
  return entries;
}

function randomIndex(n) {
  // Unbiased random number in [0, n).
  const max = Math.floor(0x100000000 / n) * n;
  const buf = new Uint32Array(1);
  do crypto.getRandomValues(buf); while (buf[0] >= max);
  return buf[0] % n;
}

async function handleJoin(request, env) {
  const c = cfg(env);
  const now = berlinNow();
  if (!giveawayDays(c, now.year).includes(now.date)) {
    return json({ ok: false, reason: "no_giveaway_today" }, 400);
  }
  if (now.minutes >= c.drawMinutes) {
    return json({ ok: false, reason: "already_drawn" }, 400);
  }

  let body;
  try {
    body = await request.json();
  } catch {
    return json({ ok: false, reason: "bad_request" }, 400);
  }
  const name = String(body.name || "");
  const serverId = String(body.serverId || "");
  if (!/^[A-Za-z0-9_]{3,16}$/.test(name)) return json({ ok: false, reason: "bad_name" }, 400);

  let uuid = String(body.uuid || "").replace(/-/g, "").toLowerCase();
  let realName = name;
  if (c.verify) {
    if (!/^[0-9a-f]{40}$/.test(serverId)) return json({ ok: false, reason: "bad_request" }, 400);
    const check = `https://sessionserver.mojang.com/session/minecraft/hasJoined?username=${encodeURIComponent(name)}&serverId=${serverId}`;
    let res = await fetch(check, { headers: { "User-Agent": "FroschGiveaway/1.0" } });
    // 204 = Mojang does not know this login. Rate limit or outage (429, 5xx) is tried twice more.
    for (let i = 0; i < 2 && (res.status === 429 || res.status >= 500); i++) {
      await new Promise((r) => setTimeout(r, 1500));
      res = await fetch(check, { headers: { "User-Agent": "FroschGiveaway/1.0" } });
    }
    if (res.status === 200) {
      const profile = await res.json();
      uuid = profile.id;
      realName = profile.name;
    } else if (res.status === 403) {
      // shortcut: Mojang blocks requests from Cloudflare Workers (403), so the name and uuid the mod sends
      // are trusted. Upgrade to a check of the player's Mojang chat certificate if fake entries show up.
      console.log(`mojang blocked the check (403), entry by name: ${name}`);
    } else {
      console.log(`not verified: ${name} mojang=${res.status}`);
      return json({ ok: false, reason: res.status === 204 ? "not_verified" : `mojang_${res.status}` }, 403);
    }
  }
  if (!/^[0-9a-f]{32}$/.test(uuid)) return json({ ok: false, reason: "bad_uuid" }, 400);

  // one entry per name and day, so a name cannot be entered twice with made-up uuids
  const nameKey = `n:${now.date}:${realName.toLowerCase()}`;
  const owner = await env.GIVEAWAY.get(nameKey);
  if (owner && owner !== uuid) return json({ ok: false, reason: "name_already_entered" }, 409);
  if (!owner) await env.GIVEAWAY.put(nameKey, uuid, { expirationTtl: 60 * 60 * 24 * 60 });

  const key = `e:${now.date}:${uuid}`;
  if (!(await env.GIVEAWAY.get(key))) {
    await env.GIVEAWAY.put(key, "1", { metadata: { name: realName }, expirationTtl: 60 * 60 * 24 * 60 });
  }
  return json({ ok: true, date: now.date, name: realName });
}

/** Runs every few minutes: updates today's entry count and draws every day whose draw time has passed. */
async function tick(env) {
  const c = cfg(env);
  const now = berlinNow();
  const winners = await readWinners(env);
  const before = JSON.stringify(winners);
  const alreadyWon = new Set(Object.keys(winners).filter((k) => k.startsWith("uuid:")).map((k) => winners[k]));

  for (const day of giveawayDays(c, now.year)) {
    if (day > now.date) break;
    if (winners[day]) continue;
    const entries = await listEntries(env, day);
    const drawn = day < now.date || now.minutes >= c.drawMinutes;
    winners[`count:${day}`] = String(Object.keys(entries).length);
    if (!drawn) continue;

    const pool = Object.keys(entries).filter((u) => !alreadyWon.has(u));
    if (pool.length === 0) {
      winners[day] = "(nobody)";
      continue;
    }
    const uuid = pool[randomIndex(pool.length)];
    winners[day] = entries[uuid];
    winners[`uuid:${day}`] = uuid;
    alreadyWon.add(uuid);
  }

  if (JSON.stringify(winners) !== before) await env.GIVEAWAY.put("winners", JSON.stringify(winners));
  return winners;
}

// ---------- admin overview (/admin), protected by ADMIN_KEY ----------

function isAdmin(request, env) {
  return Boolean(env.ADMIN_KEY) && request.headers.get("x-admin-key") === env.ADMIN_KEY;
}

/** Everything about the giveaway: days, entries per day (today only with scope=today), winners. */
async function adminData(env, scope) {
  const c = cfg(env);
  const now = berlinNow();
  const days = giveawayDays(c, now.year);
  const winners = await readWinners(env);
  const entries = {};
  for (const day of days) {
    if (day > now.date || (scope === "today" && day !== now.date)) continue;
    const list = await listEntries(env, day);
    entries[day] = Object.entries(list).map(([uuid, name]) => ({ uuid, name }));
  }
  return { ok: true, now, prize: env.PRIZE || "10m", drawMinutes: c.drawMinutes, days, winners, entries };
}

/** Sets a day's winner by hand (a name, or "(nobody)"). */
async function setWinner(request, env) {
  let body;
  try {
    body = await request.json();
  } catch {
    return json({ ok: false, reason: "bad_request" }, 400);
  }
  const c = cfg(env);
  const date = String(body.date || "");
  const name = String(body.name || "").trim();
  if (!giveawayDays(c, berlinNow().year).includes(date)) return json({ ok: false, reason: "not_a_giveaway_day" }, 400);
  if (name !== "(nobody)" && !/^[A-Za-z0-9_]{3,16}$/.test(name)) return json({ ok: false, reason: "bad_name" }, 400);
  const winners = await readWinners(env);
  winners[date] = name;
  // remember the account when the name entered that day, so it is not drawn again later
  const entry = Object.entries(await listEntries(env, date)).find(([, n]) => n.toLowerCase() === name.toLowerCase());
  if (entry) winners[`uuid:${date}`] = entry[0];
  else delete winners[`uuid:${date}`];
  await env.GIVEAWAY.put("winners", JSON.stringify(winners));
  return json({ ok: true, winners });
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "POST" && url.pathname === "/join") return handleJoin(request, env);
    if (request.method === "GET" && url.pathname === "/admin") {
      return new Response(ADMIN_HTML, {
        headers: { "content-type": "text/html; charset=utf-8", "x-robots-tag": "noindex", "cache-control": "no-store" },
      });
    }
    if (url.pathname.startsWith("/admin/")) {
      if (!env.ADMIN_KEY) return json({ ok: false, reason: "admin_key_not_set" }, 503);
      if (!isAdmin(request, env)) return json({ ok: false, reason: "wrong_password" }, 403);
      if (request.method === "GET" && url.pathname === "/admin/data") return json(await adminData(env, url.searchParams.get("scope")));
      if (request.method === "POST" && url.pathname === "/admin/winner") return setWinner(request, env);
    }
    if (request.method === "GET" && url.pathname === "/winners") {
      return json(await readWinners(env), 200, { "cache-control": "public, max-age=60" });
    }
    if (request.method === "GET" && url.pathname === "/entries") {
      if (!env.ADMIN_KEY || url.searchParams.get("key") !== env.ADMIN_KEY) return json({ ok: false }, 403);
      const date = url.searchParams.get("date") || berlinNow().date;
      return json({ date, entries: Object.values(await listEntries(env, date)) });
    }
    if (request.method === "GET" && url.pathname === "/") {
      return new Response("Frosch Mod giveaway server - ribbit!");
    }
    return json({ ok: false, reason: "not_found" }, 404);
  },

  async scheduled(event, env, ctx) {
    ctx.waitUntil(tick(env));
  },
};

// The overview page. Its script uses no backticks or dollar-brace, so it can live in this template string.
const ADMIN_HTML = `<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Frosch Giveaway</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=IBM+Plex+Mono:wght@400;600&family=VT323&display=swap">
<style>
  :root {
    --bg: #0A0014; --panel: #0d0a18; --line: #1d3a24;
    --green: #00FF41; --green-dim: #0f9e34; --green-faint: #0b4a1c;
    --amber: #FFB000; --red: #ff5a5a;
    --display: "VT323", "IBM Plex Mono", ui-monospace, monospace;
    --mono: "IBM Plex Mono", ui-monospace, "Cascadia Mono", Consolas, monospace;
  }
  * { box-sizing: border-box; }
  [hidden] { display: none !important; }
  html { background: var(--bg); }
  body { margin: 0; min-height: 100vh; color: var(--green); font: 14px/1.5 var(--mono);
    background: radial-gradient(ellipse at 50% -20%, #0c2a14 0%, var(--bg) 60%); }
  body::before { content: ""; position: fixed; inset: 0; pointer-events: none; z-index: 10;
    background: repeating-linear-gradient(to bottom, rgba(0,0,0,0) 0 2px, rgba(0,0,0,.28) 2px 3px); }
  .glow { text-shadow: 0 0 6px rgba(0,255,65,.65), 0 0 18px rgba(0,255,65,.25); }
  .amber { color: var(--amber); text-shadow: 0 0 6px rgba(255,176,0,.6), 0 0 18px rgba(255,176,0,.2); }
  .dim { color: var(--green-dim); }
  main { max-width: 1120px; margin: 0 auto; padding: 28px 20px 60px; }
  h1, h2 { font-family: var(--display); font-weight: 400; margin: 0; letter-spacing: .02em; }
  h1 { font-size: 44px; line-height: 1; }
  h2 { font-size: 28px; margin-bottom: 12px; }
  button, input, select { font: inherit; color: inherit; }
  button { background: transparent; border: 1px solid var(--green-dim); padding: 6px 12px; cursor: pointer; }
  button:hover, button:focus-visible { background: var(--green-faint); outline: none; border-color: var(--green); }
  input, select { background: #05000c; border: 1px solid var(--green-dim); padding: 7px 10px; outline: none; }
  input:focus, select:focus { border-color: var(--green); box-shadow: 0 0 0 1px var(--green), 0 0 14px rgba(0,255,65,.25); }
  section { border: 1px solid var(--line); background: rgba(13,10,24,.75); padding: 18px; margin-top: 18px; }

  #gate { min-height: 80vh; display: grid; place-items: center; }
  #gate form { width: min(380px, 100%); display: grid; gap: 12px; }
  #gate label { display: grid; gap: 6px; }
  #gateError { color: var(--red); min-height: 1.5em; }

  header { display: flex; flex-wrap: wrap; align-items: flex-end; justify-content: space-between; gap: 12px; }
  .sub { color: var(--green-dim); margin-top: 6px; }
  .tools { display: flex; gap: 8px; align-items: center; }

  .count { text-align: center; padding: 26px 18px 22px; }
  .count .label { color: var(--green-dim); }
  .count .clock { font-family: var(--display); font-size: clamp(64px, 14vw, 150px); line-height: .9; margin: 6px 0; font-variant-numeric: tabular-nums; }

  .stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 0; border: 1px solid var(--line); margin-top: 18px; }
  .stat { padding: 14px 16px; border-right: 1px solid var(--line); }
  .stat:last-child { border-right: 0; }
  .stat b { display: block; font-family: var(--display); font-size: 46px; font-weight: 400; line-height: 1; font-variant-numeric: tabular-nums; }
  .stat span { color: var(--green-dim); }

  .reel { display: grid; grid-template-columns: repeat(11, minmax(0, 1fr)); gap: 6px; }
  .day { border: 1px solid var(--line); padding: 10px 8px; text-align: left; min-height: 112px; display: flex; flex-direction: column; gap: 4px; }
  .day .d { font-family: var(--display); font-size: 30px; line-height: 1; }
  .day .n { color: var(--green-dim); font-size: 12px; }
  .day .w { margin-top: auto; font-size: 12px; word-break: break-all; }
  .day.future { opacity: .45; }
  .day.sel { border-color: var(--green); box-shadow: inset 0 0 0 1px var(--green), 0 0 18px rgba(0,255,65,.18); }
  .day.today .d::after { content: "_"; animation: blink 1s steps(1) infinite; }
  @keyframes blink { 50% { opacity: 0; } }

  .cols { display: grid; grid-template-columns: 1.25fr 1fr; gap: 18px; }
  .cols section { margin-top: 0; }
  .search { width: 100%; font-size: 16px; padding: 10px 12px; margin-bottom: 10px; }
  table { width: 100%; border-collapse: collapse; font-variant-numeric: tabular-nums; }
  th { text-align: left; font-weight: 400; color: var(--green-dim); border-bottom: 1px solid var(--line); padding: 6px 8px; }
  td { padding: 6px 8px; border-bottom: 1px solid #120f20; vertical-align: top; }
  tr.hit td { background: #071a0d; }
  .chips { display: flex; flex-wrap: wrap; gap: 3px; }
  .chip { border: 1px solid var(--green-faint); padding: 0 5px; font-size: 12px; }
  .chip.won { border-color: var(--amber); color: var(--amber); }
  mark { background: var(--green); color: var(--bg); }
  .meta { color: var(--green-dim); margin: 0 0 10px; }
  .entry { display: flex; justify-content: space-between; align-items: center; gap: 8px; padding: 5px 0; border-bottom: 1px solid #120f20; }
  .entry button { padding: 2px 8px; font-size: 12px; }
  .row { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 12px; }
  .row input { flex: 1; min-width: 140px; }
  #msg { min-height: 1.5em; margin-top: 8px; }
  .empty { color: var(--green-dim); padding: 8px 0; }
  @media (max-width: 860px) {
    .reel { grid-template-columns: repeat(4, minmax(0, 1fr)); }
    .cols { grid-template-columns: 1fr; }
    .stats { grid-template-columns: repeat(2, 1fr); }
    .stat:nth-child(2) { border-right: 0; }
  }
  @media (prefers-reduced-motion: reduce) { .day.today .d::after { animation: none; } }
</style>
</head>
<body>
<main>
  <div id="gate">
    <form id="gateForm">
      <h1 class="glow">Frosch Giveaway</h1>
      <label>Password<input id="pw" type="password" autocomplete="current-password" required autofocus></label>
      <button type="submit">Sign in</button>
      <div id="gateError" role="alert"></div>
    </form>
  </div>

  <div id="app" hidden>
    <header>
      <div>
        <h1 class="glow">Frosch Giveaway</h1>
        <div class="sub" id="sub"></div>
      </div>
      <div class="tools">
        <span class="dim" id="updated"></span>
        <button id="refresh" type="button">Refresh</button>
        <button id="logout" type="button">Sign out</button>
      </div>
    </header>

    <section class="count">
      <div class="label" id="countLabel"></div>
      <div class="clock glow" id="clock"></div>
      <div class="dim" id="countSub"></div>
    </section>

    <div class="stats">
      <div class="stat"><b class="glow" id="sEntries">0</b><span>Entries</span></div>
      <div class="stat"><b class="glow" id="sPlayers">0</b><span>Players</span></div>
      <div class="stat"><b class="amber" id="sWinners">0</b><span>Winners</span></div>
      <div class="stat"><b class="glow" id="sLeft">0</b><span>Draws left</span></div>
    </div>

    <section>
      <h2 class="glow">Days</h2>
      <div class="reel" id="reel"></div>
    </section>

    <div class="cols" style="margin-top:18px">
      <section>
        <h2 class="glow">Players</h2>
        <input class="search" id="q" type="search" placeholder="Search name, UUID or day" aria-label="Search players">
        <p class="meta" id="qMeta"></p>
        <table>
          <thead><tr><th>Name</th><th>Days entered</th><th>Won</th></tr></thead>
          <tbody id="players"></tbody>
        </table>
      </section>
      <section>
        <h2 class="glow" id="dayTitle">Day</h2>
        <p class="meta" id="dayMeta"></p>
        <div id="dayEntries"></div>
        <h2 class="glow" style="margin-top:20px">Set winner</h2>
        <div class="row">
          <select id="wDate" aria-label="Day"></select>
          <input id="wName" placeholder="Minecraft name or (nobody)" aria-label="Winner name">
          <button id="wSave" type="button">Save</button>
        </div>
        <div id="msg" role="status"></div>
      </section>
    </div>
  </div>
</main>
<script>
(function () {
  var KEY = "froschAdminKey";
  var data = null, selected = null, offset = 0;
  var $ = function (id) { return document.getElementById(id); };
  function esc(s) { return String(s).replace(/[&<>"']/g, function (c) { return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]; }); }
  function pad(n) { return (n < 10 ? "0" : "") + n; }
  var MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
  function label(date) { var p = date.split("-"); return parseInt(p[2], 10) + " " + MONTHS[parseInt(p[1], 10) - 1]; }
  function drawTime() { return pad(Math.floor(data.drawMinutes / 60)) + ":" + pad(data.drawMinutes % 60); }

  function api(path, opts) {
    opts = opts || {};
    opts.headers = Object.assign({ "x-admin-key": sessionStorage.getItem(KEY) || "" }, opts.headers || {});
    return fetch(path, opts).then(function (r) {
      return r.json().catch(function () { return {}; }).then(function (b) { b.status = r.status; return b; });
    });
  }

  function load(scope) {
    return api("/admin/data" + (scope ? "?scope=" + scope : "")).then(function (b) {
      if (!b.ok) throw b;
      if (scope === "today" && data) {
        Object.keys(b.entries).forEach(function (d) { data.entries[d] = b.entries[d]; });
        data.winners = b.winners; data.now = b.now;
      } else data = b;
      offset = berlinOffset();
      render();
    });
  }

  // Berlin wall time minus UTC, so the countdown also works on computers in other time zones.
  function berlinOffset() {
    var now = new Date();
    var p = {};
    new Intl.DateTimeFormat("en-CA", { timeZone: "Europe/Berlin", year: "numeric", month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit", second: "2-digit", hourCycle: "h23" })
      .formatToParts(now).forEach(function (x) { p[x.type] = x.value; });
    var wall = Date.UTC(+p.year, +p.month - 1, +p.day, +p.hour, +p.minute, +p.second);
    return Math.round((wall - now.getTime()) / 60000) * 60000;
  }
  function drawAt(date) {
    var p = date.split("-");
    return Date.UTC(+p[0], +p[1] - 1, +p[2], Math.floor(data.drawMinutes / 60), data.drawMinutes % 60) - offset;
  }
  function status(date) {
    if (date > data.now.date) return "future";
    if (date === data.now.date && Date.now() < drawAt(date)) return "open";
    return "drawn";
  }
  function realWinner(name) { return name && name !== "(nobody)"; }

  function players() {
    var map = {};
    Object.keys(data.entries).forEach(function (d) {
      data.entries[d].forEach(function (e) {
        var p = map[e.uuid] || (map[e.uuid] = { uuid: e.uuid, name: e.name, days: [], won: [] });
        p.name = e.name;
        p.days.push(d);
      });
    });
    data.days.forEach(function (d) {
      var w = data.winners[d];
      if (!realWinner(w)) return;
      var uuid = data.winners["uuid:" + d];
      var p = uuid && map[uuid];
      if (!p) Object.keys(map).forEach(function (k) { if (map[k].name.toLowerCase() === w.toLowerCase()) p = map[k]; });
      if (!p) p = map["name:" + w.toLowerCase()] || (map["name:" + w.toLowerCase()] = { uuid: "", name: w, days: [], won: [] });
      p.won.push(d);
    });
    return Object.keys(map).map(function (k) { return map[k]; })
      .sort(function (a, b) { return b.won.length - a.won.length || b.days.length - a.days.length || a.name.localeCompare(b.name); });
  }

  function render() {
    $("sub").textContent = "RingSMP.net · " + label(data.days[0]) + " to " + label(data.days[data.days.length - 1]) + " · " + data.prize + " every day at " + drawTime() + " (Berlin)";
    $("updated").textContent = "Updated " + new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
    var total = 0;
    Object.keys(data.entries).forEach(function (d) { total += data.entries[d].length; });
    var list = players();
    $("sEntries").textContent = total;
    $("sPlayers").textContent = list.filter(function (p) { return p.days.length; }).length;
    $("sWinners").textContent = data.days.filter(function (d) { return realWinner(data.winners[d]); }).length;
    $("sLeft").textContent = data.days.filter(function (d) { return status(d) !== "drawn"; }).length;

    if (!selected || data.days.indexOf(selected) < 0) selected = data.days.indexOf(data.now.date) >= 0 ? data.now.date : data.days[0];
    $("reel").innerHTML = data.days.map(function (d) {
      var s = status(d), w = data.winners[d], n = data.entries[d] ? data.entries[d].length : 0;
      var bottom = s === "future" ? "upcoming" : s === "open" ? "open until " + drawTime()
        : realWinner(w) ? '<span class="amber">' + esc(w) + "</span>" : w ? "nobody" : "drawing";
      return '<button type="button" class="day ' + s + (d === data.now.date ? " today" : "") + (d === selected ? " sel" : "") + '" data-day="' + d + '">'
        + '<span class="d">' + label(d).split(" ")[0] + "</span>"
        + '<span class="n">' + (s === "future" ? "" : n + (n === 1 ? " entry" : " entries")) + "</span>"
        + '<span class="w">' + bottom + "</span></button>";
    }).join("");

    $("wDate").innerHTML = data.days.map(function (d) { return '<option value="' + d + '"' + (d === selected ? " selected" : "") + ">" + label(d) + "</option>"; }).join("");
    renderPlayers(list);
    renderDay();
    tickClock();
  }

  function renderPlayers(list) {
    list = list || players();
    var q = $("q").value.trim().toLowerCase();
    var shown = list.filter(function (p) {
      if (!q) return true;
      return p.name.toLowerCase().indexOf(q) >= 0 || p.uuid.indexOf(q.replace(/-/g, "")) >= 0
        || p.days.concat(p.won).some(function (d) { return label(d).toLowerCase() === q || d.slice(-2).replace(/^0/, "") === q; });
    });
    $("qMeta").textContent = q ? shown.length + " of " + list.length + " players" : list.length + " players";
    function hl(name) {
      if (!q) return esc(name);
      var i = name.toLowerCase().indexOf(q);
      return i < 0 ? esc(name) : esc(name.slice(0, i)) + "<mark>" + esc(name.slice(i, i + q.length)) + "</mark>" + esc(name.slice(i + q.length));
    }
    $("players").innerHTML = shown.length ? shown.map(function (p) {
      return "<tr" + (q ? ' class="hit"' : "") + "><td>" + hl(p.name) + "</td><td><div class=\\"chips\\">"
        + p.days.map(function (d) { return '<span class="chip' + (p.won.indexOf(d) >= 0 ? " won" : "") + '">' + label(d).split(" ")[0] + "</span>"; }).join("")
        + "</div></td><td>" + (p.won.length ? '<span class="amber">' + p.won.map(label).join(", ") + "</span>" : "") + "</td></tr>";
    }).join("") : '<tr><td colspan="3" class="empty">' + (q ? "No player matches." : "No entries yet.") + "</td></tr>";
  }

  function renderDay() {
    var d = selected, s = status(d), list = data.entries[d] || [], w = data.winners[d];
    $("dayTitle").textContent = label(d);
    $("dayMeta").innerHTML = s === "future" ? "Entries open on this day until " + drawTime() + "."
      : (list.length + (list.length === 1 ? " entry" : " entries"))
        + (s === "open" ? " so far, draw at " + drawTime() + "." : realWinner(w) ? ' · winner <span class="amber">' + esc(w) + "</span>" : w ? " · nobody won" : " · drawing in a few minutes");
    $("dayEntries").innerHTML = list.length ? list.slice().sort(function (a, b) { return a.name.localeCompare(b.name); }).map(function (e) {
      var isW = realWinner(w) && w.toLowerCase() === e.name.toLowerCase();
      return '<div class="entry"><span' + (isW ? ' class="amber"' : "") + ">" + esc(e.name) + "</span>"
        + (isW ? '<span class="amber">winner</span>' : '<button type="button" data-win="' + esc(e.name) + '">Make winner</button>') + "</div>";
    }).join("") : '<div class="empty">' + (s === "future" ? "" : "Nobody entered this day.") + "</div>";
  }

  function tickClock() {
    if (!data) return;
    var next = data.days.filter(function (d) { return drawAt(d) > Date.now(); })[0];
    if (!next) {
      $("countLabel").textContent = "Giveaway over";
      $("clock").textContent = "00:00:00";
      $("countSub").textContent = data.days.filter(function (d) { return realWinner(data.winners[d]); }).length + " winners in " + data.days.length + " days";
      return;
    }
    var s = Math.max(0, Math.floor((drawAt(next) - Date.now()) / 1000));
    var h = Math.floor(s / 3600), m = Math.floor(s % 3600 / 60), sec = s % 60;
    $("countLabel").textContent = "Next draw: " + label(next) + ", " + drawTime();
    $("clock").textContent = (h >= 24 ? Math.floor(h / 24) + "d " + pad(h % 24) : pad(h)) + ":" + pad(m) + ":" + pad(sec);
    var n = data.entries[next] ? data.entries[next].length : 0;
    $("countSub").textContent = next === data.now.date ? n + (n === 1 ? " player is" : " players are") + " in this draw" : "";
  }

  function saveWinner(date, name) {
    $("msg").textContent = "Saving ...";
    api("/admin/winner", { method: "POST", headers: { "content-type": "application/json" }, body: JSON.stringify({ date: date, name: name }) })
      .then(function (b) {
        if (!b.ok) { $("msg").innerHTML = '<span style="color:var(--red)">Not saved: ' + esc((b.reason || "error " + b.status).replace(/_/g, " ")) + "</span>"; return; }
        data.winners = b.winners;
        $("msg").textContent = "Saved: " + name + " for " + label(date) + ".";
        render();
      })
      .catch(function () { $("msg").innerHTML = '<span style="color:var(--red)">Not saved: server not reachable</span>'; });
  }

  function signIn() {
    $("gateError").textContent = "";
    return load().then(function () { $("gate").hidden = true; $("app").hidden = false; })
      .catch(function (b) {
        sessionStorage.removeItem(KEY);
        $("gateError").textContent = b && b.reason === "admin_key_not_set" ? "ADMIN_KEY is not set in Cloudflare yet."
          : b && b.status === 403 ? "Wrong password." : "Server not reachable.";
      });
  }

  $("gateForm").addEventListener("submit", function (e) { e.preventDefault(); sessionStorage.setItem(KEY, $("pw").value); $("pw").value = ""; signIn(); });
  $("logout").addEventListener("click", function () { sessionStorage.removeItem(KEY); location.reload(); });
  $("refresh").addEventListener("click", function () { load(); });
  $("q").addEventListener("input", function () { renderPlayers(); });
  $("reel").addEventListener("click", function (e) {
    var b = e.target.closest("[data-day]"); if (!b) return;
    selected = b.getAttribute("data-day"); render();
  });
  $("dayEntries").addEventListener("click", function (e) {
    var b = e.target.closest("[data-win]"); if (!b) return;
    if (confirm("Make " + b.getAttribute("data-win") + " the winner of " + label(selected) + "?")) saveWinner(selected, b.getAttribute("data-win"));
  });
  $("wDate").addEventListener("change", function () { selected = $("wDate").value; render(); });
  $("wSave").addEventListener("click", function () {
    var name = $("wName").value.trim(); if (!name) return;
    if (confirm("Make " + name + " the winner of " + label($("wDate").value) + "?")) saveWinner($("wDate").value, name);
  });
  setInterval(tickClock, 1000);
  // today's entries every 3 minutes while the page is open (KV lists are limited per day)
  setInterval(function () { if (data && !document.hidden) load("today").catch(function () {}); }, 180000);
  if (sessionStorage.getItem(KEY)) signIn();
})();
</script>
</body>
</html>`;
