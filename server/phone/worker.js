// Frog-Phone server (Cloudflare Worker + one Durable Object): friends, messages, calls, online games,
// leaderboards and emotes. The Frosch Mod keeps one WebSocket open to it.
//
// What is stored: account ids, who is a friend of whom, groups, running games, best scores, and messages
// until they are delivered (at most 30 days). Voice and video are only passed on and never stored.

import { DurableObject } from "cloudflare:workers";

const DAY = 86400_000;
/** Messages that nobody picked up, invitations nobody answered and finished games are deleted after so long. */
const KEEP = 30 * DAY;
const MAX_TEXT = 500, MAX_PICTURE = 90_000, MAX_FRIENDS = 200, MAX_GROUP = 16, MAX_CALL = 8, MAX_GAMES = 30;

const UUID = /^[0-9a-f]{32}$/, ID = /^[a-z0-9]{6,16}$/, KIND = /^[a-z0-9]{2,12}$/;

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname !== "/live") return new Response("Frog-Phone server - ribbit!");
    if (request.headers.get("Upgrade") !== "websocket") return new Response("This address is for the Frosch Mod.", { status: 426 });
    // everybody talks to the same object, so nobody has to be searched. shortcut: enough for some hundred players
    // at the same time; with more of them give every call its own object
    return env.HUB.get(env.HUB.idFromName("main"), { locationHint: "weur" }).fetch(request);
  },
};

// ---------- who is it ----------

// Mojang's player certificate keys (api.minecraftservices.com/publickeys, "playerCertificateKeys").
// shortcut: copied in by hand on 2026-12-18; if Mojang adds a key, add it here.
const MOJANG_CERT_KEYS = [
  "MIICIjANBgkqhkiG9w0BAQEFAAOCAg8AMIICCgKCAgEAylB4B6m5lz7jwrcFz6Fd/fnfUhcvlxsTSn5kIK/2aGG1C3kMy4VjhwlxF6BFUSnfxhNswPjh3ZitkBxEAFY25uzkJFRwHwVA9mdwjashXILtR6OqdLXXFVyUPIURLOSWqGNBtb08EN5fMnG8iFLgEJIBMxs9BvF3s3/FhuHyPKiVTZmXY0WY4ZyYqvoKR+XjaTRPPvBsDa4WI2u1zxXMeHlodT3lnCzVvyOYBLXL6CJgByuOxccJ8hnXfF9yY4F0aeL080Jz/3+EBNG8RO4ByhtBf4Ny8NQ6stWsjfeUIvH7bU/4zCYcYOq4WrInXHqS8qruDmIl7P5XXGcabuzQstPf/h2CRAUpP/PlHXcMlvewjmGU6MfDK+lifScNYwjPxRo4nKTGFZf/0aqHCh/EAsQyLKrOIYRE0lDG3bzBh8ogIMLAugsAfBb6M3mqCqKaTMAf/VAjh5FFJnjS+7bE+bZEV0qwax1CEoPPJL1fIQjOS8zj086gjpGRCtSy9+bTPTfTR/SJ+VUB5G2IeCItkNHpJX2ygojFZ9n5Fnj7R9ZnOM+L8nyIjPu3aePvtcrXlyLhH/hvOfIOjPxOlqW+O5QwSFP4OEcyLAUgDdUgyW36Z5mB285uKW/ighzZsOTevVUG2QwDItObIV6i8RCxFbN2oDHyPaO5j1tTaBNyVt8CAwEAAQ==",
  "MIICIjANBgkqhkiG9w0BAQEFAAOCAg8AMIICCgKCAgEAt4t9NPuu7cktclnaH7eZj0omkLcJHeLz5MKsyJEntHZ0INtuBjSSul3Pp3pBeJN8k3ADdcdBLUN90bcAi7WsQqTx3Ft363q3W7TbM8j2iTEdp/0uVspoRt/DP1tkaWFs/w2WwUv9jbVoBUzfUc4pSTIxRwdjmqjZQfvjwKNDbOx3IhP2H0WXodbISejPi1wBZqNW4m1rnZAXp/EpUguxA8mobCa4vUCBkyFDyXdl69/wUSJHyCPmgcMJ364OlAhIqtwVPShBZObvrK/f0BYk6ShJD3N7TFDatSYsIIdcTKRknaIm91s+EsMrdB9U4Yw+ZJ/pyCB4S3vk8zfDCnb0DWIxYH3/EMzaxl77djmTmMzi/JDITup5z3jfWtRZmrAhU2/+W5IO5hEpo3/bCS9PXIY5xb41Lmp2ZO8dXKtyD66Chchy0W129n8vPl2GIruOdrxsjZAHnneyAb9jm0uaGaphwnEnuecX/qgHY6ZMtayvLLsPst8PO6R1vufMy8WqjK+j7LnC1krL7CPDg0NEhyQTmw5l+NCNjSlvB1juM9V4PARg0bYCOkGXm7ydRCjSSH8CJXZpwnd5cBB5WKAX3KPzutRgMi/LFwNSMZzFuUyXaYOZPpD259yqph1LmGqegEdDriACVU+dVEONFMm8eIuBofe7ljmsAFKW9BINwK0CAwEAAQ==",
];

