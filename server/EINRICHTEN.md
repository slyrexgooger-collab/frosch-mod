# Frosch-Server einrichten (kostenlos, ca. 10 Minuten)

Der Server merkt sich zwei Dinge: die Stimmen aus dem Player check und wer welchen Umhang und welche
Cosmetics trägt, damit andere mit der Mod sie sehen.

## 1. Cloudflare-Konto

Auf https://dash.cloudflare.com ein kostenloses Konto anlegen und einloggen.

## 2. Speicher (KV) anlegen

1. Links **Storage & Databases → Workers KV** öffnen.
2. **Create** klicken, Name `frosch-giveaway`, anlegen.

## 3. Worker anlegen

1. Links **Compute (Workers) → Workers & Pages → Create → Worker** (Vorlage "Hello World").
2. Name `frosch-giveaway`, **Deploy**. Der Name gehört zur Adresse, die fest in der Mod steht.
3. **Edit code** klicken, alles löschen, den Inhalt von `worker.js` einfügen, **Deploy**.
4. Im Tab **Settings → Bindings → Add → KV namespace**: Variable name `GIVEAWAY`, Namespace
   `frosch-giveaway`.

Eine andere Adresse kann man in `config/froschmod.json` bei `froschServer` eintragen.

## Server aktualisieren

1. In Cloudflare **Workers & Pages → frosch-giveaway → Edit code** öffnen.
2. Alles löschen, den neuen Inhalt von `worker.js` einfügen, **Deploy**.

Stimmen, Cosmetics und Einstellungen bleiben dabei erhalten.

## Spieler-Bewertungen (Player check in der Mod)

- Jeder Minecraft-Account hat pro Spieler eine Stimme, Trust oder Scammer, mit einem Grund. Man kann
  sie jederzeit ändern oder zurücknehmen.
- Alle sehen nur die Zahlen und die Gründe. Wer abgestimmt hat, kann niemand abrufen.
- Höchstens 20 geänderte Stimmen pro Account und Stunde.
- Falsche Stimmen löschen: in Cloudflare unter **Workers KV → frosch-giveaway** den Eintrag `r:name`
  löschen (der Name klein geschrieben, zum Beispiel `r:griefer_99`).

## Umhänge und Cosmetics der anderen

- Wer in der Mod einen Umhang, eine Krone, Flügel und so weiter trägt, meldet das hier an. Alle mit
  der Mod fragen alle 2 Minuten nach, wer was trägt, und sehen es dann im Spiel.
- Gespeichert werden nur die Account-Nummer, die Namen der getragenen Sachen und die Menüfarbe, alles
  in einem Eintrag: **Workers KV → frosch-giveaway → `looks`**. Eigene Bilder werden nie hochgeladen.
- Jede Änderung beweist über Mojang, dass sie wirklich von diesem Account kommt.
- Höchstens 20 Änderungen pro Account und Stunde. Wer 45 Tage nicht gespielt hat, wird gelöscht.
- Alles zurücksetzen: den Eintrag `looks` löschen. Die Mod meldet sich danach von selbst wieder.

## Adressen

- `/rep?name=NAME`: Stimmen zu einem Spieler
- `/looks`: wer was trägt

## Grenzen

Der Free-Plan von Cloudflare reicht für ca. 1000 Einträge pro Tag, Stimmen und geänderte Cosmetics
zusammen, und für 100.000 Anfragen pro Tag. Das sind ungefähr 3000 Spielstunden aller Spieler zusammen
an einem Tag.

# Handy-Server (Frog-Phone) einrichten

Der zweite Server verbindet die Handys: Freunde, Nachrichten, Anrufe, Spiele zu zweit, Namensschilder
und Emotes. Er liegt in `server/phone/` und heißt bei Cloudflare `frosch-phone`. Er braucht ein
*Durable Object*. Das legt man am einfachsten mit dem Programm `wrangler` an:

1. [Node.js](https://nodejs.org) installieren.
2. Im Ordner `server/phone` ein Terminal öffnen und `npx wrangler login` eingeben. Im Browser geht
   Cloudflare auf, dort auf **Allow** klicken.
3. `npx wrangler deploy` eingeben. Am Ende steht die Adresse:
   `https://frosch-phone.<dein Konto>.workers.dev`.
4. Die Adresse im Browser öffnen. Steht dort `ribbit`, läuft der Server.

Die Adresse steht fest in der Mod. Eine andere trägt man in `config/froschmod.json` unter `phone` bei
`server` ein.

**Aktualisieren:** noch einmal `npx wrangler deploy`. Freunde, Gruppen und Bestwerte bleiben.

**Gespeichert werden** nur Account-Nummern, Freunde, Gruppen, laufende Spiele, Bestwerte und
Nachrichten, bis sie angekommen sind (höchstens 30 Tage). Ton und Video werden nur weitergereicht.

**Grenzen:** Der Free-Plan reicht für ungefähr 27 Stunden Reden und Video am Tag, alle Spieler zusammen.
Schreiben und Spielen brauchen fast nichts.
