**TL;DR:** Lawnchair-Fork, Stand 12.12.2026. Gesten auf App-Symbolen funktionieren jetzt in alle vier Richtungen, auch auf Ordnern und pro Element. Sie können auch Verknüpfungen öffnen, etwa einen bestimmten Chat. Ins Internet geht der Launcher nur noch für Updates.

## Neu in diesem Stand
- **Wisch-Striche auf allen Symbolen:** Apps mit Beschriftung auf dem Startbildschirm zeigen ihre Gesten jetzt auch mit den kleinen Strichen. Bisher hatten nur Ordner und Dock-Symbole sie. Ein gerade auf den Startbildschirm gezogenes Symbol kennt seine eigenen Gesten jetzt sofort, nicht erst nach einem Neustart.
- **Gesten bleiben beim Icon:** Wer Zeilen, Spalten oder die Zahl der Dock-Symbole ändert, behält jetzt die Gesten, eigenen Namen und eigenen Symbole seiner Icons und Ordner. Bisher konnten sie dabei verloren gehen oder bei einem anderen Icon landen.
- **Keine fremden Gesten mehr:** Gesten, Namen und Symbole gelöschter Icons werden beim Start aufgeräumt, damit ein neues Icon sie nicht erbt.
- **Mehr Sicherheit:** Andere Apps haben keinen Zugriff mehr auf die Startbildschirm-Daten des Launchers, und Verknüpfungen hinter Gesten werden vorsichtiger gestartet.
- **Aktueller Lawnchair-Stand übernommen** (bis 10.12.2026), unter anderem:
  - **Cover-Modus für Ordner:** Lange auf einen Ordner drücken → „Cover-Modus“. Der Ordner zeigt dann das Symbol seiner ersten App, Antippen startet diese App, nach oben wischen öffnet den Ordner. Hat der Ordner eine eigene Geste nach oben, gilt diese. Ein eigenes Ordnersymbol hat Vorrang vor dem Cover-Modus.
  - Ordner mit nur einer App können in der App-Übersicht angezeigt werden.
  - Geschwindigkeit der Ordner-Animation einstellbar.
  - Wetter im Smartspace in der regionalen Temperatureinheit.
  - Symbole werden im Querformat über 100 % Größe nicht mehr abgeschnitten.
  - Arbeitsprofil-Apps lassen sich über das Langdruck-Menü deinstallieren.
  - Vorbereitungen für Android 17.
