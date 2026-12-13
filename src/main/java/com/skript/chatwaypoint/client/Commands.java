/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.skript.chatwaypoint.client.ConfigManager;
import com.skript.chatwaypoint.client.CoordinateParser;
import com.skript.chatwaypoint.client.WaypointTracker;
import com.skript.chatwaypoint.client.modmenu.ConfigScreen;
import java.util.List;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class Commands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder root = ClientCommands.literal((String)"cwp");
            root.then(ClientCommands.literal((String)"goto").then(ClientCommands.argument((String)"x", (ArgumentType)IntegerArgumentType.integer()).then(ClientCommands.argument((String)"y", (ArgumentType)IntegerArgumentType.integer()).then(ClientCommands.argument((String)"z", (ArgumentType)IntegerArgumentType.integer()).executes(ctx -> {
                int x = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"x");
                int y = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"y");
                int z = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"z");
                WaypointTracker.tryAdd(x, y, z);
                return 1;
            })))));
            root.then(ClientCommands.literal((String)"toggle").executes(ctx -> {
                ConfigManager.get().enabled = !ConfigManager.get().enabled;
                ConfigManager.save();
                ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a77ChatWaypoint: " + (ConfigManager.get().enabled ? "\u00a7aenabled" : "\u00a7cdisabled"))));
                return 1;
            }));
            root.then(ClientCommands.literal((String)"reload").executes(ctx -> {
                ConfigManager.load();
                ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a77ChatWaypoint config reloaded."));
                return 1;
            }));
            root.then(ClientCommands.literal((String)"clear").executes(ctx -> {
                int n = WaypointTracker.activeCount();
                WaypointTracker.clearAll();
                ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a77Cleared \u00a7f" + n + "\u00a77 tracked waypoints.")));
                return 1;
            }));
            root.then(ClientCommands.literal((String)"set").then(ClientCommands.argument((String)"key", (ArgumentType)StringArgumentType.word()).suggests((ctx, b) -> {
                for (String k : ConfigManager.listKeys()) {
                    b.suggest(k);
                }
                return b.buildFuture();
            }).then(ClientCommands.argument((String)"value", (ArgumentType)StringArgumentType.greedyString()).executes(ctx -> {
                String key = StringArgumentType.getString((CommandContext)ctx, (String)"key");
                String val = StringArgumentType.getString((CommandContext)ctx, (String)"value");
                try {
                    String result = ConfigManager.setField(key, val);
                    if (result == null) {
                        ((FabricClientCommandSource)ctx.getSource()).sendError((Component)Component.literal((String)("Unknown key: " + key)));
                    } else {
                        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a77" + key + " \u00a7f= \u00a7a" + result)));
                    }
                }
                catch (Exception e) {
                    ((FabricClientCommandSource)ctx.getSource()).sendError((Component)Component.literal((String)("Invalid value: " + e.getMessage())));
                }
                return 1;
            }))));
            root.then(ClientCommands.literal((String)"get").then(ClientCommands.argument((String)"key", (ArgumentType)StringArgumentType.word()).suggests((ctx, b) -> {
                for (String k : ConfigManager.listKeys()) {
                    b.suggest(k);
                }
                return b.buildFuture();
            }).executes(ctx -> {
                String key = StringArgumentType.getString((CommandContext)ctx, (String)"key");
                String v = ConfigManager.getField(key);
                if (v == null) {
                    ((FabricClientCommandSource)ctx.getSource()).sendError((Component)Component.literal((String)("Unknown key: " + key)));
                } else {
                    ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a77" + key + " \u00a7f= \u00a7a" + v)));
                }
                return 1;
            })));
            root.then(ClientCommands.literal((String)"list").executes(ctx -> {
                List<String> keys = ConfigManager.listKeys();
                ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a77\u2500\u2500 ChatWaypoint config (" + keys.size() + " keys) \u2500\u2500")));
                for (String k : keys) {
                    ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a77" + k + " \u00a7f= \u00a7a" + ConfigManager.getField(k))));
                }
                ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a78config file: " + String.valueOf(ConfigManager.path()))));
                return 1;
            }));
            root.then(ClientCommands.literal((String)"test").then(ClientCommands.argument((String)"text", (ArgumentType)StringArgumentType.greedyString()).executes(ctx -> {
                String t = StringArgumentType.getString((CommandContext)ctx, (String)"text");
                List<CoordinateParser.Match> matches = CoordinateParser.findAll(t, ConfigManager.get());
                if (matches.isEmpty()) {
                    ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7cNo coordinates found."));
                } else {
                    for (CoordinateParser.Match m : matches) {
                        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)("\u00a7a" + m.raw() + " \u00a77\u2192 \u00a7f" + m.x() + ", " + m.y() + ", " + m.z())));
                    }
                }
                return 1;
            })));
            root.then(ClientCommands.literal((String)"clicktest").executes(ctx -> {
                MutableComponent msg = Component.literal((String)"\u00a77[ChatWaypoint] click here \u2192 ").append((Component)Component.literal((String)"[100, 64, -200]").setStyle(Style.EMPTY.withClickEvent((ClickEvent)new ClickEvent.RunCommand("/cwp goto 100 64 -200")).withHoverEvent((HoverEvent)new HoverEvent.ShowText((Component)Component.literal((String)"Run /cwp goto 100 64 -200"))).withColor(ChatFormatting.AQUA).withUnderlined(Boolean.valueOf(true))));
                ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)msg);
                ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a78If the [100, 64, -200] above isn't clickable, the issue is your client/version, not the chat parser."));
                return 1;
            }));
            root.then(ClientCommands.literal((String)"config").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> mc.setScreen((Screen)new ConfigScreen(mc.screen)));
                return 1;
            }));
            root.then(ClientCommands.literal((String)"help").executes(Commands::help));
            root.executes(Commands::help);
            dispatcher.register(root);
        });
    }

    private static int help(CommandContext<FabricClientCommandSource> ctx) {
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a77\u2500\u2500 ChatWaypoint \u2500\u2500"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp toggle \u00a77\u2014 enable / disable"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp goto <x> <y> <z> \u00a77\u2014 add waypoint (used by chat clicks)"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp set <key> <value> \u00a77\u2014 change config (tab-completes)"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp get <key> \u00a77\u2014 show one value"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp list \u00a77\u2014 print every option"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp test <text> \u00a77\u2014 preview parsing"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp clicktest \u00a77\u2014 send a known-clickable message (debug)"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp config \u00a77\u2014 open the config GUI"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp clear \u00a77\u2014 remove all temporary waypoints"));
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"\u00a7f/cwp reload \u00a77\u2014 reload config from disk"));
        return 1;
    }
}

