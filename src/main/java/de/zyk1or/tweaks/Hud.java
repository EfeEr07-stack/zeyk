package de.zyk1or.tweaks;

import de.zyk1or.tweaks.gui.Ui;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Hud {
    private static final String[] DIRECTIONS = {"Süden", "Südwest", "Westen", "Nordwest", "Norden", "Nordost", "Osten", "Südost"};

    public static void render(DrawContext g) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config c = Zyk.cfg;
        if (!c.modEnabled || mc.options.hudHidden || mc.player == null || mc.world == null) return;
        ClientPlayerEntity p = mc.player;

        events(g);
        info(g, mc, p);
        potions(g, p);
        session(g);
        speed(g, p);
        wallet(g);
        armor(g, p);
        totemHud(g);
        death(g, mc, p);
        banner(g);
    }

    private static int left(DrawContext g, Config.Widget w, int width) {
        return w.corner % 2 == 0 ? w.x : g.getScaledWindowWidth() - width - w.x;
    }

    private static int top(DrawContext g, Config.Widget w, int height) {
        return w.corner < 2 ? w.y : g.getScaledWindowHeight() - height - w.y;
    }

    private static void lines(DrawContext g, Config.Widget w, List<String> lines) {
        if (!w.on || lines.isEmpty()) return;
        int width = 0;
        for (String s : lines) width = Math.max(width, Ui.width(s));
        width += 10;
        int height = lines.size() * 11 + 6;
        int x = left(g, w, width);
        int y = top(g, w, height);
        if (w.background) {
            g.fill(x, y, x + width, y + height, 0x90000000);
            g.fill(x, y, x + 2, y + height, Ui.accent());
        }
        for (int i = 0; i < lines.size(); i++) Ui.draw(g, lines.get(i), x + 6, y + 4 + i * 11, 0xFFFFFFFF);
    }

    private static void events(DrawContext g) {
        Config c = Zyk.cfg;
        int y = 8;
        if (Auction.running && c.auctionCard) {
            card(g, y, "Auktion  " + Auction.left() / 1000L + "s",
                    Auction.leader == null ? "Ab " + Chat.money(Auction.minBid()) : Auction.leader + ": " + Chat.money(Auction.leaderBid),
                    "/pay " + Zyk.myName() + " <Betrag>");
            g.drawItem(Auction.item, 136, y + 6);
            y += 46;
        }
        if (Giveaway.state == Giveaway.State.COLLECTING && c.giveawayCard) {
            card(g, y, "Giveaway  " + Math.max(0L, (Giveaway.end - System.currentTimeMillis()) / 1000L) + "s",
                    Giveaway.prizeText() + " | " + Giveaway.names.size() + " dabei",
                    "/msg " + Zyk.myName() + " " + c.codeword);
        }
    }

    private static void card(DrawContext g, int y, String a, String b, String d) {
        int w = Math.max(154, Math.max(Ui.width(b), Ui.width(d)) + 14);
        g.fill(6, y, 6 + w, y + 42, 0xD0101018);
        g.fill(6, y, 6 + w, y + 2, Ui.accent());
        Ui.draw(g, a, 12, y + 6, Ui.accent());
        Ui.draw(g, b, 12, y + 18, 0xFFFFFFFF);
        Ui.draw(g, d, 12, y + 30, 0xFFBBBBBB);
    }

    private static void info(DrawContext g, MinecraftClient mc, ClientPlayerEntity p) {
        Config c = Zyk.cfg;
        if (!c.info.on) return;
        List<String> out = new ArrayList<>();
        int x = MathHelper.floor(p.getX());
        int z = MathHelper.floor(p.getZ());
        if (c.infoCoords) out.add("XYZ " + x + " " + MathHelper.floor(p.getY()) + " " + z);
        if (c.infoNether) {
            boolean nether = mc.world.getRegistryKey().getValue().getPath().equals("the_nether");
            out.add(nether ? "Oberwelt " + x * 8 + " " + z * 8 : "Nether " + Math.floorDiv(x, 8) + " " + Math.floorDiv(z, 8));
        }
        if (c.infoDirection) out.add(DIRECTIONS[Math.floorMod(Math.round(p.getYaw() / 45.0F), 8)]);
        if (c.infoFps) out.add(mc.getCurrentFps() + " FPS");
        if (c.infoPing) {
            PlayerListEntry entry = p.networkHandler.getPlayerListEntry(p.getUuid());
            if (entry != null) out.add(entry.getLatency() + " ms");
        }
        if (c.infoClock) {
            LocalTime now = LocalTime.now();
            out.add(String.format("%02d:%02d Uhr", now.getHour(), now.getMinute()));
        }
        lines(g, c.info, out);
    }

    private static void potions(DrawContext g, ClientPlayerEntity p) {
        List<String> out = new ArrayList<>();
        for (StatusEffectInstance e : p.getStatusEffects()) {
            String name = e.getEffectType().value().getName().getString();
            int sec = e.getDuration() / 20;
            String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
            out.add(name + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "") + "  " + time);
        }
        lines(g, Zyk.cfg.potions, out);
    }

    private static void session(DrawContext g) {
        long s = (System.currentTimeMillis() - Trackers.sessionStart) / 1000L;
        lines(g, Zyk.cfg.session, List.of("Session " + String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)));
    }

    private static void speed(DrawContext g, ClientPlayerEntity p) {
        if (Zyk.cfg.speedOnlyElytra && !p.isGliding()) return;
        Vec3d v = p.getVelocity();
        double bps = v.horizontalLength() * 20.0;
        List<String> out = new ArrayList<>();
        out.add(String.format("%.1f Blöcke/s", bps));
        ItemStack chest = p.getEquippedStack(EquipmentSlot.CHEST);
        if (p.isGliding() && chest.isDamageable()) out.add("Elytra " + Trackers.percent(chest) + "%");
        lines(g, Zyk.cfg.speed, out);
    }

    private static void wallet(DrawContext g) {
        lines(g, Zyk.cfg.wallet, List.of("Verdient: " + Chat.money(Trackers.sessionMoney)));
    }

    private static void armor(DrawContext g, ClientPlayerEntity p) {
        Config c = Zyk.cfg;
        if (!c.armor.on) return;
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack s = p.getEquippedStack(slot);
            if (!s.isEmpty()) items.add(s);
        }
        if (c.armorHeld && !p.getMainHandStack().isEmpty()) items.add(p.getMainHandStack());
        if (items.isEmpty()) return;
        int width = c.armorPercent ? 52 : 22;
        int height = items.size() * 18 + 4;
        int x = left(g, c.armor, width);
        int y = top(g, c.armor, height);
        if (c.armor.background) g.fill(x, y, x + width, y + height, 0x90000000);
        for (int i = 0; i < items.size(); i++) {
            ItemStack s = items.get(i);
            int iy = y + 3 + i * 18;
            g.drawItem(s, x + 3, iy);
            g.drawStackOverlay(MinecraftClient.getInstance().textRenderer, s, x + 3, iy);
            if (c.armorPercent && s.isDamageable()) {
                int pct = Trackers.percent(s);
                Ui.draw(g, pct + "%", x + 22, iy + 4, pct > 50 ? 0xFF6CE58A : pct > 20 ? 0xFFFFD45E : 0xFFFF6464);
            }
        }
    }

    private static void totemHud(DrawContext g) {
        Config c = Zyk.cfg;
        if (!c.totemWatch) return;
        if (c.totemHud.on) {
            int x = left(g, c.totemHud, 40);
            int y = top(g, c.totemHud, 22);
            if (c.totemHud.background) g.fill(x, y, x + 40, y + 22, 0x90000000);
            Ui.icon(g, "totem", x + 1, y - 1, 24);
            Ui.draw(g, String.valueOf(Trackers.totems), x + 27, y + 7, Trackers.totems <= c.totemWarnAt ? 0xFFFF5555 : 0xFFFFFFFF);
        }
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (c.lowHealth && p != null && !p.isDead() && p.getHealth() <= c.lowHealthHearts * 2) {
            int w = g.getScaledWindowWidth();
            int h = g.getScaledWindowHeight();
            int alpha = 70 + (int) (40 * Math.sin(System.currentTimeMillis() / 150.0));
            for (int i = 0; i < 6; i++) Ui.border(g, i, i, w - i * 2, h - i * 2, (alpha * (6 - i) / 6) << 24 | 0xFF2020);
        }
    }

    private static void death(DrawContext g, MinecraftClient mc, ClientPlayerEntity p) {
        Config c = Zyk.cfg;
        if (!c.death || !c.deathHud || !c.hasDeath) return;
        if (System.currentTimeMillis() - c.deathTime > c.deathHudMinutes * 60000L) return;
        if (!mc.world.getRegistryKey().getValue().getPath().equals(c.deathWorld)) return;
        double dx = c.deathX - p.getX();
        double dz = c.deathZ - p.getZ();
        String s = "Todespunkt " + c.deathX + " " + c.deathY + " " + c.deathZ + "  (" + (int) Math.sqrt(dx * dx + dz * dz) + " m)";
        int w = Ui.width(s) + 30;
        int x = (g.getScaledWindowWidth() - w) / 2;
        g.fill(x, 4, x + w, 26, 0x90000000);
        Ui.icon(g, "death", x + 2, 3, 24);
        Ui.draw(g, s, x + 27, 11, 0xFFFFFFFF);
    }

    private static void banner(DrawContext g) {
        if (System.currentTimeMillis() >= Trackers.bannerUntil) return;
        int w = Ui.width(Trackers.banner) + 24;
        int x = (g.getScaledWindowWidth() - w) / 2;
        int y = g.getScaledWindowHeight() / 2 - 50;
        g.fill(x, y, x + w, y + 20, 0xC0000000);
        g.fill(x, y + 18, x + w, y + 20, Trackers.bannerColor);
        Ui.draw(g, Trackers.banner, x + 12, y + 6, Trackers.bannerColor);
    }

    public static void crosshair(DrawContext g) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || !mc.options.getPerspective().isFirstPerson()) return;
        Config c = Zyk.cfg;
        int x = g.getScaledWindowWidth() / 2;
        int y = g.getScaledWindowHeight() / 2;
        int col = c.crossWhite ? 0xFFFFFFFF : 0xFF000000 | MathHelper.hsvToRgb(c.crossHue % 0.999F, 0.8F, 1.0F);
        int s = c.crossSize;
        int gap = c.crossGap;
        int w = c.crossWidth;
        switch (c.crossShape) {
            case 1 -> bar(g, x - w, y - w, w * 2, w * 2, col);
            case 2 -> {
                int r = s + gap;
                for (int i = 0; i < 24; i++) {
                    float a = i * (float) (Math.PI * 2) / 24.0F;
                    bar(g, x + Math.round(MathHelper.cos(a) * r), y + Math.round(MathHelper.sin(a) * r), w, w, col);
                }
                bar(g, x, y, w, w, col);
            }
            default -> {
                bar(g, x - gap - s, y, s, w, col);
                bar(g, x + gap + w, y, s, w, col);
                if (c.crossShape != 3) bar(g, x, y - gap - s, w, s, col);
                bar(g, x, y + gap + w, w, s, col);
            }
        }
    }

    private static void bar(DrawContext g, int x, int y, int w, int h, int color) {
        if (Zyk.cfg.crossOutline) g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xC0000000);
        g.fill(x, y, x + w, y + h, color);
    }
}
