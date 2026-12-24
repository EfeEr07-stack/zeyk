package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Auction;
import de.zyk1or.tweaks.Chat;
import de.zyk1or.tweaks.Config;
import de.zyk1or.tweaks.Effects;
import de.zyk1or.tweaks.Giveaway;
import de.zyk1or.tweaks.Trackers;
import de.zyk1or.tweaks.Zyk;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Alle Module mit ihren Optionen. */
public class Modules {
    public static final String[] CATEGORIES = {"Alle", "Handel", "Kampf", "HUD", "Items", "System"};
    private static final String[] CORNERS = {"Oben links", "Oben rechts", "Unten links", "Unten rechts"};
    private static int effectTab;
    private static int handTab;
    private static String inventoryName = "kit";
    private static int reel = -1;

    private static final List<Module> ALL = create();

    public static List<Module> all() {
        return ALL;
    }

    public static Module byId(String id) {
        for (Module m : ALL) {
            if (m.id().equals(id)) return m;
        }
        return null;
    }

    private static Config c() {
        return Zyk.cfg;
    }

    private static ZykScreen screen() {
        return MinecraftClient.getInstance().currentScreen instanceof ZykScreen s ? s : null;
    }

    private static List<Module> create() {
        List<Module> m = new ArrayList<>();
        m.add(new Module("auction", "Auktion", "/pay-Auktion", "auction", "Handel", null, null, Modules::auction));
        m.add(new Module("giveaway", "Giveaway", "Verlosung", "giveaway", "Handel", null, null, Modules::giveaway));
        m.add(new Module("wallet", "Geld-Tracker", "Einnahmen", "money", "Handel",
                () -> c().wallet.on, () -> c().wallet.on = !c().wallet.on, Modules::wallet));
        m.add(new Module("stats", "Statistik", "Deine Zahlen", "stats", "Handel", null, null, Modules::stats));
        m.add(new Module("effects", "Effects", "Pop & Kill FX", "effects", "Kampf", null, null, Modules::effects));
        m.add(new Module("totempop", "Totem Pop", "Pop-Größe", "totem", "Kampf",
                () -> c().totemPopShown, () -> c().totemPopShown = !c().totemPopShown, Modules::totemPop));
        m.add(new Module("totemwatch", "Totem-Wächter", "Warnt dich", "totemwarn", "Kampf",
                () -> c().totemWatch, () -> c().totemWatch = !c().totemWatch, Modules::totemWatch));
        m.add(new Module("death", "Todespunkt", "Wo starbst du?", "death", "Kampf",
                () -> c().death, () -> c().death = !c().death, Modules::death));
        m.add(new Module("armor", "Rüstungs-HUD", "Rüstungswerte", "armor", "HUD",
                () -> c().armor.on, () -> c().armor.on = !c().armor.on, Modules::armor));
        m.add(new Module("info", "Info-HUD", "XYZ, FPS, Ping", "info", "HUD",
                () -> c().info.on, () -> c().info.on = !c().info.on, Modules::info));
        m.add(new Module("potions", "Trank-Timer", "Restzeiten", "potion", "HUD",
                () -> c().potions.on, () -> c().potions.on = !c().potions.on, o -> widget(o, c().potions)));
        m.add(new Module("session", "Spielzeit", "Session-Uhr", "timer", "HUD",
                () -> c().session.on, () -> c().session.on = !c().session.on, o -> widget(o, c().session)));
        m.add(new Module("speed", "Tempo & Elytra", "Dein Speed", "elytra", "HUD",
                () -> c().speed.on, () -> c().speed.on = !c().speed.on, Modules::speed));
        m.add(new Module("crosshair", "Fadenkreuz", "Crosshair", "crosshair", "HUD",
                () -> c().crosshair, () -> c().crosshair = !c().crosshair, Modules::crosshair));
        m.add(new Module("hand", "Hand-Item", "Position", "hand", "Items",
                () -> c().handTweak, () -> c().handTweak = !c().handTweak, Modules::hand));
        m.add(new Module("dropped", "Dropped Items", "Größe", "dropped", "Items", null, null, Modules::dropped));
        m.add(new Module("protect", "Drop Protection", "Drop-Sperre", "protect", "Items",
                () -> c().dropProtect, () -> c().dropProtect = !c().dropProtect, Modules::protect));
        m.add(new Module("inventory", "Inventar", "Deine Kits", "inventory", "Items", null, null, Modules::inventory));
        m.add(new Module("counter", "Item-Zähler", "Für Invsee", "counter", "Items",
                () -> c().counter, () -> c().counter = !c().counter, Modules::counter));
        m.add(new Module("durability", "Haltbarkeit", "Gear-Warnung", "durability", "Items",
                () -> c().durability, () -> c().durability = !c().durability, Modules::durability));
        m.add(new Module("chatping", "Chat-Ping", "Erwähnungen", "chatping", "System",
                () -> c().chatPing, () -> c().chatPing = !c().chatPing, Modules::chatPing));
        m.add(new Module("quick", "Schnellbefehle", "1-Klick", "quick", "System",
                () -> c().quick, () -> c().quick = !c().quick, Modules::quick));
        m.add(new Module("design", "GUI-Design", "20 Designs", "design", "System", null, null, Modules::design));
        m.add(new Module("fonts", "Fonts", "17 Schriften", "fonts", "System", null, null, Modules::fonts));
        return m;
    }

