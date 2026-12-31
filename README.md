# Sodium Pro

**Entlastet Prozessor und Speicher.** Inoffizielle Mod für Minecraft 26.2 (Fabric), nicht vom Sodium-Team.
*Takes load off CPU and memory. An unofficial mod for Minecraft 26.2 (Fabric), not made by the Sodium team.*

[Webseite, Download und Modpack / Website, download and modpack](https://webmace.github.io/sodium-pro/)

## Deutsch

`sodium-pro-26.2-2.0.1.jar` in den `mods`-Ordner legen (Fabric Loader ab 0.19.3). Für das Menü brauchst du Fabric API, Mod Menu und Cloth Config. Mit Iris 1.11.4 nimm Sodium 0.9.2, denn mit 0.9.4 startet das Spiel nicht.

- Licht und Redstone rechnen nichts doppelt, das Ergebnis bleibt wie in Vanilla.
- Weit entfernte, friedliche Tiere suchen ihren Weg seltener.
- Gleiche Blockformen liegen nur einmal im Speicher. Ist FerriteCore dabei, übernimmt das FerriteCore.
- Redstone und Wegfindung wirken nur im Einzelspieler und als LAN-Gastgeber.
- Bis 1.0.0 steckten hier auch die Culling-Funktionen. Sie sind jetzt in [Sodium+](https://github.com/webmace/sodium-plus).

## English

Put `sodium-pro-26.2-2.0.1.jar` into your `mods` folder (Fabric Loader 0.19.3 or newer). The settings menu needs Fabric API, Mod Menu and Cloth Config. With Iris 1.11.4, use Sodium 0.9.2, because the game does not start with 0.9.4.

- Light and redstone are not calculated twice, the result stays the same as in vanilla.
- Distant peaceful animals look for their path less often.
- Identical block shapes are kept in memory only once. With FerriteCore installed, FerriteCore does this.
- Redstone and pathfinding only apply in singleplayer and as LAN host.
- Up to 1.0.0 this mod also contained the culling features. They are now in [Sodium+](https://github.com/webmace/sodium-plus).

## Bauen / Building

`./gradlew build` (JDK 27), das Jar liegt danach in `build/libs`. *The jar is then in `build/libs`.*

## Lizenz / License

[MIT](LICENSE). Nicht mit dem Sodium-Projekt, Mojang oder Microsoft verbunden und nicht von ihnen genehmigt. *Not affiliated with or approved by the Sodium project, Mojang or Microsoft.*