const b64bytes = (s) => Uint8Array.from(atob(s), (ch) => ch.charCodeAt(0));

async function rsaVerify(spki, hash, signature, data) {
  try {
    const key = await crypto.subtle.importKey("spki", spki, { name: "RSASSA-PKCS1-v1_5", hash }, false, ["verify"]);
    return await crypto.subtle.verify("RSASSA-PKCS1-v1_5", key, signature, data);
  } catch {
    return false;
  }
}

/**
 * Proves who sent something, without asking Mojang (Mojang blocks Cloudflare): every player gets a key pair from
 * Mojang for chat signing, and Mojang signs the public half together with the account id. We check Mojang's
 * signature, then the player's signature over "kind|uuid|what|time". The same as in ../worker.js.
 */
async function verifyPlayer(b, kind, what, keys) {
  const uuid = String(b.uuid || "").toLowerCase();
  const expiresAt = Number(b.expiresAt);
  const time = Number(b.time);
  if (!UUID.test(uuid) || !Number.isSafeInteger(expiresAt) || !Number.isSafeInteger(time)) return false;
  if (expiresAt < Date.now() || Math.abs(Date.now() - time) > 5 * 60 * 1000) return false;
  let key, keySig, sig;
  try {
    key = b64bytes(String(b.key));
    keySig = b64bytes(String(b.keySig));
    sig = b64bytes(String(b.sig));
  } catch {
    return false;
  }
  // the bytes Mojang signed: account id (16 bytes), expiry in ms (8 bytes, big endian), public key
  const signed = new Uint8Array(24 + key.length);
  const view = new DataView(signed.buffer);
  for (let i = 0; i < 16; i++) signed[i] = parseInt(uuid.substr(i * 2, 2), 16);
  view.setBigInt64(16, BigInt(expiresAt));
  signed.set(key, 24);
  let mojangOk = false;
  for (const k of keys) {
    if (await rsaVerify(b64bytes(k), "SHA-1", keySig, signed)) { mojangOk = true; break; }
  }
  if (!mojangOk) return false;
  return rsaVerify(key, "SHA-256", sig, new TextEncoder().encode(`${kind}|${uuid}|${what}|${time}`));
}

const randomId = (n = 10) => Array.from(crypto.getRandomValues(new Uint8Array(n)), (v) => "abcdefghijklmnopqrstuvwxyz234567"[v & 31]).join("");
/** Takes out line breaks and signs nobody can see. */
const clean = (s, max) => String(s ?? "").replace(/[\u0000-\u001f\u007f\u00a7\u200b-\u200f\u2028-\u202e\u2060-\u2069]/g, "").trim().slice(0, max);
const isList = (v, max) => Array.isArray(v) && v.length > 0 && v.length <= max && v.every((u) => UUID.test(u));

// ---------- the object everybody is connected to ----------

const ASKED = 1, FRIENDS = 2, BLOCKED = 3;
const INVITED = 0, RUNS = 1, OVER = 2;

/**
 * A peer is one connection: ws, u (account id), c (the call it is in), s (its number in the call), r (the call that
 * rings), v (rings with video), mic, cam, see (wants to see videos). All of this also lies in the attachment of the
 * socket, because the object sleeps when nothing happens and forgets everything else.
 */
export class Hub extends DurableObject {
  constructor(ctx, env) {
    super(ctx, env);
    this.sql = ctx.storage.sql;
    for (const s of [
      "users (u TEXT PRIMARY KEY, seen INTEGER, hide INTEGER DEFAULT 0, card TEXT DEFAULT '') WITHOUT ROWID",
      "links (a TEXT, b TEXT, s INTEGER, PRIMARY KEY (a, b)) WITHOUT ROWID",
      "groups (id TEXT PRIMARY KEY, name TEXT) WITHOUT ROWID",
      "members (g TEXT, u TEXT, PRIMARY KEY (g, u)) WITHOUT ROWID",
      "inbox (n INTEGER PRIMARY KEY AUTOINCREMENT, u TEXT, body TEXT, at INTEGER)",
      "games (id TEXT PRIMARY KEY, k TEXT, o TEXT, a TEXT, b TEXT, mv TEXT, s INTEGER, w TEXT, d TEXT, at INTEGER) WITHOUT ROWID",
      "scores (g TEXT, u TEXT, v INTEGER, PRIMARY KEY (g, u)) WITHOUT ROWID",
      "records (g TEXT, u TEXT, w INTEGER, l INTEGER, d INTEGER, PRIMARY KEY (g, u)) WITHOUT ROWID",
    ]) this.sql.exec(`CREATE TABLE IF NOT EXISTS ${s}`);
    this.sql.exec("CREATE INDEX IF NOT EXISTS inbox_u ON inbox (u)");
    this.sql.exec("CREATE INDEX IF NOT EXISTS links_b ON links (b)");
    this.sql.exec("CREATE INDEX IF NOT EXISTS members_u ON members (u)");
    this.peers = new Map();
    this.online = new Map();
    for (const ws of ctx.getWebSockets()) {
      const p = { ...ws.deserializeAttachment(), ws };
      this.peers.set(ws, p);
      if (p.u) this.online.set(p.u, p);
    }
    ctx.setWebSocketAutoResponse(new WebSocketRequestResponsePair("ping", "pong"));
    ctx.blockConcurrencyWhile(async () => {
      if ((await ctx.storage.getAlarm()) === null) await ctx.storage.setAlarm(Date.now() + DAY);
    });
  }

