package com.bottmc.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

// the live auction card at the top middle of the screen
public final class AuctionHud {
    private static void text(GuiGraphicsExtractor g, String s, int x, int y, float size, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(size, size);
        g.text(Minecraft.getInstance().font, Ui.t(s), 0, 0, color);
        g.pose().popMatrix();
    }

    private static int width(String s, float size) {
        return (int) Math.ceil(Minecraft.getInstance().font.width(Ui.t(s)) * size);
    }

    public static void draw(GuiGraphicsExtractor g) {
        if (Bott.item == null || !Bott.show[6]) return;
        int w = 220, x = g.guiWidth() / 2 - w / 2, y = 8, accent = Hub.accent;
        long left = Math.max(0, Bott.endAt - System.currentTimeMillis());
        Ui.round(g, x - 1, y - 1, w + 2, 60, 11, accent);
        Ui.round(g, x, y, w, 58, 10, 0xF60D1114);

        // timer strip across the top
        String time = Bott.endAt == 0 ? "OPEN" : String.format("%d:%02d", (left + 999) / 60000, (left + 999) / 1000 % 60);
        text(g, "LIVE AUCTION", x + 10, y + 5, 0.6f, accent);
        text(g, time, x + w - 10 - width(time, 0.9f), y + 4, 0.9f, 0xFFFFFFFF);
        float part = Bott.endAt == 0 || Bott.total <= 0 ? 1 : Math.min(1f, left / (float) Bott.total);
        Ui.round(g, x + 10, y + 15, w - 20, 2, 1, 0xFF222A30);
        Ui.round(g, x + 10, y + 15, Math.max(2, (int) ((w - 20) * part)), 2, 1, accent);

        Ui.round(g, x + 10, y + 22, 28, 28, 8, 0xFF182026);
        if (!Bott.icon.isEmpty()) {
            g.pose().pushMatrix();
            g.pose().translate(x + 14, y + 26);
            g.pose().scale(1.25f, 1.25f);
            g.item(Bott.icon, 0, 0);
            g.pose().popMatrix();
        }
        text(g, Bott.item, x + 45, y + 22, 0.9f, 0xFFFFFFFF);
        String bid = Bott.leader == null ? "No bids yet" : Bott.leader + "  " + Bott.money(Bott.best);
        text(g, bid, x + 45, y + 33, 0.75f, Bott.leader == null ? 0xFF8B96A0 : accent);
        String info = "Min " + Bott.money(Bott.min) + (Bott.worth.isEmpty() ? "" : "   Worth $" + Bott.worth);
        text(g, info, x + 45, y + 43, 0.65f, 0xFFB8C0C8);
        text(g, "No refunds on overpay", x + w - 10 - width("No refunds on overpay", 0.55f), y + 50, 0.55f, 0xFF8B96A0);
    }
}