- **Wiederherstellen rückgängig machen:** Bevor eine Sicherung oder eine Nova-Sicherung das Layout ersetzt, sichert der Launcher den bisherigen Stand. Unter Einstellungen → Sichern und Wiederherstellen → „Wiederherstellen rückgängig machen“ stehen die letzten drei Stände mit Datum und lassen sich mit einem Tipp zurückspielen. Klappt das Sichern vorher nicht, fragt der Launcher, ob er trotzdem wiederherstellen soll.
- **Nova-Gesten übernehmen:** „Nova-Backup wiederherstellen“ übernimmt jetzt auch die Wischgesten nach oben und unten auf Apps, Ordnern und Verknüpfungen sowie die Startbildschirm-Gesten (Wischen, Zwei-Finger-Wischen, Doppeltippen). Ziele sind Apps, App-Verknüpfungen (z. B. Tasker-Tasks) und Nova-Aktionen wie App-Übersicht, Benachrichtigungen, Letzte Apps und Suche. Nova-eigene Ziele wie „Nova-Einstellungen“ werden ausgelassen. Die Vorschau zeigt, wie viele Gesten übernommen werden. Achtung: Eigene Gesten, Namen und Symbole einzelner Elemente des bisherigen Layouts werden dabei entfernt, weil das Layout ersetzt wird.
- **Fehlerbehebungen aus den Lawnchair-PRs:**
  - Ordner „Umbenennen“ setzt den Cursor zuverlässig ins Namensfeld, auch bei schmalen Ordnern.
  - Eigene Ordner- und Verknüpfungssymbole laden nach einer Wiederherstellung nach, sobald das Icon-Pack da ist.
  - Eingefügte Verknüpfungen übernehmen spätere Änderungen der App und werden vom Screenreader mit eigenem Namen vorgelesen.
  - Automatische Sicherung löscht nur noch Sicherungen, die sie selbst angelegt hat, immer die ältesten zuerst. Sicherungen von vor diesem Stand bleiben liegen und können von Hand gelöscht werden.
  - Launcher-Einstellungen sind in der App-Suche schon ab zwei Zeichen auffindbar.
  - Treffer der Einstellungssuche in der App-Suche öffnen immer die richtige Stelle.
  - Dock-Gesten reagieren nicht mehr im leeren Randbereich über den Symbolen.
  - Ordner mit eigenem Symbol zeigen den Benachrichtigungspunkt in der richtigen Größe, auch im Cover-Modus.
  - Wird ein Ordner geschlossen, während er sich zum Umbenennen öffnet, startet die Namensbearbeitung nicht mehr.
  - Liegt eine angepasste Verknüpfung in einem Ordner, zeigt die Ordner-Vorschau ihr neues Symbol sofort.
  - Konnte ein eigenes Verknüpfungssymbol nicht geladen werden, versucht der Launcher es bis zu dreimal im Abstand von 30 Sekunden erneut.
  - Ordner mit eigenem Symbol zeigen den Benachrichtigungspunkt, sobald irgendeine App darin etwas Neues hat, auch im Cover-Modus.
  - Beim Ziehen eines Ordners mit eigenem Symbol bleibt das eigene Symbol unter dem Finger.
  - Die Vorschau eines geschlossenen Ordners zeigt das neue Symbol einer angepassten Verknüpfung auch dann, wenn es erst nach dem Schließen fertig geladen ist.
  - Angepasste Verknüpfungen in Taskleisten-Ordnern bringen den Launcher nicht mehr zum Absturz, wenn ihr eigenes Symbol fertig geladen ist.
  - Im Cover-Modus bleibt das Cover-Symbol mit seinem eigenen Benachrichtigungspunkt, bis das eigene Ordnersymbol wirklich geladen ist.
  - Eigene Ordnersymbole sowie eigene Namen und Symbole von Verknüpfungen werden jetzt direkt beim Eintrag in der Launcher-Datenbank gespeichert. Bereits gesetzte werden beim ersten Start einmalig übernommen.
  - Der Neuversuch beim Laden eines Verknüpfungssymbols gilt auch für Verknüpfungen, die erst während der Wartezeit dazugekommen sind.
