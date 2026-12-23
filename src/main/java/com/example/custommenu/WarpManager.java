package com.example.custommenu;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class WarpManager {

    private final JavaPlugin plugin;
    private final File file;
    private FileConfiguration cfg;
    private final Map<String, Location> warps = new LinkedHashMap<>();

    public WarpManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "warps.yml");
        load();
    }

    public void load() {
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        cfg = YamlConfiguration.loadConfiguration(file);
        warps.clear();

        if (cfg.getConfigurationSection("warps") != null) {
            for (String name : cfg.getConfigurationSection("warps").getKeys(false)) {
                String path = "warps." + name;
                String worldName = cfg.getString(path + ".world");
                World world = Bukkit.getWorld(worldName);
                if (world == null) continue;
                double x = cfg.getDouble(path + ".x");
                double y = cfg.getDouble(path + ".y");
                double z = cfg.getDouble(path + ".z");
                float yaw = (float) cfg.getDouble(path + ".yaw");
                float pitch = (float) cfg.getDouble(path + ".pitch");
                warps.put(name.toLowerCase(), new Location(world, x, y, z, yaw, pitch));
            }
        }
    }

    public void save() {
        cfg.set("warps", null);
        for (Map.Entry<String, Location> e : warps.entrySet()) {
            String path = "warps." + e.getKey();
            Location loc = e.getValue();
            cfg.set(path + ".world", loc.getWorld().getName());
            cfg.set(path + ".x", loc.getX());
            cfg.set(path + ".y", loc.getY());
            cfg.set(path + ".z", loc.getZ());
            cfg.set(path + ".yaw", loc.getYaw());
            cfg.set(path + ".pitch", loc.getPitch());
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setWarp(String name, Location loc) {
        warps.put(name.toLowerCase(), loc);
        save();
    }

    public boolean deleteWarp(String name) {
        boolean removed = warps.remove(name.toLowerCase()) != null;
        if (removed) save();
        return removed;
    }

    public Location getWarp(String name) {
        return warps.get(name.toLowerCase());
    }

    public boolean exists(String name) {
        return warps.containsKey(name.toLowerCase());
    }

    public List<String> getNames() {
        return new ArrayList<>(warps.keySet());
    }
}
