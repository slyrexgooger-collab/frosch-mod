// Frosch Mod server (Cloudflare Worker + KV): votes on players, and who wears which cape and cosmetics.
//
// KV binding: GIVEAWAY, worker: frosch-giveaway. Both names have to stay: the address is built into every
// released version of the mod.

/** Current date (YYYY-MM-DD) in Berlin time. */
const berlinDay = () => new Intl.DateTimeFormat("en-CA", { timeZone: "Europe/Berlin" }).format(new Date());

function json(body, status = 200) {
  return new Response(JSON.stringify(body), { status, headers: { "content-type": "application/json" } });
}

// ---------- player check: players rate each other with up and down votes ----------

/** Why somebody voted. Other reasons are not accepted, so nobody can write insults. */
const REASONS = { "-1": ["trade", "tpa", "fake", "debt", "other"], "0": [], "1": ["fair", "help", "known"] };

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
 * signature, then the player's signature over "kind|uuid|what|time" and more.
 */
async function verifyPlayer(b, kind, what, more = "") {
  if (!b) return false;
  const uuid = String(b.uuid || "").toLowerCase();
  const expiresAt = Number(b.expiresAt);
  const time = Number(b.time);
  if (!/^[0-9a-f]{32}$/.test(uuid) || !Number.isSafeInteger(expiresAt) || !Number.isSafeInteger(time)) return false;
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
  for (const k of MOJANG_CERT_KEYS) {
    if (await rsaVerify(b64bytes(k), "SHA-1", keySig, signed)) { mojangOk = true; break; }
  }
  if (!mojangOk) return false;
  return rsaVerify(key, "SHA-256", sig, new TextEncoder().encode(`${kind}|${uuid}|${what}|${time}${more}`));
}

/** A stored vote is [vote, reason, day]. Mod 2.3.0 only stored the number. */
const voteParts = (v) => [].concat(v ?? 0);

function repSummary(name, votes) {
  const res = { ok: true, name, up: 0, down: 0, reasons: {} };
  for (const v of Object.values(votes)) {
    const [vote, reason, day] = voteParts(v);
    if (vote === 1) res.up++;
    else if (vote === -1) res.down++;
    if (reason) res.reasons[reason] = (res.reasons[reason] || 0) + 1;
    if (vote === -1 && day && !(res.lastBad > day)) res.lastBad = day;
  }
  return res;
}

// shortcut: every server instance counts for itself; move this into a Durable Object if somebody floods the server
const lastTimes = new Map();

/** At most 20 votes and 20 looks per account and hour. Each one is a write, and the free plan only has 1000 a day. */
function tooOften(what) {
  const now = Date.now();
  const times = (lastTimes.get(what) || []).filter((t) => now - t < 3600_000);
  if (times.length >= 20) return true;
  if (lastTimes.size > 5000) lastTimes.clear();
  lastTimes.set(what, [...times, now]);
  return false;
}

/** Only the numbers. Who voted stays secret, or scammers could look up who reported them. */
async function handleRep(url, env) {
  const name = String(url.searchParams.get("name") || "");
  if (!/^[A-Za-z0-9_]{3,16}$/.test(name)) return json({ ok: false, reason: "bad_name" }, 400);
  const votes = (await env.GIVEAWAY.get(`r:${name.toLowerCase()}`, "json")) || {};
  return json(repSummary(name, votes));
}

