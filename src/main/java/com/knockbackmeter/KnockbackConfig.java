package com.knockbackmeter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class KnockbackConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("knockbackmeter.json");

    private static KnockbackConfig instance = new KnockbackConfig();

    /** Master switch. */
    public boolean enabled = true;
    /** true = print in chat, false = show on the action bar (above the hotbar). */
    public boolean showInChat = false;
    /** Optional: also show the rolling average of your last N hits. */
    public boolean showAverage = false;
    /** How many recent hits the average covers (2-50). */
    public int averageSamples = 10;
    /** Optional: also show the knockback angle in degrees. */
    public boolean showAngle = false;
    /** Decimal places (1-3). */
    public int decimals = 2;

    public static KnockbackConfig get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                KnockbackConfig loaded = GSON.fromJson(Files.readString(FILE), KnockbackConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            }
        } catch (Exception e) {
            System.err.println("[KnockbackMeter] Could not read config, using defaults: " + e);
        }
        instance.averageSamples = Math.max(2, Math.min(50, instance.averageSamples));
        instance.decimals = Math.max(1, Math.min(3, instance.decimals));
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[KnockbackMeter] Could not save config: " + e);
        }
    }
}
