# MCSplit 1.0.1 — Fabric 1.21.1

**Author: O_O**

Control up to 8 persistent player bodies with one Minecraft account. Switch instantly with Right Alt, keep separate inventories, positions and equipment, and configure everything from the pause menu. Supports Accessories, Curios Fabric and Trinkets. Requires Fabric 1.21.1; multiplayer servers need the mod too.

Eine Mod für mehrere Spielfiguren mit einem angemeldeten Minecraft-Account.

## Installation

1. Minecraft **Java Edition 1.21.1**, **Java 21** und [Fabric Loader](https://fabricmc.net/use/installer/) **0.16.14 oder neuer** installieren.
2. `mcsplit-1.0.1.jar` und eine passende Fabric-API-JAR in den `mods`-Ordner legen.
3. Für Multiplayer müssen **beide JARs auch auf dem Fabric-Server** installiert sein. Andere Spieler benötigen MCSplit nur, wenn sie selbst Figuren verwalten möchten. Installierte Ausrüstungsmods benötigen weiterhin ihre üblichen Client- und Server-Abhängigkeiten.
4. Für Einzelspieler reicht die Installation im eigenen Client. Der integrierte Server übernimmt die Figuren.

Der Server kann `online-mode=true` behalten. Es werden keine zusätzlichen Microsoft-Accounts oder Passwörter benötigt.

## Bedienung

- Welt betreten → **Escape → MCSplit** (oben links).
- **Players** auf beispielsweise **3** stellen; die Anzahl schließt deine aktive Figur ein.
- **Apply player settings** drücken. Zusätzliche Figuren starten mit leerem Inventar an deiner Position und erhalten zufällige Namen wie `Split_a1b2c3d4`.
- Mit **Right Alt** (rechte Alt-Taste / AltGr) allein durch die Figuren wechseln. Alternativ **Switch to next player** oder eine nummerierte Figur im Menü wählen. Beim Überfahren der Nummer erscheint ihr Name.
- Über **Switch key** eine andere Taste festlegen. **Require Left Alt** schaltet die linke Alt-Taste als Pflichtmodifikator ein oder aus. Bei eingeschalteter Option hältst du Left Alt und drückst deine Wechseltaste, beispielsweise Left Alt + Right Alt oder Left Alt + S. Du kannst auch Left Alt selbst als Wechseltaste festlegen: Dann genügt Left Alt allein, unabhängig vom Modifikator-Schalter. Ohne Modifikator belegt die gewählte Taste diese Aktion auch dann, wenn Minecraft sie bereits verwendet.
- **HUD** blendet Namen und Nummer der aktiven Figur ein oder aus.
- **Idle body damage** legt fest, ob unkontrollierte Figuren Schaden nehmen können; standardmäßig ist dieser Schaden ausgeschaltet. Die aktive Figur unterliegt den normalen Spielregeln.

Standard ist Right Alt allein und Require Left Alt: Off. Die normale S-Taste zum Rückwärtslaufen bleibt bei der Standardeinstellung erhalten. Die frühere Standardeinstellung AltGr + S wird beim Laden automatisch auf Right Alt allein umgestellt; individuell gewählte andere Tasten bleiben erhalten. Die Mod registriert das Tastenkürzel direkt; es wird im MCSplit-Menü geändert, nicht in der normalen Tastenbelegung.

## Verhalten und Grenzen

Jede Figur behält Position, Dimension, Blickrichtung, Inventar inklusive Rüstung und Nebenhand, Endertruhe, Leben, Hunger, Erfahrung, Statuseffekte und Respawnpunkt. Unkontrollierte Figuren sind echte serverseitige Spielerentitäten ohne eigene Netzwerkverbindung. Sie führen keine Aktionen selbstständig aus und bleiben der Weltphysik ausgesetzt. Sie können unter anderem von Wasser oder anderen Entitäten bewegt werden und Gegenstände aufsammeln.

**Es entstehen keine weiteren lizenzierten Minecraft-Accounts.** Beim Wechsel wird der Zustand der ausgewählten Figur auf deinen angemeldeten Spieler übertragen und die vorherige Figur bleibt als zusätzliche Spielerentität zurück. Die Anmeldung und UUID, der sichtbare Accountname der gesteuerten Figur, Chatidentität, Berechtigungen, Fortschritte, Statistiken und Item-Cooldowns bleiben am echten Account. Der zufällige Figurenname wird für die aktive Figur im MCSplit-Menü und HUD angezeigt; inaktive Figuren haben diesen Namen auch in der Welt und Spielerliste. Skins sind die normalen Minecraft-Standardskins.

Ein Wechsel funktioniert nur, wenn die aktive Figur lebt, wach ist, nicht in einem Fahrzeug sitzt und kein Dimensionswechsel aussteht. Unkontrollierte tote Figuren werden nach der Todesanimation nach den normalen Respawnregeln neu erzeugt; Endertruhe und `keepInventory` werden berücksichtigt. Auf Hardcore-Welten wird der zusätzliche Figuren-Respawn derzeit ebenfalls ausgeführt; Hardcore ist daher kein unterstützter Spielmodus.

Bis zu **8 Figuren pro Account**, maximal **32 gleichzeitig aktive Zusatzfiguren pro Server**. Ein Verkleinern der Anzahl archiviert die übrigen Figuren mit ihrem Inventar; eine spätere Erhöhung stellt sie wieder her. Beim Verlassen verschwinden die Zusatzfiguren aus der Welt, ihre Zustände bleiben gespeichert. Beim Wiederbeitreten werden sie geladen. Die Slots sind je Welt und Account getrennt.

Spieler mit bereits gespeicherten Gruppen werden beim Beitritt wiederhergestellt; die Grenze von 32 wird beim Vergrößern einer Gruppe geprüft. Sie ist kein harter Login-Grenzwert.

Kein Support für beliebige Vanilla-/Paper-Server ohne diese Mod. Kompatibilität mit anderen Mods für Inventare, Attribute, Spieleridentität, Respawn oder zusätzliche Dimensionen muss separat geprüft werden. Weitere, hier nicht genannte Mod-Inventare und Fähigkeiten werden nicht automatisch übertragen.

## Accessories, Curios Fabric und Trinkets

Die Zusatzslots werden pro Figur gespeichert: funktionale Ausrüstung, Kosmetikslots, Item-Komponenten, Slot-Erweiterungen und Sichtbarkeitseinstellungen. Beim Wechsel wird die vorherige Ausrüstung über die Lifecycle-Hooks der jeweiligen Mod abgelegt, der Zielzustand geladen und vollständig synchronisiert. Auch ein leerer Zielzustand leert die Zusatzslots. Die Mods sind optional und werden nicht in MCSplit eingebettet.

Trinkets-Slots werden pro Figur gespeichert, einschlie�lich Item-Komponenten, Slot-Erweiterungen und Ausr�stungsattributen. �ltere Zust�nde laden Trinkets-Daten aus Cardinal Components. Beim Accessories Trinkets Compatibility Layer �bernimmt die Accessories-Integration die gespeicherten Slots.

Getestete Versionen:

- **Trinkets 3.10.0** mit der darin enthaltenen **Cardinal Components API 6.1.0**.
- **Accessories 1.1.0-beta.54+1.21.1**, Fabric-Ausgabe, mit **owo-lib 0.12.15.4+1.21**.
- **Curios Fabric 9.7.1+1.21.1** mit **Gemini 1.0.6** und **Fabric Loader 0.19.5**.
- Bei gemeinsamer Installation verwaltet Curios Fabric die Ausrüstung. MCSplit speichert dann diesen gemeinsamen Bestand inklusive importierter Accessories- und Trinkets-Slots einmal, um doppelte Inventare zu vermeiden. Getestet wird der gemeinsame Curios-Bestand, den dessen Inventarmenü benutzt. Bei direktem Beschreiben über die Accessories-API wurde in der Curios-Fabric-9.7.1-Bridge eine ClassCastException festgestellt; diese allgemeine Bridge-Inkompatibilität zwischen den Drittmods wird durch MCSplit nicht behoben.

Das ist die Fabric-Implementierung von Curios. Forge-/NeoForge-JARs können in dieser Fabric-Mod nicht geladen werden. Die Ausrüstungsmods und ihre Abhängigkeiten wie bisher im Modpack belassen; für den Fix nur die alte MCSplit-JAR durch 1.0.1 ersetzen (auch auf dem Server).

Ältere MCSplit-Spielerzustände werden aus den darin gespeicherten Accessories-Attachments bzw. Curios-Komponenten eingelesen. Bereits durch ältere Versionen verursachte Ausrüstungskopien werden nicht automatisch gelöscht. Das nachträgliche Wechseln des Ausrüstungs-Backends durch Hinzufügen oder Entfernen von Curios ist keine getestete Datenmigration.

Quellen: [Accessories](https://github.com/wisp-forest/accessories), [Curios Fabric](https://github.com/FromtheArakiel/Curios-Fabric), [Curios Fabric 9.7.1](https://www.curseforge.com/minecraft/mc-mods/curios-refabric/files/9786652), [Gemini 1.0.6](https://www.curseforge.com/minecraft/mc-mods/geminilib/files/9786101).

## Speicher und Sicherungen

- Welt: `<world>/mcsplit/<account-uuid>.dat`
- Vorherige Version: gleiche Datei mit `.bak`
- Client: `config/mcsplit-client.json`
- Automatisches Speichern alle 10 Sekunden, bei Einstellungen, Wechsel, Verlassen und Serverstopp.

Dateien werden über eine temporäre Datei ersetzt. Die aktive Figur wird weiterhin von Minecraft in den normalen Spielerdaten gespeichert. Beim Laden sind diese Daten für die aktive Figur maßgeblich. **Die beiden Speichersysteme bilden keine gemeinsame Transaktion:** Bei einem Absturz während eines Wechsels oder Speichervorgangs können Zustände zurückrollen. Vor Nutzung in einer wertvollen Welt eine vollständige Weltsicherung anlegen; `.bak` ersetzt keine Weltsicherung.

## Bauen

```powershell
.\build.ps1
```

Der Helfer sucht ein JDK 25 für Gradle (auch unter `.tools/jdk-25*`). Zusätzlich muss JDK 21 als Minecraft-Toolchain installiert sein. Alternativ `JAVA_HOME` auf JDK 25 setzen und `./gradlew.bat build` ausführen. Gradle Wrapper 9.7.0 und Loom 1.18.4 werden verwendet, da die aktuellen Curios-Bibliotheken diese Build-Werkzeuge voraussetzen. Die fertige Mod läuft weiterhin unter Java 21. Internetzugriff wird für den ersten Build benötigt. Ergebnis: `build/libs/mcsplit-1.0.1.jar`. Die Datei mit `-sources` ist nur Quellcode und gehört nicht in den Mods-Ordner.

## Prüfen

```powershell
.\build.ps1 -SmokeTest
.\build.ps1 -SmokeTest -Accessories
.\build.ps1 -SmokeTest -Curios
.\build.ps1 -SmokeTest -Accessories -Curios
```

Der Test startet einen separaten Minecraft-Server auf Port **25579** im Ordner `run-smoke`. Für diesen eigenen Testserver `run-smoke/eula.txt` mit `eula=true` anlegen und die [Minecraft EULA](https://www.minecraft.net/eula) beachten. Er wird automatisch beendet. `run-smoke/smoke-result.txt` enthält PASS oder FAIL. Der Testcode wird nicht in die ausgelieferte Mod-JAR gepackt.

Die Testmatrix prüft getrennte funktionale und kosmetische Ausrüstung, Item-Komponenten, Renderflags, leere Zielfiguren, ältere Speicherformate und Speichern/Wiederherstellen mit Accessories, Curios und beiden zusammen. Zusätzlich geprüft: drei Welt-Spielerentitäten, getrennte Inventare und Endertruhen, Leben/Hunger/Erfahrung, Oberwelt-/Nether-Wechsel, Speichern und Wiederherstellen sowie Entfernen der Figuren beim Ausloggen. Der frühere Clientstart einschließlich integriertem Server wurde ausgeführt. Die neue Ausrüstungssynchronisierung wurde serverseitig ausgeführt; eine visuelle Prüfung der Accessory-Darstellung im Client ist noch offen. Die vollständige visuelle Menü- und Tastenkürzelprüfung wurde durch einen physischen Escape-Tastendruck gestoppt und ist offen. Eine Verbindung von zwei vollständigen Clients zu einem dedizierten Online-Mode-Server wurde nicht getestet.

Technische Referenz: [Fabric Networking API](https://maven.fabricmc.net/docs/fabric-api-0.116.6+1.21.1/net/fabricmc/fabric/api/networking/v1/ServerPlayNetworking.html), [Yarn 1.21.1](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/server/network/ServerPlayerEntity.html).
