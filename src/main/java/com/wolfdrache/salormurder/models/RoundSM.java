package com.wolfdrache.salormurder.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wolfdrache.serverapi.gamemodes.roundManagement.IRound;
import com.wolfdrache.serverapi.gamemodes.roundManagement.IRoundMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import com.wolfdrache.salormurder.achievements.AchievementHelper;
import com.wolfdrache.salormurder.items.NavItems;
import com.wolfdrache.salormurder.models.PlayerSM.PlayerMode;

public class RoundSM implements IRound {
    @Override
    public IRoundMode getRoundMode() {
        return mode;
    }

    @Override
    public String getRoundName() {
        return map.name;
    }

    @Override
    public List<Player> getPlayersInRound() {
        return List.copyOf(players.keySet());
    }

    public enum RoundMode implements IRoundMode {
        WAITING (false, true, false, false, "§eWaiting"),
        STARTING (false, false, false, true, "§eStarting"),
        RUNNING (false, false, false, true, "§eRunning"),
        ENDING (false, false, true, false, "§eEnding"),
        EDIT (true, false, false, false, "§eEdit");

        private final boolean isEdit;
        private final boolean isWaiting;
        private final boolean isEnding;
        private final boolean isRunning;
        private final String modeName;
        RoundMode(boolean isEdit, boolean isWaiting, boolean isEnding, boolean isRunning, String modeName) {
            this.isEdit = isEdit;
            this.isWaiting = isWaiting;
            this.isEnding = isEnding;
            this.isRunning = isRunning;
            this.modeName = modeName;
        }
        @Override
        public boolean isEdited() {
            return isEdit;
        }
        @Override
        public boolean isWaiting() {
            return isWaiting;
        }
        @Override
        public boolean isEnding() {
            return isEnding;
        }
        @Override
        public boolean isRunning() {
            return isRunning;
        }
        @Override
        public String getModeName() {
            return modeName;
        }
    }

    public final Map<Player, PlayerSM> players = new HashMap<>();
    public final MapSM map;
    public RoundMode mode = RoundMode.WAITING;
    public int time;
    public OfflinePlayer murderer = null;
    public OfflinePlayer detective = null;
    private final Map<Location, LootChest> lootChests = new HashMap<>();

    public RoundSM(MapSM map) {
        this.map = map;
    }

    public void addPlayer(Player player) {
        if (players.containsKey(player)) return;
        if (mode == RoundMode.WAITING) {
            players.put(player, new PlayerSM(PlayerMode.WAITING));
        } else if (mode == RoundMode.RUNNING) {
            players.put(player, new PlayerSM(PlayerMode.SPECTATING));
        } else if (mode == RoundMode.EDIT) {
            players.put(player, new PlayerSM(PlayerMode.EDIT));
        }
    }

    public boolean hasFreeSlot() {
        return players.size() < map.spawnpoints.size();
    }

    public boolean hasPlayers() {
        return !players.isEmpty();
    }

    public List<Player> getPlayersByMode(PlayerMode mode) {
        return players.entrySet().stream()
            .filter(entry -> entry.getValue().mode == mode)
            .map(Map.Entry::getKey)
            .toList();
    }

    public void initializeLootChests() {
        lootChests.clear();
        for (Location location : map.lootchests) {
            lootChests.put(new Location(location.getWorld(), location.getX(), location.getY(), location.getZ()), new LootChest(location));
        }
    }

    public void refillLootChests() {
        for (Location location : map.lootchests) {
            Location key = new Location(location.getWorld(), location.getX(), location.getY(), location.getZ());
            LootChest lootChest = lootChests.get(key);
            if (lootChest == null) {
                lootChests.put(key, new LootChest(location));
            } else if (lootChest.armorstand == null || lootChest.armorstand.blockDisplay == null || lootChest.armorstand.interaction == null) {
                lootChests.put(key, new LootChest(location));
            } else {
                lootChest.refill();
            }
        }
    }

    public void playerLootChest(Player player, Location location) {
        LootChest lootChest = lootChests.get(location);
        if (lootChest == null) return;
        PlayerInventory inventory = player.getInventory();
        if (inventory.getItem(0) == null) inventory.setItem(0, new ItemStack(Material.BARRIER)); 
        if (inventory.getItem(8) == null) inventory.setItem(8, new ItemStack(Material.BARRIER));
        for (Material material : lootChest.items.keySet()) {
            int amount = lootChest.items.get(material);
            ItemStack itemStack = new ItemStack(material, amount);
            if (material == Material.EMERALD) {
                AchievementHelper.updateAchievementProgress(player, amount, AchievementHelper.AchievementType.CLUES);
            }
            inventory.addItem(itemStack);
        }
        inventory.remove(Material.BARRIER);
        lootChests.remove(location);
        lootChest.armorstand.interaction.remove();
        lootChest.armorstand.blockDisplay.remove();
    }

    public void addLootChest(Location location, Player player, ItemStack tridentCost) {
        LootChest lootChest = new LootChest(location);
        lootChest.items.clear();
        PlayerInventory inventory = player.getInventory();
        for (Material material : LootChest.getLootTableMaterials()) {
            if (inventory.contains(material)) {
                int amount = inventory.all(material).values().stream().mapToInt(ItemStack::getAmount).sum();
                lootChest.items.put(material, amount);
            }
        }
        if (tridentCost != null) {
            if (inventory.contains(NavItems.bowItem)) {
                int amount = lootChest.items.getOrDefault(tridentCost.getType(), 0);
                amount += tridentCost.getAmount();
                lootChest.items.put(tridentCost.getType(), amount);
            }
        }
        lootChests.put(location, lootChest);
    }

    public void removeAllLootChests() {
        for (LootChest lootChest : lootChests.values()) {
            if (lootChest.armorstand != null) {
                if (lootChest.armorstand.interaction != null) {
                    lootChest.armorstand.interaction.remove();
                }
                if (lootChest.armorstand.blockDisplay != null) {
                    lootChest.armorstand.blockDisplay.remove();
                }
            }
        }
        lootChests.clear();
    }
}
