package com.wolfdrache.salormurder.helper;

import java.time.Duration;

import org.bukkit.Sound;
import org.bukkit.entity.Player;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.salormurder.models.PlayerSM;
import com.wolfdrache.salormurder.models.RoundSM;
import com.wolfdrache.salormurder.ui.RoundScoreBoard;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;

public class MessageHelper {
    public static String getPrefix(boolean bold) {
        return bold ? "§3§lSailors§c§lMurder" : "§3Sailors§cMurder";
    }
    private static String prefix(boolean bold) {
        return getPrefix(bold) + " §7» §e";
    }
    
    public static void sendMessage(Player player, String message) {
        player.sendMessage(prefix(true) + message);
    }
    
    public static void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        Component titleComponent = Helper.createComponent(title);
        Component subtitleComponent = Helper.createComponent(subtitle);
        Title titleObj = Title.title(titleComponent, subtitleComponent, Title.Times.times(Duration.ofMillis(fadeIn * 50L), Duration.ofMillis(stay * 50L), Duration.ofMillis(fadeOut * 50L)));
        player.showTitle(titleObj);
    }

    public static void sendTitle(Player player, String title, String subtitle) {
        sendTitle(player, title, subtitle, 10, 70, 20);
    }

    public static void playerJoinRound(Player player, RoundSM round) {
        String message = "§e" + Helper.getPlayerRankName(player) + " §ahat die Runde betreten. (" + round.players.size() + "/" + round.map.spawnpoints.size() + ")";
        for (Player p : round.players.keySet()) {
            sendMessage(p, message);
        }
    }

    public static void playerLeaveRound(Player player, RoundSM round) {
        String message = "§7" + Helper.getPlayerRankName(player) + " §chat die Runde verlassen!";
        for (Player p : round.players.keySet()) {
            sendMessage(p, message);
        }
    }

    public static void playerSpectateRound(Player player, RoundSM round) {
        String message = "§e" + Helper.getPlayerRankName(player) + " §aschaut nun zu.";
        for (Player p : round.players.keySet()) {
            sendMessage(p, message);
        }
    }

    public static void startingMessage(RoundSM round) {
        String mainTitle = "§a" + round.map.name;
        String subTitle = "§7Gebaut von: " + round.map.builder;
        for (Player p : round.players.keySet()) {
            sendTitle(p, mainTitle, subTitle);
            p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.0f);
        }
    }

    public static void detectiveKilled(RoundSM round) {
        String message = "§cDer Detektiv wurde getötet!";
        for (Player p : round.players.keySet()) {
            sendMessage(p, message);
        }
    }

    public static void sendRoleTitle(RoundSM round) {
        for (Player player : round.players.keySet()) {
            PlayerSM playerSM = round.players.get(player);
            String title = RoundScoreBoard.getPlayerStatus(playerSM);
            sendTitle(player, title, "", 10, 70, 20);
        }
    }
}
