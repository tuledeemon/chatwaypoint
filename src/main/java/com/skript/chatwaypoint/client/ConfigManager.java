/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.skript.chatwaypoint.client.ChatWaypointClient;
import com.skript.chatwaypoint.client.Config;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path configPath;
    private static Config current;

    public static Config get() {
        return current;
    }

    public static void apply(Config next) {
        current = next;
        ConfigManager.save();
    }

    public static Path path() {
        return configPath;
    }

    public static void init() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("chatwaypoint.json");
        ConfigManager.load();
    }

    public static void load() {
        try {
            String json;
            Config loaded;
            if (Files.exists(configPath, new LinkOption[0]) && (loaded = (Config)GSON.fromJson(json = Files.readString(configPath), Config.class)) != null) {
                current = loaded;
                return;
            }
        }
        catch (Exception e) {
            ChatWaypointClient.LOGGER.warn("Failed to load config, using defaults: {}", (Object)e.getMessage());
        }
        current = new Config();
        ConfigManager.save();
    }

    public static void save() {
        try {
            Files.createDirectories(configPath.getParent(), new FileAttribute[0]);
            Files.writeString(configPath, (CharSequence)GSON.toJson((Object)current), new OpenOption[0]);
        }
        catch (IOException e) {
            ChatWaypointClient.LOGGER.warn("Failed to save config: {}", (Object)e.getMessage());
        }
    }

    public static String setField(String key, String rawValue) {
        try {
            Field f = Config.class.getField(key);
            Object converted = ConfigManager.convert(f.getType(), rawValue);
            f.set(current, converted);
            ConfigManager.save();
            return String.valueOf(converted);
        }
        catch (NoSuchFieldException e) {
            return null;
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to set " + key + ": " + e.getMessage(), e);
        }
    }

    public static String getField(String key) {
        try {
            Field f = Config.class.getField(key);
            Object v = f.get(current);
            return String.valueOf(v);
        }
        catch (NoSuchFieldException e) {
            return null;
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static List<String> listKeys() {
        ArrayList<String> out = new ArrayList<String>();
        for (Field f : Config.class.getFields()) {
            out.add(f.getName());
        }
        Collections.sort(out);
        return out;
    }

    private static Object convert(Class<?> type, String v) {
        if (type == Boolean.TYPE || type == Boolean.class) {
            return Boolean.parseBoolean(v);
        }
        if (type == Integer.TYPE || type == Integer.class) {
            return Integer.parseInt(v);
        }
        if (type == Long.TYPE || type == Long.class) {
            return Long.parseLong(v);
        }
        if (type == Double.TYPE || type == Double.class) {
            return Double.parseDouble(v);
        }
        if (type == Float.TYPE || type == Float.class) {
            return Float.valueOf(Float.parseFloat(v));
        }
        if (type == String.class) {
            return v;
        }
        if (List.class.isAssignableFrom(type)) {
            ArrayList<String> list = new ArrayList<String>();
            if (!v.isBlank()) {
                for (String s : v.split(",")) {
                    list.add(s.trim());
                }
            }
            return list;
        }
        throw new IllegalArgumentException("Unsupported config type: " + type.getSimpleName());
    }

    static {
        current = new Config();
    }
}

