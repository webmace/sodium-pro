# Sodium Pro

**Was du nicht siehst, kostet keine FPS.** Inoffizielle Client-Mod für Minecraft 26.2 (Fabric), die neben Sodium läuft.
*What you can't see costs no FPS. An unofficial client mod for Minecraft 26.2 (Fabric) that runs next to Sodium.*

[Download](https://github.com/webmace/sodium-pro/releases/latest) · [Webseite / Website](https://webmace.github.io/sodium-pro/) · [Fehler melden / Report a bug](https://github.com/webmace/sodium-pro/issues)

**[Deutsch](#deutsch) · [English](#english)**

---

## Deutsch

### Installation

1. [Fabric Loader](https://fabricmc.net/use/installer/) **0.19.3** oder neuer für **Minecraft 26.2** installieren.
2. `sodium-pro-26.2-1.0.0.jar` aus den [Releases](https://github.com/webmace/sodium-pro/releases/latest) in den `mods`-Ordner legen.
   Windows: `%appdata%\.minecraft\mods`, Linux: `~/.minecraft/mods`, macOS: `~/Library/Application Support/minecraft/mods`
3. Spiel starten. Alles ist von Anfang an eingeschaltet.

| Mod | Nötig? |
|---|---|
| Sodium 0.9.4 | optional, sehr zu empfehlen |
| Mod Menu und Cloth Config | optional, für das Menü im Spiel |
| Fabric API | nur wenn du Mod Menu benutzt, Sodium Pro selbst braucht sie nicht |

### Funktionen

- **Occlusion-Culling:** Tiere und Truhen, die komplett hinter soliden Blöcken liegen, werden nicht gezeichnet. Die Prüfung läuft in einem Hintergrund-Thread.
- **Distanz- und Sichtfeld-Culling:** für Truhen, Schilder, Banner, Partikel (ab 32 Blöcken), Items und friedliche Tiere (ab 48 Blöcken). Spieler, Monster und Bosse sind von der Distanzgrenze nie betroffen.
- **Shader-Schutz:** Läuft mit Iris ein Shader, arbeitet das Occlusion-Culling vorsichtiger. Schatten verdeckter Objekte bleiben erhalten.
- **Licht und Redstone:** überspringt unnötige Licht-Prüfungen und doppelte Redstone-Rechnungen. Das Ergebnis bleibt wie in Vanilla.
- **RAM-Deduplizierung:** gleiche Blockformen liegen nur einmal im Speicher (rund 9 MB weniger). Mit FerriteCore automatisch aus.
- **Wegfindung:** Friedliche Tiere, die weiter als 32 Blöcke entfernt sind, rechnen teure Schritte nur jeden 4. Tick. Ihre Wege können dadurch leicht abweichen.
- **FPS- und RAM-Anzeige:** eine kleine Zeile oben links.

Jede Funktion hat im Menü einen eigenen Schalter. Ohne Menü geht es in `config/becull.json`. Redstone und Wegfindung wirken nur im Einzelspieler und als LAN-Gastgeber.

### Wie viel bringt es?

| Szene | nur Sodium 0.9.4 | mit Sodium Pro |
|---|---|---|
| Basis mit 714 Truhen, fast alles verdeckt | ca. 800 FPS | ca. 1850 FPS |
| Freies Gelände | 1875 FPS | 1877 FPS |

Gemessen mit der letzten Vorabversion vor 1.0.0 auf einer Radeon RX 6600 bei 1854 × 984 Pixeln. Die Werte schwanken von Lauf zu Lauf deutlich. Mit aktivem Shader war kein Gewinn messbar.

### Kompatibilität

- **Iris 1.11.4:** mit Sodium 0.9.2 und Complementary Unbound getestet. Sodium 0.9.4 lehnt Iris 1.11.4 und älter ab.
- **Lithium, FerriteCore:** laufen zusammen mit Sodium Pro.
- **EntityCulling:** macht Ähnliches, nutze nur eine der beiden Mods.
- **Vulkan-Backend:** noch nicht getestet.

### Selbst bauen

Du brauchst JDK 27.

```bash
git clone https://github.com/webmace/sodium-pro.git
cd sodium-pro
./gradlew build
```

Die fertige Mod liegt danach in `build/libs/`. Unter Windows heißt der letzte Befehl `gradlew.bat build`.

---

## English

### Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) **0.19.3** or newer for **Minecraft 26.2**.
2. Put `sodium-pro-26.2-1.0.0.jar` from the [releases](https://github.com/webmace/sodium-pro/releases/latest) into your `mods` folder.
   Windows: `%appdata%\.minecraft\mods`, Linux: `~/.minecraft/mods`, macOS: `~/Library/Application Support/minecraft/mods`
3. Start the game. Everything is on by default.

| Mod | Required? |
|---|---|
| Sodium 0.9.4 | optional, highly recommended |
| Mod Menu and Cloth Config | optional, for the in-game settings |
| Fabric API | only if you use Mod Menu, Sodium Pro itself does not need it |

### Features

- **Occlusion culling:** mobs and chests completely behind solid blocks are not rendered. The checks run on a background thread.
- **Distance and view culling:** for chests, signs, banners, particles (beyond 32 blocks), items and passive mobs (beyond 48 blocks). The distance limit never affects players, monsters or bosses.
- **Shader protection:** occlusion culling is more careful while an Iris shader is active. Shadows of hidden objects are kept.
- **Light and redstone:** skips unnecessary light checks and repeated redstone calculations. Results stay identical to vanilla.
- **Memory deduplication:** equal block shapes are stored only once (about 9 MB less). Automatically off with FerriteCore.
- **Pathfinding:** passive mobs more than 32 blocks away only run expensive steps every 4th tick. Their paths may differ slightly.
- **FPS and RAM display:** one small line in the top left corner.

Every feature has its own switch in the settings, or in `config/becull.json` without the menu. Redstone and pathfinding only take effect in singleplayer and as a LAN host.

### How much does it help?

| Scene | Sodium 0.9.4 only | with Sodium Pro |
|---|---|---|
| Base with 714 chests, almost everything hidden | about 800 FPS | about 1850 FPS |
| Open terrain | 1875 FPS | 1877 FPS |

Measured with the last pre-release before 1.0.0 on a Radeon RX 6600 at 1854 × 984 pixels. Results vary noticeably between runs. There was no measurable gain with an active shader.

### Compatibility

- **Iris 1.11.4:** tested with Sodium 0.9.2 and Complementary Unbound. Sodium 0.9.4 does not accept Iris 1.11.4 or older.
- **Lithium, FerriteCore:** work together with Sodium Pro.
- **EntityCulling:** does a similar job, use only one of the two.
- **Vulkan backend:** not tested yet.

### Building

You need JDK 27.

```bash
git clone https://github.com/webmace/sodium-pro.git
cd sodium-pro
./gradlew build
```

The finished mod is in `build/libs/`. On Windows, the last command is `gradlew.bat build`.

---

## Lizenz / License

[MIT](LICENSE). Der Code wurde mit generativer KI (Claude) erstellt. *The code was created with generative AI (Claude).*

Nicht mit dem Sodium-Projekt, Mojang oder Microsoft verbunden und nicht von ihnen genehmigt. *Not affiliated with or approved by the Sodium project, Mojang or Microsoft.*
