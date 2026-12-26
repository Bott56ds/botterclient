package com.bottmc.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import java.util.*;

public class Hub extends Screen {
    private static final String[] SIDE = {"Edit HUD", "Global Search", "Mods", "Profiles", "Keybinds", "Themes", "Preferences", "Changelog", "Feedback", "Credits", "Anti-Leak", "Auctions"};
    private static final String[] TABS = {"All Mods", "HUD", "Combat", "Quality of Life", "Donut SMP", "Other"};
    public static int accent = 0xFF10B981, theme;
    public static int game; // theme for hotbar, inventory and pause menu
    public static boolean menuOn = true, hotbarOn, invOn;
    private boolean pickingGame;
    private static final String[] THEMES = {"Dark", "Midnight", "Clear", "Ocean", "Forest", "Crimson", "Grape", "Slate", "Black", "Frost"};
    private static final int[][] BG = {{0xFA08090A, 0xFF101312, 0xFF141817}, {0xF80B1026, 0xFF121A3A, 0xFF1C2650}, {0x50101014, 0x40000000, 0x70202028},
            {0xF8062029, 0xFF0A2E3B, 0xFF104252}, {0xF80C1C12, 0xFF122A1B, 0xFF1A3D27}, {0xF8220A0E, 0xFF321016, 0xFF47171F}, {0xF8190C26, 0xFF261239, 0xFF361B50},
            {0xF82A2F38, 0xFF353C47, 0xFF434B58}, {0xFC000000, 0xFF08080A, 0xFF141418}, {0x60C8E8FF, 0x50204060, 0x80304A66},
            {0xFA06140F, 0xFF0C241B, 0xFF123326}}; // last row is Emerald
    private static final int EMERALD = 33;
    private static boolean flat(int which) { return which < 10 || which >= EMERALD; }
    private static int[] shades(int which) { return which > EMERALD ? extra(which)[0] : BG[which == EMERALD ? 10 : which]; }

    // Snowfall, then 100 colour themes: 25 colours in 4 styles
    private static final int SNOWFALL = 34, GRADIENTS = 135, COUNT = 335;
    private static final String[] FIRST = {"Solar", "Lunar", "Polar", "Cyber", "Royal", "Toxic", "Misty", "Wild", "Neon", "Deep",
            "Pale", "Iron", "Ghost", "Pixel", "Velvet", "Storm", "Shadow", "Golden", "Cosmic", "Sugar"};
    private static final String[] LAST = {"Reef", "Dawn", "Tide", "Peak", "Bloom", "Flare", "Vale", "Drift", "Core", "Haze"};
    private static final String[] HUE_NAMES = {"Ruby", "Cherry", "Coral", "Ember", "Amber", "Gold", "Lemon", "Lime", "Leaf", "Moss", "Jade", "Mint", "Teal",
            "Aqua", "Sky", "Azure", "Ocean", "Cobalt", "Indigo", "Violet", "Grape", "Orchid", "Plum", "Rose", "Blush"};
    private static final float[] HUES = {355, 345, 12, 20, 36, 47, 56, 80, 105, 125, 150, 162, 175, 186, 198, 208, 218, 226, 242, 262, 275, 292, 308, 332, 340};
    private static final String[] STYLES = {"Night", "Neon", "Soft", "Dusk"};
    private static final float[][] LOOK = { // background saturation, three brightness levels, accent saturation
            {0.55f, 0.09f, 0.14f, 0.19f, 0.65f}, {0.30f, 0.04f, 0.09f, 0.13f, 0.90f},
            {0.22f, 0.17f, 0.22f, 0.27f, 0.45f}, {0.70f, 0.16f, 0.22f, 0.28f, 0.60f}};

    private static int hsv(float h, float s, float v) {
        int[] c = new int[3];
        for (int i = 0; i < 3; i++) {
            float k = (new int[]{5, 3, 1}[i] + h / 60f) % 6;
            c[i] = Math.round(255 * (v - v * s * Math.max(0, Math.min(Math.min(k, 4 - k), 1))));
        }
        return 0xFF000000 | c[0] << 16 | c[1] << 8 | c[2];
    }

