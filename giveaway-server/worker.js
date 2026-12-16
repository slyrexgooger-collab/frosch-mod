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
    // 204 = Mojang does not know this login. Anything else but 200 (rate limit, outage) is tried twice more.
    for (let i = 0; i < 2 && res.status !== 200 && res.status !== 204; i++) {
      await new Promise((r) => setTimeout(r, 1500));
      res = await fetch(check, { headers: { "User-Agent": "FroschGiveaway/1.0" } });
    }
    if (res.status !== 200) {
      console.log(`not verified: ${name} mojang=${res.status}`);
      return json({ ok: false, reason: res.status === 204 ? "not_verified" : `mojang_${res.status}` }, 403);
    }
    const profile = await res.json();
    uuid = profile.id;
    realName = profile.name;
  }
  if (!/^[0-9a-f]{32}$/.test(uuid)) return json({ ok: false, reason: "bad_uuid" }, 400);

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

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "POST" && url.pathname === "/join") return handleJoin(request, env);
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