- **Verknüpfung als Gestenziel** wird beim Auswählen sofort angeheftet, damit die App sie nicht vorher zurückziehen kann.
- **Aktionen als Startbildschirm-Verknüpfung:** App-Verknüpfungen werden dort nicht mehr angeboten, weil sie von dort nicht starten würden.
- **Ordner-Vorschau** zeigt die ersten vier Apps wie Nova (abschaltbar unter Ordner).
- **Dock-Gesten nach links und rechts** funktionieren jetzt auch bei einem Dock mit nur einer Seite, statt den Startbildschirm zu blättern.
- **Dock und Navigationsleiste:** Wird die Navigationsleiste nachträglich eingeblendet (z. B. per Tasker), rückt das Dock jetzt darüber.
- **Farbe der Wisch-Hinweise** wählbar: Automatisch, Weiß, Schwarz, Akzentfarbe oder eigene Farbe (Startbildschirm → Symbole).
- **Wisch-Hinweis** erscheint jetzt auch bei Gesten, die schon vorher eingerichtet oder wiederhergestellt waren.
- **Tasker-Tasks:** „Task-Verknüpfung“ öffnet jetzt Taskers Auswahl.
- **Animationsgeschwindigkeit:** Einstellungen → Allgemein, 50 % bis 300 %.
- **Gesten im Dock** funktionieren jetzt auch nach oben und unten.
- **Tasker-Tasks und andere selbst erstellte Verknüpfungen** als Gestenziel: Geste → „Verknüpfung einer anderen App öffnen“ → „Verknüpfung erstellen“.
- **Verknüpfungen nur für Gesten** bleiben erhalten, auch wenn sie nicht auf dem Startbildschirm liegen.
- **App für eine Geste wählen:** mit Suchfeld.
- **Eingefügte Verknüpfungen** (z. B. ein Claude-Chat oder ein Discord-Kontakt): Lange drücken → „Anpassen“ zum Umbenennen, Symbol ändern und Gesten einrichten.
- **Wiederherstellen:** Die Einrichtungsdialoge der Widgets öffnen sich nicht mehr von selbst nacheinander.
- **Automatische Sicherung:** Einstellungen → Sichern und Wiederherstellen. Ordner wählen, Abstand und Anzahl einstellen.
- **Gesten auf Symbolen:** Übersicht aller Wischgesten unter Einstellungen → Gesten, zum Ändern und Löschen.
- **Launcher-Einstellungen in der App-Suche:** z. B. „Symbolgröße“ in der App-Übersicht eintippen.
- **Suche in den Einstellungen:** Lupe oben im Einstellungsmenü. Ein Treffer öffnet die Seite und hebt die Einstellung kurz hervor.
- **Wisch-Hinweis:** Kleine Striche neben Symbolen und Ordnern zeigen, in welche Richtung eine Geste liegt. Abschaltbar unter Startbildschirm → Symbole.
- **Ordner:** Lange drücken bietet jetzt „Umbenennen“ und „Symbol ändern“ (Symbol aus einem Icon-Pack).
- **Verknüpfungen anderer Apps:** nach App gruppiert, zum Aufklappen, mit Suche.
- **Gesten pro Symbol:** Übernommene Gesten der App sind mit „(von der App)“ markiert.
- **Icon-Größe in 5-%-Schritten.**
- **Sicherung:** Die letzten Änderungen kommen mit, und das Wiederherstellen überschreibt keine Einstellungen mehr.

## Was der Fork gegenüber Lawnchair 16 kann
- **Wischen nach links und rechts** auf App-Symbolen funktioniert, auf dem Startbildschirm, im Dock und in Ordnern. Im offiziellen Lawnchair lässt sich das einstellen, löst aber nichts aus.
- **Verknüpfungen als Gestenziel:** Eine Geste kann statt einer App auch eine App-Verknüpfung öffnen. Ist die Verknüpfung nicht mehr verfügbar, erscheint ein Hinweis.
- **Gesten pro Element:** Dieselbe App kann auf dem Startbildschirm und im Dock unterschiedliche Gesten haben. Einrichten über langes Drücken, dann „Anpassen“. Ohne eigene Geste gilt die Geste der App.
- **Gesten auf Ordnern:** Ordner lange drücken, dann „Gesten“. Hoch, runter, links und rechts sind einzeln belegbar.
- **Internet nur für Updates:**
  - Abgeschaltet sind Websuche-Vorschläge, Ankündigungen von Lawnchair, der Abruf der Mitwirkenden und der Log-Upload.
  - Der Updater prüft nur die Releases dieses Forks.
- **Weniger Berechtigungen:** Lesezeichen und Verlauf sowie der Vordergrunddienst sind entfernt.
- **Automatisch aktuell:** Jeden Montag wird der Fork mit Lawnchair abgeglichen und neu gebaut. Der Updater in den Einstellungen unter „Über“ zeigt die neue Version an.

## Installieren
- **Offizielle Lawnchair Nightly installiert:**
  1. Dort eine Sicherung erstellen und Lawnchair deinstallieren.
  2. Diese APK installieren und die Sicherung wiederherstellen.

  Beide Apps haben denselben Paketnamen, aber eine andere Signatur.
- **Play Protect blockiert:** „Apps mit Play Protect scannen“ kurz ausschalten, installieren und danach wieder einschalten.