    // background shades, then the accent colour
    private static int[][] extra(int which) {
        if (which == SNOWFALL) return new int[][]{{0xFC0A1428, 0xFF102040, 0xFF152645}, {0xFF3470CD}};
        if (which >= GRADIENTS) { // 200 two-colour themes, hues spread so no two match
            int g = which - GRADIENTS;
            float a = (g * 137.508f) % 360, b = (a + 40 + g % 5 * 28) % 360, back = (a + 180 + g % 7 * 25) % 360;
            float sat = 0.35f + g % 4 * 0.12f, v = 0.06f + g % 3 * 0.03f;
            return new int[][]{{hsv(back, sat, v), hsv(back, sat, v + 0.05f), hsv(back, sat, v + 0.10f)},
                    {hsv(a, 0.75f, a > 40 && a < 195 ? 0.76f : 0.95f), hsv(b, 0.65f, b > 40 && b < 195 ? 0.80f : 0.98f)}};
        }
        int n = which - SNOWFALL - 1;
        float h = HUES[n / 4];
        float[] l = LOOK[n % 4];
        float bright = h > 40 && h < 195 ? 0.78f : 0.95f; // keeps white labels readable
        return new int[][]{{hsv(h, l[0], l[1]), hsv(h, l[0], l[2]), hsv(h, l[0], l[3])}, {hsv(h, l[4], bright)}};
    }

    private static String themeName(int i) {
        if (i < 10) return THEMES[i];
        if (i < EMERALD) return Scenery.NAMES[i - 10];
        if (i == EMERALD) return "Emerald";
        if (i == SNOWFALL) return "Snowfall";
        if (i >= GRADIENTS) return FIRST[(i - GRADIENTS) / 10] + " " + LAST[(i - GRADIENTS) % 10];
        return HUE_NAMES[(i - SNOWFALL - 1) / 4] + " " + STYLES[(i - SNOWFALL - 1) % 4];
    }

    // newer themes also tint the cards, tabs and search box
    private int tint(int plain) { return menuOn && theme >= EMERALD ? shades(theme)[2] : plain; }
    private static final int[] ACCENTS = {0xFF10B981, 0xFF1FB8A8, 0xFF2F7BFF, 0xFF18A8E8, 0xFF22B455, 0xFF7CB518, 0xFFC9A000, 0xFFE8761F,
            0xFFE5383B, 0xFFE0457B, 0xFFD63AF9, 0xFF9D4EDD, 0xFF5A67D8, 0xFF0F9D8A, 0xFF8D6E63, 0xFF6B7280};
    private static final java.nio.file.Path THEME = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("botttheme.txt");
    static {
        try {
            String[] p = java.nio.file.Files.readString(THEME).trim().split(" ");
            accent = Integer.parseInt(p[0]); theme = Math.floorMod(Integer.parseInt(p[1]), COUNT);
            game = Math.floorMod(Integer.parseInt(p[2]), COUNT);
            menuOn = Boolean.parseBoolean(p[3]); hotbarOn = Boolean.parseBoolean(p[4]); invOn = Boolean.parseBoolean(p[5]);
        } catch (Exception ignored) {}
    }
    private int page = 2, tab, scroll;
    private static String aName = "", aMin = "", aWorth = "", aSecs = "60", aNote = "";
    private static net.minecraft.world.item.ItemStack aStack = net.minecraft.world.item.ItemStack.EMPTY;
    private final List<EditBox> fields = new ArrayList<>();

    public static Hub auctions() {
        Hub hub = new Hub();
        hub.page = 11;
        return hub;
    }

    public static void auctionItem(net.minecraft.world.item.ItemStack stack) {
        aStack = stack.copy();
        aName = stack.getHoverName().getString();
    }

    private void startAuction() {
        var amount = java.util.regex.Pattern.compile("(\\d+(?:\\.\\d+)?)([kKmMbB]?)");
        var min = amount.matcher(aMin.trim());
        if (aName.isEmpty()) { aNote = "Choose an item first"; return; }
        if (!min.matches()) { aNote = "Enter a minimum bid like 5m"; return; }
        if (Bott.item != null) { aNote = "End the current auction first"; return; }
        Bott.item = aName; Bott.icon = aStack.copy(); Bott.worth = aWorth.trim();
        Bott.min = Bott.amount(min.group(1), min.group(2)); Bott.best = 0; Bott.leader = null; Bott.paid.clear();
        boolean timed = aSecs.trim().matches("[1-9]\\d{0,4}");
        Bott.total = timed ? Long.parseLong(aSecs.trim()) * 1000 : 0;
        Bott.endAt = timed ? System.currentTimeMillis() + Bott.total : 0;
        String msg = "AUCTION: " + aName + ", min " + aMin.trim() + (Bott.worth.isEmpty() ? "" : ", worth " + Bott.worth)
                + ". Bid with /pay " + minecraft.getUser().getName() + " amount. No refunds on overpay.";
        minecraft.player.connection.sendChat(msg.length() > 256 ? msg.substring(0, 256) : msg);
        aNote = "Auction started";
    }

