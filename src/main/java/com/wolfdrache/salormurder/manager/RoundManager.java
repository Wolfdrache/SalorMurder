package com.wolfdrache.salormurder.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.gamemodes.roundManagement.IRound;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.murderknifes.api.MurderKnifesAPI;
import com.wolfdrache.party.api.PartyService;
import com.wolfdrache.salormurder.SalorMurder;
import com.wolfdrache.salormurder.achievements.AchievementHelper;
import com.wolfdrache.salormurder.achievements.AchievementTracker;
import com.wolfdrache.salormurder.helper.MessageHelper;
import com.wolfdrache.salormurder.helper.TabHelper;
import com.wolfdrache.salormurder.items.NavItems;
import com.wolfdrache.salormurder.models.MapSM;
import com.wolfdrache.salormurder.models.PlayerSM;
import com.wolfdrache.salormurder.models.RoundSM;
import com.wolfdrache.salormurder.models.ConfigModes.Coins;
import com.wolfdrache.salormurder.models.ConfigModes.Time;
import com.wolfdrache.salormurder.models.PlayerSM.PlayerMode;
import com.wolfdrache.salormurder.models.PlayerSM.Role;
import com.wolfdrache.salormurder.models.PlayerStats;
import com.wolfdrache.salormurder.models.RoundSM.RoundMode;
import com.wolfdrache.salormurder.timer.BowTimer;
import com.wolfdrache.salormurder.timer.RoundTimer;
import com.wolfdrache.salormurder.ui.RoundScoreBoard;
import com.wolfdrache.serverapi.gamemodes.GameService;

public class RoundManager {
    private final PartyService partyService;
    private final GameService gameService;
    private final RoundService roundService;
    private final MurderKnifesAPI murderKnifes;
    
    private final MapManager mapManager;
    private final StatsManager statsManager;
    private final CoinManager coinManager;
    private final FileManager fileManager;
    
    private JoinSignManager joinSignManager;
    private RoundTimer roundTimer;
    private BowTimer bowTimer;

    public final Location waitingLobby;

    private final List<RoundSM> rounds = new ArrayList<>();
    private final Map<Player, RoundSM> activePlayers = new HashMap<>();

    public final List<Player> joiningPlayers = new ArrayList<>();

    public RoundManager(MurderKnifesAPI murderKnifes, MapManager mapManager, StatsManager statsManager, CoinManager coinManager, FileManager fileManager) {
        this.partyService = ApiService.getPartyService();
        this.gameService = ApiService.getGameService();
        this.roundService = ApiService.getRoundService();
        this.murderKnifes = murderKnifes;
        this.mapManager = mapManager;
        this.statsManager = statsManager;
        this.coinManager = coinManager;
        this.fileManager = fileManager;

        this.waitingLobby = fileManager.getLobbyLocation();

        createAllRounds();

        roundService.registerPluginData(SalorMurder.getInstance(), Material.TRIDENT, "§3§lSailors§c§lMurder");
        for (RoundSM round : rounds) {
            roundService.registerRound(round, Material.TRIDENT, SalorMurder.getInstance());
        }
        roundService.registerEditFunction(this::editRound, SalorMurder.getInstance());
        roundService.registerSaveFunction(this::saveRound, SalorMurder.getInstance());
        roundService.registerJoinFunction(this::joinRoundS, SalorMurder.getInstance());
        roundService.registerLeaveFunction(this::leaveRound, SalorMurder.getInstance());
    }

    public void setExtras(JoinSignManager joinSignManager, RoundTimer roundTimer, BowTimer bowTimer) {
        this.joinSignManager = joinSignManager;
        this.roundTimer = roundTimer;
        this.bowTimer = bowTimer;
    }

    private void createAllRounds() {
        List<MapSM> maps = mapManager.getMaps();
        for (MapSM map : maps) {
            rounds.add(new RoundSM(map));
        }
    }

    public void joinRoundS(Player player, IRound iRound) {
        if (!(iRound instanceof RoundSM round)) return;
        joinPlayer(player, round, true);
    }

