package de.mschlicker.warpPlugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Set;

public class WarpPlugin extends JavaPlugin implements CommandExecutor {

    private File warpsFile;
    private FileConfiguration warpsConfig;

    @Override
    public void onEnable() {
        warpsFile = new File(getDataFolder(), "warps.yml");
        if (!warpsFile.exists()) {
            getDataFolder().mkdirs();
            try {
                warpsFile.createNewFile();
                getLogger().info("warps.yml wurde erstellt.");
            } catch (IOException e) {
                getLogger().severe("Konnte warps.yml nicht erstellen.");
                e.printStackTrace();
            }
        }

        warpsConfig = YamlConfiguration.loadConfiguration(warpsFile);

        getCommand("setwarp").setExecutor(this);
        getCommand("warp").setExecutor(this);
        getCommand("warplist").setExecutor(this);
    }

    @Override
    public void onDisable() {
        saveWarps();
    }

    private void saveWarps() {
        try {
            warpsConfig.save(warpsFile);
        } catch (IOException e) {
            getLogger().severe("Fehler beim Speichern der Warps!");
            e.printStackTrace();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl verwenden.");
            return true;
        }

        String cmd = command.getName().toLowerCase();

        switch (cmd) {
            case "setwarp" -> {
                if (args.length != 1) {
                    player.sendMessage(ChatColor.RED + "Verwendung: /setwarp <Warpname>");
                    return true;
                }

                String warpName = args[0].toLowerCase();

                if (warpsConfig.contains("warps." + warpName) && !player.hasPermission("warpplugin.overwrite")) {
                    player.sendMessage(ChatColor.RED + "Ein Warp mit diesem Namen existiert bereits!");
                    return true;
                }

                if (!player.getInventory().containsAtLeast(new ItemStack(Material.EMERALD), 10)) {
                    player.sendMessage(ChatColor.RED + "Du brauchst 10 Emerald, um einen Warp zu setzen!");
                    return true;
                }

                Location loc = player.getLocation();
                warpsConfig.set("warps." + warpName + ".world", loc.getWorld().getName());
                warpsConfig.set("warps." + warpName + ".x", loc.getX());
                warpsConfig.set("warps." + warpName + ".y", loc.getY());
                warpsConfig.set("warps." + warpName + ".z", loc.getZ());
                warpsConfig.set("warps." + warpName + ".yaw", loc.getYaw());
                warpsConfig.set("warps." + warpName + ".pitch", loc.getPitch());

                saveWarps();

                player.getInventory().removeItem(new ItemStack(Material.EMERALD, 10));
                player.sendMessage(ChatColor.GREEN + "Warp '" + warpName + "' wurde gesetzt!");
                return true;
            }

            case "warp" -> {
                if (args.length != 1) {
                    player.sendMessage(ChatColor.RED + "Verwendung: /warp <WarpName>");
                    return true;
                }

                String warpName = args[0].toLowerCase();
                if (!warpsConfig.contains("warps." + warpName)) {
                    player.sendMessage(ChatColor.RED + "Warp '" + warpName + "' existiert nicht.");
                    return true;
                }

                String worldName = warpsConfig.getString("warps." + warpName + ".world");
                double x = warpsConfig.getDouble("warps." + warpName + ".x");
                double y = warpsConfig.getDouble("warps." + warpName + ".y");
                double z = warpsConfig.getDouble("warps." + warpName + ".z");
                float yaw = (float) warpsConfig.getDouble("warps." + warpName + ".yaw");
                float pitch = (float) warpsConfig.getDouble("warps." + warpName + ".pitch");

                World world = Bukkit.getWorld(worldName);
                if (world == null) {
                    player.sendMessage(ChatColor.RED + "Welt '" + worldName + "' konnte nicht gefunden werden.");
                    return true;
                }

                Location loc = new Location(world, x, y, z, yaw, pitch);
                player.teleport(loc);
                player.sendMessage(ChatColor.YELLOW + "Teleportiert zu '" + warpName + "'.");
                return true;
            }

            case "warplist" -> {
                Set<String> warps = warpsConfig.getConfigurationSection("warps") != null
                        ? warpsConfig.getConfigurationSection("warps").getKeys(false)
                        : null;

                if (warps == null || warps.isEmpty()) {
                    player.sendMessage(ChatColor.GRAY + "Es wurden noch keine Warps gesetzt.");
                } else {
                    player.sendMessage(ChatColor.GOLD + "Verfügbare Warps:");
                    for (String warp : warps) {
                        player.sendMessage(ChatColor.YELLOW + "- " + warp);
                    }
                }
                return true;
            }

            default -> {
                return false;
            }
        }
    }
}
