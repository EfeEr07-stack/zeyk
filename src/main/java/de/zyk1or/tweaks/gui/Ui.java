package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Config;
import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Zeichen-Helfer: Schriften, Bilder, Rahmen, Karten und Partikel. */
public class Ui {
    public static final String[] FONTS = {"Minecraft", "Poppins", "Lora", "Mono", "Pixel 8-Bit", "Terminal", "Silkscreen",
            "Bebas", "Righteous", "Comic", "Pacifico", "Weihnacht", "Grusel", "Handschrift", "Bungee", "Audiowide", "Marcellus"};
    private static final String[] FONT_IDS = {null, "poppins", "lora", "mono", "pressstart", "vt323", "silkscreen",
            "bebas", "righteous", "bangers", "pacifico", "christmas", "creepster", "patrick", "bungee", "audiowide", "marcellus"};
    public static final String[] FRAMES = {"Blöcke + Deko", "Nur Blöcke", "Schmal"};
    public static final String[] SHAPES = {"Minecraft-Knopf", "Flach", "Seitenbalken"};
    /** Dicke des Block-Rahmens. */
    public static final int RIM = 12;

    public static Theme theme() {
        return Theme.ALL[Math.floorMod(Zyk.cfg.theme, Theme.ALL.length)];
    }

    public static int accent() {
        if (Zyk.cfg.rainbow) {
            return 0xFF000000 | MathHelper.hsvToRgb((System.currentTimeMillis() % 6000L) / 6000.0F, 0.6F, 1.0F);
        }
        return theme().accent();
    }