    private static void widget(List<Opt> o, Config.Widget w) {
        o.add(Opt.header("Position"));
        o.add(Opt.cycle("Ecke", CORNERS, () -> w.corner, v -> w.corner = v));
        o.add(Opt.number("Abstand zur Seite", () -> w.x, v -> w.x = v, 0, 300, " px"));
        o.add(Opt.number("Abstand oben/unten", () -> w.y, v -> w.y = v, 0, 300, " px"));
        o.add(Opt.toggle("Hintergrund anzeigen", () -> w.background, v -> w.background = v));
    }

    private static void money(List<Opt> o, String label, java.util.function.LongSupplier get, java.util.function.LongConsumer set) {
        o.add(Opt.text(label, () -> String.valueOf(get.getAsLong()), s -> {
            String t = s.startsWith("0") && s.length() > 1 ? s.substring(1) : s;
            set.accept(t.isEmpty() ? 0L : Math.min(Chat.parseMoney(t), 1_000_000_000_000L));
        }));
    }

    private static Opt itemPicker(String label, Consumer<ItemStack> then) {
        return Opt.action(label, () -> {
            ZykScreen s = screen();
            if (s != null) s.pick(then);
        });
    }

    // ---------------------------------------------------------------- Handel

    private static void auction(List<Opt> o) {
        if (!Auction.running && !Auction.ended) {
            o.add(Opt.header("Angebot"));
            o.add(itemPicker("Item: " + (Auction.item.isEmpty() ? "auswählen" : Auction.item.getName().getString()), s -> Auction.item = s));
            o.add(Opt.number("Laufzeit", () -> c().auctionSeconds, v -> c().auctionSeconds = v, 10, 600, " s"));
            money(o, "Startpreis $", () -> c().startBid, v -> c().startBid = v);
            money(o, "Mindest-Erhöhung $", () -> c().minStep, v -> c().minStep = v);
            o.add(Opt.header("Regeln"));
            o.add(Opt.toggle("Stacking (Zahlungen addieren)", () -> c().stacking, v -> c().stacking = v));
            o.add(Opt.toggle("Anti-Snipe", () -> c().antiSnipe, v -> c().antiSnipe = v));
            o.add(Opt.number("Anti-Snipe greift in den letzten", () -> c().snipeWindow, v -> c().snipeWindow = v, 1, 15, " s"));
            o.add(Opt.number("Anti-Snipe Verlängerung", () -> c().extendSeconds, v -> c().extendSeconds = v, 1, 60, " s"));
            o.add(Opt.header("Anzeige"));
            o.add(Opt.toggle("Auktions-Karte im HUD", () -> c().auctionCard, v -> c().auctionCard = v));
            o.add(Opt.toggle("Auktions-Töne", () -> c().auctionSounds, v -> c().auctionSounds = v));
            o.add(Opt.number("Werbung höchstens alle", () -> c().adInterval, v -> c().adInterval = v, 5, 120, " s"));
            o.add(Opt.action("Auktion starten", Auction::start));
            return;
        }
        o.add(Opt.info(Auction.item.getName().getString() + "  |  " + (Auction.running ? Auction.left() / 1000L + "s" : "vorbei")));
        o.add(Opt.info(Auction.leader == null ? "Noch kein Gebot, ab " + Chat.money(Auction.minBid())
                : "Führt: " + Auction.leader + " mit " + Chat.money(Auction.leaderBid)));
        o.add(Opt.info("Mitmachen: /pay " + Zyk.myName()));
        if (Auction.running) {
            o.add(Opt.custom("Zeit", 10, (g, x, y, w, mx, my) -> {
                int fill = (int) (w * Math.min(1.0F, (float) Auction.left() / Auction.total));
                g.fill(x, y + 2, x + w, y + 6, 0x80000000);
                g.fill(x, y + 2, x + fill, y + 6, Ui.accent());
            }, null));
            o.add(Opt.action("Werben", Auction::advertise));
            o.add(Opt.action("Auktion beenden", Auction::finish));
        } else {
            if (Auction.leader != null) o.add(Opt.action("/tpa " + Auction.leader, () -> Zyk.command("tpa " + Auction.leader)));
            o.add(Opt.action("Neue Auktion", () -> {
                Auction.ended = false;
                Auction.item = ItemStack.EMPTY;
            }));
        }
        o.add(Opt.header("Zahlungen"));
        for (Map.Entry<String, Long> e : Auction.paid.entrySet()) {
            String n = e.getKey();
            long owed = Auction.owed(n);
            if (!Auction.running && owed > 0L) {
                o.add(Opt.action(n + ": " + Chat.money(e.getValue()) + "  [" + Chat.money(owed) + " zurückzahlen]", () -> Auction.refund(n)));
            } else {
                o.add(Opt.info(n + ": " + Chat.money(e.getValue()) + (Auction.refunded.contains(n) ? " (zurückgezahlt)" : "")));
            }
        }
    }