    private void auctionPage(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
        Ui.round(g, x + 112, y + 34, 294, 36, 9, tint(0xFF12171C));
        Ui.round(g, x + 119, y + 40, 24, 24, 7, tint(0xFF1C232A));
        if (!aStack.isEmpty()) g.item(aStack, x + 123, y + 44);
        small(g, aName.isEmpty() ? "No item chosen" : aName, x + 150, y + 48, 0.8f, 0xFFFFFFFF);
        item(g, "Held item", x + 268, y + 44, 64, false, mx, my, () -> {
            var held = minecraft.player.getMainHandItem();
            if (!held.isEmpty()) auctionItem(held);
        });
        item(g, "Pick item", x + 336, y + 44, 64, false, mx, my, () -> { Picker.toHub = true; minecraft.gui.setScreen(new Picker(false)); });
        String[] names = {"Minimum bid", "Worth", "Seconds"}, values = {aMin, aWorth, aSecs}, hints = {"5m", "20m", "60"};
        for (int i = 0; i < 3; i++) {
            int fx = x + 112 + i * 100;
            small(g, names[i], fx, y + 77, 0.65f, 0xFF8B96A0);
            Ui.round(g, fx, y + 87, 94, 18, 7, tint(0xFF141A20));
            boolean typing = i < fields.size() && fields.get(i).isFocused();
            small(g, values[i].isEmpty() && !typing ? hints[i] : values[i] + (typing ? "_" : ""), fx + 7, y + 92, 0.8f, values[i].isEmpty() && !typing ? 0xFF5C656E : 0xFFFFFFFF);
        }
        Ui.grad(g, x + 112, y + 114, 144, 20, 8, accent, second());
        small(g, "Start auction", x + 156, y + 120, 0.85f, 0xFFFFFFFF);
        areas.add(new Area(x + 112, y + 114, 144, 20, this::startAuction));
        Ui.round(g, x + 262, y + 114, 144, 20, 8, tint(0xFF1C232A));
        small(g, "End auction", x + 309, y + 120, 0.85f, 0xFFFFFFFF);
        areas.add(new Area(x + 262, y + 114, 144, 20, () -> { Bott.finish(); aNote = ""; }));
        small(g, aNote, x + 112, y + 142, 0.7f, accent);
        String live = Bott.item == null ? "No auction running" : Bott.leader == null ? "Waiting for the first bid" : "Leader: " + Bott.leader + "  " + Bott.money(Bott.best);
        small(g, live, x + 112, y + 154, 0.7f, 0xFF8B96A0);
    }
    private String query = "";
    private final long opened = System.currentTimeMillis();
    private record Area(int x, int y, int w, int h, Runnable run) {}
    private final List<Area> areas = new ArrayList<>();
    private final List<Area> rightAreas = new ArrayList<>(); // right-click targets
    private final java.util.Map<String, Float> glowing = new java.util.HashMap<>();
    private long lastFrame = System.currentTimeMillis();
    private float step; // how far hover lights move this frame
    private static final java.nio.file.Path FAVS = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("bottfavs.txt");
    private static final java.util.Set<String> favourites = new java.util.LinkedHashSet<>();
    static {
        try { favourites.addAll(java.nio.file.Files.readAllLines(FAVS)); } catch (Exception ignored) {}
    }

    private static void favourite(String name) {
        if (!favourites.remove(name)) favourites.add(name);
        try { java.nio.file.Files.write(FAVS, favourites); } catch (Exception ignored) {}
    }
    public Hub() { super(Component.literal("BOTT CLIENT")); }

    // draws any theme into a rectangle: plain colors or clipped scenery
    public static void paint(GuiGraphicsExtractor g, int x, int y, int w, int h, int which) {
        if (flat(which)) { g.fill(x, y, x + w, y + h, shades(which)[0]); return; }
        g.enableScissor(x, y, x + w, y + h);
        Scenery.draw(g, x, y, w, h, which - 10);
        g.disableScissor();
    }

    // same as paint, but with rounded corners for the menus
    public static void paintRound(GuiGraphicsExtractor g, int x, int y, int w, int h, int which, int radius) {
        if (flat(which)) { Ui.round(g, x, y, w, h, radius, shades(which)[0]); return; }
        Scenery.clipX = x; Scenery.clipY = y; Scenery.clipW = w; Scenery.clipH = h; Scenery.radius = radius;
        paint(g, x, y, w, h, which);
        Scenery.radius = 0;
    }

