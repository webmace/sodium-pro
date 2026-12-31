package de.vigo.becull.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModConfig {
    // Vanilla zeichnet normale Block-Entities ohnehin nur bis 64 Bloecke.
    public static final int BLOCK_ENTITY_MIN = 8;
    public static final int BLOCK_ENTITY_MAX = 64;
    public static final int BLOCK_ENTITY_DEFAULT = 64;

    public static final int PARTICLE_MIN = 4;
    public static final int PARTICLE_MAX = 128;
    public static final int PARTICLE_DEFAULT = 32;

    public static final int ENTITY_MIN = 8;
    public static final int ENTITY_MAX = 256;
    public static final int ENTITY_DEFAULT = 48;

    public static final int PATHFINDING_MIN = 16;
    public static final int PATHFINDING_MAX = 128;
    public static final int PATHFINDING_DEFAULT = 32;

    private static final Logger LOGGER = LoggerFactory.getLogger("becull");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("becull.json");

    private static ModConfig instance = load();

    // Diese Felder landen in der JSON-Datei. Fehlt dort eines, gilt der Standardwert.
    public boolean blockEntityCulling = true;
    public boolean particleCulling = true;
    public boolean entityDistanceCulling = true;
    public boolean occlusionCulling = true;
    public boolean shaderProtection = true;
    public boolean fpsHud = true;
    public boolean lightOptimization = true;
    public boolean redstoneCache = true;
    public boolean pathfindingThrottle = true;
    // Wirkt beim Spielstart, wenn Minecraft die BlockStates anlegt.
    public boolean memoryDeduplication = true;
    public int blockEntityDistance = BLOCK_ENTITY_DEFAULT;
    public int particleDistance = PARTICLE_DEFAULT;
    public int entityDistance = ENTITY_DEFAULT;
    public int pathfindingDistance = PATHFINDING_DEFAULT;

    private ModConfig() {
    }

    public static ModConfig get() {
        return instance;
    }

    public static void reload() {
        instance = load();
    }

    private static ModConfig load() {
        if (Files.notExists(FILE)) {
            ModConfig config = new ModConfig();
            config.save();
            return config;
        }
        try {
            ModConfig config = GSON.fromJson(Files.readString(FILE), ModConfig.class);
            if (config != null) {
                config.clamp();
                return config;
            }
            LOGGER.warn("{} ist leer, nutze Standardwerte", FILE);
        } catch (IOException | JsonParseException e) {
            LOGGER.error("{} ist nicht lesbar, nutze Standardwerte", FILE, e);
        }
        return new ModConfig();
    }

    public void save() {
        clamp();
        Path temp = FILE.resolveSibling("becull.json.tmp");
        try {
            Files.createDirectories(FILE.getParent());
            // Erst daneben schreiben, dann ersetzen: So bleibt nie eine halbe Datei zurueck.
            Files.writeString(temp, GSON.toJson(this));
            Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.error("Konnte {} nicht speichern", FILE, e);
        }
    }

    private void clamp() {
        blockEntityDistance = Math.clamp(blockEntityDistance, BLOCK_ENTITY_MIN, BLOCK_ENTITY_MAX);
        particleDistance = Math.clamp(particleDistance, PARTICLE_MIN, PARTICLE_MAX);
        entityDistance = Math.clamp(entityDistance, ENTITY_MIN, ENTITY_MAX);
        pathfindingDistance = Math.clamp(pathfindingDistance, PATHFINDING_MIN, PATHFINDING_MAX);
    }
}
