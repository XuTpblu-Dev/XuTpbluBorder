package org.execution.xutpbluborder;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class XuTpbluBorder extends JavaPlugin implements Listener, TabCompleter {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("xutpbluborder").setTabCompleter(this);

        String name = getDescription().getName();
        String version = getDescription().getVersion();
        
        getLogger().info("====================================");
        getLogger().info(" " + name + " v" + version + " loaded");
        getLogger().info("====================================");

        for (World world : Bukkit.getWorlds()) {
            setupBorder(world);
        }
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        setupBorder(event.getWorld());
    }

    private void setupBorder(World world) {
        String path = "worlds." + world.getName();
        if (!getConfig().contains(path)) return;

        double radius = getConfig().getDouble(path + ".radius");
        double x = getConfig().getDouble(path + ".x", 0.0);
        double z = getConfig().getDouble(path + ".z", 0.0);

        if (radius > 0) {
            WorldBorder border = world.getWorldBorder();
            border.setCenter(x, z);
            border.setSize(radius * 2.0);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("xutpbluborder.admin")) {
            sender.sendMessage("§cУ вас нет прав!");
            return true;
        }

        if (args.length < 1) {
            sendHelp(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("set")) {
            if (args.length < 2) {
                sender.sendMessage("§cИспользование: /xutpbluborder set <радиус> [мир] [x] [z]");
                return true;
            }

            double radius;
            try {
                radius = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                sender.sendMessage("§cНекорректный радиус!");
                return true;
            }

            World world = null;
            if (args.length >= 3) {
                world = Bukkit.getWorld(args[2]);
            } else if (sender instanceof Player) {
                world = ((Player) sender).getWorld();
            }

            if (world == null) {
                sender.sendMessage("§cМир не найден!");
                return true;
            }

            double x = 0;
            double z = 0;

            if (args.length >= 5) {
                try {
                    x = Double.parseDouble(args[3]);
                    z = Double.parseDouble(args[4]);
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cНекорректные координаты!");
                    return true;
                }
            } else if (sender instanceof Player) {
                x = ((Player) sender).getLocation().getX();
                z = ((Player) sender).getLocation().getZ();
            }

            WorldBorder border = world.getWorldBorder();
            border.setCenter(x, z);
            border.setSize(radius * 2.0);

            String path = "worlds." + world.getName();
            getConfig().set(path + ".radius", radius);
            getConfig().set(path + ".x", x);
            getConfig().set(path + ".z", z);
            saveConfig();

            sender.sendMessage("§aГраница установлена! Радиус: " + radius + " Центр: " + (int)x + ", " + (int)z);
            return true;
        }

        sendHelp(sender);
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6§lXuTpbluBorder Помощь:");
        sender.sendMessage("§e/xutpbluborder set <радиус> §7- Поставить границу в текущем месте");
        sender.sendMessage("§e/xutpbluborder set <радиус> <мир> <x> <z> §7- Поставить в конкретном месте");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Collections.singletonList("set");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            return Arrays.asList("100", "500", "1000", "5000");
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            return Bukkit.getWorlds().stream().map(World::getName).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
