package de.vigo.becull.config;

import de.vigo.becull.shader.ShaderCompatManager;
import java.util.function.Consumer;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Einzige Klasse mit Cloth-Config-Importen, nur laden, wenn Cloth Config installiert ist. */
final class ClothConfigScreenFactory {
    private ClothConfigScreenFactory() {
    }

    static Screen create(Screen parent) {
        ModConfig config = ModConfig.get();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("becull.config.title"))
                .setSavingRunnable(config::save);
        ConfigEntryBuilder entries = builder.entryBuilder();
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("becull.config.category"));

        addToggle(category, entries, "block_entity_culling", config.blockEntityCulling,
                value -> config.blockEntityCulling = value);
        addSlider(category, entries, "block_entity_distance", config.blockEntityDistance,
                ModConfig.BLOCK_ENTITY_MIN, ModConfig.BLOCK_ENTITY_MAX, ModConfig.BLOCK_ENTITY_DEFAULT,
                value -> config.blockEntityDistance = value);

        addToggle(category, entries, "particle_culling", config.particleCulling,
                value -> config.particleCulling = value);
        addSlider(category, entries, "particle_distance", config.particleDistance,
                ModConfig.PARTICLE_MIN, ModConfig.PARTICLE_MAX, ModConfig.PARTICLE_DEFAULT,
                value -> config.particleDistance = value);

        addToggle(category, entries, "entity_distance_culling", config.entityDistanceCulling,
                value -> config.entityDistanceCulling = value);
        addSlider(category, entries, "entity_distance", config.entityDistance,
                ModConfig.ENTITY_MIN, ModConfig.ENTITY_MAX, ModConfig.ENTITY_DEFAULT,
                value -> config.entityDistance = value);

        addToggle(category, entries, "occlusion_culling", config.occlusionCulling,
                value -> config.occlusionCulling = value);
        addToggle(category, entries, "shader_protection", config.shaderProtection,
                value -> config.shaderProtection = value);
        category.addEntry(entries.startTextDescription(
                Component.translatable("becull.config.shader_status." + ShaderCompatManager.status().key())).build());

        ConfigCategory engine = builder.getOrCreateCategory(Component.translatable("becull.config.category.engine"));

        addToggle(engine, entries, "light_optimization", config.lightOptimization,
                value -> config.lightOptimization = value);
        addToggle(engine, entries, "redstone_cache", config.redstoneCache,
                value -> config.redstoneCache = value);

        addToggle(engine, entries, "pathfinding_throttle", config.pathfindingThrottle,
                value -> config.pathfindingThrottle = value);
        addSlider(engine, entries, "pathfinding_distance", config.pathfindingDistance,
                ModConfig.PATHFINDING_MIN, ModConfig.PATHFINDING_MAX, ModConfig.PATHFINDING_DEFAULT,
                value -> config.pathfindingDistance = value);

        engine.addEntry(entries.startBooleanToggle(
                        Component.translatable("becull.config.memory_deduplication"), config.memoryDeduplication)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("becull.config.memory_deduplication.tooltip"))
                .requireRestart()
                .setSaveConsumer(value -> config.memoryDeduplication = value)
                .build());

        ConfigCategory display = builder.getOrCreateCategory(Component.translatable("becull.config.category.display"));

        addToggle(display, entries, "fps_hud", config.fpsHud,
                value -> config.fpsHud = value);

        return builder.build();
    }

    private static void addToggle(ConfigCategory category, ConfigEntryBuilder entries, String key, boolean value,
                                  Consumer<Boolean> onSave) {
        category.addEntry(entries.startBooleanToggle(Component.translatable("becull.config." + key), value)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("becull.config." + key + ".tooltip"))
                .setSaveConsumer(onSave)
                .build());
    }

    private static void addSlider(ConfigCategory category, ConfigEntryBuilder entries, String key, int value,
                                  int min, int max, int defaultValue, Consumer<Integer> onSave) {
        category.addEntry(entries.startIntSlider(Component.translatable("becull.config." + key), value, min, max)
                .setDefaultValue(defaultValue)
                .setTextGetter(blocks -> Component.translatable("becull.config.blocks", blocks))
                .setTooltip(Component.translatable("becull.config." + key + ".tooltip"))
                .setSaveConsumer(onSave)
                .build());
    }
}
