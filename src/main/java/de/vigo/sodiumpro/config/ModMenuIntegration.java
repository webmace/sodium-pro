package de.vigo.sodiumpro.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            // null bedeutet fuer Mod Menu: kein Einstellungs-Knopf.
            return parent -> null;
        }
        // Erst hier wird die Klasse mit den Cloth-Importen geladen.
        return ClothConfigScreenFactory::create;
    }
}
