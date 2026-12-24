package de.zyk1or.tweaks;

import de.zyk1or.tweaks.gui.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Alles, was pro Tick beobachtet wird: Totems, Haltbarkeit, Tod, Banner. */
public class Trackers {
    public static final long sessionStart = System.currentTimeMillis();
    public static int totems;
    public static long sessionMoney;
    public static String banner = "";
    public static int bannerColor;
    public static long bannerUntil;
    private static boolean wasDead;
    private static int lastTotems = -1;
    private static long nextDurabilityCheck;

    public static void banner(String text, int color) {
        banner = text;
        bannerColor = color;
        bannerUntil = System.currentTimeMillis() + 3000L;
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        Config c = Zyk.cfg;

        int count = 0;
        for (ItemStack s : p.getInventory().getMainStacks()) {
            if (s.isOf(Items.TOTEM_OF_UNDYING)) count += s.getCount();
        }
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) count += p.getOffHandStack().getCount();
        totems = count;

        boolean dead = p.isDead();
        if (c.modEnabled && c.totemWatch && !dead && lastTotems > c.totemWarnAt && count <= c.totemWarnAt) {
            banner("Nur noch " + count + " Totem" + (count == 1 ? "" : "s") + "!", 0xFFFF5555);
            if (c.totemWarnSound) Ui.sound("tick", 0.7F);
        }
        lastTotems = count;

        if (dead && !wasDead && c.modEnabled && c.death && mc.world != null) {
            c.hasDeath = true;
            c.deathX = (int) Math.floor(p.getX());
            c.deathY = (int) Math.floor(p.getY());
            c.deathZ = (int) Math.floor(p.getZ());
            c.deathWorld = mc.world.getRegistryKey().getValue().getPath();
            c.deathTime = System.currentTimeMillis();
            c.save();
            if (c.deathChat) Zyk.msg("Gestorben bei §e" + c.deathX + " " + c.deathY + " " + c.deathZ + " §7(" + c.deathWorld + ")");
        }
        wasDead = dead;

        long now = System.currentTimeMillis();
        if (c.modEnabled && c.durability && !dead && now >= nextDurabilityCheck) {
            nextDurabilityCheck = now + 1000L;
            EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < slots.length; i++) {
                if (i < 2 ? !c.durabilityHands : !c.durabilityArmor) continue;
                ItemStack s = p.getEquippedStack(slots[i]);
                if (s.isDamageable() && percent(s) <= c.durabilityPercent) {
                    banner(s.getName().getString() + ": " + percent(s) + "%", 0xFFFFAA00);
                    if (c.durabilitySound) Ui.sound("tick", 0.5F);
                    nextDurabilityCheck = now + 20000L;
                    break;
                }
            }
        }
    }

    public static int percent(ItemStack s) {
        return s.getMaxDamage() <= 0 ? 100 : 100 * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage();
    }
}
