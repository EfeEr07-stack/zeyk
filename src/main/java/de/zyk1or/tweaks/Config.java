package de.zyk1or.tweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/** Alle Einstellungen. Die alten Feldnamen aus 1.2.0 bleiben, damit die bisherige Config weiter lädt. */
public class Config {
    public boolean modEnabled = true;

    // Design
    public int theme = 0;
    public int font = 0;
    public float uiScale = 1.0F;
    public float volume = 0.7F;
    public boolean particles = true;
    public float particleAmount = 1.0F;
    public float particleSpeed = 1.0F;
    public boolean bgImage = true;
    public float bgBright = 1.0F;
    public float cardAlpha = 0.85F;
    public float worldDim = 0.35F;
    public int frameStyle = 0;   // 0 = passend zum Design
    public int cardShape = 0;    // 0 = passend zum Design
    public boolean rainbow = false;
    public boolean descriptions = true;
    public int columns = 4;
    public boolean textShadow = true;

    // Effekte
    public Effect totem = new Effect();
    public Effect kill = new Effect();
    public Effect mace = new Effect();
    /** Mace-Pop: 0 = nur Totem-Effekt, 1 = Mace-Form in Totem-Farbe, 2 = beide Effekte. */
    public int macePopMode = 0;

    // Totem-Pop Animation
    public float totemPopScale = 1.0F;
    public boolean totemPopShown = true;

    // Items
    public float[] hand = {1.0F, 0.0F, 0.0F, 0.0F};
    public float[] offhand = {1.0F, 0.0F, 0.0F, 0.0F};
    public boolean handTweak = true;
    public float droppedScale = 1.0F;

    // Drop-Schutz
    public boolean dropProtect = true;
    public boolean hotbarLock = false;
    public boolean protectEnchanted = false;
    public boolean protectClicks = true;
    public boolean protectSound = true;
    public boolean protectMessage = true;
    public Set<String> protectedItems = new LinkedHashSet<>();

    // Zähler / Inventar
    public boolean counter = true;
    public int counterCorner = 0;
    public boolean counterNumbersOnly = false;
    public Set<String> counted = new LinkedHashSet<>(List.of(
            "minecraft:totem_of_undying", "minecraft:end_crystal", "minecraft:golden_apple"));
    public Map<String, List<String>> inventories = new LinkedHashMap<>();

    // Auktion / Giveaway
    public int auctionSeconds = 40;
    public int extendSeconds = 16;
    public int snipeWindow = 3;
    public int adInterval = 15;
    public long startBid = 2L;
    public long minStep = 1L;
    public boolean stacking = true;
    public boolean antiSnipe = true;
    public boolean auctionCard = true;
    public boolean auctionSounds = true;
    public int giveawaySeconds = 60;
    public int rollSeconds = 7;
    public String codeword = "zyk";
    public String moneyPrize = "1000";
    public boolean giveawayCard = true;
    public boolean announceWinner = false;

    public long earnings = 0L;
    public int auctionsDone = 0;
    public int giveawaysDone = 0;
    public boolean hideEarnings = true;
    public boolean chatDebug = false;

    // HUD-Module
    public Widget armor = new Widget(false, 2, 4, 40);
    public boolean armorPercent = true;
    public boolean armorHeld = true;
    public Widget info = new Widget(false, 0, 4, 4);
    public boolean infoCoords = true;
    public boolean infoNether = true;
    public boolean infoDirection = true;
    public boolean infoFps = true;
    public boolean infoPing = true;
    public boolean infoClock = true;
    public Widget potions = new Widget(false, 1, 4, 4);
    public Widget session = new Widget(false, 1, 4, 90);
    public boolean sessionClock = true;
    public Widget speed = new Widget(false, 3, 4, 40);
    public boolean speedOnlyElytra = false;
    public Widget wallet = new Widget(false, 3, 4, 70);
    public boolean walletToast = true;

    public boolean totemWatch = false;
    public Widget totemHud = new Widget(true, 2, 4, 110);
    public int totemWarnAt = 1;
    public boolean totemWarnSound = true;
    public boolean lowHealth = true;
    public int lowHealthHearts = 4;

    public boolean durability = false;
    public int durabilityPercent = 10;
    public boolean durabilityArmor = true;
    public boolean durabilityHands = true;
    public boolean durabilitySound = true;

