/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import com.skript.chatwaypoint.client.Config;
import com.skript.chatwaypoint.client.ConfigManager;
import com.skript.chatwaypoint.client.XaeroBridge;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class WaypointTracker {
    private static final List<Tracked> ACTIVE = new ArrayList<Tracked>();
    private static final ConcurrentMap<String, Long> RECENT = new ConcurrentHashMap<String, Long>();

    public static synchronized boolean tryAdd(int x, int y, int z) {
        Config cfg = ConfigManager.get();
        String key = x + ":" + y + ":" + z;
        long now = System.currentTimeMillis();
        Long last = (Long)RECENT.get(key);
        if (last != null && now - last < (long)cfg.duplicateCooldownMs) {
            return false;
        }
        RECENT.put(key, now);
        String name = cfg.waypointNameFormat.replace("{x}", Integer.toString(x)).replace("{y}", Integer.toString(y)).replace("{z}", Integer.toString(z));
        Object wp = XaeroBridge.addWaypoint(x, y, z, name, cfg.waypointSymbol, cfg.waypointColor, cfg.waypointGlobal, cfg.temporary);
        if (cfg.temporary && wp != null) {
            ACTIVE.add(new Tracked(x, y, z, wp));
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            if (cfg.actionBarOnAdd) {
                MutableComponent msg = wp != null ? Component.literal((String)("\u00a7aWaypoint added: \u00a7f" + name)) : (XaeroBridge.isAvailable() ? Component.literal((String)"\u00a7cFailed to add waypoint (Xaero API mismatch)") : Component.literal((String)"\u00a7eXaero's Minimap not detected \u2014 install it to use waypoints"));
                mc.gui.setOverlayMessage((Component)msg, false);
            }
            if (cfg.playSoundOnAdd && wp != null) {
                WaypointTracker.playSound(mc.player, cfg.addSound, 1.0f);
            }
        }
        return wp != null;
    }

    public static void onClientTick() {
        Config cfg = ConfigManager.get();
        if (!cfg.enabled || ACTIVE.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        double radius = Math.max(0.5, cfg.arrivalRadius);
        double radiusSq = radius * radius;
        Iterator<Tracked> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Tracked t = it.next();
            double dx = player.getX() - ((double)t.x + 0.5);
            double d = cfg.arrivalIgnoreY ? 0.0 : player.getY() - (double)t.y;
            double dy = d;
            double dz = player.getZ() - ((double)t.z + 0.5);
            if (!(dx * dx + dy * dy + dz * dz <= radiusSq)) continue;
            XaeroBridge.removeWaypoint(t.xaeroWaypoint);
            it.remove();
            if (cfg.actionBarOnArrival) {
                mc.gui.setOverlayMessage((Component)Component.literal((String)"\u00a7bArrived \u2014 waypoint cleared"), false);
            }
            if (!cfg.playSoundOnArrival) continue;
            WaypointTracker.playSound(player, cfg.arrivalSound, 0.8f);
        }
    }

    public static void clearAll() {
        for (Tracked t : ACTIVE) {
            XaeroBridge.removeWaypoint(t.xaeroWaypoint);
        }
        ACTIVE.clear();
        RECENT.clear();
    }

    public static int activeCount() {
        return ACTIVE.size();
    }

    private static void playSound(LocalPlayer player, String id, float volume) {
        try {
            Identifier rl = Identifier.tryParse((String)id);
            if (rl == null) {
                return;
            }
            SoundEvent se = SoundEvent.createVariableRangeEvent((Identifier)rl);
            player.playSound(se, volume, 1.0f);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private record Tracked(int x, int y, int z, Object xaeroWaypoint) {
    }
}