  async fetch() {
    const [client, server] = Object.values(new WebSocketPair());
    this.ctx.acceptWebSocket(server);
    const p = { ws: server, nonce: randomId(16) };
    this.peers.set(server, p);
    this.save(p);
    this.send(p, { t: "hi", n: p.nonce });
    return new Response(null, { status: 101, webSocket: client });
  }

  /** Once a day: throws away what is too old. */
  async alarm() {
    const old = Date.now() - KEEP;
    this.sql.exec("DELETE FROM inbox WHERE at < ?", old);
    this.sql.exec("DELETE FROM games WHERE at < ?", old);
    await this.ctx.storage.setAlarm(Date.now() + DAY);
  }

  // ---------- sockets ----------

  save(p) {
    const { ws, tokens, bytes, last, ...keep } = p;
    ws.serializeAttachment(keep);
  }

  send(p, o) {
    try {
      p.ws.send(JSON.stringify(o));
    } catch { /* it is just closing */ }
  }

  /** To somebody who is online. False if they are not. */
  tell(u, o) {
    const p = this.online.get(u);
    if (p) this.send(p, o);
    return !!p;
  }

  /** Something that must not get lost: it waits until the mod says that it has it. */
  deliver(u, o) {
    const n = this.sql.exec("INSERT INTO inbox (u, body, at) VALUES (?, ?, ?) RETURNING n", u, JSON.stringify(o), Date.now()).one().n;
    this.tell(u, { ...o, n });
  }

  async webSocketMessage(ws, message) {
    const p = this.peers.get(ws);
    if (!p) return ws.close(4000, "unknown");
    if (typeof message !== "string") return this.media(p, message);
    if (message === "ping") return;
    if (message.length > MAX_PICTURE + 4000) return;
    let m;
    try {
      m = JSON.parse(message);
    } catch {
      return;
    }
    if (!m || typeof m.t !== "string") return;
    if (!p.u) {
      if (m.t === "hello") await this.hello(p, m);
      return;
    }
    if (!this.allowed(p, m.t)) return this.send(p, { t: "no", of: m.t, why: "slow" });
    const handler = HANDLERS[m.t];
    const why = handler && handler.call(this, p, m);
    if (typeof why === "string") this.send(p, { t: "no", of: m.t, why, id: m.id, u: m.u });
  }

  /** Nobody can flood the server: 40 messages at once, then 6 every second. */
  allowed(p) {
    const now = Date.now();
    p.tokens = Math.min(40, (p.tokens ?? 40) + ((now - (p.last ?? now)) / 1000) * 6);
    p.last = now;
    if (p.tokens < 1) return false;
    p.tokens--;
    return true;
  }

  webSocketClose(ws) {
    this.gone(ws);
  }

  webSocketError(ws) {
    this.gone(ws);
  }

  gone(ws) {
    const p = this.peers.get(ws);
    this.peers.delete(ws);
    if (!p?.u) return;
    this.leaveCall(p);
    this.stopRinging(p);
    if (this.online.get(p.u) !== p) return;
    this.online.delete(p.u);
    const seen = Date.now();
    this.sql.exec("UPDATE users SET seen = ? WHERE u = ?", seen, p.u);
    if (!p.hide) for (const f of this.friends(p.u)) this.tell(f, { t: "off", u: p.u, at: seen });
  }

