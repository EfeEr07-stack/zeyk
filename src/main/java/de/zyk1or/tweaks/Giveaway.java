package de.zyk1or.tweaks;

import de.zyk1or.tweaks.gui.Ui;
import de.zyk1or.tweaks.gui.ZykScreen;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Uuids;

public class Giveaway {
   public static Giveaway.State state = Giveaway.State.IDLE;
   public static ItemStack prize = ItemStack.EMPTY;
   public static boolean moneyMode = false;
   public static boolean paidOut;
   public static long end;
   public static long rollStart;
   public static final List<String> names = new ArrayList<>();
   public static final Map<String, SkinTextures> skins = new HashMap<>();
   public static int winner = -1;
   private static boolean showPending;

   public static String prizeText() {
      if (moneyMode) {
         return Chat.money(Chat.parseMoney(Zyk.cfg.moneyPrize));
      } else {
         return prize.isEmpty() ? "kein Item" : prize.getCount() + "x " + prize.getName().getString();
      }
   }

   public static void start() {
      if (Zyk.cfg.codeword.isBlank()) {
         Zyk.msg("Codewort fehlt.");
      } else if (moneyMode ? Chat.parseMoney(Zyk.cfg.moneyPrize) > 0L : !prize.isEmpty()) {
         names.clear();
         skins.clear();
         winner = -1;
         paidOut = false;
         state = Giveaway.State.COLLECTING;
         end = System.currentTimeMillis() + Zyk.cfg.giveawaySeconds * 1000L;
      } else {
         Zyk.msg("Gewinn fehlt.");
      }
   }

   public static void message(String name, String text) {
      if (state == Giveaway.State.COLLECTING && System.currentTimeMillis() <= end) {
         if (text.trim().equalsIgnoreCase(Zyk.cfg.codeword.trim()) && !names.contains(name)) {
            PlayerListEntry e = MinecraftClient.getInstance().getNetworkHandler().getPlayerListEntry(name);
            skins.put(name, e != null ? e.getSkinTextures() : DefaultSkinHelper.getSkinTextures(Uuids.getOfflinePlayerUuid(name)));
            names.add(name);
            Ui.sound("tick", 1.5F);
         }
      }
   }

   public static void draw() {
      if (state == Giveaway.State.COLLECTING) {
         if (names.isEmpty()) {
            state = Giveaway.State.IDLE;
            Zyk.msg("Niemand hat mitgemacht.");
         } else {
            winner = new SecureRandom().nextInt(names.size());
            rollStart = 0L;
            state = Giveaway.State.ROLLING;
            showPending = true;
         }
      }
   }

   public static void finished() {
      state = Giveaway.State.DONE;
      Zyk.cfg.giveawaysDone++;
      Zyk.cfg.save();
      Ui.sound("win", 1.0F);
      if (Zyk.cfg.announceWinner && winner >= 0 && winner < names.size() && MinecraftClient.getInstance().player != null) {
         MinecraftClient.getInstance().player.networkHandler.sendChatMessage(
               "Giveaway: " + names.get(winner) + " hat " + prizeText() + " gewonnen!");
      }
   }

   public static void tick() {
      if (state == Giveaway.State.COLLECTING && System.currentTimeMillis() >= end) {
         draw();
      }

      MinecraftClient mc = MinecraftClient.getInstance();
      if (showPending && (mc.currentScreen == null || mc.currentScreen instanceof ZykScreen)) {
         showPending = false;
         mc.setScreen(new ZykScreen("giveaway"));
      }
   }

   public static enum State {
      IDLE,
      COLLECTING,
      ROLLING,
      DONE;
   }
}
