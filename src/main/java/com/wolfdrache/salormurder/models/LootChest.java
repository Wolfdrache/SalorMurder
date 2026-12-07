package com.wolfdrache.salormurder.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Location;
import org.bukkit.Material;

import com.wolfdrache.salormurder.helper.LootChestHelper;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Interaction;

public class LootChest {
    public static class LootChestEntities {
        public BlockDisplay blockDisplay;
        public Interaction interaction;
        public LootChestEntities(BlockDisplay blockDisplay, Interaction interaction) {
            this.blockDisplay = blockDisplay;
            this.interaction = interaction;
        }
    }
    private record LootTable(Material material, int max, int min, int chance) {
    }
    private final static List<LootTable> lootTables = List.of(
        new LootTable(Material.EMERALD, 2, 1, 100)
    );

    public static List<Material> getLootTableMaterials() {
        return lootTables.stream().map(lootTable -> lootTable.material).toList();
    }

    public final Map<Material, Integer> items = new HashMap<>();
    public LootChestEntities armorstand;

    public LootChest(Location armorstandLocation) {
        this.armorstand = LootChestHelper.createLootChest(armorstandLocation);
        for (LootTable lootTable : lootTables) {
            int randomChance = ThreadLocalRandom.current().nextInt(100);
            if (randomChance < lootTable.chance) {
                int amount = ThreadLocalRandom.current().nextInt(lootTable.min, lootTable.max + 1);
                items.put(lootTable.material, amount);
            }
        }
    }

    public void refill() {
        for (LootTable lootTable : lootTables) {
            int randomChance = ThreadLocalRandom.current().nextInt(100);
            if (randomChance < lootTable.chance) {
                int amount = ThreadLocalRandom.current().nextInt(lootTable.min, lootTable.max + 1);
                amount = amount + items.getOrDefault(lootTable.material, 0);
                items.put(lootTable.material, amount);
            }
        }
    }
}
