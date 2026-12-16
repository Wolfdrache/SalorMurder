package com.wolfdrache.salormurder.achievements;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.wolfdrache.serverapi.ApiService;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.wolfdrache.salormurder.manager.StatsManager;
import com.wolfdrache.serverapi.achievements.Achievement;
import com.wolfdrache.serverapi.achievements.Achievement.IAchievementType;
import com.wolfdrache.serverapi.achievements.AchievementCategory;
import com.wolfdrache.serverapi.achievements.AchievementService;
import org.jetbrains.annotations.Nullable;

public class AchievementHelper {
    private static StatsManager statsManager;

    public enum AchievementType implements IAchievementType {
        BOW_AFTER_RANDOMKILL(null),
        RANDOMKILLED_AS_DETECTIVE(null),
        WRONG_MURDER(null),
        POINTS (p -> statsManager.getPlayerStats(p).getPoints()),
        ROUNDS_WON (p -> statsManager.getPlayerStats(p).getRoundsWon()),
        MURDERER_WINS(p -> statsManager.getPlayerStats(p).roundsWonMurderer),
        INNOCENT_WINS(p -> statsManager.getPlayerStats(p).roundsWonInnocent),
        KIILS_AS_MURDER(p -> statsManager.getPlayerStats(p).getKillsAsMurderer()),
        MURDERERS_KILLED(p -> statsManager.getPlayerStats(p).murderersKilled),
        ROUNDS_PLAYED(p -> statsManager.getPlayerStats(p).getRoundsPlayed()),
        CLUES (null);

        private final @Nullable Function<OfflinePlayer, Integer> syncFunction;

        AchievementType(@Nullable Function<OfflinePlayer, Integer> syncFunction) {
            this.syncFunction = syncFunction;
        }
        @Override
        public String getName() {
            return name();
        }
        @Override 
        public @Nullable Function<OfflinePlayer, Integer> getSyncFunction() {
            return syncFunction;
        }
    }

    public static AchievementCategory achievementCategory;

