package de.zyk1or.tweaks;

import de.zyk1or.tweaks.gui.Ui;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

public class Auction {
   public static ItemStack item = ItemStack.EMPTY;
   public static boolean running;
   public static boolean ended;
   public static long end;
   public static long total;
   public static long leaderBid;
   public static String leader;
   public static final Map<String, Long> paid = new LinkedHashMap<>();
   public static final Set<String> refunded = new HashSet<>();
   private static boolean warned;
   private static long lastAd;

   public static void start() {
      if (item.isEmpty()) {
         Zyk.msg("Wähl zuerst ein Item aus.");
      } else {
         paid.clear();
         refunded.clear();
         leader = null;
         leaderBid = 0L;
         warned = false;
         ended = false;
         running = true;
         total = Zyk.cfg.auctionSeconds * 1000L;
         end = System.currentTimeMillis() + total;
      }
   }

   public static long left() {
      return Math.max(0L, end - System.currentTimeMillis());
   }

   public static long minBid() {
      return leader == null ? Zyk.cfg.startBid : leaderBid + Math.max(1L, Zyk.cfg.minStep);
   }

   public static void payment(String name, long amount) {
      if (running) {
         if (left() == 0L) {
            finish();
         } else {
            long sum = paid.merge(name, amount, Long::sum);
            long bid = Zyk.cfg.stacking ? sum : amount;
            if (bid >= minBid()) {
               leader = name;
               leaderBid = bid;
               if (Zyk.cfg.auctionSounds) Ui.sound("tick", 1.2F);
               if (Zyk.cfg.antiSnipe && left() <= Zyk.cfg.snipeWindow * 1000L) {
                  end = end + Zyk.cfg.extendSeconds * 1000L;
                  total = Math.max(total, left());
               }
            }
         }
      }
   }

   public static void tick() {
      if (running) {
         if (!warned && !MinecraftClient.getInstance().player.getInventory().contains(item)) {
            warned = true;
            Zyk.msg("§cAchtung: Das Auktions-Item ist nicht mehr in deinem Inventar!");
         }

         if (left() == 0L) {
            finish();
         }
      }
   }

   public static void finish() {
      if (running) {
         running = false;
         ended = true;
         Zyk.cfg.auctionsDone++;
         if (leader != null) {
            Zyk.cfg.earnings = Zyk.cfg.earnings + leaderBid;
         }

         Zyk.cfg.save();
         if (Zyk.cfg.auctionSounds) Ui.sound("win", 1.0F);
         Zyk.msg(leader == null ? "Auktion vorbei, kein gültiges Gebot." : "Auktion vorbei! " + leader + " gewinnt mit " + Chat.money(leaderBid));
      }
   }

   public static long owed(String name) {
      return refunded.contains(name) ? 0L : paid.getOrDefault(name, 0L) - (name.equals(leader) ? leaderBid : 0L);
   }

   public static void refund(String name) {
      long o = owed(name);
      if (!running && o > 0L) {
         refunded.add(name);
         Zyk.command("pay " + name + " " + o);
      }
   }

   public static void advertise() {
      if (running && System.currentTimeMillis() - lastAd >= Zyk.cfg.adInterval * 1000L) {
         lastAd = System.currentTimeMillis();
         MinecraftClient.getInstance().player.networkHandler.sendChatMessage("Auktion: " + item.getName().getString() + " | ab " + Chat.money(minBid()) + " | mitmachen: /pay " + Zyk.myName() + " <Betrag>");
      }
   }
}
