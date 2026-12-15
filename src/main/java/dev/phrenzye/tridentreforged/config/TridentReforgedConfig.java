package dev.phrenzye.tridentreforged.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent client/server config. In singleplayer the integrated server shares this JVM and config. */
public final class TridentReforgedConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("trident_reforged.json");

    private static final float DEFAULT_IMPALING_DAMAGE = 1.5F;
    private static final float[] IMPALING_DAMAGE_OPTIONS = {1.0F, 1.5F, 2.0F, 2.5F};

    private static volatile float impalingDamagePerLevel = DEFAULT_IMPALING_DAMAGE;
    private static volatile boolean impalingAffectsAllEntities = true;
    private static volatile boolean loyaltyVoidproof = true;
    private static volatile boolean acceleratedReturn = false;
    private static volatile boolean acceleratedReturnAfterVoid = false;

    private TridentReforgedConfig() {}

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        try {
            JsonObject json = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();
            impalingDamagePerLevel = readDamage(json, "impalingDamagePerLevel", DEFAULT_IMPALING_DAMAGE);
            impalingAffectsAllEntities = readBoolean(json, "impalingAffectsAllEntities", true);
            loyaltyVoidproof = readBoolean(json, "loyaltyVoidproof", true);
            acceleratedReturn = readBoolean(json, "acceleratedReturn", false);
            acceleratedReturnAfterVoid = readBoolean(json, "acceleratedReturnAfterVoid", false);
            enforceExclusiveAcceleration();
            save();
        } catch (Exception exception) {
            impalingDamagePerLevel = DEFAULT_IMPALING_DAMAGE;
            impalingAffectsAllEntities = true;
            loyaltyVoidproof = true;
            acceleratedReturn = false;
            acceleratedReturnAfterVoid = false;
            save();
        }
    }

    private static float readDamage(JsonObject json, String key, float fallback) {
        if (!json.has(key) || !json.get(key).isJsonPrimitive()) return fallback;
        float value = json.get(key).getAsFloat();
        for (float option : IMPALING_DAMAGE_OPTIONS) if (Float.compare(option, value) == 0) return option;
        return fallback;
    }

    private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsBoolean() : fallback;
    }

    private static void enforceExclusiveAcceleration() {
        if (acceleratedReturn) acceleratedReturnAfterVoid = false;
    }

    public static synchronized void save() {
        JsonObject json = new JsonObject();
        json.addProperty("impalingDamagePerLevel", impalingDamagePerLevel);
        json.addProperty("impalingAffectsAllEntities", impalingAffectsAllEntities);
        json.addProperty("loyaltyVoidproof", loyaltyVoidproof);
        json.addProperty("acceleratedReturn", acceleratedReturn);
        json.addProperty("acceleratedReturnAfterVoid", acceleratedReturnAfterVoid);
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(json));
        } catch (IOException exception) {
            System.err.println("[Trident Reforged] Could not save config: " + exception.getMessage());
        }
    }

    public static float getImpalingDamagePerLevel() { return impalingDamagePerLevel; }
    public static boolean doesImpalingAffectAllEntities() { return impalingAffectsAllEntities; }
    public static boolean isLoyaltyVoidproofEnabled() { return loyaltyVoidproof; }
    public static boolean isAcceleratedReturnEnabled() { return acceleratedReturn; }
    public static boolean isAcceleratedReturnAfterVoidEnabled() { return acceleratedReturnAfterVoid; }

    public static float[] getImpalingDamageOptions() { return IMPALING_DAMAGE_OPTIONS.clone(); }

    public static synchronized void cycleImpalingDamage() {
        int current = 0;
        for (int i = 0; i < IMPALING_DAMAGE_OPTIONS.length; i++) {
            if (Float.compare(IMPALING_DAMAGE_OPTIONS[i], impalingDamagePerLevel) == 0) current = i;
        }
        impalingDamagePerLevel = IMPALING_DAMAGE_OPTIONS[(current + 1) % IMPALING_DAMAGE_OPTIONS.length];
        save();
    }

    public static synchronized void toggleImpalingTargetMode() { impalingAffectsAllEntities = !impalingAffectsAllEntities; save(); }
    public static synchronized void toggleLoyaltyVoidproof() { loyaltyVoidproof = !loyaltyVoidproof; save(); }

    public static synchronized void toggleAcceleratedReturn() {
        acceleratedReturn = !acceleratedReturn;
        if (acceleratedReturn) acceleratedReturnAfterVoid = false;
        save();
    }

    public static synchronized void toggleAcceleratedReturnAfterVoid() {
        if (acceleratedReturn) return;
        acceleratedReturnAfterVoid = !acceleratedReturnAfterVoid;
        save();
    }

    public static synchronized void reset() {
        impalingDamagePerLevel = DEFAULT_IMPALING_DAMAGE;
        impalingAffectsAllEntities = true;
        loyaltyVoidproof = true;
        acceleratedReturn = false;
        acceleratedReturnAfterVoid = false;
        save();
    }
}
