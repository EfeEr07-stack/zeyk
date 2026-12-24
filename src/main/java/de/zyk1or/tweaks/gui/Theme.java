package de.zyk1or.tweaks.gui;

/**
 * Ein GUI-Design, komplett aus Texturen des Spiels gebaut.
 * frame/wall: Blöcke für Rahmen und Hintergrund. canopy/hanging/sitting: Deko am Rahmen ("" = keine).
 * flyer/frames: fliegende Partikel (frames = 0 heißt nur ein Bild). lights: blinkende Lichterkette.
 */
public record Theme(String name, int card, int hover, int accent, int text, int dim,
                    String frame, String wall, int wallTint, String canopy, String hanging, String sitting,
                    String flyer, int frames, int flyerTint, Motion motion, boolean lights) {

    public enum Motion {
        FALL, RISE, WANDER, DRIFT, RAIN
    }

    public static final Theme[] ALL = {
            new Theme("Weihnachten", 0xFF1B3325, 0xFF2A4A36, 0xFFFF5A5A, 0xFFFFFFFF, 0xFFBFD6C4,
                    "spruce_log", "spruce_planks", 0x8C6A66, "snow", "", "spruce_sapling",
                    "particle/generic_", 8, 0xFFFFFF, Motion.FALL, true),
            new Theme("Halloween", 0xFF201226, 0xFF36204A, 0xFFFF8C1A, 0xFFFFF0DC, 0xFFC4A8D6,
                    "dark_oak_log", "deepslate_tiles", 0x75608A, "", "cobweb", "jack_o_lantern",
                    "particle/soul_", 11, 0xFFFFFF, Motion.RISE, false),
            new Theme("Kirschblüte", 0xFF4A2436, 0xFF6A3650, 0xFFFF9EC0, 0xFFFFF4F8, 0xFFF0C4D8,
                    "cherry_log", "cherry_planks", 0x8A6672, "cherry_leaves", "pink_petals", "pink_petals",
                    "particle/cherry_", 12, 0xFFFFFF, Motion.FALL, false),
            new Theme("Gletscher", 0xFF14364F, 0xFF205070, 0xFF8FE3FF, 0xFFFFFFFF, 0xFFB4D6EC,
                    "packed_ice", "blue_ice", 0x4C6C9C, "snow", "", "powder_snow",
                    "particle/generic_", 8, 0xDFF6FF, Motion.FALL, false),
            new Theme("Nether", 0xFF2E0F0F, 0xFF4C1A16, 0xFFFF9A2E, 0xFFFFE9D6, 0xFFD39C8C,
                    "nether_bricks", "netherrack", 0x80605C, "shroomlight", "crimson_roots", "crimson_roots",
                    "particle/lava", 0, 0xFFFFFF, Motion.RISE, false),
            new Theme("Das End", 0xFF1C1230, 0xFF301F50, 0xFFD59CFF, 0xFFF5EDFF, 0xFFAC98CC,
                    "purpur_block", "end_stone", 0x3C3458, "", "chorus_flower", "chorus_flower",
                    "particle/generic_", 8, 0xC070FF, Motion.RISE, false),
            new Theme("Tiefsee", 0xFF083848, 0xFF105268, 0xFF3FF0C8, 0xFFE8FFFF, 0xFF93C8D4,
                    "dark_prismarine", "sand", 0x2C6480, "", "tube_coral_fan", "brain_coral",
                    "particle/bubble", 0, 0xFFFFFF, Motion.RISE, false),
            new Theme("Synthwave", 0xFF210F45, 0xFF38196B, 0xFFFF4FD0, 0xFF9FF6FF, 0xFFC09AE0,
                    "purple_concrete", "black_concrete", 0x9060C0, "glowstone", "", "amethyst_cluster",
                    "particle/generic_", 8, 0xFF4FD0, Motion.RISE, true),
            new Theme("Glühwürmchen", 0xFF122A18, 0xFF1F4428, 0xFFD9FF6A, 0xFFF0FFE8, 0xFF9CC4A8,
                    "moss_block", "dark_oak_planks", 0x506850, "flowering_azalea_leaves", "", "red_mushroom",
                    "particle/firefly", 0, 0xFFFFFF, Motion.WANDER, false),
            new Theme("Wüste", 0xFF5A341E, 0xFF7C4A2A, 0xFFFFE08A, 0xFFFFF6E4, 0xFFF0C9A4,
                    "cut_sandstone", "sandstone", 0x8A7058, "", "dead_bush", "cactus_side",
                    "particle/generic_", 8, 0xF0D090, Motion.DRIFT, false),
            new Theme("Weltraum", 0xFF141828, 0xFF232A48, 0xFFFFB45E, 0xFFEFF3FF, 0xFF9AA6D0,
                    "polished_blackstone_bricks", "black_concrete", 0x9090C0, "", "amethyst_cluster", "amethyst_cluster",
                    "particle/glitter_", 8, 0xFFFFFF, Motion.WANDER, false),
            new Theme("Lapislazuli", 0xFF10306A, 0xFF1A4896, 0xFFFFFFFF, 0xFFE4F1FF, 0xFF9DC0EC,
                    "lapis_block", "blue_concrete", 0x7080A0, "", "", "",
                    "particle/glint", 0, 0xBFE0FF, Motion.WANDER, false),
            new Theme("Birkenhain", 0xFF3C3A28, 0xFF56533A, 0xFFC8E86A, 0xFFFFFBEA, 0xFFCFC9A8,
                    "birch_log", "birch_planks", 0x706A58, "", "dandelion", "poppy",
                    "particle/cherry_", 12, 0xA8D850, Motion.FALL, false),
            new Theme("Arcade", 0xFF12121F, 0xFF202038, 0xFF5DFF7A, 0xFFFFFFFF, 0xFF9090B8,
                    "crying_obsidian", "black_concrete", 0x606080, "redstone_lamp_on", "", "",
                    "particle/note", 0, 0x5DFF7A, Motion.RISE, true),
            new Theme("Verlies", 0xFF242128, 0xFF38333E, 0xFFFFB03A, 0xFFEDE8E0, 0xFFA8A0B0,
                    "stone_bricks", "cobbled_deepslate", 0x6C6870, "", "cobweb", "torch",
                    "particle/flame", 0, 0xFFFFFF, Motion.RISE, false),
            new Theme("Polarnacht", 0xFF0E1E36, 0xFF17325A, 0xFF5CFFC0, 0xFFF0FBFF, 0xFF92AFD0,
                    "blue_ice", "deepslate", 0x405878, "snow", "", "spruce_sapling",
                    "particle/glitter_", 8, 0x5CFFC0, Motion.DRIFT, false),
            new Theme("Schatzkammer", 0xFF382808, 0xFF523C10, 0xFFFFD23F, 0xFFFFF4CC, 0xFFCBAE72,
                    "gold_block", "barrel_side", 0x685840, "raw_gold_block", "", "gold_block",
                    "item/gold_nugget", 0, 0xFFFFFF, Motion.FALL, false),
            new Theme("Herbst", 0xFF46220F, 0xFF663318, 0xFFFFB238, 0xFFFFF0DA, 0xFFE0B292,
                    "oak_log", "oak_planks", 0x705440, "jack_o_lantern", "brown_mushroom", "red_mushroom",
                    "particle/cherry_", 12, 0xFF8A20, Motion.FALL, false),
            new Theme("Regenstadt", 0xFF161E2E, 0xFF252F4A, 0xFF62D8FF, 0xFFEAF2FF, 0xFF8E9CB8,
                    "deepslate_bricks", "deepslate", 0x505C78, "", "", "sea_pickle",
                    "particle/drip_fall", 0, 0x80C0FF, Motion.RAIN, true),
            new Theme("Zuckerland", 0xFF6E2C52, 0xFF90406C, 0xFFFF9AD0, 0xFFFFF2F8, 0xFFF4BEDC,
                    "white_wool", "pink_concrete", 0xA890A0, "pink_wool", "pink_tulip", "cake_side",
                    "item/sweet_berries", 0, 0xFFFFFF, Motion.FALL, true),
    };
}
