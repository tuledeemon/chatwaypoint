/*
 * Decompiled with CFR 0.152.
 */
package com.skript.chatwaypoint.client.modmenu;

import com.skript.chatwaypoint.client.Config;
import com.skript.chatwaypoint.client.ConfigManager;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.skript.chatwaypoint.client.ChatRewriter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;

public class ConfigScreen
extends Screen {
    private final Screen parent;
    private final Config working;
    private static int lastTab = 0;
    private static final String[] TABS = new String[]{"Detection", "Filtering", "Behavior", "Appearance", "Waypoints"};
    private static final String[] COLOR_NAMES = new String[]{"BLACK", "DARK_BLUE", "DARK_GREEN", "DARK_AQUA", "DARK_RED", "DARK_PURPLE", "GOLD", "GRAY", "DARK_GRAY", "BLUE", "GREEN", "AQUA", "RED", "LIGHT_PURPLE", "YELLOW", "WHITE"};
    private static final int[] COLOR_RGB = new int[]{-16777216, -16777046, -16733696, -16733526, -5636096, -5635926, -22016, -5592406, -11184811, -11184641, -11141291, -11141121, -43691, -43521, -171, -1};
    private int panelW;
    private int panelH;
    private int panelX;
    private int panelY;
    private final int sidebarW = 150;
    private int contentX;
    private int contentY;
    private int contentW;
    private int contentH;
    private static final int ROW_H = 44;
    private static final int SEC_H = 26;
    private static final int COLOR_ROW_H = 60;
    private static final int PREVIEW_ROW_H = 56;
    private static final int TOGGLE_W = 36;
    private static final int TOGGLE_H = 18;
    private static final int FIELD_W = 130;
    private static final int FIELD_H = 18;
    private static final int SWATCH_SIZE = 14;
    private static final int SWATCH_GAP = 3;
    private double scrollY = 0.0;
    private double maxScroll = 0.0;
    private final List<Row> rows = new ArrayList<Row>();
    private static final int C_DIM_OVERLAY = -1442840576;
    private static final int C_DIM_OVERLAY_GLASS = 0x44000000;
    private static final int C_PANEL_BG = -233038818;
    private static final int C_PANEL_BG_GLASS = 1427905566;
    private static final int C_PANEL_BORDER = 0x44FFFFFF;
    private static final int C_PANEL_BORDER_GLASS = 0x66FFFFFF;
    private static final int C_CARD_BG = -13882322;
    private static final int C_CARD_BG_GLASS = 0x77000000;
    private static final int C_TAB_SELECT = -12961220;
    private static final int C_TAB_HOVER = 0x55FFFFFF;
    private static final int C_TEXT = -855310;
    private static final int C_LABEL = -1381654;
    private static final int C_DIM = -7434605;
    private static final int C_DESC = -6776675;
    private static final int C_GREEN = -13577896;
    private static final int C_TOGGLE_OFF = -12040118;
    private static final int C_KNOB = -1;
    private static final int C_DIVIDER = 0x33FFFFFF;
    private static final int C_TITLE = -1;
    private static final int C_INPUT_BG = -14935010;
    private static final int C_SWATCH_OUTLINE = -1;
    private static final int C_PREVIEW_BG = -14935010;

    public ConfigScreen(Screen parent) {
        this(parent, ConfigManager.get());
    }

    public ConfigScreen(Screen parent, Config initial) {
        super((Component)Component.literal((String)"ChatWaypoint Settings"));
        this.parent = parent;
        this.working = initial.copy();
    }

    protected void init() {
        this.panelW = Math.min(620, this.width - 40);
        this.panelH = Math.min(400, this.height - 40);
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;
        this.contentX = this.panelX + 150 + 8;
        this.contentY = this.panelY + 56;
        this.contentW = this.panelW - 150 - 24;
        this.contentH = this.panelH - 56 - 44;
        this.buildRows();
        int btnW = 80;
        int btnH = 20;
        int by = this.panelY + this.panelH - 30;
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"Cancel"), b -> this.onClose()).bounds(this.panelX + this.panelW - btnW * 2 - 20, by, btnW, btnH).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"Save"), b -> {
            ConfigManager.apply(this.working);
            this.onClose();
        }).bounds(this.panelX + this.panelW - btnW - 12, by, btnW, btnH).build());
    }

    private void buildRows() {
        this.rows.clear();
        switch (lastTab) {
            case 0: {
                this.buildDetection();
                break;
            }
            case 1: {
                this.buildFiltering();
                break;
            }
            case 2: {
                this.buildBehavior();
                break;
            }
            case 3: {
                this.buildAppearance();
                break;
            }
            case 4: {
                this.buildWaypoints();
            }
        }
        this.layoutRows();
    }

    private void buildDetection() {
        this.section("General");
        this.bool("Enable mod", "enabled", "Master toggle for the entire mod");
        this.bool("Debug logging", "debugLogging", "Log parser activity to the console");
        this.section("Coordinate formats");
        this.bool("Space separated", "detectSpaceSeparated", "Match: 100 64 -200");
        this.bool("Comma separated", "detectCommaSeparated", "Match: 100, 64, -200");
        this.bool("Slash separated", "detectSlashSeparated", "Match: 100/64/-200");
        this.bool("Parenthesized", "detectParenthesized", "Match: (100, 64, -200)");
        this.bool("Bracketed", "detectBracketed", "Match: [100 64 -200]");
        this.bool("XYZ prefixed", "detectXyzPrefixed", "Match: x:100 y:64 z:-200");
        this.bool("Two-number (X Z)", "detectTwoNumber2D", "Match: 100 -200 - uses default Y");
        this.text("Default Y", "defaultY", "Y level used for 2-number coords");
        this.section("Limits");
        this.text("Max horizontal", "maxAbsHorizontal", "Reject if |x| or |z| exceeds this");
        this.text("Min Y", "minY", "Reject coordinates below this Y");
        this.text("Max Y", "maxY", "Reject coordinates above this Y");
        this.text("Duplicate cooldown (ms)", "duplicateCooldownMs", "Ignore identical coords within this window");
        this.section("Advanced");
        this.text("Custom regex", "customRegex", "Comma-separated; each pattern must capture 3 groups");
        this.text("Message blacklist", "messageBlacklist", "Skip messages containing these strings");
    }

    private void buildFiltering() {
        this.section("Message sources");
        this.bool("Scan system messages", "scanSystemMessages", "Scan server / system chat");
        this.bool("Scan player messages", "scanPlayerMessages", "Scan player chat");
        this.bool("Ignore own messages", "ignoreOwnMessages", "Don't scan messages you sent");
        this.bool("Ignore action bar", "ignoreOverlay", "Skip overlay / hotbar messages");
        this.section("Sender filters");
        this.text("Whitelist", "senderWhitelist", "Only scan from these senders (empty = all)");
        this.text("Blacklist", "senderBlacklist", "Never scan from these senders");
    }

    private void buildBehavior() {
        this.section("Waypoint creation");
        this.bool("Auto-add (no click)", "autoAddWithoutClick", "Skip the click step");
        this.bool("Temporary", "temporary", "Auto-delete on arrival");
        this.text("Arrival radius", "arrivalRadius", "Distance considered 'arrived'");
        this.bool("Arrival ignore Y", "arrivalIgnoreY", "Use 2-D distance only");
        this.section("Chat display");
        this.bool("Replace coords in chat", "replaceCoordsInChat", "Otherwise append a button");
        this.text("Append button text", "appendButtonText", "Text shown when append mode is on");
        this.section("Sounds");
        this.bool("Sound on add", "playSoundOnAdd", "Play a sound when adding a waypoint");
        this.bool("Sound on arrival", "playSoundOnArrival", "Play a sound on arrival");
        this.text("Add sound", "addSound", "Sound ID, e.g. minecraft:block.note_block.pling");
        this.text("Arrival sound", "arrivalSound", "Sound ID for arrival");
        this.section("Notifications");
        this.bool("Action bar on add", "actionBarOnAdd", "Show action bar message on add");
        this.bool("Action bar on arrival", "actionBarOnArrival", "Show action bar message on arrival");
    }

    private void buildAppearance() {
        this.section("Clickable text style");
        this.color("Highlight color", "highlightColor", "Click a swatch to set the chat color");
        this.bool("Underline", "underline", "Underline clickable coordinates");
        this.bool("Bold", "bold", "Bold clickable coordinates");
        this.bool("Italic", "italic", "Italicize clickable coordinates");
        this.section("Preview");
        this.preview();
        this.section("Menu");
        this.bool("Translucent UI", "translucentUI", "Liquid-glass effect on the config menu");
    }

    private void buildWaypoints() {
        this.section("Xaero's waypoint");
        this.text("Name format", "waypointNameFormat", "Use {x}, {y}, {z} placeholders");
        this.text("Symbol", "waypointSymbol", "Single character or short tag");
        this.text("Color (0-15)", "waypointColor", "Xaero's palette index");
        this.bool("Global (cross-dimension)", "waypointGlobal", "Visible in all dimensions");
    }

    private void section(String title) {
        this.rows.add(new Row(Row.Kind.SECTION, title, null, null));
    }

    private void bool(String label, String fieldName, String tip) {
        this.rows.add(new Row(Row.Kind.BOOL, label, fieldName, tip));
    }

    private void color(String label, String fieldName, String tip) {
        this.rows.add(new Row(Row.Kind.COLOR, label, fieldName, tip));
    }

    private void preview() {
        this.rows.add(new Row(Row.Kind.PREVIEW, null, null, null));
    }

    private void text(String label, String fieldName, String tip) {
        Row r = new Row(Row.Kind.TEXT, label, fieldName, tip);
        try {
            String s;
            Field f = Config.class.getField(fieldName);
            Object v = f.get(this.working);
            if (v instanceof List) {
                List list = (List)v;
                StringBuilder sb = new StringBuilder();
                for (Object o : list) {
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    sb.append(String.valueOf(o));
                }
                s = sb.toString();
            } else {
                s = String.valueOf(v);
            }
            EditBox tf = new EditBox(this.font, 0, 0, 130, 18, (Component)Component.literal((String)label));
            tf.setMaxLength(512);
            tf.setValue(s);
            tf.setTextColor(-1);
            tf.setResponder(nv -> this.writeField(fieldName, (String)nv));
            r.field = tf;
            this.addRenderableWidget(tf);
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.rows.add(r);
    }

    private void layoutRows() {
        int y = 0;
        for (Row r : this.rows) {
            r.y = y;
            r.h = this.heightFor(r.kind);
            y += r.h;
        }
        this.maxScroll = Math.max(0, y - this.contentH);
        if (this.scrollY > this.maxScroll) {
            this.scrollY = this.maxScroll;
        }
        this.positionFields();
    }

    private int heightFor(Row.Kind kind) {
        return switch (kind.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> 26;
            case 1, 2 -> 44;
            case 3 -> 60;
            case 4 -> 56;
        };
    }

    private void positionFields() {
        for (Row r : this.rows) {
            boolean visible;
            if (r.field == null) continue;
            int rowAbsY = this.contentY + r.y - (int)this.scrollY;
            int fy = rowAbsY + 10;
            int fx = this.contentX + this.contentW - 130 - 8;
            r.field.setPosition(fx, fy);
            r.field.visible = visible = rowAbsY + 44 > this.contentY && rowAbsY < this.contentY + this.contentH;
            r.field.active = visible;
        }
    }

    private boolean readBool(String name) {
        try {
            return Config.class.getField(name).getBoolean(this.working);
        }
        catch (Exception e) {
            return false;
        }
    }

    private void toggleBool(String name) {
        try {
            Field f = Config.class.getField(name);
            f.setBoolean(this.working, !f.getBoolean(this.working));
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void setStringField(String name, String v) {
        try {
            Config.class.getField(name).set(this.working, v);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private String getStringField(String name) {
        try {
            return String.valueOf(Config.class.getField(name).get(this.working));
        }
        catch (Exception e) {
            return "";
        }
    }

    private void writeField(String fieldName, String text) {
        try {
            Field f = Config.class.getField(fieldName);
            Class<?> t = f.getType();
            if (t == Integer.TYPE) {
                f.setInt(this.working, this.parseIntSafe(text, f.getInt(this.working)));
            } else if (t == Long.TYPE) {
                f.setLong(this.working, this.parseLongSafe(text, f.getLong(this.working)));
            } else if (t == Double.TYPE) {
                f.setDouble(this.working, this.parseDoubleSafe(text, f.getDouble(this.working)));
            } else if (t == Float.TYPE) {
                f.setFloat(this.working, this.parseFloatSafe(text, f.getFloat(this.working)));
            } else if (t == String.class) {
                f.set(this.working, text);
            } else if (List.class.isAssignableFrom(t)) {
                ArrayList<String> out = new ArrayList<String>();
                for (String s : text.split(",")) {
                    String v = s.trim();
                    if (v.isEmpty()) continue;
                    out.add(v);
                }
                f.set(this.working, out);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private int parseIntSafe(String s, int d) {
        try {
            return Integer.parseInt(s.trim());
        }
        catch (Exception e) {
            return d;
        }
    }

    private long parseLongSafe(String s, long d) {
        try {
            return Long.parseLong(s.trim());
        }
        catch (Exception e) {
            return d;
        }
    }

    private double parseDoubleSafe(String s, double d) {
        try {
            return Double.parseDouble(s.trim());
        }
        catch (Exception e) {
            return d;
        }
    }

    private float parseFloatSafe(String s, float d) {
        try {
            return Float.parseFloat(s.trim());
        }
        catch (Exception e) {
            return d;
        }
    }

    private int swatchStripX() {
        return this.contentX + 12;
    }

    private int swatchStripY(int rowAbsY) {
        return rowAbsY + 36;
    }

    private int swatchX(int idx) {
        return this.swatchStripX() + idx * 17;
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
        int ty = this.panelY + 24;
        int tx = this.panelX + 12;
        int tw = 134;
        int th = 28;
        for (int i = 0; i < TABS.length; ++i) {
            int yy = ty + i * (th + 4);
            if (!(mx >= (double)tx) || !(mx <= (double)(tx + tw)) || !(my >= (double)yy) || !(my <= (double)(yy + th))) continue;
            if (lastTab != i) {
                lastTab = i;
                this.scrollY = 0.0;
                Minecraft.getInstance().setScreen((Screen)this);
            }
            return true;
        }
        if (mx >= (double)this.contentX && mx <= (double)(this.contentX + this.contentW) && my >= (double)this.contentY && my <= (double)(this.contentY + this.contentH)) {
            for (Row r : this.rows) {
                int sy;
                int rowAbsY = this.contentY + r.y - (int)this.scrollY;
                if (rowAbsY + r.h < this.contentY || rowAbsY > this.contentY + this.contentH) continue;
                if (r.kind == Row.Kind.BOOL) {
                    int tgX = this.contentX + this.contentW - 36 - 8;
                    int tgY = rowAbsY + 10;
                    if (!(mx >= (double)tgX) || !(mx <= (double)(tgX + 36)) || !(my >= (double)tgY) || !(my <= (double)(tgY + 18))) continue;
                    this.toggleBool(r.fieldName);
                    return true;
                }
                if (r.kind != Row.Kind.COLOR || !(my >= (double)(sy = this.swatchStripY(rowAbsY))) || !(my <= (double)(sy + 14))) continue;
                for (int i = 0; i < COLOR_NAMES.length; ++i) {
                    int sx = this.swatchX(i);
                    if (!(mx >= (double)sx) || !(mx <= (double)(sx + 14))) continue;
                    this.setStringField(r.fieldName, COLOR_NAMES[i]);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    public boolean mouseScrolled(double mx, double my, double hAmt, double vAmt) {
        if (mx >= (double)this.contentX && mx <= (double)(this.contentX + this.contentW) && my >= (double)this.contentY && my <= (double)(this.contentY + this.contentH)) {
            this.scrollY -= vAmt * 18.0;
            if (this.scrollY < 0.0) {
                this.scrollY = 0.0;
            }
            if (this.scrollY > this.maxScroll) {
                this.scrollY = this.maxScroll;
            }
            this.positionFields();
            return true;
        }
        return super.mouseScrolled(mx, my, hAmt, vAmt);
    }

    public void extractBackground(GuiGraphicsExtractor ctx, int mx, int my, float delta) {
        super.extractBackground(ctx, mx, my, delta);
        boolean glass = this.working.translucentUI;
        int dimColor = glass ? 0x44000000 : -1442840576;
        int panelBg = glass ? 1427905566 : -233038818;
        int panelBorder = glass ? 0x66FFFFFF : 0x44FFFFFF;
        ctx.fill(0, 0, this.width, this.height, dimColor);
        this.drawRoundRect(ctx, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, 12, panelBg);
        this.drawRoundRectOutline(ctx, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, 12, panelBorder);
        int ty = this.panelY + 24;
        int tx = this.panelX + 12;
        int tw = 134;
        int th = 28;
        for (int i = 0; i < TABS.length; ++i) {
            boolean hover;
            int yy = ty + i * (th + 4);
            boolean selected = i == lastTab;
            boolean bl = hover = mx >= tx && mx <= tx + tw && my >= yy && my <= yy + th;
            if (selected) {
                this.drawRoundRect(ctx, tx, yy, tx + tw, yy + th, 8, -12961220);
            } else if (hover) {
                this.drawRoundRect(ctx, tx, yy, tx + tw, yy + th, 8, 0x55FFFFFF);
            }
            int tcol = selected ? -855310 : -1381654;
            ctx.text(this.font, TABS[i], tx + 14, yy + (th - 8) / 2, tcol, false);
        }
        ctx.fill(this.panelX + 150, this.panelY + 14, this.panelX + 150 + 1, this.panelY + this.panelH - 14, 0x33FFFFFF);
        ctx.text(this.font, TABS[lastTab], this.contentX, this.panelY + 26, -1, false);
        ctx.enableScissor(this.contentX - 2, this.contentY, this.contentX + this.contentW + 8, this.contentY + this.contentH);
        block8: for (Row r : this.rows) {
            int rowAbsY = this.contentY + r.y - (int)this.scrollY;
            if (rowAbsY + r.h < this.contentY || rowAbsY > this.contentY + this.contentH) continue;
            switch (r.kind.ordinal()) {
                case 0: {
                    ctx.text(this.font, r.label.toUpperCase(Locale.ROOT), this.contentX + 4, rowAbsY + 26 - 12, -7434605, false);
                    break;
                }
                case 1: {
                    this.drawCardWithLabel(ctx, r, rowAbsY, 38, () -> {
                        int tgX = this.contentX + this.contentW - 36 - 8;
                        int tgY = rowAbsY + 10;
                        this.drawToggle(ctx, tgX, tgY, this.readBool(r.fieldName));
                    });
                    break;
                }
                case 2: {
                    this.drawCardWithLabel(ctx, r, rowAbsY, 38, () -> {
                        int fx = this.contentX + this.contentW - 130 - 10;
                        int fy = rowAbsY + 10 - 1;
                        this.drawRoundRect(ctx, fx, fy, fx + 130 + 4, fy + 18 + 2, 4, -14935010);
                    });
                    break;
                }
                case 3: {
                    this.drawCardWithLabel(ctx, r, rowAbsY, 54, () -> {});
                    String current = this.getStringField(r.fieldName);
                    int sy = this.swatchStripY(rowAbsY);
                    for (int i = 0; i < COLOR_NAMES.length; ++i) {
                        int sx = this.swatchX(i);
                        if (COLOR_NAMES[i].equalsIgnoreCase(current)) {
                            this.drawRoundRect(ctx, sx - 2, sy - 2, sx + 14 + 2, sy + 14 + 2, 4, -1);
                        }
                        this.drawRoundRect(ctx, sx, sy, sx + 14, sy + 14, 3, COLOR_RGB[i]);
                    }
                    continue block8;
                }
                case 4: {
                    this.drawRoundRect(ctx, this.contentX, rowAbsY, this.contentX + this.contentW, rowAbsY + 56 - 6, 8, -14935010);
                    MutableComponent line = this.buildPreviewText();
                    int textW = this.font.width((FormattedText)line);
                    int tx2 = this.contentX + (this.contentW - textW) / 2;
                    int ty2 = rowAbsY + 21;
                    ctx.text(this.font, (Component)line, tx2, ty2, -1, false);
                }
            }
        }
        ctx.disableScissor();
    }

    private void drawCardWithLabel(GuiGraphicsExtractor ctx, Row r, int rowAbsY, int cardH, Drawer extra) {
        int cardBg = this.working.translucentUI ? 0x77000000 : -13882322;
        this.drawRoundRect(ctx, this.contentX, rowAbsY, this.contentX + this.contentW, rowAbsY + cardH, 8, cardBg);
        ctx.text(this.font, r.label, this.contentX + 12, rowAbsY + 8, -855310, false);
        if (r.tooltip != null && !r.tooltip.isEmpty()) {
            ctx.text(this.font, r.tooltip, this.contentX + 12, rowAbsY + 22, -6776675, false);
        }
        extra.draw();
    }

    private MutableComponent buildPreviewText() {
        ChatFormatting f = ChatRewriter.parseColor(this.working.highlightColor);
        if (f == null || f.ordinal() > ChatFormatting.WHITE.ordinal()) {
            f = ChatFormatting.AQUA;
        }
        MutableComponent coords = Component.literal((String)"100, 64, -200").withStyle(f);
        if (this.working.underline) {
            coords = coords.withStyle(ChatFormatting.UNDERLINE);
        }
        if (this.working.bold) {
            coords = coords.withStyle(ChatFormatting.BOLD);
        }
        if (this.working.italic) {
            coords = coords.withStyle(ChatFormatting.ITALIC);
        }
        return Component.literal((String)"Meet at ").append((Component)coords).append((Component)Component.literal((String)" later!"));
    }

    public void extractRenderState(GuiGraphicsExtractor ctx, int mx, int my, float delta) {
        super.extractRenderState(ctx, mx, my, delta);
        if (this.maxScroll > 0.0) {
            int sbX = this.contentX + this.contentW + 4;
            int sbY = this.contentY;
            int sbH = this.contentH;
            ctx.fill(sbX, sbY, sbX + 3, sbY + sbH, 0x33FFFFFF);
            int thumbH = (int)Math.max(20.0, (double)sbH * ((double)sbH / ((double)sbH + this.maxScroll)));
            int thumbY = sbY + (int)((double)(sbH - thumbH) * (this.scrollY / this.maxScroll));
            ctx.fill(sbX, thumbY, sbX + 3, thumbY + thumbH, -855638017);
        }
    }

    private void drawToggle(GuiGraphicsExtractor ctx, int x, int y, boolean on) {
        int bg = on ? -13577896 : -12040118;
        this.drawRoundRect(ctx, x, y, x + 36, y + 18, 9, bg);
        int knobR = 7;
        int knobX = on ? x + 36 - 2 - knobR * 2 : x + 2;
        int knobY = y + 2;
        this.drawRoundRect(ctx, knobX, knobY, knobX + knobR * 2, knobY + knobR * 2, knobR, -1);
    }

    private void drawRoundRect(GuiGraphicsExtractor ctx, int x1, int y1, int x2, int y2, int r, int color) {
        if (r <= 0) {
            ctx.fill(x1, y1, x2, y2, color);
            return;
        }
        ctx.fill(x1 + r, y1, x2 - r, y2, color);
        ctx.fill(x1, y1 + r, x1 + r, y2 - r, color);
        ctx.fill(x2 - r, y1 + r, x2, y2 - r, color);
        for (int i = 0; i < r; ++i) {
            int dy = r - 1 - i;
            int dx = (int)Math.round(Math.sqrt(r * r - dy * dy));
            ctx.fill(x1 + r - dx, y1 + i, x1 + r, y1 + i + 1, color);
            ctx.fill(x2 - r, y1 + i, x2 - r + dx, y1 + i + 1, color);
            ctx.fill(x1 + r - dx, y2 - i - 1, x1 + r, y2 - i, color);
            ctx.fill(x2 - r, y2 - i - 1, x2 - r + dx, y2 - i, color);
        }
    }

    private void drawRoundRectOutline(GuiGraphicsExtractor ctx, int x1, int y1, int x2, int y2, int r, int color) {
        ctx.fill(x1 + r, y1, x2 - r, y1 + 1, color);
        ctx.fill(x1 + r, y2 - 1, x2 - r, y2, color);
        ctx.fill(x1, y1 + r, x1 + 1, y2 - r, color);
        ctx.fill(x2 - 1, y1 + r, x2, y2 - r, color);
        for (int i = 0; i < r; ++i) {
            int dy = r - 1 - i;
            int dx = (int)Math.round(Math.sqrt(r * r - dy * dy));
            if (i == 0) {
                ctx.fill(x1 + r - dx, y1 + i, x1 + r, y1 + i + 1, color);
                ctx.fill(x2 - r, y1 + i, x2 - r + dx, y1 + i + 1, color);
                ctx.fill(x1 + r - dx, y2 - i - 1, x1 + r, y2 - i, color);
                ctx.fill(x2 - r, y2 - i - 1, x2 - r + dx, y2 - i, color);
                continue;
            }
            int dxPrev = (int)Math.round(Math.sqrt(r * r - (dy + 1) * (dy + 1)));
            ctx.fill(x1 + r - dx, y1 + i, x1 + r - dxPrev + 1, y1 + i + 1, color);
            ctx.fill(x2 - r + dxPrev - 1, y1 + i, x2 - r + dx, y1 + i + 1, color);
            ctx.fill(x1 + r - dx, y2 - i - 1, x1 + r - dxPrev + 1, y2 - i, color);
            ctx.fill(x2 - r + dxPrev - 1, y2 - i - 1, x2 - r + dx, y2 - i, color);
        }
    }

    public void onClose() {
        Minecraft.getInstance().setScreen(this.parent);
    }

    private static class Row {
        Kind kind;
        String label;
        String tooltip;
        String fieldName;
        int y;
        int h;
        EditBox field;

        Row(Kind kind, String label, String fieldName, String tooltip) {
            this.kind = kind;
            this.label = label;
            this.fieldName = fieldName;
            this.tooltip = tooltip;
        }

        static enum Kind {
            SECTION,
            BOOL,
            TEXT,
            COLOR,
            PREVIEW;

        }
    }

    private static interface Drawer {
        public void draw();
    }
}

