/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import java.util.ArrayList;
import java.util.List;

public class Config {
    public boolean enabled = true;
    public boolean debugLogging = false;
    public boolean detectSpaceSeparated = true;
    public boolean detectCommaSeparated = true;
    public boolean detectSlashSeparated = true;
    public boolean detectParenthesized = true;
    public boolean detectBracketed = true;
    public boolean detectXyzPrefixed = true;
    public boolean detectTwoNumber2D = true;
    public int defaultY = 64;
    public int maxAbsHorizontal = 30000000;
    public int minY = -2048;
    public int maxY = 2048;
    public int duplicateCooldownMs = 2000;
    public List<String> customRegex = new ArrayList<String>();
    public List<String> messageBlacklist = new ArrayList<String>();
    public boolean scanSystemMessages = false;
    public boolean scanPlayerMessages = true;
    public boolean ignoreOwnMessages = false;
    public boolean ignoreOverlay = true;
    public List<String> senderWhitelist = new ArrayList<String>();
    public List<String> senderBlacklist = new ArrayList<String>();
    public boolean autoAddWithoutClick = false;
    public boolean temporary = true;
    public double arrivalRadius = 5.0;
    public boolean arrivalIgnoreY = false;
    public boolean playSoundOnAdd = true;
    public boolean playSoundOnArrival = true;
    public String addSound = "minecraft:block.note_block.pling";
    public String arrivalSound = "minecraft:entity.experience_orb.pickup";
    public boolean actionBarOnAdd = true;
    public boolean actionBarOnArrival = true;
    public boolean replaceCoordsInChat = true;
    public String appendButtonText = " [+Waypoint]";
    public String highlightColor = "AQUA";
    public boolean underline = true;
    public boolean bold = false;
    public boolean italic = false;
    public boolean translucentUI = false;
    public String waypointNameFormat = "Chat @ {x},{y},{z}";
    public String waypointSymbol = "C";
    public int waypointColor = 7;
    public boolean waypointGlobal = false;

    public Config copy() {
        Config c = new Config();
        c.enabled = this.enabled;
        c.debugLogging = this.debugLogging;
        c.detectSpaceSeparated = this.detectSpaceSeparated;
        c.detectCommaSeparated = this.detectCommaSeparated;
        c.detectSlashSeparated = this.detectSlashSeparated;
        c.detectParenthesized = this.detectParenthesized;
        c.detectBracketed = this.detectBracketed;
        c.detectXyzPrefixed = this.detectXyzPrefixed;
        c.detectTwoNumber2D = this.detectTwoNumber2D;
        c.defaultY = this.defaultY;
        c.maxAbsHorizontal = this.maxAbsHorizontal;
        c.minY = this.minY;
        c.maxY = this.maxY;
        c.duplicateCooldownMs = this.duplicateCooldownMs;
        c.customRegex = new ArrayList<String>(this.customRegex);
        c.messageBlacklist = new ArrayList<String>(this.messageBlacklist);
        c.scanSystemMessages = this.scanSystemMessages;
        c.scanPlayerMessages = this.scanPlayerMessages;
        c.ignoreOwnMessages = this.ignoreOwnMessages;
        c.ignoreOverlay = this.ignoreOverlay;
        c.senderWhitelist = new ArrayList<String>(this.senderWhitelist);
        c.senderBlacklist = new ArrayList<String>(this.senderBlacklist);
        c.autoAddWithoutClick = this.autoAddWithoutClick;
        c.temporary = this.temporary;
        c.arrivalRadius = this.arrivalRadius;
        c.arrivalIgnoreY = this.arrivalIgnoreY;
        c.playSoundOnAdd = this.playSoundOnAdd;
        c.playSoundOnArrival = this.playSoundOnArrival;
        c.addSound = this.addSound;
        c.arrivalSound = this.arrivalSound;
        c.actionBarOnAdd = this.actionBarOnAdd;
        c.actionBarOnArrival = this.actionBarOnArrival;
        c.replaceCoordsInChat = this.replaceCoordsInChat;
        c.appendButtonText = this.appendButtonText;
        c.highlightColor = this.highlightColor;
        c.underline = this.underline;
        c.bold = this.bold;
        c.italic = this.italic;
        c.translucentUI = this.translucentUI;
        c.waypointNameFormat = this.waypointNameFormat;
        c.waypointSymbol = this.waypointSymbol;
        c.waypointColor = this.waypointColor;
        c.waypointGlobal = this.waypointGlobal;
        return c;
    }
}

