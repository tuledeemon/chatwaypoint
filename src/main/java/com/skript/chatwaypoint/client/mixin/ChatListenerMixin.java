/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client.mixin;

import com.mojang.authlib.GameProfile;
import com.skript.chatwaypoint.client.ChatRewriter;
import com.skript.chatwaypoint.client.ChatWaypointClient;
import com.skript.chatwaypoint.client.Config;
import com.skript.chatwaypoint.client.ConfigManager;
import com.skript.chatwaypoint.client.CoordinateParser;
import com.skript.chatwaypoint.client.WaypointTracker;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={ChatListener.class})
public abstract class ChatListenerMixin {
    private static boolean lastOverlay = false;
    private static GameProfile lastSignedSender = null;

    @Inject(method={"handleSystemMessage"}, at={@At(value="HEAD")})
    private void chatwaypoint$captureOverlay(Component msg, boolean overlay, CallbackInfo ci) {
        lastOverlay = overlay;
    }

    @Inject(method={"handlePlayerChatMessage"}, at={@At(value="HEAD")})
    private void chatwaypoint$captureSigned(PlayerChatMessage msg, GameProfile sender, ChatType.Bound params, CallbackInfo ci) {
        lastSignedSender = sender;
    }

    @ModifyVariable(method={"handleSystemMessage"}, at=@At(value="HEAD"), argsOnly=true)
    private Component chatwaypoint$rewriteGame(Component msg) {
        Config cfg = ConfigManager.get();
        if (lastOverlay && cfg.ignoreOverlay) {
            return msg;
        }
        return ChatListenerMixin.rewriteIfEnabled(msg, "game", true, false);
    }

    @ModifyVariable(method={"handleDisguisedChatMessage"}, at=@At(value="HEAD"), argsOnly=true)
    private Component chatwaypoint$rewriteProfileless(Component msg) {
        return ChatListenerMixin.rewriteIfEnabled(msg, "profileless", false, false);
    }

    @ModifyVariable(method={"handlePlayerChatMessage"}, at=@At(value="STORE"), ordinal=0)
    private Component chatwaypoint$rewriteSigned(Component msg) {
        Config cfg = ConfigManager.get();
        if (ChatListenerMixin.senderFiltered(lastSignedSender, cfg)) {
            return msg;
        }
        boolean own = ChatListenerMixin.isLocalPlayer(lastSignedSender);
        return ChatListenerMixin.rewriteIfEnabled(msg, "signed", false, own);
    }

    private static boolean senderFiltered(GameProfile sender, Config cfg) {
        String name;
        String string = name = sender == null || sender.name() == null ? "" : sender.name();
        if (!cfg.senderWhitelist.isEmpty()) {
            boolean allowed = false;
            for (String s : cfg.senderWhitelist) {
                if (s == null || !s.equalsIgnoreCase(name)) continue;
                allowed = true;
                break;
            }
            if (!allowed) {
                return true;
            }
        }
        for (String s : cfg.senderBlacklist) {
            if (s == null || !s.equalsIgnoreCase(name)) continue;
            return true;
        }
        return false;
    }

    private static boolean isLocalPlayer(GameProfile sender) {
        if (sender == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && sender.id() != null) {
            return sender.id().equals(mc.player.getUUID());
        }
        String localName = mc.getUser().getName();
        return sender.name() != null && sender.name().equalsIgnoreCase(localName);
    }

    private static Component rewriteIfEnabled(Component msg, String channel, boolean system, boolean ownMessage) {
        List<CoordinateParser.Match> matches;
        Config cfg = ConfigManager.get();
        if (!cfg.enabled || msg == null) {
            return msg;
        }
        if (system && !cfg.scanSystemMessages) {
            return msg;
        }
        if (!system && !cfg.scanPlayerMessages) {
            return msg;
        }
        if (ownMessage && cfg.ignoreOwnMessages) {
            return msg;
        }
        String flat = msg.getString();
        for (String b : cfg.messageBlacklist) {
            if (b.isEmpty() || !flat.contains(b)) continue;
            return msg;
        }
        Component result = ChatRewriter.rewrite(msg, cfg);
        if (cfg.debugLogging) {
            ChatWaypointClient.LOGGER.info("[ChatWaypoint][{}] modified={} msg='{}'", new Object[]{channel, result != msg, flat});
        }
        if (cfg.autoAddWithoutClick && result != msg && !(matches = CoordinateParser.findAll(flat, cfg)).isEmpty()) {
            CoordinateParser.Match m = matches.get(0);
            WaypointTracker.tryAdd(m.x(), m.y(), m.z());
        }
        return result;
    }
}