  async hello(p, m) {
    const uuid = String(m.uuid || "").toLowerCase();
    const test = this.env.TEST === "1";
    const keys = test && this.env.TEST_KEY ? [...MOJANG_CERT_KEYS, this.env.TEST_KEY] : MOJANG_CERT_KEYS;
    const ok = test && m.test && UUID.test(uuid) ? true : await verifyPlayer(m, "frosch-phone", p.nonce, keys);
    if (!ok) {
      this.send(p, { t: "no", of: "hello", why: "not_verified" });
      return p.ws.close(4003, "not verified");
    }
    // the same account somewhere else: the newer one stays
    const old = this.online.get(uuid);
    if (old) {
      this.send(old, { t: "no", of: "hello", why: "elsewhere" });
      this.gone(old.ws);
      old.ws.close(4001, "elsewhere");
    }
    delete p.nonce;
    p.u = uuid;
    this.sql.exec("INSERT INTO users (u, seen) VALUES (?, ?) ON CONFLICT (u) DO UPDATE SET seen = excluded.seen", uuid, Date.now());
    const me = this.sql.exec("SELECT hide, card FROM users WHERE u = ?", uuid).one();
    p.hide = me.hide;
    this.save(p);
    this.online.set(uuid, p);
    const friends = this.sql.exec("SELECT l.b AS u, l.s AS s, u.seen AS seen, u.hide AS hide FROM links l LEFT JOIN users u ON u.u = l.b WHERE l.a = ?", uuid).toArray()
      .map((f) => ({ u: f.u, s: ["", "asked", "friend", "blocked"][f.s], ...(f.s === FRIENDS && !f.hide ? { on: this.online.has(f.u), at: f.seen || 0 } : {}) }));
    for (const r of this.sql.exec("SELECT a FROM links WHERE b = ? AND s = ?", uuid, ASKED)) friends.push({ u: r.a, s: "asks" });
    this.send(p, {
      t: "welcome",
      hide: !!me.hide,
      friends,
      groups: this.sql.exec("SELECT g FROM members WHERE u = ?", uuid).toArray().map((r) => this.group(r.g)).filter(Boolean),
      games: this.sql.exec("SELECT * FROM games WHERE a = ? OR b = ?", uuid, uuid).toArray().map(gameOut),
      cards: Object.fromEntries(this.sql.exec("SELECT u, card FROM users WHERE card <> ''").toArray().map((r) => [r.u, r.card])),
    });
    for (const r of this.sql.exec("SELECT n, body FROM inbox WHERE u = ? ORDER BY n", uuid)) this.send(p, { ...JSON.parse(r.body), n: r.n });
    if (!p.hide) for (const f of this.friends(uuid)) this.tell(f, { t: "on", u: uuid });
  }

  // ---------- friends and groups ----------

  link(a, b) {
    return this.sql.exec("SELECT s FROM links WHERE a = ? AND b = ?", a, b).toArray()[0]?.s || 0;
  }

  setLink(a, b, s) {
    if (s) this.sql.exec("INSERT INTO links (a, b, s) VALUES (?, ?, ?) ON CONFLICT (a, b) DO UPDATE SET s = excluded.s", a, b, s);
    else this.sql.exec("DELETE FROM links WHERE a = ? AND b = ?", a, b);
  }

  friends(u) {
    return this.sql.exec("SELECT b FROM links WHERE a = ? AND s = ?", u, FRIENDS).toArray().map((r) => r.b);
  }

  befriend(a, b) {
    this.setLink(a, b, FRIENDS);
    this.setLink(b, a, FRIENDS);
    for (const [me, other] of [[a, b], [b, a]]) {
      const row = this.sql.exec("SELECT seen, hide FROM users WHERE u = ?", other).toArray()[0];
      this.tell(me, { t: "friend", u: other, s: "friend", ...(row && !row.hide ? { on: this.online.has(other), at: row.seen } : {}) });
    }
  }

  group(id) {
    const g = this.sql.exec("SELECT id, name FROM groups WHERE id = ?", id).toArray()[0];
    return g && { id: g.id, name: g.name, m: this.members(id) };
  }

  members(id) {
    return this.sql.exec("SELECT u FROM members WHERE g = ?", id).toArray().map((r) => r.u);
  }

  /** Who gets a message to a chat: the other one, or everybody in the group. Null if it is none of your chats. */
  receivers(p, to) {
    if (UUID.test(to)) return this.link(p.u, to) === FRIENDS ? [to] : null;
    if (!/^g[a-z0-9]{6,16}$/.test(String(to))) return null;
    const all = this.members(to);
    return all.includes(p.u) ? all.filter((u) => u !== p.u) : null;
  }

  // ---------- calls ----------

  inCall(id) {
    return [...this.online.values()].filter((p) => p.c === id).sort((a, b) => a.s - b.s);
  }

  rung(id) {
    return [...this.online.values()].filter((p) => p.r === id);
  }

  callState(id) {
    const all = this.inCall(id), rings = this.rung(id);
    const state = { t: "call", id, m: [...all.map((p) => ({ u: p.u, s: p.s, mic: !!p.mic, cam: p.cam || 0, see: !!p.see })), ...rings.map((p) => ({ u: p.u, s: -1 }))] };
    for (const p of all) this.send(p, state);
  }

