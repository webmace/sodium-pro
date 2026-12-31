package de.vigo.sodiumpro.config;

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
                .setTitle(Component.translatable("sodiumpro.config.title"))
                .setSavingRunnable(config::save);
        ConfigEntryBuilder entries = builder.entryBuilder();
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("sodiumpro.config.category"));

        addToggle(category, entries, "light_optimization", config.lightOptimization,
                value -> config.lightOptimization = value);
        addToggle(category, entries, "redstone_cache", config.redstoneCache,
                value -> config.redstoneCache = value);

        addToggle(category, entries, "pathfinding_throttle", config.pathfindingThrottle,
                value -> config.pathfindingThrottle = value);
        addSlider(category, entries, "pathfinding_distance", config.pathfindingDistance,
                ModConfig.PATHFINDING_MIN, ModConfig.PATHFINDING_MAX, ModConfig.PATHFINDING_DEFAULT,
                value -> config.pathfindingDistance = value);

        category.addEntry(entries.startBooleanToggle(
                        Component.translatable("sodiumpro.config.memory_deduplication"), config.memoryDeduplication)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("sodiumpro.config.memory_deduplication.tooltip"))
                .requireRestart()
                .setSaveConsumer(value -> config.memoryDeduplication = value)
                .build());

        return builder.build();
    }

    private static void addToggle(ConfigCategory category, ConfigEntryBuilder entries, String key, boolean value,
                                  Consumer<Boolean> onSave) {
        category.addEntry(entries.startBooleanToggle(Component.translatable("sodiumpro.config." + key), value)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("sodiumpro.config." + key + ".tooltip"))
                .setSaveConsumer(onSave)
                .build());
    }

    private static void addSlider(ConfigCategory category, ConfigEntryBuilder entries, String key, int value,
                                  int min, int max, int defaultValue, Consumer<Integer> onSave) {
        category.addEntry(entries.startIntSlider(Component.translatable("sodiumpro.config." + key), value, min, max)
                .setDefaultValue(defaultValue)
                .setTextGetter(blocks -> Component.translatable("sodiumpro.config.blocks", blocks))
                .setTooltip(Component.translatable("sodiumpro.config." + key + ".tooltip"))
                .setSaveConsumer(onSave)
                .build());
    }
}