    public void joinPlayer(Player player, RoundSM round, boolean checkParty) {
        if (checkParty) {
            if (round.mode == RoundMode.WAITING) {
                doPartyJoin(player, round);
                return;
            }
        }
        if (gameService.isPlayingAnyGame(player)) {
            if (activePlayers.get(player) == round) return;
            gameService.leaveCurrentGame(player);
        }
        joiningPlayers.add(player);
        if (round.mode == RoundMode.WAITING && round.hasFreeSlot()) {
            if (!round.hasPlayers()) {
                round.time = fileManager.getTime(Time.LOBBY);
                roundTimer.startTimer(round);
            }
            player.teleport(waitingLobby);
            round.addPlayer(player);
            activePlayers.put(player, round);
            giveRoleItems(player);
            joinSignManager.updateSign(round);
            MessageHelper.playerJoinRound(player, round);
            roundService.registerPlayerToRound(player, round, SalorMurder.getGameCategory());
            givePlayerWaitingAttributes(player);
            player.setGameMode(GameMode.ADVENTURE);
            if (round.map.dolphin >= 1) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, Integer.MAX_VALUE, round.map.dolphin - 1, false, false, false));
            }
            return;
        } else if (round.mode == RoundMode.STARTING || round.mode == RoundMode.RUNNING) {
            player.teleport(round.map.world.getSpawnLocation());
            if (round.map.dolphin >= 1) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, Integer.MAX_VALUE, round.map.dolphin - 1, false, false, false));
            }
            round.addPlayer(player);
            activePlayers.put(player, round);
            giveRoleItems(player);
            givePlayerSpectatorAttributes(player);
            MessageHelper.playerSpectateRound(player, round);
            roundService.registerPlayerToRound(player, round, SalorMurder.getGameCategory());
            player.setGameMode(GameMode.ADVENTURE);
            return;
        }
        joiningPlayers.remove(player);
    }
    
    private void doPartyJoin(Player player, RoundSM round) {
        if (partyService.isInParty(player)) {
            if (partyService.isPartyLeader(player)) {
                List<Player> partyMembers = partyService.getPartyMembers(player);
                for (Player partyMember : partyMembers) {
                    joinPlayer(partyMember, round, false);
                }
                return;
            }
        }
        joinPlayer(player, round, false);
    }

    public void leaveRound(Player player, IRound iRound) {
        if (!(iRound instanceof RoundSM)) return;
        leavePlayer(player, true);
    }

    public void leavePlayer(Player player, boolean tp) {
        if (!activePlayers.containsKey(player)) return;
        RoundSM round = activePlayers.get(player);
        PlayerSM playerSM = round.players.get(player);
        RoundScoreBoard.removeScoreBoard(round);
        round.players.remove(player);
        activePlayers.remove(player);
        MessageHelper.playerLeaveRound(player, round);
        roundService.removePlayerFromRound(player);
        TabHelper.showPlayerToAll(round, player);
        if (tp) {
            player.teleport(fileManager.getLeaveLocation());
        }
        givePlayerNormalAttributes(player);
        player.removePotionEffect(PotionEffectType.DOLPHINS_GRACE);
        player.setInvulnerable(true);
        if (round.mode == RoundMode.WAITING) {
            joinSignManager.updateSign(round);
            if (round.players.isEmpty()) {
                roundTimer.stopTimer(round);
                mapManager.unloadWorld(round.map);
            }
        } else if (round.mode == RoundMode.STARTING || round.mode == RoundMode.RUNNING) {
            if (playerSM.mode == PlayerMode.PLAYING) {
                for (Player otherPlayer : round.players.keySet()) {
                    AchievementTracker tracker = AchievementHelper.getPlayerAchievementTracker(otherPlayer);
                    if (tracker != null) {
                        tracker.neededRandomKillsInRound--;
                    }
                }
                PlayerStats playerStats = statsManager.getPlayerStats(player);
                playerStats.addLoss(playerSM.role);
                bowTimer.stopBowTimer(player);
                checkEndRound(round);
                AchievementHelper.updateAchievementProgress(player, 0, AchievementHelper.AchievementType.ROUNDS_PLAYED);
            }
        }
        AchievementHelper.removePlayerAchievementTracker(player);
    }

    public boolean enoughPlayersToStart(RoundSM round) {
        return round.players.size() >= fileManager.getMinPlayers();
    }

    public void startCommand(RoundSM round) {
        if (enoughPlayersToStart(round) && round.time > 6) {
            round.time = 6; 
        }
    }

    public void startRound(RoundSM round) {
        World world = mapManager.getOrLoadWorld(round.map);
        mapManager.addWorldToMap(round.map, world);
        round.time = fileManager.getTime(Time.BEFORE_START);
        round.mode = RoundMode.STARTING;
        SalorMurder.callRoundUpdateEvent(round, RoundMode.STARTING);
        joinSignManager.replaceRoundSign(round);
        spawnPlayer(round);
    }

    private void endRound(RoundSM round) {
        round.mode = RoundMode.ENDING;
        SalorMurder.callRoundUpdateEvent(round, RoundMode.ENDING);
        round.time = fileManager.getTime(Time.END);
        bowTimer.stopTimerRound(round);
        announceWinner(round);
        round.removeAllLootChests();
        TabHelper.showAllPlayersRound(round);
        for (Player player : round.players.keySet()) {
            PlayerSM playerSM = round.players.get(player);
            playerSM.mode = PlayerMode.ENDING;
            givePlayerWaitingAttributes(player);
            giveRoleItems(player);
            AchievementHelper.updateAchievementProgress(player, 0, AchievementHelper.AchievementType.ROUNDS_PLAYED);
        }
    }

    public void resetRound(RoundSM round) {
        for (Player player : new ArrayList<>(round.players.keySet())) {
            leavePlayer(player, true);
        }
        round.removeAllLootChests();
        bowTimer.stopTimerRound(round);
        round.mode = RoundMode.WAITING;
        SalorMurder.callRoundUpdateEvent(round, RoundMode.WAITING);
        round.time = fileManager.getTime(Time.LOBBY);
        round.murderer = null;
        round.detective = null;
        mapManager.unloadWorld(round.map);
        roundTimer.stopTimer(round);
        joinSignManager.giveRoundToSign(round);
        statsManager.updateLeaderboard();
    }

    private void announceWinner(RoundSM round) {
        Role winningRole = null;
        for (Player player : round.players.keySet()) {
            PlayerSM playerSM = round.players.get(player);
            if (playerSM.mode != PlayerMode.PLAYING) continue;
            if (playerSM.role == Role.MURDERER) {
                winningRole = Role.MURDERER;
            } else {
                winningRole = Role.INNOCENT;
            }
            break;
        }

        if (winningRole != null) {
            String message;
            String murderReveal = "§cDer Mörder war: " + (round.murderer != null ? Helper.getPlayerRankName(round.murderer) : "Unbekannt");
            if (winningRole == Role.MURDERER) {
                message = "§cDer Mörder hat gewonnen!";
            } else {
                message = "§aDie Unschuldigen haben gewonnen!";
            }
            for (Player player : round.players.keySet()) {
                MessageHelper.sendTitle(player, message, murderReveal);
                MessageHelper.sendMessage(player, message);
                MessageHelper.sendMessage(player, murderReveal);
                PlayerSM playerSM = round.players.get(player);
                if (playerSM.mode == PlayerMode.PLAYING && playerSM.role.inno == winningRole.inno) {
                    PlayerStats playerStats = statsManager.getPlayerStats(player);
                    playerStats.addWin(winningRole);
                    coinManager.giveCoins(player, winningRole == Role.MURDERER ? Coins.MURDER_WIN : Coins.INNO_WIN);
                    AchievementHelper.updateAchievementProgress(player, 1, winningRole.inno ? AchievementHelper.AchievementType.INNOCENT_WINS : AchievementHelper.AchievementType.MURDERER_WINS);
                    AchievementHelper.updateAchievementProgress(player, 1, AchievementHelper.AchievementType.ROUNDS_WON);

                    if (winningRole.inno) {
                        AchievementTracker tracker = AchievementHelper.getPlayerAchievementTracker(player);
                        if (tracker != null) {
                            if (tracker.hasReachedNeededRandomKills()) {
                                AchievementHelper.updateAchievementProgress(player, 1, AchievementHelper.AchievementType.WRONG_MURDER);
                            }
                        }
                    }
                }
            }
        }
    }

    private void checkEndRound(RoundSM round) {
        boolean hasMurderer = false;
        boolean hasInnocent = false;
        for (PlayerSM playerSM : round.players.values()) {
            if (playerSM.mode != PlayerMode.PLAYING) continue;
            if (playerSM.role == Role.MURDERER) hasMurderer = true;
            if (playerSM.role == Role.INNOCENT || playerSM.role == Role.DETECTIVE) hasInnocent = true;
        }
        if (!hasMurderer || !hasInnocent) {
            endRound(round);
        }
    }

    private void spawnPlayer(RoundSM round) {
        List<Location> spawnPoints = new ArrayList<>(round.map.spawnpoints);
        List<Player> players = new ArrayList<>(round.players.keySet());
        int murderIndex = ThreadLocalRandom.current().nextInt(players.size());
        Player murderer = players.get(murderIndex);
        round.murderer = murderer;
        players.remove(murderer);
        PlayerSM murdererSM = round.players.get(murderer);
        murdererSM.role = Role.MURDERER;

        int detectiveIndex = ThreadLocalRandom.current().nextInt(players.size());
        Player detective = players.get(detectiveIndex);
        PlayerSM detectiveSM = round.players.get(detective);
        detectiveSM.role = Role.DETECTIVE;
        round.detective = detective;
        players.add(murderer);

        for (Player player : players) {
            Location spawnLocation = spawnPoints.get(ThreadLocalRandom.current().nextInt(spawnPoints.size()));
            player.teleport(spawnLocation);
            PlayerSM playerSM = round.players.get(player);
            if (playerSM.role == null) playerSM.role = Role.INNOCENT;
            playerSM.mode = PlayerMode.PLAYING;
            spawnPoints.remove(spawnLocation);
            givePlayerNormalAttributes(player);
            giveRoleItems(player);
            player.setGameMode(GameMode.ADVENTURE);
            if (playerSM.role != Role.MURDERER) {
                AchievementHelper.initializePlayerAchievementTracker(player, round.players.size() - 2);
            }
        }
        MessageHelper.sendRoleTitle(round);
    }

    public void giveRoleItems(Player player) {
        PlayerInventory inventory = player.getInventory();
        inventory.clear();
        RoundSM round = activePlayers.get(player);
        PlayerSM playerSM = round.players.get(player);
        switch (playerSM.mode) {
            case WAITING:
                inventory.setItem(4, NavItems.knifeSelectorItem);
                inventory.setItem(8, NavItems.leaveItem);
                break;
            case PLAYING:
                switch (playerSM.role) {
                    case MURDERER:
                        ItemStack knife = murderKnifes.getKnife(player);
                        inventory.setItem(4, knife);
                        break;
                    case DETECTIVE:
                        inventory.setItem(0, NavItems.bowItem);
                        if (round.mode == RoundMode.RUNNING) {
                            inventory.setItem(8, NavItems.arrowItem);
                        } else {
                            inventory.setItem(8, NavItems.arrowCooldownItem);
                        }
                        break;
                    case INNOCENT:
                        break;
                }
                break;
            case SPECTATING:
                inventory.setItem(4, NavItems.spectatorTpItem);
                inventory.setItem(8, NavItems.leaveItem);
                break;
            case ENDING:
                inventory.setItem(8, NavItems.leaveItem);
                break;
            case EDIT:
                break;
        }
    }

    public List<RoundSM> getRoundsByMode(RoundMode mode) {
        List<RoundSM> roundsByMode = new ArrayList<>();
        for (RoundSM round : rounds) {
            if (round.mode == mode) {
                roundsByMode.add(round);
            }
        }
        return roundsByMode;
    }

    public RoundSM getRoundByPlayer(Player player) {
        return activePlayers.get(player);
    }

    public RoundSM getRoundByName(String name) {
        if (name.equals("@r")) {
            return getRandomRoundByMode(RoundMode.WAITING);
        }
        for (RoundSM round : rounds) {
            if (round.map.name.equalsIgnoreCase(name)) {
                return round;
            }
        }
        return null;
    }

    public RoundSM getRoundByLocation(Location location) {
        for (RoundSM round : rounds) {
            if (round.map != null && round.map.world != null &&round.map.world.equals(location.getWorld())) {
                return round;
            }
        }
        return null;
    }

    private RoundSM getRandomRoundByMode(RoundMode mode) {
        List<RoundSM> roundsByMode = getRoundsByMode(mode);
        if (roundsByMode.isEmpty()) {
            return null;
        }
        return roundsByMode.get(ThreadLocalRandom.current().nextInt(roundsByMode.size()));
    }

    public void killPlayer(Player player, RoundSM round) {
        if (round == null || !round.players.containsKey(player)) return;
        if (round.mode != RoundMode.RUNNING) return;
        PlayerSM playerSM = round.players.get(player);
        if (playerSM.mode != PlayerMode.PLAYING) return;
        PlayerStats stats = statsManager.getPlayerStats(player);
        if (playerSM.role == Role.MURDERER) {
            stats.roundsLostMurderer++;
        } else {
            stats.roundsLostInnocent++;
        }
        for (Player p : round.players.keySet()) {
            p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);
        }
        player.damage(1);
        player.setVelocity(new Vector());
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 10, 1, false, false, false));
        playerSM.mode = PlayerMode.SPECTATING;
        givePlayerSpectatorAttributes(player);
        ItemStack tridentCost = fileManager.getTridentCost();
        round.addLootChest(player.getLocation(), player, tridentCost);
        bowTimer.stopBowTimer(player);
        giveRoleItems(player);
        checkEndRound(round);
    }

    public List<RoundSM> getRounds() {
        return new ArrayList<>(rounds);
    }

    public void playerLootChest(RoundSM round, Player player, Location location) {
        round.playerLootChest(player, location);
        checkPlayerGetTrident(player, round, false);
    }

    public boolean checkPlayerGetTrident(Player player, RoundSM round, boolean afterRandomKill) {
        if (player.getInventory().contains(Material.BOW)) return true;
        ItemStack tridentCost = fileManager.getTridentCost();

        PlayerSM playerSM = round.players.get(player);
        if (playerSM.hasRandomKilled) {
            tridentCost.setAmount((int) (tridentCost.getAmount() * 1.5));
        }

        if (tridentCost != null && player.getInventory().containsAtLeast(tridentCost, tridentCost.getAmount())) {
            player.getInventory().removeItem(tridentCost);
            player.getInventory().setItem(0, NavItems.bowItem);
            player.getInventory().setItem(8, NavItems.arrowItem);
            if (afterRandomKill) {
                AchievementHelper.updateAchievementProgress(player, 1, AchievementHelper.AchievementType.BOW_AFTER_RANDOMKILL);
            }
            return true;
        } else {
            assert tridentCost != null;
            int missingAmount = tridentCost.getAmount() - player.getInventory().all(tridentCost.getType()).values().stream().mapToInt(ItemStack::getAmount).sum();
            if (missingAmount > 0) {
                String clueMessage = "Du brauchst noch " + missingAmount + " " + tridentCost.getType().name().toLowerCase() + ", um den Bogen zu erhalten.";
                MessageHelper.sendMessage(player, clueMessage);
            }
        }
        return false;
    }

    public void givePlayerWaitingAttributes(Player player) {
        player.setInvisible(false);
        player.setInvulnerable(true);
        player.setCollidable(false);
        player.setAllowFlight(false);
        player.setFlying(false);
    }
    public void givePlayerSpectatorAttributes(Player player) {
        player.setInvisible(true);
        player.setInvulnerable(true);
        player.setCollidable(false);
        player.setAllowFlight(true);
        player.setFlying(true);
    }
    public void givePlayerNormalAttributes(Player player) {
        player.setInvisible(false);
        player.setInvulnerable(false);
        player.setCollidable(true);
        player.setFlying(false);
        if (player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE) {
            player.setAllowFlight(false);
        }
    }

    public void stopRound(RoundSM round) {
        round.mode = RoundMode.ENDING;
        for (Player player : new ArrayList<>(round.players.keySet())) {
            leavePlayer(player, true);
            MessageHelper.sendMessage(player, "§cDie Runde wurde gestoppt.");
        }
        resetRound(round);
    }

    public void editRound(Player player, IRound iRound) {
        if (!(iRound instanceof RoundSM round)) return;
        if (gameService.isPlayingAnyGame(player)) {
            gameService.leaveCurrentGame(player);
        }
        if (round.mode != RoundMode.EDIT) {
            stopRound(round);
            round.mode = RoundMode.EDIT;
            SalorMurder.callRoundUpdateEvent(round, RoundMode.EDIT);
            World world = mapManager.getOrLoadWorld(round.map);
            mapManager.addWorldToMap(round.map, world);
            joinSignManager.replaceRoundSign(round);
        }
        player.teleport(round.map.world.getSpawnLocation());
        activePlayers.put(player, round);
        round.addPlayer(player);
        player.setGameMode(GameMode.CREATIVE);
        player.getInventory().clear();
    }

    public void saveRound(IRound iRound) {
        if (!(iRound instanceof RoundSM round)) return;
        if (round.mode == RoundMode.EDIT) {
            for (Player player : new ArrayList<>(round.players.keySet())) {
                leavePlayer(player, true);
                MessageHelper.sendMessage(player, "§aDie Map wurde gespeichert.");
            }
            mapManager.saveWorld(round.map);
            resetRound(round);
        }
    }

    public void unloadAllRounds() {
        for (RoundSM round : rounds) {
            if (round.mode == RoundMode.EDIT) {
                saveRound(round);
            } else {
                stopRound(round);
            }
        }
    }
}
