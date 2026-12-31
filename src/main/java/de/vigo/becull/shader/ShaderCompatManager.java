package de.vigo.becull.shader;

import de.vigo.becull.config.ModConfig;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Erkennt Iris und fragt ab, ob gerade ein Shader oder der Schattendurchlauf laeuft.
 *
 * <p>Die Iris-API wird nur per Reflection angesprochen. Fehlt Iris oder passt die Version nicht, gilt
 * "kein Shader" und das Spiel laeuft normal weiter. Gesucht wird einmal beim Start, danach sind die
 * Abfragen so schnell wie ein normaler Aufruf.
 */
public final class ShaderCompatManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("becull");
    private static final String IRIS_API = "net.irisshaders.iris.api.v0.IrisApi";

    private static final boolean IRIS_INSTALLED = FabricLoader.getInstance().isModLoaded("iris");
    private static final MethodHandle SHADER_PACK_IN_USE = find("isShaderPackInUse");
    private static final MethodHandle RENDERING_SHADOW_PASS = find("isRenderingShadowPass");

    private static boolean failed;

    public enum Status {
        NO_IRIS("no_iris"),
        INCOMPATIBLE("incompatible"),
        INACTIVE("inactive"),
        ACTIVE("active"),
        UNPROTECTED("unprotected");

        private final String key;

        Status(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }
    }

    private ShaderCompatManager() {
    }

    /** Laedt die Klasse beim Spielstart und sucht damit die Iris-API. */
    public static void init() {
        if (!IRIS_INSTALLED) {
            LOGGER.info("Iris nicht installiert, Shader-Schutz wird nicht gebraucht");
        } else if (isUsable()) {
            LOGGER.info("Iris erkannt, Shader-Schutz bereit");
        }
    }

    /** Soll das Occlusion-Culling gerade vorsichtiger arbeiten? */
    public static boolean isCautious() {
        return ModConfig.get().shaderProtection && isShaderActive();
    }

    public static boolean isShaderActive() {
        return ask(SHADER_PACK_IN_USE);
    }

    public static boolean isShadowPass() {
        return ask(RENDERING_SHADOW_PASS);
    }

    public static Status status() {
        if (!IRIS_INSTALLED) {
            return Status.NO_IRIS;
        }
        boolean active = isShaderActive();
        if (!isUsable()) {
            return Status.INCOMPATIBLE;
        }
        if (!active) {
            return Status.INACTIVE;
        }
        return ModConfig.get().shaderProtection ? Status.ACTIVE : Status.UNPROTECTED;
    }

    private static boolean isUsable() {
        return SHADER_PACK_IN_USE != null && RENDERING_SHADOW_PASS != null && !failed;
    }

    private static MethodHandle find(String method) {
        if (!IRIS_INSTALLED) {
            return null;
        }
        try {
            Class<?> api = Class.forName(IRIS_API);
            Object instance = api.getMethod("getInstance").invoke(null);
            return MethodHandles.publicLookup()
                    .findVirtual(api, method, MethodType.methodType(boolean.class))
                    .bindTo(instance);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            LOGGER.warn("Iris-API-Methode {} nicht nutzbar, Shader-Schutz ist aus", method, e);
            return null;
        }
    }

    private static boolean ask(MethodHandle question) {
        if (question == null || failed) {
            return false;
        }
        try {
            return (boolean) question.invokeExact();
        } catch (Throwable e) {
            // Nur einmal melden, sonst stuende es in jedem Bild im Log.
            failed = true;
            LOGGER.warn("Iris-Abfrage fehlgeschlagen, Shader-Schutz ist aus", e);
            return false;
        }
    }
}
