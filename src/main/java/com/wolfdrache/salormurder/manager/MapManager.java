package com.wolfdrache.salormurder.manager;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wolfdrache.salormurder.SalorMurder;
import org.bukkit.*;
import com.wolfdrache.salormurder.models.MapSM;
import org.bukkit.plugin.Plugin;

public class MapManager {
    private final FileManager fileManager;
    private final List<MapSM> maps;
    private final Server server;
    private final Plugin plugin;

    private final Map<MapSM, Object> worldLoadingTasks = new HashMap<>();

    public MapManager(FileManager fileManager){
        this.fileManager = fileManager;
        maps = this.fileManager.loadMaps();
        server = Bukkit.getServer();
        plugin = SalorMurder.getInstance();
    }

    public void addWorldToMap(MapSM map, World world){
        map.world = world;

        for (Location spawnpoint : map.spawnpoints) {
            spawnpoint.setWorld(world);
        }
        for (Location lootchest : map.lootchests) {
            lootchest.setWorld(world);
        }
    }

    public List<MapSM> getMaps(){
        return maps;
    }

    public World getOrLoadWorld(MapSM map) {
        if (map == null || map.worldName == null) {
            return null;
        }

        NamespacedKey worldKey = NamespacedKey.fromString(map.worldName, plugin);

        synchronized (worldLoadingTasks.computeIfAbsent(map, _ -> new Object())) {

            World world = null;
            if (worldKey != null) {
                world = server.getWorld(worldKey);
            }
            if (world == null) {
                world = server.getWorld(map.worldName);
            }

            if (world != null) {
                configureWorld(world, false);
                return world;
            }

            File worldFolder = new File(server.getLevelDirectory().toFile(), "dimensions/minecraft/" + map.worldName);
            plugin.getLogger().info(
                    "Legacy: " + worldFolder.getAbsolutePath()
            );
            if (worldFolder.exists()) {
                world = server.createWorld(new WorldCreator(map.worldName));
            } else if (worldKey != null) {
                File namespacedFolder = new File(server.getLevelDirectory().toFile(), "dimensions" + File.separator + worldKey.getNamespace() + File.separator + worldKey.getKey());
                plugin.getLogger().info(
                        "Namespaced: " + namespacedFolder.getAbsolutePath()
                );
                if (namespacedFolder.exists()) {
                    world = server.createWorld(new WorldCreator(worldKey));
                }
            }

            if (world != null) {
                configureWorld(world, true);
            }

            return world;
        }
    }

    private void configureWorld(World world, boolean newWorld) {
        if (world == null) return;

        world.setAutoSave(false);

        if (newWorld) {
            world.setGameRule(GameRules.SHOW_ADVANCEMENT_MESSAGES, false);
            world.setGameRule(GameRules.ADVANCE_TIME, false);
            world.setGameRule(GameRules.ADVANCE_WEATHER, false);
            world.setGameRule(GameRules.SEND_COMMAND_FEEDBACK, false);
            world.setGameRule(GameRules.DROWNING_DAMAGE, false);
            world.setGameRule(GameRules.LOCATOR_BAR, false);
        }
    }

    public void unloadWorld(MapSM map) {
        if (map == null || map.world == null) {
            return;
        }

        server.unloadWorld(map.world, false);
        map.world = null;
    }

    public void saveWorld(MapSM map) {
        if (map == null || map.world == null) {
            return;
        }

        map.world.save();
        server.unloadWorld(map.world, true);
    }
}
