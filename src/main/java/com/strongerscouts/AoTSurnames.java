package com.strongerscouts;

import java.util.List;

public class AoTSurnames {
   public static final List<String> SURNAMES = List.of(
      "Ackerman",
      "Arlert",
      "Azumabito",
      "Blouse",
      "Braun",
      "Dok",
      "Finger",
      "Forster",
      "Fritz",
      "Galliard",
      "Grice",
      "Hoover",
      "Kirstein",
      "Kruger",
      "Ksaver",
      "Leonhart",
      "Lenz",
      "Pixis",
      "Ral",
      "Reiss",
      "Sadies",
      "Smith",
      "Springer",
      "Tybur",
      "Yeager",
      "Zacharias"
   );
   public static final List<String> NAME_SUGGESTIONS = List.of(
      "Klaus", "Viktor", "Lukas", "Erich", "Cedric", "Tobias", "Ronald", "Kurt", "Wilhelm", "Conrad", "Felix", "Maxim"
   );

   public static boolean isValidSurname(String surname) {
      if (surname == null) {
         return false;
      } else {
         for (String s : SURNAMES) {
            if (s.equalsIgnoreCase(surname)) {
               return true;
            }
         }

         return false;
      }
   }

   public static String getExactSurname(String surname) {
      if (surname == null) {
         return "Yeager";
      } else {
         for (String s : SURNAMES) {
            if (s.equalsIgnoreCase(surname)) {
               return s;
            }
         }

         return "Yeager";
      }
   }

   public static String getClanDescription(String surname) {
      if (surname == null) {
         return "Citizen Clan";
      } else {
         String var1 = surname.toLowerCase();

         return switch (var1) {
            case "ackerman" -> "Awakened Titan-combat lineage";
            case "fritz", "reiss" -> "Ancient Royal bloodline of Eldia";
            case "tybur" -> "Warhammer Titan Noble Dynasty";
            case "yeager" -> "Attack & Founder Titan lineage";
            case "arlert" -> "Colossal Titan strategic lineage";
            case "braun" -> "Armored Titan warrior lineage";
            case "leonhart" -> "Female Titan combat lineage";
            case "galliard", "grice" -> "Jaw Titan agile lineage";
            case "finger" -> "Cart Titan stamina lineage";
            case "smith" -> "Survey Corps command lineage";
            case "zoe" -> "Military research & tech lineage";
            case "azumabito" -> "Hizuru Eastern Clan nobility";
            case "pixis" -> "Wall Garrison defense leadership";
            case "dok" -> "Military Police interior leadership";
            case "zacharias" -> "Elite scout tracking lineage";
            case "blouse" -> "Dauper forest hunter lineage";
            case "kirstein" -> "Trost district leadership lineage";
            case "springer" -> "Ragako district scout lineage";
            case "forster" -> "Yeagerist loyalist lineage";
            default -> "Paradis Island Citizen family";
         };
      }
   }

   public static boolean isFounder(String account) {
      return "Charlotteere".equalsIgnoreCase(account);
   }

   public static boolean canSelect(String s, String account, Bloodline blood) {
      if (!isValidSurname(s)) return false;
      if (s.equalsIgnoreCase("Fritz")) return isFounder(account);
      if (s.equalsIgnoreCase("Ackerman")) return blood == Bloodline.ACKERMAN;
      if (blood == Bloodline.ACKERMAN) return false;
      boolean royal = s.equalsIgnoreCase("Reiss") || s.equalsIgnoreCase("Tybur") || s.equalsIgnoreCase("Azumabito");
      return royal == (blood == Bloodline.ROYAL);
   }

   public static String lockReason(String s, Bloodline blood) {
      if (s.equals("Fritz")) return "§6\ud83d\udd12 Founder Only";
      if (s.equals("Ackerman")) return "§c\ud83d\udd12 Only Ackermans can choose this";
      if (blood == Bloodline.ACKERMAN) return "§c\ud83d\udd12 Ackermans are bound to the Ackerman lineage";
      if (blood == Bloodline.ROYAL) return "§c\ud83d\udd12 Royals must choose Reiss, Tybur, or Azumabito";
      return "§c\ud83d\udd12 Only Royals can choose this";
   }

   public static float cmToScale(int cm) {
      return Math.max(160, Math.min(200, cm)) / 180.0F;
   }

   public static String imperial(int cm) {
      int total = (int)Math.round(cm / 2.54);
      return total / 12 + "'" + total % 12 + "\"";
   }
}