async function handleVote(request, env) {
  let b;
  try {
    b = await request.json();
  } catch {
    return json({ ok: false, reason: "bad_request" }, 400);
  }
  const target = String(b?.target || "");
  if (!/^[A-Za-z0-9_]{3,16}$/.test(target)) return json({ ok: false, reason: "bad_name" }, 400);
  if (![1, 0, -1].includes(b.vote)) return json({ ok: false, reason: "bad_vote" }, 400);
  const reason = b.reason ? String(b.reason) : "";
  if (reason && !REASONS[b.vote].includes(reason)) return json({ ok: false, reason: "bad_reason" }, 400);
  if (!(await verifyPlayer(b, "frosch-vote", `${target.toLowerCase()}|${b.vote}`, reason && `|${reason}`))) return json({ ok: false, reason: "not_verified" }, 403);
  const uuid = String(b.uuid).toLowerCase();
  const key = `r:${target.toLowerCase()}`;
  // shortcut: read, change, write; two votes for the same name in the same second can lose one. Fine for a few players.
  const votes = (await env.GIVEAWAY.get(key, "json")) || {};
  const [oldVote, oldReason] = voteParts(votes[uuid]);
  if (oldVote !== b.vote || (oldReason || "") !== reason) {
    if (tooOften(`vote:${uuid}`)) return json({ ok: false, reason: "slow_down" }, 429);
    if (b.vote === 0) delete votes[uuid];
    else votes[uuid] = [b.vote, reason, berlinDay()];
    await env.GIVEAWAY.put(key, JSON.stringify(votes));
  }
  return json({ ...repSummary(target, votes), mine: b.vote });
}

// ---------- looks: which cape and cosmetics the players with the mod wear ----------

/** "cape,hat,wings,buddy,aura,kill,color". Only ids of things that are built into the mod: no pictures, no texts. */
const LOOK = /^(?:[a-z0-9_]{0,24},){6}[0-9a-f]{6}$/;
/** Whoever did not play for so many days is forgotten. */
const LOOK_DAYS = 45;

/** v changes with every change; looks: account id -> [look, day]. */
async function readLooks(env) {
  return (await env.GIVEAWAY.get("looks", "json")) || { v: "0", looks: {} };
}

/** Everybody gets the whole list, so the server never learns who plays near whom. Whoever has it already gets a short answer. */
async function handleLooks(url, env) {
  const all = await readLooks(env);
  if (url.searchParams.get("v") === all.v) return json({ ok: true, v: all.v });
  return json({ ok: true, v: all.v, looks: Object.fromEntries(Object.entries(all.looks).map(([uuid, [look]]) => [uuid, look])) });
}

async function handleLook(request, env) {
  let b;
  try {
    b = await request.json();
  } catch {
    return json({ ok: false, reason: "bad_request" }, 400);
  }
  const look = String(b?.look ?? "");
  if (look && !LOOK.test(look)) return json({ ok: false, reason: "bad_look" }, 400);
  if (!(await verifyPlayer(b, "frosch-look", look))) return json({ ok: false, reason: "not_verified" }, 403);
  const uuid = String(b.uuid).toLowerCase();
  const today = berlinDay();
  // shortcut: one list for everybody, and two changes at the same time can lose one. The mod notices and sends it again.
  const all = await readLooks(env);
  const [oldLook, oldDay] = all.looks[uuid] || ["", today];
  if (oldLook !== look || oldDay !== today) {
    if (tooOften(`look:${uuid}`)) return json({ ok: false, reason: "slow_down" }, 429);
    const oldest = new Date(Date.now() - LOOK_DAYS * 86400_000).toISOString().slice(0, 10);
    for (const [id, [, day]] of Object.entries(all.looks)) if (day < oldest) delete all.looks[id];
    if (look) all.looks[uuid] = [look, today];
    else delete all.looks[uuid];
    all.v = String(Date.now());
    await env.GIVEAWAY.put("looks", JSON.stringify(all));
  }
  return json({ ok: true });
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    switch (`${request.method} ${url.pathname}`) {
      case "GET /": return new Response("Frosch Mod server - ribbit!");
      case "GET /rep": return handleRep(url, env);
      case "POST /rep/vote": return handleVote(request, env);
      case "GET /looks": return handleLooks(url, env);
      case "POST /look": return handleLook(request, env);
      default: return json({ ok: false, reason: "not_found" }, 404);
    }
  },

  // an old timer may still be set in Cloudflare; without this it logs an error every 5 minutes
  async scheduled() {},
};