    private static void giveaway(List<Opt> o) {
        if (Giveaway.state == Giveaway.State.IDLE) {
            o.add(Opt.header("Einstellungen"));
            o.add(Opt.text("Codewort", () -> c().codeword, s -> c().codeword = s));
            o.add(Opt.number("Sammelzeit", () -> c().giveawaySeconds, v -> c().giveawaySeconds = v, 10, 600, " s"));
            o.add(Opt.number("Dauer der Auslosung", () -> c().rollSeconds, v -> c().rollSeconds = v, 3, 15, " s"));
            o.add(Opt.cycle("Gewinn-Art", new String[]{"Item", "Geld"}, () -> Giveaway.moneyMode ? 1 : 0, v -> Giveaway.moneyMode = v == 1));
            if (Giveaway.moneyMode) {
                o.add(Opt.text("Betrag $", () -> c().moneyPrize, s -> c().moneyPrize = s));
            } else {
                o.add(itemPicker("Gewinn-Item: " + Giveaway.prizeText(), s -> Giveaway.prize = s));
            }
            o.add(Opt.toggle("Giveaway-Karte im HUD", () -> c().giveawayCard, v -> c().giveawayCard = v));
            o.add(Opt.toggle("Gewinner im Chat ansagen", () -> c().announceWinner, v -> c().announceWinner = v));
            o.add(Opt.action("Giveaway starten", Giveaway::start));
        } else if (Giveaway.state == Giveaway.State.COLLECTING) {
            o.add(Opt.info("/msg " + Zyk.myName() + " " + c().codeword));
            o.add(Opt.info(Giveaway.prizeText() + "  |  " + Math.max(0L, (Giveaway.end - System.currentTimeMillis()) / 1000L)
                    + "s  |  " + Giveaway.names.size() + " dabei"));
            o.add(Opt.action("Jetzt auslosen", Giveaway::draw));
            for (String n : Giveaway.names) {
                o.add(Opt.custom(n, 18, (g, x, y, w, mx, my) -> {
                    Ui.card(g, x, y, w, 16, false);
                    PlayerSkinDrawer.draw(g, Giveaway.skins.get(n), x + 4, y + 2, 12);
                    Ui.label(g, n, x + 22, y + 4, Ui.theme().text());
                }, null));
            }
        } else {
            o.add(Opt.custom("Auslosung", 130, Modules::roll, null));
            if (Giveaway.state == Giveaway.State.DONE && Giveaway.winner >= 0 && Giveaway.winner < Giveaway.names.size()) {
                String win = Giveaway.names.get(Giveaway.winner);
                o.add(Opt.action("/tpa " + win, () -> Zyk.command("tpa " + win)));
                if (Giveaway.moneyMode && !Giveaway.paidOut) {
                    o.add(Opt.action("Geld auszahlen", () -> {
                        Giveaway.paidOut = true;
                        Zyk.command("pay " + win + " " + Chat.parseMoney(c().moneyPrize));
                    }));
                }
                o.add(Opt.action("Neues Giveaway", () -> Giveaway.state = Giveaway.State.IDLE));
            }
        }
    }

