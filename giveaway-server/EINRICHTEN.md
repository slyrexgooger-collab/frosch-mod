# Giveaway-Server einrichten (kostenlos, ca. 10 Minuten)

Der Server sammelt alle Spieler, die mit der Frosch Mod auf RingSmp spielen, und lost jeden Tag
um 20:00 Uhr (deutsche Zeit) automatisch einen Gewinner aus. Wer schon gewonnen hat, wird nicht
nochmal gezogen. Das Geld (10m) zahlst du selbst im Spiel aus.

## 1. Cloudflare-Konto

Auf https://dash.cloudflare.com ein kostenloses Konto anlegen und einloggen.

## 2. Speicher (KV) anlegen

1. Links **Storage & Databases → Workers KV** öffnen.
2. **Create** klicken, Name `frosch-giveaway`, anlegen.

## 3. Worker anlegen

1. Links **Compute (Workers) → Workers & Pages → Create → Worker** (Vorlage "Hello World").
2. Name `frosch-giveaway`, **Deploy**.
3. **Edit code** klicken, alles löschen, den Inhalt von `worker.js` einfügen, **Deploy**.

## 4. Einstellungen des Workers (Tab **Settings**)

- **Bindings → Add → KV namespace**: Variable name `GIVEAWAY`, Namespace `frosch-giveaway`.
- **Variables and Secrets → Add**:
  - `DRAW_HOUR` = `20` (Text), `DRAW_MINUTE` = `0` (Text)
  - `ADMIN_KEY` (Typ Secret) = dein Passwort für die Übersicht (siehe unten)
- **Trigger Events → Add → Cron Triggers**: `*/5 * * * *`

## 5. Adresse in die Mod eintragen

Die Adresse des Workers sieht so aus: `https://frosch-giveaway.DEINNAME.workers.dev`.
Schick sie mir, dann trage ich sie fest in die Mod ein, damit alle Spieler sie automatisch haben.
(Selbst testen geht auch: in `config/froschmod.json` bei `giveawayServer` eintragen.)

## Übersicht (`/admin`)

`https://frosch-giveaway.DEINNAME.workers.dev/admin` öffnen und mit dem `ADMIN_KEY` anmelden.
Ohne `ADMIN_KEY` in Cloudflare geht die Anmeldung nicht.

- Countdown bis zur nächsten Ziehung, Zahl der Teilnahmen, Spieler und Gewinner
- alle Tage vom 14. bis 24. mit Teilnehmern und Gewinner, ein Klick zeigt die Teilnehmer des Tages
- Suche nach Name, UUID oder Tag (zum Beispiel `15` oder `15 Dec`)
- Gewinner von Hand setzen: im Tag auf **Make winner** klicken oder unten Tag und Name eintragen
  (`(nobody)` setzt "keiner")
- Die Teilnehmer von heute werden alle 3 Minuten neu geladen, solange die Seite offen ist.

## Nützliche Adressen

- `/winners`: alle Gewinner und die Zahl der Teilnehmer pro Tag
- `/entries?key=DEIN_ADMIN_KEY`: alle Teilnehmer von heute
- `/entries?key=DEIN_ADMIN_KEY&date=2026-12-15`: Teilnehmer eines bestimmten Tages

## Grenzen

- Die Mod beweist über Mojang, dass der Account echt ist. Fremde Namen eintragen geht also nicht.
- Ob jemand wirklich die Frosch Mod benutzt, kann niemand zu 100 % prüfen. Wer sich gut auskennt,
  könnte die Teilnahme auch ohne Mod nachbauen, aber nur für seinen eigenen Account.
- Der Free-Plan von Cloudflare reicht für bis zu ca. 1000 Teilnehmer pro Tag.
