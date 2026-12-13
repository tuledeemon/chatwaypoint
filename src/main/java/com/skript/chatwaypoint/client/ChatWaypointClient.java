/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import com.skript.chatwaypoint.client.Commands;
import com.skript.chatwaypoint.client.ConfigManager;
import com.skript.chatwaypoint.client.WaypointTracker;
import com.skript.chatwaypoint.client.XaeroBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatWaypointClient
implements ClientModInitializer {
    public static final String MOD_ID = "chatwaypoint";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"chatwaypoint");

    public void onInitializeClient() {
        ConfigManager.init();
        Commands.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }
            WaypointTracker.onClientTick();
        });
        LOGGER.info("ChatWaypoint loaded \u2014 config at {}", (Object)ConfigManager.path());
        if (!XaeroBridge.isAvailable()) {
            LOGGER.info("Xaero's Minimap not detected. Chat detection still works; install Xaero's for waypoint creation.");
        }
    }
}

