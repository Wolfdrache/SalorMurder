package com.wolfdrache.salormurder;

import com.wolfdrache.salormurder.helper.MessageHelper;
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.coins.CoinService;
import com.wolfdrache.serverapi.gamemodes.GameCmdCategory;
import com.wolfdrache.serverapi.gamemodes.GmLeaderboardCommand;
import com.wolfdrache.serverapi.gamemodes.GmStatsCommand;
import com.wolfdrache.serverapi.gamemodes.roundManagement.IRound;
import com.wolfdrache.serverapi.gamemodes.roundManagement.IRoundMode;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundStatusUpdateEvent;
import com.wolfdrache.serverapi.reports.ReportCategory;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import com.wolfdrache.murderknifes.api.MurderKnifesAPI;
import com.wolfdrache.party.api.PartyService;
import com.wolfdrache.salormurder.achievements.AchievementHelper;
import com.wolfdrache.salormurder.achievements.AchievementTracker;
import com.wolfdrache.salormurder.commands.*;
import com.wolfdrache.salormurder.listener.*;
import com.wolfdrache.salormurder.manager.*;
import com.wolfdrache.salormurder.timer.*;
import com.wolfdrache.salormurder.ui.*;
import com.wolfdrache.serverapi.achievements.AchievementService;
import com.wolfdrache.serverapi.gamemodes.GameService;
import com.wolfdrache.serverapi.reports.ReportService;

public class SalorMurder extends JavaPlugin {
    private static SalorMurder instance;
    private static GameCmdCategory gameCategory;

    private MurderKnifesAPI murderKnifes;

    private FileManager fileManager;
    private MapManager mapManager;
    private RoundManager roundManager;
    private StatsManager statsManager;
    private JoinSignManager joinSignManager;
    private CoinManager coinManager;
    private ChatManager chatManager;

    private RoundTimer roundTimer;
    private BowTimer bowTimer;

    private TeleporterGui teleporterGui;

    public static GameCmdCategory getGameCategory() {
        return gameCategory;
    }

    @Override
    public void onEnable(){
        instance = this;

        murderKnifes = setupService(MurderKnifesAPI.class);
        if (murderKnifes == null) {
            getLogger().severe("MurderKnifes API not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        fileManager = new FileManager(this);
        chatManager = new ChatManager();
        statsManager = new StatsManager(fileManager);
        coinManager = new CoinManager(fileManager, statsManager);
        mapManager = new MapManager(fileManager);
        roundManager = new RoundManager(murderKnifes, mapManager, statsManager, coinManager, fileManager);

        joinSignManager = new JoinSignManager(roundManager, fileManager);
        roundTimer = new RoundTimer(roundManager, fileManager);
        bowTimer = new BowTimer(fileManager);
        roundManager.setExtras(joinSignManager, roundTimer, bowTimer);

        teleporterGui = new TeleporterGui(roundManager);

        AchievementHelper.setStatics(statsManager);
        AchievementTracker.setRequiredRandomKills(3);

        getServer().getPluginManager().registerEvents(teleporterGui, this);
        getServer().getPluginManager().registerEvents(new InteractionListener(murderKnifes, roundManager, teleporterGui), this);
        getServer().getPluginManager().registerEvents(new DamageListener(murderKnifes, roundManager, statsManager, coinManager, bowTimer), this);
        getServer().getPluginManager().registerEvents(new JoinSignListener(joinSignManager), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(roundManager, statsManager, chatManager, bowTimer), this);
        getServer().getPluginManager().registerEvents(new WorldChangeListener(roundManager, fileManager), this);

        GameService gameService = ApiService.getGameService();
        gameCategory = gameService.registerCommandCategory("SailorsMurder", this);
        gameService.registerCommand(gameCategory, GameService.CommandType.JOIN, new JoinCommand(roundManager));
        gameService.registerCommand(gameCategory, GameService.CommandType.LEAVE, new LeaveCommand(roundManager));
        gameService.registerCommand(gameCategory, GameService.CommandType.START, new StartCommand(roundManager));
        gameService.registerCommand(gameCategory, GameService.CommandType.FORCEJOIN, new ForceJoinCommand(roundManager));
        gameService.registerCommand(gameCategory, GameService.CommandType.ADMIN, new AdminCommand(roundManager), Bukkit.getPluginManager().getPermission("salormurder.admin"));
        gameService.registerCommand(gameCategory, GameService.CommandType.STATS, new GmStatsCommand(statsManager));
        gameService.registerCommand(gameCategory, GameService.CommandType.LEADERBOARD, new GmLeaderboardCommand(statsManager, MessageHelper.getPrefix(true)));

        gameService.registerStatsDisplayItem(player -> statsManager.getPlayerStatsItem(player));

        ReportService reportService = ApiService.getReportService();
        ReportCategory reportCategory = reportService.createCategory("SailorsMurder");
        reportService.addReason(reportCategory, "teaming");
        reportService.addReason(reportCategory, "hacking");
        reportService.addReason(reportCategory, "stats_boosting");
        reportService.addReason(reportCategory, "outofmap");
        reportService.addReason(reportCategory, "random_killing");
        reportService.addReason(reportCategory, "trolling");

        getLogger().info("SalorMurder has been enabled!");
    }
    
    @Override
    public void onDisable(){
        roundManager.unloadAllRounds();

        statsManager.despawnArmorstands();
        statsManager.saveAllPlayerStats(true);
        getLogger().info("SalorMurder has been disabled!");
    }

    private <T> T setupService(Class<T> serviceClass) {
        RegisteredServiceProvider<T> rsp =
                getServer().getServicesManager().getRegistration(serviceClass);

        if (rsp == null) {
            return null;
        }

        return rsp.getProvider();
    }

    public static SalorMurder getInstance() {
        return instance;
    }

    public static void callRoundUpdateEvent(IRound round, IRoundMode roundMode) {
        RoundStatusUpdateEvent event = new RoundStatusUpdateEvent(instance, round, roundMode);
        Bukkit.getPluginManager().callEvent(event);
    }
}
