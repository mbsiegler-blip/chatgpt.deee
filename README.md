# ChatGPT Client Ultimate — Version 0.5.0

**Zielplattform:** Minecraft Java 1.21.11 · Fabric · Java 21

## Enthalten
- ClickGUI mit Kategorien, Modulbeschreibungen und zwei Themes
- Modulsuche direkt durch Tippen; Rücktaste löscht die Suche
- ToggleSprint
- Zoom (C halten), Zoomstärke im GUI mit F/G anpassen
- Fullbright (lokale Gamma-Einstellung)
- HUD mit Koordinaten, FPS, Blickrichtung, Rüstungswert, lokaler Uhr und Ping
- HUD-Position im GUI mit Pfeiltasten verschieben; F8 setzt sie zurück
- Wegpunkte speichern (B), dauerhaft speichern, auswählen und mit Entf löschen
- Distanz zum nächsten Wegpunkt in derselben Dimension
- Modulzustände und Einstellungen als JSON
- Zwei Profilplätze: F2 speichern/F3 laden (default), F4 speichern/F5 laden (building)
- Deutsche und englische Keybind-Texte

## Nicht fertig / Platzhalter
Keystrokes, CrosshairInfo, ScreenshotOrganizer, EntityESP und AutoArmor sind derzeit Menüeinträge ohne vollständige Implementierung. Es gibt keine Funktionen zum Umgehen von Anti-Cheat, zum Ausspähen anderer Spieler oder zum automatisierten Angreifen.

## Installation
1. JDK 21 und eine passende Gradle-Installation verwenden.
2. Im Projektordner `gradle build` ausführen.
3. Die erzeugte JAR aus `build/libs/` in den `mods`-Ordner eines Minecraft-1.21.11-Fabric-Profils legen.
4. Fabric API passend zu 1.21.11 installieren.
5. Spiel starten und Rechts-Shift drücken.

## Status und Kompatibilität
Dieser Quellcode wurde nicht in einer Minecraft-Instanz kompiliert oder getestet. Die Versionsangaben der Abhängigkeiten und Minecraft-APIs müssen mit einer tatsächlich installierten 1.21.11-Fabric-Umgebung geprüft werden. Es ist keine fertige JAR und kein bestätigtes NoRisk-Client-Modpack.