  /** Lets the phones of some friends ring. */
  ring(p, to, video) {
    let room = MAX_CALL - this.inCall(p.c).length - this.rung(p.c).length;
    for (const u of new Set(to)) {
      if (this.link(p.u, u) !== FRIENDS || room <= 0) continue;
      const q = this.online.get(u);
      if (q && q.c === p.c) continue;
      if (!q || q.c || q.r) {
        this.send(p, { t: "call.no", id: p.c, u, why: q ? "busy" : "offline" });
        this.deliver(u, { t: "missed", u: p.u, v: !!video, at: Date.now() });
        continue;
      }
      room--;
      q.r = p.c;
      this.save(q);
      this.send(q, { t: "ring", id: p.c, u: p.u, v: !!video, m: this.inCall(p.c).map((o) => o.u) });
    }
  }

  stopRinging(p) {
    if (!p.r) return;
    const id = p.r;
    delete p.r;
    this.save(p);
    this.checkCall(id);
  }

  leaveCall(p) {
    if (!p.c) return;
    const id = p.c;
    delete p.c;
    delete p.s;
    p.mic = false;
    p.cam = 0;
    this.save(p);
    this.checkCall(id);
  }

  /** Tells everybody who is there now. A call ends when nobody is left to talk to. */
  checkCall(id) {
    const all = this.inCall(id), rings = this.rung(id);
    if (all.length + rings.length > 1 && all.length > 0) return this.callState(id);
    for (const p of all) {
      delete p.c;
      delete p.s;
      this.save(p);
      this.send(p, { t: "call.end", id });
    }
    for (const p of rings) {
      delete p.r;
      this.save(p);
      this.send(p, { t: "call.end", id });
    }
  }

  /** Voice, video and movements: [kind, ...]. The others get [number of the sender, kind, ...]. */
  media(p, data) {
    if (!p.c || data.byteLength < 2 || data.byteLength > 60_000) return;
    const now = Date.now();
    // at most 160 KB every second for one player
    p.bytes = Math.min(320_000, (p.bytes ?? 320_000) + ((now - (p.heard ?? now)) / 1000) * 160_000);
    p.heard = now;
    if (p.bytes < data.byteLength) return;
    p.bytes -= data.byteLength;
    const from = new Uint8Array(data), out = new Uint8Array(from.length + 1);
    out[0] = p.s;
    out.set(from, 1);
    const picture = from[0] === 2;
    for (const q of this.online.values()) {
      if (q.c !== p.c || q === p || picture && !q.see) continue;
      try {
        q.ws.send(out);
      } catch { /* it is just closing */ }
    }
  }

  // ---------- games ----------

  game(p, id) {
    const g = ID.test(String(id)) && this.sql.exec("SELECT * FROM games WHERE id = ?", id).toArray()[0];
    return g && (g.a === p.u || g.b === p.u) ? g : null;
  }

  tellGame(id) {
    const g = this.sql.exec("SELECT * FROM games WHERE id = ?", id).toArray()[0];
    if (g) for (const u of [g.a, g.b]) this.tell(u, { t: "game", g: gameOut(g) });
  }

  count(g, winner) {
    for (const u of [g.a, g.b]) {
      const add = winner === "draw" ? [0, 0, 1] : u === winner ? [1, 0, 0] : [0, 1, 0];
      this.sql.exec("INSERT INTO records (g, u, w, l, d) VALUES (?, ?, ?, ?, ?) ON CONFLICT (g, u) DO UPDATE SET w = w + excluded.w, l = l + excluded.l, d = d + excluded.d", g.k, u, ...add);
    }
    this.sql.exec("UPDATE games SET s = ?, w = ?, at = ? WHERE id = ?", OVER, winner, Date.now(), g.id);
  }
}

/** a begins. mv are the moves with spaces between them, each with an a or b in front; w is the winner or "draw". */
const gameOut = (g) => ({ id: g.id, k: g.k, o: g.o, a: g.a, b: g.b, mv: g.mv, s: g.s, w: g.w || "", at: g.at });

