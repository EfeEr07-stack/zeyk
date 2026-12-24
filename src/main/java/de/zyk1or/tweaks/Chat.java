package de.zyk1or.tweaks;

import de.zyk1or.tweaks.gui.Ui;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Chat {
    public static void handle(String raw) {
        if (!Zyk.cfg.modEnabled) return;
        String line = raw.replaceAll("§.", "").trim();
        if (line.startsWith("[Zyk1or]")) return;
        if (Zyk.cfg.chatDebug) System.out.println("[Zyk1or-Chat] " + line);

        Matcher m = match(Zyk.cfg.paymentPatterns, line);
        if (m != null) {
            long amount = parseMoney(m.group("amount"));
            if (amount > 0L) {
                Trackers.sessionMoney += amount;
                if (Zyk.cfg.walletToast && Zyk.cfg.wallet.on) {
                    Trackers.banner("+" + money(amount) + " von " + m.group("name"), 0xFF6CE58A);
                }
                Auction.payment(m.group("name"), amount);
            }
            return;
        }
        m = match(Zyk.cfg.messagePatterns, line);
        if (m != null) Giveaway.message(m.group("name"), m.group("text"));
        ping(line);
    }

    /** Meldet, wenn jemand dich oder eines deiner Wörter erwähnt. */
    private static void ping(String line) {
        if (!Zyk.cfg.chatPing) return;
        String lower = line.toLowerCase(Locale.ROOT);
        String me = Zyk.myName().toLowerCase(Locale.ROOT);
        // Eigene Nachrichten beginnen meist mit dem eigenen Namen vor dem ersten Doppelpunkt.
        int split = Math.max(lower.indexOf(':'), lower.indexOf('»'));
        if (split > 0 && lower.substring(0, split).contains(me)) return;
        String text = split > 0 ? lower.substring(split + 1) : lower;
        boolean hit = Zyk.cfg.pingOwnName && text.contains(me);
        for (String word : Zyk.cfg.pingWords.split(",")) {
            String w = word.trim().toLowerCase(Locale.ROOT);
            if (!w.isEmpty() && text.contains(w)) hit = true;
        }
        if (hit) {
            Ui.sound("win", Zyk.cfg.pingPitch);
            if (Zyk.cfg.pingBanner) Trackers.banner("Du wurdest erwähnt!", 0xFF7AD7FF);
        }
    }

   private static Matcher match(List<String> patterns, String line) {
      for (String p : patterns) {
         try {
            Matcher m = Pattern.compile(p).matcher(line);
            if (m.find()) {
               return m;
            }
         } catch (Exception ignored) {
         }
      }

      return null;
   }

   public static long parseMoney(String s) {
      s = s.trim().toLowerCase(Locale.ROOT);
      if (s.isEmpty()) {
         return 0L;
      } else {
         long factor = switch (s.charAt(s.length() - 1)) {
            case 'b' -> 1000000000L;
            case 'k' -> 1000L;
            case 'm' -> 1000000L;
            default -> 1L;
         };

         try {
            return factor > 1L
               ? Math.round(Double.parseDouble(s.substring(0, s.length() - 1).replace(',', '.')) * factor)
               : Long.parseLong(s.replaceAll("[.,]\\d{1,2}$", "").replaceAll("[.,]", ""));
         } catch (NumberFormatException ignored) {
            return 0L;
         }
      }
   }

   public static String money(long v) {
      return "$" + String.format(Locale.GERMANY, "%,d", v);
   }
}
