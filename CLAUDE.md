# Arbeitsregeln für diesen Fork

Gilt für Claude Code, Antigravity und jedes andere Werkzeug, das in diesem Repository arbeitet.

## Projekt
- Fork: `4di-hello/lawnchair`, Arbeitszweig `gesten-dev`, Paket `app.lawnchair.nightly`.
- Upstream: `LawnchairLauncher/lawnchair`, Zweig `16-dev`. Der Zweig `16-dev` im Fork ist ein reiner Spiegel davon.
- Ausrichtung: Datenschutz. Ins Internet nur für Updates; Live-Informationen von lawnchair.app und der Upload von Absturzberichten bleiben aus.

## Persönliche Daten
- Kein Klarname und keine private Mailadresse in Code, Commits, Commit-Autoren, Release-Notizen, PRs, Kommentaren oder Meldungen. Öffentlich erscheint nur `4di-hello`.
- Commit-Autor ist `Claude <noreply@anthropic.com>` oder ein anderer neutraler Name.

## Freigaben
- Öffentliche Aktionen (PRs öffnen, Kommentare, Pushes in PR-Branches, Meldungen, Releases) nur nach ausdrücklichem „Ja“.
- Vor Änderungen an Repo-Einstellungen fragen. Passwörter und Secrets gibt der Besitzer selbst ein.
- Kein ungefragter Force-Push und kein ungefragtes Rebase.

## Git-Ablauf
- Vor jeder Aufgabe `git fetch --all`, auf neue Commits prüfen, dann `git pull --ff-only`.
- Pro Feature oder Fix ein eigener Branch von `gesten-dev`; nach jedem Schritt committen und (sofern freigegeben) pushen.
- Entscheidungen in Commit-Messages oder PR-Kommentaren festhalten.
- Commit-Messages auf Englisch, Fork-Commits beginnen mit `Fork: `. Schluss-Zeile nur `Co-Authored-By: Claude ... <noreply@anthropic.com>`; keine Session-ID und kein Session-Link (keine `Claude-Session:`-Zeile). Ein Hinweis „mit Claude Code erstellt“ ist in Ordnung.
- Commits, die nur Doku oder Release-Notizen ändern, bekommen `[skip ci]`, damit kein unnötiger Build entsteht.
- Code-Kommentare für Änderungen, die auch upstream passen, beginnen mit `LC:`; reine Fork-Änderungen mit `Fork:`.

## Build und Release
- Ein Push auf `gesten-dev` startet die CI. Sie baut die APK und veröffentlicht sie als Release „nightly“. Andere Zweige lassen sich per `workflow_dispatch` testweise bauen, ohne Release.
- Release-Notizen stehen auf Deutsch in `fork/RELEASE_NOTES.md` (Abschnitt „Neu in diesem Stand“ oben ergänzen).
- Nach jedem Build: APK-Link und eine kurze deutsche Liste „was neu“ im Chat.
- Jeden Montag führt `.github/workflows/sync-upstream.yml` upstream `16-dev` in `gesten-dev` zusammen. Bei Konflikten schlägt der Lauf fehl, dann von Hand zusammenführen.

## Upstream-PRs
- Hinweise von CodeRabbit und Maintainern immer auch als Inline-Kommentare prüfen (`/pulls/N/comments`), nicht nur die Review-Zusammenfassungen.
- PR-Branches im Fork heißen `pr/...` und basieren auf `16-dev`. Konflikte per Merge-Commit lösen, nicht per Rebase.

## Kommunikation
- Antworten auf Deutsch, bei längeren Antworten zuerst eine TL;DR.