/** Every message the mod can send. A handler returns why it did not work, or nothing. "this" is the hub, p who sent it. */
const HANDLERS = {
  // ----- you -----

  /** Whether friends see that you are online. */
  hide(p, m) {
    if (!!p.hide === !!m.on) return;
    p.hide = m.on ? 1 : 0;
    this.save(p);
    this.sql.exec("UPDATE users SET hide = ? WHERE u = ?", p.hide, p.u);
    for (const f of this.friends(p.u)) this.tell(f, p.hide ? { t: "off", u: p.u, at: 0 } : { t: "on", u: p.u });
  },

  /** How your name tag looks. Everybody gets it, so the server never learns who is near whom. */
  card(p, m) {
    const x = String(m.x ?? "");
    if (!/^[a-z0-9:,._-]{0,60}$/.test(x)) return "bad";
    this.sql.exec("UPDATE users SET card = ? WHERE u = ?", x, p.u);
    for (const q of this.online.values()) if (q !== p) this.send(q, { t: "card", u: p.u, x });
  },

  /** Deletes everything the server knows about you. */
  wipe(p) {
    for (const u of [...this.friends(p.u), ...this.sql.exec("SELECT b FROM links WHERE a = ? AND s = 1", p.u).toArray().map((r) => r.b)]) this.tell(u, { t: "friend", u: p.u, s: "none" });
    for (const g of this.sql.exec("SELECT id, a, b FROM games WHERE a = ?1 OR b = ?1", p.u).toArray()) this.tell(g.a === p.u ? g.b : g.a, { t: "game.gone", id: g.id, by: p.u });
    const groups = this.sql.exec("SELECT g FROM members WHERE u = ?", p.u).toArray().map((r) => r.g);
    for (const s of ["users WHERE u = ?1", "links WHERE a = ?1 OR b = ?1", "members WHERE u = ?1", "inbox WHERE u = ?1", "games WHERE a = ?1 OR b = ?1", "scores WHERE u = ?1", "records WHERE u = ?1"])
      this.sql.exec(`DELETE FROM ${s}`, p.u);
    for (const id of groups) groupChanged(this, id);
    this.send(p, { t: "wiped" });
    p.ws.close(4002, "wiped");
    this.gone(p.ws);
  },

  // ----- friends -----

  "friend.add"(p, m) {
    if (!UUID.test(m.u) || m.u === p.u) return "bad";
    const mine = this.link(p.u, m.u), theirs = this.link(m.u, p.u);
    if (mine === FRIENDS) return "already";
    if (theirs === ASKED) return this.befriend(p.u, m.u);
    if (this.sql.exec("SELECT COUNT(*) AS n FROM links WHERE a = ?", p.u).one().n >= MAX_FRIENDS) return "full";
    this.setLink(p.u, m.u, ASKED);
    this.send(p, { t: "friend", u: m.u, s: "asked" });
    // somebody who blocked you does not hear about it, and you do not hear that
    if (theirs !== BLOCKED) this.tell(m.u, { t: "friend", u: p.u, s: "asks" });
  },

  "friend.yes"(p, m) {
    if (this.link(m.u, p.u) !== ASKED) return "gone";
    this.befriend(p.u, m.u);
  },

  /** Says no, takes a question back, or ends a friendship. */
  "friend.no"(p, m) {
    if (!UUID.test(m.u)) return "bad";
    if (this.link(p.u, m.u) !== BLOCKED) this.setLink(p.u, m.u, 0);
    if (this.link(m.u, p.u) !== BLOCKED) this.setLink(m.u, p.u, 0);
    this.send(p, { t: "friend", u: m.u, s: "none" });
    this.tell(m.u, { t: "friend", u: p.u, s: "none" });
  },

  "friend.block"(p, m) {
    if (!UUID.test(m.u) || m.u === p.u) return "bad";
    if (this.link(m.u, p.u) !== BLOCKED) this.setLink(m.u, p.u, 0);
    this.setLink(p.u, m.u, BLOCKED);
    this.send(p, { t: "friend", u: m.u, s: "blocked" });
    this.tell(m.u, { t: "friend", u: p.u, s: "none" });
  },

  "friend.free"(p, m) {
    if (this.link(p.u, m.u) !== BLOCKED) return;
    this.setLink(p.u, m.u, 0);
    this.send(p, { t: "friend", u: m.u, s: "none" });
  },

  // ----- groups -----

  "group.new"(p, m) {
    if (!isList(m.m, MAX_GROUP - 1)) return "bad";
    const who = [...new Set(m.m)].filter((u) => this.link(p.u, u) === FRIENDS);
    if (!who.length) return "bad";
    const id = "g" + randomId();
    this.sql.exec("INSERT INTO groups (id, name) VALUES (?, ?)", id, clean(m.name, 24) || "Group");
    for (const u of [p.u, ...who]) this.sql.exec("INSERT INTO members (g, u) VALUES (?, ?)", id, u);
    groupChanged(this, id, p.u);
  },

  "group.name"(p, m) {
    if (!this.members(m.id).includes(p.u)) return "gone";
    this.sql.exec("UPDATE groups SET name = ? WHERE id = ?", clean(m.name, 24) || "Group", m.id);
    groupChanged(this, m.id);
  },

  "group.add"(p, m) {
    const all = this.members(m.id);
    if (!all.includes(p.u)) return "gone";
    if (all.length >= MAX_GROUP) return "full";
    if (all.includes(m.u) || this.link(p.u, m.u) !== FRIENDS) return "bad";
    this.sql.exec("INSERT INTO members (g, u) VALUES (?, ?)", m.id, m.u);
    groupChanged(this, m.id);
  },

  "group.leave"(p, m) {
    this.sql.exec("DELETE FROM members WHERE g = ? AND u = ?", String(m.id), p.u);
    this.send(p, { t: "group.gone", id: m.id });
    groupChanged(this, m.id);
  },

  // ----- messages -----

  /** x is the text, p a small picture (jpeg, base64), re the message it answers. */
  msg(p, m) {
    const to = this.receivers(p, m.to), x = clean(m.x, MAX_TEXT);
    if (!to || !ID.test(m.id)) return "bad";
    const picture = m.p === undefined ? null : String(m.p);
    if (picture !== null && (picture.length > MAX_PICTURE || !/^[A-Za-z0-9+/=]+$/.test(picture))) return "bad";
    if (!x && !picture) return "bad";
    const at = Date.now(), chat = UUID.test(m.to) ? p.u : m.to;
    for (const u of to) this.deliver(u, { t: "msg", c: chat, u: p.u, id: m.id, x, at, ...(picture ? { p: picture } : {}), ...(ID.test(m.re) ? { re: m.re } : {}) });
    this.send(p, { t: "sent", c: m.to, id: m.id, at });
  },

  /** An emoji on a message; e is its number, -1 takes it away. */
  react(p, m) {
    const to = this.receivers(p, m.to);
    if (!to || !ID.test(m.id) || !Number.isInteger(m.e) || m.e < -1 || m.e > 15) return "bad";
    for (const u of to) this.deliver(u, { t: "react", c: UUID.test(m.to) ? p.u : m.to, u: p.u, id: m.id, e: m.e });
  },

  /** The mod has everything up to number n. */
  got(p, m) {
    if (!Number.isSafeInteger(m.n)) return;
    for (const r of this.sql.exec("DELETE FROM inbox WHERE u = ? AND n <= ? RETURNING body", p.u, m.n).toArray()) {
      const o = JSON.parse(r.body);
      if (o.t === "msg") this.tell(o.u, { t: "there", c: o.c === o.u ? p.u : o.c, id: o.id });
    }
  },

  /** These two only reach who is there right now. */
  typing(p, m) {
    for (const u of this.receivers(p, m.to) || []) this.tell(u, { t: "typing", c: UUID.test(m.to) ? p.u : m.to, u: p.u });
  },

  read(p, m) {
    if (!ID.test(m.id)) return;
    for (const u of this.receivers(p, m.to) || []) this.tell(u, { t: "read", c: UUID.test(m.to) ? p.u : m.to, u: p.u, id: m.id });
  },

  // ----- calls -----

  "call.new"(p, m) {
    if (!isList(m.to, MAX_CALL - 1)) return "bad";
    this.leaveCall(p);
    this.stopRinging(p);
    p.c = randomId();
    p.s = 0;
    p.mic = false;
    p.cam = 0;
    this.save(p);
    this.ring(p, m.to, m.v);
    this.checkCall(p.c);
  },

  "call.add"(p, m) {
    if (!p.c || !isList(m.to, MAX_CALL - 1)) return "bad";
    this.ring(p, m.to, m.v);
    this.callState(p.c);
  },

  "call.yes"(p, m) {
    if (p.r !== m.id) return "gone";
    this.leaveCall(p);
    delete p.r;
    const used = this.inCall(m.id).map((q) => q.s);
    p.c = m.id;
    for (p.s = 0; used.includes(p.s); ) p.s++;
    p.mic = false;
    p.cam = 0;
    this.save(p);
    this.checkCall(m.id);
  },

  "call.no"(p, m) {
    if (p.r !== m.id) return;
    for (const q of this.inCall(m.id)) this.send(q, { t: "call.no", id: m.id, u: p.u, why: "no" });
    this.stopRinging(p);
  },

  "call.leave"(p) {
    this.leaveCall(p);
  },

  /** mic: on or off; cam: 0 off, 1 yourself, 2 what you see; see: whether you look at the videos of the others. */
  "call.me"(p, m) {
    if (!p.c) return;
    p.mic = !!m.mic;
    p.cam = [0, 1, 2].includes(m.cam) ? m.cam : 0;
    p.see = !!m.see;
    this.save(p);
    this.callState(p.c);
  },

  // ----- games -----

  "game.new"(p, m) {
    if (this.link(p.u, m.u) !== FRIENDS || !KIND.test(m.k) || !/^[a-z0-9]{0,12}$/.test(m.o ?? "")) return "bad";
    if (this.sql.exec("SELECT COUNT(*) AS n FROM games WHERE (a = ?1 OR b = ?1) AND s < 2", p.u).one().n >= MAX_GAMES) return "full";
    const id = randomId(), first = crypto.getRandomValues(new Uint8Array(1))[0] & 1;
    // d is who was asked; a always begins
    this.sql.exec("INSERT INTO games (id, k, o, a, b, mv, s, w, d, at) VALUES (?, ?, ?, ?, ?, '', 0, '', ?, ?)", id, m.k, m.o ?? "", first ? p.u : m.u, first ? m.u : p.u, m.u, Date.now());
    const g = gameOut(this.sql.exec("SELECT * FROM games WHERE id = ?", id).one());
    this.send(p, { t: "game", g, by: p.u });
    this.tell(m.u, { t: "game", g, by: p.u });
  },

  "game.yes"(p, m) {
    const g = this.game(p, m.id);
    if (!g || g.s !== INVITED || g.d !== p.u) return "gone";
    this.sql.exec("UPDATE games SET s = 1, d = '', at = ? WHERE id = ?", Date.now(), g.id);
    this.tellGame(g.id);
  },

  "game.no"(p, m) {
    const g = this.game(p, m.id);
    if (!g || g.s === RUNS) return "gone";
    // a finished game stays for the other one until they have seen it
    this.sql.exec("DELETE FROM games WHERE id = ?", g.id);
    for (const u of g.s === INVITED ? [g.a, g.b] : [p.u]) this.tell(u, { t: "game.gone", id: g.id, by: p.u });
  },

  /** c is how many moves there were before, so two at the same time cannot get mixed up. Every move gets the letter of its player: the mods of both check the rules and whose turn it is. */
  "game.move"(p, m) {
    const g = this.game(p, m.id);
    if (!g || g.s !== RUNS) return "gone";
    const done = g.mv ? g.mv.split(" ").length : 0;
    if (m.c !== done || !/^[A-Za-z0-9=+.,:-]{1,120}$/.test(m.m) || g.mv.length > 8000) return "bad";
    const move = (g.a === p.u ? "a" : "b") + m.m;
    this.sql.exec("UPDATE games SET mv = ?, d = '', at = ? WHERE id = ?", g.mv ? `${g.mv} ${move}` : move, Date.now(), g.id);
    for (const u of [g.a, g.b]) this.tell(u, { t: "move", id: g.id, c: done, m: move });
  },

  /** Only the loser can say who won, and a draw counts when both say so. So nobody can give themself a victory. */
  "game.end"(p, m) {
    const g = this.game(p, m.id);
    if (!g || g.s !== RUNS) return;
    const other = g.a === p.u ? g.b : g.a;
    if (m.w === "draw") {
      if (g.d !== other) return void this.sql.exec("UPDATE games SET d = ? WHERE id = ?", p.u, g.id);
      this.count(g, "draw");
    } else if (m.w === other) this.count(g, other);
    else return "bad";
    this.tellGame(g.id);
  },

  // ----- leaderboards -----

  score(p, m) {
    if (!KIND.test(m.g) || !Number.isSafeInteger(m.v)) return "bad";
    const best = m.low ? "MIN" : "MAX";
    this.sql.exec(`INSERT INTO scores (g, u, v) VALUES (?, ?, ?) ON CONFLICT (g, u) DO UPDATE SET v = ${best}(v, excluded.v)`, m.g, p.u, m.v);
  },

  boards(p) {
    const scores = {}, records = {};
    for (const u of [p.u, ...this.friends(p.u)]) {
      for (const r of this.sql.exec("SELECT g, v FROM scores WHERE u = ?", u)) (scores[r.g] ||= []).push([u, r.v]);
      for (const r of this.sql.exec("SELECT g, w, l, d FROM records WHERE u = ?", u)) (records[r.g] ||= []).push([u, r.w, r.l, r.d]);
    }
    this.send(p, { t: "boards", scores, records });
  },

  // ----- emotes -----

  /** Everybody gets it and only shows it when the player is near, so the server never learns who is near whom. */
  emote(p, m) {
    if (!KIND.test(m.e)) return "bad";
    for (const q of this.online.values()) if (q !== p) this.send(q, { t: "emote", u: p.u, e: m.e });
  },

  /** Joins somebody who started an emote for two and waits. r is the same for everybody, for example to decide who wins. */
  "emote.yes"(p, m) {
    if (!KIND.test(m.e) || !UUID.test(m.u) || m.u === p.u) return "bad";
    if (this.link(m.u, p.u) === BLOCKED || this.link(p.u, m.u) === BLOCKED) return;
    const r = crypto.getRandomValues(new Uint8Array(1))[0];
    for (const q of this.online.values()) this.send(q, { t: "duo", a: m.u, b: p.u, e: m.e, r });
  },
};

/** Tells everybody in a group how it looks now, and deletes it when nobody is left. */
function groupChanged(hub, id, by) {
  const g = hub.group(id);
  if (!g) return;
  if (!g.m.length) hub.sql.exec("DELETE FROM groups WHERE id = ?", id);
  for (const u of g.m) hub.tell(u, { t: "group", g, ...(by ? { by } : {}) });
}