    public static MutableText text(String s, int font) {
        MutableText t = Text.literal(s);
        String f = FONT_IDS[Math.floorMod(font, FONT_IDS.length)];
        return f == null ? t : t.setStyle(Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("zyk1or", f))));
    }

    public static void draw(DrawContext c, String s, int x, int y, int color) {
        c.drawText(MinecraftClient.getInstance().textRenderer, text(s, Zyk.cfg.font), x, y, color, Zyk.cfg.textShadow);
    }

    /** Text auf Karten: auf hellen Designs ohne Schatten, damit er lesbar bleibt. */
    public static void label(DrawContext c, String s, int x, int y, int color) {
        boolean light = (theme().card() & 0xFF) > 0xC0;
        c.drawText(MinecraftClient.getInstance().textRenderer, text(s, Zyk.cfg.font), x, y, color, Zyk.cfg.textShadow && !light);
    }

    public static int width(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text(s, Zyk.cfg.font));
    }

    /** Kürzt Text mit ".." auf die gegebene Breite. */
    public static String fit(String s, int max) {
        if (width(s) <= max) return s;
        while (!s.isEmpty() && width(s + "..") > max) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    public static void sound(String name, float pitch) {
        if (Zyk.cfg.volume <= 0.0F) return;
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(
                SoundEvent.of(Identifier.of("zyk1or", name)), pitch, Zyk.cfg.volume));
    }

    /** Modul-Bild: die echten Minecraft-Texturen aus dem Spiel, passt sich also auch Resource Packs an. */
    public static void icon(DrawContext g, String name, int x, int y, int size) {
        if (name.equals("protect")) {
            // Das Schloss aus den Welt-Einstellungen.
            vanilla(g, "textures/gui/sprites/widget/locked_button.png", x + 2, y + 2, size - 4, 0xFFFFFFFF);
        } else if (name.equals("effects")) {
            // Totem mit drehendem Ring aus den echten Funken-Partikeln.
            item(g, Items.TOTEM_OF_UNDYING, x + 4, y + 2, 16);
            double turn = System.currentTimeMillis() / 700.0;
            for (int i = 0; i < 10; i++) {
                double a = turn + i * Math.PI / 5.0;
                int px = x + size / 2 - 3 + (int) Math.round(Math.cos(a) * 11.0);
                int py = y + size / 2 + 2 + (int) Math.round(Math.sin(a) * 5.0);
                vanilla(g, "textures/particle/generic_7.png", px, py, 6, i % 2 == 0 ? 0xFFFFE14A : 0xFF6CE55A);
            }
        } else {
            item(g, iconItem(name), x, y, size);
        }
    }

    private static void vanilla(DrawContext g, String path, int x, int y, int size, int color) {
        g.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.ofVanilla(path), x, y, 0.0F, 0.0F,
                size, size, size, size, color);
    }

    private static void item(DrawContext g, Item item, int x, int y, int size) {
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(x, y);
        g.getMatrices().scale(size / 16.0F, size / 16.0F);
        g.drawItem(new ItemStack(item), 0, 0);
        g.getMatrices().popMatrix();
    }

    private static Item iconItem(String name) {
        return switch (name) {
            case "auction" -> Items.GOLD_INGOT;
            case "giveaway" -> Items.CAKE;
            case "money" -> Items.EMERALD;
            case "stats" -> Items.BOOK;
            case "totemwarn" -> Items.SHIELD;
            case "death" -> Items.SKELETON_SKULL;
            case "armor" -> Items.DIAMOND_CHESTPLATE;
            case "info" -> Items.COMPASS;
            case "potion" -> Items.POTION;
            case "timer" -> Items.CLOCK;
            case "elytra" -> Items.ELYTRA;
            case "crosshair" -> Items.TARGET;
            case "hand" -> Items.DIAMOND_SWORD;
            case "dropped" -> Items.DIAMOND;
            case "inventory" -> Items.CHEST;
            case "counter" -> Items.SPYGLASS;
            case "durability" -> Items.ANVIL;
            case "chatping" -> Items.BELL;
            case "quick" -> Items.ENDER_PEARL;
            case "design" -> Items.PAINTING;
            case "fonts" -> Items.NAME_TAG;
            default -> Items.TOTEM_OF_UNDYING;
        };
    }

    public static int alpha(int color, float a) {
        return (int) ((color >>> 24) * MathHelper.clamp(a, 0.0F, 1.0F)) << 24 | (color & 0xFFFFFF);
    }

    public static void border(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y + 1, x + 1, y + h - 1, color);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /** Kachel oder Bild aus den Spiel-Texturen, size x size groß, mit Farbton. */
    private static void tex(DrawContext g, String path, int x, int y, int size, int color) {
        vanilla(g, "textures/" + path + ".png", x, y, size, color);
    }

    private static void block(DrawContext g, String name, int x, int y, int size, int color) {
        if (!name.isEmpty()) tex(g, "block/" + name, x, y, size, color);
    }

    /** Hintergrund aus Blöcken, zu den Rändern hin abgedunkelt. */
    public static void wall(DrawContext g, Theme t, int x, int y, int w, int h, float bright) {
        int r = Math.round((t.wallTint() >> 16 & 255) * bright);
        int gr = Math.round((t.wallTint() >> 8 & 255) * bright);
        int b = Math.round((t.wallTint() & 255) * bright);
        int tint = 0xFF000000 | r << 16 | gr << 8 | b;
        g.enableScissor(x, y, x + w, y + h);
        for (int ty = 0; ty < h; ty += 16) {
            for (int tx = 0; tx < w; tx += 16) block(g, t.wall(), x + tx, y + ty, 16, tint);
        }
        g.disableScissor();
        for (int i = 0; i < 8; i++) border(g, x + i, y + i, w - i * 2, h - i * 2, (90 - i * 11) << 24);
    }

    /** Vorschau in der Design-Auswahl: Rahmenblock oben, Deko und ein paar Partikel. */
    public static void sample(DrawContext g, Theme t, int x, int y, int w) {
        for (int i = 0; i < w; i += 8) block(g, t.frame(), x + Math.min(i, w - 8), y, 8, 0xFFFFFFFF);
        block(g, t.canopy(), x, y + 2, 14, 0xFFFFFFFF);
        block(g, t.canopy(), x + w - 14, y + 2, 14, 0xFFFFFFFF);
        block(g, t.hanging(), x + w / 3, y + 8, 12, 0xFFFFFFFF);
        block(g, t.sitting(), x + 6, y + 30, 18, 0xFFFFFFFF);
        String path = t.frames() > 0 ? t.flyer() + "0" : t.flyer();
        for (int i = 0; i < 4; i++) tex(g, path, x + 22 + i * 14, y + 14 + i * 11 % 24, 9, 0xFF000000 | t.flyerTint());
    }

    /** Karte/Knopf. Standard ist ein Knopf mit Licht- und Schattenkante wie in Minecraft. */
    public static void card(DrawContext g, int x, int y, int w, int h, boolean hover) {
        Theme t = theme();
        Config cfg = Zyk.cfg;
        int fill = alpha(hover ? t.hover() : t.card(), hover ? Math.min(1.0F, cfg.cardAlpha + 0.12F) : cfg.cardAlpha);
        g.fill(x, y, x + w, y + h, fill);
        switch (cfg.cardShape) {
            case 1 -> {
                if (hover) border(g, x, y, w, h, accent());
            }
            case 2 -> g.fill(x, y, x + (hover ? 4 : 2), y + h, accent());
            default -> {
                border(g, x, y, w, h, hover ? 0xFFFFFFFF : 0xFF000000);
                g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x55FFFFFF);
                g.fill(x + 1, y + 2, x + 2, y + h - 2, 0x35FFFFFF);
                g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, 0x70000000);
                g.fill(x + w - 2, y + 2, x + w - 1, y + h - 3, 0x45000000);
            }
        }
    }

    /** Rahmen aus Blöcken rund um das Fenster. */
    public static void frame(DrawContext g, int x, int y, int w, int h) {
        Theme t = theme();
        if (Zyk.cfg.frameStyle == 2) {
            border(g, x - 1, y - 1, w + 2, h + 2, accent());
            return;
        }
        for (int i = -RIM; i < w + RIM; i += RIM) {
            int px = x + Math.min(i, w);
            block(g, t.frame(), px, y - RIM, RIM, 0xFFFFFFFF);
            block(g, t.frame(), px, y + h, RIM, 0xFF9A9A9A);
        }
        for (int i = 0; i < h; i += RIM) {
            int py = y + Math.min(i, h - RIM);
            block(g, t.frame(), x - RIM, py, RIM, 0xFFC8C8C8);
            block(g, t.frame(), x + w, py, RIM, 0xFFB0B0B0);
        }
        border(g, x - 1, y - 1, w + 2, h + 2, 0xFF000000);
        border(g, x - RIM - 1, y - RIM - 1, w + RIM * 2 + 2, h + RIM * 2 + 2, 0xFF000000);
    }

    /** Deko, die über den Rahmen wächst. Wird nach dem Inhalt gezeichnet, bleibt aber am Rand. */
    public static void decorations(DrawContext g, int x, int y, int w, int h) {
        if (Zyk.cfg.frameStyle != 0) return;
        Theme t = theme();
        // Unregelmäßige "Baumkrone" in den oberen Ecken: {Spalte, Zeile}
        int[][] crown = {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}, {6, 0}, {0, 1}, {1, 1}, {0, 2}, {0, 3}, {0, 5}};
        for (int[] c : crown) {
            block(g, t.canopy(), x - RIM - 4 + c[0] * 10, y - RIM - 5 + c[1] * 10, 11, 0xFFFFFFFF);
            block(g, t.canopy(), x + w + RIM - 7 - c[0] * 10, y - RIM - 5 + c[1] * 10, 11, 0xFFE0E0E0);
        }
        double time = System.currentTimeMillis() / 900.0;
        int[] drops = {18, 46, 74, w - 82, w - 50, w - 22};
        for (int i = 0; i < drops.length; i++) {
            int sway = (int) Math.round(Math.sin(time + i * 1.7));
            block(g, t.hanging(), x + drops[i] + sway, y - 4 + i % 3 * 2, 11, 0xFFFFFFFF);
        }
        int[] seats = {-RIM - 2, 34, w - 52, w - 8};
        for (int i = 0; i < seats.length; i++) {
            block(g, t.sitting(), x + seats[i], y + h - (i == 0 || i == 3 ? 6 : 3), i == 0 || i == 3 ? 20 : 14, 0xFFFFFFFF);
        }
        if (t.lights()) lights(g, x, y - 5, w);
    }

    private static void lights(DrawContext g, int x, int y, int w) {
        int[] colors = {0xFF4D4D, 0xFFD23F, 0x4DE36A, 0x4DA6FF};
        long step = System.currentTimeMillis() / 500L;
        for (int i = 0; i < w / 18; i++) {
            int px = x + 8 + i * 18;
            int sag = (int) Math.round(Math.abs(Math.sin(i * 0.8)) * 4.0);
            g.fill(px - 8, y + sag, px + 10, y + sag + 1, 0xFF14301C);
            boolean on = (i + step) % 3 != 0;
            int c = colors[i % 4];
            if (on) g.fill(px - 2, y + sag, px + 5, y + sag + 8, 0x40000000 | c);
            g.fill(px, y + sag + 1, px + 3, y + sag + 6, on ? 0xFF000000 | c : 0xFF000000 | (c >> 1 & 0x7F7F7F));
        }
    }

    /**
     * Fliegende Partikel. front = die wenigen großen Teile vor dem Menü, sonst die kleinen dahinter.
     */
    public static void particles(DrawContext g, int x, int y, int w, int h, boolean front) {
        if (!Zyk.cfg.particles) return;
        Theme t = theme();
        double time = System.currentTimeMillis() / 1000.0 * Zyk.cfg.particleSpeed;
        int n = (int) ((front ? 12 : 34) * Zyk.cfg.particleAmount);
        for (int i = 0; i < n; i++) {
            int seed = front ? i + 101 : i;
            int size = front ? 9 + seed % 3 * 3 : 5 + seed % 3;
            double px = seed * 97.0 + seed * seed * 13.0;
            double py = seed * 53.0 + seed * seed * 7.0;
            double speed = 11.0 + seed * 7 % 17;
            switch (t.motion()) {
                case FALL -> {
                    px += time * speed * 0.6 + Math.sin(time * 1.3 + seed) * 12.0;
                    py += time * speed;
                }
                case RISE -> {
                    px += Math.sin(time + seed) * 8.0;
                    py -= time * speed;
                }
                case DRIFT -> {
                    px += time * speed * 2.5;
                    py += Math.sin(time * 1.5 + seed) * 9.0;
                }
                case RAIN -> {
                    px -= time * 20.0;
                    py += time * (120.0 + seed % 50);
                }
                default -> {
                    px += Math.sin(time * 0.5 + seed) * 30.0;
                    py += Math.cos(time * 0.4 + seed * 2) * 20.0;
                }
            }
            int sx = x + (int) Math.floorMod((long) px, (long) (w - size));
            int sy = y + (int) Math.floorMod((long) py, (long) (h - size));
            String path = t.flyer();
            if (t.frames() > 0) path += Math.floorMod((long) (time * 6.0) + seed, (long) t.frames());
            float spin = t.motion() == Theme.Motion.FALL ? (float) (Math.sin(time * 1.7 + seed) * 0.9) : 0.0F;
            g.getMatrices().pushMatrix();
            g.getMatrices().translate(sx + size / 2.0F, sy + size / 2.0F);
            g.getMatrices().rotate(spin);
            tex(g, path, -size / 2, -size / 2, size, (front ? 0xD0000000 : 0xA0000000) | t.flyerTint());
            g.getMatrices().popMatrix();
        }
    }
}
