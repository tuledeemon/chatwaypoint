/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client;

import com.skript.chatwaypoint.client.Config;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CoordinateParser {
    private static final String NUM = "(-?\\d{1,9})";
    private static final String SEP_COMMA = "\\s*,\\s*";
    private static final String SEP_SPACE = "\\s+";
    private static final String SEP_SLASH = "\\s*/\\s*";
    private static final Pattern P_PAREN_COMMA = CoordinateParser.compile("(?<![\\w.])\\(\\s*(-?\\d{1,9})\\s*,\\s*(-?\\d{1,9})\\s*,\\s*(-?\\d{1,9})\\s*\\)(?![\\w.])");
    private static final Pattern P_BRACKET_COMMA = CoordinateParser.compile("(?<![\\w.])\\[\\s*(-?\\d{1,9})\\s*,\\s*(-?\\d{1,9})\\s*,\\s*(-?\\d{1,9})\\s*\\](?![\\w.])");
    private static final Pattern P_PAREN_SPACE = CoordinateParser.compile("(?<![\\w.])\\(\\s*(-?\\d{1,9})\\s+(-?\\d{1,9})\\s+(-?\\d{1,9})\\s*\\)(?![\\w.])");
    private static final Pattern P_BRACKET_SPACE = CoordinateParser.compile("(?<![\\w.])\\[\\s*(-?\\d{1,9})\\s+(-?\\d{1,9})\\s+(-?\\d{1,9})\\s*\\](?![\\w.])");
    private static final Pattern P_COMMA = CoordinateParser.compile("(?<![\\w.\\-])(-?\\d{1,9})\\s*,\\s*(-?\\d{1,9})\\s*,\\s*(-?\\d{1,9})(?![\\w.\\-])");
    private static final Pattern P_SPACE = CoordinateParser.compile("(?<![\\w.\\-:])(-?\\d{1,9})\\s+(-?\\d{1,9})\\s+(-?\\d{1,9})(?![\\w.\\-:])");
    private static final Pattern P_SLASH = CoordinateParser.compile("(?<![\\w.\\-])(-?\\d{1,9})\\s*/\\s*(-?\\d{1,9})\\s*/\\s*(-?\\d{1,9})(?![\\w.\\-])");
    private static final Pattern P_XYZ_PREFIX = CoordinateParser.compile("(?i)(?<![\\w.])x\\s*[:=]\\s*(-?\\d{1,9})[ ,;]+y\\s*[:=]\\s*(-?\\d{1,9})[ ,;]+z\\s*[:=]\\s*(-?\\d{1,9})(?![\\w.])");
    private static final Pattern P_XZ_PREFIX = CoordinateParser.compile("(?i)(?<![\\w.])x\\s*[:=]\\s*(-?\\d{1,9})[ ,;]+z\\s*[:=]\\s*(-?\\d{1,9})(?![\\w.])");
    private static final Pattern P_2D_PAREN = CoordinateParser.compile("(?<![\\w.])\\(\\s*(-?\\d{1,9})\\s*[,;\\s]\\s*(-?\\d{1,9})\\s*\\)(?![\\w.])");
    private static final Pattern P_2D_BRACKET = CoordinateParser.compile("(?<![\\w.])\\[\\s*(-?\\d{1,9})\\s*[,;\\s]\\s*(-?\\d{1,9})\\s*\\](?![\\w.])");
    private static final Pattern P_2D_COMMA = CoordinateParser.compile("(?<![\\w.\\-])(-?\\d{1,9})\\s*,\\s*(-?\\d{1,9})(?![\\w.\\-])");
    private static final Pattern P_2D_SPACE = CoordinateParser.compile("(?<![\\w.\\-:])(-?\\d{1,9})\\s+(-?\\d{1,9})(?![\\w.\\-:])");
    private static final Pattern P_2D_SLASH = CoordinateParser.compile("(?<![\\w.\\-])(-?\\d{1,9})\\s*/\\s*(-?\\d{1,9})(?![\\w.\\-])");

    private static Pattern compile(String s) {
        return Pattern.compile(s);
    }

    public static List<Match> findAll(String text, Config cfg) {
        ArrayList<Match> out = new ArrayList<Match>();
        if (text == null || text.isEmpty()) {
            return out;
        }
        for (String b2 : cfg.messageBlacklist) {
            if (b2.isEmpty() || !text.contains(b2)) continue;
            return out;
        }
        if (cfg.detectParenthesized) {
            CoordinateParser.add3(out, P_PAREN_COMMA, text, cfg);
        }
        if (cfg.detectParenthesized) {
            CoordinateParser.add3(out, P_PAREN_SPACE, text, cfg);
        }
        if (cfg.detectBracketed) {
            CoordinateParser.add3(out, P_BRACKET_COMMA, text, cfg);
        }
        if (cfg.detectBracketed) {
            CoordinateParser.add3(out, P_BRACKET_SPACE, text, cfg);
        }
        if (cfg.detectXyzPrefixed) {
            CoordinateParser.add3(out, P_XYZ_PREFIX, text, cfg);
        }
        if (cfg.detectCommaSeparated) {
            CoordinateParser.add3(out, P_COMMA, text, cfg);
        }
        if (cfg.detectSlashSeparated) {
            CoordinateParser.add3(out, P_SLASH, text, cfg);
        }
        if (cfg.detectSpaceSeparated) {
            CoordinateParser.add3(out, P_SPACE, text, cfg);
        }
        if (cfg.detectXyzPrefixed) {
            CoordinateParser.add2(out, P_XZ_PREFIX, text, cfg);
        }
        if (cfg.detectParenthesized) {
            CoordinateParser.add2(out, P_2D_PAREN, text, cfg);
        }
        if (cfg.detectBracketed) {
            CoordinateParser.add2(out, P_2D_BRACKET, text, cfg);
        }
        if (cfg.detectTwoNumber2D) {
            CoordinateParser.add2(out, P_2D_COMMA, text, cfg);
            CoordinateParser.add2(out, P_2D_SPACE, text, cfg);
        }
        for (String custom : cfg.customRegex) {
            try {
                Pattern p = Pattern.compile(custom);
                Matcher matcher = p.matcher(text);
                while (matcher.find()) {
                    if (matcher.groupCount() < 3) continue;
                    CoordinateParser.tryAdd(out, matcher.start(), matcher.end(), matcher.group(1), matcher.group(2), matcher.group(3), text, cfg);
                }
            }
            catch (Exception exception) {
            }
        }
        out.sort((a, b) -> Integer.compare(a.start, b.start));
        ArrayList<Match> deduped = new ArrayList<Match>();
        int lastEnd = -1;
        for (Match match : out) {
            if (match.start < lastEnd) continue;
            deduped.add(match);
            lastEnd = match.end;
        }
        return deduped;
    }

    private static void add3(List<Match> out, Pattern p, String text, Config cfg) {
        Matcher m = p.matcher(text);
        while (m.find()) {
            CoordinateParser.tryAdd(out, m.start(), m.end(), m.group(1), m.group(2), m.group(3), text, cfg);
        }
    }

    private static void add2(List<Match> out, Pattern p, String text, Config cfg) {
        Matcher m = p.matcher(text);
        while (m.find()) {
            CoordinateParser.tryAdd(out, m.start(), m.end(), m.group(1), String.valueOf(cfg.defaultY), m.group(2), text, cfg);
        }
    }

    private static void tryAdd(List<Match> out, int s, int e, String xs, String ys, String zs, String text, Config cfg) {
        try {
            int x = Integer.parseInt(xs);
            int y = Integer.parseInt(ys);
            int z = Integer.parseInt(zs);
            if (Math.abs(x) > cfg.maxAbsHorizontal || Math.abs(z) > cfg.maxAbsHorizontal) {
                return;
            }
            if (y < cfg.minY || y > cfg.maxY) {
                return;
            }
            out.add(new Match(s, e, x, y, z, text.substring(s, e)));
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
    }

    public record Match(int start, int end, int x, int y, int z, String raw) {
    }
}

