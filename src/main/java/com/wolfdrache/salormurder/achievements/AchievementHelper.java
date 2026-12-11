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

        Achievement BOW_AFTER_RANDOMKILL = new Achievement(index++, "§4Dein Tot kann ich mir leisten", List.of("Randomkille einen Spieler mit genug Emeralds im Inventar", "um direkt einen neuen Bogen zu erhalten"), Material.EMERALD, Map.of(AchievementType.BOW_AFTER_RANDOMKILL, () -> 1), 100, true);
        Achievement iWasDetective = new Achievement(index++, "§3Ich war Detective", List.of("Werde als Detective random gekillt"), Material.BOW, Map.of(AchievementType.RANDOMKILLED_AS_DETECTIVE, () -> 1), 100, true);
        Achievement iWasntMurder = new Achievement(index++, "§cIch war gar nicht Mörder??", List.of("Randomkille in einer Runde alle", "Spieler und sei der einzige Überlebende", "(mindestens 5 Spieler in der Runde)"), Material.TRIDENT, Map.of(AchievementType.WRONG_MURDER, () -> 1), 1000, true);
        Achievement reachLeaderBoard = new Achievement(index++, "§6Leaderboard erreicht", "Erreiche das Leaderboard", Material.GOLD_BLOCK, Map.of(AchievementType.POINTS, () -> statsManager.getLowestPointsForLeaderboard()), 1000);
        Achievement winn1 = new Achievement(index++, "§aErster Sieg", "Gewinne deine erste Runde", Material.DIAMOND, Map.of(AchievementType.ROUNDS_WON, () -> 1), 100);
        Achievement winn20 = new Achievement(index++, "§a20 Siege", "Gewinne 20 Runden", Material.EMERALD, Map.of(AchievementType.ROUNDS_WON, () -> 20), 100);
        Achievement winn50 = new Achievement(index++, "§a50 Siege", "Gewinne 50 Runden", Material.NETHERITE_INGOT, Map.of(AchievementType.ROUNDS_WON, () -> 50), 100);

        Achievement innoWinn10 = new Achievement(index++, "§a10 Siege als Unschuldiger", "Gewinne 10 Runden als Unschuldiger", Material.EMERALD, Map.of(AchievementType.INNOCENT_WINS, () -> 10), 100);
        Achievement innoWinn50 = new Achievement(index++, "§a50 Siege als Unschuldiger", "Gewinne 50 Runden als Unschuldiger", Material.BOW, Map.of(AchievementType.INNOCENT_WINS, () -> 50), 100);
        Achievement innoWinn100 = new Achievement(index++, "§a100 Siege als Unschuldiger", "Gewinne 100 Runden als Unschuldiger", Material.TRIDENT, Map.of(AchievementType.INNOCENT_WINS, () -> 100), 100);

        Achievement murdererWinn10 = new Achievement(index++, "§c10 Siege als Mörder", "Gewinne 10 Runden als Mörder", Material.IRON_SWORD, Map.of(AchievementType.MURDERER_WINS, () -> 10), 100);
        Achievement murdererWinn50 = new Achievement(index++, "§c50 Siege als Mörder", "Gewinne 50 Runden als Mörder", Material.DIAMOND_SWORD, Map.of(AchievementType.MURDERER_WINS, () -> 50), 100);
        Achievement murdererWinn100 = new Achievement(index++, "§c100 Siege als Mörder", "Gewinne 100 Runden als Mörder", Material.NETHERITE_SWORD, Map.of(AchievementType.MURDERER_WINS, () -> 100), 100);

        Achievement killsMurderer20 = new Achievement(index++, "§420 MörderKills", "Erziele 20 Kills als Mörder", Material.IRON_SWORD, Map.of(AchievementType.KIILS_AS_MURDER, () -> 20), 100);
        Achievement killsMurderer50 = new Achievement(index++, "§450 MörderKills", "Erziele 50 Kills als Mörder", Material.DIAMOND_SWORD, Map.of(AchievementType.KIILS_AS_MURDER, () -> 50), 100);
        Achievement killsMurderer100 = new Achievement(index++, "§4100 MörderKills", "Erziele 100 Kills als Mörder", Material.NETHERITE_SWORD, Map.of(AchievementType.KIILS_AS_MURDER, () -> 100), 100);

        Achievement killsInnocent20 = new Achievement(index++, "§420 Mörder getötet", "Töte 20x den Mörder", Material.IRON_SWORD, Map.of(AchievementType.MURDERERS_KILLED, () -> 20), 100);
        Achievement killsInnocent50 = new Achievement(index++, "§450 Mörder getötet", "Töte 50x den Mörder", Material.DIAMOND_SWORD, Map.of(AchievementType.MURDERERS_KILLED, () -> 50), 100);
        Achievement killsInnocent100 = new Achievement(index++, "§4100 Mörder getötet", "Töte 100x den Mörder", Material.NETHERITE_SWORD, Map.of(AchievementType.MURDERERS_KILLED, () -> 100), 100);

        Achievement playedRounds100 = new Achievement(index++, "§4100 Gespielte Runden", "Spiele 100 Runden", Material.EMERALD, Map.of(AchievementType.ROUNDS_PLAYED, () -> 100), 100);
        Achievement playedRounds200 = new Achievement(index++, "§4200 Gespielte Runden", "Spiele 200 Runden", Material.IRON_SWORD, Map.of(AchievementType.ROUNDS_PLAYED, () -> 200), 100);
        Achievement playedRounds500 = new Achievement(index++, "§4500 Gespielte Runden", "Spiele 500 Runden", Material.BOW, Map.of(AchievementType.ROUNDS_PLAYED, () -> 500), 100);
        Achievement playedRounds1000 = new Achievement(index++, "§41.000 Gespielte Runden", "Spiele 1.000 Runden", Material.TRIDENT, Map.of(AchievementType.ROUNDS_PLAYED, () -> 1000), 100);

        Achievement foundClues1000 = new Achievement(index++, "§a1.000 Emeralds gefunden", "Sammle 1.000 Emeralds", Material.EMERALD_ORE, Map.of(AchievementType.CLUES, () -> 1000), 100);
        Achievement foundClues2500 = new Achievement(index++, "§a2.500 Emeralds gefunden", "Sammle 2.500 Emeralds", Material.DEEPSLATE_EMERALD_ORE, Map.of(AchievementType.CLUES, () -> 2500), 100);
        Achievement foundClues5000 = new Achievement(index++, "§a5.000 Emeralds gefunden", "Sammle 5.000 Emeralds", Material.EMERALD, Map.of(AchievementType.CLUES, () -> 5000), 100);
        Achievement foundClues10000 = new Achievement(index++, "§a10.000 Emeralds gefunden", "Sammle 10.000 Emeralds", Material.EMERALD_BLOCK, Map.of(AchievementType.CLUES, () -> 10000), 100);

        achievementCategory = achievementService.registerAchievementCategory("SailorsMurder", Material.TRIDENT, "§3§lSailors§c§lMurder", Set.of(AchievementType.values()));

        achievementService.registerAchievement(BOW_AFTER_RANDOMKILL, achievementCategory);
        achievementService.registerAchievement(iWasDetective, achievementCategory);
        achievementService.registerAchievement(iWasntMurder, achievementCategory);
        achievementService.registerAchievement(reachLeaderBoard, achievementCategory);
        achievementService.registerAchievement(winn1, achievementCategory);
        achievementService.registerAchievement(winn20, achievementCategory);
        achievementService.registerAchievement(winn50, achievementCategory);
        achievementService.registerAchievement(innoWinn10, achievementCategory);
        achievementService.registerAchievement(innoWinn50, achievementCategory);
        achievementService.registerAchievement(innoWinn100, achievementCategory);
        achievementService.registerAchievement(murdererWinn10, achievementCategory);
        achievementService.registerAchievement(murdererWinn50, achievementCategory);
        achievementService.registerAchievement(murdererWinn100, achievementCategory);
        achievementService.registerAchievement(killsMurderer20, achievementCategory);
        achievementService.registerAchievement(killsMurderer50, achievementCategory);
        achievementService.registerAchievement(killsMurderer100, achievementCategory);
        achievementService.registerAchievement(killsInnocent20, achievementCategory);
        achievementService.registerAchievement(killsInnocent50, achievementCategory);
        achievementService.registerAchievement(killsInnocent100, achievementCategory);
        achievementService.registerAchievement(playedRounds100, achievementCategory);
        achievementService.registerAchievement(playedRounds200, achievementCategory);
        achievementService.registerAchievement(playedRounds500, achievementCategory);
        achievementService.registerAchievement(playedRounds1000, achievementCategory);

        achievementService.registerAchievement(foundClues1000, achievementCategory);
        achievementService.registerAchievement(foundClues2500, achievementCategory);
        achievementService.registerAchievement(foundClues5000, achievementCategory);
        achievementService.registerAchievement(foundClues10000, achievementCategory);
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