    // draws a theme laid out for one rectangle but only inside another, to leave holes
    public static void part(GuiGraphicsExtractor g, int x, int y, int w, int h, int which, int cx, int cy, int cw, int ch) {
        if (cw <= 0 || ch <= 0) return;
        g.enableScissor(cx, cy, cx + cw, cy + ch);
        paint(g, x, y, w, h, which);
        g.disableScissor();
    }

    private float zoom() { return Math.min(1f, Math.min(width / 430f, height / 250f)); }
    private int left() { return (int) (width / zoom()) / 2 - 210; }
    private int top() { return (int) (height / zoom()) / 2 - 120; }

    @Override protected void init() {
        // search box sits outside the scaled drawing so typing and clicking stay vanilla
        EditBox box = addRenderableWidget(new EditBox(font, (int) ((left() + 312) * zoom()), (int) ((top() + 9) * zoom()), (int) (92 * zoom()), 16, Component.literal("Search")));
        box.setBordered(false);
        fields.clear();
        for (int i = 0; i < 3; i++) {
            EditBox field = addRenderableWidget(new EditBox(font, (int) ((left() + 118 + i * 100) * zoom()), (int) ((top() + 88) * zoom()), (int) (86 * zoom()), 16, Component.literal("Auction")));
            field.setBordered(false);
            field.setMaxLength(12);
            field.setValue(i == 0 ? aMin : i == 1 ? aWorth : aSecs);
            int n = i;
            field.setResponder(s -> { if (n == 0) aMin = s; else if (n == 1) aWorth = s; else aSecs = s; });
            field.setTextColor(0x00FFFFFF);
            field.setTextShadow(false);
            field.visible = page == 11;
            fields.add(field);
        }
        box.setTextColor(0x00FFFFFF); // typed text is drawn in the menu font instead
        box.setTextShadow(false);
        box.setValue(query);
        box.setResponder(s -> { query = s; scroll = 0; if (!s.isEmpty()) page = 2; });
    }

    private static String category(String n) {
        return switch (n) {
            case "CPS", "FPS", "Ping", "Keystrokes", "Coordinates", "Armor status", "Armor durability", "Totem counter", "Crystal counter", "Potion effects", "Inventory HUD", "Direction" -> "HUD";
            case "Hit indicator", "Toggle sprint", "Toggle sneak", "Zoom", "Low fire", "Sword position", "Shield position", "Crystal position" -> "Combat";
            case "Dark mode", "Fullbright", "FPS optimizer", "Chat timestamps", "No view bobbing", "No damage tilt", "No pumpkin overlay" -> "Quality of Life";
            case "Server info", "Armor warnings", "OG Donut scoreboard" -> "Donut SMP";
            default -> "Other";
        };
    }
    private static Item icon(String n) {
        return switch (category(n)) {
            case "HUD" -> Items.CLOCK; case "Combat" -> Items.DIAMOND_SWORD; case "Quality of Life" -> Items.SPYGLASS;
            case "Donut SMP" -> Items.EMERALD; default -> Items.COMPASS;
        };
    }

