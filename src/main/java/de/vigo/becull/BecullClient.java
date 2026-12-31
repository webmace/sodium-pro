package de.vigo.becull;

import de.vigo.becull.shader.ShaderCompatManager;
import net.fabricmc.api.ClientModInitializer;

public final class BecullClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ShaderCompatManager.init();
    }
}