    private static void roll(DrawContext g, int x, int y, int w, double mx, double my) {
        int n = Giveaway.names.size();
        if (n == 0 || Giveaway.winner < 0) return;
        long now = System.currentTimeMillis();
        if (Giveaway.rollStart == 0L) {
            Giveaway.rollStart = now;
            reel = -1;
        }
        long duration = c().rollSeconds * 1000L;
        float t = Giveaway.state == Giveaway.State.DONE ? 1.0F : Math.min(1.0F, (float) (now - Giveaway.rollStart) / duration);
        int target = n * Math.max(3, 45 / n) + Giveaway.winner;
        double pos = target * (1.0 - Math.pow(1.0F - t, 4.0));
        int current = (int) Math.round(pos);
        int cx = x + w / 2;
        int cy = y + 56;
        if (Giveaway.state == Giveaway.State.ROLLING) {
            if (current != reel) {
                reel = current;
                Ui.sound("tick", 0.8F + t * 0.6F);
            }
            if (t >= 1.0F) Giveaway.finished();
        }
        Ui.card(g, x, y, w, 126, false);
        String title = t < 1.0F ? "Wer ist es?" : "GEWONNEN!";
        Ui.label(g, title, cx - Ui.width(title) / 2, y + 10, Ui.accent());
        for (int k = -3; k <= 3; k++) {
            int i = Math.floorMod(current + k, n);
            int px = cx + (int) ((current + k - pos) * 46.0);
            int size = k == 0 ? 36 : 24;
            PlayerSkinDrawer.draw(g, Giveaway.skins.get(Giveaway.names.get(i)), px - size / 2, cy - size / 2, size);
        }
        Ui.border(g, cx - 22, cy - 22, 44, 44, Ui.accent());
        String name = Giveaway.names.get(Math.floorMod(current, n));
        Ui.label(g, name, cx - Ui.width(name) / 2, cy + 30, Ui.theme().text());
        if (t >= 1.0F) {
            String prize = "Gewinn: " + Giveaway.prizeText();
            Ui.label(g, prize, cx - Ui.width(prize) / 2, cy + 46, Ui.theme().dim());
            long age = now - Giveaway.rollStart - duration;
            for (int i = 0; i < 60 && age < 3000L; i++) {
                int px = x + 4 + i * 73 % (w - 8);
                int py = y + 4 + (int) (i * 31 % 40 + age * (20 + i % 30) / 1000.0);
                if (py < y + 122) g.fill(px, py, px + 3, py + 3, 0xFF000000 | MathHelper.hsvToRgb(i % 12 / 12.0F, 0.7F, 1.0F));
            }
        }
    }

    private static void wallet(List<Opt> o) {
        o.add(Opt.info("Diese Session verdient: " + Chat.money(Trackers.sessionMoney)));
        o.add(Opt.toggle("Einblendung bei Zahlung", () -> c().walletToast, v -> c().walletToast = v));
        o.add(Opt.action("Zähler zurücksetzen", () -> Trackers.sessionMoney = 0L));
        widget(o, c().wallet);
    }

    private static void stats(List<Opt> o) {
        o.add(Opt.info(c().hideEarnings ? "Einnahmen: $ ••••••" : "Einnahmen: " + Chat.money(c().earnings)));
        o.add(Opt.toggle("Einnahmen verstecken", () -> c().hideEarnings, v -> c().hideEarnings = v));
        o.add(Opt.info("Auktionen: " + c().auctionsDone + "   Giveaways: " + c().giveawaysDone));
        o.add(Opt.toggle("Chat ins Log schreiben (Fehlersuche)", () -> c().chatDebug, v -> c().chatDebug = v));
        o.add(Opt.action("Statistik zurücksetzen", () -> {
            c().earnings = 0L;
            c().auctionsDone = 0;
            c().giveawaysDone = 0;
        }));
    }

    // ---------------------------------------------------------------- Kampf

