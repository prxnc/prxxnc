# Prxnc Mod – Anleitung (Minecraft 1.21.11, Fabric)

## Jar bauen (am einfachsten, ohne Installation)
1. Auf github.com ein neues Repository anlegen und den **gesamten Inhalt dieses Ordners** hochladen
   (der versteckte Ordner `.github` muss mit!).
2. Oben auf **Actions** gehen, den Workflow **"Jar bauen"** starten (oder warten, er startet beim Hochladen selbst).
3. Wenn er grün ist: Lauf anklicken, unten bei **Artifacts** `Prxnc-Mod-Jar` herunterladen, ZIP entpacken.
4. Die `prxnc-mod-1.0.0.jar` in deinen `mods`-Ordner legen.

## Alternativ lokal bauen
Java 21 + Gradle 9.2.1 installieren, im Ordner `gradle build` ausführen. Die Jar liegt dann in `build/libs/`.

## Installieren
Fabric Loader (>= 0.15) für 1.21.11 und die Fabric API in den `mods`-Ordner.

## Benutzen
- **Rechte Shift-Taste** öffnet das Menü (änderbar unter Steuerung).
- Pro Makro einstellbar: Auslöser-Taste (Tastatur oder Maus), Aktion, Modus, Verzögerung,
  Zufall, Haltezeit, Max. Wiederholungen, Max. Dauer, eigene An/Aus-Taste, Original-Taste sperren.
- Master-Taste schaltet alle Makros auf einmal an/aus.
- Einstellungen liegen in `config/keymacro.json`.
- Falls beim Bauen eine Version nicht gefunden wird: aktuelle Werte auf fabricmc.net/develop
  nachschlagen und in `gradle.properties` eintragen.