    public boolean death = false;
    public boolean deathChat = true;
    public boolean deathHud = true;
    public int deathHudMinutes = 5;
    public boolean hasDeath = false;
    public int deathX;
    public int deathY;
    public int deathZ;
    public String deathWorld = "";
    public long deathTime;

    public boolean chatPing = false;
    public boolean pingOwnName = true;
    public String pingWords = "";
    public boolean pingBanner = true;
    public float pingPitch = 1.0F;

    public boolean quick = true;
    public List<String> quickNames = new ArrayList<>(List.of("Spawn", "Home", "AH", "Shop", "Geld", "TPA ja"));
    public List<String> quickCommands = new ArrayList<>(List.of("spawn", "home", "ah", "shop", "money", "tpaccept"));

    public boolean crosshair = false;
    public int crossShape = 0;
    public int crossSize = 5;
    public int crossGap = 2;
    public int crossWidth = 1;
    public float crossHue = 0.33F;
    public boolean crossWhite = false;
    public boolean crossOutline = true;

    public List<String> paymentPatterns = new ArrayList<>(List.of(
            "^\\[HugoSMP\\]\\s*(?<name>\\.?\\w{2,16}) hat dir \\$\\s?(?<amount>[\\d.,]+[kKmMbB]?) (?:gezahlt|überwiesen|gesendet|gegeben)",
            "^\\[HugoSMP\\]\\s*Du hast \\$\\s?(?<amount>[\\d.,]+[kKmMbB]?) von (?<name>\\.?\\w{2,16}) (?:erhalten|bekommen)",
            "^\\[HugoSMP\\]\\s*You (?:have )?received \\$\\s?(?<amount>[\\d.,]+[kKmMbB]?) from (?<name>\\.?\\w{2,16})"));
    public List<String> messagePatterns = new ArrayList<>(List.of(
            "^\\[?(?:MSG|PM)\\]?\\s*\\[?(?<name>\\.?\\w{2,16})\\s*(?:->|→|»|➜)\\s*(?:[Dd]ir|[Mm]ir|[Dd]u|me)\\]?\\s*[:»]?\\s*(?<text>.+)$",
            "^\\[?(?<name>\\.?\\w{2,16})\\s*(?:->|→|➜)\\s*(?:[Dd]ir|[Mm]ir|[Dd]u|me)\\]?\\s*[:»]?\\s*(?<text>.+)$",
            "^(?<name>\\.?\\w{2,16}) (?:whispers to you|flüstert dir(?: zu)?): (?<text>.+)$"));

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("zyk1or.json");
    }

    public static Config load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null) {
                    c.repair();
                    return c;
                }
            }
        } catch (Exception e) {
            System.err.println("[Zyk1or] Config kaputt: " + e);
        }
        return new Config();
    }

    /** Fängt von Hand kaputt bearbeitete Werte ab. */
    private void repair() {
        Config d = new Config();
        if (hand == null || hand.length != 4) hand = d.hand;
        if (offhand == null || offhand.length != 4) offhand = d.offhand;
        if (quickNames == null || quickCommands == null || quickNames.size() != 6 || quickCommands.size() != 6) {
            quickNames = d.quickNames;
            quickCommands = d.quickCommands;
        }
        frameStyle = Math.floorMod(frameStyle, 3);
        cardShape = Math.floorMod(cardShape, 3);
        uiScale = Math.max(0.6F, Math.min(1.4F, uiScale));
        columns = Math.max(3, Math.min(5, columns));
    }

    public void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[Zyk1or] Speichern fehlgeschlagen: " + e);
        }
    }

    public static class Effect {
        public boolean on = true;
        public boolean shiny = true;
        public int type = 0;
        public float size = 1.0F;
        public float density = 1.0F;
        public float speed = 1.0F;
        public float hue = 0.72F;
        public float sat = 0.45F;
        public float bri = 1.0F;
        public float alpha = 1.0F;
        public float height = 0.0F;
        public boolean rainbow = false;
    }

    public static class Widget {
        public boolean on;
        /** 0 oben links, 1 oben rechts, 2 unten links, 3 unten rechts. */
        public int corner;
        public int x;
        public int y;
        public boolean background = true;

        public Widget() {
        }

        public Widget(boolean on, int corner, int x, int y) {
            this.on = on;
            this.corner = corner;
            this.x = x;
            this.y = y;
        }
    }
}