    private static void effects(List<Opt> o) {
        String[] tabs = {"Totem Pop", "Kill", "Mace"};
        o.add(Opt.cycle("Bearbeiten", tabs, () -> effectTab, v -> effectTab = v));
        Config.Effect e = effectTab == 0 ? c().totem : effectTab == 1 ? c().kill : c().mace;
        o.add(Opt.toggle("Effekt aktiv", () -> e.on, v -> e.on = v));
        o.add(Opt.cycle("Bei Totem-Pop/Kill mit Mace", new String[]{"Nur deren Effekt", "Mace-Form, deren Farbe", "Beide"},
                () -> c().macePopMode, v -> c().macePopMode = v));
        o.add(Opt.header("Form"));
        o.add(Opt.cycle("Art", Effects.TYPES, () -> e.type, v -> e.type = v));
        o.add(Opt.slider("Größe", () -> e.size, v -> e.size = v, 0.3F, 3.0F, "%"));
        o.add(Opt.slider("Dichte", () -> e.density, v -> e.density = v, 0.3F, 2.0F, "%"));
        o.add(Opt.slider("Tempo", () -> e.speed, v -> e.speed = v, 0.3F, 2.5F, "%"));
        o.add(Opt.slider("Höhe verschieben", () -> e.height, v -> e.height = v, -1.0F, 2.0F, "%"));
        o.add(Opt.header("Farbe"));
        o.add(Opt.slider("Farbton", () -> e.hue, v -> e.hue = v, 0.0F, 1.0F, "%"));
        o.add(Opt.slider("Sättigung", () -> e.sat, v -> e.sat = v, 0.0F, 1.0F, "%"));
        o.add(Opt.slider("Helligkeit", () -> e.bri, v -> e.bri = v, 0.2F, 1.0F, "%"));
        o.add(Opt.slider("Deckkraft", () -> e.alpha, v -> e.alpha = v, 0.1F, 1.0F, "%"));
        o.add(Opt.custom("Farbvorschau", 14, (g, x, y, w, mx, my) -> g.fill(x, y, x + w, y + 12, 0xFF000000 | Effects.color(e)), null));
        o.add(Opt.toggle("Regenbogen-Farbe", () -> e.rainbow, v -> e.rainbow = v));
        o.add(Opt.toggle("Shiny (weiße Mitte)", () -> e.shiny, v -> e.shiny = v));
        o.add(Opt.action("Farbe für alle 3 Effekte übernehmen", () -> {
            for (Config.Effect other : new Config.Effect[]{c().totem, c().kill, c().mace}) {
                other.hue = e.hue;
                other.sat = e.sat;
                other.bri = e.bri;
                other.rainbow = e.rainbow;
            }
        }));
        o.add(Opt.action("In der Welt testen", () -> test(e)));
    }

    private static void test(Config.Effect e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        Vec3d pos = mc.player.getEntityPos().add(mc.player.getRotationVec(1.0F).multiply(3.0, 0.0, 3.0));
        Effects.preview(e, pos);
        mc.setScreen(null);
    }

