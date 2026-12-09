# MCSplit — Fabric 1.20.1

**Version 1.0.1 · Autor: O_O**

Minecraft 1.20.1 mit Java 17 oder neuer, Fabric Loader 0.16.14+ und Fabric API installieren. `mcsplit-mc1.20.1-1.0.1.jar` in den mods-Ordner legen, die alte MCSplit-JAR entfernen. Im Multiplayer MCSplit und Fabric API auch auf dem Fabric-Server installieren.

**Escape → MCSplit** öffnen, **Players** auf 1–8 stellen und **Apply player settings** drücken. Deine aktive Figur zählt mit. Mit **Right Alt / AltGr** wechseln. Über **Switch key** eine andere Taste wählen. **Require Left Alt** verlangt die linke Alt-Taste als Modifikator; Left Alt lässt sich auch allein als Wechseltaste verwenden. Nummerierte Buttons wählen Figuren direkt. **HUD** zeigt die aktive Figur an. **Idle body damage** ist standardmäßig aus.

Jede Figur behält Inventar, Ausrüstung, Position, Dimension, Endertruhe, Leben, Hunger, Erfahrung, Statuseffekte und Respawnpunkt. Neue Figuren starten mit leeren Inventaren. Kleinere Figurenanzahlen archivieren übrige Slots. Beim Verlassen verschwinden die Zusatzfiguren und werden beim Beitritt wieder geladen.

Optional: **Trinkets 3.7.2**, **Accessories 1.0.0-beta.49+1.20.1** mit **Cloth Config 11.1.136+fabric**, oder **Curios Fabric Port (Unofficial) 1.1.9+1.20.1** mit Trinkets. Beim Curios-Port liegen funktionale Items in Trinkets; Kosmetik und Render-Einstellungen werden zusätzlich pro Figur gespeichert. Der Curios-Port ist eine andere Implementierung als Curios Fabric 9.7.1 für 1.21.1. Forge-/NeoForge-JARs können in Fabric nicht geladen werden. Die Mods behalten ihre normalen Abhängigkeiten und Client-/Server-Anforderungen.

Dieser Quellcode liegt im Branch **fabric-1.20.1**. Die bisherige Fassung bleibt im Branch **fabric-1.21.1**. Unter `Dokumente/MCSplit-Versions` gibt es getrennte Arbeitsordner und Release-Archive. Details: [VERSIONING.md](VERSIONING.md).

Keine Welten oder Figurendaten von 1.21.1 nach 1.20.1 kopieren. Der Port enthält keine Datenkonvertierung. Wichtige Welten vor Updates sichern. Ein nachträglicher Wechsel des Ausrüstungs-Backends ist keine getestete Datenmigration.

Es entstehen keine weiteren lizenzierten Accounts. Anmeldung, UUID, Accountname, Chat, Berechtigungen, Fortschritte, Statistiken und Item-Cooldowns bleiben am echten Account. Ein Wechsel setzt voraus, dass du lebst, wach bist, in keinem Fahrzeug sitzt und kein Dimensionswechsel aussteht. Inaktive Figuren bleiben der Weltphysik ausgesetzt und können Items aufsammeln. Hardcore wird nicht unterstützt.

Der Server kann online-mode=true behalten. Er benötigt diese Mod; beliebige Vanilla-/Paper-Server werden nicht unterstützt. Andere Spieler benötigen MCSplit nur, wenn sie selbst Zusatzfiguren steuern möchten.

Figurendaten: `<world>/mcsplit/<account-uuid>.dat`, vorherige Datei als `.bak`. Einstellungen: `config/mcsplit-client.json`. Speichern erfolgt alle 10 Sekunden, bei Änderungen, Verlassen und Serverstopp. Bei einem Absturz während eines Wechsels oder Speichervorgangs können Zustände zurückrollen.

Zum Bauen **JDK 25** für Gradle und **JDK 17** für Minecraft installieren, dann `./build.ps1` ausführen. `python scripts/package_release.py` erstellt JAR, Quellcode-Archiv, Distributionspaket und Prüfsummen. Testbefehle stehen in der [englischen README](README.md).

**MIT-Lizenz · Copyright 2026 O_O**
