package com.wolfdrache.salormurder.helper;

import com.wolfdrache.salormurder.models.LootChest;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;

public class LootChestHelper {
    private final static String LOOT_CHEST_KEY = "loot_chest";

    public static LootChest.LootChestEntities createLootChest(Location location) {
        Location displayLocation = location.clone();
        if (displayLocation.getYaw() >= 157.5) displayLocation.add(0.5, 0, 0.5);
        else if (displayLocation.getYaw() >= 112.5) displayLocation.add(0.5, 0, 0);
        else if (displayLocation.getYaw() >= 67.5) displayLocation.add(0.5, 0, -0.5);
        else if (displayLocation.getYaw() >= 22.5) displayLocation.add(0, 0, -0.5);
        else if (displayLocation.getYaw() >= -22.5) displayLocation.add(-0.5, 0, -0.5);
        else if (displayLocation.getYaw() >= -67.5) displayLocation.add(-0.5, 0, 0);
        else if (displayLocation.getYaw() >= -112.5) displayLocation.add(-0.5, 0, 0.5);
        else if (displayLocation.getYaw() >= -157.5) displayLocation.add(0, 0, 0.5);
        else displayLocation.add(0.5, 0, 0.5);
        BlockDisplay blockDisplay = location.getWorld().spawn(displayLocation, BlockDisplay.class);
        blockDisplay.setInvulnerable(true);
        blockDisplay.setGravity(false);
        blockDisplay.addScoreboardTag(LOOT_CHEST_KEY);
        blockDisplay.setBlock(Material.CHEST.createBlockData());

        Interaction interaction = location.getWorld().spawn(location, Interaction.class);
        interaction.setInteractionWidth(1.0f);
        interaction.setInteractionHeight(1.0f);
        interaction.setResponsive(true);
        interaction.addScoreboardTag(LOOT_CHEST_KEY);
        return new LootChest.LootChestEntities(blockDisplay, interaction);
    }
    
    public static boolean isLootChest(Entity entity) {
        return entity.getScoreboardTags().contains(LOOT_CHEST_KEY);
    }
}
