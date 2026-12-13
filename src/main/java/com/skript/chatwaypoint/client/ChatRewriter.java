/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import com.skript.chatwaypoint.client.Config;
import com.skript.chatwaypoint.client.CoordinateParser;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class ChatRewriter {
    public static Component rewrite(Component original, Config cfg) {
        String flat = original.getString();
        List<CoordinateParser.Match> matches = CoordinateParser.findAll(flat, cfg);
        if (matches.isEmpty()) {
            return original;
        }
        if (!cfg.replaceCoordsInChat) {
            MutableComponent result = original.copy();
            for (CoordinateParser.Match m : matches) {
                result.append((Component)Component.literal((String)cfg.appendButtonText).setStyle(ChatRewriter.buildStyle(cfg, m)));
            }
            return result;
        }
        MutableComponent rebuilt = Component.empty();
        int cursor = 0;
        for (CoordinateParser.Match m : matches) {
            if (m.start() > cursor) {
                rebuilt.append((Component)Component.literal((String)flat.substring(cursor, m.start())));
            }
            rebuilt.append((Component)Component.literal((String)m.raw()).setStyle(ChatRewriter.buildStyle(cfg, m)));
            cursor = m.end();
        }
        if (cursor < flat.length()) {
            rebuilt.append((Component)Component.literal((String)flat.substring(cursor)));
        }
        rebuilt.setStyle(original.getStyle());
        return rebuilt;
    }

    private static Style buildStyle(Config cfg, CoordinateParser.Match m) {
        ChatFormatting color = ChatRewriter.parseColor(cfg.highlightColor);
        String cmd = "/cwp goto " + m.x() + " " + m.y() + " " + m.z();
        MutableComponent hover = Component.literal((String)("Click to add waypoint at " + m.x() + ", " + m.y() + ", " + m.z() + (cfg.temporary ? "\n(temporary \u2014 disappears on arrival)" : "")));
        Style s = Style.EMPTY.withClickEvent((ClickEvent)new ClickEvent.RunCommand(cmd)).withHoverEvent((HoverEvent)new HoverEvent.ShowText((Component)hover));
        if (color != null) {
            s = s.withColor(color);
        }
        if (cfg.underline) {
            s = s.withUnderlined(Boolean.valueOf(true));
        }
        if (cfg.bold) {
            s = s.withBold(Boolean.valueOf(true));
        }
        if (cfg.italic) {
            s = s.withItalic(Boolean.valueOf(true));
        }
        return s;
    }

    private static ChatFormatting parseColor(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        try {
            return ChatFormatting.valueOf((String)name.toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            return ChatFormatting.AQUA;
        }
    }
}