    private void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) { Ui.round(g, x, y, w, h, color); }
    private void txt(GuiGraphicsExtractor g, String s, int x, int y, int color) { g.text(font, Ui.t(s), x, y, color); }
    private int tw(String s) { return font.width(Ui.t(s)); }
    private void item(GuiGraphicsExtractor g, String label, int x, int y, int w, boolean selected, int mx, int my, Runnable run) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 16;
        box(g, x, y, w, 16, selected ? (accent & 0xFFFFFF) | 0x40000000 : hover ? 0x18FFFFFF : 0x00000000);
        if (selected) Ui.round(g, x, y + 3, 2, 10, 1, accent);
        txt(g, label, x + 6, y + 4, 0xFFE8E8EE);
        areas.add(new Area(x, y, w, 16, run));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
        areas.clear();
        rightAreas.clear();
        long frame = System.currentTimeMillis();
        step = Math.min(1f, (frame - lastFrame) / 90f);
        lastFrame = frame;
        float k = zoom();
        int mx = (int) (mouseX / k), my = (int) (mouseY / k), x = left(), y = top();
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        g.fill(0, 0, (int) (width / k) + 1, (int) (height / k) + 1, 0x70000000); // dim the game behind
        float p = Math.min(1f, (System.currentTimeMillis() - opened) / 380f), q = p - 1;
        float pop = 0.7f + 0.3f * (1 + 2.7f * q * q * q + 1.7f * q * q);
        g.pose().translate(x + 210, y + 120);
        g.pose().scale(pop, pop);
        g.pose().translate(-(x + 210), -(y + 120));
        if (p < 1) { // accent lines sweep out from the middle
            int reach = (int) (p * 230);
            g.fill(x + 210 - reach, y - 4, x + 210 + reach, y - 2, accent);
            g.fill(x + 210 - reach, y + 242, x + 210 + reach, y + 244, accent);
        }
        int look = menuOn ? theme : 0;
        for (int i = 6; i > 0; i--) Ui.round(g, x - i, y - i + 4, 420 + i * 2, 240 + i * 2, 14 + i, 0x12000000); // drop shadow
        Ui.glow(g, x, y, 420, 240, 14, accent);
        if (flat(look) && (shades(look)[0] >>> 24) > 0xF0) {
            Ui.grad(g, x - 1, y - 1, 422, 242, 15, accent, second());
            Ui.round(g, x, y, 420, 240, 14, shades(look)[0]);
        } else if (flat(look)) Ui.round(g, x, y, 420, 240, 14, shades(look)[0]);
        else paintRound(g, x, y, 420, 240, look, 14);
        g.fill(x + 20, y + 1, x + 400, y + 2, 0x22FFFFFF); // light catching the top edge
        Ui.round(g, x + 6, y + 6, 100, 228, 10, !menuOn ? BG[0][1] : flat(theme) ? shades(theme)[1] : 0xA0101014);
        if ((menuOn && theme == 20)) Scenery.lights(g, x + 14, y, 392);
        Ui.grad(g, x + 14, y + 14, 14, 14, 5, accent, second());
        txt(g, "B", x + 18, y + 17, 0xFF04110C);
        txt(g, "BOTT", x + 33, y + 17, 0xFFFFFFFF);
        small(g, "CLIENT", x + 33 + tw("BOTT") + 3, y + 18, 0.8f, second());
        String[] sideIcons = {"edit", "search", "grid", "user", "key", "brush", "sliders", "book", "chat", "star", "shield", "coin"};
        for (int i = 0; i < SIDE.length; i++) {
            int n = i, yy = y + 33 + i * 14;
            boolean hover = mx >= x + 12 && mx < x + 100 && my >= yy && my < yy + 13;
            if (page == i) {
                Ui.glow(g, x + 12, yy, 88, 13, 7, accent);
                Ui.grad(g, x + 12, yy, 88, 13, 7, accent, second());
            } else if (hover) Ui.round(g, x + 12, yy, 88, 13, 7, 0x18FFFFFF);
            Ui.icon(g, sideIcons[i], x + 18, yy + 2, 8);
            small(g, SIDE[i], x + 32, yy + 3, 0.75f, page == i || hover ? 0xFFFFFFFF : 0xFF8B96A0);
            areas.add(new Area(x + 12, yy, 88, 13, () -> {
                if (n == 0) minecraft.gui.setScreen(new ModScreen(true, null));
                else { page = n == 1 ? 2 : n; tab = 0; scroll = 0; }
            }));
        }
        // player card, with the owner tag only for the owner's account
        String user = minecraft.getUser().getName();
        String role = user.equalsIgnoreCase("BottMC_YT") ? "OWNER" : user.equalsIgnoreCase("DI34") ? "IDEA DEV" : "MEMBER";
        int roleColor = role.equals("OWNER") ? 0xFFE5383B : role.equals("IDEA DEV") ? 0xFF9D4EDD : 0xFF6B7280;
        g.fill(x + 14, y + 208, x + 98, y + 209, 0x22FFFFFF);
        Face.draw(g, x + 13, y + 213, 16);
        float size = Math.min(0.8f, 68f / Math.max(1, tw(user)));
        small(g, user, x + 33, y + 213, size, 0xFFFFFFFF);
        Ui.round(g, x + 33, y + 223, tw(role) * 3 / 5 + 8, 9, 4, roleColor);
        small(g, role, x + 37, y + 225, 0.6f, 0xFFFFFFFF);
        if (page == 2) {
            long active = Mods.ALL.stream().filter(m -> m.on).count();
            small(g, "Mods", x + 118, y + 12, 1.5f, 0xFFFFFFFF);
            small(g, active + " active", x + 119, y + 28, 0.65f, accent);
        } else txt(g, SIDE[page], x + 112, y + 12, 0xFFFFFFFF);
        for (EditBox field : fields) field.visible = page == 11;
        if (page == 11) auctionPage(g, x, y, mx, my);
        else if (page == 2) cards(g, x, y, mx, my);
        else if (page == 3) {
            item(g, "Profile: " + Mods.profile, x + 110, y + 40, 200, false, mx, my, () -> { Mods.save(); Mods.profile = Mods.profile.equals("pvp") ? "donut" : "pvp"; Mods.load(); });
            item(g, "Layout: " + Mods.layout, x + 110, y + 60, 200, false, mx, my, () -> { Mods.save(); Mods.layout = Mods.layout % 3 + 1; Mods.load(); });
        } else if (page == 4) {
            int row = 0;
            for (Mods.Mod m : Mods.ALL) if (m.key >= 0)
                txt(g, m.name + ": " + com.mojang.blaze3d.platform.InputConstants.Type.KEYBOARD.getOrCreate(m.key).getDisplayName().getString(), x + 112, y + 36 + row++ * 11, 0xFFCCCCCC);
            if (row == 0) txt(g, "Set a key inside any mod's settings", x + 112, y + 36, 0xFFAAAAAA);
        } else if (page == 5) {
            for (int n = 0; n < ACCENTS.length; n++) {
                int col = ACCENTS[n], sx = x + 110 + n * 18;
                if (accent == col) box(g, sx - 2, y + 26, 18, 18, 0xFFFFFFFF);
                box(g, sx, y + 28, 14, 14, col);
                areas.add(new Area(sx, y + 28, 14, 14, () -> accent = col));
            }
            item(g, "Menu: " + (menuOn ? "ON" : "OFF"), x + 108, y + 46, 66, menuOn, mx, my, () -> menuOn = !menuOn);
            item(g, "Hotbar: " + (hotbarOn ? "ON" : "OFF"), x + 176, y + 46, 70, hotbarOn, mx, my, () -> hotbarOn = !hotbarOn);
            item(g, "Inv: " + (invOn ? "ON" : "OFF"), x + 248, y + 46, 54, invOn, mx, my, () -> invOn = !invOn);
            item(g, pickingGame ? "For: Hotbar/Inv" : "For: BOTT menu", x + 304, y + 46, 108, true, mx, my, () -> pickingGame = !pickingGame);
            scroll = Math.max(0, Math.min(scroll, (COUNT + 3) / 4 - 8));
            for (int i = scroll * 4; i < Math.min(COUNT, scroll * 4 + 32); i++) {
                int n = i, bx = x + 108 + (i % 4) * 77, by = y + 66 + (i / 4 - scroll) * 19;
                item(g, themeName(i), bx, by, 75, (pickingGame ? game : theme) == i, mx, my, () -> {
                    if (pickingGame) game = n; else theme = n;
                    if (n == EMERALD) accent = ACCENTS[0];
                    else if (n > EMERALD) accent = extra(n)[1][0];
                });
                if (i > EMERALD) {
                    int[] dot = extra(i)[1];
                    Ui.grad(g, bx + 68, by + 6, 5, 4, 2, dot[0], dot[dot.length - 1]);
                }
            }
            small(g, "Scroll for more themes (" + COUNT + ")", x + 112, y + 222, 0.65f, 0xFF8B96A0);
        } else if (page == 10) {
            boolean active = AntiLeak.on();
            txt(g, "DonutSMP Anti-Leak pack by BottMC_YT", x + 112, y + 34, 0xFFFFFFFF);
            txt(g, "Makes terrain blocks look alike on stream", x + 112, y + 48, 0xFFCCCCCC);
            item(g, active ? "DEACTIVATE Anti-Leak" : "ACTIVATE Anti-Leak", x + 110, y + 66, 200, active, mx, my, AntiLeak::toggle);
            txt(g, active ? "Status: ON" : "Status: OFF", x + 112, y + 90, accent);
        } else if (page == 9) {
            txt(g, "DEV/OWNER: BOTTMC_YT / BOTT FN (ON YT)", x + 112, y + 40, accent);
            txt(g, "IDEA DEVELOPER: RAYANYTGT / DI34", x + 112, y + 58, accent);
            txt(g, "Scoreboard parsing: CodNotAFish (MIT)", x + 112, y + 76, 0xFFCCCCCC);
        } else if (page == 6) {
            item(g, "Auction, sizes, crosshair and more", x + 110, y + 40, 220, false, mx, my, () -> minecraft.gui.setScreen(new Menu()));
            item(g, "Crazy payment effects: " + (Bott.fx ? "ON" : "OFF"), x + 110, y + 80, 220, Bott.fx, mx, my, () -> { Bott.fx = !Bott.fx; Bott.save(); });
            long[] amounts = {5_000_000L, 50_000_000L, 500_000_000L, 2_000_000_000L};
            String[] names = {"Try 5M", "Try 50M", "Try 500M", "Try 2B"};
            for (int i = 0; i < 4; i++) {
                long value = amounts[i];
                item(g, names[i], x + 110 + i * 62, y + 100, 60, false, mx, my, () -> {
                    Bott.fxName = "Preview"; Bott.fxAmount = value; Bott.fxStart = System.currentTimeMillis();
                    minecraft.gui.setScreen(null);
                });
            }
            item(g, "Item sizes (any item)", x + 110, y + 60, 220, false, mx, my, () -> minecraft.gui.setScreen(new Picker(true)));
        }
        else txt(g, page == 7 ? "26.4 port with a new mod menu" : "Comment on a BottMC_YT video", x + 112, y + 40, 0xFFCCCCCC);
        Ui.round(g, x + 292, y + 8, 116, 18, 9, tint(0xFF141A20));
        Ui.icon(g, "search", x + 300, y + 13, 8);
        small(g, query.isEmpty() ? "Search" : query + "_", x + 312, y + 13, 0.8f, query.isEmpty() ? 0xFF6B7680 : 0xFFFFFFFF);
        if (menuOn && theme == SNOWFALL) {
            long now = System.currentTimeMillis();
            for (int i = 0; i < 70; i++) {
                int sx = x + 14 + Math.floorMod(i * 89 + (int) (Math.sin(now / 900.0 + i) * 8), 390);
                int sy = y + 14 + (int) ((now / (45 + i % 5 * 12) + i * 41) % 212);
                Ui.round(g, sx, sy, 1 + i % 4 / 3, 1 + i % 4 / 3, 1, 0x90EAF4FF);
            }
        }
        // opening animation: the logo grows in, then the menu fades through
        float t = (System.currentTimeMillis() - opened) / 700f;
        if (t < 1) {
            float fade = t < 0.55f ? 1 : (1 - t) / 0.45f, grow = 1 - (float) Math.pow(1 - Math.min(1, t / 0.5f), 3);
            int alpha = (int) (255 * fade);
            Ui.round(g, x, y, 420, 240, 14, ((int) (245 * fade) << 24) | 0x080B0E);
            if (alpha > 8) {
                g.pose().pushMatrix();
                g.pose().translate(x + 210, y + 108);
                g.pose().scale(0.4f + 0.6f * grow, 0.4f + 0.6f * grow);
                Ui.grad(g, -22, -22, 44, 44, 13, (accent & 0xFFFFFF) | (alpha << 24), (second() & 0xFFFFFF) | (alpha << 24));
                small(g, "B", -8, -13, 3f, (alpha << 24) | 0x04110C);
                txt(g, "BOTT CLIENT", -tw("BOTT CLIENT") / 2, 32, (alpha << 24) | 0xFFFFFF);
                g.pose().popMatrix();
            }
        }
        g.pose().popMatrix();
        super.extractRenderState(g);
    }

    private int second() { // gradient partner of the accent colour
        if (theme >= GRADIENTS && accent == extra(theme)[1][0]) return extra(theme)[1][1];
        if (accent == 0xFF10B981) return 0xFF22D3EE;
        if (accent == 0xFF3470CD) return 0xFF60A4EC;
        int r = (accent >> 16) & 255, gr = (accent >> 8) & 255, b = accent & 255;
        return 0xFF000000 | (r + (255 - r) / 3) << 16 | (gr + (255 - gr) / 3) << 8 | (b + (255 - b) / 3);
    }

    private static String about(String n) {
        return switch (n) {
            case "CPS" -> "Clicks per second"; case "Keystrokes" -> "Keys you press"; case "FPS" -> "Frames per second";
            case "Ping" -> "Server delay"; case "Coordinates" -> "Your position"; case "Zoom" -> "Hold to zoom";
            case "Fullbright" -> "See in the dark"; case "Toggle sprint" -> "Keep sprinting"; case "Toggle sneak" -> "Keep sneaking";
            case "Clock" -> "Current time"; case "Direction" -> "Where you face"; case "Biome" -> "Current biome";
            case "Speed" -> "Blocks per second"; default -> category(n);
        };
    }

    private void cards(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
        String[] labels = TABS.clone();
        labels[3] = "Utility";
        int used = 0;
        for (String label : labels) used += tw(label) * 3 / 4 + 18;
        int gap = Math.max(2, (290 - used) / (labels.length - 1)), tx = x + 118;
        for (int i = 0; i < labels.length; i++) {
            int n = i, w = tw(labels[i]) * 3 / 4 + 18;
            boolean sel = tab == i;
            if (sel) {
                Ui.glow(g, tx, y + 42, w, 16, 8, second());
                Ui.grad(g, tx, y + 42, w, 16, 8, accent, second());
            } else Ui.round(g, tx, y + 42, w, 16, 8, tint(0xFF141A20));
            small(g, labels[i], tx + 9, y + 46, 0.75f, sel ? 0xFFFFFFFF : 0xFF8B96A0);
            areas.add(new Area(tx, y + 42, w, 16, () -> { tab = n; scroll = 0; }));
            tx += w + gap;
        }
        g.fill(x + 118, y + 63, x + 408, y + 64, 0x16FFFFFF);
        List<Mods.Mod> list = new ArrayList<>();
        for (Mods.Mod m : Mods.ALL)
            if ((tab == 0 || category(m.name).equals(TABS[tab])) && m.name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) list.add(m);
        list.sort(java.util.Comparator.comparing((Mods.Mod m) -> !favourites.contains(m.name))); // favourites first
        small(g, "Right-click a mod to favourite it", x + 118, y + 231, 0.55f, 0xFF6B7680);
        scroll = Math.max(0, Math.min(scroll, (list.size() + 1) / 2 - 4));
        for (int i = scroll * 2; i < Math.min(list.size(), scroll * 2 + 8); i++) {
            Mods.Mod m = list.get(i);
            int cx = x + 118 + (i % 2) * 147, cy = y + 68 + (i / 2 - scroll) * 41;
            boolean hover = mx >= cx && mx < cx + 143 && my >= cy && my < cy + 36;
            if (m.on) {
                Ui.glow(g, cx, cy, 143, 36, 9, accent);
                Ui.grad(g, cx - 1, cy - 1, 145, 38, 10, accent, second());
            }
            if (!m.on) Ui.round(g, cx - 1, cy - 1, 145, 38, 10, 0x16FFFFFF); // fine edge
            Ui.round(g, cx, cy, 143, 36, 9, tint(hover ? 0xFF1A2329 : m.on ? 0xFF0F1A1A : 0xFF12171C));
            float lit = glowing.getOrDefault(m.name, 0f);
            lit += ((hover ? 1f : 0f) - lit) * step;
            glowing.put(m.name, lit);
            if (lit > 0.03f) Ui.round(g, cx, cy, 143, 36, 9, ((int) (28 * lit) << 24) | 0xFFFFFF);
            if (favourites.contains(m.name)) Ui.icon(g, "star", cx + 105, cy + 4, 7);
            rightAreas.add(new Area(cx, cy, 143, 36, () -> favourite(m.name)));
            if (m.on) Ui.grad(g, cx + 7, cy + 8, 20, 20, 7, accent, second());
            else Ui.round(g, cx + 7, cy + 8, 20, 20, 7, 0xFF1C232A);
            Ui.icon(g, switch (category(m.name)) {
                case "HUD" -> "monitor"; case "Combat" -> "sword"; case "Quality of Life" -> "eye"; case "Donut SMP" -> "coin"; default -> "grid";
            }, cx + 12, cy + 13, 10);
            small(g, m.name, cx + 33, cy + 8, 0.8f, 0xFFFFFFFF);
            small(g, about(m.name), cx + 33, cy + 22, 0.6f, 0xFF75818C);
            if (m.on) Ui.grad(g, cx + 119, cy + 13, 18, 10, 5, accent, second());
            else Ui.round(g, cx + 119, cy + 13, 18, 10, 5, 0xFF2A323A);
            Ui.round(g, cx + 119 + (m.on ? 9 : 1), cy + 14, 8, 8, 4, 0xFFFFFFFF);
            // the switch toggles, the rest of the card opens settings
            areas.add(new Area(cx + 114, cy, 29, 36, () -> m.on = !m.on));
            areas.add(new Area(cx, cy, 114, 36, () -> minecraft.gui.setScreen(m.name.equals("Dark mode") ? new Dark() : new ModScreen(false, m))));
        }
    }

    private void small(GuiGraphicsExtractor g, String s, int x, int y, float size, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(size, size);
        txt(g, s, 0, 0, color);
        g.pose().popMatrix();
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        double mx = e.x() / zoom(), my = e.y() / zoom();
        for (Area a : e.button() == 1 ? rightAreas : areas) if (mx >= a.x && mx < a.x + a.w && my >= a.y && my < a.y + a.h) {
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.6f, 0.5f));
            a.run.run();
            return true;
        }
        return super.mouseClicked(e, doubled);
    }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) { scroll += (v > 0 ? -1 : 1) * (page == 5 ? 3 : 1); return true; }
    @Override public void removed() {
        Mods.save();
        try { java.nio.file.Files.writeString(THEME, accent + " " + theme + " " + game + " " + menuOn + " " + hotbarOn + " " + invOn); } catch (Exception ignored) {}
    }
    @Override public boolean isPauseScreen() { return false; }
}
