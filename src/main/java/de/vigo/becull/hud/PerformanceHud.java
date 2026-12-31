package de.vigo.becull.hud;

import de.vigo.becull.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;

/** Kleine Zeile oben links. Der Text entsteht nur zweimal pro Sekunde, dazwischen wird er nur gezeichnet. */
public final class PerformanceHud {
    private static final long REFRESH_MS = 500;
    private static final int X = 4;
    private static final int Y = 4;
    private static final int PADDING = 2;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int BACKGROUND_COLOR = 0x80000000;

    private static FormattedCharSequence line;
    private static int lineWidth;
    private static long nextRefresh;

    private PerformanceHud() {
    }

    public static void extract(Minecraft minecraft, GuiGraphicsExtractor graphics) {
        // F3 steht an derselben Stelle und zeigt die Werte ohnehin.
        if (!ModConfig.get().fpsHud || minecraft.getDebugOverlay().showDebugScreen()) {
            return;
        }
        long now = Util.getMillis();
        if (line == null || now >= nextRefresh) {
            nextRefresh = now + REFRESH_MS;
            Runtime runtime = Runtime.getRuntime();
            String text = format(minecraft.getFps(), runtime.totalMemory() - runtime.freeMemory(), runtime.maxMemory());
            line = Component.literal(text).getVisualOrderText();
            lineWidth = minecraft.font.width(line);
        }
        graphics.fill(X - PADDING, Y - PADDING, X + lineWidth + PADDING, Y + minecraft.font.lineHeight, BACKGROUND_COLOR);
        graphics.text(minecraft.font, line, X, Y, TEXT_COLOR, false);
    }

    static String format(int fps, long usedBytes, long maxBytes) {
        return "FPS: " + fps + " | RAM: " + usedBytes * 100 / maxBytes + "%";
    }
}