    private static void totemPop(List<Opt> o) {
        o.add(Opt.toggle("Totem-Pop anzeigen", () -> c().totemPopShown, v -> c().totemPopShown = v));
        o.add(Opt.slider("Größe der Animation", () -> c().totemPopScale, v -> c().totemPopScale = v, 0.1F, 2.0F, "%"));
        o.add(Opt.action("Animation im Spiel testen", () -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.setScreen(null);
            mc.gameRenderer.showFloatingItem(new ItemStack(Items.TOTEM_OF_UNDYING));
        }));
        o.add(Opt.action("Welt-Effekt testen", () -> test(c().totem)));
    }

    private static void totemWatch(List<Opt> o) {
        o.add(Opt.info("Totems im Inventar: " + Trackers.totems));
        o.add(Opt.number("Warnen ab so vielen Totems", () -> c().totemWarnAt, v -> c().totemWarnAt = v, 0, 10, ""));
        o.add(Opt.toggle("Warnton", () -> c().totemWarnSound, v -> c().totemWarnSound = v));
        o.add(Opt.toggle("Roter Rand bei wenig Leben", () -> c().lowHealth, v -> c().lowHealth = v));
        o.add(Opt.number("Wenig Leben ab", () -> c().lowHealthHearts, v -> c().lowHealthHearts = v, 1, 9, " Herzen"));
        o.add(Opt.toggle("Totem-Zähler im HUD", () -> c().totemHud.on, v -> c().totemHud.on = v));
        widget(o, c().totemHud);
    }

    private static void death(List<Opt> o) {
        o.add(Opt.info(c().hasDeath ? "Letzter Tod: " + c().deathX + " " + c().deathY + " " + c().deathZ + " (" + c().deathWorld + ")"
                : "Noch kein Tod gespeichert"));
        o.add(Opt.toggle("Koordinaten in den Chat", () -> c().deathChat, v -> c().deathChat = v));
        o.add(Opt.toggle("Anzeige mit Entfernung im HUD", () -> c().deathHud, v -> c().deathHud = v));
        o.add(Opt.number("HUD-Anzeige verschwindet nach", () -> c().deathHudMinutes, v -> c().deathHudMinutes = v, 1, 30, " min"));
        o.add(Opt.action("Todespunkt löschen", () -> c().hasDeath = false));
    }

    // ---------------------------------------------------------------- HUD

    private static void armor(List<Opt> o) {
        o.add(Opt.toggle("Haltbarkeit in Prozent", () -> c().armorPercent, v -> c().armorPercent = v));
        o.add(Opt.toggle("Item in der Hand mit anzeigen", () -> c().armorHeld, v -> c().armorHeld = v));
        widget(o, c().armor);
    }

    private static void info(List<Opt> o) {
        o.add(Opt.header("Zeilen"));
        o.add(Opt.toggle("Koordinaten", () -> c().infoCoords, v -> c().infoCoords = v));
        o.add(Opt.toggle("Nether-Umrechnung", () -> c().infoNether, v -> c().infoNether = v));
        o.add(Opt.toggle("Himmelsrichtung", () -> c().infoDirection, v -> c().infoDirection = v));
        o.add(Opt.toggle("FPS", () -> c().infoFps, v -> c().infoFps = v));
        o.add(Opt.toggle("Ping", () -> c().infoPing, v -> c().infoPing = v));
        o.add(Opt.toggle("Echte Uhrzeit", () -> c().infoClock, v -> c().infoClock = v));
        widget(o, c().info);
    }

    private static void speed(List<Opt> o) {
        o.add(Opt.toggle("Nur beim Elytra-Flug", () -> c().speedOnlyElytra, v -> c().speedOnlyElytra = v));
        widget(o, c().speed);
    }

    private static void crosshair(List<Opt> o) {
        o.add(Opt.cycle("Form", new String[]{"Kreuz", "Punkt", "Kreis", "T-Form"}, () -> c().crossShape, v -> c().crossShape = v));
        o.add(Opt.number("Länge", () -> c().crossSize, v -> c().crossSize = v, 1, 15, " px"));
        o.add(Opt.number("Abstand zur Mitte", () -> c().crossGap, v -> c().crossGap = v, 0, 10, " px"));
        o.add(Opt.number("Dicke", () -> c().crossWidth, v -> c().crossWidth = v, 1, 4, " px"));
        o.add(Opt.toggle("Weiß", () -> c().crossWhite, v -> c().crossWhite = v));
        o.add(Opt.slider("Farbton", () -> c().crossHue, v -> c().crossHue = v, 0.0F, 1.0F, "%"));
        o.add(Opt.toggle("Schwarzer Umriss", () -> c().crossOutline, v -> c().crossOutline = v));
    }

    // ---------------------------------------------------------------- Items

    private static void hand(List<Opt> o) {
        o.add(Opt.cycle("Welche Hand", new String[]{"Haupthand", "Offhand"}, () -> handTab, v -> handTab = v));
        float[] v = handTab == 0 ? c().hand : c().offhand;
        o.add(Opt.slider("Größe", () -> v[0], n -> v[0] = n, 0.2F, 2.0F, "%"));
        o.add(Opt.slider("Horizontal", () -> v[1], n -> v[1] = n, -1.0F, 1.0F, "%"));
        o.add(Opt.slider("Vertikal", () -> v[2], n -> v[2] = n, -1.0F, 1.0F, "%"));
        o.add(Opt.slider("Tiefe", () -> v[3], n -> v[3] = n, -1.0F, 1.0F, "%"));
        o.add(Opt.action("Diese Hand zurücksetzen", () -> {
            v[0] = 1.0F;
            v[1] = v[2] = v[3] = 0.0F;
        }));
    }

    private static void dropped(List<Opt> o) {
        o.add(Opt.slider("Größe", () -> c().droppedScale, v -> c().droppedScale = v, 0.25F, 4.0F, "%"));
        o.add(Opt.action("Auf Normal zurücksetzen", () -> c().droppedScale = 1.0F));
    }

    private static void idList(List<Opt> o, java.util.Set<String> ids) {
        for (String id : new ArrayList<>(ids)) {
            o.add(Opt.action("Entfernen: " + id.replace("minecraft:", ""), () -> ids.remove(id)));
        }
    }

    private static void protect(List<Opt> o) {
        o.add(Opt.toggle("Hotbar komplett sperren", () -> c().hotbarLock, v -> c().hotbarLock = v));
        o.add(Opt.toggle("Alle verzauberten Items schützen", () -> c().protectEnchanted, v -> c().protectEnchanted = v));
        o.add(Opt.toggle("Auch im Inventar schützen", () -> c().protectClicks, v -> c().protectClicks = v));
        o.add(Opt.toggle("Ton beim Blocken", () -> c().protectSound, v -> c().protectSound = v));
        o.add(Opt.toggle("Chat-Meldung beim Blocken", () -> c().protectMessage, v -> c().protectMessage = v));
        o.add(Opt.header("Geschützte Items"));
        o.add(itemPicker("Item schützen", s -> c().protectedItems.add(Zyk.id(s))));
        idList(o, c().protectedItems);
    }

    private static void inventory(List<Opt> o) {
        o.add(Opt.text("Name", () -> inventoryName, s -> inventoryName = s));
        o.add(Opt.action("Aktuelles Inventar speichern", () -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && !inventoryName.isBlank()) {
                c().inventories.put(inventoryName, mc.player.getInventory().getMainStacks().stream().map(Zyk::id).toList());
            }
        }));
        for (Map.Entry<String, List<String>> e : new ArrayList<>(c().inventories.entrySet())) {
            o.add(Opt.header(e.getKey()));
            o.add(Opt.custom(e.getKey(), 80, (g, x, y, w, mx, my) -> {
                Ui.card(g, x, y, w, 78, false);
                List<String> ids = e.getValue();
                for (int i = 0; i < ids.size(); i++) {
                    ItemStack s = ZykScreen.stack(ids.get(i));
                    if (!s.isEmpty()) g.drawItem(s, x + (w - 162) / 2 + i % 9 * 18, y + 3 + i / 9 * 18);
                }
            }, null));
            o.add(Opt.action("Löschen: " + e.getKey(), () -> c().inventories.remove(e.getKey())));
        }
    }

    private static void counter(List<Opt> o) {
        o.add(Opt.cycle("Ecke", CORNERS, () -> c().counterCorner, v -> c().counterCorner = v));
        o.add(Opt.toggle("Nur Zahlen (ohne x)", () -> c().counterNumbersOnly, v -> c().counterNumbersOnly = v));
        o.add(Opt.header("Gezählte Items"));
        o.add(itemPicker("Item hinzufügen", s -> c().counted.add(Zyk.id(s))));
        idList(o, c().counted);
    }

    private static void durability(List<Opt> o) {
        o.add(Opt.number("Warnen unter", () -> c().durabilityPercent, v -> c().durabilityPercent = v, 1, 50, "%"));
        o.add(Opt.toggle("Rüstung prüfen", () -> c().durabilityArmor, v -> c().durabilityArmor = v));
        o.add(Opt.toggle("Hände prüfen", () -> c().durabilityHands, v -> c().durabilityHands = v));
        o.add(Opt.toggle("Warnton", () -> c().durabilitySound, v -> c().durabilitySound = v));
    }

    // ---------------------------------------------------------------- System

    private static void chatPing(List<Opt> o) {
        o.add(Opt.toggle("Bei meinem Namen", () -> c().pingOwnName, v -> c().pingOwnName = v));
        o.add(Opt.text("Extra-Wörter (mit Komma)", () -> c().pingWords, s -> c().pingWords = s));
        o.add(Opt.toggle("Einblendung anzeigen", () -> c().pingBanner, v -> c().pingBanner = v));
        o.add(Opt.slider("Tonhöhe", () -> c().pingPitch, v -> c().pingPitch = v, 0.5F, 2.0F, "%"));
        o.add(Opt.action("Ton testen", () -> Ui.sound("win", c().pingPitch)));
    }

    private static void quick(List<Opt> o) {
        o.add(Opt.info("Die Knöpfe erscheinen unten auf der Startseite."));
        for (int i = 0; i < c().quickCommands.size(); i++) {
            int n = i;
            o.add(Opt.header("Knopf " + (n + 1)));
            o.add(Opt.text("Name " + (n + 1), () -> c().quickNames.get(n), s -> c().quickNames.set(n, s)));
            o.add(Opt.text("Befehl " + (n + 1), () -> c().quickCommands.get(n), s -> c().quickCommands.set(n, s)));
        }
    }

    private static void design(List<Opt> o) {
        o.add(Opt.header("Design wählen: " + Ui.theme().name()));
        for (int row = 0; row < Theme.ALL.length; row += 4) {
            int first = row;
            String names = "";
            for (int i = 0; i < 4; i++) names += Theme.ALL[first + i].name() + " ";
            o.add(Opt.custom(names, 66, (g, x, y, w, mx, my) -> {
                int cw = (w - 18) / 4;
                for (int i = 0; i < 4; i++) {
                    Theme t = Theme.ALL[first + i];
                    int cx = x + i * (cw + 6);
                    boolean hover = mx >= cx && mx < cx + cw && my >= y && my < y + 62;
                    Ui.wall(g, t, cx, y, cw, 48, hover ? 1.2F : 1.0F);
                    Ui.sample(g, t, cx, y, cw);
                    g.fill(cx, y + 48, cx + cw, y + 62, t.card());
                    g.fill(cx, y + 48, cx + cw, y + 50, t.accent());
                    String name = Ui.fit(t.name(), cw - 4);
                    Ui.draw(g, name, cx + (cw - Ui.width(name)) / 2, y + 52, t.text());
                    if (c().theme == first + i) Ui.border(g, cx - 1, y - 1, cw + 2, 64, 0xFFFFFFFF);
                }
            }, (mx, my, x, y, w) -> {
                int cw = (w - 18) / 4;
                int i = (int) ((mx - x) / (cw + 6));
                if (i >= 0 && i < 4) c().theme = first + i;
            }));
        }
        o.add(Opt.header("Fenster"));
        String[] scales = {"60%", "70%", "80%", "90%", "100%", "110%", "120%", "130%", "140%"};
        o.add(Opt.cycle("GUI-Größe", scales, () -> Math.round(c().uiScale * 10.0F) - 6, v -> c().uiScale = (v + 6) / 10.0F));
        o.add(Opt.number("Karten pro Reihe", () -> c().columns, v -> c().columns = v, 3, 5, ""));
        o.add(Opt.cycle("Rahmen", Ui.FRAMES, () -> c().frameStyle, v -> c().frameStyle = v));
        o.add(Opt.cycle("Kartenform", Ui.SHAPES, () -> c().cardShape, v -> c().cardShape = v));
        o.add(Opt.slider("Karten-Deckkraft", () -> c().cardAlpha, v -> c().cardAlpha = v, 0.3F, 1.0F, "%"));
        o.add(Opt.toggle("Block-Hintergrund", () -> c().bgImage, v -> c().bgImage = v));
        o.add(Opt.slider("Hintergrund-Helligkeit", () -> c().bgBright, v -> c().bgBright = v, 0.3F, 1.5F, "%"));
        o.add(Opt.slider("Spielwelt abdunkeln", () -> c().worldDim, v -> c().worldDim = v, 0.0F, 0.8F, "%"));
        o.add(Opt.toggle("Regenbogen-Akzent", () -> c().rainbow, v -> c().rainbow = v));
        o.add(Opt.toggle("Textschatten", () -> c().textShadow, v -> c().textShadow = v));
        o.add(Opt.toggle("Modul-Beschreibungen", () -> c().descriptions, v -> c().descriptions = v));
        o.add(Opt.header("Partikel"));
        o.add(Opt.toggle("Animierte Partikel", () -> c().particles, v -> c().particles = v));
        o.add(Opt.slider("Partikel-Menge", () -> c().particleAmount, v -> c().particleAmount = v, 0.2F, 3.0F, "%"));
        o.add(Opt.slider("Partikel-Tempo", () -> c().particleSpeed, v -> c().particleSpeed = v, 0.2F, 3.0F, "%"));
        o.add(Opt.header("Ton"));
        o.add(Opt.slider("Klick-Lautstärke", () -> c().volume, v -> c().volume = v, 0.0F, 1.0F, "%"));
    }

    private static void fonts(List<Opt> o) {
        for (int row = 0; row < Ui.FONTS.length; row += 2) {
            int first = row;
            String names = Ui.FONTS[first] + (first + 1 < Ui.FONTS.length ? " " + Ui.FONTS[first + 1] : "");
            o.add(Opt.custom(names, 48, (g, x, y, w, mx, my) -> {
                int cw = (w - 6) / 2;
                for (int i = 0; i < 2 && first + i < Ui.FONTS.length; i++) {
                    int font = first + i;
                    int cx = x + i * (cw + 6);
                    boolean hover = mx >= cx && mx < cx + cw && my >= y && my < y + 44;
                    Ui.card(g, cx, y, cw, 44, hover);
                    if (c().font == font) Ui.border(g, cx, y, cw, 44, Ui.accent());
                    var tr = MinecraftClient.getInstance().textRenderer;
                    g.drawText(tr, Ui.text(Ui.FONTS[font], font), cx + 10, y + 8, Ui.accent(), false);
                    g.drawText(tr, Ui.text("AaBb ÄÖÜ 0123 $", font), cx + 10, y + 26, Ui.theme().text(), false);
                }
            }, (mx, my, x, y, w) -> {
                int i = mx >= x + (w - 6) / 2 + 6 ? 1 : 0;
                if (first + i < Ui.FONTS.length) c().font = first + i;
            }));
        }
    }
}