    public static void setStatics(StatsManager statsManager) {
        AchievementService achievementService = ApiService.getAchievementService();
        AchievementHelper.statsManager = statsManager;
        int index = 1;

        Achievement BOW_AFTER_RANDOMKILL = new Achievement(index++, "§4Dein Tot kann ich mir leisten", List.of("Randomkille einen Spieler mit genug Emeralds im Inventar", "um direkt einen neuen Bogen zu erhalten"), Material.BOW, Map.of(AchievementType.BOW_AFTER_RANDOMKILL, () -> 1), 75, true);
        Achievement iWasDetective = new Achievement(index++, "§3Ich war Detective", List.of("Werde als Detective random gekillt"), Material.CROSSBOW, Map.of(AchievementType.RANDOMKILLED_AS_DETECTIVE, () -> 1), 50, true);
        Achievement iWasntMurder = new Achievement(index++, "§cIch war gar nicht Mörder??", List.of("Randomkille in einer Runde alle", "Spieler und sei der einzige Überlebende", "(mindestens 5 Spieler in der Runde)"), Material.TRIDENT, Map.of(AchievementType.WRONG_MURDER, () -> 1), 1500, true);
        Achievement reachLeaderBoard = new Achievement(index++, "§6Leaderboard erreicht", List.of("Erreiche das Leaderboard", "mit mindestens 3.000 Punkten"), Material.END_CRYSTAL, Map.of(AchievementType.POINTS, () -> Math.max(statsManager.getLowestPointsForLeaderboard(), 3000)), 1000);

        Achievement winn1 = new Achievement(index++, "§aErster Sieg", "Gewinne deine erste Runde", Material.GOLD_INGOT, Map.of(AchievementType.ROUNDS_WON, () -> 1), 15);
        Achievement winn100 = new Achievement(index++, "§a100 Siege", "Gewinne 100 Runden", Material.DIAMOND, Map.of(AchievementType.ROUNDS_WON, () -> 100), 250);
        Achievement winn250 = new Achievement(index++, "§a250 Siege", "Gewinne 250 Runden", Material.EMERALD, Map.of(AchievementType.ROUNDS_WON, () -> 250), 500);
        Achievement winn500 = new Achievement(index++, "§a500 Siege", "Gewinne 500 Runden", Material.NETHERITE_INGOT, Map.of(AchievementType.ROUNDS_WON, () -> 500), 1000);
        Achievement winn1000 = new Achievement(index++, "§a1.000 Siege", "Gewinne 1.000 Runden", Material.AMETHYST_CLUSTER, Map.of(AchievementType.ROUNDS_WON, () -> 1000), 2500);

        Achievement innoWinn100 = new Achievement(index++, "§aIch überlebe!", "Gewinne 100 Runden als Unschuldiger", Material.EMERALD, Map.of(AchievementType.INNOCENT_WINS, () -> 100), 350);
        Achievement innoWinn500 = new Achievement(index++, "§a500 unschuldige Siege", "Gewinne 500 Runden als Unschuldiger", Material.BOW, Map.of(AchievementType.INNOCENT_WINS, () -> 500), 1200);
        Achievement innoWinn1000 = new Achievement(index++, "§aIch bin unsterblich!", "Gewinne 1.000 Runden als Unschuldiger", Material.TRIDENT, Map.of(AchievementType.INNOCENT_WINS, () -> 1000), 2500);

        Achievement murdererWinn100 = new Achievement(index++, "§c100 Siege als Mörder", "Gewinne 100 Runden als Mörder", Material.IRON_SWORD, Map.of(AchievementType.MURDERER_WINS, () -> 100), 350);
        Achievement murdererWinn500 = new Achievement(index++, "§c500 Siege als Mörder", "Gewinne 500 Runden als Mörder", Material.DIAMOND_SWORD, Map.of(AchievementType.MURDERER_WINS, () -> 500), 1200);
        Achievement murdererWinn1000 = new Achievement(index++, "§c1.000 Siege als Mörder", "Gewinne 1.000 Runden als Mörder", Material.NETHERITE_SWORD, Map.of(AchievementType.MURDERER_WINS, () -> 1000), 2500);

        Achievement killsMurderer100 = new Achievement(index++, "§4100 MörderKills", "Erziele 100 Kills als Mörder", Material.IRON_SWORD, Map.of(AchievementType.KIILS_AS_MURDER, () -> 100), 200);
        Achievement killsMurderer250 = new Achievement(index++, "§4250 MörderKills", "Erziele 250 Kills als Mörder", Material.GOLDEN_SWORD, Map.of(AchievementType.KIILS_AS_MURDER, () -> 250), 500);
        Achievement killsMurderer500 = new Achievement(index++, "§4500 MörderKills", "Erziele 500 Kills als Mörder", Material.DIAMOND_SWORD, Map.of(AchievementType.KIILS_AS_MURDER, () -> 500), 1000);
        Achievement killsMurderer1000 = new Achievement(index++, "§41.000 MörderKills", "Erziele 1.000 Kills als Mörder", Material.NETHERITE_SWORD, Map.of(AchievementType.KIILS_AS_MURDER, () -> 1000), 1500);

        Achievement killsInnocent100 = new Achievement(index++, "§410 Mörder getötet", "Töte 100x den Mörder", Material.IRON_SPEAR, Map.of(AchievementType.MURDERERS_KILLED, () -> 100), 200);
        Achievement killsInnocent250 = new Achievement(index++, "§4Du tötest mich nicht!", "Töte 250x den Mörder", Material.GOLDEN_SPEAR, Map.of(AchievementType.MURDERERS_KILLED, () -> 250), 500);
        Achievement killsInnocent500 = new Achievement(index++, "§4500 Mörder getötet", "Töte 500x den Mörder", Material.DIAMOND_SPEAR, Map.of(AchievementType.MURDERERS_KILLED, () -> 500), 1000);
        Achievement killsInnocent1000 = new Achievement(index++, "§41.000 Mörder getötet", "Töte 1.000x den Mörder", Material.NETHERITE_SPEAR, Map.of(AchievementType.MURDERERS_KILLED, () -> 1000), 1000);

        Achievement playedRounds250 = new Achievement(index++, "§4250 Gespielte Runden", "Spiele 250 Runden", Material.EMERALD, Map.of(AchievementType.ROUNDS_PLAYED, () -> 250), 100);
        Achievement playedRounds500 = new Achievement(index++, "§4500 Gespielte Runden", "Spiele 500 Runden", Material.IRON_SWORD, Map.of(AchievementType.ROUNDS_PLAYED, () -> 500), 250);
        Achievement playedRounds1000 = new Achievement(index++, "§41.000 Gespielte Runden", "Spiele 1.000 Runden", Material.BOW, Map.of(AchievementType.ROUNDS_PLAYED, () -> 1000), 500);
        Achievement playedRounds2000 = new Achievement(index++, "§42.000 Gespielte Runden", "Spiele 2.000 Runden", Material.TRIDENT, Map.of(AchievementType.ROUNDS_PLAYED, () -> 2000), 750);

        Achievement foundClues1000 = new Achievement(index++, "§a1.000 Emeralds gefunden", "Sammle 1.000 Emeralds", Material.EMERALD_ORE, Map.of(AchievementType.CLUES, () -> 1000), 250);
        Achievement foundClues2500 = new Achievement(index++, "§a2.500 Emeralds gefunden", "Sammle 2.500 Emeralds", Material.DEEPSLATE_EMERALD_ORE, Map.of(AchievementType.CLUES, () -> 2500), 750);
        Achievement foundClues5000 = new Achievement(index++, "§a5.000 Emeralds gefunden", "Sammle 5.000 Emeralds", Material.EMERALD, Map.of(AchievementType.CLUES, () -> 5000), 1250);
        Achievement foundClues10000 = new Achievement(index++, "§a10.000 Emeralds gefunden", "Sammle 10.000 Emeralds", Material.EMERALD_BLOCK, Map.of(AchievementType.CLUES, () -> 10000), 2000);

        achievementCategory = achievementService.registerAchievementCategory("SailorsMurder", Material.TRIDENT, "§3§lSailors§c§lMurder", Set.of(AchievementType.values()));

        achievementService.registerAchievement(winn1, achievementCategory);
        achievementService.registerAchievement(winn100, achievementCategory);
        achievementService.registerAchievement(winn250, achievementCategory);
        achievementService.registerAchievement(winn500, achievementCategory);
        achievementService.registerAchievement(winn1000, achievementCategory);
        achievementService.registerAchievement(innoWinn100, achievementCategory);
        achievementService.registerAchievement(innoWinn500, achievementCategory);
        achievementService.registerAchievement(innoWinn1000, achievementCategory);
        achievementService.registerAchievement(murdererWinn100, achievementCategory);
        achievementService.registerAchievement(murdererWinn500, achievementCategory);
        achievementService.registerAchievement(murdererWinn1000, achievementCategory);
        achievementService.registerAchievement(playedRounds250, achievementCategory);
        achievementService.registerAchievement(playedRounds2000, achievementCategory);
        achievementService.registerAchievement(playedRounds500, achievementCategory);
        achievementService.registerAchievement(playedRounds1000, achievementCategory);
        achievementService.registerAchievement(foundClues1000, achievementCategory);
        achievementService.registerAchievement(foundClues2500, achievementCategory);
        achievementService.registerAchievement(foundClues5000, achievementCategory);
        achievementService.registerAchievement(foundClues10000, achievementCategory);
        achievementService.registerAchievement(killsMurderer100, achievementCategory);
        achievementService.registerAchievement(killsMurderer250, achievementCategory);
        achievementService.registerAchievement(killsMurderer500, achievementCategory);
        achievementService.registerAchievement(killsMurderer1000, achievementCategory);
        achievementService.registerAchievement(killsInnocent100, achievementCategory);
        achievementService.registerAchievement(killsInnocent250, achievementCategory);
        achievementService.registerAchievement(killsInnocent500, achievementCategory);
        achievementService.registerAchievement(killsInnocent1000, achievementCategory);
        achievementService.registerAchievement(BOW_AFTER_RANDOMKILL, achievementCategory);
        achievementService.registerAchievement(iWasDetective, achievementCategory);
        achievementService.registerAchievement(iWasntMurder, achievementCategory);
        achievementService.registerAchievement(reachLeaderBoard, achievementCategory);
    }

    public static void updateAchievementProgress(Player player, int progress, AchievementType type) {
        ApiService.getAchievementService().updateAchievementTypeProgress(player, achievementCategory, type, progress);
    }

    private static final Map<Player, AchievementTracker> playerAchievementTrackers = new HashMap<>();
    public static AchievementTracker getPlayerAchievementTracker(Player player) {
        return playerAchievementTrackers.get(player);
    }
    public static void initializePlayerAchievementTracker(Player player, int neededRandomKillsInRound) {
        if (!playerAchievementTrackers.containsKey(player)) {
            playerAchievementTrackers.put(player, new AchievementTracker(neededRandomKillsInRound));
        }
    }
    public static void removePlayerAchievementTracker(Player player) {
        playerAchievementTrackers.remove(player);
    }
}
