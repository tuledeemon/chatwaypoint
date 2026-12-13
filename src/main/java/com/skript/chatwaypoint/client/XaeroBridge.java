/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import com.skript.chatwaypoint.client.ChatWaypointClient;
import com.skript.chatwaypoint.client.ConfigManager;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

public final class XaeroBridge {
    private static Boolean cachedAvailable;

    public static boolean isAvailable() {
        if (cachedAvailable == null) {
            cachedAvailable = FabricLoader.getInstance().isModLoaded("xaerominimap");
        }
        return cachedAvailable;
    }

    public static Object addWaypoint(int x, int y, int z, String name, String initials, int color, boolean global, boolean temporary) {
        if (!XaeroBridge.isAvailable()) {
            return null;
        }
        try {
            Object set = XaeroBridge.currentWaypointSet();
            if (set == null) {
                ChatWaypointClient.LOGGER.warn("Xaero current waypoint set is null \u2014 joined a server yet?");
                return null;
            }
            Class<?> wp = Class.forName("xaero.common.minimap.waypoints.Waypoint");
            Constructor<?> ctor = wp.getConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, Integer.TYPE);
            Object waypoint = ctor.newInstance(x, y, z, name, initials, color);
            if (temporary) {
                XaeroBridge.trySetBool(waypoint, "setTemporary", "temporary", true);
            }
            if (global) {
                XaeroBridge.trySetBool(waypoint, "setGlobal", "global", true);
            }
            set.getClass().getMethod("add", wp).invoke(set, waypoint);
            return waypoint;
        }
        catch (Throwable t) {
            ChatWaypointClient.LOGGER.warn("XaeroBridge.addWaypoint failed: {}", (Object)t.toString());
            if (ConfigManager.get().debugLogging) {
                t.printStackTrace();
            }
            return null;
        }
    }

    public static boolean removeWaypoint(Object waypoint) {
        if (waypoint == null || !XaeroBridge.isAvailable()) {
            return false;
        }
        try {
            Object set = XaeroBridge.currentWaypointSet();
            if (set == null) {
                return false;
            }
            Class<?> wp = Class.forName("xaero.common.minimap.waypoints.Waypoint");
            set.getClass().getMethod("remove", wp).invoke(set, waypoint);
            return true;
        }
        catch (Throwable t) {
            ChatWaypointClient.LOGGER.warn("XaeroBridge.removeWaypoint failed: {}", (Object)t.toString());
            return false;
        }
    }

    private static Object currentWaypointSet() throws Exception {
        Class<?> hudSessionCls = Class.forName("xaero.hud.HudSession");
        Object hudSession = hudSessionCls.getMethod("getCurrentSession", new Class[0]).invoke(null, new Object[0]);
        if (hudSession == null) {
            return null;
        }
        Class<?> modulesCls = Class.forName("xaero.hud.minimap.BuiltInHudModules");
        Object minimapModule = modulesCls.getField("MINIMAP").get(null);
        Class<?> hudModuleCls = Class.forName("xaero.hud.module.HudModule");
        Object minimapSession = hudSessionCls.getMethod("getSession", hudModuleCls).invoke(hudSession, minimapModule);
        if (minimapSession == null) {
            return null;
        }
        Object worldManager = minimapSession.getClass().getMethod("getWorldManager", new Class[0]).invoke(minimapSession, new Object[0]);
        if (worldManager == null) {
            return null;
        }
        Object world = worldManager.getClass().getMethod("getCurrentWorld", new Class[0]).invoke(worldManager, new Object[0]);
        if (world == null) {
            return null;
        }
        return world.getClass().getMethod("getCurrentWaypointSet", new Class[0]).invoke(world, new Object[0]);
    }

    private static void trySetBool(Object target, String setter, String fieldName, boolean value) {
        try {
            Method m = target.getClass().getMethod(setter, Boolean.TYPE);
            m.invoke(target, value);
            return;
        }
        catch (NoSuchMethodException m) {
        }
        catch (Throwable m) {
            // empty catch block
        }
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setBoolean(target, value);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

